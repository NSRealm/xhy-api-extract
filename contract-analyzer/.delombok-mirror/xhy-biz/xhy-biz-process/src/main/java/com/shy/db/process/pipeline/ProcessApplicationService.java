package com.shy.db.process.pipeline;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormBo;
import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.dto.FormDocExportDto;
import com.shy.db.entity.XhyForm;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolverRegistry;
import com.shy.db.service.ProcessOperateUserService;
import com.shy.db.service.support.ProcessDetailSupport;
import com.shy.db.service.support.ProcessInstanceSupport;
import com.shy.db.service.support.ProcessLogSupport;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.FormService;
import com.shy.db.service.FormTemplateDefinitionService;
import com.shy.db.service.AdminService;
import com.shy.db.spi.company.CompanyAdminReadSpi;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.process.pipeline.meta.ProcessMetadataRegistry;
import com.shy.db.vo.ProcessAuditResultVo;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 流程应用编排层：取代旧 {@code ProcessAuditServiceImpl} 中对 AbstractProcessHandler 的直调。
 * <p>
 * 职责：
 * <ol>
 *   <li>生成审批日志 + 保存表单答案</li>
 *   <li>构建 ProcessContext</li>
 *   <li>调用 {@link ProcessPipelineEngine#execute(ProcessContext)}</li>
 *   <li>返回 ProcessAuditVo</li>
 * </ol>
 * <p>
 * 乐观锁由 {@code ProcessInstanceServiceImpl.modifyProcess()} 保证，
 * 不再需要额外的分布式锁。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class ProcessApplicationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessApplicationService.class);
    // 原先经 ProcessService 门面做流程主体/日志薄读写与当前操作人查询：门面会反向依赖本类（preview）形成环，
    // 改为直接依赖只读/薄读写组件（#4049 环2）
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private ProcessLogSupport processLogSupport;
    @Resource
    private ProcessDetailSupport processDetailSupport;
    @Resource
    private ProcessOperateUserService processOperateUserService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private FormService formService;
    @Resource
    private FormTemplateDefinitionService templateDefinitionService;
    @Resource
    private ProcessPipelineEngine pipelineEngine;
    @Resource
    private ProcessCallbackRegistry callbackRegistry;
    @Resource
    private ProcessMetadataRegistry metadataRegistry;
    @Resource
    private AdminService adminService;
    @Resource
    private CompanyAdminReadSpi companyAdminReadSpi;
    @Resource
    private ProcessTerminationService terminationService;
    /**
     * 审批权限判定：按操作人类型分发，本类不判断类型
     */
    @Resource
    private OperateUserResolverRegistry operateUserResolverRegistry;

    /**
     * Pipeline 审批入口。
     *
     * @param auditDto 审批请求
     * @return 审批结果（含日志 ID）
     */
    @Transactional(rollbackFor = Exception.class)
    public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
        AuditPreparation prepared = prepareAudit(auditDto);
        XhyProcess process = prepared.getProcess();
        XhyProcessNode curNode = prepared.getCurrentNode();
        // 驳回备注更新
        process.setRejectRemark(auditDto.getAuditStatus() == -1 ? auditDto.getAuditRemark() : "");
        XhyProcessLog processLog = auditWithProcessLog(process, curNode, auditDto);
        XhyProcessNode node = runAuditPipeline(process, curNode, auditDto);
        ProcessAuditResultVo vo = new ProcessAuditResultVo();
        vo.setProcessLog(processLog);
        vo.setNextNode(node);
        return vo;
    }

    /**
     * 审批前置补充（各业务类型可回填 auditDto，如 getBizInfo → auditCompany）+ 构建上下文 + 执行 Pipeline。
     */
    private XhyProcessNode runAuditPipeline(XhyProcess process, XhyProcessNode curNode, ProcessAuditDto auditDto) {
        callbackRegistry.get(process.getProcessType()).prepareAuditDto(auditDto, process.getSubjectId(), process.getProcessTemplateId());
        ProcessContext ctx = 
        // 并发保护：落库时要求流程仍停在本节点，防止两人同时审批连跳两级
        ProcessContext.builder().process(process).currentNode(curNode).auditDto(auditDto).phase(Phase.AUDIT).expectedNodeId(curNode.getId()).build();
        return pipelineEngine.execute(ctx);
    }

    /**
     * 查询流程当前状态（0=审核中 1=通过 -1=驳回 -2=已终止）。
     * 供业务方判断草稿/重提是否还能复用当前流程，避免在已终止流程上继续审批。
     */
    public Integer getProcessStatus(Long processId) {
        if (processId == null) {
            return null;
        }
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        return process == null ? null : process.getProcessStatus();
    }

    /**
     * 将已结束的流程重新拉回开始节点，供申请人修改后重提。
     * 复用原流程实例，历史审批日志不丢失；事务内只改流程主体，随后由业务方调用 audit 推进到下一节点。
     */
    public void reopenForResubmit(Long processId, Long operatorUserId) {
        AssertUtils.error(processId == null, "流程ID不能为空");
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        AssertUtils.error(process == null, "流程不存在！");
        AssertUtils.error(Objects.equals(process.getProcessStatus(), ProcessStatusEnum.APPROVE.getType()), "流程已通过，不能重新提交");
        XhyProcessNode startNode = processTemplateService.getStartNode(process.getShId(), process.getProcessTemplateId());
        AssertUtils.error(startNode == null, "没有找到开始节点，请联系秘书处检查流程配置！");
        process.setProcessStatus(ProcessStatusEnum.AUDITING.getType());
        process.setNodeId(startNode.getId());
        process.setOperateUser(operatorUserId);
        process.setOperateUserType(ProcessUserTypeEnum.APPLY_USER.getType());
        process.setRejectRemark("");
        process.setUpdateTime(new Date());
        processInstanceSupport.modifyProcess(process);
    }

    /**
     * 管理员手动终止流程（统一入口：原 stop / finish）。
     * <p>
     * 写 END 节点日志、更新终态、发布 Approve/Reject 事件（→ 业务回调 + 通知 + 抄送）。
     *
     * @param dto             审批参数（processId、shId、auditStatus、auditRemark 等）
     * @param operatorUserId  操作人；为 null 时使用 {@code dto.userId}
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
        AssertUtils.error(dto.getProcessId() == null, "流程ID不能为空");
        XhyProcess process = processInstanceSupport.findProcessById(dto.getProcessId());
        AssertUtils.error(process == null, "流程不存在！");
        AssertUtils.error(dto.getShId() != null && !Objects.equals(dto.getShId(), process.getShId()), "流程不存在！");
        // 已结束（通过/驳回/取消）的流程不允许再次终止，避免业务回调（会员开通、证书发放等）重复执行
        ProcessStatusGuard.requireAuditing(process, "流程已结束，不能重复终止！");
        dto.setShId(process.getShId());
        Long operator = operatorUserId != null ? operatorUserId : dto.getUserId();
        AssertUtils.error(operator == null, "请输入操作人信息");
        dealSpecialStop(process, operator, dto.getAuditStatus());
        XhyProcessNode endNode = processTemplateService.findNodesByTemplateIdAndNodeType(process.getShId(), process.getProcessTemplateId(), ProcessNodeTypeEnum.END.getCode());
        genProcessLog(process, dto.getProcessId(), operator, dto.getAuditStatus() != null && dto.getAuditStatus() == 1 ? 1 : -2, dto.getAuditRemark(), endNode, dto.getAuditResultType());
        // 传入读取时的节点做并发保护：两人同时终止时只有第一笔生效，第二笔抛「已被处理」
        terminationService.finishManually(process, endNode, dto.getAuditStatus(), dto.getAuditRemark(), process.getNodeId());
    }

    /**
     * dealSpecialStop 等价逻辑：入会审批手动通过时，如果有任职分会，补充任职审核日志。
     */
    private void dealSpecialStop(XhyProcess process, Long userId, Integer auditStatus) {
        if (auditStatus == null || auditStatus != 1) {
            return;
        }
        if (ProcessTypeEnum.MEMBER_APPLY.getType() != process.getProcessType() && ProcessTypeEnum.OFFER_APPLY.getType() != process.getProcessType()) {
            return;
        }
        XhyProcessNode offerNode = processTemplateService.findNodesByTemplateIdAndNodeType(process.getShId(), process.getProcessTemplateId(), ProcessNodeTypeEnum.OFFER_AUDIT.getCode());
        if (offerNode == null) {
            return;
        }
        XhyProcessLog log = getProcessLog(process, userId, offerNode);
        processLogSupport.addAuditLog(log);
    }

    private XhyProcessLog getProcessLog(XhyProcess process, Long userId, XhyProcessNode offerNode) {
        XhyProcessLog log = new XhyProcessLog();
        log.setId(SequenceUtils.getLongSequence());
        log.setShId(process.getShId());
        log.setProcessId(process.getId());
        log.setNodeId(offerNode.getId());
        log.setNodeName(offerNode.getName());
        log.setOperateUser(userId);
        log.setOperateStatus(1);
        log.setCreateTime(new Date());
        log.setUpdateTime(new Date());
        log.setRemark("手动结束流程，自动通过");
        log.setDeleted(false);
        return log;
    }

    /**
     * Pipeline 流程回退。
     */
    @Transactional(rollbackFor = Exception.class)
    public void rollback(Long userId, Long processId) {
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        AssertUtils.error(process == null, "未找到流程信息！");
        // 只有审核中的流程可回退：已通过/已驳回/已取消都不允许
        ProcessStatusGuard.requireAuditing(process, "流程已结束，无法回退！");
        XhyProcessLog lastLog = processLogSupport.getLastLog(processId);
        AssertUtils.error(lastLog == null, "未找到上一条审批日志！");
        XhyProcessNode node = processTemplateService.getNodeById(lastLog.getNodeId());
        ProcessContext ctx = 
        // 并发保护：回退后重新进入节点时，要求流程仍停在校验过的当前节点
        ProcessContext.builder().process(process).phase(Phase.ENTRY).currentNode(node).expectedNodeId(process.getNodeId()).build();
        //单位类型的节点需要判断用户的单位信息
        if (Objects.equals(node.getOperateUserType(), ProcessUserTypeEnum.COMPANY.getType()) || ProcessNodeTypeEnum.isCompanyAudit(node.getType())) {
            List<Long> userIds = companyAdminReadSpi.getAdminIds(process.getShId(), lastLog.getOpreateCompany());
            AssertUtils.error(!userIds.contains(userId), "没有操作权限");
            ctx.setTransitAuditCompany(lastLog.getOpreateCompany());
        } else {
            AssertUtils.error(!Objects.equals(lastLog.getOperateUser(), userId), "操作失败，您不是上一条审批日志的操作人！");
        }
        Long lastNode = lastLog.getOperateStatus() == 1 ? node.getPassId() : node.getRejectId();
        AssertUtils.error(!Objects.equals(process.getNodeId(), lastNode), "操作失败，流程当前节点与回退目标不匹配，可能已被他人操作，请刷新后重试！");
        //审批日志设为撤回状态
        lastLog.setRolledBack(true);
        processLogSupport.updateLog(lastLog);
        //清空驳回原因
        process.setRejectRemark("");
        pipelineEngine.execute(ctx);
    }

    // ──────────────── 日志辅助 ────────────────
    private XhyProcessLog auditWithProcessLog(XhyProcess process, XhyProcessNode curNode, ProcessAuditDto dto) {
        XhyProcessLog processLog = genProcessLog(process, curNode, dto);
        if (CollUtil.isNotEmpty(dto.getPageAnswers())) {
            FormBo formBo = new FormBo(dto.getPageAnswers(), processLog.getFormId(), processLog.getId(), dto.getUserId());
            formService.saveAnswer(formBo);
            processLog.setScore(formBo.getScore());
            processLog.setRemark(formBo.getRemark());
            processLog.setSignUrl(formBo.getSignUrl());
            if (processLog.getAuditResultType() == null) {
                processLog.setAuditResultType(formBo.getAuditResultType());
            }
        }
        processLogSupport.addAuditLog(processLog);
        return processLog;
    }

    private XhyProcessLog genProcessLog(XhyProcess process, XhyProcessNode curNode, ProcessAuditDto dto) {
        Long auditCompany = ProcessNodeTypeEnum.COMPANY_AUDIT.getCode().equals(curNode.getType()) ? process.getOperateUser() : null;
        XhyProcessLog log = new XhyProcessLog();
        log.setId(SequenceUtils.getLongSequence());
        log.setShId(process.getShId());
        log.setProcessId(dto.getProcessId());
        log.setNodeId(curNode.getId());
        log.setAuditResultType(dto.getAuditResultType());
        log.setOpreateCompany(auditCompany);
        log.setNodeName(curNode.getName());
        log.setFormId(dto.getFormId() != null ? dto.getFormId() : curNode.getFormId());
        // 文件仅在审核日志成功保存后对后续节点可见，不写表单定义。
        log.setFormFile(dto.getFormFile());
        log.setOperateUser(dto.getUserId());
        log.setIsChecker(dto.getIsChecker());
        log.setOperateStatus(dto.getAuditStatus());
        log.setRemark(dto.getAuditRemark());
        log.setCreateTime(new Date());
        log.setUpdateTime(new Date());
        log.setDeleted(false);
        return log;
    }

    private void genProcessLog(XhyProcess process, Long processId, Long userId, Integer auditStatus, String remark, XhyProcessNode curNode, String resultType) {
        XhyProcessLog log = new XhyProcessLog();
        log.setId(SequenceUtils.getLongSequence());
        log.setShId(process.getShId());
        log.setProcessId(processId);
        log.setNodeId(curNode.getId());
        log.setNodeName(curNode.getName());
        log.setOperateUser(userId);
        log.setOperateStatus(auditStatus);
        log.setRemark(remark);
        log.setCreateTime(new Date());
        log.setUpdateTime(new Date());
        log.setDeleted(false);
        log.setAuditResultType(resultType);
        processLogSupport.addAuditLog(log);
    }

    /**
     * Pipeline 取消流程。
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long processId) {
        pipelineEngine.cancel(processId);
    }

    /**
     * Pipeline processDetail — 使用 MetadataProvider。
     * 组装逻辑已下沉至 ProcessDetailSupport（ProcessInstanceService 也用它），此处保留对外方法做转发（#4049 环2）。
     */
    public ProcessDetail processDetail(XhyProcess process, Long userId) {
        return processDetailSupport.processDetail(process, userId);
    }

    // ──────────────── 流程启动 ────────────────
    /**
     * Pipeline 流程启动。
     */
    @Transactional(rollbackFor = Exception.class)
    public XhyProcess start(StartProcessRequest request) {
        StartPreparation prepared = prepareStart(request);
        XhyProcess process = prepared.getProcess();
        XhyProcessNode startNode = prepared.getStartNode();
        Long applyUserId = request.getApplyUserId();
        Long auditCompany = request.getAuditCompany();
        processInstanceSupport.addProcess(process);
        // 启动日志
        genProcessLog(process, process.getId(), applyUserId, 1, "", startNode, null);
        ProcessAuditDto auditDto = ProcessAuditDto.builder().auditStatus(1).auditRemark("").userId(applyUserId).auditCompany(auditCompany).build();
        ProcessContext ctx = ProcessContext.builder().process(process).currentNode(startNode).phase(Phase.AUDIT).auditDto(auditDto).build();
        pipelineEngine.execute(ctx);
        return process;
    }

    // ──────────────── 权限校验 ────────────────
    /**
     * 下载使用与当前审核相同的权限，不允许任意表单或历史节点拼接。
     */
    public FormDocExportDto getNodeFormTemplate(Integer shId, Long processId, Long nodeId, Long userId) {
        // 本类已去掉 ProcessService 注入（避免与 preview 成环），流程主体改走只读组件
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        AssertUtils.error(process == null || !Objects.equals(shId, process.getShId()), "流程不存在或无查看权限");
        // 共享审核弹窗也会探测其他业务的能力；非申报流程不支持此功能，不应误报节点变更。
        if (!Objects.equals(process.getProcessType(), ProcessTypeEnum.PROJECT_APPLY.getType())) {
            return null;
        }
        AssertUtils.error(!Objects.equals(nodeId, process.getNodeId()), "当前申报节点已变更");
        XhyProcessNode node = processTemplateService.getNodeById(nodeId);
        AssertUtils.error(node == null, "当前节点不存在");
        if (node.getFormId() == null || !ProcessNodeTypeEnum.supportsNodeForm(node.getType())) {
            return null;
        }
        AssertUtils.error(userId == null || userId <= 0, "没有操作权限");
        checkAudit(process, userId, node);
        XhyForm form = formService.getForm(node.getFormId());
        AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(shId, form.getShId()), "当前表单不存在");
        if (!Objects.equals(form.getUseTo(), 1)) {
            return null;
        }
        return FormDocExportDto.builder().shId(shId).formId(form.getId()).docTemplate(form.getDocTemplate()).formPages(templateDefinitionService.getDefinitionPages(shId, form.getId())).build();
    }

    private void checkAudit(XhyProcess process, Long userId, XhyProcessNode curNode) {
        // 时效
        if (curNode.getStartTime() != null && curNode.getStartTime().after(new Date())) {
            throw new ValidateException("审批还未开始！");
        }
        if (curNode.getEndTime() != null && curNode.getEndTime().before(new Date())) {
            throw new ValidateException("审批已结束！");
        }
        //专家评审/会审节点的权限在业务侧校验
        if (ProcessNodeTypeEnum.isExpertNode(curNode.getType()) || ProcessNodeTypeEnum.FINAL_COMMENT.getCode().equals(curNode.getType())) {
            return;
        }
        // 超管免校验
        int isAdmin = 0;
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin != null) {
            isAdmin = admin.getIsAdmin();
        }
        if (isAdmin >= 3) {
            return;
        }
        Long operateUser = process.getOperateUser();
        String operateUserType = process.getOperateUserType();
        // 审批权限统一走操作人解析：解析出候选人列表后判断当前登录人是否在列表内。
        // 用户组/部门也走同一口径（单次窄索引查询 + 列表比较），不再各类型一套写法。
        OperateUserContext ctx = OperateUserContext.builder().shId(process.getShId()).processId(process.getId()).nodeId(curNode.getId()).applyUserId(process.getApplyUser()).operateUser(operateUser).operateUserType(operateUserType).process(process).node(curNode).auditUserId(userId).build();
        // 未识别的类型：解析器记 warn 并返回无候选人，这里按「没有操作权限」拒绝（不再静默放行）
        AssertUtils.error(!operateUserResolverRegistry.canAudit(ctx), "没有操作权限");
    }

    public Map<Long, ProcessUserBo> getCurOperateUserInfoBatch(Integer shId, List<Long> processIds) {
        return processOperateUserService.getCurOperateUserInfo(shId, processIds);
    }

    public ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId) {
        return processOperateUserService.getCurOperateUserInfo(shId, processId);
    }

    public void setProcessUser(Integer shId, List<? extends ProcessUserInfoBo> list) {
        if (CollUtil.isNotEmpty(list)) {
            List<Long> processIds = list.stream().map(ProcessUserInfoBo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
            if (CommonUtil.collectionIsNotNull(processIds)) {
                Map<Long, ProcessUserBo> processUserBoMap = getCurOperateUserInfoBatch(shId, processIds);
                for (ProcessUserInfoBo item : list) {
                    if (item.getProcessId() != null && processUserBoMap.containsKey(item.getProcessId())) {
                        item.setProcessUserBo(processUserBoMap.get(item.getProcessId()));
                    }
                }
            }
        }
    }

    public void setProcessUser(Integer shId, ProcessUserInfoBo processUserInfoBo) {
        ProcessUserBo processUserBo = getCurOperateUserInfo(shId, processUserInfoBo.getProcessId());
        processUserInfoBo.setProcessUserBo(processUserBo);
    }

    private AuditPreparation prepareAudit(ProcessAuditDto auditDto) {
        XhyProcess process = processInstanceSupport.findProcessById(auditDto.getProcessId());
        AssertUtils.error(process == null, "流程不存在！");
        AssertUtils.error(auditDto.getShId() != null && !Objects.equals(auditDto.getShId(), process.getShId()), "流程不存在！");
        // 只有「审核中」的流程可以审批：通过/驳回/已终止的流程不能再被推进（显式拦截，不依赖操作人类型偶然拒绝）
        ProcessStatusGuard.requireAuditing(process, "流程已结束，不能再审批！");
        auditDto.setShId(process.getShId());
        XhyProcessNode curNode = processTemplateService.getNodeById(process.getNodeId());
        AssertUtils.error(curNode == null, "未找到当前节点！");
        // 停在结束节点的流程同样视为已结束，避免用 END 节点的权限判定给出误导性的「没有操作权限」
        AssertUtils.error(ProcessNodeTypeEnum.END.getCode().equals(curNode.getType()), "流程已结束，不能再审批！");
        // 操作人必须是真实用户：不再把 -1 当"系统审批"免检开关（该值可被外部请求构造，等于后门）。
        // 历史上 -1 表示"系统自动操作"，现网已改为 pipeline 内的自动跳过（NodeResult.skip），不需要走审批入口；
        // 这里打 warn，便于在回归中发现仍按老口径传 -1 的调用方。
        if (Objects.equals(auditDto.getUserId(), -1L)) {
            log.warn("审批请求使用系统操作人 -1（已不再支持，按无操作人拒绝）：processId={}, nodeId={}", process.getId(), process.getNodeId());
        }
        AssertUtils.error(auditDto.getUserId() == null || auditDto.getUserId() <= 0, "请输入操作人信息");
        AssertUtils.error(auditDto.getCurNodeId() != null && !auditDto.getCurNodeId().equals(process.getNodeId()), "与流程所处节点不匹配，请检查是否重复提交！");
        AssertUtils.error(CommonUtil.isNotBlank(auditDto.getNodeType()) && !auditDto.getNodeType().equals(curNode.getType()), "节点类型错误");
        checkAudit(process, auditDto.getUserId(), curNode);
        validateNodeFormSubmission(process, curNode, auditDto);
        return new AuditPreparation(process, curNode);
    }

    /**
     * 只约束申报普通节点，保留专家评分和其他业务原有表单规则。
     */
    private void validateNodeFormSubmission(XhyProcess process, XhyProcessNode node, ProcessAuditDto dto) {
        boolean ordinary = isOrdinaryNodeForm(process, node);
        AssertUtils.error(CommonUtil.isNotBlank(dto.getFormFile()) && !ordinary, "当前节点不支持上传审核表单文件");
        if (!ordinary) {
            return;
        }
        boolean hasData = dto.getFormId() != null || CollUtil.isNotEmpty(dto.getPageAnswers()) || CommonUtil.isNotBlank(dto.getFormFile());
        AssertUtils.error(node.getFormId() == null && hasData, "节点表单配置已变更，请刷新后重试");
        AssertUtils.error(dto.getFormId() != null && !Objects.equals(node.getFormId(), dto.getFormId()), "节点表单配置已变更，请刷新后重试");
        // 不接受旧人员记录或客户端补回已取消的表单，日志按当前引用保存。
        dto.setFormId(node.getFormId());
        XhyForm form = node.getFormId() == null ? null : formService.getForm(node.getFormId());
        // 配了审核表模板就必须随本次审核提交，避免只靠某一端拦截。
        boolean templateRequired = isAuditSheetTemplate(form, process.getShId());
        AssertUtils.error(templateRequired && CommonUtil.isBlank(dto.getFormFile()), "请上传审核表");
        if (CommonUtil.isNotBlank(dto.getFormFile())) {
            AssertUtils.error(dto.getCurNodeId() == null, "请刷新当前节点后重新上传文件");
            AssertUtils.error(form == null || Boolean.TRUE.equals(form.getDeleted()) || !Objects.equals(form.getShId(), process.getShId()) || !Objects.equals(form.getUseTo(), 1), "当前表单不支持上传审核文件");
            AssertUtils.error(dto.getFormFile().length() > 1024 || !XhyStorageUrlUtils.isTrustedStorageUrl(dto.getFormFile()), "请上传有效的审核表单文件");
        }
    }

    /**
     * 是否为「申报普通审核节点」。只有这类节点才挂审核表单，专家评分/Q&A 等节点保留原有规则。
     */
    private boolean isOrdinaryNodeForm(XhyProcess process, XhyProcessNode node) {
        return Objects.equals(process.getProcessType(), ProcessTypeEnum.PROJECT_APPLY.getType()) && ProcessNodeTypeEnum.supportsNodeForm(node.getType());
    }

    /**
     * 表单是否配了审核表（Word 导出模板）。三个条件缺一不可：未删除、可在审核页使用(useTo=1)、同协会，
     * 否则视为未配置，避免串协会或已废弃模板把审核卡死。
     */
    private boolean isAuditSheetTemplate(XhyForm form, Integer shId) {
        return form != null && !Boolean.TRUE.equals(form.getDeleted()) && Objects.equals(form.getShId(), shId) && Objects.equals(form.getUseTo(), 1) && CommonUtil.isNotBlank(form.getDocTemplate());
    }

    /**
     * 该节点的审核是否强制要求上传审核表，口径与 {@link #validateNodeFormSubmission} 完全一致。
     * <p>
     * 批量审核入参（ProcessBatchAuditDto）没有审核表文件字段，逐条复用必然触发「请上传审核表」，
     * 因此批量入口须在进入循环前用本方法提前拦截，而不是让用户填完表单才失败。
     */
    public boolean requiresAuditSheet(XhyProcess process, XhyProcessNode node) {
        if (process == null || node == null || node.getFormId() == null || !isOrdinaryNodeForm(process, node)) {
            return false;
        }
        return isAuditSheetTemplate(formService.getForm(node.getFormId()), process.getShId());
    }

    private StartPreparation prepareStart(StartProcessRequest request) {
        ProcessTypeEnum processTypeEnum = ProcessTypeEnum.getByType(request.getProcessType());
        Integer shId = request.getShId();
        Integer processTemplateId = request.getProcessTemplateId();
        XhyProcessNode startNode = processTemplateService.findNodesByTemplateIdAndNodeType(shId, processTemplateId, ProcessNodeTypeEnum.START.getCode());
        AssertUtils.error(startNode == null, "没有找到开始节点，请联系秘书处检查流程配置！");
        XhyProcess process = new XhyProcess();
        process.setShId(shId);
        process.setSubjectId(request.getSubjectId());
        process.setParentSubjectId(request.getParentSubjectId());
        process.setProcessType(processTypeEnum.getType());
        process.setProcessTemplateId(processTemplateId);
        process.setApplyUser(request.getApplyUserId());
        process.setNodeId(startNode.getId());
        return new StartPreparation(process, startNode);
    }

    private ProcessAuditDto buildStartAuditDto(Long applyUserId, Long auditCompany) {
        return ProcessAuditDto.builder().auditStatus(1).auditRemark("").userId(applyUserId).auditCompany(auditCompany).build();
    }


    private static final class AuditPreparation {
        private final XhyProcess process;
        private final XhyProcessNode currentNode;

        private AuditPreparation(XhyProcess process, XhyProcessNode currentNode) {
            this.process = process;
            this.currentNode = currentNode;
        }

        private XhyProcess getProcess() {
            return process;
        }

        private XhyProcessNode getCurrentNode() {
            return currentNode;
        }
    }


    private static final class StartPreparation {
        private final XhyProcess process;
        private final XhyProcessNode startNode;

        private StartPreparation(XhyProcess process, XhyProcessNode startNode) {
            this.process = process;
            this.startNode = startNode;
        }

        private XhyProcess getProcess() {
            return process;
        }

        private XhyProcessNode getStartNode() {
            return startNode;
        }
    }
}
