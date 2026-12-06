package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.MemberSignUpStatDto;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.common.enums.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.bo.*;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dao.ZpUserLogDetailMapper;
import com.shy.db.dao.ZpUserModifyLogMapper;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpRequestQuerySupport;
import com.shy.db.spi.activity.ActivityRaceRoundReadSpi;
import com.shy.db.spi.activity.ActivityRoundTableUserBo;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.activity.ActivityTagReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报名用户基础读写子服务实现（自 SignUpUserServiceImpl 拆出）。
 * 承载报名用户主数据读写 + 查询/统计/报表，是各子服务共用的叶子底座。
 */
@Service
public class SignUpUserBasicServiceImpl implements SignUpUserBasicService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpUserBasicServiceImpl.class);
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    // 报名人行级写原语下沉到支撑类（activity 域也直调它，不再经 SignUpUserService 门面，#4049 环1）
    @Autowired
    private SignUpUserWriteSupport signUpUserWriteSupport;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private ActivityTagReadSpi activityTagReadSpi;
    @Autowired
    private ActivityRaceRoundReadSpi activityRaceRoundReadSpi;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Autowired
    private COSClientUtils cosClientUtils;
    // 报名申请读写改走 mapper-only 支撑（#4049 断环：不再注入 SignUpRequestService，消掉 L1→L2 向上依赖）
    @Autowired
    private SignUpRequestQuerySupport signUpRequestQuerySupport;
    @Autowired
    private SignUpRequestWriteSupport signUpRequestWriteSupport;
    // 参会代表（投票人）变更留痕：报名修改日志表与明细表（实体/Mapper 在 member 域，signup 已依赖该模块）
    @Autowired
    private ZpUserModifyLogMapper zpUserModifyLogMapper;
    @Autowired
    private ZpUserLogDetailMapper zpUserLogDetailMapper;

    @Override
    public XhySignUpUser getById(Long id) {
        return signUpUserMapper.selectByPrimaryKey(id);
    }

    @Override
    public XhySignUpUser getByIdAndShId(Long id, Integer shId) {
        if (id == null || shId == null) {
            return null;
        }
        // 按 id + sh_id 查询，避免只凭 signUserId 改动其他协会报名人员
        return signUpUserMapper.selectByPrimaryKeyWithTenant(id, shId);
    }

    @Override
    public List<XhySignUpUser> getByIds(List<Long> ids) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("id", ids);
        List<XhySignUpUser> signUpUsers = signUpUserMapper.selectByExample(example);
        if (signUpUsers.isEmpty()) {
            return signUpUsers;
        }
        List<Long> suIds = signUpUsers.stream().map(XhySignUpUser::getSuId).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpInfo> infoMap = signUpInfoService.getByIds(suIds);
        signUpUsers.forEach(e -> {
            e.setActivityId(infoMap.getOrDefault(e.getSuId(), new XhySignUpInfo()).getSubjectId().intValue());
            e.setSubjectId(infoMap.getOrDefault(e.getSuId(), new XhySignUpInfo()).getSubjectId());
        });
        return signUpUsers;
    }

    @Override
    public XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("suId", suId).andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(-2, 0)).andGreaterThan("requestId", 0);
        example.setOrderByClause("registration_time desc");
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhySignUpUser getUserLastSignUp(Integer shId, Long suId, Long userId) {
        //先查找是否有有效的 报名记录
        XhySignUpUser effectiveUser = getEffectiveUser(shId, suId, userId);
        if (effectiveUser != null) {
            return effectiveUser;
        }
        //如果没有去找最新一条报名记录
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        example.setOrderByClause("registration_time desc");
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Long, Long> getRegisteredUserByIsMember(Integer shId, Long suId, Boolean isMember, Long tagId, Integer status, String activityKeyword, Long agendaId) {
        List<XhySignUpUser> userList = signUpUserMapper.getRegisteredUserByIsMember(shId, suId, isMember, tagId, status, activityKeyword, agendaId);
        return userList.stream().collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getMemberId, (a, b) -> a));
    }

    @Override
    public List<XhySignUpUser> findByUserIds(Integer shId, Long suId, List<Long> userIds) {
        if (userIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("suId", suId).andIn("userId", userIds).andEqualTo("deleted", false);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public List<XhySignUpUser> findByMobiles(Integer shId, Long suId, List<String> mobiles) {
        if (mobiles == null || mobiles.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("suId", suId).andIn("mobile", mobiles).andEqualTo("deleted", false);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public void batchUpdate(List<XhySignUpUser> needUpdates) {
        if (needUpdates.isEmpty()) {
            return;
        }
        signUpUserMapper.batchUpdateSelective(needUpdates);
    }

    @Override
    public Integer updateById(XhySignUpUser signUpUser) {
        // 写实现下沉到 SignUpUserWriteSupport（对外签名不变）
        return signUpUserWriteSupport.updateById(signUpUser);
    }

    @Override
    public int logicDeleteById(Long id) {
        return signUpUserMapper.logicDeleteById(id);
    }

    @Override
    public void setDelegateCompanyName(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        // 代表单位就是报名时选择并落库在 company_id 的单位（直接单位报名整批共用同一个），
        // 与报名表单里的「单位名称」无关：那是报名快照，单位报名时默认就填代表单位名，不能拿来判断。
        List<XhySignUpUser> delegateUsers = signUpUsers.stream().filter(e -> resolveDelegateCompanyId(e) != null).collect(Collectors.toList());
        if (CollUtil.isEmpty(delegateUsers)) {
            return;
        }
        List<Long> companyIds = delegateUsers.stream().map(SignUpUserBasicServiceImpl::resolveDelegateCompanyId).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
        delegateUsers.forEach(e -> {
            XhyCompany company = companyMap.get(resolveDelegateCompanyId(e));
            if (company != null) {
                e.setDelegateCompanyName(company.getCompanyName());
            }
        });
    }

    /**
     * 代表单位 id：新数据落 company_id，老数据 delegate_company 兜底。
     */
    private static Long resolveDelegateCompanyId(XhySignUpUser user) {
        if (user.getCompanyId() != null && user.getCompanyId() > 0) {
            return user.getCompanyId();
        }
        return user.getDelegateCompany() != null && user.getDelegateCompany() > 0 ? user.getDelegateCompany() : null;
    }

    @Override
    public void batchInsert(List<XhySignUpUser> userList) {
        if (!userList.isEmpty()) {
            Map<Long, List<XhySignUpUser>> groups = userList.stream().collect(Collectors.groupingBy(XhySignUpUser::getSuId));
            Map<Long, XhySignUpInfo> infos = signUpInfoService.getByIds(new ArrayList<>(groups.keySet()));
            groups.forEach((suId, users) -> {
                XhySignUpInfo info = infos.get(suId);
                AssertUtils.error(info == null, "报名配置不存在！");
                fillRegistrationProfileSnapshot(info, users);
            });
            signUpUserMapper.batchInsertSelectiveWithoutGeneratedKeys(userList);
        }
    }

    @Override
    public void fillRegistrationProfileSnapshot(XhySignUpInfo info, List<XhySignUpUser> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        for (XhySignUpUser user : users) {
            // 报名答案是本场资料，显式空值也不能被账号档案重新覆盖。
            if (user.getFormAnswers() != null && CollUtil.isNotEmpty(user.getFormAnswers().getAnswers())) {
                Map<String, String> values = user.getFormAnswers().getAnswers().stream().filter(field -> field != null && StrUtil.isNotBlank(field.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, field -> StrUtil.trimToEmpty(field.getAnswer()), (first, last) -> first));
                user.setUsername(values.getOrDefault("username", user.getUsername()));
                user.setMobile(values.getOrDefault("mobile", user.getMobile()));
                user.setCompanyName(values.getOrDefault("companyName", user.getCompanyName()));
                user.setCompanyJob(values.getOrDefault("companyJob", user.getCompanyJob()));
            }
            user.setCompanyName(StrUtil.trimToEmpty(user.getCompanyName()));
            user.setCompanyJob(StrUtil.nullToEmpty(user.getCompanyJob()));
            user.setFirstLetter(StrUtil.isBlank(user.getUsername()) ? "" : PinyinUtil.getFirstLetter(user.getUsername(), ""));
        }
        List<String> names = users.stream().map(XhySignUpUser::getCompanyName).filter(StrUtil::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, Long> companyIds = names.isEmpty() ? Collections.emptyMap() : companyService.getIdMapByCompanyNames(info.getShId(), names);
        Set<Long> memberCompanyIds = new HashSet<>(companyIds.values());
        for (XhySignUpUser user : users) {
            if (Boolean.TRUE.equals(user.getDirectCompanyRegister()) && user.getCompanyId() != null && user.getCompanyId() > 0) {
                memberCompanyIds.add(user.getCompanyId());
            }
        }
        Map<Long, List<XhyMember>> members = memberCompanyIds.isEmpty() ? Collections.emptyMap() : memberService.getByCompanyIds(info.getShId(), new ArrayList<>(memberCompanyIds));
        Integer branchId = null;
        if (Objects.equals(info.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(info.getShId(), info.getSubjectId());
            AssertUtils.error(activity == null, "活动不存在！");
            branchId = activity.getBranchId();
        }
        Integer registrationBranchId = branchId;
        for (XhySignUpUser user : users) {
            Long companyId;
            if (Boolean.TRUE.equals(user.getDirectCompanyRegister()) && user.getCompanyId() != null && user.getCompanyId() > 0) {
                // 直接单位报名：代表单位落到 companyId，companyName 仍是表单单位名称。
                companyId = user.getCompanyId();
            } else {
                companyId = companyIds.getOrDefault(user.getCompanyName(), 0L);
            }
            List<XhyMember> companyMembers = members.getOrDefault(companyId, Collections.emptyList()).stream().filter(member -> Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).filter(member -> registrationBranchId == null || Objects.equals(member.getBranchId(), registrationBranchId)).collect(Collectors.toList());
            XhyMember member = memberService.getNotExpiredMemberId(companyMembers);
            user.setCompanyId(companyId);
            user.setCompanyMemberId(member == null ? 0L : member.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBySubjectIdAndType(Integer shId, Long subjectId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", signUpInfo.getId());
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setUpdateTime(new Date());
        signUpUser.setDeleted(1);
        signUpUserMapper.updateByExampleSelective(signUpUser, example);
        signUpRequestWriteSupport.deleteBySuId(signUpInfo.getId());
        signUpInfoService.delete(signUpInfo.getId());
    }

    @Override
    public XhySignUpUser getByScanCode(String scanCode) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("scanCode", scanCode).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhySignUpUser getRegisterBySuIdAndUserId(Long userId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("userId", userId);
        example.setOrderByClause("create_time desc");
        return signUpUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public boolean getRegisteredUserExist(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExampleLimitOne(example) != null;
    }

    @Override
    public XhySignUpUser searchByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        if (signUpInfo == null) {
            return null;
        }
        XhySignUpUser signUpUser = signUpUserMapper.searchByUsernameAndMobile(shId, username, mobile, signUpInfo.getId());
        if (signUpUser == null) {
            return null;
        }
        List<XhySignUpUser> list = Collections.singletonList(signUpUser);
        activityTagReadSpi.setTagInfo(list);
        return list.get(0);
    }

    @Override
    public XhySignUpUser searchOwnedByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId, Long userId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        if (signUpInfo == null || userId == null || userId <= 0) {
            return null;
        }
        XhySignUpUser signUpUser = signUpUserMapper.searchOwnedByUsernameAndMobile(shId, username, mobile, signUpInfo.getId(), userId);
        if (signUpUser == null) {
            return null;
        }
        activityTagReadSpi.setTagInfo(Collections.singletonList(signUpUser));
        return signUpUser;
    }

    @Override
    public List<XhySignUpUser> findByUserIdAndSuIds(Integer shId, Long userId, List<Long> suIds) {
        if (suIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andIn("suId", suIds).andEqualTo("deleted", false);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public void updateExpireTime(Long signUserId, Date expireTime) {
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setExpireTime(expireTime);
        signUpUser.setId(signUserId);
        signUpUser.setUpdateTime(new Date());
        signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
    }

    @Override
    public void updateReminder(List<Long> id, String reminder) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andIn("id", id).andEqualTo("deleted", 0);
        XhySignUpUser activityUser = new XhySignUpUser();
        activityUser.setReminder(reminder);
        signUpUserMapper.updateByExampleSelective(activityUser, example);
    }

    @Override
    public void updateAdminNote(List<Long> id, String note) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andIn("id", id).andEqualTo("deleted", 0);
        XhySignUpUser activityUser = new XhySignUpUser();
        activityUser.setAdminNote(note);
        signUpUserMapper.updateByExampleSelective(activityUser, example);
    }

    // ===================== 查询 / 统计 / 报表 =====================
    @Override
    public List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo) {
        List<XhySignUpUser> signUpUserList = signUpUserMapper.getActivityUserList(searchBo);
        setDelegateCompanyName(signUpUserList);
        return signUpUserList;
    }

    @Override
    public int getRegistrationNum(Integer shId, Long suId) {
        return signUpUserMapper.getRegistrationNum(shId, suId);
    }

    @Override
    public int getRegistrationCompanyNum(Integer shId, Long suId) {
        return signUpUserMapper.getRegistrationCompanyNum(shId, suId);
    }

    @Override
    public int getCancelUserCount(Integer shId, Long suId) {
        return signUpUserMapper.getCancelUserCount(shId, suId);
    }

    @Override
    public Map<Long, Long> getRegisteredUserIds(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0).andEqualTo("shId", shId).andGreaterThanOrEqualTo("registrationStatus", 1);
        example.selectProperties("userId", "memberId");
        return signUpUserMapper.selectByExample(example).stream().filter(e -> e.getUserId() != null && e.getUserId() > 0).collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getMemberId, (a, b) -> a));
    }

    @Override
    public List<XhySignUpUser> getRegisteredList(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public List<XhySignUpUser> getRegisteredList(Integer shId, Long suId, Long groupId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("groupId", groupId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public List<XhySignUpUser> getAgentList(Long suId, Long userId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("registrationId", userId).andEqualTo("deleted", 0).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("suId", suId);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public int getIncrease(Long suId, Date lastTime) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("suId", suId).andBetween("registrationTime", lastTime, new Date());
        return signUpUserMapper.selectCountByExample(example);
    }

    @Override
    public Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds) {
        Map<Long, Integer> map = new HashMap<>();
        if (suIds == null || suIds.isEmpty()) {
            return map;
        }
        //获取所有报名请求信息
        Map<Long, List<XhySignUpRequest>> requestMap = signUpRequestQuerySupport.getRequestBySuIds(shId, suIds);
        //获取费用信息
        List<Long> requestIds = requestMap.values().stream().flatMap(Collection::stream).map(XhySignUpRequest::getId).distinct().collect(Collectors.toList());
        Map<Long, BigDecimal> totalFeeMap = signUpRequestQuerySupport.getTotalFeeByRequestId(requestIds);
        //获取已报名数量
        return requestMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> getEffectiveCount(e.getValue(), totalFeeMap)));
    }

    /**
     * 获取有效报名数量
     */
    private Integer getEffectiveCount(List<XhySignUpRequest> requestList, Map<Long, BigDecimal> totalFeeMap) {
        int count = 0;
        for (XhySignUpRequest request : requestList) {
            //取消和拒绝申请的不计入总数
            if (request.getCancelStatus() == 1 || request.getAuditStatus() == SignUpAuditStatusEnum.REJECT.getType()) {
                continue;
            }
            BigDecimal fee = totalFeeMap.getOrDefault(request.getId(), BigDecimal.ZERO);
            //分两种情况考虑
            //1.报名有费用
            if (fee.compareTo(BigDecimal.ZERO) > 0) {
                //有支付金额不管审核状态都计入总数
                count += request.getBuyNum();
            } else 
            //2.免费报名
            if (request.getAuditStatus() == SignUpAuditStatusEnum.APPROVE.getType()) {
                //免费的报名需要审核通过才计入总数
                count += request.getBuyNum();
            }
        }
        return count;
    }

    @Override
    public int getEffectiveRegisterAlreadyNum(Integer shId, Long suId, Integer signUpType) {
        Map<Long, Integer> numMap = getRegisterAlreadyNum(shId, Collections.singletonList(suId));
        int registrationAlready = numMap.getOrDefault(suId, 0);
        // 培训要排除「报名人都已过期」的历史报名请求的占位：报名过期后允许重新报名，
        // 过期记录不能再挤占人数上限（其他报名类型不参与这段扣减，口径不变）
        if (!Objects.equals(signUpType, SignUpTypeEnum.TRAINING.getType())) {
            return registrationAlready;
        }
        return registrationAlready - countExpiredTrainingReservedNum(shId, suId);
    }

    /**
     * 统计培训中「已过期」的报名请求占掉的名额（用于从已报名人数里扣掉）。
     * <p>
     * 培训人数上限走 {@link #getRegisterAlreadyNum}，它按报名请求的 buy_num 求和、不看有效期，
     * 所以要先找出「报名人都已过期」的请求，再把它们的 buy_num 扣掉，口径才与它一致。
     * 只要请求下还有一人未过期就仍算有效报名，不扣减；expire_time 为空表示不过期。
     */
    private int countExpiredTrainingReservedNum(Integer shId, Long suId) {
        List<XhySignUpUser> successUsers = signUpUserMapper.selectByExample(expiredTrainingReservedExample(shId, suId));
        Map<Long, List<XhySignUpUser>> userMapByRequest = successUsers.stream().filter(e -> e.getRequestId() != null && e.getUserId() != null).collect(Collectors.groupingBy(XhySignUpUser::getRequestId));
        Set<Long> expiredRequestIds = userMapByRequest.entrySet().stream().filter(entry -> entry.getValue().stream().allMatch(e -> e.getExpireTime() != null && e.getExpireTime().before(new Date()))).map(Map.Entry::getKey).collect(Collectors.toSet());
        if (expiredRequestIds.isEmpty()) {
            return 0;
        }
        // 过期请求同样按 suId 取报名申请（只查未删除），与 getRegisterAlreadyNum 的取数口径保持一致
        List<XhySignUpRequest> requests = signUpRequestQuerySupport.getRequestBySuIds(shId, Collections.singletonList(suId)).getOrDefault(suId, Collections.emptyList());
        return requests.stream().filter(e -> expiredRequestIds.contains(e.getId())).mapToInt(e -> e.getBuyNum() == null ? 0 : e.getBuyNum()).sum();
    }

    /**
     * 培训下「报名成功」的报名人行（含过期），用于按 {@code request_id} 聚合判断请求是否已全部过期。
     */
    private ZPExample expiredTrainingReservedExample(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("deleted", 0).andIn("registrationStatus", Arrays.asList(RegistrationStatusEnum.SUCCESS.getStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())).andGreaterThan("requestId", 0);
        example.selectProperties("requestId", "userId", "expireTime");
        return example;
    }

    @Override
    public List<ZpActivityUserListForReport> getUserListForReport(SignUpSearchBo searchBo) {
        List<ZpActivityUserListForReport> list = signUpUserMapper.selectUserListForReport(searchBo);
        activityTagReadSpi.setTagInfo(list);
        memberUserService.disposeJobName(searchBo.getShId(), list);
        return list;
    }

    @Override
    public Map<Long, Integer> getActivityRegisterSuccessCount(int shId, List<Long> suIds) {
        List<ActivityRegisterCountBo> registerCountBos = signUpUserMapper.getActivityRegisterSuccessCount(shId, suIds);
        return registerCountBos.stream().collect(Collectors.toMap(ActivityRegisterCountBo::getSuId, ActivityRegisterCountBo::getRegisterCount));
    }

    @Override
    public List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId, Integer page, Integer limit) {
        if (registrationStatus == 1) {
            // 已报名（拆分查询）：① 按公司聚合报名/签到时间（结果集=参与单位数，不能分页）
            // ② 按公司id批量取单位会员行（分页查询）→ 再回填时间
            List<CompanyMembersBo> registeredTimes = signUpUserMapper.getRegisteredCompanyTimes(shId, suId);
            if (CollUtil.isEmpty(registeredTimes)) {
                // 本次活动还没有任何人报名，直接返回空页（同时避免生成空的 IN 列表）
                return new ArrayList<>();
            }
            List<Long> companyIds = registeredTimes.stream().map(CompanyMembersBo::getCompanyId).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollUtil.isEmpty(companyIds)) {
                return new ArrayList<>();
            }
            // 分页只作用于下面这条会员行查询：上面的集合查询必须早于 startPage 执行，
            // 否则 PageHelper 的 ThreadLocal 会被集合查询先消费掉，导致分页静默错位
            PageHelper.startPage(page, limit);
            List<CompanyMembersBo> members = signUpUserMapper.getCompanyMembersByCompanyIds(shId, suId, companyIds, jobId, branchId);
            Map<Long, CompanyMembersBo> timeMap = registeredTimes.stream().filter(e -> e.getCompanyId() != null).collect(Collectors.toMap(CompanyMembersBo::getCompanyId, e -> e, (a, b) -> a));
            members.forEach(e -> {
                CompanyMembersBo time = timeMap.get(e.getCompanyId());
                if (time == null) {
                    return;
                }
                // 同一单位多人报名时取最早时间（口径见 getRegisteredCompanyTimes 的 min 聚合）
                e.setRegistrationTime(time.getRegistrationTime());
                e.setCheckTime(time.getCheckTime());
                e.setCheckOutTime(time.getCheckOutTime());
            });
            return members;
        }
        // 未报名（拆分查询）：先取"已报名单位"集合，再以参数形式排除（NOT IN）；
        // 集合查询必须早于 startPage；无 user 的单位不参与排除（没有 user 同样属于未报名）
        List<Long> registeredCompanyIds = signUpUserMapper.getRegisteredCompanyIds(shId, suId);
        PageHelper.startPage(page, limit);
        return signUpUserMapper.getUnRegisterCompanyMembers(shId, jobId, branchId, registeredCompanyIds);
    }

    @Override
    public List<Long> getActUserByChannelSource(Integer shId, Long suId, String channelSource) {
        return signUpUserMapper.getActUserByChannelSource(shId, suId, channelSource);
    }

    @Override
    public List<XhySignUpUser> getSignUpSucess(Long requestId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("requestId", requestId).andEqualTo("registrationStatus", RegistrationStatusEnum.SUCCESS.getStatus()).andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public Map<Long, List<XhySignUpUser>> findSignUpSucUserBySuIds(Integer shId, List<Long> suIds) {
        if (shId == null || CollUtil.isEmpty(suIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.and().andEqualTo("shId", shId).andIn("suId", suIds).andIn("registrationStatus", Arrays.asList(RegistrationStatusEnum.SUCCESS.getStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())).andEqualTo("deleted", false);
        List<XhySignUpUser> signUpUserList = signUpUserMapper.selectByExample(example);
        //去除掉已失效的报名人员
        List<Long> userIds = signUpUserList.stream().map(XhySignUpUser::getUserId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIds(userIds);
        return signUpUserList.stream().filter(e -> e.getUserId() != null && userMap.containsKey(e.getUserId())).collect(Collectors.groupingBy(XhySignUpUser::getSuId));
    }

    @Override
    public Map<String, Object> getSignUsersByCompanyName(Long suId, String companyName, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        PageHelper.startPage(page, size);
        List<XhySignUpUser> userList = signUpUserMapper.getSignUsersByCompanyName(suId, companyName);
        Map<String, Object> map = new HashMap<>(2);
        setDelegateCompanyName(userList);
        map.put("list", userList);
        map.put("subjectId", signUpInfo.getSubjectId());
        map.put("formId", signUpInfo.getFormId());
        map.put("total", ((int) PageInfo.of(userList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getAgendaUsers(Long suId, Long agendaId, Long groupId, Integer page, Integer size, String sortBy) {
        PageHelper.startPage(page, size);
        List<AgendaUserVo> agendaUsers = signUpUserMapper.getAgendaUsers(suId, agendaId, groupId, sortBy);
        Map<String, Object> map = new HashMap<>(2);
        // 第三方赛事活动的特殊处理
        setRaceMatchInfo(suId, groupId, agendaUsers);
        map.put("total", ((int) PageInfo.of(agendaUsers).getTotal()));
        map.put("list", agendaUsers);
        return map;
    }

    /**
     * 第三方赛事活动设置特殊信息
     */
    private void setRaceMatchInfo(Long suId, Long groupId, List<AgendaUserVo> agendaUsers) {
        if (suId == null || groupId == null || agendaUsers == null) {
            return;
        }
        XhySignUpInfo signUpInfoById = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfoById == null || !Objects.equals(signUpInfoById.getType(), SubjectEnum.ACTIVITY.getSubjectType())) {
            return;
        }
        List<Long> userIds = agendaUsers.stream().map(AgendaUserVo::getUserId).filter(Objects::nonNull).collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        List<ActivityRoundTableUserBo> tableUserList = activityRaceRoundReadSpi.getActivityMatchTableUserList(signUpInfoById.getShId(), signUpInfoById.getSubjectId().intValue(), groupId, userIds);
        if (tableUserList == null || tableUserList.isEmpty()) {
            return;
        }
        Map<Long, ActivityRoundTableUserBo> userIdMapTableUser = tableUserList.stream().collect(Collectors.toMap(ActivityRoundTableUserBo::getUserId, e -> e, (a, b) -> a));
        for (AgendaUserVo eachAgendaUser : agendaUsers) {
            ActivityRoundTableUserBo tableUser = userIdMapTableUser.getOrDefault(eachAgendaUser.getUserId(), null);
            if (tableUser == null) {
                continue;
            }
            eachAgendaUser.setUserNo(tableUser.getUserNo());
        }
    }

    @Override
    public Map<String, Object> getModifyLogs(Integer shId, Long suId, String username, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>();
        PageHelper.startPage(page, size);
        List<ZpUserModifyLog> modifyLogList = signUpUserMapper.getModifyLogs(shId, suId, username);
        map.put("modifyLogList", modifyLogList);
        map.put("total", ((int) PageInfo.of(modifyLogList).getTotal()));
        return map;
    }

    @Override
    public List<MemberLatestUpdateVo> getUserLatestUpdate(Integer shId, Long userId) {
        return signUpUserMapper.getUserLatestUpdate(shId, userId);
    }

    @Override
    public List<MemberSignUpStatDto> memberSignUpStat(Integer shId, Integer type, Date startTime, Date endTime) {
        // 单位次数：company_member_id>0 用本场会籍；=0 只在 company_id 的活动分支上回找（含过期），不回总会。
        // 历史 NULL 用报名 member_id 的单位会籍；挂不上再用 company_id，仍没有才读 delegate_company。
        return signUpUserMapper.memberDelegateSignUpStat(shId, type, startTime, endTime);
    }

    @Override
    public Integer statSignUpData(Integer shId, String startDate, String endDate) {
        return signUpUserMapper.statSignUpData(shId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> statSignUpDataList(Integer shId, Date startDate, Date endDate) {
        return signUpUserMapper.statSignUpDataList(shId, startDate, endDate);
    }

    @Override
    public String exportSignUpMember(ActivityMemberExportDto activityMemberExportDto) {
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(activityMemberExportDto.getShId(), Long.valueOf(activityMemberExportDto.getActivityId()));
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(Long.valueOf(activityMemberExportDto.getActivityId()), 1);
        if (activityMemberExportDto.getExportMemberType() == 1) {
            return exportPersonalMemberSignInfo(activityMemberExportDto.getShId(), activity, signUpInfo.getId());
        } else {
            return exportCompanyMemberSignInfo(activityMemberExportDto.getShId(), activity, signUpInfo.getId());
        }
    }

    @Override
    public List<CompanySignStatBo> getCompanySignStat(Integer shId, Long suId, String keyword, Integer jobId, Integer page, Integer limit) {
        // 聚合查询即分页查询：PageHelper 在这里只作用于下面这条聚合 SQL，回填会籍是后续的非分页查询
        PageHelper.startPage(page, limit);
        return queryCompanySignStatWithCompanyInfo(shId, suId, keyword, jobId);
    }

    @Override
    public List<CompanySignStatBo> getCompanySignStatForExport(Integer shId, Long suId, String keyword, Integer jobId) {
        return queryCompanySignStatWithCompanyInfo(shId, suId, keyword, jobId);
    }

    @Override
    public List<XhySignUpUser> getCompanySignUsers(Integer shId, Long suId, List<Long> companyIds) {
        if (CollUtil.isEmpty(companyIds)) {
            return new ArrayList<>(0);
        }
        return signUpUserMapper.getCompanySignUsers(shId, suId, companyIds);
    }

    /**
     * 单位视图聚合 + 单位会籍回填（会员等级、管理员）。
     * <p>聚合 SQL 只查报名记录表，绝不 join 会籍，避免同一单位多条会籍把报名人数放大。</p>
     */
    private List<CompanySignStatBo> queryCompanySignStatWithCompanyInfo(Integer shId, Long suId, String keyword, Integer jobId) {
        List<CompanySignStatBo> statList = signUpUserMapper.getCompanySignStat(shId, suId, StrUtil.trimToNull(keyword), jobId);
        if (CollUtil.isEmpty(statList)) {
            return statList;
        }
        List<Long> companyIds = statList.stream().map(CompanySignStatBo::getCompanyId).filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(companyIds)) {
            return statList;
        }
        // 同一单位可能有多条会籍（如「理事」+「会员」）：会员等级全部拼接展示，管理员取 sort_order 最小的那条
        Map<Long, List<CompanySignStatBo>> memberMap = signUpUserMapper.getCompanyJobsByCompanyIds(shId, companyIds).stream().filter(item -> item.getCompanyId() != null).collect(Collectors.groupingBy(CompanySignStatBo::getCompanyId, LinkedHashMap::new, Collectors.toList()));
        for (CompanySignStatBo stat : statList) {
            List<CompanySignStatBo> memberInfos = memberMap.get(stat.getCompanyId());
            if (CollUtil.isEmpty(memberInfos)) {
                continue;
            }
            // 会员等级去重后拼接（SQL 已按 sort_order 升序，拼接顺序即等级顺序）
            String jobNames = memberInfos.stream().map(CompanySignStatBo::getJobName).filter(StrUtil::isNotBlank).distinct().collect(Collectors.joining(","));
            stat.setJobName(StrUtil.isBlank(jobNames) ? null : jobNames);
            stat.setAdminId(memberInfos.get(0).getAdminId());
        }
        return statList;
    }

    @Override
    public String exportCompanySignStat(ActivityCompanyStatExportDto exportDto) {
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(exportDto.getShId(), Long.valueOf(exportDto.getActivityId()));
        AssertUtils.error(activity == null, "活动不存在！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(Long.valueOf(exportDto.getActivityId()), SignUpTypeEnum.ACTIVITY.getType());
        AssertUtils.error(signUpInfo == null, "报名配置不存在！");
        // 与列表同源同筛选：只看已报名单位（company_id > 0），不分页
        List<CompanySignStatBo> statList = queryCompanySignStatWithCompanyInfo(exportDto.getShId(), signUpInfo.getId(), exportDto.getKeyword(), exportDto.getJobId());
        List<CompanySignStatExportInfo> excelRows = 
        // 无单位会籍 = 非会员单位，与列表文案保持一致
        statList.stream().map(stat -> {
            CompanySignStatExportInfo row = new CompanySignStatExportInfo();
            row.setCompanyId(stat.getCompanyId());
            row.setCompanyName(stat.getCompanyName());
            row.setJobName(StrUtil.isBlank(stat.getJobName()) ? "非会员" : stat.getJobName());
            row.setRegisterNum(stat.getRegisterNum());
            row.setRegistrationTime(formatDateTime(stat.getRegistrationTime()));
            row.setCheckTime(formatDateTime(stat.getCheckTime()));
            row.setAdminName(stat.getAdminName());
            return row;
        }).collect(Collectors.toList());
        byte[] excel = ExcelUtils.writeExcel(excelRows, "单位报名统计", null, CompanySignStatExportInfo.class);
        return cosClientUtils.uploadFile(excel, exportDto.getShId(), activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 导出用时间格式化：空值输出空串，避免 Excel 里出现空日期列格式异常。
     */
    private String formatDateTime(Date date) {
        return date == null ? "" : cn.hutool.core.date.DateUtil.formatDateTime(date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateCompanyDelegateSignUp(Integer shId, Long suId, Long companyId, Long signUpUserId, Boolean delegate, String opName) {
        XhySignUpUser target = signUpUserMapper.selectByPrimaryKey(signUpUserId);
        if (target == null) {
            return null;
        }
        // 同单位当前有效代表（用于替换提示与日志改前值）
        List<XhySignUpUser> currentDelegates = selectCompanyDelegates(shId, suId, companyId);
        XhySignUpUser otherDelegate = currentDelegates.stream().filter(user -> !Objects.equals(user.getId(), signUpUserId)).findFirst().orElse(null);
        if (!Boolean.TRUE.equals(delegate)) {
            // 取消代表：本来就不是代表时直接返回（幂等，不写日志）
            if (!Boolean.TRUE.equals(target.getCompanyDelegateSignUp())) {
                return null;
            }
            signUpUserMapper.updateByPrimaryKeySelective(buildDelegatePatch(signUpUserId, false));
            writeDelegateModifyLog(shId, signUpUserId, target.getUsername(), null, opName);
            return target.getUsername();
        }
        // 设为代表：已经是唯一代表时直接返回（幂等，不写日志）
        if (Boolean.TRUE.equals(target.getCompanyDelegateSignUp()) && otherDelegate == null) {
            return null;
        }
        if (CollUtil.isNotEmpty(currentDelegates)) {
            // 先清同单位代表（一条 SQL，不循环），再置位，保证同单位只有一个代表
            ZPExample example = new ZPExample(XhySignUpUser.class);
            example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("companyId", companyId).andEqualTo("companyDelegateSignUp", true).andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(-2, 0));
            signUpUserMapper.updateByExampleSelective(buildDelegatePatch(null, false), example);
        }
        signUpUserMapper.updateByPrimaryKeySelective(buildDelegatePatch(signUpUserId, true));
        // 并发兜底：同一单位出现多个代表时整体回滚
        if (selectCompanyDelegates(shId, suId, companyId).size() > 1) {
            throw new ValidateException("该单位参会代表数据异常，请刷新后重试！");
        }
        writeDelegateModifyLog(shId, signUpUserId, otherDelegate == null ? null : otherDelegate.getUsername(), target.getUsername(), opName);
        return otherDelegate == null ? null : otherDelegate.getUsername();
    }

    /**
     * 同单位有效参会代表（未取消、未拒绝）。
     */
    private List<XhySignUpUser> selectCompanyDelegates(Integer shId, Long suId, Long companyId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("companyId", companyId).andEqualTo("companyDelegateSignUp", true).andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(-2, 0));
        return signUpUserMapper.selectByExample(example);
    }

    /**
     * 只更新参会代表标记的补丁对象（null id 用于批量更新）。
     */
    private XhySignUpUser buildDelegatePatch(Long id, boolean delegate) {
        XhySignUpUser patch = new XhySignUpUser();
        patch.setId(id);
        patch.setCompanyDelegateSignUp(delegate);
        patch.setUpdateTime(new Date());
        return patch;
    }

    /**
     * 写「报名修改日志」：type=5 修改报名信息 + 明细「参会代表 改前→改后」。
     * <p>与代表变更同事务，日志写失败则整体回滚。</p>
     */
    private void writeDelegateModifyLog(Integer shId, Long signUpUserId, String oldName, String newName, String opName) {
        Date now = new Date();
        Long logId = SequenceUtils.getLongSequence();
        ZpUserModifyLog modifyLog = new ZpUserModifyLog();
        modifyLog.setId(logId);
        modifyLog.setShId(shId);
        modifyLog.setSubjectId(signUpUserId);
        modifyLog.setContent("修改报名信息");
        modifyLog.setType(5);
        modifyLog.setHasDetail(1);
        modifyLog.setDeleted(0);
        modifyLog.setCreateUser(opName);
        modifyLog.setCreateTime(now);
        modifyLog.setUpdateTime(now);
        zpUserModifyLogMapper.insertSelective(modifyLog);
        ZpUserLogDetail detail = new ZpUserLogDetail();
        detail.setId(SequenceUtils.getLongSequence());
        detail.setShId(shId);
        detail.setLogId(logId);
        detail.setFieldName("参会代表");
        detail.setOldValue(oldName == null ? "" : oldName);
        detail.setNewValue(newName == null ? "" : newName);
        detail.setDeleted(0);
        detail.setCreateUser(opName);
        detail.setCreateTime(now);
        detail.setUpdateTime(now);
        zpUserLogDetailMapper.insertSelective(detail);
    }

    private List<XhySignUpUser> getRegistrationSucUser(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andEqualTo("deleted", 0).andEqualTo("registrationStatus", 1);
        return signUpUserMapper.selectByExample(example);
    }

    private String exportCompanyMemberSignInfo(Integer shId, ActivitySignUpBo activity, Long suId) {
        List<CompanyMemberSignUpInfo> companyMembers = memberService.getCompanyMembers(shId, activity.getBranchId());
        List<CompanyMemberSignUpInfo> registerNumGroupByCompany = signUpUserMapper.getRegisterNumGroupByCompany(shId, suId, activity.getBranchId());
        List<CompanyMemberSignUpInfo> checkNumGroupByCompany = signUpUserMapper.getCheckNumGroupByCompany(shId, suId, activity.getBranchId());
        Map<Long, Integer> legacyRegisterMap = registerNumGroupByCompany.stream().filter(e -> e.getMemberId() == null).collect(Collectors.toMap(CompanyMemberSignUpInfo::getCompanyId, CompanyMemberSignUpInfo::getRegisterNum));
        Map<Long, Integer> legacyCheckMap = checkNumGroupByCompany.stream().filter(e -> e.getMemberId() == null).collect(Collectors.toMap(CompanyMemberSignUpInfo::getCompanyId, CompanyMemberSignUpInfo::getCheckNum));
        Map<Long, CompanyMemberSignUpInfo> memberRegisterMap = registerNumGroupByCompany.stream().filter(e -> e.getMemberId() != null && e.getMemberId() > 0).collect(Collectors.toMap(CompanyMemberSignUpInfo::getMemberId, e -> e));
        Map<Long, Integer> memberCheckMap = checkNumGroupByCompany.stream().filter(e -> e.getMemberId() != null && e.getMemberId() > 0).collect(Collectors.toMap(CompanyMemberSignUpInfo::getMemberId, CompanyMemberSignUpInfo::getCheckNum));
        Set<Long> currentMemberIds = companyMembers.stream().map(CompanyMemberSignUpInfo::getMemberId).collect(Collectors.toSet());
        // 本场曾以单位会员身份报名的记录，不能因后来退会而从导出中消失。
        memberRegisterMap.values().stream().filter(e -> !currentMemberIds.contains(e.getMemberId())).forEach(companyMembers::add);
        companyMembers = companyMembers.stream().peek(e -> {
            CompanyMemberSignUpInfo registered = memberRegisterMap.get(e.getMemberId());
            int registerNum = registered == null ? 0 : registered.getRegisterNum();
            e.setRegisterNum(registerNum + legacyRegisterMap.getOrDefault(e.getCompanyId(), 0));
            e.setCheckNum(memberCheckMap.getOrDefault(e.getMemberId(), 0) + legacyCheckMap.getOrDefault(e.getCompanyId(), 0));
            if (registered != null) {
                e.setCompanyName(registered.getCompanyName());
            }
        }).sorted(Comparator.comparingInt(CompanyMemberSignUpInfo::getRegisterNum).thenComparingInt(CompanyMemberSignUpInfo::getCheckNum).reversed().thenComparingInt(CompanyMemberSignUpInfo::getSortOrder)).collect(Collectors.toList());
        byte[] excel = ExcelUtils.writeExcel(companyMembers, "单位会员报名统计", null, CompanyMemberSignUpInfo.class);
        return cosClientUtils.uploadFile(excel, shId, activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String exportPersonalMemberSignInfo(Integer shId, ActivitySignUpBo activity, Long suId) {
        List<PersonalMemberSignUpInfo> personalMembers = memberService.getPersonalMembers(shId, activity.getBranchId());
        List<XhySignUpUser> effectiveUser = getRegistrationSucUser(shId, suId);
        Map<Long, XhySignUpUser> signUpUserMap = effectiveUser.stream().collect(Collectors.toMap(XhySignUpUser::getUserId, e -> e, (a, b) -> a));
        personalMembers.forEach(e -> {
            XhySignUpUser signUpUser = signUpUserMap.getOrDefault(e.getUserId(), new XhySignUpUser());
            e.setRegisterTime(signUpUser.getRegistrationTime());
            e.setCheckTime(signUpUser.getCheckTime());
        });
        byte[] excel = ExcelUtils.writeExcel(personalMembers, "个人会员报名统计", null, PersonalMemberSignUpInfo.class);
        return cosClientUtils.uploadFile(excel, shId, activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> getList4Mina(Integer shId, Long activityId, Integer page, Integer limit) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId);
        PageHelper.startPage(page, limit);
        List<XhySignUpUser> signUpUserList = signUpUserMapper.getList4Mina(shId, signUpInfo.getId());
        activityTagReadSpi.setTagInfo(signUpUserList);
        memberUserService.disposeJobName(shId, signUpUserList, true);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", signUpUserList);
        map.put("count", ((int) PageInfo.of(signUpUserList).getTotal()));
        return map;
    }
}
