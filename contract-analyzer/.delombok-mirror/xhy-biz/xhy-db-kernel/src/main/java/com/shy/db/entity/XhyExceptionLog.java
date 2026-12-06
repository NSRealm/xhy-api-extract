package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 异常日志表
 */
@Table(name = "xhy_exception_log")
@Schema(description = "异常日志表")
public class XhyExceptionLog {
    /**
     * 主键ID
     */
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;
    /**
     * 日志级别（如ERROR、WARN、INFO等）
     */
    @Column(name = "log_level")
    @Schema(description = "日志级别")
    @NotNull(groups = Valid.Create.class, message = "日志级别不能为空")
    private String logLevel;
    /**
     * 异常类型
     */
    @Column(name = "exception_type")
    @Schema(description = "异常类型")
    @NotNull(groups = Valid.Create.class, message = "异常类型不能为空")
    private String exceptionType;
    /**
     * 业务关联id
     */
    @Column(name = "ref_id")
    @Schema(description = "业务关联id")
    private Long refId;
    /**
     * 异常信息
     */
    @Column(name = "message")
    @Schema(description = "异常信息")
    @NotNull(groups = Valid.Create.class, message = "异常信息不能为空")
    private String message;
    /**
     * 请求URL
     */
    @Column(name = "request_url")
    @Schema(description = "请求URL")
    private String requestUrl;
    /**
     * 请求参数
     */
    @Column(name = "request_params")
    @Schema(description = "请求参数")
    private String requestParams;
    /**
     * 客户端参数
     */
    @Column(name = "client_params")
    @Schema(description = "客户端参数")
    private String clientParams;
    /**
     * 协会ID
     */
    @Column(name = "sh_id")
    @Schema(description = "协会ID")
    private Integer shId;
    /**
     * 用户ID
     */
    @Column(name = "user_id")
    @Schema(description = "用户ID")
    private Long userId;
    /**
     * 单位ID
     */
    @Column(name = "company_id")
    @Schema(description = "单位ID")
    private Long companyId;
    /**
     * 会员ID
     */
    @Column(name = "member_id")
    @Schema(description = "会员ID")
    private Long memberId;
    /**
     * IP地址
     */
    @Column(name = "ip_address")
    @Schema(description = "IP地址")
    private String ipAddress;
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;

    public String getMessage() {
        return message == null ? "" : message;
    }

    public String getRequestUrl() {
        return requestUrl == null ? "" : requestUrl;
    }

    public String getExceptionType() {
        return exceptionType == null ? "" : exceptionType;
    }

    public XhyExceptionLog() {
    }

    /**
     * 主键ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 日志级别（如ERROR、WARN、INFO等）
     */
    public String getLogLevel() {
        return this.logLevel;
    }

    /**
     * 业务关联id
     */
    public Long getRefId() {
        return this.refId;
    }

    /**
     * 请求参数
     */
    public String getRequestParams() {
        return this.requestParams;
    }

    /**
     * 客户端参数
     */
    public String getClientParams() {
        return this.clientParams;
    }

    /**
     * 协会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 单位ID
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 会员ID
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * IP地址
     */
    public String getIpAddress() {
        return this.ipAddress;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 主键ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 日志级别（如ERROR、WARN、INFO等）
     */
    public void setLogLevel(final String logLevel) {
        this.logLevel = logLevel;
    }

    /**
     * 异常类型
     */
    public void setExceptionType(final String exceptionType) {
        this.exceptionType = exceptionType;
    }

    /**
     * 业务关联id
     */
    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    /**
     * 异常信息
     */
    public void setMessage(final String message) {
        this.message = message;
    }

    /**
     * 请求URL
     */
    public void setRequestUrl(final String requestUrl) {
        this.requestUrl = requestUrl;
    }

    /**
     * 请求参数
     */
    public void setRequestParams(final String requestParams) {
        this.requestParams = requestParams;
    }

    /**
     * 客户端参数
     */
    public void setClientParams(final String clientParams) {
        this.clientParams = clientParams;
    }

    /**
     * 协会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 单位ID
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 会员ID
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * IP地址
     */
    public void setIpAddress(final String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyExceptionLog)) return false;
        final XhyExceptionLog other = (XhyExceptionLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$logLevel = this.getLogLevel();
        final Object other$logLevel = other.getLogLevel();
        if (this$logLevel == null ? other$logLevel != null : !this$logLevel.equals(other$logLevel)) return false;
        final Object this$exceptionType = this.getExceptionType();
        final Object other$exceptionType = other.getExceptionType();
        if (this$exceptionType == null ? other$exceptionType != null : !this$exceptionType.equals(other$exceptionType)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        final Object this$requestUrl = this.getRequestUrl();
        final Object other$requestUrl = other.getRequestUrl();
        if (this$requestUrl == null ? other$requestUrl != null : !this$requestUrl.equals(other$requestUrl)) return false;
        final Object this$requestParams = this.getRequestParams();
        final Object other$requestParams = other.getRequestParams();
        if (this$requestParams == null ? other$requestParams != null : !this$requestParams.equals(other$requestParams)) return false;
        final Object this$clientParams = this.getClientParams();
        final Object other$clientParams = other.getClientParams();
        if (this$clientParams == null ? other$clientParams != null : !this$clientParams.equals(other$clientParams)) return false;
        final Object this$ipAddress = this.getIpAddress();
        final Object other$ipAddress = other.getIpAddress();
        if (this$ipAddress == null ? other$ipAddress != null : !this$ipAddress.equals(other$ipAddress)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExceptionLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $logLevel = this.getLogLevel();
        result = result * PRIME + ($logLevel == null ? 43 : $logLevel.hashCode());
        final Object $exceptionType = this.getExceptionType();
        result = result * PRIME + ($exceptionType == null ? 43 : $exceptionType.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        final Object $requestUrl = this.getRequestUrl();
        result = result * PRIME + ($requestUrl == null ? 43 : $requestUrl.hashCode());
        final Object $requestParams = this.getRequestParams();
        result = result * PRIME + ($requestParams == null ? 43 : $requestParams.hashCode());
        final Object $clientParams = this.getClientParams();
        result = result * PRIME + ($clientParams == null ? 43 : $clientParams.hashCode());
        final Object $ipAddress = this.getIpAddress();
        result = result * PRIME + ($ipAddress == null ? 43 : $ipAddress.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExceptionLog(id=" + this.getId() + ", logLevel=" + this.getLogLevel() + ", exceptionType=" + this.getExceptionType() + ", refId=" + this.getRefId() + ", message=" + this.getMessage() + ", requestUrl=" + this.getRequestUrl() + ", requestParams=" + this.getRequestParams() + ", clientParams=" + this.getClientParams() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberId=" + this.getMemberId() + ", ipAddress=" + this.getIpAddress() + ", createTime=" + this.getCreateTime() + ")";
    }
}
