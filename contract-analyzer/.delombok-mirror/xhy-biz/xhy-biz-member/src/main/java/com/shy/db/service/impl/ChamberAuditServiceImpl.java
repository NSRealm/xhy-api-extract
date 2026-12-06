package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.ChamberAuditEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.db.enums.BranchTypeEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChamberAuditServiceImpl implements ChamberAuditService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChamberAuditServiceImpl.class);
    @Autowired
    private TkChamberMapper chamberMapper;
    @Resource
    private ZpChamberAuditMapper auditMapper;
    @Resource
    private TKJobMapper jobMapper;
    @Autowired
    private TkChamberBranchMapper chamberBranchMapper;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;
    @Resource
    private SupplyDemandTagService sdTagService;
    @Autowired
    private SettleNotificationService settleNotificationService;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private ChamberConfigService chamberConfigService;

    /**
     * 提交审核
     */
    @Override
    public void insertChamberAudit(ZpChamberAudit audit) {
        ZpChamberAudit exist = isAudit(audit.getShId(), audit.getChamberName());
        //如果这个记录的审核状态是未审核，那么就抛错。防止重复提交
        if (exist != null && exist.getAudit().equals(ChamberAuditEnum.NOT_AUDIT.getType())) {
            throw new ValidateException("您已经提交审核了！请等待审核结果");
        }
        TkChamberBranch existBranch = doesChamberNameExist(audit.getShId(), audit.getChamberName());
        if (existBranch != null) {
            throw new ValidateException("该商会已经入驻进来了！");
        }
        Date now = new Date();
        if (exist != null && exist.getAudit().equals(ChamberAuditEnum.NOT_PASS.getType())) {
            exist.setAudit(ChamberAuditEnum.NOT_AUDIT.getType());
            exist.setCreateUser(audit.getCreateUser());
            exist.setUpdateTime(now);
            auditMapper.updateByPrimaryKeySelective(exist);
        } else {
            audit.setId(SequenceUtils.getLongSequence());
            audit.setCreateTime(now);
            audit.setUpdateTime(now);
            auditMapper.insertSelective(audit);
        }
        settleNotificationService.sendSettleToAdmin(audit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addChamberTag(Integer branchId, Integer shId, String chamberTagIds, String chamberTags, String branchClass) {
        if (chamberTagIds == null) {
            return;
        }
        //入驻商会加上商会标签
        TkChamberBranch branch = new TkChamberBranch();
        branch.setId(branchId);
        branch.setTags(chamberTags);
        branch.setBranchClass(branchClass);
        chamberBranchMapper.updateByPrimaryKeySelective(branch);
        //将入驻商会和标签表之间相关联
        sdTagService.addSdTags(chamberTagIds, branchId.longValue(), shId);
    }

    /**
     * 获取审核列表
     */
    @Override
    public Map<String, Object> getChamberAuditList(Integer status, Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpChamberAudit.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (status != null) {
            criteria.andEqualTo("audit", status);
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpChamberAudit> auditList = auditMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", auditList);
        map.put("total", ((int) PageInfo.of(auditList).getTotal()));
        return map;
    }

    /**
     * 分会简介编辑
     *
     * @param chamberBranch
     */
    @Override
    public void updateIntroductionById(TkChamberBranch chamberBranch) {
        chamberBranchMapper.updateByPrimaryKeySelective(chamberBranch);
    }

    /**
     * 获取分会详情
     */
    @Override
    public TkChamberBranch detail(Integer branchId) {
        TkChamberBranch chamberBranch = chamberBranchMapper.selectByPrimaryKey(branchId);
        List<Integer> branchIds = new ArrayList<>(1);
        branchIds.add(branchId);
        List<Map<String, Object>> presidentMapList = chamberBranchMapper.getPresidentInfoByShId(chamberBranch.getShId(), branchIds);
        if (presidentMapList.size() != 0) {
            chamberBranch.setPresident(presidentMapList.get(0).get("username").toString());
            chamberBranch.setPresidentUnit(presidentMapList.get(0).get("companyName").toString());
        }
        return chamberBranch;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long auditId, Integer status, String classificationIds, String chamberTags, String branchClass, Integer shId) {
        // 用行锁把“查未审核 -> 更新”串行化，避免多请求同时通过状态检查
        ZpChamberAudit audit = auditMapper.selectByIdAndShIdForUpdate(auditId, shId);
        if (audit == null || Boolean.TRUE.equals(audit.getDeleted())) {
            throw new ValidateException("入驻申请不存在！");
        }
        audit(auditId, status, classificationIds, chamberTags, branchClass);
    }

    /**
     * 获取审核详情
     */
    @Override
    public ZpChamberAudit detail(Long id) {
        return auditMapper.selectByPrimaryKey(id);
    }

    @Override
    public ZpChamberAudit detail(Long id, Integer shId) {
        ZpChamberAudit audit = auditMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (audit == null || Boolean.TRUE.equals(audit.getDeleted())) {
            throw new ValidateException("入驻申请不存在！");
        }
        return audit;
    }

    @Override
    public Integer getNoAuditNum(Integer shId) {
        ZPExample chamberAudit = new ZPExample(ZpChamberAudit.class);
        chamberAudit.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("audit", ChamberAuditEnum.NOT_AUDIT.getType());
        return auditMapper.selectCountByExample(chamberAudit);
    }

    /**
     * 审核
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long auditId, Integer status, String classificationIds, String chamberTags, String branchClass) {
        ZpChamberAudit isAudit = auditMapper.selectByPrimaryKey(auditId);
        if (isAudit == null) {
            throw new ValidateException("该入驻记录存在异常，数据丢失了，请联系开发人员进行查看");
        }
        if (!Objects.equals(isAudit.getAudit(), ChamberAuditEnum.NOT_AUDIT.getType())) {
            throw new ValidateException("该入驻记录已经被审核了！请刷新页面查看");
        }
        // 条件更新兜底并发：只有仍处于未审核状态时才能推进，避免 Redis 幂等锁过期后重复审核
        ZpChamberAudit auditUpdate = new ZpChamberAudit();
        auditUpdate.setAudit(status);
        ZPExample auditExample = new ZPExample(ZpChamberAudit.class);
        auditExample.or().andEqualTo("id", auditId).andEqualTo("shId", isAudit.getShId()).andEqualTo("audit", ChamberAuditEnum.NOT_AUDIT.getType()).andEqualTo("deleted", 0);
        int updated = auditMapper.updateByExampleSelective(auditUpdate, auditExample);
        if (updated != 1) {
            throw new ValidateException("该入驻记录已经被审核了！请刷新页面查看");
        }
        // 条件更新成功后同步内存对象，后续通知使用本次审核结果
        isAudit.setAudit(status);
        Long userId;
        //如果审核通过，则生成商会、人员记录
        if (status.equals(ChamberAuditEnum.PASS.getType())) {
            //加入入驻商会记录
            TkChamberBranch chamberBranch = new TkChamberBranch();
            chamberBranch.setShId(isAudit.getShId());
            chamberBranch.setBranchName(isAudit.getChamberName());
            chamberBranch.setBranchLogo(isAudit.getLogo());
            chamberBranch.setBranchType(BranchTypeEnum.SETTLED_IN.getType());
            chamberBranch.setBranchAddress(isAudit.getAddress());
            chamberBranch.setBranchCert(isAudit.getRegisterCertImg());
            chamberBranch.setSortOrder(chamberBranchMapper.getMaxSort(isAudit.getShId(), 3));
            Date now = new Date();
            chamberBranch.setCreateTime(now);
            chamberBranch.setUpdateTime(now);
            chamberBranchMapper.insertSelective(chamberBranch);
            //总会里加入信息
            TkChamber chamber = chamberMapper.selectByPrimaryKey(isAudit.getShId());
            //发布新增事件
            Integer branchId = chamberBranch.getBranchId();
            infoClient.initCategory(isAudit.getShId(), branchId, 1);
            //搜索职称
            ZPExample jobExample = new ZPExample(TKJob.class);
            jobExample.or().andEqualTo("branchId", branchId).andEqualTo("deleted", 0).andEqualTo("shId", chamber.getId());
            List<TKJob> jobs = jobMapper.selectByExample(jobExample);
            TKJob chairman = jobs.stream().filter(e -> e.getJobName().equals("会长")).findAny().orElse(null);
            TKJob sec = jobs.stream().filter(e -> e.getJobName().equals("秘书处")).findAny().orElse(null);
            if (chairman == null) {
                throw new ValidateException("未找到会长职务");
            }
            if (sec == null) {
                throw new ValidateException("未找到秘书处职务");
            }
            //加入会长信息
            copyChamberAuditToMember(isAudit.getShId(), isAudit.getAddress(), chamberBranch.getId(), chairman, isAudit.getPresident(), isAudit.getPresidentUnit(), null, MemberTypeEnum.COMPANY.getMemberType());
            //加入秘书处信息
            userId = copyChamberAuditToMember(isAudit.getShId(), isAudit.getAddress(), chamberBranch.getId(), sec, isAudit.getSecretaryName(), "", isAudit.getSecretaryMobile(), MemberTypeEnum.PERSONAL.getMemberType());
            //加入入驻商会分类
            if (StringUtils.isNotBlank(classificationIds)) {
                addChamberTag(branchId, isAudit.getShId(), classificationIds, chamberTags, branchClass);
            }
        } else {
            XhyUser user = userService.getExistMobile(isAudit.getShId(), isAudit.getSecretaryMobile(), null);
            if (user != null) {
                userId = user.getId();
            } else {
                user = new XhyUser();
                user.setShId(isAudit.getShId());
                user.setMobile(isAudit.getSecretaryMobile());
                user.setCompanyName(isAudit.getChamberName());
                user.setUsername(isAudit.getSecretaryName());
                user.setCompanyJob(isAudit.getSecretaryJob());
                user.setUserType(UserTypeEnum.GUEST_OTHER.getUserType());
                user.setCreateTime(new Date());
                user.setUpdateTime(new Date());
                user.setId(SequenceUtils.getLongSequence());
                userService.insertUserWithFieldAnswer(user.getShId(), user);
                userId = user.getId();
            }
        }
        settleNotificationService.sendSettleResultToUser(userId, isAudit);
    }

    /**
     * 获取总会下的分会列表
     */
    @Override
    public Map<String, Object> getBranchList(Integer parentId, Integer sonId, Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkChamberBranch> chamberBranchList = chamberBranchMapper.getBranchInfoList(parentId, sonId, shId);
        List<Integer> branchIds = chamberBranchList.stream().map(TkChamberBranch::getId).collect(Collectors.toList());
        List<Map<String, Object>> presidentMapList = chamberBranchMapper.getPresidentInfoByShId(shId, branchIds);
        for (TkChamberBranch tkChamberBranch : chamberBranchList) {
            for (Map<String, Object> stringObjectMap : presidentMapList) {
                if (tkChamberBranch.getBranchId().equals(stringObjectMap.get("branchId"))) {
                    tkChamberBranch.setPresident(stringObjectMap.get("username").toString());
                    tkChamberBranch.setPresidentUnit(stringObjectMap.get("companyName").toString());
                    break;
                }
            }
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", chamberBranchList);
        map.put("total", ((int) PageInfo.of(chamberBranchList).getTotal()));
        return map;
    }

    /**
     * 成为会员
     *
     * @param shId        总会(商会)id
     * @param address     地址
     * @param branchId    分会id
     * @param job    商会职位
     * @param name        名字
     * @param companyName 公司名字
     * @param mobile      电话号码
     * @return
     */
    private Long copyChamberAuditToMember(Integer shId, String address, Integer branchId, TKJob job, String name, String companyName, String mobile, Integer memberType) {
        MemberFullInfoDto memberDetail = new MemberFullInfoDto();
        memberDetail.setIsSettle(true);
        MemberFormDto member = new MemberFormDto();
        //查询是否有会员的信息，如果有则不添加多余的会员记录
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        //成为会员
        memberDetail.setShId(shId);
        member.setJobId(Collections.singletonList(job.getId()));
        member.setBranchId(branchId);
        member.setMemberType(memberType);
        if (memberType != null && memberType == 2) {
            if (chamberSetting != null && chamberSetting.getShowType() != null) {
                member.setShowType(chamberSetting.getShowType());
            } else {
                member.setShowType(2);
            }
        } else {
            member.setShowType(1);
        }
        UserFormDto user = new UserFormDto();
        //将秘书处设置为管理员
        if ("秘书处".equals(job.getJobName())) {
            member.setShowType(1);
            memberDetail.setIsAdmin(1);
            memberDetail.setAdminBranch(branchId);
        }
        //在本系统总没有任何记录时，加入新数据
        user.setShId(shId);
        user.setAddress(address);
        user.setUsername(name);
        user.setCompanyName(companyName);
        user.setMobile(mobile);
        CompanyFormDto company = new CompanyFormDto();
        company.setShId(shId);
        company.setCompanyName(companyName);
        memberDetail.setUser(user);
        memberDetail.setCompany(company);
        memberDetail.setMember(member);
        memberService.createMember(memberDetail);
        return memberDetail.getUser().getUserId();
    }

    private ZpChamberAudit isAudit(Integer shId, String chamberName) {
        ZPExample chamberAudit = new ZPExample(ZpChamberAudit.class);
        chamberAudit.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("chamberName", chamberName);
        return auditMapper.selectByExampleLimitOne(chamberAudit);
    }

    private TkChamberBranch doesChamberNameExist(Integer shId, String chamberName) {
        ZPExample branchExample = new ZPExample(TkChamberBranch.class);
        branchExample.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("branchName", chamberName).andEqualTo("branchType", BranchTypeEnum.SETTLED_IN.getType());
        return chamberBranchMapper.selectByExampleLimitOne(branchExample);
    }
}
