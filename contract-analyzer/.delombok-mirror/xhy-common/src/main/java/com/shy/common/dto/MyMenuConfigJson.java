package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2025年08月06日 09:53:00
 */
public class MyMenuConfigJson {
    /**
     * customer 自定义
     * function 系统功能
     */
    private String type;
    /**
     * 自定义内容
     */
    private String content;
    private List<MyMenuConfigItem> configs;


    public static class MyMenuConfigItem {
        private Integer no;
        private String name;

        public MyMenuConfigItem() {
        }

        public Integer getNo() {
            return this.no;
        }

        public String getName() {
            return this.name;
        }

        public void setNo(final Integer no) {
            this.no = no;
        }

        public void setName(final String name) {
            this.name = name;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MyMenuConfigJson.MyMenuConfigItem)) return false;
            final MyMenuConfigJson.MyMenuConfigItem other = (MyMenuConfigJson.MyMenuConfigItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$no = this.getNo();
            final Object other$no = other.getNo();
            if (this$no == null ? other$no != null : !this$no.equals(other$no)) return false;
            final Object this$name = this.getName();
            final Object other$name = other.getName();
            if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MyMenuConfigJson.MyMenuConfigItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $no = this.getNo();
            result = result * PRIME + ($no == null ? 43 : $no.hashCode());
            final Object $name = this.getName();
            result = result * PRIME + ($name == null ? 43 : $name.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MyMenuConfigJson.MyMenuConfigItem(no=" + this.getNo() + ", name=" + this.getName() + ")";
        }
    }

    public MyMenuConfigJson() {
    }

    /**
     * customer 自定义
     * function 系统功能
     */
    public String getType() {
        return this.type;
    }

    /**
     * 自定义内容
     */
    public String getContent() {
        return this.content;
    }

    public List<MyMenuConfigItem> getConfigs() {
        return this.configs;
    }

    /**
     * customer 自定义
     * function 系统功能
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 自定义内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    public void setConfigs(final List<MyMenuConfigItem> configs) {
        this.configs = configs;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MyMenuConfigJson)) return false;
        final MyMenuConfigJson other = (MyMenuConfigJson) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$configs = this.getConfigs();
        final Object other$configs = other.getConfigs();
        if (this$configs == null ? other$configs != null : !this$configs.equals(other$configs)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MyMenuConfigJson;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $configs = this.getConfigs();
        result = result * PRIME + ($configs == null ? 43 : $configs.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MyMenuConfigJson(type=" + this.getType() + ", content=" + this.getContent() + ", configs=" + this.getConfigs() + ")";
    }
}
