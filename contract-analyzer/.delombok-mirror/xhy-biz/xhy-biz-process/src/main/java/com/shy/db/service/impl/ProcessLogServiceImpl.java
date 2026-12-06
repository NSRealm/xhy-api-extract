package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.http.HttpUtil;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.PageResult;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.FormFieldBzTypeEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.HtmlUtils;
import com.shy.common.vo.ProcessLogVo;
import com.shy.db.dao.XhyOaTemplateMapper;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.dao.xhyOaApplyMapper;
import com.shy.db.entity.*;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.process.pipeline.meta.ProcessMetadataRegistry;
import com.shy.db.service.FormService;
import com.shy.db.service.ProcessLogService;
import com.shy.db.service.support.ProcessLogSupport;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * {@link ProcessLogService} 默认实现。
 */
@Service
public class ProcessLogServiceImpl implements ProcessLogService {

    /**
     * poi-tl 能识别的图片后缀（与 {@code PictureType.suggestFileType} 的白名单一致）。
     * <p>本地/相对路径的签名图靠后缀判类型，识别不出会抛 {@code IllegalArgumentException}，
     * 最终被包成「Error Render Data format for template: [@signUrl]」让整份导出失败，故这里按同一份白名单先挡一道。
     */
    private static final String[] PICTURE_SUFFIXES = {".emf", ".wmf", ".pict", ".jpeg", ".jpg", ".png",
            ".dib", ".gif", ".tiff", ".tif", ".eps", ".bmp", ".wpg"};

    /** OA 驳回重提时系统写在开始行上的固定备注：允许被当前表单答案替换 */
    private static final String OA_RESUBMIT_REMARK = "修改材料，重新提交";

    /** 提交人意见的字段名兜底：只认这三个精确名，其它相似名不取 */
    private static final List<String> OA_SUBMIT_REMARK_FIELD_NAMES =
            Collections.unmodifiableList(Arrays.asList("提交人意见", "提交意见", "申请人意见"));

    @Resource
    private XhyProcessLogMapper processLogMapper;
    // 流程日志薄读写已下沉到 ProcessLogSupport（只依赖 mapper）：本类与环内调用方共用一份实现（#4049 环2）
    @Resource
    private ProcessLogSupport processLogSupport;
    @Resource
    private XhyProcessMapper processMapper;
    @Resource
    private xhyOaApplyMapper oaApplyMapper;
    @Resource
    private XhyOaTemplateMapper oaTemplateMapper;
    @Resource
    private FormService formService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private UserService userService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Resource
    private ProcessMetadataRegistry metadataRegistry;

    @Override
    public void addAuditLog(XhyProcessLog processLog) {
        processLogSupport.addAuditLog(processLog);
    }

    @Override
    public void addAuditLogs(List<XhyProcessLog> processLogs) {
        processLogSupport.addAuditLogs(processLogs);
    }

    @Override
    public List<XhyProcessLog> findByProcessId(Integer shId, Long processId, Long userId) {
        return processLogSupport.findByProcessId(shId, processId, userId);
    }

    @Override
    public Map<Long, List<XhyProcessLog>> findByProcessIds(Integer shId, List<Long> processIds) {
        return processLogMapper.findByProcessIds(shId, processIds, null, null)
                .stream()
                .collect(Collectors.groupingBy(XhyProcessLog::getProcessId));
    }

