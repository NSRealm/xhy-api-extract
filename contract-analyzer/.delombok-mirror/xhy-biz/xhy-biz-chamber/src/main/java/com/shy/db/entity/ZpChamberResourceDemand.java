package com.shy.db.entity;

import com.shy.common.annotation.SecCheck;
import com.shy.common.util.Valid;
import org.hibernate.validator.constraints.Length;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_chamber_resource_demand`")
public class ZpChamberResourceDemand implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can't be null!")
    private Integer id;

    @Column(name = "`sh_id`")
    @NotNull(message = "shId can't be null!")
    private Integer shId;

    @Column(name = "`supply_sh_id`")
    private Integer supplyShId;

    /**
     * 求助标题
     */
    @Column(name = "`title`")
    @NotNull(message = "title can't be null!")
    @Length(max = 255, min = 1, message = "求助标题长度不合规范！")
    @SecCheck
    private String title;

    /**
     * 佣金
     */
    @Column(name = "`commission`")
    @NotNull(message = "commission can't be null!")
    @Length(max = 24, min = 1, message = "佣金长度不合规范！")
    private String commission;

    /**
     * 联系人
     */
    @Column(name = "`contact_name`")
    @NotNull(message = "contactName can't be null!")
    @Length(max = 64, min = 1, message = "联系人长度不合规范！")
    private String contactName;

    /**
     * 联系人电话
     */
    @Column(name = "`contact_mobile`")
    @NotNull(message = "contactMobile can't be null!")
    @Length(max = 64, min = 1, message = "联系人电话长度不合规范！")
    private String contactMobile;

    /**
     * 求助详情
     */
    @Column(name = "`content`")
    @NotNull(message = "content can't be null!")
    @Length(max = 5120, min = 1, message = "求助详情长度不合规范！")
    @SecCheck
    private String content;

    /**
     * 来源
     */
    @Column(name = "`source`")
    @NotNull(message = "source can't be null!")
    @Length(max = 64, min = 1, message = "来源长度不合规范！")
    private String source;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`closed`")
    private Boolean closed;

    @Column(name = "`deleted`")
    private Boolean deleted;

    @Transient
    private boolean hasHelp;
    @Transient
    private boolean hasSupply;

    private static final long serialVersionUID = 1L;

    public boolean isHasSupply() {
        return hasSupply;
    }

    public void setHasSupply(boolean hasSupply) {
        this.hasSupply = hasSupply;
    }

    public boolean isHasHelp() {
        return hasHelp;
    }

    public void setHasHelp(boolean hasHelp) {
        this.hasHelp = hasHelp;
    }

    public Integer getSupplyShId() {
        return supplyShId;
    }

    public void setSupplyShId(Integer supplyShId) {
        this.supplyShId = supplyShId;
    }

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
     * 获取求助标题
     *
     * @return title - 求助标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置求助标题
     *
     * @param title 求助标题
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取佣金
     *
     * @return commission - 佣金
     */
    public String getCommission() {
        return commission;
    }

    /**
     * 设置佣金
     *
     * @param commission 佣金
     */
    public void setCommission(String commission) {
        this.commission = commission;
    }

    /**
     * 获取联系人
     *
     * @return contact_name - 联系人
     */
    public String getContactName() {
        return contactName;
    }

    /**
     * 设置联系人
     *
     * @param contactName 联系人
     */
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    /**
     * 获取联系人电话
     *
     * @return contact_mobile - 联系人电话
     */
    public String getContactMobile() {
        return contactMobile;
    }

    /**
     * 设置联系人电话
     *
     * @param contactMobile 联系人电话
     */
    public void setContactMobile(String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 获取求助详情
     *
     * @return content - 求助详情
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置求助详情
     *
     * @param content 求助详情
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取来源
     *
     * @return source - 来源
     */
    public String getSource() {
        return source;
    }

    /**
     * 设置来源
     *
     * @param source 来源
     */
    public void setSource(String source) {
        this.source = source;
    }

    public Date getCreateTime() {
        return createTime;
    }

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
     * @return closed
     */
    public Boolean getClosed() {
        return closed;
    }

    /**
     * @param closed
     */
    public void setClosed(Boolean closed) {
        this.closed = closed;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", title=").append(title);
        sb.append(", commission=").append(commission);
        sb.append(", contactName=").append(contactName);
        sb.append(", contactMobile=").append(contactMobile);
        sb.append(", content=").append(content);
        sb.append(", source=").append(source);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", closed=").append(closed);
        sb.append(", deleted=").append(deleted);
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
        ZpChamberResourceDemand other = (ZpChamberResourceDemand) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getTitle() == null ? other.getTitle() == null : this.getTitle().equals(other.getTitle()))
                && (this.getCommission() == null ? other.getCommission() == null : this.getCommission().equals(other.getCommission()))
                && (this.getContactName() == null ? other.getContactName() == null : this.getContactName().equals(other.getContactName()))
                && (this.getContactMobile() == null ? other.getContactMobile() == null : this.getContactMobile().equals(other.getContactMobile()))
                && (this.getContent() == null ? other.getContent() == null : this.getContent().equals(other.getContent()))
                && (this.getSource() == null ? other.getSource() == null : this.getSource().equals(other.getSource()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getClosed() == null ? other.getClosed() == null : this.getClosed().equals(other.getClosed()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getTitle() == null) ? 0 : getTitle().hashCode());
        result = prime * result + ((getCommission() == null) ? 0 : getCommission().hashCode());
        result = prime * result + ((getContactName() == null) ? 0 : getContactName().hashCode());
        result = prime * result + ((getContactMobile() == null) ? 0 : getContactMobile().hashCode());
        result = prime * result + ((getContent() == null) ? 0 : getContent().hashCode());
        result = prime * result + ((getSource() == null) ? 0 : getSource().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getClosed() == null) ? 0 : getClosed().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}