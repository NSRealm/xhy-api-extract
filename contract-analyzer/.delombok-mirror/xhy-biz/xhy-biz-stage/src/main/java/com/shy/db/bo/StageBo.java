package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 阶段配置整单保存入参（POST /admin/stage/save 的 stages 元素）：
 * id 为空 = 新增阶段；id 非空 = 改名/排序已有阶段。
 * <p>
 * 阶段与任务一次提交、同一事务落库（bug8090 二轮验收反馈后配置页只留一个「保存配置」入口），
 * 故 tasks 必填，见 {@link #tasks}。
 */
public class StageBo implements Serializable {
    /**
     * 阶段定义id；为空表示新增
     */
    private Long id;
    /**
     * 阶段名称（必填）
     */
    @NotBlank(message = "阶段名称不能为空！")
    private String stageName;
    /**
     * 排序号，越小越靠前；为空时按入参顺序补全
     */
    private Integer sort;
    /**
     * 该阶段的**完整**任务清单（必填，可空数组 = 该阶段暂无任务）：
     * id 为空 = 新增任务（后端自动建一张专属空表单）；
     * 未出现在清单里的旧任务视为删除，连同其专属表单同事务软删。
     * 字段缺失（null）后端直接报错，不做"跳过不维护"的容错 —— 否则调用方以为存了任务、实际什么都没做。
     */
    private List<StageTaskBo> tasks;
    private static final long serialVersionUID = 1L;

    public StageBo() {
    }

    /**
     * 阶段定义id；为空表示新增
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 阶段名称（必填）
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 排序号，越小越靠前；为空时按入参顺序补全
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 该阶段的**完整**任务清单（必填，可空数组 = 该阶段暂无任务）：
     * id 为空 = 新增任务（后端自动建一张专属空表单）；
     * 未出现在清单里的旧任务视为删除，连同其专属表单同事务软删。
     * 字段缺失（null）后端直接报错，不做"跳过不维护"的容错 —— 否则调用方以为存了任务、实际什么都没做。
     */
    public List<StageTaskBo> getTasks() {
        return this.tasks;
    }

    /**
     * 阶段定义id；为空表示新增
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 阶段名称（必填）
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 排序号，越小越靠前；为空时按入参顺序补全
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 该阶段的**完整**任务清单（必填，可空数组 = 该阶段暂无任务）：
     * id 为空 = 新增任务（后端自动建一张专属空表单）；
     * 未出现在清单里的旧任务视为删除，连同其专属表单同事务软删。
     * 字段缺失（null）后端直接报错，不做"跳过不维护"的容错 —— 否则调用方以为存了任务、实际什么都没做。
     */
    public void setTasks(final List<StageTaskBo> tasks) {
        this.tasks = tasks;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageBo)) return false;
        final StageBo other = (StageBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$tasks = this.getTasks();
        final Object other$tasks = other.getTasks();
        if (this$tasks == null ? other$tasks != null : !this$tasks.equals(other$tasks)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $tasks = this.getTasks();
        result = result * PRIME + ($tasks == null ? 43 : $tasks.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageBo(id=" + this.getId() + ", stageName=" + this.getStageName() + ", sort=" + this.getSort() + ", tasks=" + this.getTasks() + ")";
    }
}
