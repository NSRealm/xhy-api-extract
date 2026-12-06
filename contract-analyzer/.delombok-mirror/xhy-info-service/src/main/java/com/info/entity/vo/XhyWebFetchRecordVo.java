package com.info.entity.vo;

import java.util.Date;

public class XhyWebFetchRecordVo {
    private Integer id;
    /**
     * 商会易id
     */
    private Integer shId;
    /**
     * 文章类别序号
     */
    private Integer categorySn;
    private String fetchParams;
    private Date startTime;
    private Date endTime;
    /**
     * 当前爬取的数量
     */
    private Short curNum;
    /**
     * 总共需要爬取的数量
     */
    private Short totalNum;
    /**
     * 爬取状态：0爬取中、1完成、-1失败
     */
    private Byte status;
    /**
     * 运行日志路径
     */
    private String logUrl;
    private Date createTime;
    private Date updateTime;
    /**
     * 商协会名称
     */
    private String shName;
    /**
     * 栏目名称
     */
    private String categoryName;
    /**
     * 爬取成功失败统计信息
     */
    private String statistics;

    public XhyWebFetchRecordVo() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会易id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 文章类别序号
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getFetchParams() {
        return this.fetchParams;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 当前爬取的数量
     */
    public Short getCurNum() {
        return this.curNum;
    }

    /**
     * 总共需要爬取的数量
     */
    public Short getTotalNum() {
        return this.totalNum;
    }

    /**
     * 爬取状态：0爬取中、1完成、-1失败
     */
    public Byte getStatus() {
        return this.status;
    }

    /**
     * 运行日志路径
     */
    public String getLogUrl() {
        return this.logUrl;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 商协会名称
     */
    public String getShName() {
        return this.shName;
    }

    /**
     * 栏目名称
     */
    public String getCategoryName() {
        return this.categoryName;
    }

    /**
     * 爬取成功失败统计信息
     */
    public String getStatistics() {
        return this.statistics;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会易id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 文章类别序号
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setFetchParams(final String fetchParams) {
        this.fetchParams = fetchParams;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 当前爬取的数量
     */
    public void setCurNum(final Short curNum) {
        this.curNum = curNum;
    }

    /**
     * 总共需要爬取的数量
     */
    public void setTotalNum(final Short totalNum) {
        this.totalNum = totalNum;
    }

    /**
     * 爬取状态：0爬取中、1完成、-1失败
     */
    public void setStatus(final Byte status) {
        this.status = status;
    }

    /**
     * 运行日志路径
     */
    public void setLogUrl(final String logUrl) {
        this.logUrl = logUrl;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 商协会名称
     */
    public void setShName(final String shName) {
        this.shName = shName;
    }

    /**
     * 栏目名称
     */
    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 爬取成功失败统计信息
     */
    public void setStatistics(final String statistics) {
        this.statistics = statistics;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWebFetchRecordVo)) return false;
        final XhyWebFetchRecordVo other = (XhyWebFetchRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$curNum = this.getCurNum();
        final Object other$curNum = other.getCurNum();
        if (this$curNum == null ? other$curNum != null : !this$curNum.equals(other$curNum)) return false;
        final Object this$totalNum = this.getTotalNum();
        final Object other$totalNum = other.getTotalNum();
        if (this$totalNum == null ? other$totalNum != null : !this$totalNum.equals(other$totalNum)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$fetchParams = this.getFetchParams();
        final Object other$fetchParams = other.getFetchParams();
        if (this$fetchParams == null ? other$fetchParams != null : !this$fetchParams.equals(other$fetchParams)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$logUrl = this.getLogUrl();
        final Object other$logUrl = other.getLogUrl();
        if (this$logUrl == null ? other$logUrl != null : !this$logUrl.equals(other$logUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$shName = this.getShName();
        final Object other$shName = other.getShName();
        if (this$shName == null ? other$shName != null : !this$shName.equals(other$shName)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$statistics = this.getStatistics();
        final Object other$statistics = other.getStatistics();
        if (this$statistics == null ? other$statistics != null : !this$statistics.equals(other$statistics)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWebFetchRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $curNum = this.getCurNum();
        result = result * PRIME + ($curNum == null ? 43 : $curNum.hashCode());
        final Object $totalNum = this.getTotalNum();
        result = result * PRIME + ($totalNum == null ? 43 : $totalNum.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $fetchParams = this.getFetchParams();
        result = result * PRIME + ($fetchParams == null ? 43 : $fetchParams.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $logUrl = this.getLogUrl();
        result = result * PRIME + ($logUrl == null ? 43 : $logUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $shName = this.getShName();
        result = result * PRIME + ($shName == null ? 43 : $shName.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $statistics = this.getStatistics();
        result = result * PRIME + ($statistics == null ? 43 : $statistics.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWebFetchRecordVo(id=" + this.getId() + ", shId=" + this.getShId() + ", categorySn=" + this.getCategorySn() + ", fetchParams=" + this.getFetchParams() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", curNum=" + this.getCurNum() + ", totalNum=" + this.getTotalNum() + ", status=" + this.getStatus() + ", logUrl=" + this.getLogUrl() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", shName=" + this.getShName() + ", categoryName=" + this.getCategoryName() + ", statistics=" + this.getStatistics() + ")";
    }
}
