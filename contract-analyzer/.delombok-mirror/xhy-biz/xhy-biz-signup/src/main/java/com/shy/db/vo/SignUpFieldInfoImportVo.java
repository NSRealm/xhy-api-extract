package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormAnswerItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 报名信息导入-行结果（预检与导入结果共用同一结构）。
 * 预检只填充校验结论（不落库），导入时复用同一份结论执行写入。
 *
 * @author lxl
 */
@Schema(description = "报名信息导入-行结果")
public class SignUpFieldInfoImportVo implements Serializable {
    @Schema(description = "excel 行号（含表头行，便于与文件对照）")
    private Integer rowNo;
    @Schema(description = "匹配方式：身份证 / 手机号")
    private String matchKeyType;
    @Schema(description = "用于匹配的键值")
    private String matchKey;
    @Schema(description = "是否匹配到报名记录")
    private Boolean matched;
    @Schema(description = "匹配到的报名人姓名（便于核对）")
    private String userName;
    @Schema(description = "是否有字段值发生变化")
    private Boolean changed;
    @Schema(description = "行级错误原因，为空表示该行可以导入")
    private String error;
    @Schema(description = "字段变更明细")
    private List<SignUpFieldInfoImportItemVo> items;
    /**
     * 身份证（内部匹配用，不返回前端）
     */
    @JsonIgnore
    private String idCard;
    /**
     * 手机号（内部匹配用，不返回前端）
     */
    @JsonIgnore
    private String mobile;
    /**
     * 匹配到的报名记录 id（内部用，不返回前端）
     */
    @JsonIgnore
    private Long signUpUserId;
    /**
     * 匹配到的报名记录所属用户 id（内部用于发通知，不返回前端）
     */
    @JsonIgnore
    private Long userId;
    /**
     * 本行填写的原始字段值：fieldId -> 值（内部用，不返回前端）
     */
    @JsonIgnore
    private Map<Long, String> rawValues;
    /**
     * 本行转换后的字段答案：fieldId -> 答案项（内部用于写库，不返回前端）
     */
    @JsonIgnore
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    private static final long serialVersionUID = 1L;

    public SignUpFieldInfoImportVo() {
    }

    public Integer getRowNo() {
        return this.rowNo;
    }

    public String getMatchKeyType() {
        return this.matchKeyType;
    }

    public String getMatchKey() {
        return this.matchKey;
    }

    public Boolean getMatched() {
        return this.matched;
    }

    public String getUserName() {
        return this.userName;
    }

    public Boolean getChanged() {
        return this.changed;
    }

    public String getError() {
        return this.error;
    }

    public List<SignUpFieldInfoImportItemVo> getItems() {
        return this.items;
    }

    /**
     * 身份证（内部匹配用，不返回前端）
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 手机号（内部匹配用，不返回前端）
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 匹配到的报名记录 id（内部用，不返回前端）
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    /**
     * 匹配到的报名记录所属用户 id（内部用于发通知，不返回前端）
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 本行填写的原始字段值：fieldId -> 值（内部用，不返回前端）
     */
    public Map<Long, String> getRawValues() {
        return this.rawValues;
    }

    /**
     * 本行转换后的字段答案：fieldId -> 答案项（内部用于写库，不返回前端）
     */
    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public void setRowNo(final Integer rowNo) {
        this.rowNo = rowNo;
    }

    public void setMatchKeyType(final String matchKeyType) {
        this.matchKeyType = matchKeyType;
    }

    public void setMatchKey(final String matchKey) {
        this.matchKey = matchKey;
    }

