package com.shy.db.notice;

import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.util.ReflectUtils;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * @author lxl
 * @Description 通知参数
 * @createTime 2023年10月17日 16:31:00
 */
public class VarReplaceBo {
    private String link;
    private String username;
    private String chamberName;
    private String companyName;
    private String jobName;
    private String activityName;
    private String tableName;
    private String groupNo;
    private String auditResult;
    private String committer;
    private String realPay;
    private String needPay;
    private String reason;
    @ReflectIgnore
    private String content;
    private String webUrl;
    private String title;
    /**
     * 消息携带参数 拼接在路径上
     */
    private Map<String, String> params;

    public String formatContent() {
        Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
        return replaceVariables(content, fieldValueMap);
    }

    public String formatContent(String content) {
        Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(this);
        return replaceVariables(content, fieldValueMap);
    }

    private String replaceVariables(String input, Map<String, String> variables) {
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String regex = Pattern.quote("#{" + entry.getKey() + "}");
            input = Pattern.compile(regex).matcher(input).replaceAll(entry.getValue());
        }
        return input;
    }

    VarReplaceBo(final String link, final String username, final String chamberName, final String companyName, final String jobName, final String activityName, final String tableName, final String groupNo, final String auditResult, final String committer, final String realPay, final String needPay, final String reason, final String content, final String webUrl, final String title, final Map<String, String> params) {
        this.link = link;
        this.username = username;
        this.chamberName = chamberName;
        this.companyName = companyName;
        this.jobName = jobName;
        this.activityName = activityName;
        this.tableName = tableName;
        this.groupNo = groupNo;
        this.auditResult = auditResult;
        this.committer = committer;
        this.realPay = realPay;
        this.needPay = needPay;
        this.reason = reason;
        this.content = content;
        this.webUrl = webUrl;
        this.title = title;
        this.params = params;
    }


    public static class VarReplaceBoBuilder {
        private String link;
        private String username;
        private String chamberName;
        private String companyName;
        private String jobName;
        private String activityName;
        private String tableName;
        private String groupNo;
        private String auditResult;
        private String committer;
        private String realPay;
        private String needPay;
        private String reason;
        private String content;
        private String webUrl;
        private String title;
        private Map<String, String> params;

        VarReplaceBoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder link(final String link) {
            this.link = link;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder username(final String username) {
            this.username = username;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder chamberName(final String chamberName) {
            this.chamberName = chamberName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder companyName(final String companyName) {
            this.companyName = companyName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder jobName(final String jobName) {
            this.jobName = jobName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder activityName(final String activityName) {
            this.activityName = activityName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder tableName(final String tableName) {
            this.tableName = tableName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder groupNo(final String groupNo) {
            this.groupNo = groupNo;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder auditResult(final String auditResult) {
            this.auditResult = auditResult;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder committer(final String committer) {
            this.committer = committer;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder realPay(final String realPay) {
            this.realPay = realPay;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder needPay(final String needPay) {
            this.needPay = needPay;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder content(final String content) {
            this.content = content;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder webUrl(final String webUrl) {
            this.webUrl = webUrl;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder title(final String title) {
            this.title = title;
            return this;
        }

        /**
         * 消息携带参数 拼接在路径上
         * @return {@code this}.
         */
        public VarReplaceBo.VarReplaceBoBuilder params(final Map<String, String> params) {
            this.params = params;
            return this;
        }

        public VarReplaceBo build() {
            return new VarReplaceBo(this.link, this.username, this.chamberName, this.companyName, this.jobName, this.activityName, this.tableName, this.groupNo, this.auditResult, this.committer, this.realPay, this.needPay, this.reason, this.content, this.webUrl, this.title, this.params);
        }

        @Override
        public String toString() {
            return "VarReplaceBo.VarReplaceBoBuilder(link=" + this.link + ", username=" + this.username + ", chamberName=" + this.chamberName + ", companyName=" + this.companyName + ", jobName=" + this.jobName + ", activityName=" + this.activityName + ", tableName=" + this.tableName + ", groupNo=" + this.groupNo + ", auditResult=" + this.auditResult + ", committer=" + this.committer + ", realPay=" + this.realPay + ", needPay=" + this.needPay + ", reason=" + this.reason + ", content=" + this.content + ", webUrl=" + this.webUrl + ", title=" + this.title + ", params=" + this.params + ")";
        }
    }

    public static VarReplaceBo.VarReplaceBoBuilder builder() {
        return new VarReplaceBo.VarReplaceBoBuilder();
    }

    public String getLink() {
        return this.link;
    }

    public String getUsername() {
        return this.username;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getActivityName() {
        return this.activityName;
    }

    public String getTableName() {
        return this.tableName;
    }

    public String getGroupNo() {
        return this.groupNo;
    }

    public String getAuditResult() {
        return this.auditResult;
    }

    public String getCommitter() {
        return this.committer;
    }

    public String getRealPay() {
        return this.realPay;
    }

    public String getNeedPay() {
        return this.needPay;
    }

    public String getReason() {
        return this.reason;
    }

    public String getContent() {
        return this.content;
    }

    public String getWebUrl() {
        return this.webUrl;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 消息携带参数 拼接在路径上
     */
    public Map<String, String> getParams() {
        return this.params;
    }

    public void setLink(final String link) {
        this.link = link;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setActivityName(final String activityName) {
        this.activityName = activityName;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    public void setAuditResult(final String auditResult) {
        this.auditResult = auditResult;
    }

    public void setCommitter(final String committer) {
        this.committer = committer;
    }

    public void setRealPay(final String realPay) {
        this.realPay = realPay;
    }

    public void setNeedPay(final String needPay) {
        this.needPay = needPay;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setWebUrl(final String webUrl) {
        this.webUrl = webUrl;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 消息携带参数 拼接在路径上
     */
    public void setParams(final Map<String, String> params) {
        this.params = params;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VarReplaceBo)) return false;
        final VarReplaceBo other = (VarReplaceBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$link = this.getLink();
        final Object other$link = other.getLink();
        if (this$link == null ? other$link != null : !this$link.equals(other$link)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$activityName = this.getActivityName();
        final Object other$activityName = other.getActivityName();
        if (this$activityName == null ? other$activityName != null : !this$activityName.equals(other$activityName)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$groupNo = this.getGroupNo();
        final Object other$groupNo = other.getGroupNo();
        if (this$groupNo == null ? other$groupNo != null : !this$groupNo.equals(other$groupNo)) return false;
        final Object this$auditResult = this.getAuditResult();
        final Object other$auditResult = other.getAuditResult();
        if (this$auditResult == null ? other$auditResult != null : !this$auditResult.equals(other$auditResult)) return false;
        final Object this$committer = this.getCommitter();
        final Object other$committer = other.getCommitter();
        if (this$committer == null ? other$committer != null : !this$committer.equals(other$committer)) return false;
        final Object this$realPay = this.getRealPay();
        final Object other$realPay = other.getRealPay();
        if (this$realPay == null ? other$realPay != null : !this$realPay.equals(other$realPay)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$webUrl = this.getWebUrl();
        final Object other$webUrl = other.getWebUrl();
        if (this$webUrl == null ? other$webUrl != null : !this$webUrl.equals(other$webUrl)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$params = this.getParams();
        final Object other$params = other.getParams();
        if (this$params == null ? other$params != null : !this$params.equals(other$params)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VarReplaceBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $link = this.getLink();
        result = result * PRIME + ($link == null ? 43 : $link.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $activityName = this.getActivityName();
        result = result * PRIME + ($activityName == null ? 43 : $activityName.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $groupNo = this.getGroupNo();
        result = result * PRIME + ($groupNo == null ? 43 : $groupNo.hashCode());
        final Object $auditResult = this.getAuditResult();
        result = result * PRIME + ($auditResult == null ? 43 : $auditResult.hashCode());
        final Object $committer = this.getCommitter();
        result = result * PRIME + ($committer == null ? 43 : $committer.hashCode());
        final Object $realPay = this.getRealPay();
        result = result * PRIME + ($realPay == null ? 43 : $realPay.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $webUrl = this.getWebUrl();
        result = result * PRIME + ($webUrl == null ? 43 : $webUrl.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $params = this.getParams();
        result = result * PRIME + ($params == null ? 43 : $params.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VarReplaceBo(link=" + this.getLink() + ", username=" + this.getUsername() + ", chamberName=" + this.getChamberName() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", activityName=" + this.getActivityName() + ", tableName=" + this.getTableName() + ", groupNo=" + this.getGroupNo() + ", auditResult=" + this.getAuditResult() + ", committer=" + this.getCommitter() + ", realPay=" + this.getRealPay() + ", needPay=" + this.getNeedPay() + ", reason=" + this.getReason() + ", content=" + this.getContent() + ", webUrl=" + this.getWebUrl() + ", title=" + this.getTitle() + ", params=" + this.getParams() + ")";
    }
}
