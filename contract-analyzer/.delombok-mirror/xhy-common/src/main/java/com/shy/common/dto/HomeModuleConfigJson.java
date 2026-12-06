package com.shy.common.dto;

import java.util.Collections;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2025年08月06日 09:53:00
 */
public class HomeModuleConfigJson {
    /**
     * customer 自定义
     * function 系统功能
     */
    private String type;
    private String content;
    private List<Integer> functionIds;

    public List<Integer> getFunctionIds() {
        return functionIds == null ? Collections.emptyList() : functionIds;
    }

    public HomeModuleConfigJson() {
    }

    /**
     * customer 自定义
     * function 系统功能
     */
    public String getType() {
        return this.type;
    }

    public String getContent() {
        return this.content;
    }

    /**
     * customer 自定义
     * function 系统功能
     */
    public void setType(final String type) {
        this.type = type;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setFunctionIds(final List<Integer> functionIds) {
        this.functionIds = functionIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HomeModuleConfigJson)) return false;
        final HomeModuleConfigJson other = (HomeModuleConfigJson) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$functionIds = this.getFunctionIds();
        final Object other$functionIds = other.getFunctionIds();
        if (this$functionIds == null ? other$functionIds != null : !this$functionIds.equals(other$functionIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HomeModuleConfigJson;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $functionIds = this.getFunctionIds();
        result = result * PRIME + ($functionIds == null ? 43 : $functionIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HomeModuleConfigJson(type=" + this.getType() + ", content=" + this.getContent() + ", functionIds=" + this.getFunctionIds() + ")";
    }
}
