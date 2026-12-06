package com.es.entity.es.article;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import java.util.Date;

@Document(indexName = "#{@esAttribute.articleIndex}")
public class EsArticle {
    @Field(type = FieldType.Integer)
    private Integer id;
    @Field(type = FieldType.Integer)
    private Integer shId;
    @Field(type = FieldType.Text)
    private String title;
    @Field(type = FieldType.Text)
    private String content;
    @Field(type = FieldType.Keyword)
    private String type;
    @Field(type = FieldType.Integer)
    private Integer visible;
    @Field(type = FieldType.Date)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @Field(type = FieldType.Date)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    @Field(type = FieldType.Date)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date insertTime;


    public static class EsArticleBuilder {
        private Integer id;
        private Integer shId;
        private String title;
        private String content;
        private String type;
        private Integer visible;
        private Date createTime;
        private Date updateTime;
        private Date insertTime;

        EsArticleBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder id(final Integer id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder title(final String title) {
            this.title = title;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder content(final String content) {
            this.content = content;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder type(final String type) {
            this.type = type;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsArticle.EsArticleBuilder visible(final Integer visible) {
            this.visible = visible;
            return this;
        }

        /**
         * @return {@code this}.
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public EsArticle.EsArticleBuilder createTime(final Date createTime) {
            this.createTime = createTime;
            return this;
        }

        /**
         * @return {@code this}.
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public EsArticle.EsArticleBuilder updateTime(final Date updateTime) {
            this.updateTime = updateTime;
            return this;
        }

        /**
         * @return {@code this}.
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public EsArticle.EsArticleBuilder insertTime(final Date insertTime) {
            this.insertTime = insertTime;
            return this;
        }

        public EsArticle build() {
            return new EsArticle(this.id, this.shId, this.title, this.content, this.type, this.visible, this.createTime, this.updateTime, this.insertTime);
        }

        @Override
        public String toString() {
            return "EsArticle.EsArticleBuilder(id=" + this.id + ", shId=" + this.shId + ", title=" + this.title + ", content=" + this.content + ", type=" + this.type + ", visible=" + this.visible + ", createTime=" + this.createTime + ", updateTime=" + this.updateTime + ", insertTime=" + this.insertTime + ")";
        }
    }

    public static EsArticle.EsArticleBuilder builder() {
        return new EsArticle.EsArticleBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getContent() {
        return this.content;
    }

    public String getType() {
        return this.type;
    }

    public Integer getVisible() {
        return this.visible;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Date getInsertTime() {
        return this.insertTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setVisible(final Integer visible) {
        this.visible = visible;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setInsertTime(final Date insertTime) {
        this.insertTime = insertTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsArticle)) return false;
        final EsArticle other = (EsArticle) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$visible = this.getVisible();
        final Object other$visible = other.getVisible();
        if (this$visible == null ? other$visible != null : !this$visible.equals(other$visible)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$insertTime = this.getInsertTime();
        final Object other$insertTime = other.getInsertTime();
        if (this$insertTime == null ? other$insertTime != null : !this$insertTime.equals(other$insertTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsArticle;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $visible = this.getVisible();
        result = result * PRIME + ($visible == null ? 43 : $visible.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $insertTime = this.getInsertTime();
        result = result * PRIME + ($insertTime == null ? 43 : $insertTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsArticle(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", content=" + this.getContent() + ", type=" + this.getType() + ", visible=" + this.getVisible() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", insertTime=" + this.getInsertTime() + ")";
    }

    public EsArticle(final Integer id, final Integer shId, final String title, final String content, final String type, final Integer visible, final Date createTime, final Date updateTime, final Date insertTime) {
        this.id = id;
        this.shId = shId;
        this.title = title;
        this.content = content;
        this.type = type;
        this.visible = visible;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.insertTime = insertTime;
    }

    public EsArticle() {
    }
}
