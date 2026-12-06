package com.declare.service;

import cn.hutool.core.bean.BeanUtil;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclareRecordCompanyDao;
import com.declare.dao.XhyProjectDeclareRecordUserDao;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FormTemplateAnswerUtils;
import com.shy.common.enums.ExpertReviewRoundStatus;
import com.declare.entity.vo.NodeFormContextVo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.dto.NodeFormExportDto;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.vo.ProcessDocumentVo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.client.FormDocClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.dto.FormDocExportDto;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 申报层负责记录、轮次授权与两张表单的编排，文件仍随流程日志存储。 */
@Service
public class DeclarationNodeDocumentService {
    @Resource
    private XhyProjectDeclareRecordDao recordDao;
    @Resource
    private XhyProjectDeclarationDao declarationDao;
    @Resource
    private XhyProjectDeclareRecordCompanyDao companyDao;
    @Resource
    private XhyProjectDeclareRecordUserDao userDao;
    @Resource
    private ExpertReviewRoundService roundService;
    @Resource
    private ProcessClient processClient;
    @Resource
    private FormDocClient formDocClient;

    public String getNodeTemplate(NodeFormExportDto input, XhyPrincipal principal) {
        ProcessBo process = processClient.getProcessWithCurNode(input.getProcessId());
        AssertUtils.error(process == null || !Objects.equals(process.getShId(), principal.getShId()), "流程不存在");
        XhyProjectDeclareRecordBo record = requireRecord(principal.getShId(), process.getSubjectId());
        AssertUtils.error(!Objects.equals(record.getProcessId(), process.getId()), "申报流程不匹配");
        // 内部接口复用当前节点审核权限，并返回服务端模板与表单定义。
        FormDocExportDto template = processClient.getNodeFormTemplate(principal.getShId(), process.getId(),
                input.getCurNodeId(), principal.getUserId());
        AssertUtils.error(template == null || StringUtils.isBlank(template.getDocTemplate()), "当前节点未配置导出模板");
        List<FormPageBo> submitted = input.getFormPages() != null ? input.getFormPages()
                : FormAnswerUtils.transField2Page(template.getFormId(), input.getAnswer());
        List<FormPageBo> pages = FormTemplateAnswerUtils.mergePages(template.getFormPages(), submitted);
        XhyProjectDeclarationBo declaration = declarationDao.findById(record.getDeclarationId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), principal.getShId()),
                "项目申报不存在");
        template.setFormPages(pages);
        template.setValidateFieldAliases(true);
        template.setFormId(declaration.getFormId());
        template.setRecordId(record.getId());
        template.setDeclare(record.resolveVoteTargetName());
        template.setFinishCompany(companyDao.getNameMapByRecordIds(principal.getShId(),
                Collections.singletonList(record.getId())).getOrDefault(record.getId(), ""));
        template.setFinishUser(userDao.getNameMapByRecordIds(principal.getShId(),
                Collections.singletonList(record.getId())).getOrDefault(record.getId(), ""));
        return formDocClient.getApplyDocByForm(template);
    }

    /** 只向审核页面返回可用能力，不暴露源模板地址。 */
    public NodeFormContextVo getNodeFormContext(Long processId, Long nodeId, XhyPrincipal principal) {
        FormDocExportDto template = processClient.getNodeFormTemplate(principal.getShId(), processId,
                nodeId, principal.getUserId());
        NodeFormContextVo result = new NodeFormContextVo();
        result.setEnabled(template != null);
        result.setHasTemplate(template != null && StringUtils.isNotBlank(template.getDocTemplate()));
        result.setFormId(template == null ? null : template.getFormId());
        return result;
    }

    public List<ProcessDocumentVo> getConsoleDocuments(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo record = requireRecord(shId, recordId);
        // 秘书处流程文档与会员端一致：审核表之外，把上传申报表节点的 applyDoc 一并列出。
        return assembleDocuments(getLogs(record), true);
    }

    public List<ProcessDocumentVo> getExpertDocuments(Integer shId, Long userId, Long recordId, Long roundId) {
        return assembleDocuments(getExpertLogs(shId, userId, recordId, roundId), true);
    }

    /** 既有申报表 Tab 与汇总入口使用同一轮次范围，不能另取全流程最新上传件。 */
    public List<ProcessLogBo> getExpertApplyForms(Integer shId, Long userId, Long recordId, Long roundId) {
        return getExpertLogs(shId, userId, recordId, roundId).stream()
                .filter(log -> ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(log.getNodeType()))
                .collect(Collectors.toList());
    }

    private List<ProcessLogBo> getExpertLogs(Integer shId, Long userId, Long recordId, Long roundId) {
        AssertUtils.error(userId == null || userId <= 0, "没有查看流程文档的权限");
        XhyProjectDeclareRecordBo record = requireRecord(shId, recordId);
        AssertUtils.error(roundId == null, "请重新从专家评审列表进入");
        XhyExpertReviewRound round = roundService.getById(shId, roundId);
        AssertUtils.error(round == null || Boolean.TRUE.equals(round.getDeleted())
                || !Objects.equals(recordId, round.getRecordId())
                || !Objects.equals(record.getProcessId(), round.getProcessId())
                || !Objects.equals(shId, round.getShId()), "评审轮次不存在");
        AssertUtils.error(round.getOpenedAt() == null || round.getStatus() == null
                || round.getStatus() == 0 || round.getStatus() == 3, "当前轮次不可查看流程文档");
        AssertUtils.error(round.getGroupId() == null
                || processClient.getGroupUsersByGroupId(shId, round.getGroupId()).stream()
                        .noneMatch(member -> Objects.equals(userId, member.getUserId())),
                "没有查看该轮次的权限");
        // 盲评按已确认口径仅由前端隐藏入口，后端仍保留身份、记录和轮次校验。
        List<ProcessLogBo> logs = getLogs(record);
        return filterBeforeRound(logs, round);
    }

    private List<ProcessLogBo> filterBeforeRound(List<ProcessLogBo> logs, XhyExpertReviewRound round) {
        long openedSecond = round.getOpenedAt().getTime() / 1000;
        Long completionId = null;
        if (Objects.equals(round.getStatus(), ExpertReviewRoundStatus.CLOSED)) {
            AssertUtils.error(round.getClosedAt() == null, "无法确定本轮文档范围，请联系秘书处");
            long closedSecond = round.getClosedAt().getTime() / 1000;
            // 专家提交记录不是流程日志；只用本轮实际离开专家节点的流程日志作上界。
            List<Long> boundaries = logs.stream()
                    .filter(log -> Objects.equals(round.getNodeId(), log.getNodeId()))
                    .filter(log -> log.getCreateTime() != null && log.getId() != null)
                    .filter(log -> log.getCreateTime().getTime() / 1000 >= openedSecond
                            && log.getCreateTime().getTime() / 1000 <= closedSecond)
                    .map(ProcessLogBo::getId).collect(Collectors.toList());
            AssertUtils.error(boundaries.size() != 1, "无法唯一确定本轮文档范围，请联系秘书处");
            completionId = boundaries.get(0);
        } else {
            ProcessBo process = processClient.getProcessWithCurNode(round.getProcessId());
            AssertUtils.error(process == null || process.getCurrentNode() == null
                    || !Objects.equals(process.getCurrentNode().getId(), round.getNodeId()),
                    "评审节点已变更，请刷新后重试");
        }
        final Long upperId = completionId;
        // 流程停留专家节点期间不会产生后续普通节点日志；同秒以前置日志 ID 排序保留触发本轮的文件。
        return logs.stream().filter(log -> log.getCreateTime() != null && log.getId() != null)
                .filter(log -> !Objects.equals(round.getNodeId(), log.getNodeId()))
                .filter(log -> log.getCreateTime().getTime() / 1000 <= openedSecond)
                .filter(log -> upperId == null || log.getId() < upperId)
                .collect(Collectors.toList());
    }

    private XhyProjectDeclareRecordBo requireRecord(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo record = recordDao.findById(recordId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted())
                || !Objects.equals(shId, record.getShId()), "申报记录不存在或无查看权限");
        return record;
    }

    private List<ProcessLogBo> getLogs(XhyProjectDeclareRecordBo record) {
        if (record.getProcessId() == null) {
            return Collections.emptyList();
        }
        return processClient.getProcessDocumentLogs(record.getShId(), record.getProcessId());
    }

    private List<ProcessDocumentVo> assembleDocuments(List<ProcessLogBo> logs, boolean includeApply) {
        List<ProcessDocumentVo> result = new ArrayList<>();
        for (ProcessLogBo log : logs) {
            Set<String> seen = new HashSet<>();
            addDocument(result, seen, log, "nodeForm", log.getFormFile());
            if (includeApply && ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(log.getNodeType())) {
                safe(log.getFormPages()).stream()
                        .flatMap(page -> safe(page.getPageFieldAnswers()).stream())
                        .flatMap(answer -> safe(answer.getFields()).stream())
                        .filter(field -> "applyDoc".equals(field.getFieldProperty()))
                        .flatMap(field -> safe(field.getAnswerItems()).stream())
                        .forEach(file -> addDocument(result, seen, log, "applyDoc", file.getAnswer()));
            }
        }
        result.sort(Comparator.comparing(ProcessDocumentVo::getCreateTime, Comparator.nullsLast(Date::compareTo))
                .thenComparing(ProcessDocumentVo::getLogId));
        return result;
    }

    private void addDocument(List<ProcessDocumentVo> result, Set<String> seen, ProcessLogBo log,
                             String sourceType, String url) {
        if (StringUtils.isBlank(url) || !seen.add(sourceType + ":" + url)) {
            return;
        }
        ProcessDocumentVo file = BeanUtil.copyProperties(log, ProcessDocumentVo.class);
        file.setLogId(log.getId());
        file.setSourceType(sourceType);
        file.setFileUrl(url);
        result.add(file);
    }

    private <T> List<T> safe(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }
}
