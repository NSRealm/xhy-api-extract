package com.shy.db.service;

import com.shy.db.entity.XhyCertClassificationField;
import com.shy.db.vo.CertClassificationColumnVo;
import com.shy.db.vo.CertClassificationFieldCandidateVo;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 证书分类级字段显示配置。
 * <p>
 * 分类下挂多个证书模板，同一含义的字段在各模板里是**不同的字段 id**（自定义字段尤其如此），
 * 所以分类级配置存"字段逻辑标识"（三层键），渲染时再按行所属模板翻译成字段 id 取值。
 */
public interface CertClassificationFieldService {

    /**
     * 三层键：已池化的引用字段取池字段 id；静态字段取字段属性；其余只能用字段名兜底。
     * <p>
     * 与平台 {@code XhyFormField#uniqueKey()}、{@code FormFieldBo#getAnswerMapKey()} 的口径一致，
     * 保证 pool/prop 两层键在各模板间天然相同，name 层只在尚未池化的自定义字段上使用。
     */
    static String buildFieldKey(Long refId, String fieldProperty, String fieldName) {
        if (refId != null && refId > 0) {
            return "pool:" + refId;
        }
        if (StringUtils.isNotBlank(fieldProperty)) {
            return "prop:" + fieldProperty;
        }
        return "name:" + StringUtils.defaultString(fieldName);
    }

    /**
     * 分类下各模板字段的交集（控制台可选字段）：每个模板都有的字段才返回，
     * 顺序按首次出现顺序（即第一个模板的字段顺序）。
     */
    List<CertClassificationFieldCandidateVo> getCandidates(Integer shId, Integer classificationId);

    /**
     * 读取分类字段配置（按 sort 升序）
     */
    List<XhyCertClassificationField> getConfigs(Integer shId, Integer classificationId, Integer location);

    /**
     * 全量保存分类字段配置（覆盖式；location 固定 2=列表）。写库。
     */
    void saveConfigs(Integer shId, Integer classificationId, List<XhyCertClassificationField> configs);

    /**
     * 分类查询的列定义：按配置顺序返回，每列带"各证书模板里该字段的字段 id"。
     * 未配置返回空列表（前端据此回退固定列）。
     */
    List<CertClassificationColumnVo> getColumns(Integer shId, Integer classificationId);
}
