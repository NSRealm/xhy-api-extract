package com.shy.db.spi.activity;

/**
 * 活动环节投影 BO —— 供 signup 域经 {@link ActivityAgendaReadSpi} 读取可选环节（替代 TkActivityAgenda 实体）。
 */
public class ActivityAgendaBo {
    /**
     * 环节 ID
     */
    private Long id;
    /**
     * 环节标题
     */
    private String title;

    public ActivityAgendaBo() {
    }

    /**
     * 环节 ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 环节标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 环节 ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 环节标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityAgendaBo)) return false;
        final ActivityAgendaBo other = (ActivityAgendaBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityAgendaBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityAgendaBo(id=" + this.getId() + ", title=" + this.getTitle() + ")";
    }
}
