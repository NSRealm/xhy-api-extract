package com.declare.entity.common;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

public class XhyPage<T> extends Page<T> {
    public XhyPage() {
    }

    public XhyPage(long current, long size) {
        super(current, size);
    }

    public XhyPage(XhyPage page, List<T> records) {
        BeanUtil.copyProperties(page, this);
        this.setRecords(records);
        this.setList(records);
    }

    /**
     * 协会是否启用分支。小程序和 MMS 申报列表据此决定是否展示所属。
     */
    private Boolean haveBranch;
    private Integer allNum;
    private Integer doneNum;
    /**
     * 已正式提交记录数量，草稿不计入。
     */
    private Integer submittedNum;
    /**
     * 草稿记录数量。
     */
    private Integer draftNum;
    private Integer todoNum;
    protected List<T> list;

    public static XhyPage<XhyProjectDeclareRecordBo> empty() {
        return new XhyPage<>();
    }

    public List<T> getList() {
        return records;
    }

    @JsonIgnore
    public List<T> getRecords() {
        return records;
    }

    /**
     * 根据已有数据 构造分页对象
     */
    public static <T> XhyPage<T> buildPage(List<T> records, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1 || pageSize == null || pageSize < 0) {
            return new XhyPage<>();
        }
        if (records == null || records.isEmpty()) {
            return new XhyPage<>(pageNum, pageSize);
        }
        if (records.size() < (pageNum - 1) * pageSize) {
            XhyPage<T> page = new XhyPage<>(pageNum, pageSize);
            page.setTotal(records.size());
            return page;
        }
        //构造page
        XhyPage<T> page = new XhyPage<>(pageNum, pageSize);
        page.setTotal(records.size());
        //获取当前记录list
        List<T> curRecords = new ArrayList<>();
        for (int i = (pageNum - 1) * pageSize; i < records.size() && i < pageNum * pageSize; i++) {
            curRecords.add(records.get(i));
        }
        page.setRecords(curRecords);
        return page;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPage)) return false;
        final XhyPage<?> other = (XhyPage<?>) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$haveBranch = this.getHaveBranch();
        final Object other$haveBranch = other.getHaveBranch();
        if (this$haveBranch == null ? other$haveBranch != null : !this$haveBranch.equals(other$haveBranch)) return false;
        final Object this$allNum = this.getAllNum();
        final Object other$allNum = other.getAllNum();
        if (this$allNum == null ? other$allNum != null : !this$allNum.equals(other$allNum)) return false;
        final Object this$doneNum = this.getDoneNum();
        final Object other$doneNum = other.getDoneNum();
        if (this$doneNum == null ? other$doneNum != null : !this$doneNum.equals(other$doneNum)) return false;
        final Object this$submittedNum = this.getSubmittedNum();
        final Object other$submittedNum = other.getSubmittedNum();
        if (this$submittedNum == null ? other$submittedNum != null : !this$submittedNum.equals(other$submittedNum)) return false;
        final Object this$draftNum = this.getDraftNum();
        final Object other$draftNum = other.getDraftNum();
        if (this$draftNum == null ? other$draftNum != null : !this$draftNum.equals(other$draftNum)) return false;
        final Object this$todoNum = this.getTodoNum();
        final Object other$todoNum = other.getTodoNum();
        if (this$todoNum == null ? other$todoNum != null : !this$todoNum.equals(other$todoNum)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $haveBranch = this.getHaveBranch();
        result = result * PRIME + ($haveBranch == null ? 43 : $haveBranch.hashCode());
        final Object $allNum = this.getAllNum();
        result = result * PRIME + ($allNum == null ? 43 : $allNum.hashCode());
        final Object $doneNum = this.getDoneNum();
        result = result * PRIME + ($doneNum == null ? 43 : $doneNum.hashCode());
        final Object $submittedNum = this.getSubmittedNum();
        result = result * PRIME + ($submittedNum == null ? 43 : $submittedNum.hashCode());
        final Object $draftNum = this.getDraftNum();
        result = result * PRIME + ($draftNum == null ? 43 : $draftNum.hashCode());
        final Object $todoNum = this.getTodoNum();
        result = result * PRIME + ($todoNum == null ? 43 : $todoNum.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    /**
     * 协会是否启用分支。小程序和 MMS 申报列表据此决定是否展示所属。
     */
    public Boolean getHaveBranch() {
        return this.haveBranch;
    }

    public Integer getAllNum() {
        return this.allNum;
    }

    public Integer getDoneNum() {
        return this.doneNum;
    }

    /**
     * 已正式提交记录数量，草稿不计入。
     */
    public Integer getSubmittedNum() {
        return this.submittedNum;
    }

    /**
     * 草稿记录数量。
     */
    public Integer getDraftNum() {
        return this.draftNum;
    }

    public Integer getTodoNum() {
        return this.todoNum;
    }

    /**
     * 协会是否启用分支。小程序和 MMS 申报列表据此决定是否展示所属。
     */
    public void setHaveBranch(final Boolean haveBranch) {
        this.haveBranch = haveBranch;
    }

    public void setAllNum(final Integer allNum) {
        this.allNum = allNum;
    }

    public void setDoneNum(final Integer doneNum) {
        this.doneNum = doneNum;
    }

    /**
     * 已正式提交记录数量，草稿不计入。
     */
    public void setSubmittedNum(final Integer submittedNum) {
        this.submittedNum = submittedNum;
    }

    /**
     * 草稿记录数量。
     */
    public void setDraftNum(final Integer draftNum) {
        this.draftNum = draftNum;
    }

    public void setTodoNum(final Integer todoNum) {
        this.todoNum = todoNum;
    }

    public void setList(final List<T> list) {
        this.list = list;
    }

    @Override
    public String toString() {
        return "XhyPage(haveBranch=" + this.getHaveBranch() + ", allNum=" + this.getAllNum() + ", doneNum=" + this.getDoneNum() + ", submittedNum=" + this.getSubmittedNum() + ", draftNum=" + this.getDraftNum() + ", todoNum=" + this.getTodoNum() + ", list=" + this.getList() + ")";
    }
}
