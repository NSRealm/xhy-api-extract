package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 新闻模板表
 * </p>
 *
 * @author 
 * @since 2025-05-09
 */
@TableName("xhy_news_template")
public class XhyNewsTemplate implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 商会id，0为通用，非0为指定商会专用
     */
    private Integer shId;
    /**
     * 模板名称
     */
    private String templateName;
    /**
     * 模板缩略图
     */
    private String thumbImg;
    /**
     * 模板内容
     */
    private String template;
    /**
     * 模板类型  1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告     11样式标题  12样式正文  13样式首尾
     */
    private Integer type;
    /**
     * 用途 1模板 2样式
     */
    private Integer useType;
    /**
     * 模板用途  1覆盖 2追加
     */
    @TableField("`usage`")
    private Integer usage;
    /**
     * 是否删除  0未删除 1删除
     */
    @TableLogic
    private Boolean deleted;
    /**
     * 模板创建时间
     */
    private Date createTime;
    private Date updateTime;

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id，0为通用，非0为指定商会专用
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 模板名称
     */
    public String getTemplateName() {
        return this.templateName;
    }

    /**
     * 模板缩略图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 模板内容
     */
    public String getTemplate() {
        return this.template;
    }

    /**
     * 模板类型  1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告     11样式标题  12样式正文  13样式首尾
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 用途 1模板 2样式
     */
    public Integer getUseType() {
        return this.useType;
    }

    /**
     * 模板用途  1覆盖 2追加
     */
    public Integer getUsage() {
        return this.usage;
    }

    /**
     * 是否删除  0未删除 1删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 模板创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id，0为通用，非0为指定商会专用
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 模板名称
     */
    public void setTemplateName(final String templateName) {
        this.templateName = templateName;
    }

    /**
     * 模板缩略图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 模板内容
     */
    public void setTemplate(final String template) {
        this.template = template;
    }

    /**
     * 模板类型  1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告     11样式标题  12样式正文  13样式首尾
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 用途 1模板 2样式
     */
    public void setUseType(final Integer useType) {
        this.useType = useType;
    }

    /**
     * 模板用途  1覆盖 2追加
     */
    public void setUsage(final Integer usage) {
        this.usage = usage;
    }

    /**
     * 是否删除  0未删除 1删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 模板创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
