package com.shy.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.serializer.SimplePropertyPreFilter;
import com.shy.common.bo.FormFieldBo;

import java.util.List;

/**
 * 导入两步走（预检写 Redis、确认导入读回）的缓存序列化工具。
 *
 * <p>两个必须一起解决的问题：</p>
 * <p>1. 体积：导入解析时每行都带一份表单字段的完整元数据（全量选项 option、formParamLimit、正则、提示、
 * 布局、时间戳），1000 行的缓存能涨到几十 MB，属于典型的 Redis 大 key。</p>
 * <p>2. 正确性：这些元数据在解析时是跨行共享的同一个实例（listener 用 BeanUtils 浅拷贝），
 * fastjson 会把第二次出现写成 {@code {"$ref":"..."}}；确认导入时按强类型反序列化
 * （JSON.parseArray(..., XxxDto.class)）读不回来，直接抛
 * {@code JSONException: field null expect '[', but string}。</p>
 *
 * <p>因此这里对 FormFieldBo 做序列化白名单，并关闭循环引用检测。白名单覆盖确认导入落库要用的全部字段：
 * id/refId/fieldProperty/paramType（answerMapKey 由它们现算，assembleAnswerMap 还要用 paramType 归一日期），
 * pageId、fieldName、answerItems（落库时组装答案映射）。</p>
 * <p>answer 不写：它是 getAnswer() 派生值（FormAnswerUtils.getAnswer(answerItems)），没有对应字段，
 * 反序列化也用不上，写进去等于把答案文本再存一遍。</p>
 */
public final class ImportCacheJsonUtils {

    private ImportCacheJsonUtils() {
    }

    /**
     * FormFieldBo 序列化白名单：只保留落库与答案组装会读到的字段。
     * 不含 answer —— 它是 getAnswer() 的派生值，由 answerItems 现算，写进缓存只是重复存一份答案文本。
     */
    private static final SimplePropertyPreFilter FIELD_FILTER = new SimplePropertyPreFilter(FormFieldBo.class,
            "id", "fieldName", "fieldProperty", "paramType", "refId", "pageId", "answerItems");

    /**
     * 序列化导入预检数据：裁剪字段元数据，并关闭循环引用检测（不产生 $ref，保证能原样读回）。
     *
     * @param list 待写入缓存的导入行
     * @return 可安全反序列化的 JSON
     */
    public static String toJson(List<?> list) {
        return JSON.toJSONString(list, FIELD_FILTER, SerializerFeature.DisableCircularReferenceDetect);
    }
}
