package com.shy.common.interceptor.OperateLog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.itfc.OperateLogContentExtractor;

/**
 * 操作日志内容提取器抽象基类
 * <p>
 * 提供空值安全的内容拼接逻辑。
 * </p>
 *
 * @param <P> 参数类型
 * @author : lxl
 */
public abstract class AbstractOperateLogContentExtractor<P> implements OperateLogContentExtractor<P> {

    @Override
    public String extract(AdminOperateEnum operate, P param) {
        String title = doExtract(operate, param);
        return operate.getDesc() + (title != null ? "----" + title : "");
    }

    /**
     * 子类实现具体的标题提取逻辑
     */
    protected abstract String doExtract(AdminOperateEnum operate, P param);
}
