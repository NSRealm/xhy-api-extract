package com.shy.common.vo;

import com.shy.common.process.ProcessUserBo;
import java.util.Date;

/**
 * 专家查看分配给自己的申报记录数据传输类
 */
public class ExpertDeclareVo {
    /**
     * 申报ID
     */
    private Long declarationId;
    /**
     * 申报主题
     */
    private String title;
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 申报主体类型
     */
    private Integer declarationSubject;
    /**
     * 申报截止时间
     */
    private Date endTime;
    /**
     * 已评审数量
     */
    private Integer reviewNum;
    /**
     * 未评审数量
     */
    private Integer unReviewNum;
    private Long processId;
    private ProcessUserBo processUserBo;

    /**
     * 申报ID
     */
    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    /**
     * 申报主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 申报主体类型
     */
    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    /**
     * 申报截止时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 已评审数量
     */
    public void setReviewNum(final Integer reviewNum) {
        this.reviewNum = reviewNum;
    }

    /**
     * 未评审数量
     */
    public void setUnReviewNum(final Integer unReviewNum) {
        this.unReviewNum = unReviewNum;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    /**
     * 申报ID
     */
    public Long getDeclarationId() {
        return this.declarationId;
    }

    /**
     * 申报主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 申报主体类型
     */
    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    /**
     * 申报截止时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 已评审数量
     */
    public Integer getReviewNum() {
        return this.reviewNum;
    }

    /**
     * 未评审数量
     */
    public Integer getUnReviewNum() {
        return this.unReviewNum;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }
}
