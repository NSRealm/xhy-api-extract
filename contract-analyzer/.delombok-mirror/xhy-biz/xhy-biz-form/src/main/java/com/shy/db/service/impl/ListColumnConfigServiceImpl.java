package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.FunctionUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TokenUtils;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.context.ListColumnFormHandlerContext;
import com.shy.db.dao.XhyColumnConfigMapper;
import com.shy.db.dao.XhyStaticListColumnConfigMapper;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.entity.XhyStaticListColumnConfig;
import com.shy.db.service.FormService;
import com.shy.db.service.ListColumnConfigService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ListColumnConfigVo;
import com.shy.db.vo.ListColumnSearchFieldsDto;
import org.springframework.beans.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.ListColumnTypeEnum.USER;
import static com.shy.common.enums.ListColumnTypeEnum.getByType;

/**
 * 表头自定义列配置
 */
@Service
public class ListColumnConfigServiceImpl implements ListColumnConfigService {

    @Resource
    private XhyColumnConfigMapper columnConfigMapper;
    @Resource
    private XhyStaticListColumnConfigMapper staticListColumnConfigMapper;
    @Resource
    private FormService formService;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Autowired
    private ListColumnFormHandlerContext handlerContext;
    @Resource
    private TokenUtils tokenUtils;

    /**
     * 专委会关注列表（bug 8166）默认勾选的表单列：prop -> 默认顺序。
     * <p>未列出的字段（含各协会自定义字段）默认不勾，排在默认列之后，由总会管理员在「自定义列」里自行勾选；
     * 会员标签 / 管理员是静态列，默认顺序由 {@code xhy_static_list_column_config} 的 sort_order 决定。</p>
     */
    private static final Map<String, Integer> COMMITTEE_MEMBER_PERSON_DEFAULT_COLUMNS =
            buildCommitteeMemberDefaultColumns(true);
    private static final Map<String, Integer> COMMITTEE_MEMBER_COMPANY_DEFAULT_COLUMNS =
            buildCommitteeMemberDefaultColumns(false);

    private static Map<String, Integer> buildCommitteeMemberDefaultColumns(boolean person) {
        Map<String, Integer> columns = new LinkedHashMap<>();
        int sort = 1;
        if (person) {
            // 个人会员才有「姓名」；单位会员从单位名称开始
            columns.put("username", sort++);
        }
        columns.put("companyName", sort++);
        columns.put("mobile", sort++);
        columns.put("memberNo", sort++);
        columns.put("jobId", sort++);
        columns.put("joinTime", sort++);
        columns.put("payedTo", sort++);
        columns.put("expireTime", sort++);
        return Collections.unmodifiableMap(columns);
    }

