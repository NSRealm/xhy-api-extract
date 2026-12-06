package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.MemberDefaultCertBo;
import com.shy.db.dao.XhyChangeApplyConfigMapper;
import com.shy.db.dao.XhyChangeApplyMapper;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.entity.*;
import com.shy.db.enums.ChangeApplyTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ChangeApplyTodoStatusVo;
import com.shy.db.vo.ChangeApplyVo;
import com.shy.db.vo.MyChangeApplyVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.db.enums.ChangeApplyTypeEnum.*;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/12/29
 */
@Service
public class ChangeApplyServiceImpl implements ChangeApplyService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChangeApplyServiceImpl.class);
    @Resource
    private XhyChangeApplyMapper changeApplyMapper;
    @Resource
    private XhyChangeApplyConfigMapper changeApplyConfigMapper;
    @Resource
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberFeeService memberFeeService;
    @Resource
    private MembershipPaymentService membershipPaymentService;
    @Autowired
    private FormService formService;
    @Resource
    private JobService jobService;
    @Resource
    private CompanyService companyService;
    @Resource
    private ChamberBranchService chamberBranchService;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private ProcessApplicationService applicationService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertAutoGenService certAutoGenService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private PayNotifyService payNotifyService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private RoleService roleService;
    @Resource
    private UserArchivesService userArchivesService;
    @Resource
    private MemberExportService memberExportService;
    public static final String CHANGE_BRANCH_ID = "branchId";
    public static final String CHANGE_BRANCH_NAME = "branchName";
    public static final String CHANGE_JOB_ID = "jobId";
    public static final String CHANGE_JOB_NAME = "jobName";
    public static final String CHANGE_COMPANY_NAME = "companyName";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyDelegateUser(Integer shId, UserFormDto userFormDto, Long memberId, Long applyUserId, String attachUrl, String applyScanResource) {
        //校验单位会员是否具备申请条件
        checkCompanyMemberApply(shId, memberId, applyUserId);
        //查找变更前memberId的负责人
        XhyMember member = memberService.getMemberById(memberId);
        //判断用户是否已经是负责人
        if (userFormDto.getUserId() != null && member.getUserId().equals(userFormDto.getUserId())) {
            throw new ValidateException("该手机号已经是当前单位会员的负责人！");
        }
        //创建申请记录
        XhyChangeApply changeApply = addChangeApply(shId, applyUserId, DELEGATE_PERSON.getType(), null, JSONUtil.toJsonStr(userFormDto), memberId, attachUrl);
        saveApplyScanResource(changeApply.getId(), applyScanResource);
        //发起流程
        pushProcess(shId, changeApply.getId(), applyUserId);
    }

    @Override
    public String genDelegateApplyDoc(Integer shId, Long memberId, Long applyUserId, UserFormDto delegateUser) {
        assertCompanyOperator(shId, memberId, applyUserId);
        AssertUtils.error(delegateUser == null || CollUtil.isEmpty(delegateUser.getFormAnswers()), "请先填写代表人信息");
        Map<Integer, List<List<FormFieldBo>>> overlay = new HashMap<>();
        overlay.put(SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType(), Collections.singletonList(delegateUser.getFormAnswers()));
        return memberExportService.exportMemberApplyDoc(shId, memberId, null, overlay);
    }

    @Override
    public String genContactApplyDoc(Integer shId, Long memberId, Long applyUserId, List<UserFormDto> contactUsers) {
        assertCompanyOperator(shId, memberId, applyUserId);
        AssertUtils.error(CollUtil.isEmpty(contactUsers), "联络人信息不能为空！");
        List<List<FormFieldBo>> portions = new ArrayList<>();
        for (UserFormDto user : contactUsers) {
            if (user != null && CollUtil.isNotEmpty(user.getFormAnswers())) {
                portions.add(user.getFormAnswers());
            }
        }
        AssertUtils.error(portions.isEmpty(), "联络人信息不能为空！");
        Map<Integer, List<List<FormFieldBo>>> overlay = new HashMap<>();
        overlay.put(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType(), portions);
        return memberExportService.exportMemberApplyDoc(shId, memberId, null, overlay);
    }

    /**
     * 下载申请表只校验操作人，不拦截「已存在待审申请」
     */
    private void assertCompanyOperator(Integer shId, Long memberId, Long applyUserId) {
        if (memberId == null || memberId == 0) {
            throw new ValidateException("请先加入会员");
        }
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null || !Objects.equals(member.getShId(), shId)) {
            throw new ValidateException("未找到会员信息");
        }
        if (Objects.equals(member.getUserId(), applyUserId)) {
            return;
        }
        XhyMemberUser contactUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, applyUserId);
        if (contactUser == null) {
            throw new ValidateException("只有该单位的负责人或者联系人才能申请！");
        }
    }

    private void saveApplyScanResource(Integer applyId, String applyScanResource) {
        if (StrUtil.isBlank(applyScanResource)) {
            return;
        }
        XhyChangeApply patch = new XhyChangeApply();
        patch.setId(applyId);
        patch.setApplyScanResource(applyScanResource);
        patch.setUpdateTime(new Date());
        changeApplyMapper.updateByPrimaryKeySelective(patch);
    }

    /**
     * 获取当前代理人表单数据
     */
    private FormPageBo getCurDelegateFormData(Integer shId, Long memberId) {
        List<FormPageBo> formPageBos = memberService.delegateFields(shId, memberId);
        return formPageBos.stream().filter(e -> SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType() == e.getFlag()).findAny().orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyChangeContactUsers(Integer shId, List<UserFormDto> contactUsers, Long memberId, Long applyUserId, String attachUrl, String applyScanResource) {
        AssertUtils.error(CollUtil.isEmpty(contactUsers), "联络人信息不能为空！");
        //校验单位会员是否具备申请条件
        checkCompanyMemberApply(shId, memberId, applyUserId);
        //创建申请记录
        XhyChangeApply changeApply = addChangeApply(shId, applyUserId, CONTACT_PERSON.getType(), null, JSONUtil.toJsonStr(contactUsers), memberId, attachUrl);
        saveApplyScanResource(changeApply.getId(), applyScanResource);
        //发起流程
        pushProcess(shId, changeApply.getId(), applyUserId);
    }

    /**
     * 获取当前联络人表单数据
     */
    private FormPageBo getCurContactFormData(Integer shId, Long memberId) {
        List<FormPageBo> formPageBos = memberService.contactFields(shId, memberId);
        return formPageBos.stream().filter(e -> SubjectEnum.CONTACT_FIELD_FORM.getSubjectType() == e.getFlag()).findAny().orElse(null);
    }

    /**
     * 校验单位会员是否具备申请条件
     */
    private void checkCompanyMemberApply(Integer shId, Long memberId, Long applyUserId) {
        if (memberId == 0) {
            throw new ValidateException("请先加入会员");
        }
        //判断申请人是否是当前单位会员的负责人或者联系人
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null) {
            throw new ValidateException("未找到会员信息");
        }
        if (!Objects.equals(member.getUserId(), applyUserId)) {
            XhyMemberUser contactUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, applyUserId);
            if (contactUser == null) {
                throw new ValidateException("只有该单位的负责人或者联系人才能申请！");
            }
        }
        //校验当前会员是否已经申请
        XhyChangeApply changeApply = findByMemberId(shId, memberId, 0, DELEGATE_PERSON.getType());
        if (changeApply != null) {
            throw new ValidateException("已存在变更申请,请不要重复提交");
        }
    }

    /**
     * 发起会员变更申请流程（使用 memberChangeApply 流程模板）
     */
    private void pushProcess(Integer shId, Integer applyId, Long applyUserId) {
        pushProcess(shId, applyId, applyUserId, false);
    }

    /**
     * 发起会员变更申请流程
     * @param isJobChange true=会员等级变更，使用 memberJobChangeApply；false=其他变更类型，使用 memberChangeApply
     */
    private void pushProcess(Integer shId, Integer applyId, Long applyUserId, boolean isJobChange) {
        //获取会员变更相关流程模板配置
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(shId);
        Integer templateId = null;
        if (processConfig != null) {
            templateId = isJobChange ? processConfig.getMemberJobChangeApply() : processConfig.getMemberChangeApply();
        }
        String errMsg = isJobChange ? "秘书处未设置会员等级变更申请审核流程，无法进行提交！" : "秘书处未设置会员变更申请流程，无法进行提交！";
        AssertUtils.error(templateId == null || templateId == 0, errMsg);
        //启动流程
        XhyProcess process = applicationService.start(StartProcessRequest.builder().shId(shId).subjectId(Long.valueOf(applyId)).processType(ProcessTypeEnum.MEMBER_CHANGE_APPLY.getType()).processTemplateId(templateId).applyUserId(applyUserId).build());
        //更新流程id到申请表
        XhyChangeApply updateApply = new XhyChangeApply();
        updateApply.setId(applyId);
        updateApply.setProcessId(process.getId());
        changeApplyMapper.updateByPrimaryKeySelective(updateApply);
    }

    public XhyChangeApply findByMemberId(Integer shId, Long memberId, Integer auditStatus, Integer changeType) {
        ZPExample example = new ZPExample(XhyChangeApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("changeType", changeType).andEqualTo("auditStatus", auditStatus).andEqualTo("deleted", false);
        return changeApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyChangeBranch(Integer shId, Integer branchId, Integer jobId, Long memberId, Long applyUserId, String attachUrl) {
        if (memberId == 0) {
            throw new ValidateException("请先加入会员");
        }
        XhyMember member = memberService.getMemberById(memberId);
        if (member.getBranchId().equals(branchId)) {
            throw new ValidateException("您已经是该分支机构成员！");
        }
        checkJob(member, jobId);
        //校验当前会员是否已经申请
        XhyChangeApply changeApply = findByMemberId(shId, memberId, 0, BRANCH.getType());
        if (changeApply != null) {
            throw new ValidateException("已存在变更申请,请不要重复提交");
        }
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(member.getShId(), true);
        Map<String, String> afterInfo = new HashMap<>();
        afterInfo.put(CHANGE_BRANCH_ID, branchId.toString());
        afterInfo.put(CHANGE_JOB_ID, jobId.toString());
        afterInfo.put(CHANGE_BRANCH_NAME, branchMap.get(member.getBranchId()));
        afterInfo.put(CHANGE_JOB_NAME, jobService.findById(jobId).getJobName());
        changeApply = addChangeApply(shId, applyUserId, BRANCH.getType(), null, JSONUtil.toJsonStr(afterInfo), memberId, attachUrl);
        //发起流程
        pushProcess(shId, changeApply.getId(), applyUserId);
    }

    /**
     * 构造会员当前分支机构信息map
     */
    private Map<String, String> buildCurBranchInfoMap(Long memberId) {
        XhyMember member = memberService.getMemberById(memberId);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(member.getShId(), true);
        Map<String, String> beforeInfo = new HashMap<>();
        beforeInfo.put(CHANGE_BRANCH_ID, member.getBranchId().toString());
        beforeInfo.put(CHANGE_JOB_ID, member.getJobId().toString());
        beforeInfo.put(CHANGE_BRANCH_NAME, branchMap.get(member.getBranchId()));
        beforeInfo.put(CHANGE_JOB_NAME, jobService.findById(member.getJobId()).getJobName());
        return beforeInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyChangeJob(Integer shId, Integer jobId, Long memberId, Long applyUserId, String attachUrl, String applyScanResource) {
        if (memberId == 0) {
            throw new ValidateException("请先加入会员");
        }
        XhyMember member = memberService.getMemberById(memberId);
        checkJob(member, jobId);
        //校验当前会员是否已经申请
        XhyChangeApply changeApply = findByMemberId(shId, memberId, 0, JOB.getType());
        if (changeApply != null) {
            throw new ValidateException("已存在变更申请,请不要重复提交");
        }
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        String branchName = branchMap.get(member.getBranchId());
        Map<String, String> afterInfo = new HashMap<>();
        afterInfo.put(CHANGE_BRANCH_ID, member.getBranchId().toString());
        afterInfo.put(CHANGE_JOB_ID, jobId.toString());
        afterInfo.put(CHANGE_BRANCH_NAME, branchName);
        afterInfo.put(CHANGE_JOB_NAME, jobService.findById(jobId).getJobName());
        changeApply = addChangeApply(shId, applyUserId, JOB.getType(), null, JSONUtil.toJsonStr(afterInfo), memberId, attachUrl);
        saveApplyScanResource(changeApply.getId(), applyScanResource);
        //发起流程（会员等级变更使用独立的流程模板 memberJobChangeApply）
        pushProcess(shId, changeApply.getId(), applyUserId, true);
    }

    @Override
    public String genJobChangeApplyDoc(Integer shId, Long memberId, Integer jobId) {
        if (memberId == null || memberId == 0) {
            throw new ValidateException("请先加入会员");
        }
        if (jobId == null) {
            throw new ValidateException("请选择等级");
        }
        XhyMember member = memberService.getMemberById(memberId);
        AssertUtils.error(member == null || !Objects.equals(member.getShId(), shId), "会员不存在");
        checkJob(member, jobId);
        return memberExportService.exportMemberInfo(shId, memberId, jobId);
    }

    /**
     * 构造会员当前会员等级信息map
     */
    private Map<String, String> buildCurJobInfoMap(Long memberId) {
        XhyMember member = memberService.getMemberById(memberId);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(member.getShId(), true);
        Map<String, String> beforeInfo = new HashMap<>();
        String branchName = branchMap.get(member.getBranchId());
        beforeInfo.put(CHANGE_BRANCH_ID, member.getBranchId().toString());
        beforeInfo.put(CHANGE_JOB_ID, member.getJobId().toString());
        beforeInfo.put(CHANGE_BRANCH_NAME, branchName);
        beforeInfo.put(CHANGE_JOB_NAME, jobService.findById(member.getJobId()).getJobName());
        return beforeInfo;
    }

    private void checkJob(XhyMember member, Integer jobId) {
        TKJob changeJob = jobService.findById(jobId);
        if (changeJob.getType() == 2) {
            throw new ValidateException("无法变更任职职务");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyChangeCompanyName(Integer shId, Long memberId, String newCompanyName, Long applyUserId, String attachUrl) {
        //校验单位会员是否具备申请条件
        checkCompanyMemberApply(shId, memberId, applyUserId);
        XhyCompany company = MemberCompanyService.getCompanyByMemberId(memberId);
        if (company == null) {
            throw new ValidateException("单位会员不存在！");
        }
        Map<String, String> afterInfo = new HashMap<>();
        afterInfo.put(CHANGE_COMPANY_NAME, newCompanyName);
        //创建申请记录
        XhyChangeApply changeApply = addChangeApply(shId, applyUserId, COMPANY_NAME.getType(), null, JSONUtil.toJsonStr(afterInfo), memberId, attachUrl);
        //发起流程
        pushProcess(shId, changeApply.getId(), applyUserId);
    }

    /**
     * 获取当前单位名称信息map
     */
    private Map<String, String> getCurCompanyNameMap(Long memberId) {
        XhyCompany company = MemberCompanyService.getCompanyByMemberId(memberId);
        if (company == null) {
            throw new ValidateException("单位会员不存在！");
        }
        Map<String, String> map = new HashMap<>();
        map.put(CHANGE_COMPANY_NAME, company.getCompanyName());
        return map;
    }

    public List<XhyChangeApply> findByShId(Integer shId, Integer auditStatus) {
        ZPExample example = new ZPExample(XhyChangeApply.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (auditStatus != null) {
            criteria.andEqualTo("auditStatus", auditStatus);
        }
        example.setOrderByClause(" id desc ");
        return changeApplyMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size, Integer auditStatus) {
        PageHelper.startPage(page, size);
        List<XhyChangeApply> list = findByShId(shId, auditStatus);
        List<ChangeApplyVo> voList = !list.isEmpty() ? showChangeApplys(list) : new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", voList);
        return map;
    }

    /**
     * 组装列表显示数据
     */
    private List<ChangeApplyVo> showChangeApplys(List<XhyChangeApply> list) {
        List<ChangeApplyVo> voList = new ArrayList<>();
        List<Long> memberIds = list.stream().map(XhyChangeApply::getMemberId).collect(Collectors.toList());
        List<Long> userIds = list.stream().map(XhyChangeApply::getApplyUserId).collect(Collectors.toList());
        //数据准备
        List<XhyMember> members = memberService.getByIds(memberIds);
        Map<Long, Long> memberCompany = members.stream().collect(Collectors.toMap(XhyMember::getId, XhyMember::getCompanyId));
        List<Long> companyIds = members.stream().map(XhyMember::getCompanyId).filter(e -> e != null && e != 0).collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = new HashMap<>();
        if (companyIds.size() > 0) {
            List<XhyCompany> companies = companyService.findByIds(companyIds);
            companyMap = companies.stream().collect(Collectors.toMap(XhyCompany::getId, e -> e));
        }
        Map<Long, XhyUser> userMap = userIds.size() > 0 ? MemberUserService.getByIds(userIds) : new HashMap<>();
        for (XhyChangeApply changeApply : list) {
            ChangeApplyVo applyVo = changeInfo(changeApply, memberCompany, companyMap, userMap);
            voList.add(applyVo);
        }
        return voList;
    }

    private ChangeApplyVo changeInfo(XhyChangeApply changeApply, Map<Long, Long> memberCompany, Map<Long, XhyCompany> companyMap, Map<Long, XhyUser> userMap) {
        ChangeApplyVo changeApplyVo = new ChangeApplyVo();
        BeanUtils.copyProperties(changeApply, changeApplyVo);
        if (memberCompany.containsKey(changeApply.getMemberId())) {
            changeApplyVo.setCompanyName(companyMap.getOrDefault(memberCompany.get(changeApply.getMemberId()), new XhyCompany()).getCompanyName());
        }
        changeApplyVo.setApplyUserName(userMap.getOrDefault(changeApply.getApplyUserId(), new XhyUser()).getUsername());
        changeApplyVo.setApplyMobile(userMap.getOrDefault(changeApply.getApplyUserId(), new XhyUser()).getMobile());
        return changeApplyVo;
    }

    /**
     * 审核 并处理申请
     */
    @Override
    @Transactional
    public void audit(Integer shId, Integer id, Integer auditStatus, String auditRemark) {
        XhyChangeApply changeApply = changeApplyMapper.selectByPrimaryKey(id);
        if (changeApply == null || changeApply.getAuditStatus() != 0) {
            throw new ValidateException("当前申请已处理过！");
        }
        changeApply.setAuditStatus(auditStatus);
        changeApply.setAuditRemark(auditRemark);
        changeApply.setUpdateTime(new Date());
        changeApplyMapper.updateByPrimaryKeySelective(changeApply);
        if (auditStatus == 1) {
            //记录变更前数据
            addBeforeInfoData(changeApply);
            //处理变更逻辑
            switch (getByType(changeApply.getChangeType())) {
            case DELEGATE_PERSON: 
                dealChangeDelegateUser(changeApply);
                break;
            case BRANCH: 
                dealChangeBranch(changeApply);
                break;
            case JOB: 
                dealChangeJob(changeApply);
                break;
            case COMPANY_NAME: 
                dealChangeCompanyName(changeApply);
                break;
            case CONTACT_PERSON: 
                dealChangeContactPerson(changeApply);
                break;
            default: 
                break;
            }
        }
    }

    @Override
    public void config(XhyChangeApplyConfig config) {
        AssertUtils.error(config.getShId() == null, "shId不能为空");
        AssertUtils.error(config.getChangeType() == null, "变更类型不能为空");
        XhyChangeApplyConfig dbConfig = getConfig(config.getShId(), config.getChangeType());
        AssertUtils.error(dbConfig != null && !dbConfig.getId().equals(config.getId()), "请勿重复提交");
        if (config.getId() == null) {
            changeApplyConfigMapper.insertSelective(config);
        } else {
            changeApplyConfigMapper.updateAttachUrl(config.getId(), config.getAttachUrl());
//            changeApplyConfigMapper.updateByPrimaryKeySelective(config);
        }
    }

    @Override
    public XhyChangeApplyConfig getConfig(Integer shId, Integer changeType) {
        ZPExample example = new ZPExample(XhyChangeApplyConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("changeType", changeType).andEqualTo("deleted", false);
        return changeApplyConfigMapper.selectByExampleLimitOne(example);
    }

    /**
     * 变更职务
     */
    public void dealChangeJob(XhyChangeApply changeApply) {
        Integer shId = changeApply.getShId();
        XhyMember member = memberService.getMemberById(changeApply.getMemberId());
        // 变更审核直接写会员等级，先兜住会员不存在的情况，避免后续空指针
        AssertUtils.error(member == null, "变更的会员不存在");
        Integer jobId = Integer.parseInt(changeApply.getAfterInfoMap().get(CHANGE_JOB_ID));
        TKJob job = jobService.findById(jobId);
        // 审核通过直接写会员等级：同样校验等级适用类型，避免绕过会员保存入口
        AssertUtils.error(job == null, "变更的会员等级不存在");
        Integer levelMemberType = job.getMemberType();
        if (levelMemberType != null && levelMemberType != 3 && member.getMemberType() != null) {
            AssertUtils.error(!levelMemberType.equals(member.getMemberType()), "会员等级与会员类型不匹配，请重新选择");
        }
        member.setJobId(jobId);
        Integer branchId = job.getBranchId();
        TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
        String branchName = (branch == null || branch.getBranchType() == 3) ? "" : branch.getBranchName();
        member.setJobName(branchName + job.getJobName());
        memberService.updateById(member);
        formService.upsertSingleFieldAnswer(member.getShId(), StaticFieldPool.JOB_ID, SubjectEnum.MEMBER_FIELD_FORM, member.getId(), new FormAnswerItem(job.getJobName(), jobId.toString()));
        // 同步更新证书表单中的会员等级字段（根据字段 property 匹配）
        Map<String, List<FormAnswerItem>> propertyAnswerMap = new HashMap<>();
        propertyAnswerMap.put(StaticFieldPool.JOB_ID.getFieldProperty(), Collections.singletonList(new FormAnswerItem(job.getJobName())));
        // 根据会员类型获取协会配置的会员证书模板（个人 / 单位）
        MemberDefaultCertBo defaultCert = memberCertService.getMemberDefaultCerts(shId);
        if (member.getMemberType() != null && member.getMemberType() == 1) {
            // 个人会员证
            Integer personalCertId = defaultCert.getDefaultPersonalCert();
            if (personalCertId != null) {
                List<ZpMemberCert> memberCerts = memberCertService.updateCertFormByProperty(shId, member.getUserId(), null, Collections.singletonList(personalCertId), propertyAnswerMap);
                if (CollUtil.isNotEmpty(memberCerts)) {
                    List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
                    memberCertService.clearCertImg(mcIds);
                    certAutoGenService.certAutoGenerateImg(shId, personalCertId, memberCerts);
                }
            }
        } else if (member.getMemberType() != null && member.getMemberType() == 2) {
            // 单位会员证
            Integer companyCertId = defaultCert.getDefaultCompanyCert();
            if (companyCertId != null && member.getCompanyId() != null && member.getCompanyId() > 0) {
                List<ZpMemberCert> memberCerts = memberCertService.updateCertFormByProperty(shId, null, member.getCompanyId(), Collections.singletonList(companyCertId), propertyAnswerMap);
                if (CollUtil.isNotEmpty(memberCerts)) {
                    List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
                    memberCertService.clearCertImg(mcIds);
                    certAutoGenService.certAutoGenerateImg(shId, companyCertId, memberCerts);
                }
            }
        }
    }

    /**
     * 变更分支机构
     */
    public void dealChangeBranch(XhyChangeApply changeApply) {
        XhyMember member = memberService.getMemberById(changeApply.getMemberId());
        Integer oldBranchId = member.getBranchId();
        Integer branchId = Integer.parseInt(changeApply.getAfterInfoMap().get(CHANGE_BRANCH_ID));
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(changeApply.getShId(), true);
        member.setBranchId(branchId);
        Integer jobId = Integer.parseInt(changeApply.getAfterInfoMap().get(CHANGE_JOB_ID));
        member.setJobId(jobId);
        TKJob job = jobService.findById(jobId);
        String formBranchName = branchMap.get(branchId);
        String branchName = branchId == 0 ? "" : formBranchName;
        member.setJobName(branchName + job.getJobName());
        memberService.updateById(member);
        formService.upsertSingleFieldAnswer(member.getShId(), StaticFieldPool.BRANCH_ID, SubjectEnum.MEMBER_FIELD_FORM, member.getId(), new FormAnswerItem(formBranchName, branchId.toString()));
        formService.upsertSingleFieldAnswer(member.getShId(), StaticFieldPool.JOB_ID, SubjectEnum.MEMBER_FIELD_FORM, member.getId(), new FormAnswerItem(job.getJobName(), jobId.toString()));
        userArchivesService.addArchivesWhenBranchChange(changeApply.getShId(), member.getId(), oldBranchId, branchId);
    }

    /**
     * 变更负责人
     */
    public void dealChangeDelegateUser(XhyChangeApply changeApply) {
        //获取暂存的传参
        Integer shId = changeApply.getShId();
        Long memberId = changeApply.getMemberId();
        UserFormDto userFormDto = JSONUtil.toBean(changeApply.getAfterInfo(), UserFormDto.class);
        //根据提交的表单 完善用户信息
        userFormDto.fillPropertyValues();
        userFormDto.setShId(shId);
        //需要更新用户池的表单 这里直接更新会导致答案pageId对不上 故特殊处理字段取refId
        if (userFormDto.getFormAnswers() != null) {
            userFormDto.getFormAnswers().stream().filter(e -> e.getRefId() != null).forEach(e -> e.setId(e.getRefId()));
        }
        //更新用户信息
        userService.updatePersonInfo(userFormDto, OpEnum.COMPANY_ADMIN.getCode(), false, true);
        //修改代表人userId
        XhyMember member = new XhyMember();
        member.setId(memberId);
        member.setUserId(userFormDto.getUserId());
        memberService.updateById(member);
    }

    /**
     * 变更联络人
     */
    public void dealChangeContactPerson(XhyChangeApply changeApply) {
        //获取暂存的传参
        Integer shId = changeApply.getShId();
        Long memberId = changeApply.getMemberId();
        List<UserFormDto> userFormDtoList = JSONUtil.toBean(changeApply.getAfterInfo(), new TypeReference<List<UserFormDto>>() {
        }, false);
        for (UserFormDto userFormDto : userFormDtoList) {
            //根据提交的表单 完善用户信息
            userFormDto.fillPropertyValues();
            userFormDto.setShId(changeApply.getShId());
            //需要更新用户池的表单 这里直接更新会导致答案pageId对不上 故特殊处理字段取refId
            if (userFormDto.getFormAnswers() != null) {
                userFormDto.getFormAnswers().stream().filter(e -> e.getRefId() != null).forEach(e -> e.setId(e.getRefId()));
            }
            //更新用户信息
            userService.updatePersonInfo(userFormDto, OpEnum.COMPANY_ADMIN.getCode(), false, true);
        }
        //删除之前的联络人记录
        memberUserService.deleteByMemberId(shId, memberId);
        //新增联络人记录
        List<XhyMemberUser> addMemberUsers = userFormDtoList.stream().map(userFormDto -> {
            XhyMemberUser newMemberUser = new XhyMemberUser();
            newMemberUser.setUserId(userFormDto.getUserId());
            newMemberUser.setMemberId(memberId);
            newMemberUser.setUserType(UserTypeEnum.CONTACT_PERSON.getUserType());
            newMemberUser.setShId(shId);
            newMemberUser.setId(SequenceUtils.getLongSequence());
            newMemberUser.setDeleted(false);
            newMemberUser.setCreateTime(new Date());
            newMemberUser.setUpdateTime(new Date());
            return newMemberUser;
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(addMemberUsers)) {
            memberUserService.batchInsertMemberUser(addMemberUsers);
        }
    }

    /**
     * 变更单位名称
     */
    public void dealChangeCompanyName(XhyChangeApply changeApply) {
        //获取暂存的传参
        Integer shId = changeApply.getShId();
        Long memberId = changeApply.getMemberId();
        String newCompanyName = changeApply.getAfterInfoMap().get(CHANGE_COMPANY_NAME);
        if (StrUtil.isBlank(newCompanyName)) {
            throw new ValidateException("单位名称不能为空！");
        }
        //获取对应的单位对象
        XhyCompany company = MemberCompanyService.getCompanyByMemberId(memberId);
        if (company == null) {
            throw new ValidateException("单位会员不存在！");
        }
        //更新单位表记录
        company.setCompanyName(newCompanyName);
        companyService.update(company);
        //更新单位表单池 单位名称字段
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormField companyNameField = formService.getFieldByProperty(shId, formConfig.getCompanyPool(), StaticFieldPool.COMPANY_NAME.getFieldProperty());
        if (companyNameField != null) {
            SingleFieldAnswer fieldAnswer = new SingleFieldAnswer();
            fieldAnswer.setRecordId(company.getId());
            fieldAnswer.setFieldId(companyNameField.getId());
            fieldAnswer.setAnswers(Collections.singletonList(new FormAnswerItem(newCompanyName)));
            formService.updateSingleFieldAns(fieldAnswer, false, false);
        }
        //用户表有冗余的单位名称字段 更新用户表记录
        List<XhyUser> users = userService.getCompanyUser(shId, company.getId(), null);
        users.forEach(e -> {
            e.setCompanyName(newCompanyName);
        });
        userService.batchUpdate(users);
        //更新用户表单中的单位名称字段
        XhyFormField userCompanyNameField = formService.getFieldByProperty(shId, formConfig.getUserPool(), StaticFieldPool.COMPANY_NAME.getFieldProperty());
        if (userCompanyNameField != null && CollUtil.isNotEmpty(users)) {
            for (XhyUser eachUser : users) {
                SingleFieldAnswer userFieldAnswer = new SingleFieldAnswer();
                userFieldAnswer.setRecordId(eachUser.getId());
                userFieldAnswer.setFieldId(userCompanyNameField.getId());
                userFieldAnswer.setAnswers(Collections.singletonList(new FormAnswerItem(newCompanyName)));
                formService.updateSingleFieldAns(userFieldAnswer, true, false);
            }
        }
        // 同步更新证书表单中的单位名称字段（根据字段 property 匹配）
        Map<String, List<FormAnswerItem>> propertyAnswerMap = new HashMap<>();
        propertyAnswerMap.put(StaticFieldPool.COMPANY_NAME.getFieldProperty(), Collections.singletonList(new FormAnswerItem(newCompanyName)));
        memberCertService.updateCertFormByProperty(shId, null, company.getId(), null, propertyAnswerMap);
    }

    /**
     * 记录变更前数据
     */
    private void addBeforeInfoData(XhyChangeApply changeApply) {
        Integer shId = changeApply.getShId();
        Long memberId = changeApply.getMemberId();
        switch (getByType(changeApply.getChangeType())) {
        case DELEGATE_PERSON: 
            //获取代表人现有的表单数据
            FormPageBo curDelegateFormData = getCurDelegateFormData(shId, memberId);
            changeApply.setBeforeInfo(JSONUtil.toJsonStr(curDelegateFormData));
            break;
        case BRANCH: 
            Map<String, String> curBranchInfoMap = buildCurBranchInfoMap(memberId);
            changeApply.setBeforeInfo(JSONUtil.toJsonStr(curBranchInfoMap));
            break;
        case JOB: 
            Map<String, String> curJobInfoMap = buildCurJobInfoMap(memberId);
            changeApply.setBeforeInfo(JSONUtil.toJsonStr(curJobInfoMap));
            break;
        case CONTACT_PERSON: 
            //获取联络人现有的表单数据
            FormPageBo curContactFormData = getCurContactFormData(shId, memberId);
            changeApply.setBeforeInfo(JSONUtil.toJsonStr(curContactFormData));
            break;
        case COMPANY_NAME: 
            Map<String, String> curCompanyNameMap = getCurCompanyNameMap(memberId);
            changeApply.setBeforeInfo(JSONUtil.toJsonStr(curCompanyNameMap));
            break;
        }
        changeApplyMapper.updateByPrimaryKey(changeApply);
    }

    /**
     * 创建变更记录
     */
    public XhyChangeApply addChangeApply(Integer shId, Long applyUserId, Integer changeType, String beforeInfo, String afterInfo, Long memberId, String attachUrl) {
        XhyChangeApply changeApply = new XhyChangeApply();
        changeApply.setShId(shId);
        changeApply.setMemberId(memberId);
        changeApply.setAttachUrl(attachUrl);
        changeApply.setApplyUserId(applyUserId);
        changeApply.setChangeType(changeType);
        changeApply.setAfterInfo(afterInfo);
        changeApply.setBeforeInfo(beforeInfo);
        changeApply.setCreateTime(new Date());
        changeApply.setUpdateTime(new Date());
        changeApplyMapper.insertSelective(changeApply);
        return changeApply;
    }

    /**
     * 根据id获取变更申请记录
     * @return
     */
    @Override
    public XhyChangeApply getById(Integer id) {
        ZPExample example = new ZPExample(XhyChangeApply.class);
        example.createCriteria().andEqualTo("id", id).andEqualTo("deleted", 0);
        return changeApplyMapper.selectByExampleLimitOne(example);
    }

    /**
     * 根据id获取变更申请记录
     * @return
     */
    @Override
    public List<XhyChangeApply> getByIds(List<Integer> ids) {
        ZPExample example = new ZPExample(XhyChangeApply.class);
        example.createCriteria().andIn("id", ids).andEqualTo("deleted", 0);
        return changeApplyMapper.selectByExample(example);
    }

    /**
     * 获取申请主题 用于待办显示
     */
    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        if (CollUtil.isEmpty(subjectIds)) {
            return Collections.emptyMap();
        }
        //获取所有的申请记录
        List<Integer> applyIds = subjectIds.stream().map(Math::toIntExact).collect(Collectors.toList());
        List<XhyChangeApply> applyList = getByIds(applyIds);
        //构造标题
        return applyList.stream().collect(Collectors.toMap(e -> Long.valueOf(e.getId()), e -> getByType(e.getChangeType()).getDesc(), (a, b) -> a));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || StrUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return changeApplyMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    /**
     * 变更申请详情
     */
    @Override
    @DataSource(DataSourceType.READ)
    public XhyChangeApply detail(Integer applyId) {
        return detail(null, applyId);
    }

    @Override
    @DataSource(DataSourceType.READ)
    public XhyChangeApply detail(Integer shId, Integer applyId) {
        XhyChangeApply changeApply = getById(applyId);
        if (changeApply == null || (shId != null && !shId.equals(changeApply.getShId()))) {
            throw new ValidateException("变更申请不存在！");
        }
        Integer applyShId = changeApply.getShId();
        Long memberId = changeApply.getMemberId();
        //根据类型转换 方便前端展示
        //如变更申请已处理 则直接获取库中记录的变更前后数据
        //如变更申请未处理 则需要实时获取当前的数据作为变更前数据
        switch (getByType(changeApply.getChangeType())) {
        case DELEGATE_PERSON: 
            if (changeApply.getAuditStatus() == 1) {
                //获取库中记录的变更前数据
                FormPageBo curDelegateFormData = JSONUtil.toBean(changeApply.getBeforeInfo(), FormPageBo.class);
                changeApply.setBeforeInfoData(curDelegateFormData);
            } else {
                //获取代表人现有的表单数据
                FormPageBo curDelegateFormData = getCurDelegateFormData(applyShId, memberId);
                changeApply.setBeforeInfoData(curDelegateFormData);
            }
            //将待变更的数据转化为表单
            UserFormDto userFormDto = JSONUtil.toBean(changeApply.getAfterInfo(), UserFormDto.class);
            PageFieldBo pageFieldBo = new PageFieldBo();
            pageFieldBo.setFields(userFormDto.getFormAnswers());
            FormPageBo formPageBo = new FormPageBo();
            formPageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            changeApply.setAfterInfoData(formPageBo);
            break;
        case BRANCH: 
            if (changeApply.getAuditStatus() == 1) {
                //获取库中记录的变更前数据
                changeApply.setBeforeInfoData(changeApply.getBeforeInfoMap());
            } else {
                Map<String, String> curBranchInfoMap = buildCurBranchInfoMap(memberId);
                changeApply.setBeforeInfoData(curBranchInfoMap);
            }
            changeApply.setAfterInfoData(changeApply.getAfterInfoMap());
            break;
        case JOB: 
            if (changeApply.getAuditStatus() == 1) {
                //获取库中记录的变更前数据
                changeApply.setBeforeInfoData(changeApply.getBeforeInfoMap());
            } else {
                Map<String, String> curJobInfoMap = buildCurJobInfoMap(memberId);
                changeApply.setBeforeInfoData(curJobInfoMap);
            }
            changeApply.setAfterInfoData(changeApply.getAfterInfoMap());
            break;
        case CONTACT_PERSON: 
            if (changeApply.getAuditStatus() == 1) {
                //获取库中记录的变更前数据
                FormPageBo curContactFormData = JSONUtil.toBean(changeApply.getBeforeInfo(), FormPageBo.class);
                changeApply.setBeforeInfoData(curContactFormData);
            } else {
                //获取联络人现有的表单数据
                FormPageBo curContactFormData = getCurContactFormData(applyShId, memberId);
                changeApply.setBeforeInfoData(curContactFormData);
            }
            //将待变更的数据转化为表单
            List<UserFormDto> userFormDtoList = JSONUtil.toBean(changeApply.getAfterInfo(), new TypeReference<List<UserFormDto>>() {
            }, false);
            List<PageFieldBo> pageFieldBoList = new ArrayList<>();
            for (UserFormDto contactFormDto : userFormDtoList) {
                PageFieldBo contactPageFieldBo = new PageFieldBo();
                contactPageFieldBo.setFields(contactFormDto.getFormAnswers());
                pageFieldBoList.add(contactPageFieldBo);
            }
            FormPageBo contactFormPageBo = new FormPageBo();
            contactFormPageBo.setPageFieldAnswers(pageFieldBoList);
            changeApply.setAfterInfoData(contactFormPageBo);
            break;
        case COMPANY_NAME: 
            if (changeApply.getAuditStatus() == 1) {
                //获取库中记录的变更前数据
                changeApply.setBeforeInfoData(changeApply.getBeforeInfoMap().get(CHANGE_COMPANY_NAME));
            } else {
                Map<String, String> curCompanyNameMap = getCurCompanyNameMap(memberId);
                changeApply.setBeforeInfoData(curCompanyNameMap.get(CHANGE_COMPANY_NAME));
            }
            changeApply.setAfterInfoData(changeApply.getAfterInfoMap().get(CHANGE_COMPANY_NAME));
            break;
        }
        return changeApply;
    }

    // ====================== 小程序「我的会员变更申请」 ======================
    /**
     * 小程序端：分页查询当前用户提交过的所有变更申请。
     * 单条记录会附带流程进度、缴费节点信息（仅 JOB 类型支持缴费）以及是否可取消等前端展示字段。
     */
    @Override
    public Map<String, Object> getMyApplyList(Integer shId, Long applyUserId, Integer page, Integer size) {
        AssertUtils.error(shId == null, "协会id不能为空");
        AssertUtils.error(applyUserId == null, "用户信息异常");
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyChangeApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("applyUserId", applyUserId).andEqualTo("deleted", false);
        example.setOrderByClause(" id desc ");
        List<XhyChangeApply> list = changeApplyMapper.selectByExample(example);
        long total = PageInfo.of(list).getTotal();
        // 流程信息批量加载，避免 N+1
        List<Long> processIds = list.stream().map(XhyChangeApply::getProcessId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyProcess> processMap = processIds.isEmpty() ? Collections.emptyMap() : processService.findByIds(shId, processIds).stream().collect(Collectors.toMap(XhyProcess::getId, e -> e, (a, b) -> a));
        // 缴费节点名称、类型
        List<Long> nodeIds = processMap.values().stream().map(XhyProcess::getNodeId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyProcessNode> nodeMap = new HashMap<>();
        for (Long nodeId : nodeIds) {
            XhyProcessNode node = processTemplateService.getNodeById(nodeId);
            if (node != null) {
                nodeMap.put(nodeId, node);
            }
        }
        // 批量加载 py_id 关联的支付单，用于列表展示支付状态（避免按申请逐条查 order_sn）
        List<Integer> pyIds = list.stream().map(XhyChangeApply::getPyId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        final Map<Integer, TkPayNotify> payNotifyByPyId;
        if (CollUtil.isEmpty(pyIds)) {
            payNotifyByPyId = Collections.emptyMap();
        } else {
            // getByIds 已改为按支付单 id 返回 Map，无需再自行 toMap
            payNotifyByPyId = payNotifyService.getByIds(pyIds);
        }
        List<MyChangeApplyVo> voList = list.stream().map(apply -> buildMyChangeApplyVo(shId, apply, processMap, nodeMap, payNotifyByPyId)).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>();
        map.put("total", (int) total);
        map.put("list", voList);
        return map;
    }

    /**
     * 仅查询当前用户审核中的变更申请是否停在缴费节点，供角标使用，避免走完整列表。
     */
    @Override
    public ChangeApplyTodoStatusVo getMyTodoStatus(Integer shId, Long applyUserId) {
        AssertUtils.error(shId == null, "协会id不能为空");
        AssertUtils.error(applyUserId == null, "用户信息异常");
        ChangeApplyTodoStatusVo statusVo = new ChangeApplyTodoStatusVo();
        statusVo.setHasUnpaidNode(false);
        ZPExample example = new ZPExample(XhyChangeApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("applyUserId", applyUserId).andEqualTo("auditStatus", 0).andEqualTo("deleted", false);
        List<XhyChangeApply> list = changeApplyMapper.selectByExample(example);
        if (CollUtil.isEmpty(list)) {
            return statusVo;
        }
        List<Long> processIds = list.stream().map(XhyChangeApply::getProcessId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (processIds.isEmpty()) {
            return statusVo;
        }
        Map<Long, XhyProcess> processMap = processService.findByIds(shId, processIds).stream().collect(Collectors.toMap(XhyProcess::getId, e -> e, (a, b) -> a));
        List<Long> nodeIds = processMap.values().stream().filter(process -> Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType())).map(XhyProcess::getNodeId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (nodeIds.isEmpty()) {
            return statusVo;
        }
        Map<Long, XhyProcessNode> nodeMap = processTemplateService.getNodeByIds(shId, nodeIds).stream().collect(Collectors.toMap(XhyProcessNode::getId, e -> e, (a, b) -> a));
        boolean hasUnpaidNode = list.stream().anyMatch(apply -> {
            XhyProcess process = apply.getProcessId() == null ? null : processMap.get(apply.getProcessId());
            if (process == null || !Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType())) {
                return false;
            }
            XhyProcessNode node = nodeMap.get(process.getNodeId());
            return node != null && ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(node.getType());
        });
        statusVo.setHasUnpaidNode(hasUnpaidNode);
        return statusVo;
    }

    /**
     * 组装小程序端列表/详情共用的展示对象（含流程进度、缴费状态）。
     */
    private MyChangeApplyVo buildMyChangeApplyVo(Integer shId, XhyChangeApply apply, Map<Long, XhyProcess> processMap, Map<Long, XhyProcessNode> nodeMap, Map<Integer, TkPayNotify> payNotifyByPyId) {
        MyChangeApplyVo vo = new MyChangeApplyVo();
        vo.setId(apply.getId());
        vo.setShId(apply.getShId());
        vo.setMemberId(apply.getMemberId());
        vo.setChangeType(apply.getChangeType());
        ChangeApplyTypeEnum typeEnum = getByType(apply.getChangeType());
        vo.setChangeTypeName(typeEnum == null ? "" : typeEnum.getDesc());
        vo.setAuditStatus(apply.getAuditStatus());
        vo.setAuditStatusName(buildAuditStatusName(apply.getAuditStatus()));
        vo.setAuditRemark(apply.getAuditRemark());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        vo.setProcessId(apply.getProcessId());
        XhyProcess process = apply.getProcessId() == null ? null : processMap.get(apply.getProcessId());
        if (process != null) {
            vo.setProcessStatus(process.getProcessStatus());
            XhyProcessNode currentNode = nodeMap.get(process.getNodeId());
            if (currentNode != null && Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType())) {
                vo.setCurrentNodeName(currentNode.getName());
                vo.setCurrentNodeType(currentNode.getType());
                vo.setCurrentNodeId(currentNode.getId());
                if (ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(currentNode.getType()) && Objects.equals(apply.getChangeType(), JOB.getType())) {
                    try {
                        vo.setPayAmount(calcJobChangePayFee(shId, apply.getId()));
                    } catch (BizException e) {
                        log.warn("计算变更补缴金额失败 applyId={}：{}", apply.getId(), e.getMessage());
                    } catch (Exception e) {
                        log.error("计算变更补缴金额异常 applyId={}", apply.getId(), e);
                    }
                }
            }
        }
        Integer payStatus = resolveChangeApplyPayStatus(apply, payNotifyByPyId);
        vo.setPayStatus(payStatus);
        // 是否允许取消：审核中 + 未发起/未支付成功
        boolean cancelable = Objects.equals(apply.getAuditStatus(), 0) && (payStatus == null || payStatus != 1);
        vo.setCancelable(cancelable);
        return vo;
    }

    /**
     * 列表场景：优先用 {@code apply.py_id} 对应 {@link TkPayNotify}；
     *
     * @return null 未发起；0 已下单未成功（含线下待审）；1 已支付成功
     */
    private Integer resolveChangeApplyPayStatus(XhyChangeApply apply, Map<Integer, TkPayNotify> payNotifyByPyId) {
        if (apply.getPyId() != null) {
            TkPayNotify n = null;
            if (CollUtil.isNotEmpty(payNotifyByPyId)) {
                n = payNotifyByPyId.get(apply.getPyId());
            }
            if (n == null) {
                n = payNotifyService.getById(apply.getPyId());
            }
            if (n == null || (n.getDeleted() != null && n.getDeleted() == 1)) {
                return null;
            }
            if (n.getPayStatus() != null && n.getPayStatus() == 1) {
                return 1;
            }
            return 0;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChangeApplyPyId(Integer applyId, Integer payNotifyId) {
        if (applyId == null || payNotifyId == null) {
            return;
        }
        XhyChangeApply u = new XhyChangeApply();
        u.setId(applyId);
        u.setPyId(payNotifyId);
        u.setUpdateTime(new Date());
        changeApplyMapper.updateByPrimaryKeySelective(u);
    }

    private String buildAuditStatusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
        case 0: 
            return "审核中";
        case 1: 
            return "已通过";
        case -1: 
            return "已驳回";
        case -2: 
            return "已取消";
        default: 
            return "";
        }
    }

    /**
     * 取消变更申请：仅审核中、未支付的可以取消；同步关闭流程，写入审核备注。
     * <p>已支付的不允许取消，避免引入退款流程。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelApply(Integer shId, Integer applyId, Long userId) {
        AssertUtils.error(applyId == null, "参数错误");
        XhyChangeApply apply = getById(applyId);
        AssertUtils.error(apply == null, "变更申请不存在");
        AssertUtils.error(!Objects.equals(apply.getShId(), shId), "无权操作");
        AssertUtils.error(!Objects.equals(apply.getApplyUserId(), userId), "只能取消自己提交的申请");
        AssertUtils.error(apply.getAuditStatus() == null || apply.getAuditStatus() != 0, "申请已处理，无法取消");
        // 已支付禁止取消，避免退款复杂度
        Integer payStatus = resolveChangeApplyPayStatus(apply, null);
        AssertUtils.error(payStatus != null && payStatus == 1, "已发生缴费，无法取消，请联系秘书处");
        // 关闭流程
        if (apply.getProcessId() != null) {
            processApplicationService.cancel(apply.getProcessId());
        }
        // 更新申请状态
        XhyChangeApply update = new XhyChangeApply();
        update.setId(applyId);
        update.setAuditStatus(-2);
        update.setAuditRemark("申请人主动取消");
        update.setUpdateTime(new Date());
        changeApplyMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 计算会员等级变更补差价应缴金额（与入会缴费页职务定价、会员模式一致）。
     * <ul>
     *   <li>终身会籍：补缴 = 目标职务终身标准价 − 当前职务终身标准价，不按剩余日期折算。</li>
     *   <li>固定期限、自然年模式：不折算，补缴 = 新单价×n − 旧单价×n；单价为目标/当前职务的 membership_fees（单期总价）；n
     *       为由<strong>今日</strong>至<strong>已缴费至 payed_to</strong>的剩余天数，按<strong>目标职务</strong>「一期」日历天数折算的周期个数（向上取整，至少 1 天则至少 1 期）。</li>
     *   <li>动态会费按年缴费且原缴费套餐可识别：按剩余会期比例计算目标职务优惠价，并抵扣当前职务未消耗的实际缴费金额；
     *       目标职务无同年限套餐时，按优惠后的年标准价×原缴费年限计价。</li>
     *   <li>无法识别原缴费套餐的动态会费：按剩余会期比例折算。补缴 = (新标准−旧标准)×(完整年/届/缴费期数 + 当期剩余天数÷一年/一届/一缴费期天数)；
     *       一期长度与 n 的口径均按<strong>目标职务</strong>的缴费方式（与变更后入会同档）。</li>
     * </ul>
     * 差价 ≤ 0 时返回 0。数据异常（无法可靠计算）抛出 {@link BizException}，避免误返回 0 被当作无需缴费。
     * 取不到会员当前职务时，旧标准按 0 计，仅影响补差价中的「已缴」一侧。
     */
    @Override
    public BigDecimal calcJobChangePayFee(Integer shId, Integer applyId) {
        AssertUtils.error(applyId == null, "参数错误");
        XhyChangeApply apply = getById(applyId);
        AssertUtils.error(apply == null, "变更申请不存在");
        if (!Objects.equals(apply.getChangeType(), JOB.getType())) {
            return BigDecimal.ZERO;
        }
        XhyMember member = memberService.getMemberById(apply.getMemberId());
        AssertUtils.error(member == null, "会员信息不存在");
        String targetJobIdStr = apply.getAfterInfoMap().get(CHANGE_JOB_ID);
        AssertUtils.error(StrUtil.isBlank(targetJobIdStr), "目标职务信息缺失");
        AssertUtils.error(!NumberUtil.isInteger(targetJobIdStr), "目标职务参数无效");
        Integer targetJobId = Integer.parseInt(targetJobIdStr);
        TKJob targetJob = jobService.findById(targetJobId);
        AssertUtils.error(targetJob == null, "目标职务不存在");
        TKJob currentJob = member.getJobId() == null ? null : jobService.findById(member.getJobId());
        if (Constants.isForever(member.getPayedTo())) {
            return calcLifetimeJobChangePayFee(currentJob, targetJob);
        }
        BigDecimal targetFee = targetJob.getMembershipFees();
        BigDecimal currentFee = currentJob == null ? BigDecimal.ZERO : currentJob.getMembershipFees();
        targetFee = targetFee == null ? BigDecimal.ZERO : targetFee;
        currentFee = currentFee == null ? BigDecimal.ZERO : currentFee;
        //目标费用小于当前费用 则不用补差价
        if (targetFee.compareTo(currentFee) <= 0) {
            return BigDecimal.ZERO;
        }
        ZpRole role = roleService.getByRoleCode(shId, targetJob.getRoleCode());
        AssertUtils.error(role == null || role.getMemberModel() == null, "角色信息缺失");
        // 2=动态会费：按剩余时间比例；1=固定期限、3=自然年：整段周期不折算（计量口径取目标职务缴费模式）
        if (Objects.equals(role.getMemberModel(), 2)) {
            BigDecimal actualPaymentSupplement = calcAnnualJobChangePayFeeByPayment(shId, member, currentJob, targetJob);
            if (actualPaymentSupplement != null) {
                return actualPaymentSupplement;
            }
            return calcJobChangePayFeeDynamic(shId, targetFee, currentFee, member, targetJob);
        }
        if (Objects.equals(role.getMemberModel(), 1) || Objects.equals(role.getMemberModel(), 3)) {
            return calcJobChangePayFeeFixedWindow(shId, targetFee, currentFee, member, targetJob);
        }
        throw new ValidateException("缴费模式异常!");
    }

    /**
     * 按原缴费套餐计算目标职务的同等会期价格，并抵扣当前会期尚未消耗的实际付款。
     */
    private BigDecimal calcAnnualJobChangePayFeeByPayment(Integer shId, XhyMember member, TKJob currentJob, TKJob targetJob) {
        if (currentJob == null || !Objects.equals(currentJob.getFeeType(), 1) || !Objects.equals(targetJob.getFeeType(), 1)) {
            return null;
        }
        Date today = DateUtil.beginOfDay(new Date());
        XhyMembershipPayment currentPayment = membershipPaymentService.findByMemberId(shId, Collections.singletonList(member.getId()), true).stream().filter(payment -> Objects.equals(payment.getJobId(), currentJob.getId())).filter(payment -> !Objects.equals(payment.getSupplementFee(), 1)).filter(payment -> payment.getPayment() != null && payment.getStartTime() != null && payment.getEndTime() != null && payment.getEndTime().after(today)).filter(payment -> StrUtil.isNotBlank(payment.getMemberFeeOptionKey()) && payment.getMemberFeePayYear() != null && payment.getMemberFeePayYear() > 0).max(Comparator.comparing(XhyMembershipPayment::getEndTime)).orElse(null);
        if (currentPayment == null || member.getPayedTo() == null) {
            return null;
        }
        XhyGlobalConfig global = chamberConfigService.getGlobalConfig(shId);
        BigDecimal targetPayment = memberFeeService.getMemberFeePaymentPlans(member, targetJob, global, true).stream().filter(plan -> currentPayment.getMemberFeeOptionKey().equals(plan.getOptionKey())).map(MemberFeePaymentPlan::getAmount).findFirst().orElse(null);
        if (targetPayment == null) {
            BigDecimal targetAnnualFee = memberFeeService.getEffectiveAnnualStandardPrice(member, targetJob);
            if (targetAnnualFee == null || targetAnnualFee.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }
            targetPayment = targetAnnualFee.multiply(BigDecimal.valueOf(currentPayment.getMemberFeePayYear()));
        }
        Date paymentStart = DateUtil.beginOfDay(currentPayment.getStartTime());
        Date paymentEnd = DateUtil.beginOfDay(currentPayment.getEndTime());
        Date remainingStart = today.after(paymentStart) ? today : paymentStart;
        Date memberPayedTo = DateUtil.beginOfDay(member.getPayedTo());
        Date remainingEnd = memberPayedTo.before(paymentEnd) ? memberPayedTo : paymentEnd;
        if (remainingEnd.before(remainingStart)) {
            return BigDecimal.ZERO;
        }
        long totalDays = DateUtil.between(paymentStart, paymentEnd, DateUnit.DAY) + 1;
        long remainingDays = DateUtil.between(remainingStart, remainingEnd, DateUnit.DAY) + 1;
        if (totalDays <= 0 || remainingDays <= 0) {
            return null;
        }
        BigDecimal remainingRatio = BigDecimal.valueOf(remainingDays).divide(BigDecimal.valueOf(totalDays), 8, RoundingMode.HALF_EVEN);
        BigDecimal supplement = targetPayment.subtract(currentPayment.getPayment()).multiply(remainingRatio);
        return supplement.compareTo(BigDecimal.ZERO) > 0 ? supplement.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    /**
     * 终身会籍已覆盖全部后续期间，等级变更只比较两个职务的一次性终身标准价。
     */
    private BigDecimal calcLifetimeJobChangePayFee(TKJob currentJob, TKJob targetJob) {
        BigDecimal currentLifetimePrice = memberFeeService.getJobLifetimeStandardPrice(currentJob);
        AssertUtils.error(currentLifetimePrice == null, "当前会员等级未配置终身价，无法计算补差");
        BigDecimal targetLifetimePrice = memberFeeService.getJobLifetimeStandardPrice(targetJob);
        AssertUtils.error(targetLifetimePrice == null, "目标会员等级未配置终身价，无法变更");
        BigDecimal supplement = targetLifetimePrice.subtract(currentLifetimePrice);
        return supplement.compareTo(BigDecimal.ZERO) > 0 ? supplement.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    /**
     * 固定 / 自然年：补缴 = 新单价×n − 旧单价×n。<br>
     * membership_fees 为单笔年费/届费/多单年总价；n 由「今日→已缴费至」剩余天数 ÷ 目标职务一期天数（向上取整），与动态模式下「一期」天数口径一致。
     */
    private BigDecimal calcJobChangePayFeeFixedWindow(Integer shId, BigDecimal targetFee, BigDecimal currentFee, XhyMember member, TKJob targetJob) {
        int n = resolveFixedSupplementPeriodCountFromPayedTo(shId, member, targetJob);
        if (n <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal sup = targetFee.multiply(BigDecimal.valueOf(n)).subtract(currentFee.multiply(BigDecimal.valueOf(n)));
        return sup.compareTo(BigDecimal.ZERO) > 0 ? sup.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    /**
     * n：从今日到 {@code member.payedTo} 的剩余自然日数，按目标职务「一期」日历天数折算（向上取整为整期数）；已过期或缺失已缴费至则 0。
     */
    private int resolveFixedSupplementPeriodCountFromPayedTo(Integer shId, XhyMember member, TKJob targetJob) {
        AssertUtils.error(member == null, "会员信息缺失");
        Date end = member.getPayedTo();
        AssertUtils.error(end == null, "已缴费至信息缺失，无法计算固定模式补缴");
        Date start = DateUtil.beginOfDay(new Date());
        if (!end.after(start)) {
            return 0;
        }
        long totalDays = DateUtil.between(start, end, DateUnit.DAY);
        if (totalDays <= 0) {
            return 0;
        }
        XhyGlobalConfig global = chamberConfigService.getGlobalConfig(shId);
        int onePeriodDays = resolveDynamicOnePeriodCalendarDays(targetJob, global);
        if (onePeriodDays <= 0) {
            onePeriodDays = 365;
        }
        return (int) ((totalDays + onePeriodDays - 1) / onePeriodDays);
    }

    /**
     * 动态会费：（新标准−旧标准）×(完整年/届/期 + 本期内剩余天数÷一期日历天数)。<br>
     * 一期天数：与<strong>目标职务</strong>入会档一致——按年=365；按届=届长(年)×365；多年=目标职务 payYear×365。<br>
     * 截止日取已缴费至（与 getJobMembership 动态逻辑一致）。
     */
    private BigDecimal calcJobChangePayFeeDynamic(Integer shId, BigDecimal targetFee, BigDecimal currentFee, XhyMember member, TKJob targetJob) {
        Date end = member.getPayedTo();
        AssertUtils.error(end == null, "已缴费至信息缺失，无法计算动态补缴");
        Date start = DateUtil.beginOfDay(new Date());
        if (!end.after(start)) {
            return BigDecimal.ZERO;
        }
        long totalDays = DateUtil.between(start, end, DateUnit.DAY);
        if (totalDays <= 0) {
            return BigDecimal.ZERO;
        }
        XhyGlobalConfig global = chamberConfigService.getGlobalConfig(shId);
        int onePeriodCalendarDays = resolveDynamicOnePeriodCalendarDays(targetJob, global);
        if (onePeriodCalendarDays <= 0) {
            onePeriodCalendarDays = 365;
        }
        long fullPeriods = totalDays / onePeriodCalendarDays;
        long remInPeriod = totalDays % onePeriodCalendarDays;
        BigDecimal factor = BigDecimal.valueOf(fullPeriods).add(BigDecimal.valueOf(remInPeriod).divide(BigDecimal.valueOf(onePeriodCalendarDays), 8, RoundingMode.HALF_EVEN));
        BigDecimal unitDiff = targetFee.subtract(currentFee);
        if (unitDiff.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return unitDiff.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 动态折补中「一期」的日历天数：按入会费计量职务的缴费方式，此处应传<strong>目标职务</strong>。
     */
    private static int resolveDynamicOnePeriodCalendarDays(TKJob feeModeJob, XhyGlobalConfig global) {
        if (feeModeJob == null || feeModeJob.getFeeType() == null) {
            return 365;
        }
        int ft = feeModeJob.getFeeType();
        if (ft == 1) {
            return 365;
        }
        if (ft == 2) {
            int sy = global != null && global.getSessionYears() != null ? global.getSessionYears() : 1;
            sy = Math.max(1, sy);
            return sy * 365;
        }
        if (ft == 4) {
            int py = feeModeJob.getPayYear() != null ? feeModeJob.getPayYear() : 1;
            py = Math.max(1, py);
            return py * 365;
        }
        if (ft == 3) {
            return 365;
        }
        return 365;
    }

    /**
     * 获取小程序发起变更申请缴费需要的节点信息（含动态金额）。
     * 仅会员等级变更（JOB）支持缴费。
     */
    @Override
    public ProcessUserBo getJobChangePayInfo(Integer shId, Integer applyId, Long userId) {
        XhyChangeApply apply = getById(applyId);
        AssertUtils.error(apply == null, "变更申请不存在");
        AssertUtils.error(!Objects.equals(apply.getShId(), shId), "无权操作");
        AssertUtils.error(!Objects.equals(apply.getApplyUserId(), userId), "只能查看自己的申请");
        AssertUtils.error(!Objects.equals(apply.getChangeType(), JOB.getType()), "仅会员等级变更支持缴费");
        AssertUtils.error(apply.getProcessId() == null, "申请尚未发起流程");
        XhyProcess process = processService.findProcessById(apply.getProcessId());
        AssertUtils.error(process == null, "流程不存在");
        AssertUtils.error(!Objects.equals(process.getProcessStatus(), ProcessStatusEnum.AUDITING.getType()), "流程已结束，无需缴费");
        XhyProcessNode currentNode = processTemplateService.getNodeById(process.getNodeId());
        AssertUtils.error(currentNode == null, "流程节点信息缺失");
        AssertUtils.error(!ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(currentNode.getType()), "当前节点不是缴费节点");
        ProcessUserBo userBo = new ProcessUserBo();
        userBo.setProcessId(process.getId());
        userBo.setSubjectId((long) apply.getId());
        userBo.setNodeId(currentNode.getId());
        userBo.setNodeType(currentNode.getType());
        userBo.setNodeName(currentNode.getName());
        userBo.setProcessStatus(process.getProcessStatus());
        userBo.setFeeAmount(calcJobChangePayFee(shId, apply.getId()));
        return userBo;
    }

    /**
     * 实现 OrderTitleService：用于在支付记录里展示订单标题
     */
    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<Integer> applyIds = ids.stream().map(e -> Integer.parseInt(e.toString())).collect(Collectors.toList());
        List<XhyChangeApply> applies = getByIds(applyIds);
        Map<String, String> result = new HashMap<>();
        for (XhyChangeApply apply : applies) {
            ChangeApplyTypeEnum typeEnum = getByType(apply.getChangeType());
            String title = (typeEnum == null ? "会员变更" : typeEnum.getDesc()) + "缴费";
            result.put(String.valueOf(apply.getId()), title);
        }
        return result;
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(14);
    }
}
