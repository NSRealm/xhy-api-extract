package com.declare.entity.vo;

import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.ProcessGroupUserDto;
import java.io.Serializable;
import java.util.List;

/**
 * 专家会审投票评选分页结果
 */
public class ExpertSignVotePageVo implements Serializable {
    private List<FinalCommentVoteRowVo> list;
    private long total;
    private FinalCommentVoteGroupDto group;
    /**
     * bug 7959：投票人（专家）列表，含未投票专家；
     * 前端按此列表动态生成每位专家一列展示表决结果（专家多时表格横向滚动）
     */
    private List<ProcessGroupUserDto> voters;
    private static final long serialVersionUID = 1L;

    public ExpertSignVotePageVo() {
    }

    public List<FinalCommentVoteRowVo> getList() {
        return this.list;
    }

    public long getTotal() {
        return this.total;
    }

    public FinalCommentVoteGroupDto getGroup() {
        return this.group;
    }

    /**
     * bug 7959：投票人（专家）列表，含未投票专家；
     * 前端按此列表动态生成每位专家一列展示表决结果（专家多时表格横向滚动）
     */
    public List<ProcessGroupUserDto> getVoters() {
        return this.voters;
    }

    public void setList(final List<FinalCommentVoteRowVo> list) {
        this.list = list;
    }

    public void setTotal(final long total) {
        this.total = total;
    }

    public void setGroup(final FinalCommentVoteGroupDto group) {
        this.group = group;
    }

    /**
     * bug 7959：投票人（专家）列表，含未投票专家；
     * 前端按此列表动态生成每位专家一列展示表决结果（专家多时表格横向滚动）
     */
    public void setVoters(final List<ProcessGroupUserDto> voters) {
        this.voters = voters;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertSignVotePageVo)) return false;
        final ExpertSignVotePageVo other = (ExpertSignVotePageVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getTotal() != other.getTotal()) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$group = this.getGroup();
        final Object other$group = other.getGroup();
        if (this$group == null ? other$group != null : !this$group.equals(other$group)) return false;
        final Object this$voters = this.getVoters();
        final Object other$voters = other.getVoters();
        if (this$voters == null ? other$voters != null : !this$voters.equals(other$voters)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertSignVotePageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final long $total = this.getTotal();
        result = result * PRIME + (int) ($total >>> 32 ^ $total);
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $group = this.getGroup();
        result = result * PRIME + ($group == null ? 43 : $group.hashCode());
        final Object $voters = this.getVoters();
        result = result * PRIME + ($voters == null ? 43 : $voters.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertSignVotePageVo(list=" + this.getList() + ", total=" + this.getTotal() + ", group=" + this.getGroup() + ", voters=" + this.getVoters() + ")";
    }
}
