package com.shy.common.dto;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.export.ExportDto;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.Valid;
import com.shy.common.vo.SearchFieldVo;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.Column;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class BaseSearchBo extends ExportDto {
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 列表排序字段以及排序方式
     */
    private String sortField;
    private String sortType = "desc";
    /**
     * 通用搜的关键字
     */
    private String keyword;
    /**
     * 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，
     * 导出、详情等不分页入参不受影响。
     */
    @NotNull(groups = Valid.Page.class, message = "page can\'t be null!")
    @Min(value = 1, groups = Valid.Page.class, message = "page must be greater than 0!")
    private Integer page;
    @NotNull(groups = Valid.Page.class, message = "size can\'t be null!")
    @Min(value = 1, groups = Valid.Page.class, message = "size must be greater than 0!")
    private Integer size;
    private List<SearchFieldVo> searchCondition;
    @JsonIgnore
    private List<Long> ids;

    /**
     * 前端当前页面支持排序的字段白名单（实体属性名，驼峰，如 memberNo）。
     *
     * <p>默认返回空集合，表示<b>不支持按任何字段排序</b>：排序请求会被直接拒绝。各列表的 BO 按前端
     * 实际可点击排序的列覆写本方法 —— 不能拿"实体有这一列"当依据，否则跨表重名列（create_time、
     * job_name 等）一排序就是 ambiguous，无索引列还会把分页拖回 filesort。</p>
     */
    @JsonIgnore
    public List<String> getSortableFields() {
        return Collections.emptyList();
    }

    /**
     * 校验并规范化排序参数。
     *
     * <p>{@code sortField} 必须落在 {@link #getSortableFields()} 白名单内，{@code sortType} 只允许 asc/desc；
     * 通过后把 {@code sortField} 转成下划线形式（memberNo → member_no），供 XML 里的排序片段使用。</p>
     */
    public void checkSortField() {
        if (StringUtils.isBlank(sortField)) {
            return;
        }
        // 入参可能是驼峰（前端、首次校验）或下划线（二次校验、BO 间复制），统一成驼峰再比白名单，
        // 这样同一条链路里校验两次也不会把已转好的列名判成非法字段
        String camelField = StrUtil.toCamelCase(sortField);
        AssertUtils.error(!getSortableFields().contains(camelField), "排序条件不合法！");
        AssertUtils.error(!Arrays.asList("asc", "desc").contains(sortType), "排序方式不合法！");
        this.sortField = StrUtil.toSymbolCase(camelField, '_');
    }

    /**
     * 按实体 {@code @Column} 字段反射校验排序字段（旧口径）。
     *
     * @deprecated 会把实体所有列都当成可排序，与前端实际支持排序的列无关：跨表重名列会让 ORDER BY
     *             直接 ambiguous，无索引列则拖慢列表。新代码请覆写 {@link #getSortableFields()} 后调用
     *             {@link #checkSortField()}。
     */
    @Deprecated
    public void checkSortField(Class<?> clazz) {
        if (StringUtils.isBlank(sortField)) {
            return;
        }
        Field[] fields = ReflectUtil.getFields(clazz);
        Set<String> columns = Arrays.stream(fields).filter(e -> e.isAnnotationPresent(Column.class)).map(Field::getName).collect(Collectors.toSet());
        columns.add("tagName");
        columns.add("companyName");
        columns.add("jobName");
        AssertUtils.error(!columns.contains(sortField), "排序条件不合法！");
        AssertUtils.error(!Arrays.asList("asc", "desc").contains(sortType), "排序方式不合法！");
        this.sortField = StrUtil.toSymbolCase(this.sortField, '_');
    }

    /**
     * 排序字段的驼峰形式，用于 SQL 里按 resultSet 别名排序（union、派生表等拿不到原表列的场景）。
     *
     * <p>{@link #checkSortField()} 会把 {@code sortField} 规范成下划线形式（join_time），直接拼到
     * 带表别名的位置即可；只有当排序目标是<b>驼峰别名</b>时（如从业人员列表派生表的
     * {@code companyName}）才改用本方法，拼的是别名、不要再加表前缀。</p>
     */
    public String getCamelCaseSortField() {
        return StrUtil.toCamelCase(this.sortField);
    }

    public BaseSearchBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 列表排序字段以及排序方式
     */
    public String getSortField() {
        return this.sortField;
    }

    public String getSortType() {
        return this.sortType;
    }

    /**
     * 通用搜的关键字
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，
     * 导出、详情等不分页入参不受影响。
     */
    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public List<SearchFieldVo> getSearchCondition() {
        return this.searchCondition;
    }

    public List<Long> getIds() {
        return this.ids;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 列表排序字段以及排序方式
     */
    public void setSortField(final String sortField) {
        this.sortField = sortField;
    }

    public void setSortType(final String sortType) {
        this.sortType = sortType;
    }

    /**
     * 通用搜的关键字
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 分页。page/size 只在分页查询的校验组 {@link Valid.Page} 下必填，
     * 导出、详情等不分页入参不受影响。
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setSearchCondition(final List<SearchFieldVo> searchCondition) {
        this.searchCondition = searchCondition;
    }

    @JsonIgnore
    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BaseSearchBo)) return false;
        final BaseSearchBo other = (BaseSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$sortField = this.getSortField();
        final Object other$sortField = other.getSortField();
        if (this$sortField == null ? other$sortField != null : !this$sortField.equals(other$sortField)) return false;
        final Object this$sortType = this.getSortType();
        final Object other$sortType = other.getSortType();
        if (this$sortType == null ? other$sortType != null : !this$sortType.equals(other$sortType)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$searchCondition = this.getSearchCondition();
        final Object other$searchCondition = other.getSearchCondition();
        if (this$searchCondition == null ? other$searchCondition != null : !this$searchCondition.equals(other$searchCondition)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BaseSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $sortField = this.getSortField();
        result = result * PRIME + ($sortField == null ? 43 : $sortField.hashCode());
        final Object $sortType = this.getSortType();
        result = result * PRIME + ($sortType == null ? 43 : $sortType.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $searchCondition = this.getSearchCondition();
        result = result * PRIME + ($searchCondition == null ? 43 : $searchCondition.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BaseSearchBo(shId=" + this.getShId() + ", sortField=" + this.getSortField() + ", sortType=" + this.getSortType() + ", keyword=" + this.getKeyword() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", searchCondition=" + this.getSearchCondition() + ", ids=" + this.getIds() + ")";
    }
}
