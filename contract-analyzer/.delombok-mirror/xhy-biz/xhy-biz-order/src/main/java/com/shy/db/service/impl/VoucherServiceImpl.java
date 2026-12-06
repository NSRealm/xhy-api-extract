package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.entity.ApiPageInfo;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhyVoucherMapper;
import com.shy.db.dao.XhyVoucherRecordMapper;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.VoucherOwnerTypeEnum;
import com.shy.db.enums.VoucherUseStatusEnum;
import com.shy.db.service.VoucherService;
import com.shy.db.spi.company.CompanyReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.order.SignUpVoucherBo;
import com.shy.db.spi.order.SignUpVoucherUseBo;
import com.shy.db.spi.order.VoucherRecordInfo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.VoucherRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 代金券服务实现类
 * @author: system
 */
@Service
public class VoucherServiceImpl implements VoucherService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VoucherServiceImpl.class);
    @Autowired
    private XhyVoucherMapper voucherMapper;
    @Autowired
    private XhyVoucherRecordMapper voucherRecordMapper;
    @Autowired
    private MemberReadSpi memberReadSpi;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private CompanyReadSpi companyReadSpi;

    /**
     * 根据id获取代金券
     */
    @Override
    public XhyVoucher getById(Long id) {
        return voucherMapper.selectByPrimaryKey(id);
    }

    /**
     * 批量查询原始代金券信息，保持 getById 不附加有效期/归属过滤的预览语义。
     */
    @Override
    public List<XhyVoucher> getByIds(List<Long> ids) {
        return BatchExecutor.batch(ids, batch -> {
            ZPExample example = new ZPExample(XhyVoucher.class);
            example.or().andIn("id", batch);
            // 统一使用 IN 查询，批量超过阈值时由 BatchExecutor 自动拆分，避免超长 SQL。
            return voucherMapper.selectByExample(example);
        });
    }

    /**
     * 根据ids获取有效的代金券
     */
    @Override
    public List<XhyVoucher> getUsefulVouchers(List<Long> ids, Integer type, Long subjectId, Integer shId) {
        ZPExample example = new ZPExample(XhyVoucher.class);
        Date now = new Date();
        example.createCriteria().andIn("id", ids).andEqualTo("type", type).andEqualTo("subjectId", subjectId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        Example.Criteria startTimeCriteria = example.createCriteria().andIsNull("validStartTime").orLessThanOrEqualTo("validStartTime", now);
        example.and(startTimeCriteria);
        Example.Criteria endTimeCriteria = example.createCriteria().andIsNull("validEndTime").orGreaterThanOrEqualTo("validEndTime", now);
        example.and(endTimeCriteria);
        return voucherMapper.selectByExample(example);
    }

    /**
     * 发放代金券。单位券挂在单位上，个人券挂在用户上。
     */
    @Override
    public void givenToUser(VoucherGivenDto dto, Long optUserId) {
        validateGivenAmount(dto);
        Integer ownerType = dto.getOwnerType() == null ? VoucherOwnerTypeEnum.PERSONAL.getKey() : dto.getOwnerType();
        List<Long> ownerIds = resolveGivenOwnerIds(dto, ownerType);
        List<XhyVoucher> vouchers = new ArrayList<>();
        for (Long ownerId : ownerIds) {
            XhyVoucher xhyVoucher = new XhyVoucher(dto.getVoucherInfo(), dto.getShId(), optUserId);
            xhyVoucher.setOwnerType(ownerType);
            xhyVoucher.setOwnerId(ownerId);
            vouchers.add(xhyVoucher);
        }
        voucherMapper.batchInsertSelectiveWithoutGeneratedKeys(vouchers);
    }

    private void validateGivenAmount(VoucherGivenDto dto) {
        if (dto.getVoucherInfo().getQuantity() == null) {
            throw new ValidateException("代金券数量不能为空！");
        }
        if (dto.getVoucherInfo().getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidateException("代金券金额不能小于等于0！");
        }
        if (dto.getVoucherInfo().getAmount().scale() > 2) {
            throw new ValidateException("代金券金额最多支持2位小数！");
        }
    }

    /**
     * 个人发券取用户 id，单位发券取单位 id，并确认单位属于当前协会。
     */
    private List<Long> resolveGivenOwnerIds(VoucherGivenDto dto, Integer ownerType) {
        if (ownerType == VoucherOwnerTypeEnum.COMPANY.getKey()) {
            if (CollUtil.isEmpty(dto.getGivenCompanyIds())) {
                throw new ValidateException("单位不能为空！");
            }
            Map<Long, CompanyBo> companyMap = companyReadSpi.getByIds(dto.getGivenCompanyIds());
            for (Long companyId : dto.getGivenCompanyIds()) {
                CompanyBo company = companyMap == null ? null : companyMap.get(companyId);
                if (company == null || !Objects.equals(company.getShId(), dto.getShId())) {
                    throw new ValidateException("单位不存在或不属于当前协会！");
                }
            }
            return dto.getGivenCompanyIds();
        }
        if (ownerType != VoucherOwnerTypeEnum.PERSONAL.getKey()) {
            throw new ValidateException("赠送对象类型不正确！");
        }
        if (CollUtil.isEmpty(dto.getGivenUserIds())) {
            throw new ValidateException("用户id不能为空！");
        }
        return dto.getGivenUserIds();
    }

    /**
     * 根据职务发放代金券（个人会员发放到个人，单位会员随机发放到一个联络人，没有联络人则发放到负责人）
     * @param dto
     * @param optUserId
     */
    @Override
    public void givenByJob(VoucherGivenDto dto, Long optUserId) {
        if (CollUtil.isEmpty(dto.getGivenJobs())) {
            throw new ValidateException("职务id不能为空！");
        }
        for (VoucherGivenJobDto givenJob : dto.getGivenJobs()) {
            if (givenJob.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidateException("代金券金额不能小于等于0！");
            }
            if (givenJob.getAmount().scale() > 2) {
                throw new ValidateException("代金券金额最多支持2位小数！");
            }
        }
        //根据职务获取需要发券的所有会员（经 MemberReadSpi 批量获取，避免核心反向依赖会员域服务）
        List<Integer> jobIds = dto.getGivenJobs().stream().map(VoucherGivenJobDto::getJobId).collect(Collectors.toList());
        List<MemberBo> members = memberReadSpi.getByJobIds(dto.getShId(), jobIds);
        //将会员按照职务划分
        Map<Integer, List<MemberBo>> memberJobMap = members.stream().collect(Collectors.groupingBy(MemberBo::getJobId));
        //构造代金券对象
        List<XhyVoucher> vouchers = 
        //遍历所有职务
        //遍历职务对应的所有需要发券的用户
        dto.getGivenJobs().stream().map(jobDto -> {
            Integer jobId = jobDto.getJobId();
            Integer givenNum = jobDto.getGivenNum();
            BigDecimal givenAmount = jobDto.getAmount();
            return memberJobMap.getOrDefault(jobId, new ArrayList<>()).stream().map(member -> {
                XhyVoucher xhyVoucher = new XhyVoucher(dto.getVoucherInfo(), dto.getShId(), optUserId);
                if (member.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
                    xhyVoucher.setOwnerType(VoucherOwnerTypeEnum.PERSONAL.getKey());
                    xhyVoucher.setOwnerId(member.getUserId());
                } else if (member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
                    xhyVoucher.setOwnerType(VoucherOwnerTypeEnum.COMPANY.getKey());
                    xhyVoucher.setOwnerId(member.getCompanyId());
                }
                xhyVoucher.setQuantity(givenNum);
                xhyVoucher.setAmount(givenAmount);
                return xhyVoucher;
            }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
        //入库
        voucherMapper.batchInsertSelectiveWithoutGeneratedKeys(vouchers);
    }

    /**
     * 使用代金券
     */
    @DataSource(DataSourceType.WRITE)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void useVouchers(Map<Long, Long> voucherNumMap) {
        if (CollUtil.isEmpty(voucherNumMap)) {
            return;
        }
        //扣减代金券次数
        for (Map.Entry<Long, Long> entry : voucherNumMap.entrySet()) {
            Long voucherId = entry.getKey();
            Long usedNum = entry.getValue();
            int effectNum = useVoucher(voucherId, usedNum);
            if (effectNum == 0) {
                throw new ValidateException("代金券无效！请刷新后重试");
            }
        }
    }

    /**
     * 使用代金券
     */
    private int useVoucher(Long voucherId, Long usedNum) {
        return voucherMapper.useVoucher(voucherId, usedNum);
    }

    @Override
    public void deleteVoucher(Long voucherId, Long optUserId, Integer shId) {
        // 管理端删除前先按登录租户校验代金券归属，避免仅凭 voucherId 跨协会删除
        requireVoucher(voucherId, shId);
        XhyVoucher voucher = new XhyVoucher();
        voucher.setId(voucherId);
        voucher.setDeleted(true);
        voucher.setUpdateTime(new Date());
        voucher.setUpdateUserId(optUserId);
        voucherMapper.updateByPrimaryKeySelective(voucher);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void changeVoucherOwner(Long voucherId, Long newOwnerId, Integer newOwnerType, Long optUserId, Integer shId) {
        // 修改所有人同样先校验券归属，校验通过后按主键更新
        requireVoucher(voucherId, shId);
        XhyVoucher voucher = new XhyVoucher();
        voucher.setId(voucherId);
        voucher.setOwnerId(newOwnerId);
        voucher.setOwnerType(newOwnerType);
        voucher.setUpdateTime(new Date());
        voucher.setUpdateUserId(optUserId);
        voucherMapper.updateByPrimaryKeySelective(voucher);
    }

    /**
     * 管理端按 id + 登录租户查回代金券，不存在或已删除均视为不可操作。
     */
    private void requireVoucher(Long voucherId, Integer shId) {
        XhyVoucher voucher = voucherMapper.selectByPrimaryKeyWithTenant(voucherId, shId);
        if (voucher == null || Boolean.TRUE.equals(voucher.getDeleted())) {
            throw new ValidateException("代金券不存在！");
        }
    }

    @Override
    public ApiPageInfo<VoucherRespVo> getVoucherList(Integer shId, Integer page, Integer size, Integer type, Long subjectId, Integer ownerType, Long ownerId, String keyword) {
        // 分页查询
        PageHelper.startPage(page, size);
        List<VoucherRespVo> voucherList = voucherMapper.getVoucherList(shId, type, subjectId, ownerType, ownerId, keyword);
        return new ApiPageInfo<>(voucherList, (int) PageInfo.of(voucherList).getTotal());
    }

    @Override
    public ApiPageInfo<XhyVoucher> getAvailableVoucherList(Integer shId, Integer page, Integer size, Integer type, Long subjectId, Integer ownerType, Long ownerId, Long registerCompanyId, Boolean includeOwnedCompany, Long holdSignUserId) {
        List<Long> companyIds = resolveAvailableCompanyIds(ownerType, ownerId, registerCompanyId, includeOwnedCompany);
        PageHelper.startPage(page, size);
        List<XhyVoucher> voucherList = voucherMapper.getAvailableVoucherList(shId, type, subjectId, ownerType, ownerId, companyIds);
        int baseTotal = (int) PageInfo.of(voucherList).getTotal();
        int beforeSize = voucherList.size();
        appendHeldVouchers(voucherList, shId, holdSignUserId);
        int added = Math.max(0, voucherList.size() - beforeSize);
        return new ApiPageInfo<>(voucherList, baseTotal + added);
    }

    /**
     * 修改预报名时，当前这条占用已经把剩余张数扣成 0，可用券查询不会再返回它。补回这张，页面才能换人或改券。
     */
    private void appendHeldVouchers(List<XhyVoucher> voucherList, Integer shId, Long holdSignUserId) {
        if (holdSignUserId == null) {
            return;
        }
        List<XhyVoucherRecord> records = listUsedRecords(Collections.singletonList(holdSignUserId));
        if (CollUtil.isEmpty(records)) {
            return;
        }
        Set<Long> exists = voucherList.stream().map(XhyVoucher::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Long> missingIds = records.stream().map(XhyVoucherRecord::getVoucherId).filter(voucherId -> voucherId != null && !exists.contains(voucherId)).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(missingIds)) {
            return;
        }
        for (XhyVoucher voucher : getByIds(missingIds)) {
            if (voucher == null || Boolean.TRUE.equals(voucher.getDeleted())) {
                continue;
            }
            if (shId != null && !shId.equals(voucher.getShId())) {
                continue;
            }
            voucherList.add(voucher);
        }
    }

    /**
     * 增加代金券使用记录（SPI 简化入参）。
     * signup 域经 VoucherSpi 提交，避免依赖 XhySignUpUser / XhySignUpRequest 实体。
     */
    @Override
    public void addVoucherRecords(List<SignUpVoucherUseBo> uses, Map<Long, SignUpVoucherBo> voucherMap, Long requestId, Long loginUserId) {
        if (CollUtil.isEmpty(uses) || CollUtil.isEmpty(voucherMap)) {
            return;
        }
        List<XhyVoucherRecord> saveRecords = new ArrayList<>();
        Date now = new Date();
        for (SignUpVoucherUseBo use : uses) {
            if (use == null || use.getVoucherId() == null) {
                continue;
            }
            // 从券投影取 type/subjectId/amount，用于落库场景与抵扣金额计算
            SignUpVoucherBo voucher = voucherMap.get(use.getVoucherId());
            if (voucher == null) {
                continue;
            }
            XhyVoucherRecord record = new XhyVoucherRecord();
            record.setVoucherId(use.getVoucherId());
            record.setUseSceneType(voucher.getType());
            record.setUseSceneId(voucher.getSubjectId());
            record.setRequestId(requestId);
            record.setSignUpUserId(use.getSignUpUserId());
            record.setOperatorUserId(loginUserId);
            record.setBeneficiaryUserId(use.getBeneficiaryUserId());
            // 抵扣金额 = min(券金额, 原始应付金额)
            record.setDeductionAmount(computeDeductionAmount(voucher.getAmount(), use.getOriginFee()));
            record.setUseQuantity(1);
            record.setUseStatus(VoucherUseStatusEnum.USED.getKey()); // 0-已核销
            record.setShId(use.getShId());
            record.setDeleted(false);
            record.setUseTime(now);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setUpdateUserId(loginUserId);
            saveRecords.add(record);
        }
        if (CollUtil.isNotEmpty(saveRecords)) {
            voucherRecordMapper.batchInsertSelective(saveRecords);
        }
    }

    /**
     * 单位报名只带所选单位。我的代金券才带查询人所属单位，避免本人报名、多人报名看到单位券。
     */
    private List<Long> resolveAvailableCompanyIds(Integer ownerType, Long ownerId, Long registerCompanyId, Boolean includeOwnedCompany) {
        if (registerCompanyId != null) {
            return Collections.singletonList(registerCompanyId);
        }
        if (!Boolean.TRUE.equals(includeOwnedCompany) || ownerId == null || !Integer.valueOf(VoucherOwnerTypeEnum.PERSONAL.getKey()).equals(ownerType)) {
            return null;
        }
        UserBo user = memberUserSpi.getByIdWithMemberInfo(ownerId);
        if (user == null) {
            return null;
        }
        List<MemberBo> memberInfos = user.getMemberInfos() == null ? Collections.emptyList() : user.getMemberInfos();
        List<Long> companyIds = memberInfos.stream().filter(e -> e.getMemberType() != null && e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()).map(MemberBo::getCompanyId).filter(companyId -> companyId != null && companyId > 0).distinct().collect(Collectors.toList());
        Long boundCompanyId = user.getCompanyId();
        if (boundCompanyId != null && boundCompanyId > 0 && !companyIds.contains(boundCompanyId)) {
            companyIds.add(boundCompanyId);
        }
        return companyIds.isEmpty() ? null : companyIds;
    }

    /**
     * 计算代金券实际抵扣金额（券金额与原始应付金额取较小值）
     */
    private BigDecimal computeDeductionAmount(BigDecimal voucherAmount, BigDecimal originFee) {
        if (voucherAmount == null || originFee == null) {
            return null;
        }
        return voucherAmount.compareTo(originFee) >= 0 ? originFee : voucherAmount;
    }

    @Override
    public List<XhyVoucherRecord> queryHeldRecordsBySignUpUserIds(List<Long> signUpUserIds) {
        return listUsedRecords(signUpUserIds);
    }

    private List<XhyVoucherRecord> listUsedRecords(List<Long> signUpUserIds) {
        if (CollUtil.isEmpty(signUpUserIds)) {
            return Collections.emptyList();
        }
        Example example = new Example(XhyVoucherRecord.class);
        example.createCriteria().andIn("signUpUserId", signUpUserIds).andEqualTo("deleted", 0).andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
        // 同一报名人员可能因历史换券留下多条占用，按核销时间倒序，首条即为当前占用的券
        example.setOrderByClause("use_time desc");
        return voucherRecordMapper.selectByExample(example);
    }

    /**
     * 预报名占用的券在取消、拒绝或改券时退回。只退仍处于已核销的记录。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseVoucherBySignUsers(List<Long> signUpUserIds, @Nullable Long optUserId) {
        if (CollUtil.isEmpty(signUpUserIds)) {
            return;
        }
        Example example = new Example(XhyVoucherRecord.class);
        example.createCriteria().andIn("signUpUserId", signUpUserIds).andEqualTo("deleted", 0).andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
        List<XhyVoucherRecord> records = voucherRecordMapper.selectByExample(example);
        if (CollUtil.isEmpty(records)) {
            return;
        }
        XhyVoucherRecord update = new XhyVoucherRecord();
        update.setUseStatus(VoucherUseStatusEnum.CANCELLED.getKey());
        update.setCancelTime(new Date());
        update.setUpdateUserId(optUserId);
        for (XhyVoucherRecord record : records) {
            Example cas = new Example(XhyVoucherRecord.class);
            cas.createCriteria().andEqualTo("id", record.getId()).andEqualTo("deleted", 0).andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
            // 只有把占用记录从 USED 条件更新为取消成功的请求才退数量，避免并发取消重复恢复。
            if (voucherRecordMapper.updateByExampleSelective(update, cas) != 1) {
                continue;
            }
            Integer recoverNum = record.getUseQuantity() == null ? 0 : record.getUseQuantity();
            if (recoverNum > 0 && record.getVoucherId() != null) {
                recoverVoucherQuantity(record.getVoucherId(), recoverNum);
            }
        }
    }

    /**
     * 预报名提交成正式报名后，把已核销记录挂到请求上，后续取消仍按请求退券。
     */
    @Override
    public void attachVoucherRecordRequest(List<Long> signUpUserIds, Long requestId) {
        if (CollUtil.isEmpty(signUpUserIds) || requestId == null) {
            return;
        }
        Example example = new Example(XhyVoucherRecord.class);
        example.createCriteria().andIn("signUpUserId", signUpUserIds).andEqualTo("deleted", 0).andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey()).andIsNull("requestId");
        XhyVoucherRecord update = new XhyVoucherRecord();
        update.setRequestId(requestId);
        voucherRecordMapper.updateByExampleSelective(update, example);
    }

    /**
     * 根据requestId更新代金券记录的notifyId
     * @param requestId
     * @param notifyId
     */
    @Override
    public void updateNotifyIdByRequestId(Long requestId, Integer notifyId) {
        Example example = new Example(XhyVoucherRecord.class);
        example.createCriteria().andEqualTo("requestId", requestId).andEqualTo("deleted", 0);
        XhyVoucherRecord record = new XhyVoucherRecord();
        record.setPayNotifyId(notifyId);
        voucherRecordMapper.updateByExampleSelective(record, example);
    }

    /**
     * 报名取消后 恢复代金券次数
     * @param requestId 报名requestId
     * @param optUserId 操作人
     * @param signUpUserIds signUpUser表id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverVoucherRecord(Long requestId, @Nullable List<Long> signUpUserIds, @Nullable Long optUserId) {
        List<XhyVoucherRecord> records = queryRecordByRequestId(requestId, signUpUserIds);
        if (CollUtil.isEmpty(records)) {
            return;
        }
        //根据代金券id分组
        Map<Long, List<XhyVoucherRecord>> recordMap = records.stream().collect(Collectors.groupingBy(XhyVoucherRecord::getVoucherId));
        for (Map.Entry<Long, List<XhyVoucherRecord>> entry : recordMap.entrySet()) {
            Long voucherId = entry.getKey();
            List<XhyVoucherRecord> recordList = entry.getValue();
            //获取本次报名使用的代金券次数
            Integer recoverNum = recordList.stream().map(XhyVoucherRecord::getUseQuantity).filter(Objects::nonNull).reduce(0, Integer::sum);
            //代金券次数恢复
            recoverVoucherQuantity(voucherId, recoverNum);
        }
        //代金券使用记录置为撤销
        updateRecordByRequestId(requestId, VoucherUseStatusEnum.CANCELLED.getKey(), signUpUserIds, optUserId);
    }

    /**
     * 根据requestId查询代金券记录
     * @param requestId
     * @return
     */
    private List<XhyVoucherRecord> queryRecordByRequestId(Long requestId, List<Long> signUpUserIds) {
        Example example = new Example(XhyVoucherRecord.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("requestId", requestId).andEqualTo("deleted", 0).andEqualTo("useStatus", VoucherUseStatusEnum.USED.getKey());
        if (CollUtil.isNotEmpty(signUpUserIds)) {
            criteria.andIn("signUpUserId", signUpUserIds);
        }
        return voucherRecordMapper.selectByExample(example);
    }

    /**
     * 根据requestId查询代金券记录 携带优惠券信息
     * @param requestId
     * @return
     */
    @Override
    public List<VoucherRecordInfo> queryRecordWithVoucherInfo(Long requestId) {
        return voucherRecordMapper.queryRecordWithVoucherInfo(requestId);
    }

    /**
     * 根据requestId更新代金券记录
     * @param requestId
     * @return
     */
    private void updateRecordByRequestId(Long requestId, Integer useStatus, List<Long> signUpUserIds, Long optUserId) {
        Example example = new Example(XhyVoucherRecord.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("requestId", requestId).andEqualTo("deleted", 0);
        if (CollUtil.isNotEmpty(signUpUserIds)) {
            criteria.andIn("signUpUserId", signUpUserIds);
        }
        XhyVoucherRecord record = new XhyVoucherRecord();
        record.setUseStatus(useStatus);
        record.setUpdateUserId(optUserId);
        if (VoucherUseStatusEnum.CANCELLED.getKey() == useStatus) {
            record.setCancelTime(new Date());
        }
        voucherRecordMapper.updateByExampleSelective(record, example);
    }

    /**
     * 恢复代金券使用次数
     */
    private void recoverVoucherQuantity(Long voucherId, Integer recoverNum) {
        voucherMapper.recoverVoucherQuantity(voucherId, recoverNum);
    }
}