    private List<XhyListColumnConfig> getListColumnConfigs(Integer shId, Integer subType, Integer listType, Long subjectId) {
        ZPExample example = new ZPExample(XhyListColumnConfig.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("subType", subType)
                .andEqualTo("listType", listType)
                .andEqualTo("subjectId", subjectId == null ? 0 : subjectId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return columnConfigMapper.selectByExample(example);
    }

    private List<XhyListColumnConfig> getDefaultListColumnConfigs(Integer shId, Integer listType, Integer subType) {
        ZPExample example = new ZPExample(XhyStaticListColumnConfig.class);
        example.or()
                .andEqualTo("subType", subType)
                .andEqualTo("listType", listType)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<XhyStaticListColumnConfig> staticListColumnConfigs = staticListColumnConfigMapper.selectByExample(example);
        return staticListColumnConfigs.stream().map(e -> {
            XhyListColumnConfig listColumnConfig = new XhyListColumnConfig();
            listColumnConfig.setShId(shId);
            BeanUtils.copyProperties(e, listColumnConfig);
            return listColumnConfig;
        }).collect(Collectors.toList());
    }

    private List<XhyStaticListColumnConfig> getStaticListColumnConfigs(Integer listType, Integer subType) {
        ZPExample example = new ZPExample(XhyStaticListColumnConfig.class);
        example.or()
                .andEqualTo("subType", subType)
                .andEqualTo("listType", listType)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return staticListColumnConfigMapper.selectByExample(example);
    }

    @Override
    public List<XhyListColumnConfig> getUserListColumns(Integer shId) {
        return getListColumns(shId, 1, USER.getType(), 0L);
    }



    @Override
    public void updateListColumnConfigs(ListColumnConfigVo configVo) {
        assertCommitteeMemberWritable(configVo);
        if (Objects.equals(configVo.getListType(), ListColumnTypeEnum.DECLARE_MMS.getType())) {
            validateDeclarationMmsFields(configVo);
        }
        // 专家评分 MMS 允许保存静态列，不能走「每一列都必须是表单字段」的校验
        if (Objects.equals(configVo.getListType(), ListColumnTypeEnum.EXPERT_SCORE_MMS.getType())) {
            validateExpertScoreColumns(configVo);
        }
        // 表单字段校验需要远程读取当前申报表，先在事务外完成，再开启本地配置事务。
        transactionTemplate.executeWithoutResult(status -> updateListColumnConfigsInTransaction(configVo));
    }

    /**
     * 专委会关注列表（listType=20）的列配置只允许总会管理员保存，分会身份只读总会配置（bug 8166）。
     * 取不到登录态（非 web 线程 / 内部调用）时不拦截，保持既有调用方兼容。
     */
    private void assertCommitteeMemberWritable(ListColumnConfigVo configVo) {
        if (!Objects.equals(configVo.getListType(), ListColumnTypeEnum.COMMITTEE_MEMBER.getType())) {
            return;
        }
        XhyPrincipal principal;
        try {
            principal = tokenUtils.getPrincipal();
        } catch (Exception e) {
            return;
        }
        if (principal != null && principal.getAdminBranch() > 0) {
            throw new NoAuthorityException();
        }
    }

    private void validateDeclarationMmsFields(ListColumnConfigVo configVo) {
        List<FormFieldBo> fields = handlerContext.getColumnFormFields(
                getByType(configVo.getListType()), configVo.getShId(), configVo.getSubType(),
                configVo.getSubjectId(), null);
        Map<Long, FormFieldBo> fieldMap = fields.stream()
                .collect(Collectors.toMap(FormFieldBo::getId, field -> field, (a, b) -> a));
        for (XhyListColumnConfig column : configVo.getListColumnConfigList()) {
            FormFieldBo field = fieldMap.get(column.getFieldId());
            if (field == null) {
                throw new ValidateException("存在不属于当前项目申报表的字段");
            }
            String customWidth = column.getWidth();
            // 列名跟申报表字段走，客户端只能改显示、排序和宽度。
            column.fillFieldInfo(field);
            if (StringUtils.isNotBlank(customWidth)) {
                column.setWidth(customWidth);
            }
            column.setListType(null);
            column.setSubType(null);
            column.setSubjectId(null);
            column.setSortable(null);
        }
    }

    /**
     * 专家评分 MMS：表单字段必须属于该申报表；本类型静态列允许保存，不按表单字段覆盖。
     */
    private void validateExpertScoreColumns(ListColumnConfigVo configVo) {
        List<FormFieldBo> fields = handlerContext.getColumnFormFields(
                getByType(configVo.getListType()), configVo.getShId(), configVo.getSubType(),
                configVo.getSubjectId(), null);
        Map<Long, FormFieldBo> fieldMap = fields.stream()
                .collect(Collectors.toMap(FormFieldBo::getId, field -> field, (a, b) -> a));
        Set<String> staticProps = getStaticListColumnConfigs(configVo.getListType(), configVo.getSubType()).stream()
                .map(XhyStaticListColumnConfig::getProp)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        for (XhyListColumnConfig column : configVo.getListColumnConfigList()) {
            if (staticProps.contains(column.getProp())) {
                continue;
            }
            FormFieldBo field = fieldMap.get(column.getFieldId());
            if (field == null) {
                throw new ValidateException("存在不属于当前项目申报表的字段");
            }
            String customWidth = column.getWidth();
            column.fillFieldInfo(field);
            if (StringUtils.isNotBlank(customWidth)) {
                column.setWidth(customWidth);
            }
            column.setListType(null);
            column.setSubType(null);
            column.setSubjectId(null);
            column.setSortable(null);
        }
    }

    public void updateListColumnConfigsInTransaction(ListColumnConfigVo configVo) {
        // 查询出现有列配置
        List<XhyListColumnConfig> existColumns = getListColumnConfigs(configVo.getShId(), configVo.getSubType(), configVo.getListType(), configVo.getSubjectId());

        Date now = new Date();
        // 以fieldId为key制作现有配置的映射
        Map<Long, Long> existFieldMap = existColumns.stream().filter(e -> e.getFieldId() != null)
                .collect(Collectors.toMap(XhyListColumnConfig::getFieldId, XhyListColumnConfig::getId));

        // 要新增的记录
        List<XhyListColumnConfig> insertList = new ArrayList<>();
        // 要修改的记录
        List<XhyListColumnConfig> updateList = new ArrayList<>();

        // 遍历传递过来的列配置 获取要新增修改删除的记录
        for (XhyListColumnConfig eachColumnConfig : configVo.getListColumnConfigList()) {
            if (eachColumnConfig.getFieldId() == null) {
                throw new ValidateException("key不能为空！");
            }
            eachColumnConfig.setUpdateTime(now);
            // 没有对应的 prop 跳过该条记录
            // 根据 prop 为待修改的记录设置id
            Long id = existFieldMap.get(eachColumnConfig.getFieldId());
            if (id == null) {
                // 未找到该prop的记录 就是新增这个列配置
                eachColumnConfig.setId(null);
                eachColumnConfig.setShId(configVo.getShId());
                eachColumnConfig.setListType(configVo.getListType());
                eachColumnConfig.setSubType(configVo.getSubType());
                eachColumnConfig.setCreateTime(now);
                eachColumnConfig.setSubjectId(configVo.getSubjectId());
                insertList.add(eachColumnConfig);
                continue;
            }

            // 要修的记录 移除对应不能修改的值
            eachColumnConfig.setId(id);
            eachColumnConfig.setShId(null);
            eachColumnConfig.setProp(null);
            eachColumnConfig.setDeleted(null);
            updateList.add(eachColumnConfig);
        }

        // 更新该协会的报名列配置
        if (!updateList.isEmpty()) {
            columnConfigMapper.batchUpdateSelective(updateList);
        }

        // 插入新的列配置
        if (!insertList.isEmpty()) {
            columnConfigMapper.batchInsertSelective(insertList);
        }

        // 如果原来没有记录 那就不用删除 如果修改的记录是空的 那就是前端一个没带 暂时先返回
        if (existColumns.isEmpty() || updateList.isEmpty()) {
            return;
        }
        // 要删除的记录 即为除了修改以外的记录
        List<Long> updateIds = updateList.stream().map(XhyListColumnConfig::getId).collect(Collectors.toList());
        List<XhyListColumnConfig> deletedList = existColumns
                .stream()
                .filter(e -> !updateIds.contains(e.getId()))
                .map(e -> {
                    XhyListColumnConfig deleteOne = new XhyListColumnConfig();
                    deleteOne.setId(e.getId());
                    deleteOne.setUpdateTime(now);
                    deleteOne.setDeleted(true);
                    return deleteOne;
                }).collect(Collectors.toList());
        if (!deletedList.isEmpty()) {
            columnConfigMapper.batchUpdateSelective(deletedList);
        }
    }

    @Override
    public List<SearchFieldVo> searchAbleFields(ListColumnSearchFieldsDto fieldsDto) {
        //特殊列
        List<XhyStaticListColumnConfig> defaultColumns = getStaticListColumnConfigs(fieldsDto.getListType(), fieldsDto.getSubType());
        //表单列
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldsDto.getFieldIds());
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(fieldsDto.getShId());
        //需要过滤的列
        Long contactPageId = formService.getContactPageId(fieldsDto.getShId(), formConfig.getCompanyMemberForm());
        //有一些字段可以通过通用搜索，这些字段需要过滤掉
        List<String> filterProps = defaultColumns.stream().map(XhyStaticListColumnConfig::getProp).collect(Collectors.toList());
        List<SearchFieldVo> fieldSearch = fieldsDto.getFieldIds().stream().filter(fieldMap::containsKey).map(fieldMap::get)
                //过滤不支持搜索的字段
                .filter(e -> FormFieldTypeEnum.canSearch(e.getParamType()))
                .filter(e -> !StaticFieldPool.MEMBER_NO.getFieldProperty().equals(e.getFieldProperty()))
                //过滤综合搜索字段
                //.filter(e -> !filterProps.contains(e.getFieldProperty()))
                //过滤联络人表单
                .filter(e -> !e.getPageId().equals(contactPageId))
                .map(e -> {
                    SearchFieldVo searchFieldVo = new SearchFieldVo();
                    searchFieldVo.fromField(e.trans2Bo());
                    return searchFieldVo;
                }).collect(Collectors.toList());
        Map<String, XhyFormField> propertyFieldMap = fieldMap.values().stream().collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e,(a,b)->a));
        List<SearchFieldVo> bizSearch = defaultColumns.stream().filter(XhyStaticListColumnConfig::getSearchAble).map(e -> {
            SearchFieldVo searchFieldVo = new SearchFieldVo();
            searchFieldVo.setParamType(e.getFieldType());
            searchFieldVo.setFieldId(e.getFieldId());
            searchFieldVo.setBiz(true);
            searchFieldVo.setFieldName(e.getLabel());
            searchFieldVo.setFieldProperty(e.getProp());
            searchFieldVo.setOptions(e.getSearchOption());
            if (propertyFieldMap.containsKey(e.getProp())) {
                XhyFormField field = propertyFieldMap.get(e.getProp());
                searchFieldVo.setFormParamLimit(field.getFormParamLimit());
            }
            return searchFieldVo;
        }).collect(Collectors.toList());
        bizSearch.addAll(fieldSearch);
        return bizSearch;
    }

    @Override
    public void copy(Integer shId, Integer subType, Integer listType, long oldSubjectId, Long newSubjectId) {
        List<XhyListColumnConfig> listColumns = getListColumns(shId, subType, listType, oldSubjectId);
        List<XhyListColumnConfig> newColumns = getListColumns(shId, subType, listType, newSubjectId);
        Map<String, Boolean> map = listColumns.stream().collect(Collectors.toMap(XhyListColumnConfig::getLabel, XhyListColumnConfig::getShow, FunctionUtils.mapMerge()));
        newColumns.forEach(e -> {
            e.setShow(map.get(e.getLabel()));
            e.setId(SequenceUtils.getLongSequence());
            e.setListType(listType);
            e.setSubjectId(newSubjectId);
            e.setSubType(subType);
            e.setShId(shId);
            e.setCreateTime(new Date());
        });
        columnConfigMapper.batchInsertSelective(newColumns);
    }

    /**
     * 合并所有字段，已配置字段按数据库顺序，未配置静态字段按静态顺序，未配置动态字段按表单顺序排在后面
     */
    @Override
    public List<XhyListColumnConfig> getListColumns(Integer shId, Integer subType, Integer listType, Long subjectId) {
        return getListColumns(shId, subType, listType, subjectId, null);
    }

    @Override
    public List<XhyListColumnConfig> getListColumns(Integer shId, Integer subType, Integer listType, Long subjectId, Integer signUpType) {
        // 1. 获取所有动态表单字段（原始顺序）
        ListColumnTypeEnum columnType = getByType(listType);
        List<FormFieldBo> fields = handlerContext.getColumnFormFields(columnType, shId, subType, subjectId, signUpType);
        // 2. 获取静态字段（原始顺序）
        List<XhyListColumnConfig> staticListColumnConfigs = getDefaultListColumnConfigs(shId, listType, subType);
        // 专家评分的静态列默认隐藏时仍留在齿轮里。其它列表沿用原逻辑：不显示的静态列不进入可选池。
        boolean keepHiddenStatic = Objects.equals(listType, ListColumnTypeEnum.EXPERT_SCORE.getType())
                || Objects.equals(listType, ListColumnTypeEnum.EXPERT_SCORE_MMS.getType());
        if (!keepHiddenStatic) {
            staticListColumnConfigs.removeIf(e -> !Boolean.TRUE.equals(e.getShow()));
        }
        // 3. 获取数据库已配置字段
        List<XhyListColumnConfig> dbConfigs = getListColumnConfigs(shId, subType, listType, subjectId);

        // 4. 合并，优先级：数据库 > 静态 > 动态
        //这里用uniqueKey而不是用fieldId是为了确保唯一性，label/prop独一份
        LinkedHashMap<String, XhyListColumnConfig> resultMap = new LinkedHashMap<>();
        Map<Long, XhyListColumnConfig> fieldIdMap = new HashMap<>();
        // 4.1 已配置字段，按sortOrder排序
        dbConfigs.stream()
                .sorted(Comparator.comparing(XhyListColumnConfig::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
                .forEach(e -> {
                    resultMap.put(e.uniqueKey(), e);
                    fieldIdMap.put(e.getFieldId(), e);
                });
        // 4.2 静态字段，未被配置的，按静态顺序
        for (XhyListColumnConfig staticCol : staticListColumnConfigs) {
            XhyListColumnConfig columnConfig = resultMap.computeIfAbsent(staticCol.uniqueKey(), k -> staticCol);
            columnConfig.setFixed(true);
            columnConfig.setFieldType(staticCol.getFieldType());
        }
        // 4.3 动态字段，未被配置/静态占用的，按表单顺序
        int dynamicIdx = 0;
        for (FormFieldBo field : fields) {
            String uniqueKey = field.uniqueKey();
            if (!resultMap.containsKey(uniqueKey) && !fieldIdMap.containsKey(field.getId())) {
                XhyListColumnConfig newConfig = new XhyListColumnConfig();
                newConfig.fillFieldInfo(field);
                fillDefaultShowAndSort(newConfig, listType, subType, dynamicIdx);
                newConfig.setListType(listType);
                newConfig.setSubjectId(subjectId);
                resultMap.put(uniqueKey, newConfig);
                dynamicIdx++;
            } else {
                //尝试修正表单字段的fieldId和fieldName
                XhyListColumnConfig config = resultMap.getOrDefault(uniqueKey, fieldIdMap.get(field.getId()));
                if (config != null) {
                    // 列名跟表单字段走，MMS 与秘书处列配置一样，不单独保留自定义名称。
                    config.fillFieldInfo(field);
                }
            }
        }
        Set<Long> fieldIdSet = fields.stream().map(FormFieldBo::getId).collect(Collectors.toSet());

        //表单字段被删除后 并没有同步删除config里面的数据，所以这里需要再过滤掉被删的元素
        return resultMap.values().stream().filter(e -> e.isFixed() || fieldIdSet.contains(e.getFieldId()))
                .sorted(Comparator.comparing(XhyListColumnConfig::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList());
    }

    /**
     * 尚未入库的表单字段的默认显隐与顺序（bug 8166）。
     *
     * <p>专委会关注列表按「会员信息 + 姓名/单位/手机号」给默认勾选与顺序，其余字段默认不勾、排在后面；
     * 其他列表沿用原逻辑（申报记录 MMS、专家评分管理端和 MMS 默认不勾，其余默认显示）。保存过一次之后完全以库里的配置为准。</p>
     */
    private void fillDefaultShowAndSort(XhyListColumnConfig config, Integer listType, Integer subType, int dynamicIdx) {
        if (Objects.equals(listType, ListColumnTypeEnum.COMMITTEE_MEMBER.getType())) {
            Map<String, Integer> defaults = Objects.equals(subType, 2)
                    ? COMMITTEE_MEMBER_COMPANY_DEFAULT_COLUMNS : COMMITTEE_MEMBER_PERSON_DEFAULT_COLUMNS;
            Integer defaultSort = defaults.get(config.getProp());
            config.setShow(defaultSort != null);
            config.setSortOrder(defaultSort != null ? defaultSort : 100000 + dynamicIdx);
            return;
        }
        // 申报记录 MMS、专家评分管理端和 MMS 的新表单字段默认不勾，须秘书处显式勾选。
        boolean defaultHidden = Objects.equals(listType, ListColumnTypeEnum.DECLARE_MMS.getType())
                || Objects.equals(listType, ListColumnTypeEnum.EXPERT_SCORE.getType())
                || Objects.equals(listType, ListColumnTypeEnum.EXPERT_SCORE_MMS.getType());
        config.setShow(!defaultHidden);
        config.setSortOrder(100000 + dynamicIdx); // 保证排在后面
    }

}
