package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_exhibition_content`")
public class ZpExhibitionContent implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    @Column(name = "`exhibition_id`")
    private Long exhibitionId;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    /**
     * 展会描述
     */
    @Column(name = "`description`")
    private String description;

    /**
     * 咨询页面
     */
    @Column(name = "`chat_page`")
    private String chatPage;

    /**
     * 直播页面
     */
    @Column(name = "`live_page`")
    private String livePage;

    private static final long serialVersionUID = 1L;

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * @return exhibition_id
     */
    public Long getExhibitionId() {
        return exhibitionId;
    }

    /**
     * @param exhibitionId
     */
    public void setExhibitionId(Long exhibitionId) {
        this.exhibitionId = exhibitionId;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 获取展会描述
     *
     * @return description - 展会描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置展会描述
     *
     * @param description 展会描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取咨询页面
     *
     * @return chat_page - 咨询页面
     */
    public String getChatPage() {
        return chatPage;
    }

    /**
     * 设置咨询页面
     *
     * @param chatPage 咨询页面
     */
    public void setChatPage(String chatPage) {
        this.chatPage = chatPage;
    }

    /**
     * 获取直播页面
     *
     * @return live_page - 直播页面
     */
    public String getLivePage() {
        return livePage;
    }

    /**
     * 设置直播页面
     *
     * @param livePage 直播页面
     */
    public void setLivePage(String livePage) {
        this.livePage = livePage;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", exhibitionId=").append(exhibitionId);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", description=").append(description);
        sb.append(", chatPage=").append(chatPage);
        sb.append(", livePage=").append(livePage);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpExhibitionContent other = (ZpExhibitionContent) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getExhibitionId() == null ? other.getExhibitionId() == null : this.getExhibitionId().equals(other.getExhibitionId()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
                && (this.getChatPage() == null ? other.getChatPage() == null : this.getChatPage().equals(other.getChatPage()))
                && (this.getLivePage() == null ? other.getLivePage() == null : this.getLivePage().equals(other.getLivePage()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getExhibitionId() == null) ? 0 : getExhibitionId().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getChatPage() == null) ? 0 : getChatPage().hashCode());
        result = prime * result + ((getLivePage() == null) ? 0 : getLivePage().hashCode());
        return result;
    }
}