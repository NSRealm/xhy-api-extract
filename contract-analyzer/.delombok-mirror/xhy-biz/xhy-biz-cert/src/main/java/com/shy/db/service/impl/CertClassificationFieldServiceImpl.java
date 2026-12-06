package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyCertClassificationFieldMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.entity.XhyCertClassificationField;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertClassificationFieldService;
import com.shy.db.service.FormService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CertClassificationColumnVo;
import com.shy.db.vo.CertClassificationFieldCandidateVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 证书分类级字段显示配置实现。
 */
@Service
public class CertClassificationFieldServiceImpl implements CertClassificationFieldService {

    /**
     * 展示位置：2 = 列表（本版本只用列表；1 = 详情为将来预留）
     */
    private static final int LOCATION_LIST = 2;

    @Resource
    private XhyCertClassificationFieldMapper classificationFieldMapper;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private FormService formService;

    @Override
    public List<CertClassificationFieldCandidateVo> getCandidates(Integer shId, Integer classificationId) {
        List<ZpCert> certs = getTemplatesWithForm(shId, classificationId);
        if (certs.isEmpty()) {
            return new ArrayList<>();
        }
        // 一次批量取所有模板的字段（只要字段标识与类型，不需要组装选项），避免按模板循环查库
        Map<Long, List<XhyFormField>> fieldsByForm = getFieldsByForm(shId, certs);
        // 各模板的字段集合（key 的集合）与字段元数据（首次出现为准）
        List<Set<String>> templateKeys = new ArrayList<>();
        Map<String, CertClassificationFieldCandidateVo> candidateMap = new LinkedHashMap<>();
        for (ZpCert cert : certs) {
            Set<String> keys = new LinkedHashSet<>();
            for (XhyFormField field : fieldsByForm.getOrDefault(cert.getFormId(), Collections.emptyList())) {
                String key = CertClassificationFieldService.buildFieldKey(
                        field.getRefId(), field.getFieldProperty(), field.getFieldName());
                keys.add(key);
                if (!candidateMap.containsKey(key)) {
                    CertClassificationFieldCandidateVo vo = new CertClassificationFieldCandidateVo();
                    vo.setKey(key);
                    vo.setLabel(field.getFieldName());
                    candidateMap.put(key, vo);
                }
            }
            templateKeys.add(keys);
        }
        // 取交集：必须被"该分类下每个模板"都命中，避免配了某模板没有的字段（渲染出来永远是「—」）
        return candidateMap.entrySet().stream()
                .filter(entry -> templateKeys.stream().allMatch(keys -> keys.contains(entry.getKey())))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }

