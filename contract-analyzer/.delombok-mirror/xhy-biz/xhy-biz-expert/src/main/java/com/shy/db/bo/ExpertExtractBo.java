package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shy.common.bo.ExpertSearchBo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @author lxl
 * @Description 专家列表搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
@Schema(description = "专家抽签bo")
public class ExpertExtractBo extends ExpertSearchBo {
    private Integer extractId;
    private String title;
    private Integer selectNum;
    /**
     * 专家分类id，逗号分隔的字符串（与父类List&lt;Integer&gt; tagIds区分，避免覆盖冲突）
     * JSON 请求中仍使用 tagIds 字段名
     */
    @JsonProperty("tagIds")
    @Schema(description = "专家分类id，逗号分隔")
    private String tagIdsStr;

    public ExpertExtractBo() {
    }

    public Integer getExtractId() {
        return this.extractId;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getSelectNum() {
        return this.selectNum;
    }

    /**
     * 专家分类id，逗号分隔的字符串（与父类List&lt;Integer&gt; tagIds区分，避免覆盖冲突）
     * JSON 请求中仍使用 tagIds 字段名
     */
    public String getTagIdsStr() {
        return this.tagIdsStr;
    }

    public void setExtractId(final Integer extractId) {
        this.extractId = extractId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setSelectNum(final Integer selectNum) {
        this.selectNum = selectNum;
    }

    /**
     * 专家分类id，逗号分隔的字符串（与父类List&lt;Integer&gt; tagIds区分，避免覆盖冲突）
     * JSON 请求中仍使用 tagIds 字段名
     */
    @JsonProperty("tagIds")
    public void setTagIdsStr(final String tagIdsStr) {
        this.tagIdsStr = tagIdsStr;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertExtractBo)) return false;
        final ExpertExtractBo other = (ExpertExtractBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$extractId = this.getExtractId();
        final Object other$extractId = other.getExtractId();
        if (this$extractId == null ? other$extractId != null : !this$extractId.equals(other$extractId)) return false;
        final Object this$selectNum = this.getSelectNum();
        final Object other$selectNum = other.getSelectNum();
        if (this$selectNum == null ? other$selectNum != null : !this$selectNum.equals(other$selectNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$tagIdsStr = this.getTagIdsStr();
        final Object other$tagIdsStr = other.getTagIdsStr();
        if (this$tagIdsStr == null ? other$tagIdsStr != null : !this$tagIdsStr.equals(other$tagIdsStr)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertExtractBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $extractId = this.getExtractId();
        result = result * PRIME + ($extractId == null ? 43 : $extractId.hashCode());
        final Object $selectNum = this.getSelectNum();
        result = result * PRIME + ($selectNum == null ? 43 : $selectNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $tagIdsStr = this.getTagIdsStr();
        result = result * PRIME + ($tagIdsStr == null ? 43 : $tagIdsStr.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertExtractBo(extractId=" + this.getExtractId() + ", title=" + this.getTitle() + ", selectNum=" + this.getSelectNum() + ", tagIdsStr=" + this.getTagIdsStr() + ")";
    }
}
