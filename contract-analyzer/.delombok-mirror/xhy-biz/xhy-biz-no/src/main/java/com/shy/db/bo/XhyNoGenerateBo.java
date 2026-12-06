package com.shy.db.bo;

import com.shy.common.bo.FormFieldBo;
import com.shy.db.entity.XhyNoRule;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XhyNoGenerateBo {
    private Integer shId;
    private List<XhyNoRule> allFragments;
    private int inc = 1;
    /**
     * 分类ID
     */
    private Long tagId;
    /**
     * 职级
     */
    private Integer jobLevelId;
    /**
     * 分支机构id（0/空 = 总会）：任职编号「递增-按分支机构」分段据此定位各自的计数行
     */
    private Integer branchId;
    private List<FormFieldBo> formAnswers;
    private Boolean throwException = false;
    private boolean isUpdateIncr = true;
    /**
     * 是否对「通用递增」片段走**数据库原子分配**（并发安全取号）。
     * <p>
     * 默认 false = 保持旧行为（拼号用"读到的当前值 + inc"，游标由调用方决定何时推进）；
     * 开启后 {@code XhyNoServiceImpl.genNo} 会在拼号前对递增片段执行
     * {@code UPDATE xhy_no_rule SET current_value = current_value + inc}（独立短事务）并读回绝对值，
     * 从而并发下不会算出同一个号 —— 供会员编号（含批量补号）开启。
     */
    private boolean atomicAllocate = false;
    /**
     * 本次已原子分配到的值（片段 id → 分配值），供策略拼号使用；
     * 每次重新分配前需 clear（撞号跳号时会重新分配）。
     */
    private Map<Integer, Integer> allocatedValues = new HashMap<>();

    public XhyNoGenerateBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<XhyNoRule> getAllFragments() {
        return this.allFragments;
    }

    public int getInc() {
        return this.inc;
    }

    /**
     * 分类ID
     */
    public Long getTagId() {
        return this.tagId;
    }

    /**
     * 职级
     */
    public Integer getJobLevelId() {
        return this.jobLevelId;
    }

    /**
     * 分支机构id（0/空 = 总会）：任职编号「递增-按分支机构」分段据此定位各自的计数行
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public Boolean getThrowException() {
        return this.throwException;
    }

    public boolean isUpdateIncr() {
        return this.isUpdateIncr;
    }

    /**
     * 是否对「通用递增」片段走**数据库原子分配**（并发安全取号）。
     * <p>
     * 默认 false = 保持旧行为（拼号用"读到的当前值 + inc"，游标由调用方决定何时推进）；
     * 开启后 {@code XhyNoServiceImpl.genNo} 会在拼号前对递增片段执行
     * {@code UPDATE xhy_no_rule SET current_value = current_value + inc}（独立短事务）并读回绝对值，
     * 从而并发下不会算出同一个号 —— 供会员编号（含批量补号）开启。
     */
    public boolean isAtomicAllocate() {
        return this.atomicAllocate;
    }

    /**
     * 本次已原子分配到的值（片段 id → 分配值），供策略拼号使用；
     * 每次重新分配前需 clear（撞号跳号时会重新分配）。
     */
    public Map<Integer, Integer> getAllocatedValues() {
        return this.allocatedValues;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAllFragments(final List<XhyNoRule> allFragments) {
        this.allFragments = allFragments;
    }

    public void setInc(final int inc) {
        this.inc = inc;
    }

    /**
     * 分类ID
     */
    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    /**
     * 职级
     */
    public void setJobLevelId(final Integer jobLevelId) {
        this.jobLevelId = jobLevelId;
    }

    /**
     * 分支机构id（0/空 = 总会）：任职编号「递增-按分支机构」分段据此定位各自的计数行
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    public void setThrowException(final Boolean throwException) {
        this.throwException = throwException;
    }

    public void setUpdateIncr(final boolean isUpdateIncr) {
        this.isUpdateIncr = isUpdateIncr;
    }

    /**
     * 是否对「通用递增」片段走**数据库原子分配**（并发安全取号）。
     * <p>
     * 默认 false = 保持旧行为（拼号用"读到的当前值 + inc"，游标由调用方决定何时推进）；
     * 开启后 {@code XhyNoServiceImpl.genNo} 会在拼号前对递增片段执行
     * {@code UPDATE xhy_no_rule SET current_value = current_value + inc}（独立短事务）并读回绝对值，
     * 从而并发下不会算出同一个号 —— 供会员编号（含批量补号）开启。
     */
    public void setAtomicAllocate(final boolean atomicAllocate) {
        this.atomicAllocate = atomicAllocate;
    }

    /**
     * 本次已原子分配到的值（片段 id → 分配值），供策略拼号使用；
     * 每次重新分配前需 clear（撞号跳号时会重新分配）。
     */
    public void setAllocatedValues(final Map<Integer, Integer> allocatedValues) {
        this.allocatedValues = allocatedValues;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyNoGenerateBo)) return false;
        final XhyNoGenerateBo other = (XhyNoGenerateBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getInc() != other.getInc()) return false;
        if (this.isUpdateIncr() != other.isUpdateIncr()) return false;
        if (this.isAtomicAllocate() != other.isAtomicAllocate()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$jobLevelId = this.getJobLevelId();
        final Object other$jobLevelId = other.getJobLevelId();
        if (this$jobLevelId == null ? other$jobLevelId != null : !this$jobLevelId.equals(other$jobLevelId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$throwException = this.getThrowException();
        final Object other$throwException = other.getThrowException();
        if (this$throwException == null ? other$throwException != null : !this$throwException.equals(other$throwException)) return false;
        final Object this$allFragments = this.getAllFragments();
        final Object other$allFragments = other.getAllFragments();
        if (this$allFragments == null ? other$allFragments != null : !this$allFragments.equals(other$allFragments)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$allocatedValues = this.getAllocatedValues();
        final Object other$allocatedValues = other.getAllocatedValues();
        if (this$allocatedValues == null ? other$allocatedValues != null : !this$allocatedValues.equals(other$allocatedValues)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyNoGenerateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getInc();
        result = result * PRIME + (this.isUpdateIncr() ? 79 : 97);
        result = result * PRIME + (this.isAtomicAllocate() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $jobLevelId = this.getJobLevelId();
        result = result * PRIME + ($jobLevelId == null ? 43 : $jobLevelId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $throwException = this.getThrowException();
        result = result * PRIME + ($throwException == null ? 43 : $throwException.hashCode());
        final Object $allFragments = this.getAllFragments();
        result = result * PRIME + ($allFragments == null ? 43 : $allFragments.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $allocatedValues = this.getAllocatedValues();
        result = result * PRIME + ($allocatedValues == null ? 43 : $allocatedValues.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyNoGenerateBo(shId=" + this.getShId() + ", allFragments=" + this.getAllFragments() + ", inc=" + this.getInc() + ", tagId=" + this.getTagId() + ", jobLevelId=" + this.getJobLevelId() + ", branchId=" + this.getBranchId() + ", formAnswers=" + this.getFormAnswers() + ", throwException=" + this.getThrowException() + ", isUpdateIncr=" + this.isUpdateIncr() + ", atomicAllocate=" + this.isAtomicAllocate() + ", allocatedValues=" + this.getAllocatedValues() + ")";
    }
}
