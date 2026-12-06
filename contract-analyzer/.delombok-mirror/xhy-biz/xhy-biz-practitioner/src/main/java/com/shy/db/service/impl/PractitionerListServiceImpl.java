package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.BaseSearchBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.service.PractitionerTypeService;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.entity.*;
import com.shy.db.service.FormService;
import com.shy.db.service.ListColumnConfigService;
import com.shy.db.service.MemberCertService;
import com.shy.db.service.PractitionerEvaluationService;
import com.shy.db.service.PractitionerListService;
import com.shy.common.util.COSClientUtils;
import com.shy.db.vo.PractitionerItem;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PractitionerListServiceImpl implements PractitionerListService {

    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    @Autowired
    private PractitionerTypeService practitionerTypeService;
    @Autowired
    private FormService formService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Autowired
    private ListColumnConfigService listColumnConfigService;
    @Autowired
    private PractitionerEvaluationService evaluationService;
    @Autowired
    private MemberCertService memberCertService;

    @Override
    public Map<String, Object> userList(PractitionerSearchDto practitionerDto) {
        ActorTypeVo practitionerType = resolveAllowedType(practitionerDto, 1, false);
        if (shouldReturnEmpty(practitionerDto, practitionerType, 1)) {
            return emptyPageResult(practitionerDto);
        }

        //查询从业人员列表
        List<PractitionerItem> practitionerList = getPractitionerItems(practitionerDto, practitionerType);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", practitionerList);
        if(practitionerDto.getNeedPage()){
            map.put("total", ((int) PageInfo.of(practitionerList).getTotal()));
        }
        return map;
    }

    private List<PractitionerItem> getPractitionerItems(PractitionerSearchDto practitionerDto) {
        ActorTypeVo practitionerType = resolveAllowedType(practitionerDto, 1, false);
        if (shouldReturnEmpty(practitionerDto, practitionerType, 1)) {
            return Collections.emptyList();
        }
        return getPractitionerItems(practitionerDto, practitionerType);
    }

    private List<PractitionerItem> getPractitionerItems(PractitionerSearchDto practitionerDto,  ActorTypeVo practitionerType) {
        //校验排序字段
        practitionerDto.checkSortField();

        //先根据表单查询条件筛选recordId
        List<SearchFieldVo> searchConditions = practitionerDto.getSearchCondition();
        if (practitionerType!=null && CollUtil.isNotEmpty(searchConditions)) {
            //其中从业人员表单关联的用户表单 recordId为用户Id
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(practitionerDto.getShId());
            List<Long> userFields = formService.getFields(practitionerDto.getShId(), formConfig.getUserPool(), true)
                    .stream().map(XhyFormField::getId).collect(Collectors.toList());;
            List<SearchFieldVo> userConditions = searchConditions.stream().filter(p-> userFields.contains(p.getFieldId())).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(userConditions)) {
                List<Long> userIds = formService.searchRecord(practitionerDto.getShId(), formConfig.getUserPool(), userConditions, true);
                practitionerDto.setUserIds(userIds);
            }
            //登记表单recordId为登记记录id
            List<Long> registrationFields = formService.getFields(practitionerDto.getShId(), practitionerType.getRegistrationFormId(), true)
                    .stream().map(XhyFormField::getId).collect(Collectors.toList());
            List<SearchFieldVo> registrationConditions = searchConditions.stream().filter(p-> registrationFields.contains(p.getFieldId())).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(registrationConditions)) {
                List<Long> registrationIds = formService.searchRecord(practitionerDto.getShId(), practitionerType.getRegistrationFormId(), registrationConditions, true);
                practitionerDto.setRegistrationIds(registrationIds);
            }
        }

        //查询从业人员list
        if(practitionerDto.getNeedPage()){
            PageHelper.startPage(practitionerDto.getPage(), practitionerDto.getSize());
        }
        List<PractitionerItem> practitionerList = practitionerMapper.getPractitionerList(practitionerDto);

        //填充表单内容
        if (practitionerType != null) {
            fillFormAnswers(practitionerDto.getShId(), practitionerType, practitionerList);
        } else if (practitionerDto.getCompanyId() != null) {
            fillFormAnswersByMixedTypes(practitionerDto.getShId(), practitionerList);
        }
        enrichQualificationCertFlag(practitionerDto.getShId(), practitionerList);

        return practitionerList;
    }

    private void fillFormAnswers(Integer shId, ActorTypeVo practitionerType, List<PractitionerItem> practitionerList) {
        formService.setListColumnFormAnswers(shId, practitionerType.getFormId(), practitionerList, false);
        List<Long> registrationIdList = practitionerList.stream().map(PractitionerItem::getRegistrationId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, Map<Long, List<FormAnswerItem>>> regFieldAnswers = formService.getFieldAnswers(shId, practitionerType.getRegistrationFormId(), registrationIdList);
        practitionerList.forEach(e -> {
            e.getFieldAnswers().putAll(regFieldAnswers.getOrDefault(e.getRegistrationId(), new HashMap<>()));
        });
    }

    private void fillFormAnswersByMixedTypes(Integer shId, List<PractitionerItem> practitionerList) {
        Map<Long, List<PractitionerItem>> groupByType = practitionerList.stream()
                .filter(item -> item.getTypeId() != null)
                .collect(Collectors.groupingBy(PractitionerItem::getTypeId));
        groupByType.forEach((typeId, items) -> {
            ActorTypeVo type = practitionerTypeService.getTypeInfo(typeId);
            if (type != null) {
                fillFormAnswers(shId, type, items);
            }
        });
    }

    private void enrichQualificationCertFlag(Integer shId, List<PractitionerItem> practitionerList) {
        for (PractitionerItem item : practitionerList) {
            if (item.getCertId() == null || item.getCertId() <= 0 || item.getSubjectId() == null) {
                item.setHasQualificationCert(false);
                continue;
            }
            List<ZpMemberCert> memberCerts = memberCertService.getMemberCertsByUserId(shId, item.getSubjectId(),
                    Collections.singletonList(item.getCertId()), null, null);
            boolean hasCert = memberCerts.stream().anyMatch(cert -> Objects.equals(cert.getAuditStatus(), 1));
            item.setHasQualificationCert(hasCert);
        }
    }

    @Override
    public String exportUserList(PractitionerSearchDto practitionerDto) {
        practitionerDto.setNeedPage(false);
        AssertUtils.error(practitionerDto.getTypeId() == null, "请选择从业类型！");
        ActorTypeVo practitionerType = resolveAllowedType(practitionerDto, 1, true);

        //查询从业人员列表
        List<PractitionerItem> practitionerList = getPractitionerItems(practitionerDto, practitionerType);
        AssertUtils.error(CollUtil.isEmpty(practitionerList), "没有可导出内容!");

        //获取表头
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(practitionerDto.getShId(), 1, ListColumnTypeEnum.PRACTITIONER.getType(), practitionerDto.getTypeId());
        List<List<String>> headers = columnConfigs.stream().map(e -> Collections.singletonList(e.getLabel())).collect(Collectors.toList());
        List<List<Object>> data = new ArrayList<>();

        for(PractitionerItem item : practitionerList){
            List<Object> columnData = new ArrayList<>();
            for (XhyListColumnConfig column : columnConfigs) {
                // 日期列命中「至今」约定值时导出为展示文案，避免 Excel 出现 9998-12-31
                String value = FormDateUtils.displayAnswer(
                        FormAnswerUtils.getAnswer(item.getFieldAnswers().get(column.getFieldId())),
                        column.getFieldType(), null);
                if ("registrationStatus".equals(column.getProp())) {
                    value = item.getRegistrationStatus() == null ? "-" : item.getRegistrationStatus() == 1 ? "正常" : "注销";
                }
                if ("registrationAuditStatus".equals(column.getProp())) {
                    value = item.getRegistrationAuditStatus() == null ? "-" : item.getRegistrationAuditStatus() == 1 ? "已通过" : "待审核";
                }
                columnData.add(value);
            }
            data.add(columnData);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "从业人员列表", headers, null);
        return cosClientUtils.uploadFile(bytes, practitionerDto.getShId(), "从业人员列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> companyList(PractitionerSearchDto dto) {
        ActorTypeVo practitionerType = resolveAllowedType(dto, 2, false);
        if (shouldReturnEmpty(dto, practitionerType, 2)) {
            return emptyPageResult(dto);
        }
        if (practitionerType == null) {
            return emptyPageResult(dto);
        }

        //校验排序参数
        dto.checkSortField();

        PageHelper.startPage(dto.getPage(), dto.getSize());
        List<PractitionerItem> practitionerList = practitionerMapper.getPractitionerCompanyList(dto);
        formService.setListColumnFormAnswers(dto.getShId(), practitionerType.getFormId(), practitionerList, false);
        Map<String, Object> map = new HashMap<>();
        map.put("list", practitionerList);
        map.put("total", ((int) PageInfo.of(practitionerList).getTotal()));
        return map;
    }

    @Override
    public String exportEvaluationList(Integer shId, Long typeId, Integer auditStatus, String keyword) {
        List<PractitionerItem> practitionerList = practitionerMapper.exportEvaluationList(shId, typeId, auditStatus, keyword);

        // 给评价记录列表设置上单位名称
        List<XhyPractitionerEvaluationLevel> levelList = evaluationService.getLevelList(shId);
        if (CommonUtil.collectionIsNotNull(levelList)) {
            practitionerList.forEach(e -> e.setLevelShow(levelList));
        }
        byte[] bytes = ExcelUtils.writeExcel(practitionerList, "从业人员评价记录", null, PractitionerItem.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String exportCompanyList(PractitionerSearchDto dto) {
        AssertUtils.error(dto.getTypeId() == null, "请选择从业类型！");
        ActorTypeVo typeInfo = resolveAllowedType(dto, 2, true);
        dto.checkSortField();

        List<PractitionerItem> practitionerCompanyList = practitionerMapper.getPractitionerCompanyList(dto);
        AssertUtils.error(CollUtil.isEmpty(practitionerCompanyList), "没有可导出内容!");
        formService.setListColumnFormAnswers(dto.getShId(), typeInfo.getFormId(), practitionerCompanyList, false);

        //获取表头
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(typeInfo.getShId(), 2, ListColumnTypeEnum.PRACTITIONER.getType(), dto.getTypeId());
        List<List<String>> headers = columnConfigs.stream().map(e -> Collections.singletonList(e.getLabel())).collect(Collectors.toList());
        List<List<Object>> data = new ArrayList<>();

        for(PractitionerItem item : practitionerCompanyList){
            List<Object> columnData = new ArrayList<>();
            for (XhyListColumnConfig column : columnConfigs) {
                // 日期列命中「至今」约定值时导出为展示文案，避免 Excel 出现 9998-12-31
                String value = FormDateUtils.displayAnswer(
                        FormAnswerUtils.getAnswer(item.getFieldAnswers().get(column.getFieldId())),
                        column.getFieldType(), null);
                columnData.add(value);
            }
            data.add(columnData);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "从业机构列表", headers, null);
        return cosClientUtils.uploadFile(bytes, typeInfo.getShId(), "从业机构列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private ActorTypeVo resolveAllowedType(PractitionerSearchDto dto, Integer subjectType, boolean strictRequireType) {
        if (dto.getTypeId() == null) {
            AssertUtils.error(strictRequireType, "请选择从业类型！");
            return null;
        }
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(dto.getTypeId());
        AssertUtils.error(practitionerType == null, "从业类型不存在！");
        AssertUtils.error(!Objects.equals(practitionerType.getShId(), dto.getShId()), "从业类型不存在！");
        AssertUtils.error(!Objects.equals(practitionerType.getSubjectType(), subjectType), subjectType == 1 ? "从业类型不存在！" : "未找到该类型！");
        if (!hasTypePermission(practitionerType, dto.getCurrentAdminBranch())) {
            return null;
        }
        return practitionerType;
    }

    private boolean shouldReturnEmpty(PractitionerSearchDto dto, ActorTypeVo practitionerType, Integer subjectType) {
        Integer currentAdminBranch = dto.getCurrentAdminBranch();
        if (currentAdminBranch == null || currentAdminBranch <= 0) {
            return false;
        }
        if (dto.getTypeId() != null) {
            return practitionerType == null;
        }
        return true;
    }

    private boolean hasTypePermission(ActorTypeVo practitionerType, Integer currentAdminBranch) {
        if (currentAdminBranch == null || currentAdminBranch <= 0) {
            return true;
        }
        return Objects.equals(practitionerType.getManageBranchId(), currentAdminBranch);
    }

    private boolean hasAnyManageableType(Integer shId, Integer subjectType, Integer currentAdminBranch) {
        List<ActorTypeResp> typeList = practitionerTypeService.getTypeList(shId, subjectType, currentAdminBranch);
        return CollUtil.isNotEmpty(typeList);
    }

    private Map<String, Object> emptyPageResult(PractitionerSearchDto dto) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", Collections.emptyList());
        map.put("total", 0);
        return map;
    }
}
