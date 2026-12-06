package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 会议排座布局配置表
 *
 * @author lxl
 */
@Table(name = "`xhy_meeting_seat_layout`")
public class XhyMeetingSeatLayout implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`activity_id`")
    @NotNull(groups = Valid.Create.class, message = "activityId can\'t be null!")
    private Integer activityId;
    /**
     * 行数
     */
    @Column(name = "`row_num`")
    @NotNull(groups = Valid.Create.class, message = "rowNum can\'t be null!")
    private Integer rowNum;
    /**
     * 列数
     */
    @Column(name = "`col_num`")
    @NotNull(groups = Valid.Create.class, message = "colNum can\'t be null!")
    private Integer colNum;
    /**
     * 座号顺序 1从左到右 2左单右双 3左双右单
     */
    @Column(name = "`col_order_type`")
    private Integer colOrderType;
    /**
     * 签到自动排座锚点行号，NULL 表示未启用
     */
    @Column(name = "`anchor_row_num`")
    private Integer anchorRowNum;
    /**
     * 签到自动排座锚点列号（物理列）
     */
    @Column(name = "`anchor_col_num`")
    private Integer anchorColNum;
    /**
     * 总座位数
     */
    @Column(name = "`total_seats`")
    private Integer totalSeats;
    /**
     * 会议排座引导文章
     */
    @Column(name = "`guide_article_id`")
    private Integer guideArticleId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyMeetingSeatLayout() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 行数
     */
    public Integer getRowNum() {
        return this.rowNum;
    }

    /**
     * 列数
     */
    public Integer getColNum() {
        return this.colNum;
    }

    /**
     * 座号顺序 1从左到右 2左单右双 3左双右单
     */
    public Integer getColOrderType() {
        return this.colOrderType;
    }

    /**
     * 签到自动排座锚点行号，NULL 表示未启用
     */
    public Integer getAnchorRowNum() {
        return this.anchorRowNum;
    }

    /**
     * 签到自动排座锚点列号（物理列）
     */
    public Integer getAnchorColNum() {
        return this.anchorColNum;
    }

    /**
     * 总座位数
     */
    public Integer getTotalSeats() {
        return this.totalSeats;
    }

    /**
     * 会议排座引导文章
     */
    public Integer getGuideArticleId() {
        return this.guideArticleId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 行数
     */
    public void setRowNum(final Integer rowNum) {
        this.rowNum = rowNum;
    }

    /**
     * 列数
     */
    public void setColNum(final Integer colNum) {
        this.colNum = colNum;
    }

    /**
     * 座号顺序 1从左到右 2左单右双 3左双右单
     */
    public void setColOrderType(final Integer colOrderType) {
        this.colOrderType = colOrderType;
    }

    /**
     * 签到自动排座锚点行号，NULL 表示未启用
     */
    public void setAnchorRowNum(final Integer anchorRowNum) {
        this.anchorRowNum = anchorRowNum;
    }

    /**
     * 签到自动排座锚点列号（物理列）
     */
    public void setAnchorColNum(final Integer anchorColNum) {
        this.anchorColNum = anchorColNum;
    }

    /**
     * 总座位数
     */
    public void setTotalSeats(final Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    /**
     * 会议排座引导文章
     */
    public void setGuideArticleId(final Integer guideArticleId) {
        this.guideArticleId = guideArticleId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMeetingSeatLayout)) return false;
        final XhyMeetingSeatLayout other = (XhyMeetingSeatLayout) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$rowNum = this.getRowNum();
        final Object other$rowNum = other.getRowNum();
        if (this$rowNum == null ? other$rowNum != null : !this$rowNum.equals(other$rowNum)) return false;
        final Object this$colNum = this.getColNum();
        final Object other$colNum = other.getColNum();
        if (this$colNum == null ? other$colNum != null : !this$colNum.equals(other$colNum)) return false;
        final Object this$colOrderType = this.getColOrderType();
        final Object other$colOrderType = other.getColOrderType();
        if (this$colOrderType == null ? other$colOrderType != null : !this$colOrderType.equals(other$colOrderType)) return false;
        final Object this$anchorRowNum = this.getAnchorRowNum();
        final Object other$anchorRowNum = other.getAnchorRowNum();
        if (this$anchorRowNum == null ? other$anchorRowNum != null : !this$anchorRowNum.equals(other$anchorRowNum)) return false;
        final Object this$anchorColNum = this.getAnchorColNum();
        final Object other$anchorColNum = other.getAnchorColNum();
        if (this$anchorColNum == null ? other$anchorColNum != null : !this$anchorColNum.equals(other$anchorColNum)) return false;
        final Object this$totalSeats = this.getTotalSeats();
        final Object other$totalSeats = other.getTotalSeats();
        if (this$totalSeats == null ? other$totalSeats != null : !this$totalSeats.equals(other$totalSeats)) return false;
        final Object this$guideArticleId = this.getGuideArticleId();
        final Object other$guideArticleId = other.getGuideArticleId();
        if (this$guideArticleId == null ? other$guideArticleId != null : !this$guideArticleId.equals(other$guideArticleId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMeetingSeatLayout;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $rowNum = this.getRowNum();
        result = result * PRIME + ($rowNum == null ? 43 : $rowNum.hashCode());
        final Object $colNum = this.getColNum();
        result = result * PRIME + ($colNum == null ? 43 : $colNum.hashCode());
        final Object $colOrderType = this.getColOrderType();
        result = result * PRIME + ($colOrderType == null ? 43 : $colOrderType.hashCode());
        final Object $anchorRowNum = this.getAnchorRowNum();
        result = result * PRIME + ($anchorRowNum == null ? 43 : $anchorRowNum.hashCode());
        final Object $anchorColNum = this.getAnchorColNum();
        result = result * PRIME + ($anchorColNum == null ? 43 : $anchorColNum.hashCode());
        final Object $totalSeats = this.getTotalSeats();
        result = result * PRIME + ($totalSeats == null ? 43 : $totalSeats.hashCode());
        final Object $guideArticleId = this.getGuideArticleId();
        result = result * PRIME + ($guideArticleId == null ? 43 : $guideArticleId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMeetingSeatLayout(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", rowNum=" + this.getRowNum() + ", colNum=" + this.getColNum() + ", colOrderType=" + this.getColOrderType() + ", anchorRowNum=" + this.getAnchorRowNum() + ", anchorColNum=" + this.getAnchorColNum() + ", totalSeats=" + this.getTotalSeats() + ", guideArticleId=" + this.getGuideArticleId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
