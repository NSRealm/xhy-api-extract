package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareCompanySummaryDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.entity.bo.XhyProjectDeclareCompanySummaryBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateNodeBo;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CompanySummaryExportDto;
import com.declare.entity.dto.CompanySummaryQueryDto;
import com.declare.entity.po.XhyProjectDeclareCompanySummary;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.vo.CompanySummaryConfigVo;
import com.declare.entity.vo.CompanySummaryDownloadVo;
import com.declare.entity.vo.CompanySummaryPageVo;
import com.declare.entity.vo.CompanySummaryRowVo;
import com.declare.entity.vo.CompanySummaryStatVo;
import com.declare.entity.vo.CompanySummaryTemplateVo;
import com.declare.enums.DeclareDocTemplateTypeEnum;
import com.declare.service.DeclareCompanySummaryService;
import com.declare.service.ExportTaskService;
import com.declare.service.ProjectDeclarationDocTemplateService;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.FormClient;
import com.shy.common.client.FormDocClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.dto.BigIdsDto;
import com.shy.common.dto.FormDocExportDto;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.Base64FileUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.SequenceUtils;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 项目申报单位审核汇总表：模版配置、看板、下载、提交
 *
 * @since 2026-11-25
 */
@Service
public class DeclareCompanySummaryServiceImpl implements DeclareCompanySummaryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DeclareCompanySummaryServiceImpl.class);
    /**
     * 汇总表模版占位符：{{字段ID}}（表头变量/行循环锚点）；明细行字段用 [字段ID]（poi-tl 行循环语法）
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([?/]?)(\\d+)}}");
    /**
     * 明细行里的字段占位符：poi-tl LoopRowTableRenderPolicy 认的方括号语法
     */
    private static final Pattern LOOP_FIELD_PATTERN = Pattern.compile("\\[(\\d+)]");
    /**
     * 汇总表导出格式固定 word（要打印盖章，不能出 PDF）
     */
    private static final int EXPORT_TYPE_WORD = 0;
    /**
     * 盖章件允许的后缀：扫描件（PDF/图片）或盖章后的 Word
     */
    private static final Set<String> SUBMIT_FILE_EXTS = new HashSet<>(Arrays.asList(".pdf", ".jpg", ".jpeg", ".png", ".doc", ".docx"));
    /**
     * 序号伪字段 id：poi-tl 行循环取不到 1 基序号，这里由后端注入一行一个序号，模版里写 [1]
     */
    private static final long SEQ_FIELD_ID = 1L;
    /**
     * 汇总表模版不区分申报类型，统一挂默认类型
     */
    private static final long DEFAULT_PROJECT_TYPE_ID = 0L;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Resource
    private XhyProjectDeclareRecordDao projectDeclareRecordDao;
    @Resource
    private XhyProjectDeclareCompanySummaryDao companySummaryDao;
    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private ProjectDeclarationDocTemplateService docTemplateService;
    @Resource
    private ApiClient apiClient;
    @Resource
    private ProcessClient processClient;
    @Resource
    private FormClient formClient;
    @Resource
    private FormDocClient formDocClient;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public CompanySummaryPageVo page(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, Integer status, Integer page, Integer size) {
        AssertUtils.error(shId == null || declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        // 节点必须属于本申报主题流程里的单位审核节点，避免拿别的主题的节点查数据
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        validateNodeOfDeclaration(shId, declaration, nodeId);
        // 前端按单位名搜索但没搜到任何单位时传了空集合：直接给空页，避免退化成全量
        if (companyIds != null && companyIds.isEmpty()) {
            return emptyPage(shId, nodeId);
        }
        CompanySummaryQueryDto query = new CompanySummaryQueryDto();
        query.setShId(shId);
        query.setDeclarationId(declarationId);
        query.setNodeId(nodeId);
        query.setCompanyIds(companyIds);
        query.setStatus(status);
        query.setPage(page == null || page < 1 ? 1 : page);
        query.setSize(size == null || size < 1 || size > 200 ? 10 : size);
        CompanySummaryPageVo result = new CompanySummaryPageVo();
        XhyPage<CompanySummaryRowVo> rowPage = projectDeclareRecordDao.selectCompanySummaryPage(new XhyPage<>(query.getPage(), query.getSize()), query);
        List<CompanySummaryRowVo> rows = rowPage == null || CollUtil.isEmpty(rowPage.getRecords()) ? new ArrayList<>() : new ArrayList<>(rowPage.getRecords());
        // 单位名称统一批量补：看板 SQL 不 join 单位表，避免跨服务跨库关联
        List<Long> pageCompanyIds = rows.stream().map(CompanySummaryRowVo::getCompanyId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> companyNameMap = getCompanyNameMap(shId, pageCompanyIds);
        rows.forEach(row -> {
            row.setCompanyName(companyNameMap.getOrDefault(row.getCompanyId(), ""));
            row.setSubmitted(Boolean.TRUE.equals(row.getSubmitted()));
        });
        result.setList(rows);
        result.setTotal(rowPage == null ? 0L : rowPage.getTotal());
        result.setStat(buildStat(shId, declarationId, nodeId));
        return result;
    }

    @Override
    public CompanySummaryTemplateVo getTemplate(Integer shId, Long declarationId, Long nodeId) {
        AssertUtils.error(declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        validateNodeOfDeclaration(shId, declaration, nodeId);
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getByNodeId(nodeId, null);
        if (templateBo == null || StrUtil.isBlank(templateBo.getDocUrl())) {
            return null;
        }
        CompanySummaryTemplateVo vo = new CompanySummaryTemplateVo();
        vo.setTemplateId(templateBo.getId());
        vo.setDocName(templateBo.getDocName());
        vo.setDocUrl(templateBo.getDocUrl());
        vo.setExportType(templateBo.getExportType());
        vo.setUpdateTime(templateBo.getUpdateTime());
        return vo;
    }

    @Override
    public Long saveTemplate(Integer shId, Long declarationId, Long nodeId, String docName, String docUrl) {
        AssertUtils.error(declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        AssertUtils.error(StrUtil.isBlank(docUrl), "请先上传汇总表模版文件");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        validateNodeOfDeclaration(shId, declaration, nodeId);
        // 文件解析、表单字段/页查询都在事务外做完，事务里只落模版三张表（AGENTS ①②）
        // 字段校验用「申报主题自己的 shId」：登录账号所属租户与主题租户不一致时（跨分会/超管），
        // 用登录态 shId 查表单字段会查不到，导致把合法字段判成"系统不认识"。
        validateTemplateFile(declaration.getShId() == null ? shId : declaration.getShId(), declaration.getFormId(), docUrl);
        final String templateName = StrUtil.isBlank(docName) ? "单位审核汇总表模版" : docName.trim();
        Long[] templateIdHolder = new Long[1];
        transactionTemplate.executeWithoutResult(status -> templateIdHolder[0] = saveTemplateInTransaction(shId, declarationId, nodeId, templateName, docUrl));
        return templateIdHolder[0];
    }

    @Override
    public void deleteTemplate(Integer shId, Long declarationId, Long nodeId) {
        AssertUtils.error(declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        validateNodeOfDeclaration(shId, declaration, nodeId);
        XhyProjectDeclarationDocTemplateBo exist = docTemplateService.getByNodeId(nodeId, null);
        transactionTemplate.executeWithoutResult(status -> {
            docTemplateService.removeNodeTemplateRelation(nodeId);
            if (exist != null) {
                docTemplateService.removeById(exist.getId());
            }
        });
    }

    @Override
    public List<CompanySummaryConfigVo> config(Integer shId, Long declarationId, Long companyId) {
        if (shId == null || declarationId == null || companyId == null) {
            return new ArrayList<>();
        }
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(declarationId);
        if (declaration == null || declaration.getProcessTemplateId() == null) {
            return new ArrayList<>();
        }
        // 该申报主题流程里的单位审核节点；没配模版的节点不给 MMS 入口
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, declaration.getProcessTemplateId(), Collections.singletonList(ProcessNodeTypeEnum.COMPANY_AUDIT.getCode()));
        if (CollUtil.isEmpty(nodes)) {
            return new ArrayList<>();
        }
        List<Long> nodeIds = nodes.stream().map(ProcessNodeBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhyProjectDeclarationDocTemplateBo> templateMap = docTemplateService.getByNodeIds(nodeIds);
        List<XhyProjectDeclareCompanySummaryBo> submits = companySummaryDao.findByNodesAndCompany(shId, declarationId, nodeIds, companyId);
        Map<Long, XhyProjectDeclareCompanySummaryBo> submitMap = submits.stream().collect(Collectors.toMap(XhyProjectDeclareCompanySummary::getNodeId, e -> e, (a, b) -> a));
        List<CompanySummaryConfigVo> result = new ArrayList<>();
        for (ProcessNodeBo node : nodes) {
            XhyProjectDeclarationDocTemplateBo templateBo = templateMap.get(node.getId());
            if (templateBo == null || StrUtil.isBlank(templateBo.getDocUrl())) {
                continue;
            }
            CompanySummaryConfigVo vo = new CompanySummaryConfigVo();
            vo.setNodeId(node.getId());
            vo.setNodeName(node.getName());
            vo.setHasTemplate(true);
            XhyProjectDeclareCompanySummaryBo submit = submitMap.get(node.getId());
            if (submit != null && StrUtil.isNotBlank(submit.getFileUrl())) {
                vo.setSubmitted(true);
                vo.setFileName(submit.getFileName());
                vo.setFileUrl(submit.getFileUrl());
                vo.setSubmitTime(submit.getSubmitTime());
            } else {
                vo.setSubmitted(false);
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public CompanySummaryDownloadVo downloadWord(Integer shId, Long declarationId, Long nodeId, Long companyId, Integer reviewStatus, Integer auditedStatus) {
        AssertUtils.error(declarationId == null || nodeId == null || companyId == null, "参数错误：未指定申报主题、审核环节或审核单位");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        ProcessNodeBo node = validateNodeOfDeclaration(shId, declaration, nodeId);
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getByNodeId(nodeId, null);
        AssertUtils.error(templateBo == null || StrUtil.isBlank(templateBo.getDocUrl()), "该审核环节未配置汇总表模版");
        String companyName = getCompanyNameMap(shId, Collections.singletonList(companyId)).getOrDefault(companyId, "");
        List<XhyProjectDeclareRecordBo> records = listCompanyAuditRecords(shId, declarationId, companyId, reviewStatus, auditedStatus);
        FormDocExportDto exportDto = 
        // 汇总表要打印盖章，固定导出 Word
        FormDocExportDto.builder().shId(shId).formId(declaration.getFormId()).formPages(buildSummaryPages(shId, declaration.getFormId(), records)).docTemplate(templateBo.getDocUrl()).exportType(EXPORT_TYPE_WORD).finishCompany(companyName).declare(declaration.getTitle()).build();
        String fileUrl = formDocClient.getApplyDocByForm(exportDto);
        AssertUtils.error(StrUtil.isBlank(fileUrl), "汇总表生成失败，请联系秘书处检查模版");
        return new CompanySummaryDownloadVo(fileUrl, CommonUtil.disposeFileName(StrUtil.format("{}-{}-{}-汇总表", declaration.getTitle(), node.getName(), companyName)));
    }

    @Override
    public void submit(Integer shId, Long declarationId, Long nodeId, Long companyId, String fileName, String fileUrl, Long userId, String userName) {
        AssertUtils.error(declarationId == null || nodeId == null || companyId == null, "参数错误：未指定申报主题、审核环节或审核单位");
        AssertUtils.error(StrUtil.isBlank(fileUrl), "请先上传盖章后的汇总表扫描件");
        // 只收扫描件或盖章后的 Word，避免把任意文件当盖章件存下来
        String submitExt = resolveFileExt(fileUrl).toLowerCase();
        AssertUtils.error(!SUBMIT_FILE_EXTS.contains(submitExt), "只支持 PDF、JPG、JPEG、PNG 或 Word 文档");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        validateNodeOfDeclaration(shId, declaration, nodeId);
        // 单位名要调 Feign，放事务外；事务里只做一次 upsert（AGENTS ①②）
        String companyName = getCompanyNameMap(shId, Collections.singletonList(companyId)).getOrDefault(companyId, "");
        transactionTemplate.executeWithoutResult(status -> saveSubmit(shId, declarationId, nodeId, companyId, companyName, fileName, fileUrl, userId, userName));
    }

    @Override
    public boolean submitExportTask(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, XhyPrincipal principal) {
        AssertUtils.error(declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        ProcessNodeBo node = validateNodeOfDeclaration(shId, declaration, nodeId);
        String exportTitle = StrUtil.format("{}-{}-汇总表", declaration.getTitle(), node.getName());
        CompanySummaryExportDto reqDto = new CompanySummaryExportDto();
        reqDto.setShId(shId);
        reqDto.setDeclarationId(declarationId);
        reqDto.setNodeId(nodeId);
        reqDto.setCompanyIds(companyIds);
        reqDto.setExportTitle(exportTitle);
        // 打包下载：任务先进「处理中」，等 COS 压缩回调回来才算完成
        reqDto.setNeedAttachments(Boolean.TRUE);
        exportTaskService.addExportTask(shId, TaskTypeEnum.DECLARE_COMPANY_SUMMARY_EXPORT, exportTitle, JsonUtils.objectToJson(reqDto), principal);
        return true;
    }

    @Override
    public String exportSummaryZip(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds, Long taskId) {
        AssertUtils.error(declarationId == null || nodeId == null, "参数错误：未指定申报主题或审核环节");
        XhyProjectDeclarationBo declaration = loadDeclaration(shId, declarationId);
        ProcessNodeBo node = validateNodeOfDeclaration(shId, declaration, nodeId);
        Map<String, String> attachments = buildAttachments(shId, declarationId, nodeId, companyIds);
        AssertUtils.error(CollUtil.isEmpty(attachments), "当前筛选下没有已提交的汇总表");
        String title = StrUtil.format("{}-{}-汇总表", declaration.getTitle(), node.getName());
        // 交给 COS 异步压缩，回调（/admin/exportFile/callback）按 taskId 更新导出任务结果
        return cosClientUtils.compressZipInCos(shId, title, attachments, taskId);
    }

    /**
     * 组装打包清单：zip 内文件名与看板列表上的「汇总表」名称一致；重名时追加提交记录 id
     */
    private Map<String, String> buildAttachments(Integer shId, Long declarationId, Long nodeId, List<Long> companyIds) {
        List<XhyProjectDeclareCompanySummaryBo> submits = companySummaryDao.findByNodeAndCompanies(shId, declarationId, nodeId, companyIds);
        submits = submits.stream().filter(e -> StrUtil.isNotBlank(e.getFileUrl())).collect(Collectors.toList());
        if (CollUtil.isEmpty(submits)) {
            return new LinkedHashMap<>();
        }
        Map<Long, String> companyNameMap = getCompanyNameMap(shId, submits.stream().map(XhyProjectDeclareCompanySummary::getCompanyId).filter(Objects::nonNull).distinct().collect(Collectors.toList()));
        Map<String, String> attachments = new LinkedHashMap<>();
        Set<String> usedNames = new HashSet<>();
        for (XhyProjectDeclareCompanySummaryBo submit : submits) {
            String fileName = CommonUtil.disposeFileName(StrUtil.blankToDefault(submit.getFileName(), ""));
            if (StrUtil.isBlank(fileName)) {
                // 历史数据没存原文件名时，退回「单位名 + 真实后缀」
                String name = StrUtil.blankToDefault(companyNameMap.get(submit.getCompanyId()), submit.getCompanyName());
                if (StrUtil.isBlank(name)) {
                    name = String.valueOf(submit.getCompanyId());
                }
                fileName = CommonUtil.disposeFileName(name) + resolveFileExt(submit.getFileUrl());
            } else if (!fileName.contains(".")) {
                // 原文件名没有后缀时补上真实后缀，避免解压后打不开
                fileName = fileName + resolveFileExt(submit.getFileUrl());
            }
            if (usedNames.contains(fileName)) {
                int dotIndex = fileName.lastIndexOf('.');
                fileName = dotIndex > 0 ? fileName.substring(0, dotIndex) + "-" + submit.getId() + fileName.substring(dotIndex) : fileName + "-" + submit.getId();
            }
            usedNames.add(fileName);
            attachments.put(fileName, submit.getFileUrl());
        }
        return attachments;
    }

    /**
     * 事务内保存模版：存在则替换文件，不存在则新建并绑定节点
     */
    private Long saveTemplateInTransaction(Integer shId, Long declarationId, Long nodeId, String templateName, String docUrl) {
        XhyProjectDeclarationDocTemplateBo exist = docTemplateService.getByNodeId(nodeId, null);
        if (exist != null) {
            // 同一节点只有一份模版：再次上传即替换文件
            XhyProjectDeclarationDocTemplateBo updateBo = new XhyProjectDeclarationDocTemplateBo();
            updateBo.setId(exist.getId());
            updateBo.setDocName(templateName);
            XhyProjectDeclarationDocTemplateTypeBo typeBo = new XhyProjectDeclarationDocTemplateTypeBo();
            typeBo.setProjectTypeId(DEFAULT_PROJECT_TYPE_ID);
            typeBo.setDocUrl(docUrl);
            typeBo.setExportType(EXPORT_TYPE_WORD);
            updateBo.setTemplateTypeBoList(Collections.singletonList(typeBo));
            docTemplateService.update(updateBo);
            return exist.getId();
        }
        XhyProjectDeclarationDocTemplateBo saveBo = new XhyProjectDeclarationDocTemplateBo();
        saveBo.setShId(shId);
        saveBo.setDeclarationId(declarationId);
        saveBo.setType(DeclareDocTemplateTypeEnum.COMPANY_SUMMARY.getKey());
        saveBo.setDocName(templateName);
        XhyProjectDeclarationDocTemplateTypeBo typeBo = new XhyProjectDeclarationDocTemplateTypeBo();
        typeBo.setProjectTypeId(DEFAULT_PROJECT_TYPE_ID);
        typeBo.setDocUrl(docUrl);
        typeBo.setExportType(EXPORT_TYPE_WORD);
        saveBo.setTemplateTypeBoList(Collections.singletonList(typeBo));
        Long templateId = docTemplateService.save(saveBo);
        // 节点 ↔ 模版：一个单位审核节点一份模版
        XhyProjectDeclarationDocTemplateNodeBo nodeBo = new XhyProjectDeclarationDocTemplateNodeBo();
        nodeBo.setShId(shId);
        nodeBo.setDeclarationId(declarationId);
        nodeBo.setNodeId(nodeId);
        nodeBo.setTemplateId(templateId);
        docTemplateService.addNodeTemplateRelation(nodeBo);
        return templateId;
    }

    /**
     * 事务内提交盖章件：同一单位+节点+主题只有一条记录，重复提交覆盖
     */
    private void saveSubmit(Integer shId, Long declarationId, Long nodeId, Long companyId, String companyName, String fileName, String fileUrl, Long userId, String userName) {
        Date now = new Date();
        XhyProjectDeclareCompanySummaryBo exist = companySummaryDao.getByNodeAndCompany(shId, declarationId, nodeId, companyId);
        if (exist == null) {
            XhyProjectDeclareCompanySummaryBo saveBo = new XhyProjectDeclareCompanySummaryBo();
            saveBo.setShId(shId);
            saveBo.setDeclarationId(declarationId);
            saveBo.setNodeId(nodeId);
            saveBo.setCompanyId(companyId);
            saveBo.setCompanyName(companyName);
            saveBo.setFileName(fileName);
            saveBo.setFileUrl(fileUrl);
            saveBo.setSubmitUserId(userId);
            saveBo.setSubmitUserName(userName);
            saveBo.setSubmitTime(now);
            saveBo.create();
            companySummaryDao.save(saveBo);
            return;
        }
        exist.setCompanyName(StrUtil.isBlank(companyName) ? exist.getCompanyName() : companyName);
        exist.setFileName(fileName);
        exist.setFileUrl(fileUrl);
        exist.setSubmitUserId(userId);
        exist.setSubmitUserName(userName);
        exist.setSubmitTime(now);
        exist.update();
        companySummaryDao.updateById(exist);
    }

    /**
     * 看板统计：全量口径，不随筛选（单位名、状态）变化。
     * 节点归属与存在性已在入口校验过，这里不再重复查流程。
     */
    private CompanySummaryStatVo buildStat(Integer shId, Long declarationId, Long nodeId) {
        CompanySummaryQueryDto statQuery = new CompanySummaryQueryDto();
        statQuery.setShId(shId);
        statQuery.setDeclarationId(declarationId);
        statQuery.setNodeId(nodeId);
        CompanySummaryStatVo stat = projectDeclareRecordDao.countCompanySummaryStat(statQuery);
        if (stat == null) {
            stat = new CompanySummaryStatVo();
        }
        int companyCount = stat.getCompanyCount() == null ? 0 : stat.getCompanyCount();
        int submittedCount = stat.getSubmittedCount() == null ? 0 : stat.getSubmittedCount();
        stat.setCompanyCount(companyCount);
        stat.setSubmittedCount(submittedCount);
        stat.setUnsubmittedCount(Math.max(companyCount - submittedCount, 0));
        stat.setHasTemplate(hasTemplate(nodeId));
        return stat;
    }

    private CompanySummaryPageVo emptyPage(Integer shId, Long nodeId) {
        CompanySummaryPageVo pageVo = new CompanySummaryPageVo();
        pageVo.setList(new ArrayList<>());
        pageVo.setTotal(0L);
        CompanySummaryStatVo stat = new CompanySummaryStatVo();
        stat.setCompanyCount(0);
        stat.setSubmittedCount(0);
        stat.setUnsubmittedCount(0);
        stat.setHasTemplate(hasTemplate(nodeId));
        pageVo.setStat(stat);
        return pageVo;
    }

    private boolean hasTemplate(Long nodeId) {
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getByNodeId(nodeId, null);
        return templateBo != null && StrUtil.isNotBlank(templateBo.getDocUrl());
    }

    /**
     * 取申报主题并校验租户归属，避免跨协会读取别家申报数据
     */
    private XhyProjectDeclarationBo loadDeclaration(Integer shId, Long declarationId) {
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(declarationId);
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId), "申报信息不存在");
        return declaration;
    }

    /**
     * 校验节点存在，且是本申报主题流程里的单位审核节点
     */
    private ProcessNodeBo validateNodeOfDeclaration(Integer shId, XhyProjectDeclarationBo declaration, Long nodeId) {
        AssertUtils.error(nodeId == null, "参数错误：未指定审核环节");
        Integer processTemplateId = declaration.getProcessTemplateId();
        List<ProcessNodeBo> nodes = processTemplateId == null ? Collections.emptyList() : processClient.getNodesByTemplateId(shId, processTemplateId, Collections.singletonList(ProcessNodeTypeEnum.COMPANY_AUDIT.getCode()));
        ProcessNodeBo node = nodes.stream().filter(e -> nodeId.equals(e.getId())).findFirst().orElse(null);
        AssertUtils.error(node == null, "审核环节不存在");
        return node;
    }

    /**
     * 模版文件校验：必须是 docx；占位符只能属于本申报表单的页ID/字段ID。
     * <p>
     * 按 poi-tl 表格行循环的官方写法：
     * ① 明细表头（循环行的上一行）放普通标签 {{首页页ID}}，渲染时把下一行按记录条数复制；
     * ② 明细行内字段用方括号 [字段ID]，只有这种写法才会按当前行数据取值。
     */
    private void validateTemplateFile(Integer shId, Long formId, String docUrl) {
        byte[] bytes = cosClientUtils.getFileBytesFromUrl(docUrl);
        AssertUtils.error(bytes == null || bytes.length == 0, "模版文件下载失败或文件为空！");
        String ext = Base64FileUtils.getExtByFileHeader(bytes);
        AssertUtils.error(!"".equals(ext) && !".docx".equalsIgnoreCase(ext), "模板格式错误，仅支持 docx 格式文件！");
        AssertUtils.error(formId == null, "申报表单不存在，无法校验模版占位符");
        FormPageBo summaryPage = resolveSummaryPage(shId, formId);
        Long summaryPageId = summaryPage.getId();
        List<FormFieldBo> fields = formClient.getFields(shId, formId, false);
        Set<Long> fieldIds = new HashSet<>();
        Set<Long> braceAllowedIds = new HashSet<>();
        braceAllowedIds.add(summaryPageId);
        if (CollUtil.isNotEmpty(fields)) {
            fields.forEach(field -> {
                if (field.getId() != null) {
                    fieldIds.add(field.getId());
                    braceAllowedIds.add(field.getId());
                }
                if (field.getOldId() != null && field.getOldId() > 0) {
                    fieldIds.add(field.getOldId());
                    braceAllowedIds.add(field.getOldId());
                }
            });
        }
        String text = readDocxText(bytes);
        Set<Long> braceIds = new HashSet<>();
        Matcher braceMatcher = PLACEHOLDER_PATTERN.matcher(text);
        while (braceMatcher.find()) {
            braceIds.add(Long.valueOf(braceMatcher.group(2)));
        }
        Set<Long> loopFieldIds = new HashSet<>();
        Matcher loopFieldMatcher = LOOP_FIELD_PATTERN.matcher(text);
        while (loopFieldMatcher.find()) {
            loopFieldIds.add(Long.valueOf(loopFieldMatcher.group(1)));
        }
        AssertUtils.error(braceIds.isEmpty() && loopFieldIds.isEmpty(), "模版里没有找到占位符：表头放 {{" + summaryPageId + "}} 触发明细行循环，明细行字段用 [字段ID] 配置");
        AssertUtils.error(!braceIds.contains(summaryPageId), StrUtil.format("模版缺少明细行循环标记，请在明细表的表头行放 {{{}}}", summaryPageId));
        AssertUtils.error(loopFieldIds.isEmpty(), "模版明细行没有字段，请用 [字段ID] 配置（表头/正文用 {{字段ID}}）");
        Set<Long> unknownBraceIds = braceIds.stream().filter(id -> !braceAllowedIds.contains(id)).collect(Collectors.toSet());
        Set<Long> unknownLoopIds = 
        // [1] 是后端注入的序号字段，不属于表单字段，需放行
        loopFieldIds.stream().filter(id -> !Objects.equals(id, SEQ_FIELD_ID)).filter(id -> !fieldIds.contains(id)).collect(Collectors.toSet());
        // 兜底：getFields 按 shId+formId 取字段，个别环境字段 shId 与表单不一致会漏；
        // 这里按 id 再反查一次，确实不属于本表单才判为"系统不认识"，避免误拦合法模版。
        Set<Long> toConfirm = new HashSet<>();
        toConfirm.addAll(unknownBraceIds);
        toConfirm.addAll(unknownLoopIds);
        if (CollUtil.isNotEmpty(toConfirm)) {
            List<FormFieldBo> byIds = formClient.getFieldListByIds(new BigIdsDto(new ArrayList<>(toConfirm)));
            if (CollUtil.isNotEmpty(byIds)) {
                Set<Long> confirmedIds = byIds.stream().filter(e -> e != null && Objects.equals(e.getFormId(), formId)).map(FormFieldBo::getId).filter(Objects::nonNull).collect(Collectors.toSet());
                unknownBraceIds = unknownBraceIds.stream().filter(id -> !confirmedIds.contains(id)).collect(Collectors.toSet());
                unknownLoopIds = unknownLoopIds.stream().filter(id -> !confirmedIds.contains(id)).collect(Collectors.toSet());
            }
        }
        AssertUtils.error(CollUtil.isNotEmpty(unknownBraceIds), "模版里有系统不认识的占位符：" + unknownBraceIds.stream().map(String::valueOf).collect(Collectors.joining("、")));
        AssertUtils.error(CollUtil.isNotEmpty(unknownLoopIds), "模版明细行里有系统不认识的字段：" + unknownLoopIds.stream().map(String::valueOf).collect(Collectors.joining("、")));
    }

    /**
     * 读取 docx 正文/表格/页眉页脚文本，用于解析占位符
     */
    private String readDocxText(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        try (
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
            XWPFDocument document = new XWPFDocument(inputStream)) {
            appendBodyText(document.getBodyElements(), builder);
            for (XWPFHeader header : document.getHeaderList()) {
                appendBodyText(header.getBodyElements(), builder);
            }
            for (XWPFFooter footer : document.getFooterList()) {
                appendBodyText(footer.getBodyElements(), builder);
            }
        } catch (Exception e) {
            log.error("读取汇总表模版失败", e);
            throw new BizException("模版文件解析失败，请确认是有效的 docx 文件");
        }
        return builder.toString();
    }

    private void appendBodyText(List<IBodyElement> bodyElements, StringBuilder builder) {
        if (CollUtil.isEmpty(bodyElements)) {
            return;
        }
        for (IBodyElement element : bodyElements) {
            if (element instanceof XWPFParagraph) {
                builder.append(((XWPFParagraph) element).getText()).append('\n');
            } else if (element instanceof XWPFTable) {
                for (XWPFTableRow row : ((XWPFTable) element).getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        appendBodyText(cell.getBodyElements(), builder);
                    }
                }
            }
        }
    }

    /**
     * 明细循环区绑定的页：取排序号最小的页（与生成时完全同一口径）
     */
    private FormPageBo resolveSummaryPage(Integer shId, Long formId) {
        List<FormPageBo> pages = formClient.getPageList(shId, formId);
        AssertUtils.error(CollUtil.isEmpty(pages), "申报表单未配置页面，无法生成汇总表");
        FormPageBo firstPage = pages.stream().filter(e -> e.getId() != null).min((a, b) -> Integer.compare(a.getSortOrder() == null ? 0 : a.getSortOrder(), b.getSortOrder() == null ? 0 : b.getSortOrder())).orElse(pages.get(0));
        AssertUtils.error(firstPage.getId() == null, "申报表单页面异常，无法生成汇总表");
        return firstPage;
    }

    /**
     * 本单位在本申报主题下被指派审核的申报记录（草稿不计），与看板「审核项目数」同一口径。
     * 传了审核状态时再按 MMS 列表同一口径筛（审核状态存在流程日志，记录表没有该字段）。
     * 按申报时间升序，同日按 id，保证每次生成的明细顺序稳定。
     */
    private List<XhyProjectDeclareRecordBo> listCompanyAuditRecords(Integer shId, Long declarationId, Long companyId, Integer reviewStatus, Integer auditedStatus) {
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).eq(XhyProjectDeclareRecord::getDeclarationId, declarationId).eq(XhyProjectDeclareRecord::getAuditCompany, companyId).ne(XhyProjectDeclareRecord::getStatus, DeclareRecordStageStatusEnum.DRAFT.getValue()).orderByAsc(XhyProjectDeclareRecord::getDeclareTime).orderByAsc(XhyProjectDeclareRecord::getId);
        List<XhyProjectDeclareRecordBo> records = projectDeclareRecordDao.selectList(wrapper);
        if (CollUtil.isEmpty(records) || reviewStatus == null) {
            return records == null ? new ArrayList<>() : records;
        }
        // 审核状态是流程日志口径：复用单位审核列表的筛选，保证下载明细与列表当前筛选一致
        List<Long> matchedIds = projectDeclarationService.getCompanyAuditFilteredRecordIds(shId, companyId, reviewStatus, auditedStatus);
        if (CollUtil.isEmpty(matchedIds)) {
            return new ArrayList<>();
        }
        Set<Long> matchedIdSet = new HashSet<>(matchedIds);
        return records.stream().filter(e -> matchedIdSet.contains(e.getId())).collect(Collectors.toList());
    }

    /**
     * 构造交给 formDoc 渲染的页数据：一条申报记录一行，明细表靠 multiAble 的 LoopRowTableRenderPolicy 展开。
     * <p>
     * 可多份的页（如申报单位、申报人员）里同一字段填了多份时，按份（idx）把答案拼到一起，
     * 渲染时 lineSeparatorAnswer 会换行展示，避免只保留其中一份。
     */
    private List<FormPageBo> buildSummaryPages(Integer shId, Long formId, List<XhyProjectDeclareRecordBo> records) {
        FormPageBo firstPage = resolveSummaryPage(shId, formId);
        Long pageId = firstPage.getId();
        List<FormFieldBo> fieldDefs = formClient.getFields(shId, formId, false);
        Map<Long, Map<Long, List<FormAnswerItem>>> answerMap = new HashMap<>(16);
        if (CollUtil.isNotEmpty(records)) {
            List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
            List<FormPageBo> answerPages = formClient.findByRecordIds(shId, formId, recordIds, false);
            if (CollUtil.isNotEmpty(answerPages)) {
                // 逐份答案（PageFieldBo 带 recordId + idx）按 idx 升序，保证多份内容的前后顺序稳定
                Map<Long, List<PageFieldBo>> pagesByRecord = answerPages.stream().filter(e -> CollUtil.isNotEmpty(e.getPageFieldAnswers())).flatMap(e -> e.getPageFieldAnswers().stream()).filter(e -> e.getRecordId() != null).sorted(Comparator.comparing(e -> e.getIdx() == null ? 0 : e.getIdx())).collect(Collectors.groupingBy(PageFieldBo::getRecordId, LinkedHashMap::new, Collectors.toList()));
                for (Map.Entry<Long, List<PageFieldBo>> entry : pagesByRecord.entrySet()) {
                    Map<Long, List<FormAnswerItem>> fieldAnswerMap = new HashMap<>(16);
                    for (PageFieldBo pageFieldBo : entry.getValue()) {
                        if (CollUtil.isEmpty(pageFieldBo.getFields())) {
                            continue;
                        }
                        for (FormFieldBo fieldBo : pageFieldBo.getFields()) {
                            if (fieldBo.getId() == null || CollUtil.isEmpty(fieldBo.getAnswerItems())) {
                                continue;
                            }
                            // 同一字段多份答案按份顺序累加，后续由 lineSeparatorAnswer 换行展示
                            fieldAnswerMap.computeIfAbsent(fieldBo.getId(), key -> new ArrayList<>()).addAll(fieldBo.getAnswerItems());
                        }
                    }
                    answerMap.put(entry.getKey(), fieldAnswerMap);
                }
            }
        }
        List<PageFieldBo> rows = new ArrayList<>();
        int idx = 1;
        for (XhyProjectDeclareRecordBo record : records) {
            Map<Long, List<FormAnswerItem>> recordAnswers = answerMap.getOrDefault(record.getId(), Collections.emptyMap());
            List<FormFieldBo> rowFields = new ArrayList<>();
            if (CollUtil.isNotEmpty(fieldDefs)) {
                for (FormFieldBo def : fieldDefs) {
                    FormFieldBo field = new FormFieldBo();
                    BeanUtils.copyProperties(def, field);
                    List<FormAnswerItem> items = recordAnswers.get(def.getId());
                    // 老字段用旧 id 存答案时兜底取一次
                    if (CollUtil.isEmpty(items) && def.getOldId() != null && def.getOldId() > 0) {
                        items = recordAnswers.get(def.getOldId());
                    }
                    field.setAnswerItems(items == null ? new ArrayList<>() : items);
                    rowFields.add(field);
                }
            }
            // 序号列：固定 id=1 的伪字段，模版里写 [1]，渲染出行号（1 起）
            rowFields.add(buildSeqField(String.valueOf(idx)));
            PageFieldBo row = new PageFieldBo();
            row.setPageId(pageId);
            row.setFormId(formId);
            row.setShId(shId);
            row.setRecordId(record.getId());
            row.setIdx(idx++);
            row.setFields(rowFields);
            rows.add(row);
        }
        // 空数据时给一行空行：保证行循环标记被消费掉，否则模版里的 [字段ID] 会原样留在文档里
        if (rows.isEmpty()) {
            List<FormFieldBo> emptyFields = new ArrayList<>();
            if (CollUtil.isNotEmpty(fieldDefs)) {
                for (FormFieldBo def : fieldDefs) {
                    FormFieldBo field = new FormFieldBo();
                    BeanUtils.copyProperties(def, field);
                    field.setAnswerItems(new ArrayList<>());
                    emptyFields.add(field);
                }
            }
            // 空行也给序号，保证模版里的 [1] 被消费掉
            emptyFields.add(buildSeqField("1"));
            PageFieldBo emptyRow = new PageFieldBo();
            emptyRow.setPageId(pageId);
            emptyRow.setFormId(formId);
            emptyRow.setShId(shId);
            emptyRow.setIdx(1);
            emptyRow.setFields(emptyFields);
            rows.add(emptyRow);
        }
        FormPageBo pageBo = new FormPageBo();
        pageBo.setId(pageId);
        pageBo.setFormId(formId);
        pageBo.setShId(shId);
        pageBo.setPageName(firstPage.getPageName());
        pageBo.setSortOrder(firstPage.getSortOrder());
        // 多行页：formDoc 用 LoopRowTableRenderPolicy 绑到页 id 上展开明细表
        pageBo.setMultiAble(true);
        // 有子模版会走子模版合并分支，这里必须留空
        pageBo.setDocTemplate(null);
        pageBo.setPageFieldAnswers(rows);
        return Collections.singletonList(pageBo);
    }

    /**
     * 构造序号伪字段：id 固定为 1，模版里用 [1] 取行号（1 起）
     */
    private FormFieldBo buildSeqField(String seq) {
        FormFieldBo field = new FormFieldBo();
        field.setId(SEQ_FIELD_ID);
        field.setFieldName("序号");
        field.setParamType(FormFieldTypeEnum.INPUT.getCode());
        field.setAnswerItems(Collections.singletonList(new FormAnswerItem(seq)));
        return field;
    }

    /**
     * 批量取单位名称，避免循环调用
     */
    private Map<Long, String> getCompanyNameMap(Integer shId, List<Long> companyIds) {
        if (shId == null || CollUtil.isEmpty(companyIds)) {
            return new HashMap<>(4);
        }
        List<CompanyBo> companies = apiClient.getCompanyByIds(shId, companyIds);
        if (CollUtil.isEmpty(companies)) {
            return new HashMap<>(4);
        }
        return companies.stream().filter(e -> e != null && e.getId() != null).collect(Collectors.toMap(CompanyBo::getId, e -> StrUtil.blankToDefault(e.getCompanyName(), ""), (a, b) -> a));
    }

    /**
     * 盖章件后缀按真实扩展名取，取不到时按 pdf 兜底
     */
    private String resolveFileExt(String fileUrl) {
        String ext = cosClientUtils.getExtByUrl(fileUrl);
        if (StrUtil.isBlank(ext)) {
            return ".pdf";
        }
        return ext.startsWith(".") ? ext : "." + ext;
    }
}
