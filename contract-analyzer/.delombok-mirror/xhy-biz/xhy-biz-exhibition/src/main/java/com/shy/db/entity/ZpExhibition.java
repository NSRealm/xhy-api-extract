package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.util.Valid;
import com.shy.db.dto.ExhibitionActivityDto;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_exhibition`")
public class ZpExhibition implements Serializable {

    public interface ListView {
    }

    @JsonView({ListView.class})
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can't be null!")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonView({ListView.class})
    @Column(name = "`sh_id`")
    /** 登录租户，服务端覆盖 */
    private Integer shId;

    /**
     * 展会名称
     */
    @JsonView({ListView.class})
    @Column(name = "`title`")
    @NotNull(groups = Valid.Create.class, message = "title can't be null!")
    private String title;

    /**
     * 展会配图
     */
    @JsonView({ListView.class})
    @Column(name = "`thumb_img`")
    private String thumbImg;

    /**
     * 开始时间
     */
    @JsonView({ListView.class})
    @Column(name = "`start_time`")
    private Date startTime;

    /**
     * 结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;

    /**
     * 信息收集
     */
    @JsonView({ListView.class})
    @Column(name = "`info_question_id`")
    private Long infoQuestionId;

    /**
     * 文章栏目
     */
    @Column(name = "`article_category`")
    private Integer articleCategory;

    /**
     * 活动配置
     */
    @Column(name = "`activity_config`")
    private String activityConfig;

    /**
     * 发布时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;

    /**
     * 发布状态
     */
    @JsonView({ListView.class})
    @Column(name = "`publish_status`")
    private Boolean publishStatus;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    /**
     * 关联活动
     */
    @Transient
    private List<ExhibitionActivityDto> activityDtos;
    @Transient
    private XhySignUpInfo signUpInfo;
    @Transient
    private List<XhySignUpFee> feeList;

    @Transient
    private BigDecimal memberFee;
    @Transient
    private BigDecimal noMemberFee;

    //参展人数
    @JsonView({ListView.class})
    @Transient
    private Integer venderCount = 0;
    //参观人数
    @JsonView({ListView.class})
    @Transient
    private Integer visitCount = 0;
    @JsonView({ListView.class})
    @Transient
    private Integer productCount = 0;
    @JsonView({ListView.class})
    @Transient
    private Integer companyShowCount = 0;
    @JsonView({ListView.class})
    @Transient
    private Integer registerCount;

    /**
     * 展会介绍
     */
    @Transient
    private String description;
    /**
     * 咨询页面
     */
    @Transient
    private String chatPage;

    /**
     * 直播页面
     */
    @Transient
    private String livePage;
    @Transient
    private Long suId;

    private static final long serialVersionUID = 1L;

    public Long getSuId() {
        return suId;
    }

    public void setSuId(Long suId) {
        this.suId = suId;
    }

    public String getLivePage() {
        return livePage;
    }

    public void setLivePage(String livePage) {
        this.livePage = livePage;
    }

    public Integer getCompanyShowCount() {
        return companyShowCount;
    }

    public void setCompanyShowCount(Integer companyShowCount) {
        this.companyShowCount = companyShowCount;
    }

    public String getChatPage() {
        return chatPage;
    }

    public void setChatPage(String chatPage) {
        this.chatPage = chatPage;
    }

    public Integer getProductCount() {
        return productCount;
    }

    public void setProductCount(Integer productCount) {
        this.productCount = productCount;
    }

    public Integer getVenderCount() {
        return venderCount;
    }

    public void setVenderCount(Integer venderCount) {
        this.venderCount = venderCount;
    }

    public Integer getVisitCount() {
        return visitCount;
    }

    public void setVisitCount(Integer visitCount) {
        this.visitCount = visitCount;
    }

    public BigDecimal getMemberFee() {
        return memberFee;
    }

    public void setMemberFee(BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    public BigDecimal getNoMemberFee() {
        return noMemberFee;
    }

    public void setNoMemberFee(BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    public Integer getRegisterCount() {
        return registerCount;
    }

    public void setRegisterCount(Integer registerCount) {
        this.registerCount = registerCount;
    }

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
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
     * 获取展会名称
     *
     * @return title - 展会名称
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置展会名称
     *
     * @param title 展会名称
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取展会配图
     *
     * @return thumb_img - 展会配图
     */
    public String getThumbImg() {
        return thumbImg;
    }

    /**
     * 设置展会配图
     *
     * @param thumbImg 展会配图
     */
    public void setThumbImg(String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 获取开始时间
     *
     * @return start_time - 开始时间
     */
    public Date getStartTime() {
        return startTime;
    }

    /**
     * 设置开始时间
     *
     * @param startTime 开始时间
     */
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 获取结束时间
     *
     * @return end_time - 结束时间
     */
    public Date getEndTime() {
        return endTime;
    }

    /**
     * 设置结束时间
     *
     * @param endTime 结束时间
     */
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 获取信息收集
     *
     * @return question_id - 信息收集
     */
    public Long getInfoQuestionId() {
        return infoQuestionId;
    }

    public void setInfoQuestionId(Long infoQuestionId) {
        this.infoQuestionId = infoQuestionId;
    }

    public Integer getArticleCategory() {
        return articleCategory;
    }

    public void setArticleCategory(Integer articleCategory) {
        this.articleCategory = articleCategory;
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
     * 获取展会介绍
     *
     * @return description - 展会介绍
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置展会介绍
     *
     * @param description 展会介绍
     */
    public void setDescription(String description) {
        this.description = description;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Boolean getPublishStatus() {
        return publishStatus;
    }

    public void setPublishStatus(Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    public XhySignUpInfo getSignUpInfo() {
        return signUpInfo;
    }

    public void setSignUpInfo(XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    public List<XhySignUpFee> getFeeList() {
        return feeList;
    }

    public void setFeeList(List<XhySignUpFee> feeList) {
        this.feeList = feeList;
    }

    public String getActivityConfig() {
        return activityConfig;
    }

    public void setActivityConfig(String activityConfig) {
        this.activityConfig = activityConfig;
    }

    public List<ExhibitionActivityDto> getActivityDtos() {
        return activityDtos;
    }

    public void setActivityDtos(List<ExhibitionActivityDto> activityDtos) {
        this.activityDtos = activityDtos;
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
        sb.append(", thumbImg=").append(thumbImg);
        sb.append(", startTime=").append(startTime);
        sb.append(", endTime=").append(endTime);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", description=").append(description);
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
        ZpExhibition other = (ZpExhibition) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getTitle() == null ? other.getTitle() == null : this.getTitle().equals(other.getTitle()))
                && (this.getThumbImg() == null ? other.getThumbImg() == null : this.getThumbImg().equals(other.getThumbImg()))
                && (this.getStartTime() == null ? other.getStartTime() == null : this.getStartTime().equals(other.getStartTime()))
                && (this.getEndTime() == null ? other.getEndTime() == null : this.getEndTime().equals(other.getEndTime()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getTitle() == null) ? 0 : getTitle().hashCode());
        result = prime * result + ((getThumbImg() == null) ? 0 : getThumbImg().hashCode());
        result = prime * result + ((getStartTime() == null) ? 0 : getStartTime().hashCode());
        result = prime * result + ((getEndTime() == null) ? 0 : getEndTime().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        return result;
    }
}