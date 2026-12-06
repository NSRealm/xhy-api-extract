package com.info.entity.po;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 文章发布记录表
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
@TableName("xhy_article_publish_record")
public class XhyArticlePublishRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    @ExcelIgnore
    private Integer id;
    @ExcelIgnore
    private Integer shId;
    /**
     * 标签id
     */
    @ExcelIgnore
    private Integer tagId;
    /**
     * 文章id
     */
    @ExcelIgnore
    private Integer articleId;
    /**
     * 文章来源
     */
    @ExcelProperty(value = "发布来源", index = 3)
    private String source;
    /**
     * 发布人
     */
    @ExcelProperty("发布人")
    private String publishUser;
    /**
     * 发布时间
     */
    @ExcelProperty(value = "发布时间", index = 4)
    private Date publishTime;
    @ExcelIgnore
    private Date createTime;
    @ExcelIgnore
    private Date updateTime;
    @TableLogic
    @ExcelIgnore
    private Boolean deleted;

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 标签id
     */
    public Integer getTagId() {
        return this.tagId;
    }

    /**
     * 文章id
     */
    public Integer getArticleId() {
        return this.articleId;
    }

    /**
     * 文章来源
     */
    public String getSource() {
        return this.source;
    }

    /**
     * 发布人
     */
    public String getPublishUser() {
        return this.publishUser;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 标签id
     */
    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    /**
     * 文章id
     */
    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    /**
     * 文章来源
     */
    public void setSource(final String source) {
        this.source = source;
    }

    /**
     * 发布人
     */
    public void setPublishUser(final String publishUser) {
        this.publishUser = publishUser;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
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
}
