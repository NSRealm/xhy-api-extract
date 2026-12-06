package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyOfficialDocumentMapper;
import com.shy.db.dao.XhyOfficialDocumentTemplateMapper;
import com.shy.db.dto.DocumentPreviewDto;
import com.shy.db.dto.DocumentSaveDto;
import com.shy.db.dto.DocumentSubmitDto;
import com.shy.db.dto.DocumentTemplateSaveDto;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.ApplyTemplateService;
import com.shy.db.service.DocumentPdfService;
import com.shy.db.service.DocumentService;
import com.shy.db.service.support.AsignSealQuerySupport;
import com.shy.db.service.support.DocumentAttachmentSupport;
import com.shy.db.service.support.DocumentHtmlSupport;
import com.shy.db.service.support.DocumentPermissionSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AsignSealVo;
import com.shy.db.vo.DocumentDetailVo;
import com.shy.db.vo.DocumentInitVo;
import com.shy.db.vo.DocumentListVo;
import com.shy.db.vo.DocumentTemplateVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 公文发文实现（一期）。
 * <p>
 * 三条贯穿全类的纪律：
 * ① **状态与流程解耦**：{@code status} 只有 4+2 个值，「当前环节/处理人/退回原因」一律取 {@link ProcessUserBo}，
 * 本表不冗余任何流程状态（START/END 节点不发进入事件，冗余列必然不同步）。
 * ② **草稿只有拟稿人可见**：SQL 层写死 {@code status<>0 or apply_user=我}，取不到行就报「公文不存在」，
 * 不区分"不存在"与"无权"，防探测。
 * ③ **起流程在本地占位写之后**：占位先行才能把"并发提交/并发撤回"挡在 0 行更新上。
 */
