package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.shy.common.bo.ExpertExportBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.ExpertFilterIdsBo;
import com.shy.db.bo.listener.ExpertImportListener;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.XhyExpertApplyType;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.*;
import com.shy.db.service.support.ExpertApplyTypeSupport;
import com.shy.db.spi.export.ExportTaskSubmitSpi;
import com.shy.db.util.SqlDateConverter;
import com.shy.db.util.SqlDateStringConverter;
import com.shy.common.util.COSClientUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpertImportExportServiceImpl implements ExpertImportExportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertImportExportServiceImpl.class);
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private ExportTaskSubmitSpi exportTaskSubmitSpi;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpertCoreService expertCoreService;
    @Autowired
    private ExpertFormService expertFormService;
    @Autowired
    private ExpertTagService expertTagService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;
    @Autowired
    private ExpertApplyTypeSupport expertApplyTypeSupport;
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private ExpertListService expertListService;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public List<String> importExpert(MultipartFile file, Integer shId) throws IOException {
        return importExpert(file, shId, ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID);
    }

    @Override
    public List<String> importExpert(MultipartFile file, Integer shId, Long actorTypeId) throws IOException {
        List<String> errorInfo = new ArrayList<>();
        ImportTypeContext typeContext = buildImportTypeContext(shId, actorTypeId);
        Map<String, Integer> tagAndIdMap = classificationService.getTagNameIdMap(shId, com.shy.common.enums.ClassificationTypeEnum.EXPERT.getType());
        // 一次导入只认一个专家类型：模板字段、字段解析、归属回写都用这同一个类型
        EasyExcel.read(file.getInputStream(), new ExpertImportListener(expertCoreService, expertFormService, expertTagService, userService, shId, tagAndIdMap, errorInfo, actorTypeRefService, typeContext.actorTypeId, typeContext.typeName, typeContext.pages)).headRowNumber(2).registerConverter(new SqlDateConverter()).registerConverter(new SqlDateStringConverter()).doReadAll();
        return errorInfo;
    }

    @Override
    public String getExcelTemplate(Integer shId) {
        return getExcelTemplate(shId, ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID);
    }

    @Override
    public String getExcelTemplate(Integer shId, Long actorTypeId) {
        ImportTypeContext typeContext = buildImportTypeContext(shId, actorTypeId);
        String sheetName = "专家导入模板" + System.currentTimeMillis();
        // 模板已按当前专家类型生成，类型由下载/上传时的 actorTypeId 固定，不再需要「专家类型」列；
        // 监听器仍兼容旧模板里带这一列的情况（只做一致性校验）
        return formService.genImportTemplateByPages(shId, typeContext.pages, sheetName, Collections.emptyList());
    }

    /**
     * 导入/模板共用的类型上下文：校验类型、取类型名、装配该类型的导入字段。
     */
    private ImportTypeContext buildImportTypeContext(Integer shId, Long actorTypeId) {
        Long type = actorTypeId == null ? ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID : actorTypeId;
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        AssertUtils.error(globalFormConfig == null || globalFormConfig.getExpertForm() == null, "未配置专家表单，无法导入专家！");
        String typeName;
        if (ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(type)) {
            // 默认类型允许改名，模板里的类型列要跟配置名一致
            typeName = expertApplyTypeService.getList(shId, null).stream().filter(e -> ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(e.getActorTypeId())).map(XhyExpertApplyType::getTypeName).filter(StringUtils::isNotBlank).findFirst().orElse("默认专家");
        } else {
            XhyExpertApplyType typeRow = expertApplyTypeService.getList(shId, null).stream().filter(e -> type.equals(e.getActorTypeId())).findFirst().orElse(null);
            AssertUtils.error(typeRow == null, "专家类型不存在，请刷新后重试！");
            // 导入属于新增数据入口，停用的类型不允许再导入；已有数据不受影响
            typeName = typeRow.getTypeName();
        }
        // 与原来的导入模板口径一致：专家属性页取全部字段；「个人信息」页随后按类型整页替换
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, globalFormConfig.getExpertForm(), (Long) null, false, false);
        Long typeFormId = expertApplyTypeService.getTypeFormId(shId, type);
        if (typeFormId != null) {
            pages = expertApplyTypeSupport.replacePersonPage(shId, globalFormConfig.getExpertForm(), null, null, typeFormId, pages);
        }
        ImportTypeContext context = new ImportTypeContext();
        context.actorTypeId = type;
        context.typeName = typeName;
        context.pages = pages;
        return context;
    }


    /**
     * 一次导入的专家类型上下文
     */
    private static class ImportTypeContext {
        private Long actorTypeId;
        private String typeName;
        private List<FormPageBo> pages;
    }

    @Override
    public void exportExpert(ExpertExportBo exportBo, Long userId) {
        // 未指定是否带附件时按不带附件导出（默认值来自 ExportDto.needAttachments）
        FormExportDto exportDto = buildExport(exportBo.getShId(), exportBo.getExpertIds(), exportBo.getKeyword(), null, exportBo.getTagIds(), exportBo.getActorTypeId(), exportBo.getSearchCondition(), exportBo.getNeedAttachments());
        exportTaskSubmitSpi.addTask(exportBo.getShId(), JsonUtils.objectToJson(exportDto), "专家库导出", TaskTypeEnum.EXPERT_EXPORT.getType(), userId);
    }

    @Override
    public void exportExpertWithDefinitePath(Integer shId, List<Long> expertIds, String keyword, Integer tagId, Boolean needAttachments, String saveKey, Long taskId) {
        FormExportDto exportDto = buildExport(shId, expertIds, keyword, tagId, null, null, null, needAttachments);
        FormExportResult exportData;
        try {
            exportData = formService.formExportDataByPage(exportDto);
        } catch (ValidateException e) {
            log.error("批量导出表单:当前无提交记录,导出失败！taskId:{}, formId:{}", taskId, exportDto.getFormId(), e);
            return;
        }
        if (exportData == null) {
            log.error("批量导出表单:当前无提交记录,导出失败！taskId:{}, formId:{}", taskId, exportDto.getFormId());
            return;
        }
        cosClientUtils.uploadFile(exportData, saveKey);
    }

    private FormExportDto buildExport(Integer shId, List<Long> expertIds, String keyword, Integer tagId, List<Integer> tagIds, Long actorTypeId, List<SearchFieldVo> searchCondition, Boolean needAttachments) {
        if (StringUtils.isNotBlank(keyword)) {
            keyword = "%" + keyword + "%";
        }
        // 「更多搜索」的表单条件与专家类型归属统一解析成 id 集合，与专家库列表同一套口径：
        // 不复用这段解析的话，导出会忽略页面上已生效的搜索结果，把整个专家库导出去
        ExpertFilterIdsBo filterIds = expertListService.resolveFilterIds(shId, searchCondition, actorTypeId);
        if (filterIds.isEmpty()) {
            throw new ValidateException("未查询到记录导出！");
        }
        // 勾选导出：在搜索条件结果上只保留勾选的专家（与会员导出一致）
        expertIds = mergeSelectedExpertIds(expertIds, filterIds.getExpertIds());
        List<ExpertSimpleInfo> list = expertInfoMapper.getList(shId, keyword, tagId, tagIds, null, expertIds, filterIds.getUserIds(), filterIds.getExcludeUserIds(), null, null);
        if (list == null || list.isEmpty()) {
            throw new ValidateException("未查询到记录导出！");
        }
        Map<Long, Long> expertUserIdMap = list.stream().collect(Collectors.toMap(ExpertSimpleInfo::getId, ExpertSimpleInfo::getUserId));
        expertIds = list.stream().map(ExpertSimpleInfo::getId).collect(Collectors.toList());
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        return FormExportDto.builder().shId(shId).recordIds(expertIds).recordUserIdMap(expertUserIdMap).formId(globalFormConfig.getExpertForm()).needAttachments(needAttachments).needCommitInfo(false).exportTitle("专家库导出").isUpdateAttachmentSize(false).build();
    }

    /**
     * 勾选导出时的专家 id 取交集：勾选的是当前筛选结果里的行，所以只在条件命中结果内保留勾选项；
     * 没有条件命中限定（或没勾选）时按另一侧原样返回
     */
    private List<Long> mergeSelectedExpertIds(List<Long> selectedExpertIds, List<Long> conditionExpertIds) {
        if (CollUtil.isEmpty(selectedExpertIds)) {
            return conditionExpertIds;
        }
        if (CollUtil.isEmpty(conditionExpertIds)) {
            return selectedExpertIds;
        }
        List<Long> intersection = new ArrayList<>(CollUtil.intersection(selectedExpertIds, conditionExpertIds));
        if (intersection.isEmpty()) {
            throw new ValidateException("未查询到记录导出！");
        }
        return intersection;
    }
}
