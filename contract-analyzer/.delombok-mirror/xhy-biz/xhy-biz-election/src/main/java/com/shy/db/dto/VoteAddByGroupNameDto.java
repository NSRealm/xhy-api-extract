package com.shy.db.dto;

import java.util.List;

/**
 * 开放接口按分组名称批量创建表决事项入参
 */
public class VoteAddByGroupNameDto {
    /**
     * 用户已确定的分组名称（服务端 trim 后再匹配）
     */
    private String groupName;
    /**
     * 事项列表，标题必填、内容可空
     */
    private List<Item> items;


    /**
     * 开放接口事项只收标题/内容，避免绑上 Excel 导入模型后模板加列污染契约。
     */
    public static class Item {
        private String title;
        private String content;

        public Item() {
        }

        public String getTitle() {
            return this.title;
        }

        public String getContent() {
            return this.content;
        }

        public void setTitle(final String title) {
            this.title = title;
        }

        public void setContent(final String content) {
            this.content = content;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof VoteAddByGroupNameDto.Item)) return false;
            final VoteAddByGroupNameDto.Item other = (VoteAddByGroupNameDto.Item) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$title = this.getTitle();
            final Object other$title = other.getTitle();
            if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
            final Object this$content = this.getContent();
            final Object other$content = other.getContent();
            if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof VoteAddByGroupNameDto.Item;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $title = this.getTitle();
            result = result * PRIME + ($title == null ? 43 : $title.hashCode());
            final Object $content = this.getContent();
            result = result * PRIME + ($content == null ? 43 : $content.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "VoteAddByGroupNameDto.Item(title=" + this.getTitle() + ", content=" + this.getContent() + ")";
        }
    }

    public VoteAddByGroupNameDto() {
    }

    /**
     * 用户已确定的分组名称（服务端 trim 后再匹配）
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 事项列表，标题必填、内容可空
     */
    public List<Item> getItems() {
        return this.items;
    }

    /**
     * 用户已确定的分组名称（服务端 trim 后再匹配）
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 事项列表，标题必填、内容可空
     */
    public void setItems(final List<Item> items) {
        this.items = items;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteAddByGroupNameDto)) return false;
        final VoteAddByGroupNameDto other = (VoteAddByGroupNameDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteAddByGroupNameDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteAddByGroupNameDto(groupName=" + this.getGroupName() + ", items=" + this.getItems() + ")";
    }
}