@Service
public class DocumentServiceImpl implements DocumentService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentServiceImpl.class);
    /**
     * 发文字号长度上限：列宽 160，留 #del{id} 墓碑空间
     */
    private static final int MAX_DOC_NO_LENGTH = 130;
    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_SIGN_ORG_LENGTH = 100;
    private static final int MAX_TEMPLATE_NAME_LENGTH = 100;
    private static final int MAX_HEAD_TEXT_LENGTH = 200;
    private static final int MAX_NO_PREFIX_LENGTH = 100;
    private static final int MAX_NO_SUFFIX_LENGTH = 20;
    private static final int MIN_NO_LENGTH = 1;
    private static final int MAX_NO_LENGTH = 6;
    private static final int DEFAULT_NO_LENGTH = 3;
    private static final int MAX_PAGE_SIZE = 100;
    /**
     * 删除墓碑标记：活行禁止含它，否则「活行 X#del5」与「墓碑 X#del5」会撞 uk_sh_docno
     */
    private static final String DEL_TOMBSTONE_FLAG = "#del";
    /**
     * 序号段里最后一个连续数字串 = 序号（只在「前缀之后、后缀之前」的那一段里找）
     */
    private static final Pattern LAST_DIGITS = Pattern.compile("(\\d+)(?!.*\\d)");
    /**
     * 全角字符区间：文号要归一化后入库，否则唯一键拦不住「看起来一样」的两个号
     */
    private static final char FULL_WIDTH_START = '！';
    private static final char FULL_WIDTH_END = '～';
    private static final char SPACE_FULL_WIDTH = '　';
    @Resource
    private XhyOfficialDocumentMapper documentMapper;
    @Resource
    private XhyOfficialDocumentTemplateMapper templateMapper;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ApplyTemplateService applyTemplateService;
    @Resource
    private DocumentPdfService documentPdfService;
    @Resource
    private DocumentPermissionSupport documentPermissionSupport;
    @Resource
    private DocumentAttachmentSupport documentAttachmentSupport;
    @Resource
    private DocumentHtmlSupport documentHtmlSupport;
    @Resource
    private AsignSealQuerySupport asignSealQuerySupport;

    // ──────────────── 列表 / 详情 / 初始化 ────────────────
    @Override
    public Map<String, Object> getDocumentList(Integer shId, Long userId, String keyword, Integer status, Integer page, Integer size) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        PageHelper.startPage(normalizePage(page), normalizeSize(size));
        List<DocumentListVo> list = documentMapper.selectDocumentList(shId, StringUtils.trimToNull(keyword), status, userId);
        // 「当前环节」等展示字段一次性批量灌入，避免逐行 N+1
        processApplicationService.setProcessUser(shId, list);
        return pageResult(list);
    }

    @Override
    public DocumentDetailVo getDocumentDetail(Integer shId, Long userId, Long id) {
        DocumentDetailVo detail = loadReadableDetail(shId, userId, id);
        fillDetailExtras(detail);
        return detail;
    }

    @Override
    public DocumentInitVo getDocumentInit(Integer shId, Long userId, Long templateId, Long applyTemplateId) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        List<DocumentTemplateVo> templates = templateMapper.selectTemplateList(shId);
        DocumentInitVo vo = new DocumentInitVo();
        vo.setTemplates(templates);
        // 只有恰好 1 条时才给默认值：多模板的版式/号段不同，系统无法替用户决定
        vo.setDefaultTemplateId(templates.size() == 1 ? templates.get(0).getId() : null);
        Long effectiveTemplateId = templateId != null && templateId > 0 ? templateId : vo.getDefaultTemplateId();
        XhyOfficialDocumentTemplate template = null;
        if (effectiveTemplateId != null) {
            // 传了 templateId 就必须是本站可用模板，否则建议号会按别协会的号段算
            template = loadTemplate(shId, effectiveTemplateId);
            AssertUtils.error(template == null, "模板不存在");
        }
        vo.setSuggestDocNo(template == null ? null : buildSuggestDocNo(shId, template));
        vo.setApplyTemplateUsable(isApplyTemplateUsable(shId, applyTemplateId));
        return vo;
    }

    // ──────────────── 保存 / 提交 / 撤回 / 删除 ────────────────
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveDocument(Integer shId, Long userId, DocumentSaveDto dto) {
        AssertUtils.error(dto == null, "参数错误");
        AssertUtils.error(StringUtils.isBlank(dto.getTitle()), "标题不能为空");
        AssertUtils.error(StringUtils.length(dto.getTitle()) > MAX_TITLE_LENGTH, "公文标题不能超过200字");
        AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getSignOrg())) > MAX_SIGN_ORG_LENGTH, "落款机关不能超过100字");
        // 正文连草稿都要求有：没有正文的公文没有意义，也不该占用文号
        documentAttachmentSupport.assertContentUrl(shId, userId, dto.getContentUrl());
        String docNo = normalizeDocNo(dto.getDocNo());
        AssertUtils.error(docNo.length() > MAX_DOC_NO_LENGTH, "发文字号过长");
        AssertUtils.error(docNo.contains(DEL_TOMBSTONE_FLAG), "发文字号不能包含 #del");
        String attachmentUrls = documentAttachmentSupport.joinAttachmentUrls(shId, userId, dto.getAttachmentUrls());
        Long templateId = resolveTemplateIdForSave(shId, dto.getTemplateId());
        // 回填归一化后的文号：Controller 拿它回给前端刷新输入框，保证页面显示与库里一致
        // （用户可能输入全角字母/全角空格，入库值已被归一化，回原串会让页面对不上库）
        dto.setDocNo(docNo);
        try {
            if (dto.getId() == null || dto.getId() <= 0) {
                return insertDocument(shId, userId, dto, docNo, attachmentUrls, templateId);
            }
            updateEditableDocument(shId, userId, dto, docNo, attachmentUrls, templateId);
            return dto.getId();
        } catch (DataIntegrityViolationException e) {
            // 唯一键是文号的最后一道闸（没有计数器，不重号完全靠它），撞了让用户自己改号
            log.warn("公文文号重复 shId={} docNo={}", shId, docNo);
            throw new BizException("该发文字号已存在，请修改");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public Long submitDocument(Integer shId, Long userId, DocumentSubmitDto dto) {
        AssertUtils.error(dto == null || dto.getId() == null, "公文不存在");
        // ① 读行（草稿守卫在 SQL/代码里）
        XhyOfficialDocument document = loadDocumentRow(shId, userId, dto.getId());
        // ② 归属与状态
        AssertUtils.error(!Objects.equals(document.getApplyUser(), userId), "只能提交自己拟的公文");
        boolean firstSubmit = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT);
        boolean resubmit = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_ISSUING);
        AssertUtils.error(!firstSubmit && !resubmit, "公文状态已变更，请刷新后重试");
        if (resubmit) {
            ProcessUserBo processUserBo = getProcessUser(shId, document.getProcessId());
            // 「现在能重提」的正确判据是当前节点类型，不是 reSubmit（那是"已提交≥2次"的历史标记）
            AssertUtils.error(processUserBo == null || !"start".equals(processUserBo.getNodeType()), "当前流程不在开始节点，暂不能重新提交");
        }
        // ③ 模板（锁定读：与「删模板」串行，避免提交成功但模板已被删）
        AssertUtils.error(dto.getTemplateId() == null || dto.getTemplateId() <= 0, "请选择公文模板");
        XhyOfficialDocumentTemplate template = templateMapper.selectForUpdate(shId, dto.getTemplateId());
        AssertUtils.error(template == null, "模板不存在");
        if (resubmit) {
            // 文号已按原模板前缀生成且提交后锁号，换模板会导致文号与新前缀不匹配
            AssertUtils.error(document.getTemplateId() != null && document.getTemplateId() > 0 && !Objects.equals(document.getTemplateId(), template.getId()), "驳回重填不能更换模板，如需换请先撤回");
        }
        // ④ 申请入口/审核流程：仅首次支需要（重提沿用同一流程实例）
        XhyApplyTemplate applyTemplate = firstSubmit ? resolveApplyTemplate(shId, dto.getApplyTemplateId()) : null;
        // ⑤ 行级占位写（两支 SQL 不同，必须分开写）
        int rows = firstSubmit ? documentMapper.updateFirstSubmit(shId, document.getId(), userId, template.getId()) : documentMapper.updateResubmit(shId, document.getId(), userId, document.getProcessId(), template.getId());
        AssertUtils.error(rows == 0, "公文状态已变更，请刷新后重试");
        // ⑥ 起流程（首次） / 只推节点（重提）
        if (firstSubmit) {
            return startProcess(shId, userId, document.getId(), applyTemplate);
        }
        // 重提不新建流程、不新增 xhy_process 行，只用 audit 把流程推回下游
        processApplicationService.audit(new ProcessAuditDto(document.getProcessId(), userId, 1, "修改内容，重新提交"));
        return document.getProcessId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public void cancelDocument(Integer shId, Long userId, Long id) {
        XhyOfficialDocument document = loadDocumentRow(shId, userId, id);
        AssertUtils.error(!Objects.equals(document.getApplyUser(), userId), "只能撤回自己拟的公文");
        AssertUtils.error(!Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_ISSUING), "仅「签发中」可撤回");
        AssertUtils.error(document.getProcessId() == null || document.getProcessId() <= 0, "公文尚未提交，无法撤回");
        ProcessUserBo processUserBo = getProcessUser(shId, document.getProcessId());
        // canRevoke 只判「最后操作人是申请人且动作在开始节点」，不含查看者，所以必须与本人归属取交
        AssertUtils.error(processUserBo == null || !Boolean.TRUE.equals(processUserBo.getCanRevoke()), "流程已被他人处理，请刷新后重试");
        // 引擎 cancel() 只校验「流程处于审批中」，不校验申请人/租户，业务侧已在前半段校验
        processApplicationService.cancel(document.getProcessId());
        // 回调 onCancelled 与流程同事务，正常已把状态改回草稿；这里只兜底（回调未注册时的自愈）
        XhyOfficialDocument latest = documentMapper.selectByPrimaryKey(document.getId());
        if (latest != null && Objects.equals(latest.getStatus(), XhyOfficialDocument.STATUS_ISSUING)) {
            log.warn("公文撤回后状态未回写草稿，走业务侧兜底 docId={}", document.getId());
            documentMapper.updateCancelled(shId, document.getId(), userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public void removeDocument(Integer shId, Long userId, Long id) {
        XhyOfficialDocument document = loadDocumentRow(shId, userId, id);
        AssertUtils.error(!Objects.equals(document.getApplyUser(), userId), "只能删除自己拟的公文");
        AssertUtils.error(!Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT), "仅草稿可删除");
        // 改写墓碑值释放唯一键：uk_sh_docno 不含 deleted，不改写则删掉的号永久占位
        String tombstone = document.getDocNo() + DEL_TOMBSTONE_FLAG + document.getId();
        AssertUtils.error(tombstone.length() > 160, "发文字号过长，无法删除");
        int rows = documentMapper.updateDocNoTombstone(shId, document.getId(), userId, tombstone);
        AssertUtils.error(rows == 0, "公文状态已变更，请刷新后重试");
    }

    // ──────────────── 预览 / 下载 / 重新出件 ────────────────
    @Override
    public String getDocumentPreview(Integer shId, Long userId, DocumentPreviewDto dto) {
        AssertUtils.error(dto == null, "参数错误");
        XhyOfficialDocument document;
        XhyOfficialDocumentTemplate template;
        String content;
        boolean fromForm = StringUtils.isNotBlank(dto.getContent());
        if (dto.getId() != null && dto.getId() > 0) {
            DocumentDetailVo detail = loadReadableDetail(shId, userId, dto.getId());
            document = toDocumentEntity(detail);
            // 只传 id 时用文档已落定的模板；传了 templateId 时以入参为准（未保存也能换模板预览）
            Long templateId = dto.getTemplateId() != null && dto.getTemplateId() > 0 ? dto.getTemplateId() : detail.getTemplateId();
            AssertUtils.error(templateId == null || templateId <= 0, "请先选择公文模板");
            template = loadTemplate(shId, templateId);
            AssertUtils.error(template == null, "模板不存在");
            // 同传 id 与 content 时 content 优先（未保存也能预览）
            content = fromForm ? dto.getContent() : documentHtmlSupport.resolveContent(document.getContentUrl(), null);
        } else {
            AssertUtils.error(dto.getTemplateId() == null || dto.getTemplateId() <= 0, "请先选择公文模板");
            template = loadTemplate(shId, dto.getTemplateId());
            AssertUtils.error(template == null, "模板不存在");
            document = new XhyOfficialDocument();
            document.setShId(shId);
            content = documentHtmlSupport.resolveContent(null, dto.getContent());
        }
        applyPreviewFields(document, dto);
        return documentHtmlSupport.render(document, template, content);
    }

    @Override
    public Map<String, Object> getDocumentDownload(Integer shId, Long userId, Long id) {
        DocumentDetailVo detail = loadReadableDetail(shId, userId, id);
        Integer status = detail.getStatus();
        // 0草稿 / 1签发中 / 3已拒绝 都不是可下载的正式件
        AssertUtils.error(Objects.equals(status, XhyOfficialDocument.STATUS_DRAFT) || Objects.equals(status, XhyOfficialDocument.STATUS_ISSUING) || Objects.equals(status, XhyOfficialDocument.STATUS_REJECTED), "公文未签发，无法下载");
        // 4盖章中 / 5盖章失败：已进入用印流程，正式件还没定
        AssertUtils.error(Objects.equals(status, XhyOfficialDocument.STATUS_SEALING) || Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED), "该公文正在盖章或盖章失败，暂不能下载正式件");
        // 盖过章（seal_pdf_url 非空）给的才是正式件；模板没配章的给未盖章件
        String fileUrl = StringUtils.isNotBlank(detail.getSealPdfUrl()) ? detail.getSealPdfUrl() : detail.getPdfUrl();
        AssertUtils.error(StringUtils.isBlank(fileUrl), "尚未生成正式文件");
        Map<String, Object> result = new HashMap<>(4);
        result.put("pdfUrl", fileUrl);
        // 附件必须在这里自己解析：loadReadableDetail 只回填 processUserBo，
        // attachments 是 fillDetailExtras 才填的展示字段——直接取会是 null（下载接口就永远没有附件清单）
        result.put("attachments", documentAttachmentSupport.parseAttachments(detail.getAttachmentUrls()));
        return result;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String updateRegeneratePdf(Integer shId, Long userId, Long id, Long templateId) {
        DocumentDetailVo detail = loadReadableDetail(shId, userId, id);
        AssertUtils.error(!Objects.equals(detail.getStatus(), XhyOfficialDocument.STATUS_ISSUED), "仅已签发可重新生成");
        // 已盖章件不能被顶掉来源件（二期 R10）：有没有盖过章看 seal_pdf_url，不能看 status
        AssertUtils.error(StringUtils.isNotBlank(detail.getSealPdfUrl()), "已进入用印流程，不能重新生成 PDF");
        // 正式件已有 → 幂等返回，并忽略传入的 templateId（不覆盖已生成件）
        if (StringUtils.isNotBlank(detail.getPdfUrl())) {
            return detail.getPdfUrl();
        }
        Long effectiveTemplateId = detail.getTemplateId();
        if (templateId != null && templateId > 0) {
            AssertUtils.error(loadTemplate(shId, templateId) == null, "模板不存在");
            // 原模板悬空时允许重新指定并落定，否则已签发公文永远是死局
            updateTemplateId(shId, id, templateId);
            effectiveTemplateId = templateId;
        }
        AssertUtils.error(loadTemplate(shId, effectiveTemplateId) == null, "原模板已删除，请指定模板后重新生成");
        return documentPdfService.getOrCreatePdf(shId, id);
    }

    // ──────────────── 模板配置 ────────────────
    @Override
    public List<DocumentTemplateVo> getTemplateList(Integer shId) {
        List<DocumentTemplateVo> list = templateMapper.selectTemplateList(shId);
        fillSealName(shId, list);
        return list;
    }

    /**
     * 模板保存（新增/编辑共用）。
     * <p>
     * **刻意不加 {@code @Transactional}**：本方法只有一条 DB 写，却要在写之前调爱签校验印章是否存在
     * （外部 HTTP）。给它开事务就是"持锁等外部"（事务红线①），而单条写本身不需要事务。
     */
    @Override
    public Long saveTemplate(Integer shId, Long userId, DocumentTemplateSaveDto dto) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        AssertUtils.error(dto == null, "参数错误");
        AssertUtils.error(StringUtils.isBlank(dto.getName()), "模板名称不能为空");
        AssertUtils.error(StringUtils.length(dto.getName()) > MAX_TEMPLATE_NAME_LENGTH, "模板名称不能超过100字");
        AssertUtils.error(StringUtils.isBlank(dto.getHeadText()), "红头文字不能为空");
        AssertUtils.error(StringUtils.length(dto.getHeadText()) > MAX_HEAD_TEXT_LENGTH, "红头文字不能超过200字");
        AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getOrgName())) > MAX_SIGN_ORG_LENGTH, "落款机关不能超过100字");
        // 前缀为空会让多个模板共享同一号段，建议文号就失去意义，所以强制必填
        AssertUtils.error(StringUtils.isBlank(dto.getNoPrefix()), "文号前缀不能为空");
        AssertUtils.error(StringUtils.length(dto.getNoPrefix()) > MAX_NO_PREFIX_LENGTH, "文号前缀不能超过100字");
        // 前缀参与 LIKE '前缀%' 取建议号，含通配符会让号段串味，直接在入口拒掉
        AssertUtils.error(dto.getNoPrefix().contains("%") || dto.getNoPrefix().contains("_"), "文号前缀不能包含 % 或 _");
        AssertUtils.error(StringUtils.length(StringUtils.defaultString(dto.getNoSuffix())) > MAX_NO_SUFFIX_LENGTH, "文号后缀不能超过20字");
        int noLength = dto.getNoLength() == null ? DEFAULT_NO_LENGTH : dto.getNoLength();
        AssertUtils.error(noLength < MIN_NO_LENGTH || noLength > MAX_NO_LENGTH, "补零位数需在 1~6 之间");
        // 选填印章：传了必须属本协会且在爱签侧存在，否则存进去也是"盖章必失败"
        String asignSealId = StringUtils.trimToEmpty(dto.getAsignSealId());
        if (StringUtils.isNotBlank(asignSealId)) {
            AssertUtils.error(asignSealQuerySupport.getSealQuietly(shId, asignSealId) == null, "印章不存在，请刷新后重选");
        }
        XhyOfficialDocumentTemplate record = new XhyOfficialDocumentTemplate();
        record.setShId(shId);
        record.setName(dto.getName().trim());
        record.setHeadText(dto.getHeadText().trim());
        record.setOrgName(StringUtils.trimToEmpty(dto.getOrgName()));
        record.setNoPrefix(dto.getNoPrefix().trim());
        record.setNoSuffix(StringUtils.defaultIfBlank(dto.getNoSuffix(), "号"));
        record.setNoLength(noLength);
        // 用空串而不是 null：updateByPrimaryKeySelective 不更新 null，"取消选章"就清不掉
        record.setAsignSealId(asignSealId);
        record.setUpdateTime(new Date());
        if (dto.getId() == null || dto.getId() <= 0) {
            record.setCreateTime(new Date());
            record.setDeleted(false);
            templateMapper.insertSelective(record);
            return record.getId();
        }
        AssertUtils.error(loadTemplate(shId, dto.getId()) == null, "模板不存在");
        record.setId(dto.getId());
        templateMapper.updateByPrimaryKeySelective(record);
        return dto.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public void removeTemplate(Integer shId, Long userId, Long id) {
        documentPermissionSupport.assertSecretariatAdmin(shId, userId);
        // ① 锁定读模板行：普通查询是 MVCC 一致性读，挡不住并发删/并发提交
        XhyOfficialDocumentTemplate template = templateMapper.selectForUpdate(shId, id);
        AssertUtils.error(template == null, "模板不存在");
        // ② 数引用（含草稿：草稿也引用模板，预览要渲染）
        int usedCount = documentMapper.countByTemplateId(shId, id);
        AssertUtils.error(usedCount > 0, "该模板已被 " + usedCount + " 份公文使用，不能删除");
        // ③ 软删
        XhyOfficialDocumentTemplate update = new XhyOfficialDocumentTemplate();
        update.setId(id);
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        templateMapper.updateByPrimaryKeySelective(update);
    }

    // ──────────────── 我的申请记录 ────────────────
    @Override
    public Map<String, Object> getMyRecord(Integer shId, Long userId, Integer status, Integer page, Integer size) {
        PageHelper.startPage(normalizePage(page), normalizeSize(size));
        // 只查本人拟稿（含草稿），走 idx_sh_apply_user
        List<DocumentListVo> list = documentMapper.selectMyRecordList(shId, userId, status);
        processApplicationService.setProcessUser(shId, list);
        return pageResult(list);
    }

    // ──────────────── 流程回调侧 ────────────────
    @Override
    public XhyOfficialDocument getDocumentById(Long id) {
        return id == null ? null : documentMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApprovedFromProcess(Integer shId, Long id) {
        XhyOfficialDocument document = getDocumentById(id);
        if (document == null || Boolean.TRUE.equals(document.getDeleted())) {
            log.warn("公文流程通过回调找不到公文 shId={} docId={}", shId, id);
            return;
        }
        XhyOfficialDocumentTemplate template = loadTemplate(document.getShId(), document.getTemplateId());
        boolean sealConfigured = template != null && StringUtils.isNotBlank(template.getAsignSealId());
        Date now = new Date();
        XhyOfficialDocument update = new XhyOfficialDocument();
        // 模板配了章 → 盖章中(4)，盖完再回 2；没配章直接已签发(2)，不占位、不算失败
        update.setStatus(sealConfigured ? XhyOfficialDocument.STATUS_SEALING : XhyOfficialDocument.STATUS_ISSUED);
        update.setIssueTime(now);
        // 成文日期为空则回填签发日期
        if (document.getSignDate() == null) {
            update.setSignDate(now);
        }
        updateDaoById(update, document.getId(), document.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRejectedFromProcess(Integer shId, Long id) {
        XhyOfficialDocument document = getDocumentById(id);
        if (document == null || Boolean.TRUE.equals(document.getDeleted())) {
            log.warn("公文流程拒绝回调找不到公文 shId={} docId={}", shId, id);
            return;
        }
        XhyOfficialDocument update = new XhyOfficialDocument();
        update.setStatus(XhyOfficialDocument.STATUS_REJECTED);
        update.setUpdateTime(new Date());
        updateDaoById(update, document.getId(), document.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCancelledFromProcess(Long id) {
        // onCancelled 只带 subjectId、没有 shId，所以按主键定位后再用行上的 shId 兜圈
        XhyOfficialDocument document = getDocumentById(id);
        if (document == null || Boolean.TRUE.equals(document.getDeleted())) {
            log.warn("公文撤回回调找不到公文 docId={}", id);
            return;
        }
        documentMapper.updateCancelled(document.getShId(), document.getId(), document.getApplyUser());
    }

    // ──────────────── 内部：读取 ────────────────
    /**
     * 取详情并做可见性校验（管理员 ∪ 拟稿人 ∪ 当前待办处理人）。
     * 草稿的"仅本人"已在 SQL 里挡掉；取不到行与无权访问统一报「公文不存在」。
     */
    private DocumentDetailVo loadReadableDetail(Integer shId, Long userId, Long id) {
        AssertUtils.error(id == null, "公文不存在");
        DocumentDetailVo detail = documentMapper.selectDocumentDetail(shId, id, userId);
        AssertUtils.error(detail == null, "公文不存在");
        ProcessUserBo processUserBo = getProcessUser(shId, detail.getProcessId());
        detail.setProcessUserBo(processUserBo);
        documentPermissionSupport.assertDocumentReadable(shId, userId, detail.getApplyUser(), processUserBo);
        return detail;
    }

    /**
     * 取公文行（草稿守卫 + 租户 + 软删），供写操作做前置校验
     */
    private XhyOfficialDocument loadDocumentRow(Integer shId, Long userId, Long id) {
        AssertUtils.error(id == null, "公文不存在");
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhyOfficialDocument document = documentMapper.selectOneByExample(example);
        // 别人的草稿对任何人（含管理员）都当作不存在
        boolean draftOfOthers = document != null && Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT) && !Objects.equals(document.getApplyUser(), userId);
        AssertUtils.error(document == null || draftOfOthers, "公文不存在");
        return document;
    }

    /**
     * 取当前环节（processId=0 的草稿/已撤回返回 null，调用方必须空判）
     */
    private ProcessUserBo getProcessUser(Integer shId, Long processId) {
        if (processId == null || processId <= 0) {
            return null;
        }
        return processApplicationService.getCurOperateUserInfo(shId, processId);
    }

    private XhyOfficialDocumentTemplate loadTemplate(Integer shId, Long templateId) {
        if (templateId == null || templateId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyOfficialDocumentTemplate.class);
        example.and().andEqualTo("id", templateId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return templateMapper.selectOneByExample(example);
    }

    /**
     * 详情补充展示字段：正文、附件、预览 HTML、二期用印信息
     */
    private void fillDetailExtras(DocumentDetailVo detail) {
        // 正文回显：读 COS 失败不抛（编辑器还能显示空，用户可重传）
        String content = StringUtils.isBlank(detail.getContentUrl()) ? "" : documentHtmlSupport.resolveContent(detail.getContentUrl(), null);
        detail.setContent(content);
        detail.setAttachments(documentAttachmentSupport.parseAttachments(detail.getAttachmentUrls()));
        XhyOfficialDocumentTemplate template = loadTemplate(detail.getShId(), detail.getTemplateId());
        boolean sealConfigured = template != null && StringUtils.isNotBlank(template.getAsignSealId());
        detail.setSealConfigured(sealConfigured);
        if (sealConfigured) {
            // 印章名称实时查爱签，查失败留空不报错（不能因为取不到章名就整页失败）
            detail.setSealName(asignSealQuerySupport.getSealNameQuietly(detail.getShId(), template.getAsignSealId()));
        }
        Integer status = detail.getStatus();
        // 后端给布尔值，前端不自己拼口径：能否发起/重新盖章只认这两个字段。
        // 可盖章状态只有 status∈{2,5}：2=已签发（未盖过章时「发起」、盖过章时「重新盖」），5=上次失败可重试
        detail.setCanSealSubmit(sealConfigured && Objects.equals(status, XhyOfficialDocument.STATUS_ISSUED) && StringUtils.isBlank(detail.getSealPdfUrl()));
        detail.setCanSealRetry(sealConfigured && (Objects.equals(status, XhyOfficialDocument.STATUS_SEAL_FAILED) || (Objects.equals(status, XhyOfficialDocument.STATUS_ISSUED) && StringUtils.isNotBlank(detail.getSealPdfUrl()))));
        // 预览 HTML：模板未选/已删时返回 null 而不是报错，前端显示「未选择模板，无法预览」
        if (template != null && StringUtils.isNotBlank(content)) {
            detail.setPreviewHtml(documentHtmlSupport.render(toDocumentEntity(detail), template, content));
        } else {
            detail.setPreviewHtml(null);
        }
    }

    /**
     * 详情 VO 转实体视图（渲染只认实体字段，避免两个类各写一套取值）
     */
    private XhyOfficialDocument toDocumentEntity(DocumentDetailVo detail) {
        XhyOfficialDocument document = new XhyOfficialDocument();
        document.setId(detail.getId());
        document.setShId(detail.getShId());
        document.setTemplateId(detail.getTemplateId());
        document.setDocNo(detail.getDocNo());
        document.setTitle(detail.getTitle());
        document.setContentUrl(detail.getContentUrl());
        document.setSignOrg(detail.getSignOrg());
        document.setSignDate(detail.getSignDate());
        document.setStatus(detail.getStatus());
        return document;
    }

    // ──────────────── 内部：写 ────────────────
    private Long insertDocument(Integer shId, Long userId, DocumentSaveDto dto, String docNo, String attachmentUrls, Long templateId) {
        XhyOfficialDocument record = new XhyOfficialDocument();
        record.setShId(shId);
        record.setApplyUser(userId);
        record.setStatus(XhyOfficialDocument.STATUS_DRAFT);
        record.setProcessId(0L);
        record.setDocNo(docNo);
        record.setTitle(dto.getTitle().trim());
        record.setContentUrl(dto.getContentUrl().trim());
        record.setSignOrg(StringUtils.trimToEmpty(dto.getSignOrg()));
        record.setSignDate(dto.getSignDate());
        record.setTemplateId(templateId == null ? 0L : templateId);
        record.setAttachmentUrls(attachmentUrls == null ? "" : attachmentUrls);
        record.setPdfUrl("");
        record.setSealPdfUrl("");
        record.setAsignContractNo("");
        record.setSealFailReason("");
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        record.setDeleted(false);
        documentMapper.insertSelective(record);
        return record.getId();
    }

    /**
     * 编辑发文（草稿改稿 / 驳回重填改稿共用）。
     * <p>
     * 两支的差别只有一处：**草稿可以改发文字号**（口径 3：草稿阶段整条可人工编辑、提交后锁定），
     * 驳回重填时文号已随流程提交锁定，改了会与已发号段冲突，所以必须拦。
     */
    private void updateEditableDocument(Integer shId, Long userId, DocumentSaveDto dto, String docNo, String attachmentUrls, Long templateId) {
        XhyOfficialDocument document = loadDocumentRow(shId, userId, dto.getId());
        AssertUtils.error(!Objects.equals(document.getApplyUser(), userId), "只能编辑自己拟的公文");
        boolean draft = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_DRAFT);
        boolean resubmit = Objects.equals(document.getStatus(), XhyOfficialDocument.STATUS_ISSUING);
        AssertUtils.error(!draft && !resubmit, "公文状态已变更，请刷新后重试");
        if (resubmit) {
            ProcessUserBo processUserBo = getProcessUser(shId, document.getProcessId());
            // 与「重新提交」同一判据：当前节点是 start 才轮到拟稿人改稿
            AssertUtils.error(processUserBo == null || !"start".equals(processUserBo.getNodeType()), "当前流程不在开始节点，暂不能修改");
            AssertUtils.error(!Objects.equals(document.getDocNo(), docNo), "发文字号提交后不可修改");
        }
        XhyOfficialDocument update = new XhyOfficialDocument();
        update.setTitle(dto.getTitle().trim());
        update.setContentUrl(dto.getContentUrl().trim());
        update.setSignOrg(StringUtils.trimToEmpty(dto.getSignOrg()));
        update.setSignDate(dto.getSignDate());
        update.setAttachmentUrls(attachmentUrls == null ? "" : attachmentUrls);
        if (draft) {
            // 只有草稿才写文号；驳回重填已在上面拦掉不一致的情况，这里不再改
            update.setDocNo(docNo);
        }
        if (templateId != null) {
            update.setTemplateId(templateId);
        }
        update.setUpdateTime(new Date());
        // 守卫带上读到的 status：并发提交把状态改了这里就 0 行，不会覆盖别人的提交
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", document.getId()).andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("status", document.getStatus());
        int rows = documentMapper.updateByExampleSelective(update, example);
        AssertUtils.error(rows == 0, "公文状态已变更，请刷新后重试");
    }

    /**
     * 按 id + shId + 未删 更新（所有回写都带租户，防跨协会误改）
     */
    private void updateDaoById(XhyOfficialDocument update, Long id, Integer shId) {
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        documentMapper.updateByExampleSelective(update, example);
    }

    /**
     * 接口 13 重新指定模板：落定后再出件，避免每次重新生成都要再传一次
     */
    private void updateTemplateId(Integer shId, Long id, Long templateId) {
        XhyOfficialDocument update = new XhyOfficialDocument();
        update.setTemplateId(templateId);
        update.setUpdateTime(new Date());
        updateDaoById(update, id, shId);
    }

    // ──────────────── 内部：提交链路 ────────────────
    /**
     * 首次提交：起流程 + 回填 processId，三步同一事务。
     * <p>
     * 回填守卫只能用 {@code process_id=0}：极简流程（START→END）在 start() 返回前就走完审批
     * （status 已被回调改成 2），用 status=1 会 0 行、processId 永久为 0。
     */
    private Long startProcess(Integer shId, Long userId, Long docId, XhyApplyTemplate applyTemplate) {
        XhyProcess process = processApplicationService.start(StartProcessRequest.builder().shId(shId).subjectId(docId).processType(ProcessTypeEnum.DOCUMENT_APPLY.getType()).processTemplateId(applyTemplate.getProcessTemplateId()).applyUserId(userId).build());
        AssertUtils.error(process == null || process.getId() == null, "公文流程发起失败，请稍后重试");
        int rows = documentMapper.updateProcessId(shId, docId, process.getId());
        // 0 行理论上不该发生；发生了说明并发状态异常，抛错回滚整笔，不留"流程起了但公文没关联"的半截
        AssertUtils.error(rows == 0, "公文流程发起失败，请刷新后重试");
        return process.getId();
    }

    /**
     * 确定申请入口 → 取 process_template_id。
     * <p>
     * 主路径用首页卡片带来的 applyTemplateId（只在页面 query 里传递、不落库）；
     * 兜底按 process_type=16 反查：0 条/多条都报错，不"随便取一条"（流程走错是事故，事后极难排查）。
     */
    private XhyApplyTemplate resolveApplyTemplate(Integer shId, Long applyTemplateId) {
        if (applyTemplateId != null && applyTemplateId > 0) {
            XhyApplyTemplate template = applyTemplateService.getById(applyTemplateId);
            AssertUtils.error(template == null, "申请入口已停用或审核流程未配置");
            AssertUtils.error(!Objects.equals(template.getShId(), shId), "申请入口已停用或审核流程未配置");
            AssertUtils.error(!Boolean.TRUE.equals(template.getOnline()), "申请入口已停用或审核流程未配置");
            AssertUtils.error(!Objects.equals(template.getProcessType(), ProcessTypeEnum.DOCUMENT_APPLY.getType()), "申请入口已停用或审核流程未配置");
            AssertUtils.error(template.getProcessTemplateId() == null || template.getProcessTemplateId() <= 0, "申请入口已停用或审核流程未配置");
            return template;
        }
        List<XhyApplyTemplate> candidates = listUsableApplyTemplates(shId);
        AssertUtils.error(candidates.isEmpty(), "未配置『公文发文』申请入口，请先在『流程管理-申请中心』配置并指定审核流程");
        AssertUtils.error(candidates.size() > 1, "检测到 " + candidates.size() + " 条『公文发文』申请入口，无法确定使用哪个审核流程；请只保留一条（其余停用）后重试");
        return candidates.get(0);
    }

    /**
     * 入口可用性：接口 3 用来给前端提示；与提交的兜底口径保持一致
     */
    private boolean isApplyTemplateUsable(Integer shId, Long applyTemplateId) {
        if (applyTemplateId != null && applyTemplateId > 0) {
            XhyApplyTemplate template = applyTemplateService.getById(applyTemplateId);
            return template != null && Objects.equals(template.getShId(), shId) && Boolean.TRUE.equals(template.getOnline()) && Objects.equals(template.getProcessType(), ProcessTypeEnum.DOCUMENT_APPLY.getType()) && template.getProcessTemplateId() != null && template.getProcessTemplateId() > 0;
        }
        return listUsableApplyTemplates(shId).size() == 1;
    }

    /**
     * 本协会可用（在线 + 绑定了审核流程）的公文申请入口
     */
    private List<XhyApplyTemplate> listUsableApplyTemplates(Integer shId) {
        List<XhyApplyTemplate> all = applyTemplateService.getList(shId);
        List<XhyApplyTemplate> result = new ArrayList<>();
        if (all == null) {
            return result;
        }
        for (XhyApplyTemplate template : all) {
            if (template == null || !Objects.equals(template.getProcessType(), ProcessTypeEnum.DOCUMENT_APPLY.getType()) || !Boolean.TRUE.equals(template.getOnline()) || template.getProcessTemplateId() == null || template.getProcessTemplateId() <= 0) {
                continue;
            }
            result.add(template);
        }
        return result;
    }

    // ──────────────── 内部：文号 ────────────────
    /**
     * 建议文号：按所选模板的号段（前缀）取最近一条 +1。
     * 只预填、不落库、不占号；无历史时从 1 开始（每个协会第一份必踩）。
     */
    private String buildSuggestDocNo(Integer shId, XhyOfficialDocumentTemplate template) {
        String prefix = StringUtils.trimToEmpty(template.getNoPrefix());
        // 没有前缀就分不出号段，不猜
        if (StringUtils.isBlank(prefix)) {
            return null;
        }
        String suffix = StringUtils.defaultString(template.getNoSuffix());
        String lastDocNo = documentMapper.selectLastDocNo(shId, prefix);
        int nextSeq = 1;
        if (StringUtils.isNotBlank(lastDocNo)) {
            // 只在「去掉前缀、去掉后缀」后的序号段里找数字：前缀自己常以数字结尾（如「鄂P001」），
            // 直接在整串上取最后一个连续数字串会把前缀数字一起算进序号，
            // 生成结果就会越滚越长（00001 → 100002 → 1100003，bug 8310）
            // 前缀按「忽略大小写」截：selectLastDocNo 用 LIKE 查，库默认排序规则是 ci（大小写不敏感），
            // 而用户手改过的文号前缀可能只有大小写不同（鄂p001），字面截不掉就会退回整串解析、重踩上面的坑
            String seqSegment = lastDocNo.regionMatches(true, 0, prefix, 0, prefix.length()) ? lastDocNo.substring(prefix.length()) : lastDocNo;
            if (StringUtils.isNotBlank(suffix) && seqSegment.endsWith(suffix)) {
                seqSegment = seqSegment.substring(0, seqSegment.length() - suffix.length());
            }
            Matcher matcher = LAST_DIGITS.matcher(seqSegment);
            if (matcher.find()) {
                try {
                    nextSeq = Integer.parseInt(matcher.group(1)) + 1;
                } catch (NumberFormatException e) {
                    // 序号超过 int 范围属异常数据，回退 1 而不是报错（用户可手改）
                    nextSeq = 1;
                }
            }
        }
        int noLength = template.getNoLength() == null ? DEFAULT_NO_LENGTH : template.getNoLength();
        return prefix + String.format("%0" + noLength + "d", nextSeq) + suffix;
    }

    /**
     * 文号归一化：trim（含全角空格）+ 全角字母数字转半角，否则唯一键拦不住"看起来一样"的号
     */
    private String normalizeDocNo(String docNo) {
        String value = StringUtils.defaultString(docNo);
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == SPACE_FULL_WIDTH) {
                continue;
            }
            // 全角 ! ~ 区间整体左移 0xFEE0 即对应半角字符
            if (c >= FULL_WIDTH_START && c <= FULL_WIDTH_END) {
                sb.append((char) (c - 65248));
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    /**
     * 保存时的模板校验：选填，传了必须属本协会且未删
     */
    private Long resolveTemplateIdForSave(Integer shId, Long templateId) {
        if (templateId == null || templateId <= 0) {
            return null;
        }
        AssertUtils.error(loadTemplate(shId, templateId) == null, "模板不存在");
        return templateId;
    }

    // ──────────────── 内部：其它 ────────────────
    /**
     * 模板列表补印章名称：有印章的才查，且只查一次爱签
     */
    private void fillSealName(Integer shId, List<DocumentTemplateVo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<String> sealIds = new HashSet<>();
        for (DocumentTemplateVo vo : list) {
            if (StringUtils.isNotBlank(vo.getAsignSealId())) {
                sealIds.add(vo.getAsignSealId());
            }
        }
        if (sealIds.isEmpty()) {
            return;
        }
        Map<String, String> nameMap = new HashMap<>(Math.max(4, sealIds.size()));
        try {
            for (AsignSealVo seal : asignSealQuerySupport.getSealListOrThrow(shId)) {
                nameMap.put(seal.getAsignSealId(), seal.getSealName());
            }
        } catch (Exception e) {
            // 配置页的印章名称属展示信息，爱签不可用不应让模板列表打不开
            log.warn("查询爱签印章用于模板列表失败 shId={}", shId, e);
            return;
        }
        for (DocumentTemplateVo vo : list) {
            if (StringUtils.isNotBlank(vo.getAsignSealId())) {
                vo.setSealName(nameMap.get(vo.getAsignSealId()));
            }
        }
    }

    /**
     * 预览入参覆盖：字段没传就用公文上的值（未保存也能预览）
     */
    private void applyPreviewFields(XhyOfficialDocument document, DocumentPreviewDto dto) {
        if (StringUtils.isNotBlank(dto.getDocNo())) {
            document.setDocNo(dto.getDocNo());
        }
        if (StringUtils.isNotBlank(dto.getTitle())) {
            document.setTitle(dto.getTitle());
        }
        if (StringUtils.isNotBlank(dto.getSignOrg())) {
            document.setSignOrg(dto.getSignOrg());
        }
        if (dto.getSignDate() != null) {
            document.setSignDate(dto.getSignDate());
        }
    }

    private Map<String, Object> pageResult(List<? extends ProcessUserInfoBo> list) {
        Map<String, Object> result = new HashMap<>(4);
        result.put("list", list);
        result.put("total", (int) PageInfo.of(list).getTotal());
        return result;
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
