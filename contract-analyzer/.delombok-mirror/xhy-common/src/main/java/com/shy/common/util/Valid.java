package com.shy.common.util;

/**
 * @author lxl
 * @Description
 * @createTime 2024年01月24日 17:13:00
 */
public class Valid {

    public interface Create {
    }

    public interface Update {
    }

    /**
     * 分页查询校验组：只校验 page/size，避免影响不分页的导出、详情等入参。
     */
    public interface Page {
    }
}
