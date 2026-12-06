package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量生成证书的单批结果。
 * <p>
 * bug 7459：候选集是「无证书 或 证书未颁发」的记录，按主体 id 排序取固定上限。
 * 未颁发记录补齐后会再次进入候选，若不推进游标，前面满额未颁发时后面的记录永远生成不出来；
 * 因此本批返回游标（lastId）与 hasMore，由调用方连续调用直到 hasMore = false，
 * 一轮跑完后游标归零，下一轮重新查验补齐（保留原有「反复补齐」语义）。
 */
public class BatchCreateCertResultBo {
    /**
     * 本批处理的记录明细：仅供服务内部后续动作（生成小程序码、回写 mcId）使用，不返回前端
     */
    @JsonIgnore
    private List<BatchCreateCertBo> records = new ArrayList<>();
    /**
     * 本批处理条数
     */
    private int totalNum;
    /**
     * 本批新建证书数
     */
    private int createdNum;
    /**
     * 本批更新（补齐）证书数
     */
    private int updatedNum;
    /**
     * 本批处理后仍为待颁发的数量：证书模板必填字段未齐，补齐后重跑即可转已颁发
     */
    private int unawardedNum;
    /**
     * 本批处理到的最大主体 id（游标，下一批从该 id 之后继续）
     */
    private Long lastId;
    /**
     * 是否还有下一批待处理记录
     */
    private boolean hasMore;

    public BatchCreateCertResultBo() {
    }

    /**
     * 本批处理的记录明细：仅供服务内部后续动作（生成小程序码、回写 mcId）使用，不返回前端
     */
    public List<BatchCreateCertBo> getRecords() {
        return this.records;
    }

    /**
     * 本批处理条数
     */
    public int getTotalNum() {
        return this.totalNum;
    }

    /**
     * 本批新建证书数
     */
    public int getCreatedNum() {
        return this.createdNum;
    }

    /**
     * 本批更新（补齐）证书数
     */
    public int getUpdatedNum() {
        return this.updatedNum;
    }

    /**
     * 本批处理后仍为待颁发的数量：证书模板必填字段未齐，补齐后重跑即可转已颁发
     */
    public int getUnawardedNum() {
        return this.unawardedNum;
    }

    /**
     * 本批处理到的最大主体 id（游标，下一批从该 id 之后继续）
     */
    public Long getLastId() {
        return this.lastId;
    }

    /**
     * 是否还有下一批待处理记录
     */
    public boolean isHasMore() {
        return this.hasMore;
    }

    /**
     * 本批处理的记录明细：仅供服务内部后续动作（生成小程序码、回写 mcId）使用，不返回前端
     */
    @JsonIgnore
    public void setRecords(final List<BatchCreateCertBo> records) {
        this.records = records;
    }

    /**
     * 本批处理条数
     */
    public void setTotalNum(final int totalNum) {
        this.totalNum = totalNum;
    }

    /**
     * 本批新建证书数
     */
    public void setCreatedNum(final int createdNum) {
        this.createdNum = createdNum;
    }

    /**
     * 本批更新（补齐）证书数
     */
    public void setUpdatedNum(final int updatedNum) {
        this.updatedNum = updatedNum;
    }

    /**
     * 本批处理后仍为待颁发的数量：证书模板必填字段未齐，补齐后重跑即可转已颁发
     */
    public void setUnawardedNum(final int unawardedNum) {
        this.unawardedNum = unawardedNum;
    }

    /**
     * 本批处理到的最大主体 id（游标，下一批从该 id 之后继续）
     */
    public void setLastId(final Long lastId) {
        this.lastId = lastId;
    }

    /**
     * 是否还有下一批待处理记录
     */
    public void setHasMore(final boolean hasMore) {
        this.hasMore = hasMore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchCreateCertResultBo)) return false;
        final BatchCreateCertResultBo other = (BatchCreateCertResultBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getTotalNum() != other.getTotalNum()) return false;
        if (this.getCreatedNum() != other.getCreatedNum()) return false;
        if (this.getUpdatedNum() != other.getUpdatedNum()) return false;
        if (this.getUnawardedNum() != other.getUnawardedNum()) return false;
        if (this.isHasMore() != other.isHasMore()) return false;
        final Object this$lastId = this.getLastId();
        final Object other$lastId = other.getLastId();
        if (this$lastId == null ? other$lastId != null : !this$lastId.equals(other$lastId)) return false;
        final Object this$records = this.getRecords();
        final Object other$records = other.getRecords();
        if (this$records == null ? other$records != null : !this$records.equals(other$records)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchCreateCertResultBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getTotalNum();
        result = result * PRIME + this.getCreatedNum();
        result = result * PRIME + this.getUpdatedNum();
        result = result * PRIME + this.getUnawardedNum();
        result = result * PRIME + (this.isHasMore() ? 79 : 97);
        final Object $lastId = this.getLastId();
        result = result * PRIME + ($lastId == null ? 43 : $lastId.hashCode());
        final Object $records = this.getRecords();
        result = result * PRIME + ($records == null ? 43 : $records.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchCreateCertResultBo(records=" + this.getRecords() + ", totalNum=" + this.getTotalNum() + ", createdNum=" + this.getCreatedNum() + ", updatedNum=" + this.getUpdatedNum() + ", unawardedNum=" + this.getUnawardedNum() + ", lastId=" + this.getLastId() + ", hasMore=" + this.isHasMore() + ")";
    }
}
