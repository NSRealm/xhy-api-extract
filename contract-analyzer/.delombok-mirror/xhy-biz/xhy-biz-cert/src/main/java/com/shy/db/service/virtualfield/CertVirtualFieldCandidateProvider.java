package com.shy.db.service.virtualfield;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.dao.XhyStaticListColumnConfigMapper;
import com.shy.db.entity.XhyStaticListColumnConfig;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 证书（SubjectEnum.CERT）：虚拟字段来自 {@code xhy_static_list_column_config} 中 {@link ListColumnTypeEnum#CERT}（list_type=9）。
 */
@Component
public class CertVirtualFieldCandidateProvider implements VirtualFieldCandidateProvider {

    @Resource
    private XhyStaticListColumnConfigMapper staticListColumnConfigMapper;

    @Override
    public boolean supports(int subjectType) {
        return subjectType == SubjectEnum.CERT.getSubjectType();
    }

    @Override
    public Map<Long, FormFieldBo> virtualTemplatesByFieldId() {
        return loadFromStaticListColumnConfig();
    }

    @Override
    public List<FormFieldBo> listPickerCandidates(Integer shId, Long formId) {
        Map<Long, FormFieldBo> templates = loadFromStaticListColumnConfig();
        if (templates.isEmpty()) {
            return Collections.emptyList();
        }
        return templates.values().stream()
                .filter(bo -> !excludeFromPicker(bo))
                .map(FormFieldBo::copyVirtualTemplate)
                .peek(e -> {
                    e.setShId(shId);
                    e.setFormId(formId);
                })
                .collect(Collectors.toList());
    }

    /**
     * 按 sub_type、sort_order；同一 field_id 多 sub_type 时保留第一条。
     */
    private Map<Long, FormFieldBo> loadFromStaticListColumnConfig() {
        ZPExample example = new ZPExample(XhyStaticListColumnConfig.class);
        example.and()
                .andEqualTo("listType", ListColumnTypeEnum.CERT.getType())
                .andEqualTo("deleted", 0);
        example.setOrderByClause("sub_type, sort_order");
        List<XhyStaticListColumnConfig> rows = staticListColumnConfigMapper.selectByExample(example);
        if (CollUtil.isEmpty(rows)) {
            return Collections.emptyMap();
        }
        Map<Long, FormFieldBo> map = new LinkedHashMap<>();
        for (XhyStaticListColumnConfig row : rows) {
            if (row.getFieldId() == null) {
                continue;
            }
            map.putIfAbsent(row.getFieldId(), rowToTemplate(row));
        }
        return map;
    }

    private static FormFieldBo rowToTemplate(XhyStaticListColumnConfig row) {
        FormFieldBo bo = new FormFieldBo();
        bo.setId(row.getFieldId());
        bo.setFieldProperty(row.getProp());
        bo.setFieldName(row.getLabel());
        bo.setParamType(row.getFieldType());
        bo.setEditable(false);
        bo.setRequired(false);
        bo.setFixed(true);
        bo.setSortOrder(row.getSortOrder() != null ? row.getSortOrder() : 0);
        return bo;
    }

    /**
     * 「+」弹窗不提供的列：prop certOwn/status/certNo 或列名「证书所属」「证书状态」「证书编号」。
     * 与 {@link com.shy.db.entity.ZpMemberCert} 列表 transient 同名，仅配置对照；非删表字段。
     */
    private static boolean excludeFromPicker(FormFieldBo bo) {
        String p = bo.getFieldProperty();
        String name = bo.getFieldName();
        return "certOwn".equals(p) || "status".equals(p) || "certNo".equals(p)
                || "证书所属".equals(name) || "证书状态".equals(name) || "证书编号".equals(name);
    }
}
