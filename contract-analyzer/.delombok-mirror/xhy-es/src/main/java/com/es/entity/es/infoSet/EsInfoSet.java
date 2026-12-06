package com.es.entity.es.infoSet;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import java.util.Date;
import java.util.List;

@Document(indexName = "#{@esAttribute.getInfoSetShardIndex()}")
public class EsInfoSet {
    @Field(type = FieldType.Long)
    private Long id;
    @Field(type = FieldType.Integer)
    private Integer shId;
    @Field(type = FieldType.Integer)
    private Integer infoId;
    @Field(type = FieldType.Nested)
    private List<EsInfoSetResult> infoResults;
    @Field(type = FieldType.Date)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @Field(type = FieldType.Date)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    public static class EsInfoSetBuilder {
        private Long id;
        private Integer shId;
        private Integer infoId;
        private List<EsInfoSetResult> infoResults;
        private Date createTime;
        private Date updateTime;

        EsInfoSetBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSet.EsInfoSetBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSet.EsInfoSetBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSet.EsInfoSetBuilder infoId(final Integer infoId) {
            this.infoId = infoId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public EsInfoSet.EsInfoSetBuilder infoResults(final List<EsInfoSetResult> infoResults) {
            this.infoResults = infoResults;
            return this;
        }

        /**
         * @return {@code this}.
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public EsInfoSet.EsInfoSetBuilder createTime(final Date createTime) {
            this.createTime = createTime;
            return this;
        }

        /**
         * @return {@code this}.
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        public EsInfoSet.EsInfoSetBuilder updateTime(final Date updateTime) {
            this.updateTime = updateTime;
            return this;
        }

        public EsInfoSet build() {
            return new EsInfoSet(this.id, this.shId, this.infoId, this.infoResults, this.createTime, this.updateTime);
        }

        @Override
        public String toString() {
            return "EsInfoSet.EsInfoSetBuilder(id=" + this.id + ", shId=" + this.shId + ", infoId=" + this.infoId + ", infoResults=" + this.infoResults + ", createTime=" + this.createTime + ", updateTime=" + this.updateTime + ")";
        }
    }

    public static EsInfoSet.EsInfoSetBuilder builder() {
        return new EsInfoSet.EsInfoSetBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getInfoId() {
        return this.infoId;
    }

    public List<EsInfoSetResult> getInfoResults() {
        return this.infoResults;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setInfoId(final Integer infoId) {
        this.infoId = infoId;
    }

    public void setInfoResults(final List<EsInfoSetResult> infoResults) {
        this.infoResults = infoResults;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsInfoSet)) return false;
        final EsInfoSet other = (EsInfoSet) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$infoId = this.getInfoId();
        final Object other$infoId = other.getInfoId();
        if (this$infoId == null ? other$infoId != null : !this$infoId.equals(other$infoId)) return false;
        final Object this$infoResults = this.getInfoResults();
        final Object other$infoResults = other.getInfoResults();
        if (this$infoResults == null ? other$infoResults != null : !this$infoResults.equals(other$infoResults)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsInfoSet;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $infoId = this.getInfoId();
        result = result * PRIME + ($infoId == null ? 43 : $infoId.hashCode());
        final Object $infoResults = this.getInfoResults();
        result = result * PRIME + ($infoResults == null ? 43 : $infoResults.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsInfoSet(id=" + this.getId() + ", shId=" + this.getShId() + ", infoId=" + this.getInfoId() + ", infoResults=" + this.getInfoResults() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }

    public EsInfoSet(final Long id, final Integer shId, final Integer infoId, final List<EsInfoSetResult> infoResults, final Date createTime, final Date updateTime) {
        this.id = id;
        this.shId = shId;
        this.infoId = infoId;
        this.infoResults = infoResults;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public EsInfoSet() {
    }
}
