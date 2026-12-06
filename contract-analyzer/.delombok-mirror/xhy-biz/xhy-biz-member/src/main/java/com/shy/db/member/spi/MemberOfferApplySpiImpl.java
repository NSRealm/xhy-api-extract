package com.shy.db.member.spi;

import com.shy.common.bo.FormBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberApplyMapper;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.dto.MemberOfferApplyDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.spi.member.MemberOfferApplySpi;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberOfferApplySpiImpl implements MemberOfferApplySpi, MemberOfferApplyCommitSpi {

    @Autowired
    private FormService formService;
    @Autowired
    private XhyMemberApplyMapper memberApplyMapper;
    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private ProcessApplicationService processApplicationService;
    @Autowired
    private UserApplyQueryService userApplyQueryService;
    @Autowired
    private UserService userService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberOfferApplyQueryService memberOfferApplyQueryService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private ChamberConfigService chamberConfigService;

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long applyId, boolean showAllPage) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (applyId != null) {
            return formService.getApplyAnswers(shId, formConfig.getOfferForm(), applyId);
        }
        return formService.getApplyPageFields(shId, formConfig.getOfferForm(), showAllPage);
    }

    @Override
    public Map<String, Object> getApplyAnswers(Integer shId, Long applyId) {
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        Map<String, Object> result = new HashMap<>();

        result.put("form", formService.getApplyAnswers(shId, globalFormConfig.getOfferForm(), applyId));
        XhyMemberApply memberApply = memberApplyMapper.selectByPrimaryKey(applyId);
        AssertUtils.error(memberApply == null || !Objects.equals(memberApply.getShId(), shId), "申请不存在！");
        // 读接口同样按机构收口：分会管理员不能看别的机构的任职申请答案
        branchScopeGuard.assertApplyBranch(memberApply);
        if (memberApply.getLinkId() > 0) {
            XhyMember member = memberQueryService.getMemberById(memberApply.getLinkId());
            XhyCompany company = companyService.findById(member.getCompanyId(), false);
            if (company != null) {
                memberApply.setCompanyName(company.getCompanyName());
            }
        }
        processApplicationService.setProcessUser(shId, memberApply);
        result.put("applyInfo", memberApply);

        return result;
    }

    @Override
    public void saveApplyDocTemplate(Integer shId, String docTemplate) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.uploadDocTemplate(formConfig.getOfferForm(), docTemplate);
    }

    @Override
    public String getApplyDocTemplate(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getDocTemplate(formConfig.getOfferForm());
    }

    @Override
    public String genApplyDoc(Integer shId, List<FormPageBo> formPages, String applySubject) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.exportFormDoc(shId, formConfig.getOfferForm(), formPages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> commitApply(MemberOfferApplyDto dto) {
        XhyMemberApply memberApply = dto.getMemberApply();

        Long userId = dto.getUserId();
        Date date = new Date();
        int offerMemberType = resolveOfferMemberType(dto.getMemberId());
        validOfferApplyBranch(memberApply.getShId(), memberApply.getBranchId(), offerMemberType);
        memberOfferApplyQueryService.countOfferLimit(memberApply.getShId(), dto.getMemberId());
        // 职务可申请、申请缴费限制：有会籍始终校验。没有会籍时，仅开关打开才跳过
        Long applyMemberId = resolveApplyMemberId(dto, memberApply);
        if (applyMemberId != null || !allowNonMemberOffer(memberApply.getShId())) {
            validJob(memberApply.getShId(), memberApply.getBranchId(), memberApply.getApplyJob(), applyMemberId);
            memberOfferApplyQueryService.checkOfferApplyPayedTo(memberApply.getShId(), applyMemberId);
        }

        Map<String, Object> data = new HashMap<>();
        upsertApplySubject(dto.getFormPages(), memberApply);

        boolean isNewCommit = memberApply.getId() == null;
        if (isNewCommit) {
            Long memberId = resolveNewApplyLinkId(memberApply.getShId(), dto.getMemberId());

            memberApply.setId(SequenceUtils.getLongSequence());
            memberApply.setCreateTime(date);
            memberApply.setOpUser(userId);
            memberApply.setLinkId(memberId);
            memberApply.setApplyType(13);
            memberApply.updateApplyStatus(ApplyStatusEnum.WAIT_CHECK.getStatus());
            memberApplyMapper.insertSelective(memberApply);
        } else {
            memberApply.setUpdateTime(new Date());
            memberApplyMapper.updateByPrimaryKeySelective(memberApply);
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(memberApply.getShId());
        formService.saveAnswer(new FormBo(dto.getFormPages(), formConfig.getOfferForm(), memberApply.getId(), userId));

        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(memberApply.getShId());
        Integer processTemplateId = processConfig.getMemberOfferApply();
        if (isNewCommit) {
            XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
                    .shId(memberApply.getShId()).subjectId(memberApply.getId())
                    .processType(ProcessTypeEnum.OFFER_APPLY.getType())
                    .processTemplateId(processTemplateId).applyUserId(userId).build());

            memberApply = userApplyQueryService.getById(memberApply.getId());
            memberApply.setProcessId(process.getId());
        } else {
            if (memberApply.getProcessId() == null || memberApply.getOpUser() == null) {
                memberApply = userApplyQueryService.getById(memberApply.getId());
            }
            processApplicationService.audit(new ProcessAuditDto(memberApply.getProcessId(), memberApply.getOpUser(), 1, "补充材料，重新提交"));
            memberApply = userApplyQueryService.getById(memberApply.getId());
        }

        ProcessUserBo processUserBo = processApplicationService
                .getCurOperateUserInfo(memberApply.getShId(), memberApply.getProcessId());
        if (processUserBo != null) {
            data.put("processUserBo", processUserBo);
            changeApplyStatus(memberApply, processUserBo);
            memberApplyMapper.updateByPrimaryKeySelective(memberApply);
        }
        data.put("errno", 0);
        data.put("applyId", memberApply.getId());
        return data;
    }

    /**
     * 新申请关联的会籍。查不到会籍时，仅在「允许非会员申请任职」打开时放行，且不写 linkId。
     */
    private Long resolveNewApplyLinkId(Integer shId, Long memberId) {
        XhyMember member = memberId != null && memberId > 0 ? memberQueryService.getMemberById(memberId) : null;
        if (member != null) {
            return memberId;
        }
        AssertUtils.error(!allowNonMemberOffer(shId), "未找到会员信息");
        return null;
    }

    private boolean allowNonMemberOffer(Integer shId) {
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        return config != null && Objects.equals(config.getAllowNonMemberOffer(), (byte) 1);
    }

    /**
     * 申请缴费限制校验用的会籍 id：优先取提交上来的本人会籍，重新提交时回退到已有申请的 linkId。
     */
    private Long resolveApplyMemberId(MemberOfferApplyDto dto, XhyMemberApply memberApply) {
        if (dto.getMemberId() != null && dto.getMemberId() > 0) {
            return dto.getMemberId();
        }
        Long linkId = memberApply.getLinkId();
        // 重新提交时页面可能没带 linkId，回库取一次原申请的会籍，避免误判成「非会员」
        if ((linkId == null || linkId <= 0) && memberApply.getId() != null) {
            XhyMemberApply exist = memberApplyMapper.selectByPrimaryKey(memberApply.getId());
            linkId = exist == null ? null : exist.getLinkId();
        }
        return linkId != null && linkId > 0 ? linkId : null;
    }

    private void validJob(Integer shId, Integer branchId, Integer applyJob, Long memberId) {
        List<TKJob> applyJobList = memberOfferApplyQueryService.getApplyJobList(shId, memberId, null, branchId);
        TKJob job = applyJobList.stream().filter(e -> Objects.equals(e.getId(), applyJob))
                .findAny().orElse(null);
        AssertUtils.error(job == null, "当前职务无法申请！");
    }

    private void validOfferApplyBranch(Integer shId, Integer branchId, Integer memberType) {
        if (branchId == null) {
            return;
        }
        boolean allowed = chamberBranchService.isOfferApplyBranchAllowed(shId, branchId, memberType);
        AssertUtils.error(!allowed, "所选任职机构不可申请！");
    }

    private int resolveOfferMemberType(Long memberId) {
        if (memberId == null || memberId <= 0) {
            return 1;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        if (member != null && Objects.equals(member.getMemberType(), 2)) {
            return 2;
        }
        return 1;
    }

    private void upsertApplySubject(List<FormPageBo> formPages, XhyMemberApply memberApply) {
        UserFormDto user = new UserFormDto();
        List<FormFieldBo> subjectFieldAns = new ArrayList<>();
        for (FormPageBo pageBo : formPages) {
            if (!Objects.equals(pageBo.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
                continue;
            }
            List<FormFieldBo> fieldBoList = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream())
                    .map(e -> {
                        FormFieldBo formFieldBo = new FormFieldBo();
                        BeanUtils.copyProperties(e, formFieldBo);
                        formFieldBo.setId(e.getRefId());
                        return formFieldBo;
                    }).collect(Collectors.toList());
            subjectFieldAns.addAll(fieldBoList);
        }

        user.setShId(memberApply.getShId());
        user.setFormAnswers(subjectFieldAns);
        user.fillPropertyValues();
        user.setGender(GenderEnum.getByDesc(user.getGender()));
        userService.updatePersonInfo(user, OpEnum.PERSON.getCode(), true, false);

        memberApply.setSubjectId(user.getUserId());

        checkExistMemberOffer(memberApply.getShId(), memberApply.getSubjectId(), memberApply.getBranchId());
        userApplyQueryService.checkApplyExist(memberApply, memberApply.getBranchId());
    }

    private void checkExistMemberOffer(Integer shId, Long userId, Integer branchId) {
        // 仅校验在任任职；离任后 offerStatus=0 且 deleted=0，允许再次添加
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId)
                .andEqualTo("branchId", branchId).andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", 0);
        XhyMemberOffer offer = memberOfferMapper.selectByExampleLimitOne(example);
        AssertUtils.error(offer != null, "该人员已有任职");
    }

    private void changeApplyStatus(XhyMemberApply memberApply, ProcessUserBo processUserBo) {
        int applyStatus = memberApply.getApplyStatus();
        memberApply.setProcessUserBo(processUserBo);
        if (applyStatus != memberApply.getApplyStatus()) {
            memberApply.setApplyStatus(memberApply.getApplyStatus());
        }
    }
}
