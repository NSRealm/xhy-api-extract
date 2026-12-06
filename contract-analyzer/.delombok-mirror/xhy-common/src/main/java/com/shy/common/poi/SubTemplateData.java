package com.shy.common.poi;

import com.deepoove.poi.config.Configure;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 子模版写入
 * @createTime 2025年07月16日 14:11:00
 */
public class SubTemplateData {
    // 子模板路径
    private final String templatePath;
    // 子模板渲染数据
    private final List<Map<String, Object>> data;
    /**
     * poi-tl 渲染配置（如 HtmlRenderPolicy 等），与主模板一致时需传入，否则子模板内富文本等策略不生效。
     */
    private final Configure configure;

    public SubTemplateData(String templatePath, List<Map<String, Object>> data) {
        this(templatePath, data, null);
    }

    public SubTemplateData(String templatePath, List<Map<String, Object>> data, Configure configure) {
        this.templatePath = templatePath;
        this.data = data;
        this.configure = configure;
    }

    public String getTemplatePath() {
        return this.templatePath;
    }

    public List<Map<String, Object>> getData() {
        return this.data;
    }

    /**
     * poi-tl 渲染配置（如 HtmlRenderPolicy 等），与主模板一致时需传入，否则子模板内富文本等策略不生效。
     */
    public Configure getConfigure() {
        return this.configure;
    }
}
