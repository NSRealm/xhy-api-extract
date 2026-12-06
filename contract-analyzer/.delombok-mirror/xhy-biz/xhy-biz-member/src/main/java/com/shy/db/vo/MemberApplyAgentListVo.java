package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体申请进度出参：进行中的申请 + （没有进行中时的）最近已完成申请。
 * <p>
 * 两组**互斥**：{@code unfinished} 非空时不再返回历史——用户问"我的申请到哪一步了"，
 * 此刻要的是进行中的那条；把历史混进来会让智能体列出已完成记录、答非所问。
 */
public class MemberApplyAgentListVo {
    @Schema(description = "进行中的申请（入会/任职各取最新一条；无则为空数组）")
    private List<MemberApplyAgentVo> unfinished = new ArrayList<>();
    @Schema(description = "最近已完成的申请（仅当 unfinished 为空时返回，按提交时间倒序最多 5 条）")
    private List<MemberApplyAgentVo> recent = new ArrayList<>();

    public MemberApplyAgentListVo() {
    }

    public List<MemberApplyAgentVo> getUnfinished() {
        return this.unfinished;
    }

    public List<MemberApplyAgentVo> getRecent() {
        return this.recent;
    }

    public void setUnfinished(final List<MemberApplyAgentVo> unfinished) {
        this.unfinished = unfinished;
    }

    public void setRecent(final List<MemberApplyAgentVo> recent) {
        this.recent = recent;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplyAgentListVo)) return false;
        final MemberApplyAgentListVo other = (MemberApplyAgentListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$unfinished = this.getUnfinished();
        final Object other$unfinished = other.getUnfinished();
        if (this$unfinished == null ? other$unfinished != null : !this$unfinished.equals(other$unfinished)) return false;
        final Object this$recent = this.getRecent();
        final Object other$recent = other.getRecent();
        if (this$recent == null ? other$recent != null : !this$recent.equals(other$recent)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplyAgentListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $unfinished = this.getUnfinished();
        result = result * PRIME + ($unfinished == null ? 43 : $unfinished.hashCode());
        final Object $recent = this.getRecent();
        result = result * PRIME + ($recent == null ? 43 : $recent.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplyAgentListVo(unfinished=" + this.getUnfinished() + ", recent=" + this.getRecent() + ")";
    }
}
