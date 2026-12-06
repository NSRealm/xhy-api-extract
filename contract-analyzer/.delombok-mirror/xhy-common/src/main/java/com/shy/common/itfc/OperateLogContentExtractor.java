package com.shy.common.itfc;

import com.shy.common.enums.AdminOperateEnum;

import java.util.Collections;
import java.util.Set;

/**
 * 操作日志内容提取器接口
 * <p>
 * 采用策略模式，按 operate 直连分发，无需遍历匹配。
 * </p>
 *
 * @param <P> 参数类型，单类型提取器指定具体类型，多类型使用 Object
 * @author : lxl
 */
public interface OperateLogContentExtractor<P> {

    /**
     * 该提取器支持的操作类型，用于构建 operate -> extractor 映射
     *
     * @return 支持的操作集合，空集合表示仅作兜底（如 DefaultExtractor）
     */
    default Set<AdminOperateEnum> supportedOperates() {
        return Collections.emptySet();
    }

    /**
     * 提取操作日志的标题/描述内容
     *
     * @param operate 操作类型
     * @param param   参数值（类型由泛型 P 保证）
     * @return 提取出的内容，将拼接为 "操作描述----内容"
     */
    String extract(AdminOperateEnum operate, P param);
}
