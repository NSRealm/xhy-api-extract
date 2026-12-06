package com.shy.db.vo;

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

/**
 * 异常日志列表 VO（超管后台「异常日志」页面浏览用）
 * <p>
 * 为什么单独建 VO 而不是直接返回 {@link com.shy.db.entity.XhyExceptionLog}：
 * ① 列表页禁止直接返回 Entity（分层规范）；
 * ② 该表 message 为 longtext，实测单行平均约 18KB（message 均 11.6KB、最大 45KB），
 * 列表只需展示摘要，完整堆栈走详情接口，避免单页响应被撑到百 KB 级。
 */
@Schema(description = "异常日志列表项")
public class ExceptionLogListVo {
    /**
     * 异常日志 id，即前端展示与排查用的 traceId
     */
    @Schema(description = "traceId")
    private Long id;
    /**
     * 日志级别
     */
    @Schema(description = "日志级别")
    private String logLevel;
    /**
     * 异常类型
     */
    @Schema(description = "异常类型")
    private String exceptionType;
    /**
     * 异常信息摘要（SQL 截断，非完整堆栈）
     */
    @Schema(description = "异常信息摘要")
    private String messageSummary;
    /**
     * 请求URL
     */
    @Schema(description = "请求URL")
    private String requestUrl;
    /**
     * 协会ID
     */
    @Schema(description = "协会ID")
    private Integer shId;
    /**
     * 协会名称（非数据库字段，由 Service 批量反查回填）
     */
    @Schema(description = "协会名称")
    private String shName;
    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;
    /**
     * 单位ID
     */
    @Schema(description = "单位ID")
    private Long companyId;
    /**
     * 会员ID
     */
    @Schema(description = "会员ID")
    private Long memberId;
    /**
     * IP地址
     */
    @Schema(description = "IP地址")
    private String ipAddress;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 创建时间展示串（yyyy-MM-dd HH:mm:ss）。
     * <p>
     * 注意：后端其实已经全局把 java.util.Date 格式化成这个格式了（xhy-common 的 LongToJsonConfig
     * 通过 Jackson2ObjectMapperBuilderCustomizer 调 dateFormat(...)），所以本 getter 与 createTime
     * 当前输出相同、属显式冗余。保留它的理由是让列表列的口径不绑死在全局配置上：
     * 全局格式日后若被调整，列表展示不会跟着变样。若不需要这层保险，可删掉本 getter，前端列直接用 createTime。
     * 用 hutool 的 DateUtil 而非 SimpleDateFormat：后者非线程安全。
     */
    @Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss）")
    public String getCreateTimeShow() {
        if (createTime == null) {
            return "";
        }
        return DateUtil.formatDateTime(createTime);
    }

    public ExceptionLogListVo() {
    }

    /**
     * 异常日志 id，即前端展示与排查用的 traceId
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 日志级别
     */
    public String getLogLevel() {
        return this.logLevel;
    }

    /**
     * 异常类型
     */
    public String getExceptionType() {
        return this.exceptionType;
    }

    /**
     * 异常信息摘要（SQL 截断，非完整堆栈）
     */
    public String getMessageSummary() {
        return this.messageSummary;
    }

    /**
     * 请求URL
     */
    public String getRequestUrl() {
        return this.requestUrl;
    }

    /**
     * 协会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 协会名称（非数据库字段，由 Service 批量反查回填）
     */
    public String getShName() {
        return this.shName;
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
     * 异常日志 id，即前端展示与排查用的 traceId
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 日志级别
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
     * 异常信息摘要（SQL 截断，非完整堆栈）
     */
    public void setMessageSummary(final String messageSummary) {
        this.messageSummary = messageSummary;
    }

    /**
     * 请求URL
     */
    public void setRequestUrl(final String requestUrl) {
        this.requestUrl = requestUrl;
    }

    /**
     * 协会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 协会名称（非数据库字段，由 Service 批量反查回填）
     */
    public void setShName(final String shName) {
        this.shName = shName;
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
        if (!(o instanceof ExceptionLogListVo)) return false;
        final ExceptionLogListVo other = (ExceptionLogListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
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
        final Object this$messageSummary = this.getMessageSummary();
        final Object other$messageSummary = other.getMessageSummary();
        if (this$messageSummary == null ? other$messageSummary != null : !this$messageSummary.equals(other$messageSummary)) return false;
        final Object this$requestUrl = this.getRequestUrl();
        final Object other$requestUrl = other.getRequestUrl();
        if (this$requestUrl == null ? other$requestUrl != null : !this$requestUrl.equals(other$requestUrl)) return false;
        final Object this$shName = this.getShName();
        final Object other$shName = other.getShName();
        if (this$shName == null ? other$shName != null : !this$shName.equals(other$shName)) return false;
        final Object this$ipAddress = this.getIpAddress();
        final Object other$ipAddress = other.getIpAddress();
        if (this$ipAddress == null ? other$ipAddress != null : !this$ipAddress.equals(other$ipAddress)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExceptionLogListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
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
        final Object $messageSummary = this.getMessageSummary();
        result = result * PRIME + ($messageSummary == null ? 43 : $messageSummary.hashCode());
        final Object $requestUrl = this.getRequestUrl();
        result = result * PRIME + ($requestUrl == null ? 43 : $requestUrl.hashCode());
        final Object $shName = this.getShName();
        result = result * PRIME + ($shName == null ? 43 : $shName.hashCode());
        final Object $ipAddress = this.getIpAddress();
        result = result * PRIME + ($ipAddress == null ? 43 : $ipAddress.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExceptionLogListVo(id=" + this.getId() + ", logLevel=" + this.getLogLevel() + ", exceptionType=" + this.getExceptionType() + ", messageSummary=" + this.getMessageSummary() + ", requestUrl=" + this.getRequestUrl() + ", shId=" + this.getShId() + ", shName=" + this.getShName() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberId=" + this.getMemberId() + ", ipAddress=" + this.getIpAddress() + ", createTime=" + this.getCreateTime() + ")";
    }
}
