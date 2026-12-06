package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberApplyMapper;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.dto.MemberApplyDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;

/**
 * 入会申请服务实现（核心CRUD + 查询），
 * 审核逻辑委托给 {@link UserApplyAuditService}，
 * 导出逻辑委托给 {@link UserApplyExportService}
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class UserApplyServiceImpl implements UserApplyService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserApplyServiceImpl.class);
    @Resource
    private XhyMemberApplyMapper memberApplyMapper;
    // 入会申请只读查询（含「已有进行中申请」校验）走只读服务，与环内调用方共用一份实现（#4049 环3）
    @Autowired
    private UserApplyQueryService userApplyQueryService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberBranchService branchService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberWriteOrchestrationHandler orchestrationHandler;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ClassificationService classificationService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private StatisticsReportTemporaryService statisticsReportTemporaryService;
    @Resource
    private ProcessService processService;
    @Autowired
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private PractitionerService practitionerService;
    // 拆分出的子服务
    // 原为 @Lazy（历史上为遮蔽某个装配环而加）；该环在后续重构中已消失，#4049 收尾时实测
    // 两个装配了 member 域的上下文（xhy-api、xhy-super-admin）在 allow-circular-references=false 下
    // 去掉 @Lazy 均可正常启动，故回收成 eager 注入。
    @Autowired
    private UserApplyAuditService userApplyAuditService;

    // ==================== 委托方法（审核 → UserApplyAuditService） ====================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refuse(Integer shId, String reason, Long applyId) {
        userApplyAuditService.refuse(shId, reason, applyId);
    }

    @Override
    public void ignore(Long applyId) {
        userApplyAuditService.ignore(applyId);
    }

    @Override
    public void ignore(Long applyId, Integer shId) {
        userApplyAuditService.ignore(applyId, shId);
    }

    @Override
    public void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId) {
        userApplyAuditService.audit(applyDto, userId, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoAudit(Integer shId, Integer payId) {
        userApplyAuditService.autoAudit(shId, payId);
    }

    @Override
    public void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId) {
        userApplyAuditService.batchResendPayNotice(shId, applyIds, userId);
    }

    @Override
    public void autoPass(XhyMemberApply memberApply) {
        userApplyAuditService.userGetPass(memberApply);
    }

    @Override
    public void closeApply(Long id, Integer shId) {
        userApplyAuditService.closeApply(id, shId);
    }

    @Override
    public void revokeApply(Long applyId, Long userId) {
        userApplyAuditService.revokeApply(applyId, userId);
    }

    // ==================== 查询方法 ====================
    @Override
    public Integer getNotAuditCount(Integer shId, Integer applyType, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("auditStatus", 0).andEqualTo("applyType", applyType);
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        if (branchId == null || branchId == 0) {
            criteria.andIn("applyStatus", Lists.newArrayList(ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus(), ApplyStatusEnum.WAIT_CHECK.getStatus(), ApplyStatusEnum.WAIT_VOTE.getStatus(), ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus()));
        }
        return memberApplyMapper.selectCountByExample(example);
    }

    @Override
    public Map<String, Object> getList(ApplyUserDto applyUserDto, Long userId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        AssertUtils.error(admin == null, "未找到管理员信息！");
        // 分会管理员只能看本机构的申请：未传机构按本机构，传了别的机构直接无访问权限
        Integer branchId = branchScopeGuard.scopeBranch(applyUserDto.getBranchId());
        applyUserDto.setBranchId(branchId);
        Integer shId = applyUserDto.getShId();
        int notAuditCount = getNotAuditCount(shId, applyUserDto.getApplyType(), branchId);
        List<XhyMemberApply> list = getMemberApplies(applyUserDto);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        if (applyUserDto.getNeedPage()) {
            map.put("count", ((int) PageInfo.of(list).getTotal()));
        }
        map.put("notAuditCount", notAuditCount);
        return map;
    }

    @Override
    public List<XhyMemberApply> getMemberApplies(ApplyUserDto applyUserDto) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", applyUserDto.getShId()).andEqualTo("deleted", 0).andEqualTo("applyType", applyUserDto.getApplyType());
        if (applyUserDto.getBranchId() != null) {
            example.and().orEqualTo("branchId", applyUserDto.getBranchId()).orEqualTo("offerBranch", applyUserDto.getBranchId());
        }
        if (applyUserDto.getMemberType() != null) {
            criteria.andEqualTo("memberType", applyUserDto.getMemberType()).andEqualTo("practitionerType", applyUserDto.getPractitionerType());
        }
        if (applyUserDto.getStartTime() != null) {
            criteria.andBetween("auditTime", applyUserDto.getStartTime(), applyUserDto.getEndTime());
        }
        if (applyUserDto.getAuditStatus() != null) {
            if (applyUserDto.getAuditStatus() == 0 && (applyUserDto.getBranchId() == null || applyUserDto.getBranchId() == 0)) {
                criteria.andIn("applyStatus", Lists.newArrayList(ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus(), ApplyStatusEnum.WAIT_CHECK.getStatus(), ApplyStatusEnum.WAIT_VOTE.getStatus(), ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus()));
            }
            criteria.andEqualTo("auditStatus", applyUserDto.getAuditStatus());
        }
        if (applyUserDto.getNodeId() != null) {
            List<Long> processIds = processService.getProcessIdByNodeId(applyUserDto.getShId(), applyUserDto.getNodeId());
            if (CollUtil.isEmpty(processIds)) {
                throw new ValidateException("暂无记录");
            }
            criteria.andIn("processId", processIds);
        }
        // 携带了关键字
        if (StringUtils.isNotBlank(applyUserDto.getKeyword())) {
            // 根据查询类型和关键字 查询主体id
            List<Long> subjectIds = getSearchSubjectIds(applyUserDto.getShId(), applyUserDto.getMemberType(), applyUserDto.getKeyword());
            // 如果subjectIds为空 直接返回
            if (subjectIds.isEmpty()) {
                throw new ValidateException("暂无记录");
            }
            criteria.andIn("subjectId", subjectIds);
        }
        example.setOrderByClause("create_time desc");
        if (applyUserDto.getNeedPage()) {
            PageHelper.startPage(applyUserDto.getPage(), applyUserDto.getLimit());
        }
        List<XhyMemberApply> list = memberApplyMapper.selectByExample(example);
        setOtherInfo(applyUserDto.getShId(), list, applyUserDto.getApplyType());
        return list;
    }

    @Override
    public List<XhyMemberApply> getListByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        List<XhyMemberApply> list = memberApplyMapper.selectByExample(example);
        setOtherInfo(shId, list, 11);
        return list;
    }

    private void setOtherInfo(int shId, List<XhyMemberApply> list, Integer applyType) {
        // 加载支付信息/证书信息
        List<Integer> payIds = list.stream().map(XhyMemberApply::getPayId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, TkPayNotify> payNotifyMap = payNotifyService.getByIds(payIds);
        // 加载审核人信息
        List<Long> processIds = list.stream().map(XhyMemberApply::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, ProcessUserBo> processUserBoMap = processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
        List<Long> memberIds = list.stream().map(XhyMemberApply::getMemberId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, Long> mcMap = memberService.getByIds(memberIds).stream().collect(Collectors.toMap(XhyMember::getId, XhyMember::getMcId));
        Map<Long, XhyMember> offerLinkMemberMap = new HashMap<>();
        Map<Long, XhyCompany> offerLinkCompanyMap = new HashMap<>();
        // 设置任职来源
        if (applyType == 13) {
            List<Long> linkIds = list.stream().map(XhyMemberApply::getLinkId).filter(Objects::nonNull).collect(Collectors.toList());
            List<XhyMember> offerLinkMembers = memberService.getByIds(linkIds);
            offerLinkMemberMap.putAll(offerLinkMembers.stream().collect(Collectors.toMap(XhyMember::getId, Function.identity())));
            list.forEach(e -> {
                XhyMember linkMember = offerLinkMemberMap.get(e.getLinkId());
                e.setOfferSource(linkMember == null ? null : linkMember.getMemberType());
            });
            List<Long> offerCompanyIds = offerLinkMembers.stream().filter(e -> Objects.equals(e.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).map(XhyMember::getCompanyId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            offerLinkCompanyMap.putAll(companyService.getByIds(offerCompanyIds));
        }
        List<Integer> jobIds = list.stream().map(XhyMemberApply::getApplyJob).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> titleMap = jobService.getTitleMapByIds(jobIds, shId);
        List<Long> userIds = list.stream().filter(e -> e.getMemberType() == 1).map(XhyMemberApply::getSubjectId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> companyIds = list.stream().filter(e -> e.getMemberType() == 2).map(XhyMemberApply::getSubjectId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> opUserIds = list.stream().map(XhyMemberApply::getOpUser).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> shareUserIds = list.stream().map(XhyMemberApply::getShareUser).filter(e -> e != null && e > 0).collect(Collectors.toList());
        userIds.addAll(opUserIds);
        userIds.addAll(shareUserIds);
        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
        list.forEach(e -> {
            XhyUser user = userMap.getOrDefault(e.getSubjectId(), new XhyUser());
            XhyUser opUser = userMap.getOrDefault(e.getOpUser(), new XhyUser());
            XhyUser shareUser = userMap.getOrDefault(e.getShareUser(), new XhyUser());
            XhyCompany company = companyMap.getOrDefault(e.getSubjectId(), new XhyCompany());
            if (processUserBoMap != null && e.getProcessId() != null && processUserBoMap.containsKey(e.getProcessId())) {
                e.setProcessUserBo(processUserBoMap.get(e.getProcessId()));
            }
            e.setOpUsername(opUser.getUsername());
            e.setShareUsername(shareUser.getUsername());
            e.setMobile(opUser.getMobile());
            e.setApplySubject(e.getMemberType() == 1 ? user.getUsername() : company.getCompanyName());
            String companyName = e.getMemberType() == 2 ? company.getCompanyName() : "";
            if (applyType == 13) {
                XhyMember offerLinkMember = offerLinkMemberMap.get(e.getLinkId());
                if (offerLinkMember != null && offerLinkMember.getCompanyId() != null) {
                    XhyCompany offerCompany = offerLinkCompanyMap.get(offerLinkMember.getCompanyId());
                    if (offerCompany != null && StringUtils.isNotBlank(offerCompany.getCompanyName())) {
                        companyName = offerCompany.getCompanyName();
                    }
                }
            }
            e.setCompanyName(companyName);
            TkPayNotify payNotify = payNotifyMap.get(e.getPayId());
            if (payNotify != null) {
                e.setPayType(payNotify.getPayType());
                e.setPayActualFee(payNotify.getActualFee());
                e.setPayResult(payNotify.getPayResult());
            }
            e.setMemberCertId(mcMap.get(e.getMemberId()));
            if (e.getApplyJob() != null) {
                e.setApplyJobName(titleMap.get(e.getApplyJob().toString()));
            }
        });
    }

    /**
     * 根据会员类型和关键字搜索对应主体
     *
     * @param shId       商会id
     * @param memberType 会员类型
     * @param keyword    关键字
     * @return 主体id
     */
    private List<Long> getSearchSubjectIds(Integer shId, Integer memberType, String keyword) {
        // 是否查询对应主体
        boolean queryUsers = Objects.equals(memberType, 1) || memberType == null;
        boolean queryCompanies = Objects.equals(memberType, 2) || memberType == null;
        List<Long> subjectIds = new ArrayList<>();
        // 查询用户
        if (queryUsers) {
            // 有查询个人用户的 就用姓名和单位名称模糊匹配
            subjectIds.addAll(userService.getIdsByUsername(shId, keyword));
        }
        // 查询单位
        if (queryCompanies) {
            // 查询单位是 先是单位名称匹配上的
            subjectIds.addAll(companyService.getByCompanyName(shId, keyword).stream().map(XhyCompany::getId).collect(Collectors.toList()));
            // 然后查询满足姓名的单位管理员
            List<Long> adminUserIds = userService.getIdsByUsername(shId, keyword);
            subjectIds.addAll(companyService.getCompanyIdsByAdminIds(shId, adminUserIds));
        }
        return subjectIds;
    }

    // ==================== 申请提交/创建方法 ====================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> insertChamberApplyProcess(MemberApplyDto dto, XhyPrincipal principal) {
        XhyMemberApply memberApply = dto.getMemberApply();
        if (memberApply.getBranchId() == null) {
            memberApply.setBranchId(0);
        }
        // 如果选了任职机构，校验任职职务必填
        if (memberApply.getOfferBranch() != null && memberApply.getOfferJob() == null) {
            throw new ValidateException("请选择拟任职职务！");
        }
        validMemberApplyBranch(memberApply);
        validOfferApplyBranch(memberApply);
        // 校验申请的任职职务是否合法
        validOfferJob(memberApply);
        Long userId = principal.getUserId();
        List<FormFieldBo> formAnswers = dto.getFormAnswers();
        Long shareUser = dto.getShareUser();
        Map<String, Object> data = new HashMap<>();
        boolean isNewCommit = memberApply.getId() == null;
        // 添加申请主体到DB
        upsertApplySubject(formAnswers, memberApply);
        Date date = new Date();
        if (isNewCommit) {
            memberApply.setId(SequenceUtils.getLongSequence());
            memberApply.setCreateTime(date);
            memberApply.setOpUser(userId);
            memberApply.setOpCompany(principal.getCompanyId());
            memberApply.setShareUser(shareUser);
            memberApply.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
            memberApplyMapper.insertSelective(memberApply);
        } else {
            // 驳回重填
            memberApply.setUpdateTime(new Date());
            memberApply.setOpCompany(principal.getCompanyId());
            memberApplyMapper.updateByPrimaryKeySelective(memberApply);
        }
        // 答案插入到结果表
        saveApplyAnswer(memberApply, formAnswers);
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(memberApply.getShId());
        Integer processTemplateId = memberApply.getMemberType() == 1 ? processConfig.getMemberApply() : memberApply.getMemberType() == 4 ? processConfig.getMemberOfferApply() : processConfig.getCompanyMemberApply();
        if (processTemplateId == null || processTemplateId == 0) {
            throw new BizException("未配置入会申请流程，请联系秘书处");
        }
        // 处理流程
        if (isNewCommit) {
            XhyProcess process;
            process = processApplicationService.start(StartProcessRequest.builder().shId(memberApply.getShId()).subjectId(memberApply.getId()).processType(ProcessTypeEnum.memberApply(memberApply.getApplyType()).getType()).processTemplateId(processTemplateId).applyUserId(userId).build());
            // 流程后memberApply的部分信息可能发生变化，需要重新查询最新memberApply
            memberApply = getById(memberApply.getId());
            memberApply.setProcessId(process.getId());
        } else {
            if (memberApply.getProcessId() == null || memberApply.getOpUser() == null) {
                memberApply = memberApplyMapper.selectByPrimaryKey(memberApply.getId());
            }
            ProcessAuditDto resubmitDto = new ProcessAuditDto(memberApply.getProcessId(), memberApply.getOpUser(), 1, "补充材料，重新提交");
            processApplicationService.audit(resubmitDto);
        }
        // 流程后memberApply的部分信息可能发生变化，需要重新查询最新memberApply
        memberApply = memberApplyMapper.selectByPrimaryKey(memberApply.getId());
        statisticsReportTemporaryService.addStatisticsReportTemporaryByShId(dto.getMemberApply().getShId(), 5);
        // 加载审核人信息
        ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(memberApply.getShId(), memberApply.getProcessId());
        data.put("processUserBo", processUserBo);
        // 根据流程状态更新入会申请状态
        changeApplyStatus(memberApply, processUserBo);
        memberApplyMapper.updateByPrimaryKeySelective(memberApply);
        data.put("errno", 0);
        data.put("applyId", memberApply.getId());
        return data;
    }

    private void validOfferJob(XhyMemberApply memberApply) {
        if (memberApply.getOfferJob() == null) {
            return;
        }
        List<TKJob> applyJobs = jobService.getOfferApplyJobs(memberApply.getShId(), memberApply.getApplyJob(), memberApply.getOfferBranch());
        TKJob job = applyJobs.stream().filter(e -> Objects.equals(e.getId(), memberApply.getOfferJob())).findAny().orElse(null);
        AssertUtils.error(job == null, "拟任职职务不合法！");
    }

    private void validOfferApplyBranch(XhyMemberApply memberApply) {
        if (memberApply.getOfferBranch() == null) {
            return;
        }
        Integer memberType = memberApply.getMemberType();
        if (memberType == null || (memberType != 1 && memberType != 2)) {
            memberType = 1;
        }
        boolean allowed = chamberBranchService.isOfferApplyBranchAllowed(memberApply.getShId(), memberApply.getOfferBranch(), memberType);
        AssertUtils.error(!allowed, "所选任职机构不可申请！");
    }

    private void validMemberApplyBranch(XhyMemberApply memberApply) {
        Integer memberType = memberApply.getMemberType();
        if (memberType == null) {
            memberType = 1;
        } else if (memberType != 1 && memberType != 2) {
            return;
        }
        boolean allowed = chamberBranchService.isMemberApplyBranchAllowed(memberApply.getShId(), memberApply.getBranchId(), memberType);
        AssertUtils.error(!allowed, "所选入会所属不可申请！");
    }

    private void saveApplyAnswer(XhyMemberApply memberApply, List<FormFieldBo> answerList) {
        Long formId = userApplyAuditService.getApplyFormId(memberApply);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(memberApply.getShId());
        answer.setAnswers(answerList);
        answer.setRecordId(memberApply.getId());
        answer.setFormId(formId);
        formService.saveAnswers(answer, false);
    }

    private void upsertApplySubject(List<FormFieldBo> answerList, XhyMemberApply memberApply) {
        Integer shId = memberApply.getShId();
        Integer memberType = memberApply.getMemberType();
        Long formId = userApplyConfigService.getMemberApplyFormId(shId, memberType, memberApply.getPractitionerType());
        AssertUtils.check(formId != null, "表单不存在！");
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        List<XhyFormPage> pageList = formService.getPageList(shId, formId);
        Map<Long, XhyFormPage> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, Function.identity()));
        Map<Integer, Long> flagPageMap = pageList.stream().filter(e -> e.getFlag() != null).collect(Collectors.toMap(XhyFormPage::getFlag, XhyFormPage::getId));
        Map<Long, XhyFormField> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
        CompanyFormDto company = new CompanyFormDto();
        UserFormDto user = new UserFormDto();
        // 获取系统会员字段
        List<XhyClassification> classificationList = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
        Map<String, Integer> tagMap = classificationList.stream().collect(Collectors.toMap(XhyClassification::getTagName, XhyClassification::getId, (a, b) -> a));
        List<FormFieldBo> subjectFieldAns = getApplySubjectFormAnswer(answerList, fieldMap, tagMap, pageMap);
        Map<Long, List<FormFieldBo>> pageAnswerMap = subjectFieldAns.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        // 如果负责人页不是必须提交，则可以不提交负责人信息，即手机号可以为空
        XhyFormPage primaryPage = pageList.stream().filter(e -> e.getFlag() != null && e.getFlag() == SubjectEnum.PERSON_FIELD_FORM.getSubjectType()).findAny().orElse(null);
        boolean mobileMust = primaryPage != null && primaryPage.getRequired();
        user.setShId(shId);
        user.setFormAnswers(pageAnswerMap.getOrDefault(flagPageMap.get(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()), new ArrayList<>()));
        user.fillPropertyValues();
        user.setGender(GenderEnum.getByDesc(user.getGender()));
        if (memberType == 2) {
            company.setFormAnswers(pageAnswerMap.get(flagPageMap.get(SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())));
            company.fillPropertyValues();
        }
        if (StringUtils.isBlank(user.getCompanyName())) {
            user.setCompanyName(company.getCompanyName());
        }
        // 添加单位名称字段答案
        orchestrationHandler.ensureContactCompanyNameFormField(user);
        userService.updatePersonInfo(user, mobileMust ? OpEnum.PERSON.getCode() : OpEnum.SYSTEM_ADMIN.getCode(), true, false);
        if (memberType == 2) {
            XhyCompany exist = companyService.getExistByCompanyName(shId, company.getCompanyName());
            if (exist != null) {
                company.setCompanyId(exist.getId());
                company.setAdminId(user.getUserId());
            }
            // 如果单位没有绑定管理员，将代表人设置成单位管理员
            if (company.getAdminId() == null) {
                company.setAdminId(user.getUserId());
            }
            company.setShId(shId);
            companyService.upsertCompanyInfo(company, OpEnum.PERSON.getCode());
            memberApply.setSubjectId(company.getCompanyId());
        } else {
            memberApply.setSubjectId(user.getUserId());
        }
        // 校验主体是否已经在申请
        Integer branchId = checkMemberExist(memberApply, shId, user);
        checkApplyExist(memberApply, branchId);
    }

    private List<FormFieldBo> getApplySubjectFormAnswer(List<FormFieldBo> answerList, Map<Long, XhyFormField> fieldMap, Map<String, Integer> tagMap, Map<Long, XhyFormPage> pageMap) {
        List<FormFieldBo> subjectFieldAns = new ArrayList<>();
        // 负责人手机号
        String primaryMobile = "";
        // 联络人手机号
        String concatMobile = "";
        for (FormFieldBo answerVo : answerList) {
            XhyFormField field = fieldMap.get(answerVo.getId());
            String answer = answerVo.getAnswer();
            List<FormAnswerItem> answers = answerVo.getAnswerItems();
            if (field == null) {
                continue;
            }
            // 填充字段属性
            BeanUtils.copyProperties(field, answerVo);
            if (answers.isEmpty()) {
                answers = answerVo.dealAnswer(answer, tagMap, false);
            }
            answerVo.setAnswerItems(answers);
            // 没有答案的字段不处理
            if (StringUtils.isBlank(answer) && answerVo.getSubFormAnswers() == null) {
                continue;
            }
            XhyFormPage formPage = pageMap.get(field.getPageId());
            AssertUtils.check(formPage != null, "表单页面不存在！");
            // 获取联络人和代表人的手机号
            if (formPage.getFlag() != null && SubjectEnum.PERSON_FIELD_FORM.getSubjectType() == formPage.getFlag() && MOBILE.getFieldProperty().equals(field.getFieldProperty())) {
                primaryMobile = answer;
            } else if (formPage.getFlag() != null && SubjectEnum.CONTACT_FIELD_FORM.getSubjectType() == formPage.getFlag() && MOBILE.getFieldProperty().equals(field.getFieldProperty())) {
                concatMobile = answer;
            }
            if (formPage.getFlag() == null || !Arrays.asList(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), SubjectEnum.COMPANY_FIELD_FORM.getSubjectType()).contains(formPage.getFlag())) {
                continue;
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(answerVo, formFieldBo);
            formFieldBo.setId(field.getRefId());
            formFieldBo.setSubFormAnswers(answerVo.getSubFormAnswers());
            subjectFieldAns.add(formFieldBo);
        }
        AssertUtils.error(CommonUtil.isNotBlank(primaryMobile) && Objects.equals(primaryMobile, concatMobile), "联络人手机号和代表人手机号不能相同");
        return subjectFieldAns;
    }

    private Integer checkMemberExist(XhyMemberApply memberApply, Integer shId, UserFormDto user) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Integer branchId = globalConfig.getIndependentBranch() ? memberApply.getBranchId() : null;
        if (memberApply.getMemberType().equals(MemberTypeEnum.PERSONAL.getMemberType())) {
            // 判断当前用户是否已经是会员
            boolean exist = memberService.existPersonMember(memberApply.getShId(), memberApply.getSubjectId(), branchId);
            if (exist) {
                XhyUser existUser = userService.getById(memberApply.getSubjectId());
                throw new ValidateException("您正在申请的{}已是会员，请勿重复申请！", Objects.equals(existUser.getMobile(), user.getMobile()) ? "手机号码" : "身份证");
            }
        }
        if (memberApply.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType())) {
            // 判断当前单位是否已经是会员
            boolean exist = memberService.existMemberByCompanyIdAndBranchId(memberApply.getShId(), branchId, memberApply.getSubjectId());
            if (exist) {
                throw new ValidateException("单位名称已存在于单位会员中，请勿重复申请！！");
            }
        }
        return branchId;
    }

    @Override
    public void checkApplyExist(XhyMemberApply memberApply, Integer branchId) {
        // 实现已迁至 UserApplyQueryService（只读服务），此处保留对外方法做转发（#4049 环3）
        userApplyQueryService.checkApplyExist(memberApply, branchId);
    }

    @Override
    public void update(XhyMemberApply updateItem) {
        updateItem.setUpdateTime(new Date());
        memberApplyMapper.updateByPrimaryKeySelective(updateItem);
    }

    // ==================== 查询辅助方法 ====================
    @Override
    public XhyMemberApply getUnfinishedRecord(Integer shId, Long userId, Integer applyType) {
        if (userId == 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("opUser", userId).andEqualTo("applyType", applyType).andNotEqualTo("applyStatus", ApplyStatusEnum.COMPLETE.getStatus()).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        XhyMemberApply memberApply = memberApplyMapper.selectByExampleLimitOne(example);
        if (memberApply != null && Objects.equals(applyType, 13)) {
            fillMemberOfferRepresentCompanyName(memberApply);
        }
        // 回填关联订单支付状态，供小程序识别「对公转账驳回（-4）」后引导重传凭证。
        // 必须放在 setProcessInfo 之前：注入流程节点后 getApplyStatus() 会按节点改写状态（61 会被改写成 0），
        // 此处需要的是库内原始申请状态。
        fillPayStatus(memberApply);
        setProcessInfo(memberApply);
        return memberApply;
    }

    /**
     * 待确认支付阶段回填关联支付订单状态。
     * 只在「待确认到账（1）/ 审核通过待确认到账（61）」且存在支付订单时查询，
     * 其他审批节点与任职申请（无缴费流程）直接跳过，避免每次打开入会页多一次查库。
     */
    private void fillPayStatus(XhyMemberApply memberApply) {
        if (memberApply == null || memberApply.getPayId() == null || memberApply.getPayId() <= 0) {
            return;
        }
        // 仅支付待确认阶段需要该状态
        Integer applyStatus = memberApply.getApplyStatus();
        if (!Objects.equals(applyStatus, ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus()) && !Objects.equals(applyStatus, ApplyStatusEnum.PASS_CONFIRM_PAY.getStatus())) {
            return;
        }
        TkPayNotify payNotify = payNotifyService.getById(memberApply.getPayId());
        // 同协会 + 未删除校验：避免跨租户或已删订单的支付状态透出给小程序
        if (payNotify == null || !Objects.equals(payNotify.getShId(), memberApply.getShId()) || !Objects.equals(payNotify.getDeleted(), 0)) {
            return;
        }
        memberApply.setPayStatus(payNotify.getPayStatus());
    }

    /**
     * 任职申请：与 {@link com.shy.db.service.MemberOfferService#getApplyAnswers} 一致，按 linkId 解析代表单位名称。
     */
    private void fillMemberOfferRepresentCompanyName(XhyMemberApply memberApply) {
        if (memberApply == null || memberApply.getLinkId() == null || memberApply.getLinkId() <= 0) {
            return;
        }
        XhyMember linkMember = memberService.getMemberById(memberApply.getLinkId());
        if (linkMember != null && linkMember.getCompanyId() != null) {
            XhyCompany company = companyService.findById(linkMember.getCompanyId(), false);
            if (company != null) {
                memberApply.setCompanyName(company.getCompanyName());
            }
        }
    }

    private void setProcessInfo(XhyMemberApply memberApply) {
        if (memberApply != null && memberApply.getProcessId() != null) {
            // 加载审核人信息
            ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(memberApply.getShId(), memberApply.getProcessId());
            memberApply.setProcessUserBo(processUserBo);
        }
    }

    @Override
    public List<XhyMemberApply> getByPayId(Integer shId, Integer payId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("payId", payId);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> getByIds(List<Long> applyIds) {
        if (applyIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andIn("id", applyIds);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public void batchUpdate(List<XhyMemberApply> applies) {
        memberApplyMapper.batchUpdateSelective(applies);
    }

    @Override
    public BigDecimal getApplyInfoByIds(Integer shId, List<Long> applyIds) {
        AssertUtils.error(applyIds.isEmpty(), "请选择待支付的记录！");
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("shId", shId).andIn("id", applyIds);
        List<XhyMemberApply> memberApplies = memberApplyMapper.selectByExample(example);
        List<Integer> jobIds = memberApplies.stream().map(XhyMemberApply::getApplyJob).distinct().collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        return memberApplies.stream().map(e -> memberService.getMembershipPayFeeByApply(e, jobMap.get(e.getApplyJob()), 1, chamberSetting)).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    @Override
    public List<XhyMemberApply> getOrderDetail(Integer shId, Integer payId) {
        List<XhyMemberApply> list = getByPayId(shId, payId);
        AssertUtils.error(list.isEmpty(), "未找到申请记录！");
        return list.stream().flatMap(e -> {
            TKJob job = null;
            if (e.getApplyJob() != null) {
                job = jobService.findById(e.getApplyJob());
            }
            if (e.getMemberType() == 1) {
                XhyUser user = userService.getById(e.getSubjectId());
                e.setApplySubject(user.getUsername());
            } else {
                XhyCompany company = companyService.findById(e.getSubjectId(), false);
                e.setApplySubject(company.getCompanyName());
            }
            e.setApplyJobName(job == null ? null : job.getJobName());
            return Stream.of(e);
        }).collect(Collectors.toList());
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds) {
        Map<Long, String> result = new HashMap<>();
        List<XhyMemberApply> memberApplyList = getByIds(applyIds);
        if (CommonUtil.collectionIsNotNull(memberApplyList)) {
            List<Integer> jobIds = memberApplyList.stream().map(XhyMemberApply::getApplyJob).collect(Collectors.toList());
            Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
            Map<Integer, String> branchMap = branchService.getBranchMap(shId, true);
            List<Long> userIds = memberApplyList.stream().filter(e -> e.getMemberType() == 1).map(XhyMemberApply::getSubjectId).collect(Collectors.toList());
            Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
            List<Long> companyIds = memberApplyList.stream().filter(e -> e.getMemberType() == 2).map(XhyMemberApply::getSubjectId).collect(Collectors.toList());
            Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
            for (XhyMemberApply memberApply : memberApplyList) {
                String subjectName = memberApply.getMemberType() == 1 ? userMap.getOrDefault(memberApply.getSubjectId(), new XhyUser()).getUsername() : companyMap.getOrDefault(memberApply.getSubjectId(), new XhyCompany()).getCompanyName();
                result.put(memberApply.getId(), "申请" + branchMap.get(memberApply.getBranchId()) + jobMap.getOrDefault(memberApply.getApplyJob(), new TKJob()).getJobName() + "(" + subjectName + ")");
            }
        }
        return result;
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject, boolean offerApply) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return memberApplyMapper.searchProcessIdsByApplySubject(shId, applySubject, offerApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadApplyScanResource(Long memberApplyId, String applyScanResource, Long userId) {
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKey(memberApplyId);
        AssertUtils.error(memberApply == null, "申请记录不存在");
        Long formId = userApplyAuditService.getApplyFormId(memberApply);
        XhyFormField field = formService.getFieldByProperty(memberApply.getShId(), formId, APPLY_SCAN_RESOURCE.getFieldProperty());
        if (field != null) {
            formService.updateFieldAns(field.getShId(), formId, memberApply.getId(), field.getPageId(), applyScanResource, APPLY_SCAN_RESOURCE.getFieldProperty());
        }
        Map<String, Object> result = new HashMap<>();
        if (memberApply.getProcessId() != null) {
            ProcessAuditDto auditDto = new ProcessAuditDto(memberApply.getProcessId(), userId, 1, applyScanResource);
            // 补充材料只能在「上传登记表」节点提交：页面停留期间流程若已被他人推进，
            // 不声明期望节点就会把当前节点（缴费、审核等）当成这次操作审批掉，这里交给公共的节点校验拦截
            auditDto.setNodeType(ProcessNodeTypeEnum.UPLOAD_APPLY_SCAN_RESOURCE.getCode());
            processApplicationService.audit(auditDto);
            // 加载审核人信息
            ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(memberApply.getShId(), memberApply.getProcessId());
            result.put("processUserBo", processUserBo);
            boolean needUpdate = changeApplyStatus(memberApply, processUserBo);
            if (needUpdate) {
                memberApplyMapper.updateByPrimaryKeySelective(memberApply);
            }
        }
        return result;
    }

    private boolean changeApplyStatus(XhyMemberApply memberApply, ProcessUserBo processUserBo) {
        // 根据流程状态更新入会申请状态
        int applyStatus = memberApply.getApplyStatus();
        memberApply.setProcessUserBo(processUserBo);
        if (applyStatus != memberApply.getApplyStatus()) {
            // 转换申请状态
            memberApply.setApplyStatus(memberApply.getApplyStatus());
            return true;
        }
        return false;
    }

    @Override
    public Map<String, Object> getApplyRecordsByUserId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.or().andEqualTo("shId", shId).andEqualTo("opUser", userId).andEqualTo("applyType", 11).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        List<XhyMemberApply> memberApplies = memberApplyMapper.selectByExample(example);
        setOtherInfo(shId, memberApplies, 11);
        Map<String, Object> map = new HashMap<>();
        map.put("list", memberApplies);
        map.put("count", ((int) PageInfo.of(memberApplies).getTotal()));
        return map;
    }

    @Override
    public TKJob getApplyJobInfo(Integer shId, Long applyId) {
        XhyMemberApply apply = getById(applyId);
        AssertUtils.error(apply == null, "申请记录不存在！");
        if (apply.getApplyJob() == null || apply.getApplyJob() == 0) {
            return null;
        }
        TKJob job = jobService.findById(apply.getApplyJob());
        if (job != null) {
            ZpRole role = roleService.getByRoleCode(shId, job.getRoleCode());
            job.setMemberModel(role.getMemberModel());
            // 重新计算会员价格
            BigDecimal fee = memberService.getMembershipFeeByMemberApply(apply, job);
            job.setMembershipFees(fee);
            attachApplyPayedTo(job, apply);
            memberFeeService.attachApplyMemberFeePriceOptions(apply, job);
        }
        return job;
    }

    /**
     * 申请人与已存在会员关联时，带出已缴费至供前端「只缴本年」等逻辑使用
     */
    private void attachApplyPayedTo(TKJob job, XhyMemberApply apply) {
        Date payedTo = resolveMemberPayedToForApply(apply);
        if (payedTo != null) {
            job.setPayedTo(DateUtil.formatDate(payedTo));
        }
    }

    private Date resolveMemberPayedToForApply(XhyMemberApply apply) {
        if (apply == null) {
            return null;
        }
        XhyMember member = null;
        if (apply.getMemberId() != null && apply.getMemberId() > 0) {
            member = memberService.getMemberById(apply.getMemberId());
        } else if (MemberTypeEnum.PERSONAL.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) {
            List<XhyMember> members = memberUserService.getMemberInfoByUserId(apply.getSubjectId(), MemberTypeEnum.PERSONAL.getMemberType());
            if (CollUtil.isNotEmpty(members)) {
                member = members.stream().filter(m -> m.getShId().equals(apply.getShId()) && Objects.equals(m.getBranchId(), apply.getBranchId())).findFirst().orElse(null);
            }
        } else if (MemberTypeEnum.COMPANY.getMemberType() == apply.getMemberType() && apply.getSubjectId() != null) {
            member = memberService.getByCompanyId(apply.getSubjectId(), apply.getBranchId());
        }
        return member != null ? member.getPayedTo() : null;
    }

    @Override
    public Map<String, Object> getApplyList(Integer shId, Long myUserId, Integer page, Integer limit, Integer applyType) {
        PageHelper.startPage(page, limit);
        List<XhyMemberApply> applyList = findByOpUser(shId, myUserId, applyType);
        // 个人会员
        List<Long> applyUserIds = applyList.stream().filter(e -> e.getMemberType() == 1 && e.getSubjectId() != null).map(XhyMemberApply::getSubjectId).collect(Collectors.toList());
        List<Long> applyCompanyIds = applyList.stream().filter(e -> e.getMemberType() == 2 && e.getSubjectId() != null).map(XhyMemberApply::getSubjectId).collect(Collectors.toList());
        List<Integer> jobIds = applyList.stream().map(XhyMemberApply::getApplyJob).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyService.getByIds(applyCompanyIds);
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(applyUserIds);
        Map<String, String> titleMap = jobService.getTitleMapByIds(jobIds, shId);
        Map<Integer, String> branchMap = branchService.getBranchMap(shId, true);
        applyList.forEach(e -> {
            e.setSubmitName(e.getMemberType() == 1 ? userMap.getOrDefault(e.getSubjectId(), new XhyUser()).getUsername() : companyMap.getOrDefault(e.getSubjectId(), new XhyCompany()).getCompanyName());
            e.setApplyJobName(titleMap.get(String.valueOf(e.getApplyJob())));
            e.setApplyBranchName(branchMap.get(shId));
        });
        Map<String, Object> map = Maps.newHashMap();
        map.put("list", applyList);
        map.put("count", ((int) PageInfo.of(applyList).getTotal()));
        return map;
    }

    @Override
    public void updateShareUser(Long memberApplyId, Long shareUserId) {
        XhyMemberApply memberApply = new XhyMemberApply();
        memberApply.setId(memberApplyId);
        memberApply.setShareUser(shareUserId);
        memberApplyMapper.updateByPrimaryKeySelective(memberApply);
    }

    @Override
    public void updateShareUser(Long memberApplyId, Long shareUserId, Integer shId) {
        XhyMemberApply exist = getByIdAndShId(memberApplyId, shId);
        if (exist == null) {
            throw new ValidateException("未找到申请信息！");
        }
        XhyMemberApply memberApply = new XhyMemberApply();
        memberApply.setId(memberApplyId);
        memberApply.setShareUser(shareUserId);
        memberApplyMapper.updateByPrimaryKeySelective(memberApply);
    }

    // ==================== 其他查询方法 ====================
    @Override
    public String getApplyDocByApplyId(Integer shId, Long applyId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.exportFormDoc(shId, formConfig.getOfferForm(), applyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer) {
        updateMemberApplyFieldAnswer(fieldAnswer, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer, Integer shId) {
        XhyFormField formField = shId == null ? formService.getFieldById(fieldAnswer.getFieldId()) : formService.getFieldById(fieldAnswer.getFieldId(), shId);
        AssertUtils.error(formField == null, "字段不存在");
        XhyMemberApply memberApply = shId == null ? getById(fieldAnswer.getRecordId()) : getByIdAndShId(fieldAnswer.getRecordId(), shId);
        AssertUtils.error(memberApply == null, "未找到申请信息！");
        // 更新memberApply 对应的formAnswer的数据
        formService.upsertSingleFieldAnswer(formField, fieldAnswer);
        // 子表单内字段挂在虚拟页上（表单没有 xhy_form_page 行时读取端约定用 pageId = 0，见 FormServiceImpl.NO_PAGE_ID），
        // 这种页取不到页对象，必须按 null 处理，否则下面取 flag 会空指针
        XhyFormPage formPage = formField.getPageId() != null && formField.getPageId() > 0 ? formService.getPageById(formField.getPageId()) : null;
        // 如果修改的是会员字段，更新memberApply表数据
        if (formPage != null && CommonUtil.isNotBlank(formField.getFieldProperty()) && formPage.getFlag() == SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()) {
            if (formField.getFieldProperty().equals(APPLY_JOB.getFieldProperty())) {
                memberApply.setApplyJob(Integer.parseInt(fieldAnswer.getAnswers().get(0).getBizValue()));
                update(memberApply);
            } else if (formField.getFieldProperty().equals(OFFER_JOB.getFieldProperty())) {
                memberApply.setOfferJob(Integer.parseInt(fieldAnswer.getAnswers().get(0).getBizValue()));
                update(memberApply);
            } else if (formField.getFieldProperty().equals(COMMITTEES.getFieldProperty())) {
                String committees = fieldAnswer.getAnswers().stream().map(FormAnswerItem::getBizValue).collect(Collectors.joining(","));
                memberApply.setCommittees(committees);
                update(memberApply);
            }
        }
        // 同步更新字段池中的引用字段（个人/单位）
        syncApplyFieldToPool(formField, formPage, memberApply, fieldAnswer);
    }

    /**
     * 将申请表单字段答案同步到字段池（个人池/单位池/联络人个人池）。
     * 须新建 SingleFieldAnswer，且不可复用申请表 answerId，否则会再次写申请表答案。
     */
    private void syncApplyFieldToPool(XhyFormField formField, XhyFormPage formPage, XhyMemberApply memberApply, SingleFieldAnswer fieldAnswer) {
        // 子表单等虚拟页（pageId = 0）取不到页对象，无法判断字段池归属，直接跳过同步
        if (formPage == null) {
            return;
        }
        if (formPage.getFlag() != SubjectEnum.PERSON_FIELD_FORM.getSubjectType() && formPage.getFlag() != SubjectEnum.COMPANY_FIELD_FORM.getSubjectType() && formPage.getFlag() != SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) {
            return;
        }
        // 需同步字段池时必为引用字段
        if (formField.getRefId() == null || formField.getRefId() <= 0) {
            return;
        }
        SingleFieldAnswer poolFieldAnswer = new SingleFieldAnswer();
        poolFieldAnswer.setFieldId(formField.getRefId());
        poolFieldAnswer.setAnswers(fieldAnswer.getAnswers());
        poolFieldAnswer.setRecordId(resolveBizRecordId(formPage, memberApply, fieldAnswer));
        // 审核端修改，按非用户自助编辑处理，避免字段池 editable 拦截
        memberService.updateBizFieldAnswer(poolFieldAnswer, false);
    }

    private Long resolveBizRecordId(XhyFormPage formPage, XhyMemberApply memberApply, SingleFieldAnswer fieldAnswer) {
        // 联络人写个人字段池：按申请表该份联络人答案中的手机号定位用户
        if (formPage.getFlag() == SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) {
            return resolveContactUserId(memberApply, fieldAnswer);
        }
        if (memberApply.getMemberType() == MemberTypeEnum.PERSONAL.getMemberType()) {
            return memberApply.getSubjectId();
        }
        if (formPage.getFlag() == SubjectEnum.COMPANY_FIELD_FORM.getSubjectType()) {
            return memberApply.getSubjectId();
        }
        // 单位会员的个人信息页 → 单位负责人
        XhyCompany company = companyService.findById(memberApply.getSubjectId(), false);
        return company.getAdminId();
    }

    /**
     * 按联络人答案中的手机号查找用户；不存在则创建（同时初始化个人字段池答案）。
     */
    private Long resolveContactUserId(XhyMemberApply memberApply, SingleFieldAnswer fieldAnswer) {
        AssertUtils.error(fieldAnswer.getAnswerId() == null, "联络人答案ID不能为空！");
        XhyFormAnswer contactAnswer = formService.getAnswerById(fieldAnswer.getAnswerId());
        AssertUtils.error(contactAnswer == null, "未找到联络人表单答案！");
        String mobile = extractMobileFromFormAnswer(contactAnswer);
        AssertUtils.error(CommonUtil.isBlank(mobile), "联络人手机号不能为空！");
        mobile = mobile.trim();
        XhyUser user = MemberUserService.getOneByMobile(memberApply.getShId(), mobile);
        if (user == null) {
            user = userService.createUserByAuthMobile(memberApply.getShId(), mobile);
        }
        return user.getId();
    }

    private String extractMobileFromFormAnswer(XhyFormAnswer contactAnswer) {
        if (contactAnswer.getAnswer() == null) {
            return null;
        }
        List<FormAnswerItem> mobileItems = contactAnswer.getAnswer().get(MOBILE.getId().toString());
        if (CollUtil.isEmpty(mobileItems) || mobileItems.get(0) == null) {
            return null;
        }
        return mobileItems.get(0).getAnswer();
    }

    private List<XhyMemberApply> findByOpUser(Integer shId, Long userId, Integer applyType) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("opUser", userId).andEqualTo("applyType", applyType).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> findByPayId(Integer payId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("payId", payId).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public List<XhyMemberApply> findPassedByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("auditStatus", 1).andGreaterThan("payId", 0).andEqualTo("deleted", false);
        return memberApplyMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getAnswerListByApplyId(Long applyId, boolean showAll) {
        return getAnswerListByApply(getById(applyId), showAll);
    }

    @Override
    public Map<String, Object> getAnswerListByApplyId(Long applyId, Integer shId, boolean showAll) {
        return getAnswerListByApply(getByIdAndShId(applyId, shId), showAll);
    }

    private Map<String, Object> getAnswerListByApply(XhyMemberApply apply, boolean showAll) {
        if (apply == null) {
            throw new ValidateException("未找到申请记录！");
        }
        Long formId = userApplyAuditService.getApplyFormId(apply);
        List<FormPageBo> pageBoList = formService.getPagesWithAnswer(apply.getShId(), formId, apply.getId(), true);
        if (apply.getApplyJob() != null) {
            try {
                TKJob job = jobService.findById(apply.getApplyJob());
                apply.setApplyJobName(job != null ? job.getJobName() : "");
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("ansMap", pageBoList);
        map.put("pageList", formService.getPageList(apply.getShId(), formId));
        map.put("userApply", apply);
        ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(apply.getShId(), apply.getProcessId());
        map.put("processUserBo", processUserBo);
        // 获取支付状态，判断是否需要复核
        if (apply.getPayId() != null) {
            TkPayNotify payNotify = payNotifyService.getById(apply.getPayId());
            if (payNotify != null) {
                map.put("payAuditStatus", payNotify.getPayStatus());
            }
        }
        return map;
    }

    @Override
    public XhyMemberApply getById(Long applyId) {
        return fillApplyDetail(memberApplyMapper.selectByPrimaryKey(applyId));
    }

    @Override
    public XhyMemberApply getByIdAndShId(Long applyId, Integer shId) {
        if (applyId == null || shId == null) {
            return null;
        }
        return fillApplyDetail(memberApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId));
    }

    private XhyMemberApply fillApplyDetail(XhyMemberApply apply) {
        if (apply == null) {
            return null;
        }
        userApplyAuditService.setApplySubject(apply);
        apply.setFormId(userApplyAuditService.getApplyFormId(apply));
        if (apply.getPractitionerType() != null && apply.getPractitionerType() > 0) {
            ActorTypeVo typeInfo = practitionerService.getTypeInfo(apply.getPractitionerType());
            apply.setPractitionerFormId(typeInfo == null ? null : typeInfo.getFormId());
        }
        return apply;
    }

    @Override
    public XhyMemberApply getByIdWithProcess(Long applyId) {
        XhyMemberApply apply = memberApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            return null;
        }
        userApplyAuditService.setApplySubject(apply);
        setProcessInfo(apply);
        apply.setFormId(userApplyAuditService.getApplyFormId(apply));
        if (apply.getApplyType() != null && apply.getApplyType() == 13) {
            fillMemberOfferRepresentCompanyName(apply);
        }
        if (apply.getPractitionerType() > 0) {
            ActorTypeVo typeInfo = practitionerService.getTypeInfo(apply.getPractitionerType());
            apply.setPractitionerFormId(typeInfo == null ? null : typeInfo.getFormId());
        }
        return apply;
    }
}