    @Override
    public List<XhyCertClassificationField> getConfigs(Integer shId, Integer classificationId, Integer location) {
        ZPExample example = new ZPExample(XhyCertClassificationField.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("classificationId", classificationId)
                .andEqualTo("location", location == null ? LOCATION_LIST : location)
                .andEqualTo("deleted", false);
        example.setOrderByClause("sort asc, id asc");
        return classificationFieldMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfigs(Integer shId, Integer classificationId, List<XhyCertClassificationField> configs) {
        AssertUtils.notNull(shId, "协会id");
        AssertUtils.notNull(classificationId, "证书分类id");
        // 只允许保存"交集候选"里的字段：防止控制台拿旧快照把已失效字段存进去
        Set<String> allowedKeys = getCandidates(shId, classificationId).stream()
                .map(CertClassificationFieldCandidateVo::getKey)
                .collect(Collectors.toSet());
        AssertUtils.error(allowedKeys.isEmpty(), "该分类下证书模板没有共同的字段，无法配置列表字段");
        if (CollUtil.isNotEmpty(configs)) {
            for (XhyCertClassificationField config : configs) {
                AssertUtils.error(!allowedKeys.contains(config.getFieldKey()),
                        "字段「" + StringUtils.defaultString(config.getFieldName()) + "」已失效，请刷新后重新选择");
            }
            // 同一字段只能配一列：重复会让官网上出现两列同名表头
            long distinctKeyCount = configs.stream().map(XhyCertClassificationField::getFieldKey).distinct().count();
            AssertUtils.error(distinctKeyCount != configs.size(), "列表字段不能重复");
        }
        Date now = new Date();
        // 覆盖式保存：先一条 UPDATE 批量软删旧配置（保留历史便于排查），再一条 INSERT 批量写入新配置
        XhyCertClassificationField patch = new XhyCertClassificationField();
        patch.setDeleted(true);
        patch.setUpdateTime(now);
        ZPExample oldExample = new ZPExample(XhyCertClassificationField.class);
        oldExample.and()
                .andEqualTo("shId", shId)
                .andEqualTo("classificationId", classificationId)
                .andEqualTo("location", LOCATION_LIST)
                .andEqualTo("deleted", false);
        classificationFieldMapper.updateByExampleSelective(patch, oldExample);
        if (CollUtil.isEmpty(configs)) {
            return;
        }
        List<XhyCertClassificationField> records = new ArrayList<>(configs.size());
        int sort = 1;
        for (XhyCertClassificationField config : configs) {
            XhyCertClassificationField record = new XhyCertClassificationField();
            record.setShId(shId);
            record.setClassificationId(classificationId);
            record.setLocation(LOCATION_LIST);
            record.setFieldKey(config.getFieldKey());
            record.setFieldName(StringUtils.defaultString(config.getFieldName()));
            record.setSort(sort++);
            record.setColumnWidth(StringUtils.defaultString(config.getColumnWidth()));
            record.setNeedCover(Boolean.TRUE.equals(config.getNeedCover()));
            record.setMarkExpired(Boolean.TRUE.equals(config.getMarkExpired()));
            record.setDeleted(false);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            records.add(record);
        }
        classificationFieldMapper.insertList(records);
    }

    @Override
    public List<CertClassificationColumnVo> getColumns(Integer shId, Integer classificationId) {
        List<XhyCertClassificationField> configs = getConfigs(shId, classificationId, LOCATION_LIST);
        if (CollUtil.isEmpty(configs)) {
            return new ArrayList<>();
        }
        List<ZpCert> certs = getTemplatesWithForm(shId, classificationId);
        if (certs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<XhyFormField>> fieldsByForm = getFieldsByForm(shId, certs);
        // 证书模板 id → (三层键 → 该模板里的字段)
        Map<Integer, Map<String, XhyFormField>> fieldsByCert = new LinkedHashMap<>();
        for (ZpCert cert : certs) {
            Map<String, XhyFormField> fieldMap = new LinkedHashMap<>();
            for (XhyFormField field : fieldsByForm.getOrDefault(cert.getFormId(), Collections.emptyList())) {
                fieldMap.putIfAbsent(CertClassificationFieldService.buildFieldKey(
                        field.getRefId(), field.getFieldProperty(), field.getFieldName()), field);
            }
            fieldsByCert.put(cert.getId(), fieldMap);
        }
        List<CertClassificationColumnVo> columns = new ArrayList<>(configs.size());
        for (XhyCertClassificationField config : configs) {
            CertClassificationColumnVo column = new CertClassificationColumnVo();
            column.setKey(config.getFieldKey());
            column.setLabel(StringUtils.defaultString(config.getFieldName()));
            column.setColumnWidth(StringUtils.defaultString(config.getColumnWidth()));
            column.setNeedCover(Boolean.TRUE.equals(config.getNeedCover()));
            column.setMarkExpired(Boolean.TRUE.equals(config.getMarkExpired()));
            fieldsByCert.forEach((certId, fieldMap) -> {
                XhyFormField field = fieldMap.get(config.getFieldKey());
                if (field == null) {
                    return;
                }
                column.getFieldIds().put(certId, field.getId());
                // 表头/渲染类型以第一个命中的模板为准；配置里没存字段名时用模板里的当前字段名兜底
                if (StringUtils.isBlank(column.getParamType())) {
                    column.setParamType(field.getParamType());
                }
                if (StringUtils.isBlank(column.getLabel())) {
                    column.setLabel(field.getFieldName());
                }
            });
            columns.add(column);
        }
        return columns;
    }

    /**
     * 分类下"有表单"的证书模板（表单为空的模板无法映射字段，直接排除）
     */
    private List<ZpCert> getTemplatesWithForm(Integer shId, Integer classificationId) {
        return getClassificationCerts(shId, classificationId).stream()
                .filter(cert -> cert.getFormId() != null && cert.getFormId() != 0)
                .collect(Collectors.toList());
    }

    /**
     * 一次取多个模板的字段并按 formId 分组：不用 formService.getFields 逐模板查（那个还会组装选项，白跑查询）。
     * 字段按 page_id、sort_order 排序，分组后仍保持模板内的字段顺序。
     */
    private Map<Long, List<XhyFormField>> getFieldsByForm(Integer shId, List<ZpCert> certs) {
        List<Long> formIds = certs.stream().map(ZpCert::getFormId).distinct().collect(Collectors.toList());
        return formService.getFieldsByFormIds(shId, formIds, false).stream()
                .collect(Collectors.groupingBy(XhyFormField::getFormId, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 分类下未删除的证书模板（含未开启查询的：关闭开关只影响查询入口，不影响列定义的字段映射）。
     * 必须带 shId：分类 id 来自请求，单靠它会跨租户取到别家的模板
     */
    private List<ZpCert> getClassificationCerts(Integer shId, Integer classificationId) {
        ZPExample example = new ZPExample(ZpCert.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("classificationId", classificationId)
                .andEqualTo("deleted", false);
        example.setOrderByClause("id asc");
        return certMapper.selectByExample(example);
    }
}
