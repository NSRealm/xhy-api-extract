package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_periodical_list`")
public class XhyPeriodicalList implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 置顶会刊ID
     */
    @Column(name = "`top_periodical_id`")
    private Long topPeriodicalId;

    /**
     * 置顶标题
     */
    @Column(name = "`top_title`")
    private String topTitle;

    /**
     * 期刊列表标题
     */
    @Column(name = "`periodical_list_title`")
    private String periodicalListTitle;

    /**
     * 会刊标签ID
     */
    @Column(name = "`periodical_tag_id`")
    private Integer periodicalTagId;

    /**
     * 信息收集ID
     */
    @Column(name = "`info_question_id`")
    private Long infoQuestionId;

    @Column(name = "`deleted`")
    private Boolean deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 置顶描述
     */
    @Column(name = "`top_desc`")
    private String topDesc;

    /**
     * 文章配置：[{"categoryId":"","title":""},{"categoryId":"","title":""}]
     */
    @Column(name = "`article_config`")
    @ColumnType(typeHandler = JsonArrayTypeHandler.class)
    private JSONArray articleConfig;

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
     * 获取置顶会刊ID
     *
     * @return top_periodical_id - 置顶会刊ID
     */
    public Long getTopPeriodicalId() {
        return topPeriodicalId;
    }

    /**
     * 设置置顶会刊ID
     *
     * @param topPeriodicalId 置顶会刊ID
     */
    public void setTopPeriodicalId(Long topPeriodicalId) {
        this.topPeriodicalId = topPeriodicalId;
    }

    /**
     * 获取置顶标题
     *
     * @return top_title - 置顶标题
     */
    public String getTopTitle() {
        return topTitle;
    }

    /**
     * 设置置顶标题
     *
     * @param topTitle 置顶标题
     */
    public void setTopTitle(String topTitle) {
        this.topTitle = topTitle;
    }

    /**
     * 获取期刊列表标题
     *
     * @return periodical_list_title - 期刊列表标题
     */
    public String getPeriodicalListTitle() {
        return periodicalListTitle;
    }

    /**
     * 设置期刊列表标题
     *
     * @param periodicalListTitle 期刊列表标题
     */
    public void setPeriodicalListTitle(String periodicalListTitle) {
        this.periodicalListTitle = periodicalListTitle;
    }

    /**
     * 获取会刊标签ID
     *
     * @return periodical_tag_id - 会刊标签ID
     */
    public Integer getPeriodicalTagId() {
        return periodicalTagId;
    }

    /**
     * 设置会刊标签ID
     *
     * @param periodicalTagId 会刊标签ID
     */
    public void setPeriodicalTagId(Integer periodicalTagId) {
        this.periodicalTagId = periodicalTagId;
    }

    /**
     * 获取信息收集ID
     *
     * @return info_question_id - 信息收集ID
     */
    public Long getInfoQuestionId() {
        return infoQuestionId;
    }

    /**
     * 设置信息收集ID
     *
     * @param infoQuestionId 信息收集ID
     */
    public void setInfoQuestionId(Long infoQuestionId) {
        this.infoQuestionId = infoQuestionId;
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
     * 获取置顶描述
     *
     * @return top_desc - 置顶描述
     */
    public String getTopDesc() {
        return topDesc;
    }

    /**
     * 设置置顶描述
     *
     * @param topDesc 置顶描述
     */
    public void setTopDesc(String topDesc) {
        this.topDesc = topDesc;
    }

    /**
     * 获取文章配置：[{"articleId":"","title":""},{"articleId":"","title":""}]
     *
     * @return article_config - 文章配置：[{"articleId":"","title":""},{"articleId":"","title":""}]
     */
    public JSONArray getArticleConfig() {
        return articleConfig;
    }

    /**
     * 设置文章配置：[{"articleId":"","title":""},{"articleId":"","title":""}]
     *
     * @param articleConfig 文章配置：[{"articleId":"","title":""},{"articleId":"","title":""}]
     */
    public void setArticleConfig(JSONArray articleConfig) {
        this.articleConfig = articleConfig;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", topPeriodicalId=").append(topPeriodicalId);
        sb.append(", topTitle=").append(topTitle);
        sb.append(", periodicalListTitle=").append(periodicalListTitle);
        sb.append(", periodicalTagId=").append(periodicalTagId);
        sb.append(", infoQuestionId=").append(infoQuestionId);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", topDesc=").append(topDesc);
        sb.append(", articleConfig=").append(articleConfig);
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
        XhyPeriodicalList other = (XhyPeriodicalList) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getTopPeriodicalId() == null ? other.getTopPeriodicalId() == null : this.getTopPeriodicalId().equals(other.getTopPeriodicalId()))
            && (this.getTopTitle() == null ? other.getTopTitle() == null : this.getTopTitle().equals(other.getTopTitle()))
            && (this.getPeriodicalListTitle() == null ? other.getPeriodicalListTitle() == null : this.getPeriodicalListTitle().equals(other.getPeriodicalListTitle()))
            && (this.getPeriodicalTagId() == null ? other.getPeriodicalTagId() == null : this.getPeriodicalTagId().equals(other.getPeriodicalTagId()))
            && (this.getInfoQuestionId() == null ? other.getInfoQuestionId() == null : this.getInfoQuestionId().equals(other.getInfoQuestionId()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getTopDesc() == null ? other.getTopDesc() == null : this.getTopDesc().equals(other.getTopDesc()))
            && (this.getArticleConfig() == null ? other.getArticleConfig() == null : this.getArticleConfig().equals(other.getArticleConfig()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getTopPeriodicalId() == null) ? 0 : getTopPeriodicalId().hashCode());
        result = prime * result + ((getTopTitle() == null) ? 0 : getTopTitle().hashCode());
        result = prime * result + ((getPeriodicalListTitle() == null) ? 0 : getPeriodicalListTitle().hashCode());
        result = prime * result + ((getPeriodicalTagId() == null) ? 0 : getPeriodicalTagId().hashCode());
        result = prime * result + ((getInfoQuestionId() == null) ? 0 : getInfoQuestionId().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getTopDesc() == null) ? 0 : getTopDesc().hashCode());
        result = prime * result + ((getArticleConfig() == null) ? 0 : getArticleConfig().hashCode());
        return result;
    }
}