    public void setMatched(final Boolean matched) {
        this.matched = matched;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setChanged(final Boolean changed) {
        this.changed = changed;
    }

    public void setError(final String error) {
        this.error = error;
    }

    public void setItems(final List<SignUpFieldInfoImportItemVo> items) {
        this.items = items;
    }

    /**
     * 身份证（内部匹配用，不返回前端）
     */
    @JsonIgnore
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 手机号（内部匹配用，不返回前端）
     */
    @JsonIgnore
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 匹配到的报名记录 id（内部用，不返回前端）
     */
    @JsonIgnore
    public void setSignUpUserId(final Long signUpUserId) {
        this.signUpUserId = signUpUserId;
    }

    /**
     * 匹配到的报名记录所属用户 id（内部用于发通知，不返回前端）
     */
    @JsonIgnore
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 本行填写的原始字段值：fieldId -> 值（内部用，不返回前端）
     */
    @JsonIgnore
    public void setRawValues(final Map<Long, String> rawValues) {
        this.rawValues = rawValues;
    }

    /**
     * 本行转换后的字段答案：fieldId -> 答案项（内部用于写库，不返回前端）
     */
    @JsonIgnore
    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpFieldInfoImportVo)) return false;
        final SignUpFieldInfoImportVo other = (SignUpFieldInfoImportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rowNo = this.getRowNo();
        final Object other$rowNo = other.getRowNo();
        if (this$rowNo == null ? other$rowNo != null : !this$rowNo.equals(other$rowNo)) return false;
        final Object this$matched = this.getMatched();
        final Object other$matched = other.getMatched();
        if (this$matched == null ? other$matched != null : !this$matched.equals(other$matched)) return false;
        final Object this$changed = this.getChanged();
        final Object other$changed = other.getChanged();
        if (this$changed == null ? other$changed != null : !this$changed.equals(other$changed)) return false;
        final Object this$signUpUserId = this.getSignUpUserId();
        final Object other$signUpUserId = other.getSignUpUserId();
        if (this$signUpUserId == null ? other$signUpUserId != null : !this$signUpUserId.equals(other$signUpUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$matchKeyType = this.getMatchKeyType();
        final Object other$matchKeyType = other.getMatchKeyType();
        if (this$matchKeyType == null ? other$matchKeyType != null : !this$matchKeyType.equals(other$matchKeyType)) return false;
        final Object this$matchKey = this.getMatchKey();
        final Object other$matchKey = other.getMatchKey();
        if (this$matchKey == null ? other$matchKey != null : !this$matchKey.equals(other$matchKey)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$error = this.getError();
        final Object other$error = other.getError();
        if (this$error == null ? other$error != null : !this$error.equals(other$error)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$rawValues = this.getRawValues();
        final Object other$rawValues = other.getRawValues();
        if (this$rawValues == null ? other$rawValues != null : !this$rawValues.equals(other$rawValues)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpFieldInfoImportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rowNo = this.getRowNo();
        result = result * PRIME + ($rowNo == null ? 43 : $rowNo.hashCode());
        final Object $matched = this.getMatched();
        result = result * PRIME + ($matched == null ? 43 : $matched.hashCode());
        final Object $changed = this.getChanged();
        result = result * PRIME + ($changed == null ? 43 : $changed.hashCode());
        final Object $signUpUserId = this.getSignUpUserId();
        result = result * PRIME + ($signUpUserId == null ? 43 : $signUpUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $matchKeyType = this.getMatchKeyType();
        result = result * PRIME + ($matchKeyType == null ? 43 : $matchKeyType.hashCode());
        final Object $matchKey = this.getMatchKey();
        result = result * PRIME + ($matchKey == null ? 43 : $matchKey.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $error = this.getError();
        result = result * PRIME + ($error == null ? 43 : $error.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $rawValues = this.getRawValues();
        result = result * PRIME + ($rawValues == null ? 43 : $rawValues.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpFieldInfoImportVo(rowNo=" + this.getRowNo() + ", matchKeyType=" + this.getMatchKeyType() + ", matchKey=" + this.getMatchKey() + ", matched=" + this.getMatched() + ", userName=" + this.getUserName() + ", changed=" + this.getChanged() + ", error=" + this.getError() + ", items=" + this.getItems() + ", idCard=" + this.getIdCard() + ", mobile=" + this.getMobile() + ", signUpUserId=" + this.getSignUpUserId() + ", userId=" + this.getUserId() + ", rawValues=" + this.getRawValues() + ", fieldAnswers=" + this.getFieldAnswers() + ")";
    }
}
