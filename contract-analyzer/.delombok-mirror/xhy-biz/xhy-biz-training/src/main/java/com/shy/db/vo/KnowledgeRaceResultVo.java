package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import javax.persistence.Transient;
import java.util.Date;

public class KnowledgeRaceResultVo {
    /**
     * 主键
     */
    @ExcelIgnore
    private Long id;
    /**
     * 商会id
     */
    @ExcelIgnore
    private Integer shId;
    /**
     * 知识竞赛id
     */
    @ExcelIgnore
    private Long raceId;
    /**
     * 竞赛考试id
     */
    @ExcelIgnore
    private Long raceExaminationId;
    /**
     * 考试轮次排序号
     */
    @ExcelIgnore
    private Integer sortOrder;
    /**
     * 用户id
     */
    @ExcelIgnore
    private Long userId;
    /**
     * 逻辑删除
     */
    @ExcelIgnore
    private Boolean deleted;
    /**
     * 会员id
     */
    @ExcelIgnore
    private Long memberId;
    /**
     * 结果排名
     */
    @ExcelProperty("结果排名")
    private Integer rankNum;
    /**
     */
    @ExcelProperty("会员身份")
    private String jobName;
    /**
     * 姓名
     */
    @ExcelProperty("姓名")
    private String username;
    /**
     * 单位名称
     */
    @ExcelProperty("单位名称")
    private String companyName;
    /**
     * 单位职务
     */
    @ExcelProperty("单位职务")
    private String companyJob;
    /**
     * 联系方式
     */
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    @ExcelProperty("手机号")
    private String mobile;
    /**
     * 考试名称
     */
    @ExcelProperty("晋级比赛")
    private String examinationTitle;
    /**
     * 考试得分
     */
    @ExcelProperty("考试得分")
    private Double score;
    /**
     * 用时
     */
    @ExcelProperty("用时/秒")
    private Integer timeUsed;
    /**
     * 考试是否通过
     */
    @ExcelIgnore
    private Boolean pass;
    /**
     * 创建时间
     */
    @ExcelIgnore
    private Date createTime;
    /**
     * 更新时间
     */
    @ExcelProperty("竞赛时间")
    private Date updateTime;
    /**
     * 用户头像
     */
    @Transient
    @ExcelIgnore
    private String ownAvatar;

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 知识竞赛id
     */
    public void setRaceId(final Long raceId) {
        this.raceId = raceId;
    }

    /**
     * 竞赛考试id
     */
    public void setRaceExaminationId(final Long raceExaminationId) {
        this.raceExaminationId = raceExaminationId;
    }

    /**
     * 考试轮次排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 会员id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 结果排名
     */
    public void setRankNum(final Integer rankNum) {
        this.rankNum = rankNum;
    }

    /**
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 联系方式
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 考试名称
     */
    public void setExaminationTitle(final String examinationTitle) {
        this.examinationTitle = examinationTitle;
    }

    /**
     * 考试得分
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    /**
     * 用时
     */
    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    /**
     * 考试是否通过
     */
    public void setPass(final Boolean pass) {
        this.pass = pass;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 用户头像
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 知识竞赛id
     */
    public Long getRaceId() {
        return this.raceId;
    }

    /**
     * 竞赛考试id
     */
    public Long getRaceExaminationId() {
        return this.raceExaminationId;
    }

    /**
     * 考试轮次排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 会员id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 结果排名
     */
    public Integer getRankNum() {
        return this.rankNum;
    }

    /**
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 联系方式
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 考试名称
     */
    public String getExaminationTitle() {
        return this.examinationTitle;
    }

    /**
     * 考试得分
     */
    public Double getScore() {
        return this.score;
    }

    /**
     * 用时
     */
    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    /**
     * 考试是否通过
     */
    public Boolean getPass() {
        return this.pass;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 用户头像
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }
}
