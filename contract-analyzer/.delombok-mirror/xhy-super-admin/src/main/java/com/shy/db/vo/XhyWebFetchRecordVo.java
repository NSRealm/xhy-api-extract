package com.shy.db.vo;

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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getCategorySn() {
        return categorySn;
    }

    public void setCategorySn(Integer categorySn) {
        this.categorySn = categorySn;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Short getCurNum() {
        return curNum;
    }

    public void setCurNum(Short curNum) {
        this.curNum = curNum;
    }

    public Short getTotalNum() {
        return totalNum;
    }

    public void setTotalNum(Short totalNum) {
        this.totalNum = totalNum;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public String getLogUrl() {
        return logUrl;
    }

    public void setLogUrl(String logUrl) {
        this.logUrl = logUrl;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getShName() {
        return shName;
    }

    public void setShName(String shName) {
        this.shName = shName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getStatistics() {
        return statistics;
    }

    public void setStatistics(String statistics) {
        this.statistics = statistics;
    }

    public String getFetchParams() {
        return fetchParams;
    }

    public void setFetchParams(String fetchParams) {
        this.fetchParams = fetchParams;
    }
}
