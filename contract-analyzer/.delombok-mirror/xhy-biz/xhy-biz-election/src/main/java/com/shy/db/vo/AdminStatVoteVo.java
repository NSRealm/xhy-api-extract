package com.shy.db.vo;

/**
 * 管理端统计附加信息，监票员签名不进入共享表决实体及会员端响应。
 */
public class AdminStatVoteVo extends StatVoteVo {
    private String content;
    private String supervisorSignPic;

    public AdminStatVoteVo() {
    }

    public String getContent() {
        return this.content;
    }

    public String getSupervisorSignPic() {
        return this.supervisorSignPic;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setSupervisorSignPic(final String supervisorSignPic) {
        this.supervisorSignPic = supervisorSignPic;
    }

    @Override
    public String toString() {
        return "AdminStatVoteVo(content=" + this.getContent() + ", supervisorSignPic=" + this.getSupervisorSignPic() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminStatVoteVo)) return false;
        final AdminStatVoteVo other = (AdminStatVoteVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$supervisorSignPic = this.getSupervisorSignPic();
        final Object other$supervisorSignPic = other.getSupervisorSignPic();
        if (this$supervisorSignPic == null ? other$supervisorSignPic != null : !this$supervisorSignPic.equals(other$supervisorSignPic)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminStatVoteVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $supervisorSignPic = this.getSupervisorSignPic();
        result = result * PRIME + ($supervisorSignPic == null ? 43 : $supervisorSignPic.hashCode());
        return result;
    }
}
