package com.shy.open.ai.dto;

import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.util.MobileCoverUtil;
import java.util.Date;

/**
 * 开放接口「我的待办」列表项，字段与 Console 待办列表（待处理）展示列一致，省略 processUserBo 等大对象。
 */
public class AiProcessTodoItemVo {
    private Long id;
    private Integer processType;
    private String processTypeShow;
    private Long applyUser;
    private String applyUserName;
    private String applyUserJobName;
    private String applyUserMobile;
    private String applyUserCompany;
    private String applySubject;
    private Date createTime;
    private String nodeName;
    private Integer processStatus;
    private String processStatusShow;
    private Boolean canRollback;

    public static AiProcessTodoItemVo from(ProcessToDoVo vo) {
        if (vo == null) {
            return null;
        }
        AiProcessTodoItemVo t = new AiProcessTodoItemVo();
        t.setId(vo.getId());
        t.setProcessType(vo.getProcessType());
        t.setProcessTypeShow(vo.getProcessTypeShow());
        t.setApplyUser(vo.getApplyUser());
        t.setApplyUserName(vo.getApplyUserName());
        t.setApplyUserJobName(vo.getApplyUserJobName());
        t.setApplyUserMobile(MobileCoverUtil.coverMobile(vo.getApplyUserMobile()));
        t.setApplyUserCompany(vo.getApplyUserCompany());
        t.setApplySubject(vo.getApplySubject());
        t.setCreateTime(vo.getCreateTime());
        t.setNodeName(vo.getNodeName());
        t.setProcessStatus(vo.getProcessStatus());
        t.setProcessStatusShow(vo.getProcessStatusShow());
        t.setCanRollback(vo.getCanRollback());
        return t;
    }

    public AiProcessTodoItemVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public String getProcessTypeShow() {
        return this.processTypeShow;
    }

    public Long getApplyUser() {
        return this.applyUser;
    }

    public String getApplyUserName() {
        return this.applyUserName;
    }

    public String getApplyUserJobName() {
        return this.applyUserJobName;
    }

    public String getApplyUserMobile() {
        return this.applyUserMobile;
    }

    public String getApplyUserCompany() {
        return this.applyUserCompany;
    }

    public String getApplySubject() {
        return this.applySubject;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public String getProcessStatusShow() {
        return this.processStatusShow;
    }

    public Boolean getCanRollback() {
        return this.canRollback;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    public void setProcessTypeShow(final String processTypeShow) {
        this.processTypeShow = processTypeShow;
    }

    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public void setApplyUserJobName(final String applyUserJobName) {
        this.applyUserJobName = applyUserJobName;
    }

    public void setApplyUserMobile(final String applyUserMobile) {
        this.applyUserMobile = applyUserMobile;
    }

    public void setApplyUserCompany(final String applyUserCompany) {
        this.applyUserCompany = applyUserCompany;
    }

    public void setApplySubject(final String applySubject) {
        this.applySubject = applySubject;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setProcessStatusShow(final String processStatusShow) {
        this.processStatusShow = processStatusShow;
    }

    public void setCanRollback(final Boolean canRollback) {
        this.canRollback = canRollback;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiProcessTodoItemVo)) return false;
        final AiProcessTodoItemVo other = (AiProcessTodoItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$canRollback = this.getCanRollback();
        final Object other$canRollback = other.getCanRollback();
        if (this$canRollback == null ? other$canRollback != null : !this$canRollback.equals(other$canRollback)) return false;
        final Object this$processTypeShow = this.getProcessTypeShow();
        final Object other$processTypeShow = other.getProcessTypeShow();
        if (this$processTypeShow == null ? other$processTypeShow != null : !this$processTypeShow.equals(other$processTypeShow)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyUserJobName = this.getApplyUserJobName();
        final Object other$applyUserJobName = other.getApplyUserJobName();
        if (this$applyUserJobName == null ? other$applyUserJobName != null : !this$applyUserJobName.equals(other$applyUserJobName)) return false;
        final Object this$applyUserMobile = this.getApplyUserMobile();
        final Object other$applyUserMobile = other.getApplyUserMobile();
        if (this$applyUserMobile == null ? other$applyUserMobile != null : !this$applyUserMobile.equals(other$applyUserMobile)) return false;
        final Object this$applyUserCompany = this.getApplyUserCompany();
        final Object other$applyUserCompany = other.getApplyUserCompany();
        if (this$applyUserCompany == null ? other$applyUserCompany != null : !this$applyUserCompany.equals(other$applyUserCompany)) return false;
        final Object this$applySubject = this.getApplySubject();
        final Object other$applySubject = other.getApplySubject();
        if (this$applySubject == null ? other$applySubject != null : !this$applySubject.equals(other$applySubject)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$processStatusShow = this.getProcessStatusShow();
        final Object other$processStatusShow = other.getProcessStatusShow();
        if (this$processStatusShow == null ? other$processStatusShow != null : !this$processStatusShow.equals(other$processStatusShow)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiProcessTodoItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $canRollback = this.getCanRollback();
        result = result * PRIME + ($canRollback == null ? 43 : $canRollback.hashCode());
        final Object $processTypeShow = this.getProcessTypeShow();
        result = result * PRIME + ($processTypeShow == null ? 43 : $processTypeShow.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyUserJobName = this.getApplyUserJobName();
        result = result * PRIME + ($applyUserJobName == null ? 43 : $applyUserJobName.hashCode());
        final Object $applyUserMobile = this.getApplyUserMobile();
        result = result * PRIME + ($applyUserMobile == null ? 43 : $applyUserMobile.hashCode());
        final Object $applyUserCompany = this.getApplyUserCompany();
        result = result * PRIME + ($applyUserCompany == null ? 43 : $applyUserCompany.hashCode());
        final Object $applySubject = this.getApplySubject();
        result = result * PRIME + ($applySubject == null ? 43 : $applySubject.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $processStatusShow = this.getProcessStatusShow();
        result = result * PRIME + ($processStatusShow == null ? 43 : $processStatusShow.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiProcessTodoItemVo(id=" + this.getId() + ", processType=" + this.getProcessType() + ", processTypeShow=" + this.getProcessTypeShow() + ", applyUser=" + this.getApplyUser() + ", applyUserName=" + this.getApplyUserName() + ", applyUserJobName=" + this.getApplyUserJobName() + ", applyUserMobile=" + this.getApplyUserMobile() + ", applyUserCompany=" + this.getApplyUserCompany() + ", applySubject=" + this.getApplySubject() + ", createTime=" + this.getCreateTime() + ", nodeName=" + this.getNodeName() + ", processStatus=" + this.getProcessStatus() + ", processStatusShow=" + this.getProcessStatusShow() + ", canRollback=" + this.getCanRollback() + ")";
    }
}
