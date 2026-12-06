package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyMemberDepartApplyMapper;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.dto.MemberDepartApplySubmitDto;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberDepartApply;
import com.shy.db.entity.XhyMemberDepartApplyType;
import com.shy.db.entity.XhyMemberUser;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.ApplyTemplateService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberDepartApplyService;
import com.shy.db.service.MemberDepartApplyTypeService;
import com.shy.db.service.MemberService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberDepartApplyVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberDepartApplyServiceImpl implements MemberDepartApplyService {

    private static final int AUDIT_WAITING = 0;
    private static final int AUDIT_PASS = 1;
    private static final int MAX_ATTACHMENT_COUNT = 10;
    private static final int MAX_ATTACHMENT_LENGTH = 4096;
    private static final String FIELD_DEPART_TIME = "departTime";
    private static final String FIELD_NOTE = "note";
    private static final String FIELD_ATTACHMENTS = "attachments";

    @Resource
    private XhyMemberDepartApplyMapper departApplyMapper;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private ApplyTemplateService applyTemplateService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private MemberDepartApplyTypeService memberDepartApplyTypeService;
    @Resource
    private FormService formService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(MemberDepartApplySubmitDto dto, Long applyUserId) {
        AssertUtils.error(dto == null, "参数错误");
        checkMemberCanApply(dto.getShId(), dto.getMemberId(), applyUserId);
        if (dto.getApplyId() != null && dto.getApplyId() > 0) {
            reSubmit(dto, applyUserId);
            return;
        }

        checkNoOngoingApply(dto.getShId(), dto.getMemberId(), null);

        XhyMemberDepartApply apply = buildApply(dto, applyUserId);
        departApplyMapper.insertSelective(apply);
        saveFormAnswers(apply, dto.getFormAnswers());
        startProcess(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Integer shId, Integer applyId, Integer auditStatus, String auditRemark) {
        XhyMemberDepartApply apply = getById(applyId);
        AssertUtils.error(apply == null, "退会申请不存在");
        AssertUtils.error(shId != null && !Objects.equals(apply.getShId(), shId), "无权操作");
        if (!Objects.equals(apply.getAuditStatus(), AUDIT_WAITING)) {
            return;
        }
        updateAuditStatus(applyId, auditStatus, auditRemark);
        if (Objects.equals(auditStatus, AUDIT_PASS)) {
            TkUserDepart depart = new TkUserDepart();
            depart.setShId(apply.getShId());
            depart.setMemberId(apply.getMemberId());
            depart.setApplyId(apply.getId());
            depart.setDepartTime(apply.getDepartTime());
            depart.setNote(apply.getNote());
            depart.setAttachment(apply.getAttachments());
            memberService.userDepartAndBranch(depart);
        }
    }

    @Override
    public MemberDepartApplyVo detail(Integer shId, Integer applyId, Long applyUserId, boolean checkOwner) {
        AssertUtils.error(shId == null || applyId == null, "参数错误");
        MemberDepartApplyVo vo = departApplyMapper.detailVo(shId, applyId);
        AssertUtils.error(vo == null, "退会申请不存在");
        if (checkOwner) {
            AssertUtils.error(!Objects.equals(vo.getApplyUserId(), applyUserId), "只能查看自己的申请");
        }
        if (vo.getProcessId() != null) {
            vo.setProcessUserBo(processApplicationService.getCurOperateUserInfo(vo.getShId(), vo.getProcessId()));
        }
        vo.setAttachmentList(splitAttachments(vo.getAttachments()));
        fillFormTemplateFlag(vo);
        fillFormPages(vo);
        return vo;
    }

    @Override
    public MemberDepartApplyVo currentDetail(Integer shId, Long memberId, Long applyUserId, boolean checkOwner) {
        AssertUtils.error(shId == null, "协会id不能为空");
        AssertUtils.error(memberId == null || memberId == 0, "请先加入会员");
        if (checkOwner) {
            checkMemberCanView(shId, memberId, applyUserId);
        }

        XhyMemberDepartApply current = findCurrentApply(shId, memberId);
        if (current == null) {
            return null;
        }
        return detail(shId, current.getId(), applyUserId, false);
    }

    @Override
    public String exportWord(Integer shId, Integer applyId, Long applyUserId, boolean checkOwner) {
        MemberDepartApplyVo vo = detail(shId, applyId, applyUserId, checkOwner);
        AssertUtils.error(vo.getFormId() == null || vo.getFormId() <= 0, "当前申请未使用可配置表单");
        AssertUtils.error(!Boolean.TRUE.equals(vo.getHasDocTemplate()), "未上传退会申请模板");
        return formService.exportFormDoc(shId, vo.getFormId(), Long.valueOf(vo.getId()));
    }

    @Override
    public XhyMemberDepartApply getById(Integer applyId) {
        if (applyId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyMemberDepartApply.class);
        example.and().andEqualTo("id", applyId).andEqualTo("deleted", false);
        return departApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMemberDepartApply> getByIds(List<Integer> applyIds) {
        if (CollUtil.isEmpty(applyIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMemberDepartApply.class);
        example.and().andIn("id", applyIds).andEqualTo("deleted", false);
        return departApplyMapper.selectByExample(example);
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        if (CollUtil.isEmpty(subjectIds)) {
            return Collections.emptyMap();
        }
        List<Integer> applyIds = subjectIds.stream().map(Math::toIntExact).collect(Collectors.toList());
        return getByIds(applyIds).stream()
                .collect(Collectors.toMap(e -> Long.valueOf(e.getId()), e -> "退会申请", (a, b) -> a));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || StrUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return departApplyMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    private XhyMemberDepartApply buildApply(MemberDepartApplySubmitDto dto, Long applyUserId) {
        Date now = new Date();
        XhyMemberDepartApply apply = new XhyMemberDepartApply();
        apply.setShId(dto.getShId());
        apply.setMemberId(dto.getMemberId());
        apply.setApplyUserId(applyUserId);
        apply.setApplyTemplateId(dto.getApplyTemplateId());
        apply.setFormId(resolveFormId(dto.getShId(), dto.getMemberId()));
        fillApplyFromFormAnswers(apply, dto);
        apply.setAuditStatus(AUDIT_WAITING);
        apply.setDeleted(false);
        apply.setCreateTime(now);
        apply.setUpdateTime(now);
        return apply;
    }

    private void reSubmit(MemberDepartApplySubmitDto dto, Long applyUserId) {
        XhyMemberDepartApply apply = getById(dto.getApplyId());
        AssertUtils.error(apply == null, "退会申请不存在");
        AssertUtils.error(!Objects.equals(apply.getShId(), dto.getShId()), "退会申请不属于当前协会");
        AssertUtils.error(!Objects.equals(apply.getMemberId(), dto.getMemberId()), "退会申请与当前会员不匹配");
        AssertUtils.error(apply.getProcessId() == null, "当前申请尚未发起流程，无法重新提交");
        checkNoOngoingApply(dto.getShId(), dto.getMemberId(), apply.getId());

        ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(apply.getShId(), apply.getProcessId());
        AssertUtils.error(processUserBo == null || !Objects.equals(processUserBo.getNodeType(), "start"),
                "当前流程不在开始节点，暂不能重新提交");

        XhyMemberDepartApply update = new XhyMemberDepartApply();
        update.setId(apply.getId());
        update.setFormId(apply.getFormId());
        fillApplyFromFormAnswers(update, dto);
        update.setAuditRemark(null);
        update.setUpdateTime(new Date());
        departApplyMapper.updateByPrimaryKeySelective(update);
        apply.setFormId(update.getFormId());
        saveFormAnswers(apply, dto.getFormAnswers());

        processApplicationService.audit(new ProcessAuditDto(apply.getProcessId(), applyUserId, 1, "修改内容，重新提交"));

        XhyMemberDepartApply statusUpdate = new XhyMemberDepartApply();
        statusUpdate.setId(apply.getId());
        statusUpdate.setAuditStatus(AUDIT_WAITING);
        departApplyMapper.updateByPrimaryKeySelective(statusUpdate);
    }

    private void startProcess(XhyMemberDepartApply apply) {
        XhyApplyTemplate applyTemplate = resolveApplyTemplate(apply.getShId(), apply.getApplyTemplateId());
        Integer templateId = applyTemplate.getProcessTemplateId();
        XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
                .shId(apply.getShId()).subjectId(Long.valueOf(apply.getId()))
                .processType(ProcessTypeEnum.MEMBER_DEPART_APPLY.getType())
                .processTemplateId(templateId).applyUserId(apply.getApplyUserId()).build());
        XhyMemberDepartApply update = new XhyMemberDepartApply();
        update.setId(apply.getId());
        update.setProcessId(process.getId());
        update.setUpdateTime(new Date());
        departApplyMapper.updateByPrimaryKeySelective(update);
        apply.setProcessId(process.getId());
    }

    private void checkMemberCanApply(Integer shId, Long memberId, Long applyUserId) {
        AssertUtils.error(shId == null, "协会id不能为空");
        AssertUtils.error(memberId == null || memberId == 0, "请先加入会员");
        AssertUtils.error(applyUserId == null, "用户信息异常");

        XhyMember member = memberService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "未找到会员信息");
        AssertUtils.error(!Objects.equals(member.getShId(), shId), "会员信息不属于当前协会");
        AssertUtils.error(!Boolean.TRUE.equals(memberService.memberNotExpired(Collections.singletonList(member))),
                "当前会员已失效，无法提交退会申请");
        if (!Objects.equals(member.getUserId(), applyUserId)) {
            XhyMemberUser memberUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, applyUserId);
            AssertUtils.error(memberUser == null, "只有该会员的负责人或联系人才能申请退会");
        }
    }

    private void checkMemberCanView(Integer shId, Long memberId, Long applyUserId) {
        AssertUtils.error(applyUserId == null, "用户信息异常");
        XhyMember member = memberService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "未找到会员信息");
        AssertUtils.error(!Objects.equals(member.getShId(), shId), "会员信息不属于当前协会");
        if (!Objects.equals(member.getUserId(), applyUserId)) {
            XhyMemberUser memberUser = memberUserService.getMemberUserByUserIdAndMemberId(memberId, applyUserId);
            AssertUtils.error(memberUser == null, "只能查看本会员的退会申请");
        }
    }

    private XhyApplyTemplate resolveApplyTemplate(Integer shId, Long applyTemplateId) {
        AssertUtils.error(applyTemplateId == null || applyTemplateId <= 0, "请选择退会申请模板");
        XhyApplyTemplate applyTemplate = applyTemplateService.getById(applyTemplateId);
        AssertUtils.error(applyTemplate == null, "退会申请模板不存在");
        AssertUtils.error(!Objects.equals(applyTemplate.getShId(), shId), "申请模板不属于当前协会");
        AssertUtils.error(!Boolean.TRUE.equals(applyTemplate.getOnline()), "退会申请模板未启用");
        AssertUtils.error(!Objects.equals(applyTemplate.getProcessType(), ProcessTypeEnum.MEMBER_DEPART_APPLY.getType()), "申请模板类型错误");
        AssertUtils.error(!Objects.equals(applyTemplate.getApplyRole(), 1), "退会申请模板未开放给会员");
        AssertUtils.error(applyTemplate.getProcessTemplateId() == null || applyTemplate.getProcessTemplateId() <= 0,
                "退会申请模板未绑定审核流程");
        return applyTemplate;
    }

    private void checkNoOngoingApply(Integer shId, Long memberId, Integer excludeId) {
        XhyMemberDepartApply ongoing = findCurrentApply(shId, memberId, excludeId);
        AssertUtils.error(ongoing != null, "已存在进行中的退会申请，请不要重复提交");
    }

    private XhyMemberDepartApply findCurrentApply(Integer shId, Long memberId) {
        return findCurrentApply(shId, memberId, null);
    }

    private XhyMemberDepartApply findCurrentApply(Integer shId, Long memberId, Integer excludeId) {
        ZPExample example = new ZPExample(XhyMemberDepartApply.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId)
                .andEqualTo("memberId", memberId)
                .andEqualTo("deleted", false);
        if (excludeId != null) {
            criteria.andNotEqualTo("id", excludeId);
        }
        example.setOrderByClause("create_time desc");
        List<XhyMemberDepartApply> applyList = departApplyMapper.selectByExample(example);
        if (CollUtil.isEmpty(applyList)) {
            return null;
        }
        for (XhyMemberDepartApply apply : applyList) {
            if (apply.getProcessId() == null) {
                continue;
            }
            ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(apply.getShId(), apply.getProcessId());
            if (processUserBo != null && !"end".equals(processUserBo.getNodeType())) {
                return apply;
            }
        }
        return null;
    }

    private String normalizeAttachments(List<String> attachments) {
        if (CollUtil.isEmpty(attachments)) {
            return null;
        }
        List<String> values = attachments.stream()
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
        AssertUtils.error(values.size() > MAX_ATTACHMENT_COUNT, "附件最多上传10个");
        String joined = String.join(",", values);
        AssertUtils.error(joined.length() > MAX_ATTACHMENT_LENGTH, "附件地址过长，请减少附件数量或缩短地址");
        return joined;
    }

    private void updateAuditStatus(Integer applyId, Integer auditStatus, String auditRemark) {
        XhyMemberDepartApply update = new XhyMemberDepartApply();
        update.setId(applyId);
        update.setAuditStatus(auditStatus);
        update.setAuditRemark(auditRemark);
        update.setUpdateTime(new Date());
        departApplyMapper.updateByPrimaryKeySelective(update);
    }

    private List<String> splitAttachments(String attachments) {
        if (StrUtil.isBlank(attachments)) {
            return new ArrayList<>();
        }
        return StrUtil.splitTrim(attachments, ',');
    }

    private void fillFormTemplateFlag(MemberDepartApplyVo vo) {
        vo.setHasDocTemplate(false);
        if (vo.getFormId() == null || vo.getFormId() <= 0) {
            return;
        }
        XhyForm form = formService.getForm(vo.getFormId());
        vo.setHasDocTemplate(form != null && StrUtil.isNotBlank(form.getDocTemplate()));
    }

    private void fillFormPages(MemberDepartApplyVo vo) {
        if (vo.getFormId() == null || vo.getFormId() <= 0) {
            vo.setFormPages(Collections.emptyList());
            return;
        }
        vo.setFormPages(formService.getPagesWithAnswer(vo.getShId(), vo.getFormId(), Long.valueOf(vo.getId()), true));
    }

    private Long resolveFormId(Integer shId, Long memberId) {
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null) {
            return null;
        }
        XhyMemberDepartApplyType applyType = memberDepartApplyTypeService.getByMemberType(shId, member.getMemberType());
        if (applyType == null || applyType.getFormId() == null || applyType.getFormId() <= 0) {
            return null;
        }
        return applyType.getFormId();
    }

    private void fillApplyFromFormAnswers(XhyMemberDepartApply apply, MemberDepartApplySubmitDto dto) {
        if (apply.getFormId() != null && apply.getFormId() > 0) {
            AssertUtils.error(CollUtil.isEmpty(dto.getFormAnswers()), "请填写退会申请表单");
            apply.setDepartTime(parseDepartTime(joinFieldAnswer(dto.getFormAnswers(), FIELD_DEPART_TIME), dto.getDepartTime()));
            apply.setNote(firstNotBlank(joinFieldAnswer(dto.getFormAnswers(), FIELD_NOTE), dto.getNote()));
            apply.setAttachments(normalizeAttachments(parseAttachmentAnswers(dto.getFormAnswers(), dto.getAttachments())));
            return;
        }
        apply.setDepartTime(dto.getDepartTime());
        apply.setNote(dto.getNote());
        apply.setAttachments(normalizeAttachments(dto.getAttachments()));
    }

    private void saveFormAnswers(XhyMemberDepartApply apply, List<FormFieldBo> formAnswers) {
        if (apply.getFormId() == null || apply.getFormId() <= 0 || CollUtil.isEmpty(formAnswers)) {
            return;
        }
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(apply.getShId());
        answer.setFormId(apply.getFormId());
        answer.setRecordId(Long.valueOf(apply.getId()));
        answer.setUserId(apply.getApplyUserId());
        answer.setAnswers(formAnswers);
        formService.saveAnswers(answer, false);
    }

    private Date parseDepartTime(String answer, Date fallback) {
        if (StrUtil.isBlank(answer)) {
            return fallback;
        }
        try {
            return DateUtil.parse(answer);
        } catch (Exception e) {
            return fallback;
        }
    }

    private String firstNotBlank(String answer, String fallback) {
        return StrUtil.isNotBlank(answer) ? answer : fallback;
    }

    private List<String> parseAttachmentAnswers(List<FormFieldBo> formAnswers, List<String> fallback) {
        String joined = joinFieldAnswer(formAnswers, FIELD_ATTACHMENTS);
        if (StrUtil.isBlank(joined)) {
            return fallback;
        }
        return StrUtil.splitTrim(joined, ',');
    }

    private String joinFieldAnswer(List<FormFieldBo> formAnswers, String fieldProperty) {
        if (CollUtil.isEmpty(formAnswers) || StrUtil.isBlank(fieldProperty)) {
            return null;
        }
        return formAnswers.stream()
                .filter(item -> fieldProperty.equals(item.getFieldProperty()))
                .map(item -> item.getAnswerItems().stream()
                        .map(FormAnswerItem::getAnswer)
                        .filter(StrUtil::isNotBlank)
                        .collect(Collectors.joining(",")))
                .filter(StrUtil::isNotBlank)
                .findFirst()
                .orElse(null);
    }
}
