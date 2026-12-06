package com.shy.db.dao;

import com.shy.common.bo.FormScoreBo;
import com.shy.common.dto.AutoCalcAggResult;
import com.shy.common.dto.FieldStatAnswer;
import com.shy.common.dto.FieldStatDto;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.vo.FormAnswerVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyFormAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface XhyFormAnswerMapper extends CustomerMapper<XhyFormAnswer> {


    void upsertSingleFieldAnswer(@Param("shId") Integer shId, @Param("formId") Long formId, @Param("recordId") Long recordId,
                                 @Param("fieldId") Long fieldId, @Param("answerJson") String answerJson);

    void upsertSingleFieldAnswerByRecordIds(@Param("shId") Integer shId, @Param("formId") Long formId,
                                            @Param("recordIds") List<Long> recordIds, @Param("fieldId") Long fieldId, @Param("answer") String answer);

    List<XhyFormAnswer> getByConditions(@Param("formId") Long formId, @Param("userId") Long userId, @Param("conditions") List<SearchFieldVo> conditions, @Param("result") String result);

    /**
     * 多条件 OR 查询（综合搜索等）；conditions 内条件之间为 OR，与 getByConditions 的 AND 不同。
     */
    List<XhyFormAnswer> getByOrConditions(@Param("formId") Long formId, @Param("conditions") List<SearchFieldVo> conditions, @Param("result") String result);

    /**
     * 按表单统计条件查询聚合结果；运行时 {@code formStat} 为 xhy-db 模块中的表单统计实体（与 XML 中 OGNL 属性一致）。
     */
    List<Map<String, Object>> getFormStat(@Param("shId") Integer shId, @Param("formStat") Object formStat, @Param("conditions") List<SearchFieldVo> conditions);

    /**
     * 联合统计：对多个数值字段的原始数据做整体（加权）聚合
     * <p>将每个字段的原始值用 UNION ALL 堆叠到同一列，按分组字段聚合，得到真正的整体加权平均/求和/计数
     *
     * @param shId        商会 ID
     * @param formId      表单 ID
     * @param groupFields 分组字段 ID 列表（与主统计一致）
     * @param fieldIds    参与联合统计的字段 ID 列表
     * @param aggFunc     聚合函数：avg / sum / count
     * @param resultField 结果列别名（返回 Map 中对应的 key）
     * @param conditions  筛选条件
     */
    List<Map<String, Object>> getUnionStat(@Param("shId") Integer shId,
                                           @Param("formId") Long formId,
                                           @Param("groupFields") List<String> groupFields,
                                           @Param("fieldIds") List<String> fieldIds,
                                           @Param("aggFunc") String aggFunc,
                                           @Param("resultField") String resultField,
                                           @Param("conditions") List<SearchFieldVo> conditions);

    List<XhyFormAnswer> getByConditionsWithRecordIds(Long formId, List<SearchFieldVo> conditions, List<Long> recordIds);

    void updateSingleColumnById(@Param("shId") Integer shId, @Param("staticField") StaticFieldPool staticField, @Param("recordId") Long recordId, @Param("answer") String answer);

    void upsertSingleFieldAnswerById(@Param("answerId") Long answerId, @Param("fieldId") Long fieldId, @Param("answer") String answer);

    List<FieldStatAnswer> fieldStat(@Param("statDto") FieldStatDto statDto, @Param("answerMapKey") String answerMapKey, @Param("pageId") Long pageId);

    AutoCalcAggResult getAutoAggResult(@Param("shId") Integer shId, @Param("formId") Long formId, @Param("fieldId") Long fieldId);

}