    @Override
    public List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId) {
        return processLogSupport.findNodeLogByUserIds(shId, processId, userIds, nodeId);
    }

    @Override
    public List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId, Integer nodeStatus) {
        return processLogSupport.findNodeLogByUserIds(shId, processId, userIds, nodeId, nodeStatus);
    }

    @Override
    public XhyProcessLog checkUserHasAudit(Integer shId, Long processId, Long userId, Long nodeId) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("processId", processId).andEqualTo("operateUser", userId)
                .andEqualTo("nodeId", nodeId).andEqualTo("nodeStatus", 0);
        return processLogMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyProcessLog getLogById(Long processLogId) {
        return processLogMapper.selectByPrimaryKey(processLogId);
    }

    @Override
    public XhyProcessLog getLastLog(Long processId) {
        return processLogSupport.getLastLog(processId);
    }

    @Override
    public void updateLog(XhyProcessLog lastLog) {
        processLogSupport.updateLog(lastLog);
    }

    @Override
    public void updateNodeAuditStatus(Integer shId, Long processId, Long nodeId) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and().andEqualTo("shId", shId).andEqualTo("processId", processId)
                .andEqualTo("nodeId", nodeId).andEqualTo("nodeStatus", 0).andEqualTo("deleted", false);

        XhyProcessLog log = new XhyProcessLog();
        log.setNodeStatus(1);

        processLogMapper.updateByExampleSelective(log, example);
    }

    @Override
    public PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyProcessLog> logList = processLogMapper.findByProcessIds(shId, processIds, null, null);
        List<ProcessLogVo> logVoList = logList.stream().map(e -> {
            ProcessLogVo vo = new ProcessLogVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageResult<ProcessLogVo> pageResult = new PageResult<>();
        pageResult.setTotal(((int) PageInfo.of(logList).getTotal()));
        pageResult.setList(logVoList);
        return pageResult;
    }

    @Override
    public List<ProcessLogBo> getProcessLogWithForm(Integer shId, List<Long> processIds, String nodeType) {
        List<XhyProcessLog> processLogs = processLogMapper.findByProcessIds(shId, processIds, null, nodeType);
        return processLogs.stream().map(e -> {
            ProcessLogBo processLogBo = new ProcessLogBo();
            BeanUtil.copyProperties(e, processLogBo);
            // 新附件仅经有记录/轮次权限的流程文档接口返回，原有申报人接口不扩散文件。
            processLogBo.setFormFile(null);
            return processLogBo;
        }).sorted((o1, o2) -> {
            if (o1.getCreateTime() == null) {
                return 1;
            }
            if (o2.getCreateTime() == null) {
                return -1;
            }
            return (int) (o1.getCreateTime().getTime() - o2.getCreateTime().getTime());
        }).peek(bo -> {
            if (bo.getFormId() != null) {
                List<FormPageBo> pagesWithAnswer = formService.getPagesWithAnswer(shId, bo.getFormId(), bo.getId(), false);
                bo.setFormPages(pagesWithAnswer);
            }
        }).collect(Collectors.toList());
    }

    @Override
    public String getRefuseReasonByProcessId(Integer shId, Long processId) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        if (process == null || process.getProcessStatus() != -2) {
            return null;
        }
        List<XhyProcessLog> processLogs = processLogMapper.findByProcessId(shId, processId, null, ProcessNodeTypeEnum.END.getCode());
        if (CollUtil.isEmpty(processLogs)) {
            return null;
        }
        return processLogs.get(0).getRemark();
    }

    @Override
    public String exportProcessLog2Doc(Long processId) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        if (process == null) {
            throw new BizException("未找到流程信息！");
        }
        ProcessToDoVo processToDoVo = new ProcessToDoVo();
        BeanUtils.copyProperties(process, processToDoVo);
        List<XhyProcessLog> processLogs = findByProcessId(process.getShId(), processId, null);
        List<ProcessLogVo> logs = processLogs.stream().map(e -> {
            ProcessLogVo logVo = new ProcessLogVo();
            BeanUtils.copyProperties(e, logVo);
            if (StringUtils.isBlank(logVo.getOperateUserName()) && StringUtils.isNotBlank(logVo.getOperateUserMobile())) {
                logVo.setOperateUserName(logVo.getOperateUserMobile());
            }
            if (StringUtils.isNotBlank(e.getRemark()) && HttpUtil.isHttps(e.getRemark())) {
                logVo.setRemark("-");
            }
            // 手写签名在 word 模板里是图片标签 {{@signUrl}}：poi-tl 只接受"能识别出图片类型"的值，
            // 空串/空白串（BeanUtils 已把 '' 拷进 VO）或识别不出类型的路径会让渲染直接抛异常 → 整份导出失败。
            // 所以这里显式归一：拿不到可用图片地址就置 null（poi-tl 对 null 只清占位符，不会抛）。
            logVo.setSignUrl(resolveExportSignUrl(e.getSignUrl()));
            return logVo;
        }).sorted(Comparator.comparing(ProcessLogVo::getCreateTime)).collect(Collectors.toList());
        processToDoVo.setLogs(logs);

        // 用户被删时 getById 返回 null：三个申请人字段全部留空，不能再直接 getCompanyName() 抛 NPE
        XhyUser applyUser = process.getApplyUser() == null ? null : userService.getById(process.getApplyUser());

        Map<Long, String> subjectMap = new HashMap<>();
        ProcessMetadataProvider provider = metadataRegistry.get(process.getProcessType());
        if (provider != null) {
            subjectMap = provider.getApplySubject(process.getShId(),
                    Collections.singletonList(process.getSubjectId()));
        }
        String applySubject = subjectMap.getOrDefault(process.getSubjectId(), "");
        processToDoVo.setApplyUserName(applyUser == null ? ""
                : StringUtils.defaultIfBlank(applyUser.getUsername(), applyUser.getMobile()));
        processToDoVo.setApplyUserCompany(applyUser == null ? "" : StringUtils.defaultIfBlank(applyUser.getCompanyName(), ""));
        processToDoVo.setApplyUserMobile(applyUser == null ? "" : StringUtils.defaultIfBlank(applyUser.getMobile(), ""));
        processToDoVo.setApplySubject(applySubject);
        OaFormExportInfo oaFormInfo = setOaExportInfo(process, processToDoVo);
        // 回填最新 start 行：必须晚于上面的日志构建，否则意见里的链接会被"HTTPS 备注显示 -"规则吃掉
        applyOaSubmitInfoToLatestStartLog(logs, oaFormInfo);

        Configure config = Configure.builder()
                .bind("logs", new LoopRowTableRenderPolicy())
                .build();
        ByteArrayOutputStream bos = null;
        InputStream is = null;
        try {
            bos = new ByteArrayOutputStream();
            ClassPathResource resource = new ClassPathResource("template/processLogs.docx");
            is = resource.getInputStream();
            XWPFTemplate.compile(is, config).render(processToDoVo, bos);
            String title = processToDoVo.getCreateTimeStr()
                    + StringUtils.defaultIfBlank(applySubject, processToDoVo.getProcessTypeShow());
            return cosClientUtils.uploadFile(bos.toByteArray(), process.getShId(), title, CosFilePathEnum.WORD, FileSuffixEnum.DOCX);
        } catch (IOException ignored) {
        } finally {
            IoUtil.close(bos);
            IoUtil.close(is);
        }
        throw new ValidateException("文件生成失败！");
    }

    /**
     * 取"能交给 poi-tl 图片标签渲染"的签名地址，取不到返回 null。
     *
     * <p>poi-tl 的 {@code Pictures.of(path)} 分两支：{@code path.startsWith("http")} 走 URL 分支（图片类型由下载后的
     * 字节判定，不做后缀校验），其余一律走本地文件分支并用 {@code PictureType.suggestFileType(path)} 按后缀猜类型 ——
     * 猜不出就抛 {@code IllegalArgumentException}。空串正落在这条路上（既不是 http、也没有后缀），
     * 报错信息就是线上看到的 {@code Error Render Data format for template: [@signUrl]}。</p>
     *
     * @param signUrl 流程日志里的手写签名地址（库里的值可能是 null、''、空白串或带查询串的地址）
     */
    private static String resolveExportSignUrl(String signUrl) {
        if (StringUtils.isBlank(signUrl)) {
            return null;
        }
        String exportUrl = COSClientUtils.dealExportAddress(signUrl);
        // startsWith 区分大小写，这里与 poi-tl 的判断保持一致：http 开头的交给它按字节判类型
        if (StringUtils.startsWith(exportUrl, "http")) {
            return exportUrl;
        }
        // 非 http（本地路径/相对 key）：必须带图片后缀，先剥掉查询串再比
        String lowerPath = StringUtils.lowerCase(StringUtils.substringBefore(exportUrl, "?"));
        return Arrays.stream(PICTURE_SUFFIXES).anyMatch(lowerPath::endsWith) ? exportUrl : null;
    }

    /**
     * 回填 OA 表单信息，返回本次收集到的「提交人意见 / 手写签名」，供调用方回填开始行。
     *
     * <p>模板标题为空只影响「申请类型」格，不再像以前那样直接 return 把表单答案也一起丢掉。</p>
     */
    private OaFormExportInfo setOaExportInfo(XhyProcess process, ProcessToDoVo processToDoVo) {
        if (!Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType())) {
            return null;
        }
        xhyOaApply oaApply = oaApplyMapper.selectByPrimaryKey(process.getSubjectId());
        if (oaApply == null || !Objects.equals(process.getShId(), oaApply.getShId()) || oaApply.getApplyTemplateId() == null) {
            return null;
        }
        XhyOaTemplate oaTemplate = oaTemplateMapper.selectByPrimaryKey(oaApply.getApplyTemplateId());
        if (oaTemplate == null) {
            return null;
        }
        // 标题先回填：模板没有 formId 时「申请类型」格仍应有值，只是没有表单答案可补
        if (StringUtils.isNotBlank(oaTemplate.getTitle())) {
            processToDoVo.setProcessTemplateName(oaTemplate.getTitle());
        }
        if (oaTemplate.getFormId() == null) {
            return null;
        }
        OaFormExportInfo info = collectOaFormExportInfo(process.getShId(), oaTemplate.getFormId(), process.getSubjectId());
        String applyDetail = joinOaDetailLines(info.details);
        if (StringUtils.isNotBlank(applyDetail)) {
            processToDoVo.setApplySubject(applyDetail);
        }
        return info;
    }

    /**
     * 一次遍历同时收集：申请事项明细、提交人意见、手写签名。
     *
     * <p>子表单沿用 {@code refForm} 递归，并保留 {@code visitingFormIds} 进/出，
     * 避免 OA 表单互相引用时栈溢出。</p>
     */
    private OaFormExportInfo collectOaFormExportInfo(Integer shId, Long formId, Long recordId) {
        OaFormExportInfo info = new OaFormExportInfo();
        if (shId == null || formId == null || recordId == null) {
            return info;
        }
        collectOaFormFields(shId, formId, recordId, new HashSet<>(), info);
        return info;
    }

    private void collectOaFormFields(Integer shId, Long formId, Long recordId,
                                     Set<Long> visitingFormIds, OaFormExportInfo info) {
        if (formId == null || !visitingFormIds.add(formId)) {
            return;
        }
        try {
            List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, recordId, false);
            for (FormPageBo page : pages) {
                if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                    continue;
                }
                for (PageFieldBo pageAnswer : page.getPageFieldAnswers()) {
                    if (pageAnswer == null || CollUtil.isEmpty(pageAnswer.getFields())) {
                        continue;
                    }
                    for (FormFieldBo field : pageAnswer.getFields()) {
                        collectOaField(shId, recordId, visitingFormIds, info, field);
                    }
                }
            }
        } finally {
            visitingFormIds.remove(formId);
        }
    }

    private void collectOaField(Integer shId, Long recordId, Set<Long> visitingFormIds,
                                OaFormExportInfo info, FormFieldBo field) {
        if (field == null || Objects.equals(field.getOnShow(), 0)) {
            return;
        }
        String paramType = field.getParamType();
        if (FormFieldTypeEnum.SUB_FORM.getCode().equals(paramType)) {
            if (field.getRefForm() != null && field.getRefForm() > 0) {
                collectOaFormFields(shId, field.getRefForm(), recordId, visitingFormIds, info);
            }
            return;
        }
        // 手写签名走签字列，不进申请事项正文
        if (FormFieldTypeEnum.HAND_SIGN.getCode().equals(paramType)) {
            if (StringUtils.isBlank(info.signUrl)) {
                info.signUrl = StringUtils.trimToNull(field.getAnswer());
            }
            return;
        }
        if (isOaExportIgnoredField(paramType)) {
            return;
        }
        String answer = getOaExportAnswer(field);
        if (StringUtils.isBlank(answer) || StringUtils.isBlank(field.getFieldName())) {
            return;
        }
        String normalizedAnswer = normalizeOaExportAnswer(answer);
        info.details.add(field.getFieldName().trim() + "：" + normalizedAnswer);
        collectOaSubmitRemark(info, field, normalizedAnswer);
    }

    /**
     * 提交人意见：优先 bzType=auditRemark；未命中时按三个精确字段名兜底，其它相似名不取。
     * 遍历顺序不保证，所以两类候选各记第一个，最后再按优先级取。
     */
    private void collectOaSubmitRemark(OaFormExportInfo info, FormFieldBo field, String answer) {
        if (StringUtils.isBlank(info.remarkByBzType)
                && FormFieldBzTypeEnum.AUDIT_REMARK.getCode().equals(field.getBzType())) {
            info.remarkByBzType = answer;
            return;
        }
        if (StringUtils.isBlank(info.remarkByFieldName)) {
            String fieldName = StringUtils.trimToEmpty(field.getFieldName());
            if (OA_SUBMIT_REMARK_FIELD_NAMES.contains(fieldName)) {
                info.remarkByFieldName = answer;
            }
        }
    }

    private String joinOaDetailLines(List<String> details) {
        if (CollUtil.isEmpty(details)) {
            return "";
        }
        List<String> numberedDetails = new ArrayList<>(details.size());
        for (int i = 0; i < details.size(); i++) {
            numberedDetails.add((i + 1) + "." + details.get(i));
        }
        return String.join(System.lineSeparator(), numberedDetails);
    }

    /**
     * 把提交人意见/手写签名补到最新一条 start 日志行。
     *
     * <p>只补最新一条未回滚的 start：更早的 start 行不动，避免用当前答案伪造历史提交内容；
     * 人工已填的备注与已有签名不覆盖。签名在写入前再过一次归一，避免 poi-tl 渲染抛异常。</p>
     */
    private void applyOaSubmitInfoToLatestStartLog(List<ProcessLogVo> logs, OaFormExportInfo info) {
        if (info == null || CollUtil.isEmpty(logs)) {
            return;
        }
        String submitRemark = info.submitRemark();
        String submitSignUrl = StringUtils.isBlank(info.signUrl) ? null : resolveExportSignUrl(info.signUrl);
        if (StringUtils.isBlank(submitRemark) && submitSignUrl == null) {
            return;
        }
        for (int i = logs.size() - 1; i >= 0; i--) {
            ProcessLogVo log = logs.get(i);
            if (!ProcessNodeTypeEnum.START.getCode().equals(log.getNodeType())) {
                continue;
            }
            if (StringUtils.isNotBlank(submitRemark)
                    && (StringUtils.isBlank(log.getRemark()) || OA_RESUBMIT_REMARK.equals(log.getRemark()))) {
                log.setRemark(submitRemark);
            }
            if (submitSignUrl != null && StringUtils.isBlank(log.getSignUrl())) {
                log.setSignUrl(submitSignUrl);
            }
            return;
        }
    }

    /** OA 审批文件里需要回填到开始行 / 申请事项的三样东西。 */
    private static class OaFormExportInfo {
        private final List<String> details = new ArrayList<>();
        private String remarkByBzType;
        private String remarkByFieldName;
        private String signUrl;

        private String submitRemark() {
            return StringUtils.isNotBlank(remarkByBzType) ? remarkByBzType : remarkByFieldName;
        }
    }

    private boolean isOaExportIgnoredField(String paramType) {
        return FormFieldTypeEnum.IMG_UPLOAD.getCode().equals(paramType)
                || FormFieldTypeEnum.MULTI_UPLOAD.getCode().equals(paramType)
                || FormFieldTypeEnum.FILE_UPLOAD.getCode().equals(paramType)
                || FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode().equals(paramType)
                || FormFieldTypeEnum.VIDEO.getCode().equals(paramType)
                || FormFieldTypeEnum.HAND_SIGN.getCode().equals(paramType)
                || FormFieldTypeEnum.DISPLAY_FILE.getCode().equals(paramType);
    }

    private String getOaExportAnswer(FormFieldBo field) {
        if (!FormFieldTypeEnum.FULL_INPUT.getCode().equals(field.getParamType())) {
            return FormDateUtils.displayAnswer(field.lineSeparatorAnswer(), field.getParamType(), field.getFormParamLimit());
        }
        String content = COSClientUtils.getContentByUrl(field.getAnswer());
        return HtmlUtils.html2Text(content);
    }

    private String normalizeOaExportAnswer(String answer) {
        return Arrays.stream(answer.split("\\r?\\n"))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("；"));
    }

    @Override
    public Integer getBranchAuditLogExist(Integer shId, Long processId, Integer processTemplateId, ProcessNodeTypeEnum processNodeTypeEnum) {
        return processLogSupport.getBranchAuditLogExist(shId, processId, processTemplateId, processNodeTypeEnum);
    }

    @Override
    public List<XhyProcessLog> listLatestLogsByProcessIds(Integer shId, List<Long> processIds) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andIn("processId", processIds);
        example.orderBy("createTime").desc();
        return processLogMapper.selectByExample(example);
    }
}
