package com.shy.common.bo;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * @author lxl
 * @Description 专家列表搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
@Schema(description = "专家列表搜索bo")
public class ExpertSearchBo extends BaseSearchBo implements TenantShIdBody {
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "关键字搜索，支持姓名、职称、从事专业")
    private String keyword;
    @Schema(description = "专家分类id（单选，已废弃，请使用 tagIds）")
    @Deprecated
    private Integer tagId;
    @Schema(description = "专家分类id列表（多选）")
    private List<Integer> tagIds;
    @Schema(description = "页面页码")
    private Integer page = 1;
    @Schema(description = "页面大小")
    private Integer size = 10;
    @Schema(description = "表单搜索条件")
    private List<SearchFieldVo> searchCondition;
    @Schema(description = "专家状态 0-正常 1-离库 ExpertStatusEnum")
    private Integer status = 0;
    private Boolean needPage;
    /**
     * 按专家类型筛（对应 {@code xhy_actor_type.id}）：专家库分类型 tab 在切换时传它。
     * <p>
     * 不传表示"全部"（与改动前一致）；传了具体的类型时，只出**在"主体↔类型"归属里属于该类型**的专家
     * —— 不看有没有已审核的从业记录，只申请入库、没有从业记录的专家同样要能查出来。
     */
    @Schema(description = "专家类型对应的人员类型id，不传=全部")
    private Long actorTypeId;

    public Boolean getNeedPage() {
        return needPage == null || needPage;
    }

    public ExpertSearchBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getKeyword() {
        return this.keyword;
    }

    @Deprecated
    public Integer getTagId() {
        return this.tagId;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public List<SearchFieldVo> getSearchCondition() {
        return this.searchCondition;
    }

    public Integer getStatus() {
        return this.status;
    }

    /**
     * 按专家类型筛（对应 {@code xhy_actor_type.id}）：专家库分类型 tab 在切换时传它。
     * <p>
     * 不传表示"全部"（与改动前一致）；传了具体的类型时，只出**在"主体↔类型"归属里属于该类型**的专家
     * —— 不看有没有已审核的从业记录，只申请入库、没有从业记录的专家同样要能查出来。
     */
    public Long getActorTypeId() {
        return this.actorTypeId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    @Deprecated
    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setSearchCondition(final List<SearchFieldVo> searchCondition) {
        this.searchCondition = searchCondition;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setNeedPage(final Boolean needPage) {
        this.needPage = needPage;
    }

    /**
     * 按专家类型筛（对应 {@code xhy_actor_type.id}）：专家库分类型 tab 在切换时传它。
     * <p>
     * 不传表示"全部"（与改动前一致）；传了具体的类型时，只出**在"主体↔类型"归属里属于该类型**的专家
     * —— 不看有没有已审核的从业记录，只申请入库、没有从业记录的专家同样要能查出来。
     */
    public void setActorTypeId(final Long actorTypeId) {
        this.actorTypeId = actorTypeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertSearchBo)) return false;
        final ExpertSearchBo other = (ExpertSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$needPage = this.getNeedPage();
        final Object other$needPage = other.getNeedPage();
        if (this$needPage == null ? other$needPage != null : !this$needPage.equals(other$needPage)) return false;
        final Object this$actorTypeId = this.getActorTypeId();
        final Object other$actorTypeId = other.getActorTypeId();
        if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$searchCondition = this.getSearchCondition();
        final Object other$searchCondition = other.getSearchCondition();
        if (this$searchCondition == null ? other$searchCondition != null : !this$searchCondition.equals(other$searchCondition)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $needPage = this.getNeedPage();
        result = result * PRIME + ($needPage == null ? 43 : $needPage.hashCode());
        final Object $actorTypeId = this.getActorTypeId();
        result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $searchCondition = this.getSearchCondition();
        result = result * PRIME + ($searchCondition == null ? 43 : $searchCondition.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertSearchBo(shId=" + this.getShId() + ", keyword=" + this.getKeyword() + ", tagId=" + this.getTagId() + ", tagIds=" + this.getTagIds() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", searchCondition=" + this.getSearchCondition() + ", status=" + this.getStatus() + ", needPage=" + this.getNeedPage() + ", actorTypeId=" + this.getActorTypeId() + ")";
    }
}
