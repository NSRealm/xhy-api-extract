package com.shy.superAdmin.dto;

import java.util.List;

/**
 * 按商会汇总 token 的返回。
 */
public class AiChatTokenStatListVo {
    /**
     * 按商会汇总的行（token 口径：只统计回答行）
     */
    private List<AiChatTokenStatVo> list;

    public AiChatTokenStatListVo() {
    }

    /**
     * 按商会汇总的行（token 口径：只统计回答行）
     */
    public List<AiChatTokenStatVo> getList() {
        return this.list;
    }

    /**
     * 按商会汇总的行（token 口径：只统计回答行）
     */
    public void setList(final List<AiChatTokenStatVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatTokenStatListVo)) return false;
        final AiChatTokenStatListVo other = (AiChatTokenStatListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatTokenStatListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatTokenStatListVo(list=" + this.getList() + ")";
    }
}
