package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
@TableName("xhy_web_fetch_record")
public class XhyWebFetchRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 商会易id
     */
    private Integer shId;
    /**
     * 文章类别序号
     */
    private Integer categorySn;
    private Date startTime;
    private Date endTime;
    /**
     * 当前爬取的数量
     */
    private Integer curNum;
    /**
     * 总共需要爬取的数量
     */
    private Integer totalNum;
    /**
     * 爬取状态：0爬取中、1完成、-1失败、-2中途取消
     */
    private Integer status;
    /**
     * 爬取参数
     */
    private String fetchParams;
    /**
     * 运行日志路径
     */
    private String logUrl;
    /**
     * 文章爬取统计信息(JSON格式)
     */
    private String statistics;
    private Date createTime;
    private Date updateTime;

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

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 当前爬取的数量
     */
    public Integer getCurNum() {
        return this.curNum;
    }

    /**
     * 总共需要爬取的数量
     */
    public Integer getTotalNum() {
        return this.totalNum;
    }

    /**
     * 爬取状态：0爬取中、1完成、-1失败、-2中途取消
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 爬取参数
     */
    public String getFetchParams() {
        return this.fetchParams;
    }

    /**
     * 运行日志路径
     */
    public String getLogUrl() {
        return this.logUrl;
    }

    /**
     * 文章爬取统计信息(JSON格式)
     */
    public String getStatistics() {
        return this.statistics;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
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

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 当前爬取的数量
     */
    public void setCurNum(final Integer curNum) {
        this.curNum = curNum;
    }

    /**
     * 总共需要爬取的数量
     */
    public void setTotalNum(final Integer totalNum) {
        this.totalNum = totalNum;
    }

    /**
     * 爬取状态：0爬取中、1完成、-1失败、-2中途取消
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 爬取参数
     */
    public void setFetchParams(final String fetchParams) {
        this.fetchParams = fetchParams;
    }

    /**
     * 运行日志路径
     */
    public void setLogUrl(final String logUrl) {
        this.logUrl = logUrl;
    }

    /**
     * 文章爬取统计信息(JSON格式)
     */
    public void setStatistics(final String statistics) {
        this.statistics = statistics;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
