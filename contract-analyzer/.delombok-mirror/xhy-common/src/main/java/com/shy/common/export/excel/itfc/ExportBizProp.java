package com.shy.common.export.excel.itfc;

import com.shy.common.util.ReflectUtils;

import java.util.Map;

/**
 * @author lxl
 * @Description 导出业务属性对象标识
 * @createTime 2025年06月09日 14:26:00
 */
public interface ExportBizProp {

    default Map<String, String> getPropValueMap() {
        return ReflectUtils.getFieldValueMap(this);
    }

    Long getId();

    String getUsername();

    String getIdCard();
}
