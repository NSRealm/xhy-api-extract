package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.FormFieldBzTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.CommonUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Table(name = "`xhy_form_field`")
public class XhyFormField implements Serializable, HasSort<Long>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 所属表单的id
     */
    @Column(name = "`form_id`")
    @NotNull(message = "formId can\'t be null!")
    private Long formId;
    /**
     * 表单分页的id
     */
    @Column(name = "`page_id`")
    @NotNull(message = "pageId can\'t be null!")
    private Long pageId;
    /**
     * 子表单字段使用，引用的表单id，默认为0
     */
    @Column(name = "`ref_form`")
    private Long refForm;
    /**
     * @see com.shy.common.enums.StaticFieldPool
     */
    @Column(name = "`ref_id`")
    private Long refId;
    /**
     * 字段名
     */
    @Column(name = "`field_name`")
    @NotBlank(message = "fieldName can\'t be null!")
    private String fieldName;
    /**
     * 字段属性名
     */
    @Column(name = "`field_property`")
    private String fieldProperty;
    /**
     * 字段类型，选择填空等，详见枚举
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    @Column(name = "`param_type`")
    @NotBlank(message = "paramType can\'t be null!")
    private String paramType;
    /**
     * 业务类型
     * @see FormFieldBzTypeEnum
     */
    @Column(name = "`bz_type`")
    private String bzType;
    /**
     * 原始字段名
     */
    @Column(name = "`origin_field_name`")
    private String originFieldName;
    /**
     * 得分上限
     */
    @Column(name = "`score_limit`")
    private Double scoreLimit;
    /**
     * 计分方式：1加分 2减分（整题统一）
     */
    @Column(name = "`score_calc_type`")
    private Integer scoreCalcType;
    /**
     * 提示信息
     */
    @Column(name = "`tip_msg`")
    private String tipMsg;
    /**
     * 详细说明
     */
    @Column(name = "`full_tips`")
    private String fullTips;
    /**
     * 示例文件链接
     */
    @Column(name = "`sample_file_url`")
    private String sampleFileUrl;
    /**
     * 默认值
     */
    @Column(name = "`default_value`")
    private String defaultValue;
    /**
     * 是否对外展示 0 不展示 1 展示
     */
    @Column(name = "`on_show`")
    private Integer onShow;
    /**
     * 是否固定字段，固定字段无法删除隐藏
     */
    @Column(name = "`fixed`")
    private Boolean fixed;
    /**
     * 是否可编辑
     */
    @Column(name = "`editable`")
    private Boolean editable;
    /**
     * 是否可导出
     */
    @Column(name = "`can_export`")
    private Boolean canExport;
    /**
     * 是否开启选项计数
     */
    @Column(name = "`counter_enable`")
    private Boolean counterEnable;
    /**
     * 是否需要审核
     */
    @Column(name = "`modify_audit`")
    private Boolean modifyAudit;
    /**
     * 是否必填
     */
    @Column(name = "`required`")
    private Boolean required;
    /**
     * 是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验
     */
    @Column(name = "`check_unique`")
    private Boolean checkUnique;
    /**
     * 评审是否可见
     */
    @Column(name = "`expert_show`")
    private Boolean expertShow;
    /**
     * 字段输入正则表达式
     */
    @Column(name = "`reg_ex`")
    private String regEx;
    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    @Column(name = "`width`")
    private Integer width;
    /**
     * 字段排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`old_id`")
    private Long oldId;
    /**
     * 字段选项
     */
    @Column(name = "`option`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormOption.class)
    private List<FormOption> option;
    /**
     * 字段限制
     */
    @Column(name = "`form_param_limit`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private FormParamLimit formParamLimit;
    private static final long serialVersionUID = 1L;
    @Transient
    private List<FormAnswerItem> answerItems;
    /**
     * 特殊页标识值 前端可据此确定recordId的类型
     */
    @Transient
    private Integer flag;
    @Transient
    private String formName;
    @Transient
    private Long calForm;
    /**
     * 多文件上传的示例列表，不入库。保存时用英文逗号收进 sampleFileUrl
     */
    @Transient
    private List<String> sampleFileUrls;
    /**
     * 标识是否为字段池关联字段 true：前端直接取fieldId为关联字段的refId  false：关联字段的refId取-1
     */
    @Transient
    @Schema(description = "标识是否为字段池关联字段 true：前端取fieldId为关联字段的refId  false：关联字段的refId为-1")
    private Boolean isRef = true;

    public String uniqueKey() {
        return StringUtils.isNotBlank(fieldProperty) ? fieldProperty : fieldName;
    }

    public String getAnswer() {
        return answerItems == null ? "" : answerItems.stream().map(e -> CommonUtil.isNotBlank(e.getOtherOption()) ? e.getAnswer() + ":" + e.getOtherOption() : e.getAnswer()).filter(Objects::nonNull).collect(Collectors.joining(","));
    }

    /**
     * 获取答案映射key
     */
    @JsonIgnore
    public String getAnswerMapKey() {
        //优先取常量池id
        if (StringUtils.isNotBlank(this.fieldProperty) && StaticFieldPool.PROPERTY_ID_MAP.containsKey(this.fieldProperty)) {
            return StaticFieldPool.getIdByFieldProperty(this.fieldProperty).toString();
        }
        //如果字段不在常量池，再取引用的id，如果不是引用的字段，则取自身的id当做key
        return this.refId == null || this.refId == -1 ? this.id.toString() : this.refId.toString();
    }

    public FormFieldBo trans2Bo() {
        FormFieldBo formFieldBo = new FormFieldBo();
        BeanUtils.copyProperties(this, formFieldBo);
        formFieldBo.fillSampleFileUrls();
        return formFieldBo;
    }

    public XhyFormField() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 所属表单的id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 表单分页的id
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 子表单字段使用，引用的表单id，默认为0
     */
    public Long getRefForm() {
        return this.refForm;
    }

    /**
     * @see com.shy.common.enums.StaticFieldPool
     */
    public Long getRefId() {
        return this.refId;
    }

    /**
     * 字段名
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 字段属性名
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * 字段类型，选择填空等，详见枚举
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    public String getParamType() {
        return this.paramType;
    }

    /**
     * 业务类型
     * @see FormFieldBzTypeEnum
     */
    public String getBzType() {
        return this.bzType;
    }

    /**
     * 原始字段名
     */
    public String getOriginFieldName() {
        return this.originFieldName;
    }

    /**
     * 得分上限
     */
    public Double getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 计分方式：1加分 2减分（整题统一）
     */
    public Integer getScoreCalcType() {
        return this.scoreCalcType;
    }

    /**
     * 提示信息
     */
    public String getTipMsg() {
        return this.tipMsg;
    }

    /**
     * 详细说明
     */
    public String getFullTips() {
        return this.fullTips;
    }

    /**
     * 示例文件链接
     */
    public String getSampleFileUrl() {
        return this.sampleFileUrl;
    }

    /**
     * 默认值
     */
    public String getDefaultValue() {
        return this.defaultValue;
    }

    /**
     * 是否对外展示 0 不展示 1 展示
     */
    public Integer getOnShow() {
        return this.onShow;
    }

    /**
     * 是否固定字段，固定字段无法删除隐藏
     */
    public Boolean getFixed() {
        return this.fixed;
    }

    /**
     * 是否可编辑
     */
    public Boolean getEditable() {
        return this.editable;
    }

    /**
     * 是否可导出
     */
    public Boolean getCanExport() {
        return this.canExport;
    }

    /**
     * 是否开启选项计数
     */
    public Boolean getCounterEnable() {
        return this.counterEnable;
    }

    /**
     * 是否需要审核
     */
    public Boolean getModifyAudit() {
        return this.modifyAudit;
    }

    /**
     * 是否必填
     */
    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验
     */
    public Boolean getCheckUnique() {
        return this.checkUnique;
    }

    /**
     * 评审是否可见
     */
    public Boolean getExpertShow() {
        return this.expertShow;
    }

    /**
     * 字段输入正则表达式
     */
    public String getRegEx() {
        return this.regEx;
    }

    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    public Integer getWidth() {
        return this.width;
    }

    /**
     * 字段排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Long getOldId() {
        return this.oldId;
    }

    /**
     * 字段选项
     */
    public List<FormOption> getOption() {
        return this.option;
    }

    /**
     * 字段限制
     */
    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    public List<FormAnswerItem> getAnswerItems() {
        return this.answerItems;
    }

    /**
     * 特殊页标识值 前端可据此确定recordId的类型
     */
    public Integer getFlag() {
        return this.flag;
    }

    public String getFormName() {
        return this.formName;
    }

    public Long getCalForm() {
        return this.calForm;
    }

    /**
     * 多文件上传的示例列表，不入库。保存时用英文逗号收进 sampleFileUrl
     */
    public List<String> getSampleFileUrls() {
        return this.sampleFileUrls;
    }

    /**
     * 标识是否为字段池关联字段 true：前端直接取fieldId为关联字段的refId  false：关联字段的refId取-1
     */
    public Boolean getIsRef() {
        return this.isRef;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 所属表单的id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 表单分页的id
     */
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 子表单字段使用，引用的表单id，默认为0
     */
    public void setRefForm(final Long refForm) {
        this.refForm = refForm;
    }

    /**
     * @see com.shy.common.enums.StaticFieldPool
     */
    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    /**
     * 字段名
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 字段属性名
     */
    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    /**
     * 字段类型，选择填空等，详见枚举
     * @see com.shy.common.enums.FormFieldTypeEnum
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * 业务类型
     * @see FormFieldBzTypeEnum
     */
    public void setBzType(final String bzType) {
        this.bzType = bzType;
    }

    /**
     * 原始字段名
     */
    public void setOriginFieldName(final String originFieldName) {
        this.originFieldName = originFieldName;
    }

    /**
     * 得分上限
     */
    public void setScoreLimit(final Double scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 计分方式：1加分 2减分（整题统一）
     */
    public void setScoreCalcType(final Integer scoreCalcType) {
        this.scoreCalcType = scoreCalcType;
    }

    /**
     * 提示信息
     */
    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    /**
     * 详细说明
     */
    public void setFullTips(final String fullTips) {
        this.fullTips = fullTips;
    }

    /**
     * 示例文件链接
     */
    public void setSampleFileUrl(final String sampleFileUrl) {
        this.sampleFileUrl = sampleFileUrl;
    }

    /**
     * 默认值
     */
    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /**
     * 是否对外展示 0 不展示 1 展示
     */
    public void setOnShow(final Integer onShow) {
        this.onShow = onShow;
    }

    /**
     * 是否固定字段，固定字段无法删除隐藏
     */
    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    /**
     * 是否可编辑
     */
    public void setEditable(final Boolean editable) {
        this.editable = editable;
    }

    /**
     * 是否可导出
     */
    public void setCanExport(final Boolean canExport) {
        this.canExport = canExport;
    }

    /**
     * 是否开启选项计数
     */
    public void setCounterEnable(final Boolean counterEnable) {
        this.counterEnable = counterEnable;
    }

    /**
     * 是否需要审核
     */
    public void setModifyAudit(final Boolean modifyAudit) {
        this.modifyAudit = modifyAudit;
    }

    /**
     * 是否必填
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 是否校验唯一性，如果同一个表单有多个字段需要校验，则组合校验
     */
    public void setCheckUnique(final Boolean checkUnique) {
        this.checkUnique = checkUnique;
    }

    /**
     * 评审是否可见
     */
    public void setExpertShow(final Boolean expertShow) {
        this.expertShow = expertShow;
    }

    /**
     * 字段输入正则表达式
     */
    public void setRegEx(final String regEx) {
        this.regEx = regEx;
    }

    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    public void setWidth(final Integer width) {
        this.width = width;
    }

    /**
     * 字段排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setOldId(final Long oldId) {
        this.oldId = oldId;
    }

    /**
     * 字段选项
     */
    public void setOption(final List<FormOption> option) {
        this.option = option;
    }

    /**
     * 字段限制
     */
    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    public void setAnswerItems(final List<FormAnswerItem> answerItems) {
        this.answerItems = answerItems;
    }

    /**
     * 特殊页标识值 前端可据此确定recordId的类型
     */
    public void setFlag(final Integer flag) {
        this.flag = flag;
    }

    public void setFormName(final String formName) {
        this.formName = formName;
    }

    public void setCalForm(final Long calForm) {
        this.calForm = calForm;
    }

    /**
     * 多文件上传的示例列表，不入库。保存时用英文逗号收进 sampleFileUrl
     */
    public void setSampleFileUrls(final List<String> sampleFileUrls) {
        this.sampleFileUrls = sampleFileUrls;
    }

    /**
     * 标识是否为字段池关联字段 true：前端直接取fieldId为关联字段的refId  false：关联字段的refId取-1
     */
    public void setIsRef(final Boolean isRef) {
        this.isRef = isRef;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyFormField)) return false;
        final XhyFormField other = (XhyFormField) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$refForm = this.getRefForm();
        final Object other$refForm = other.getRefForm();
        if (this$refForm == null ? other$refForm != null : !this$refForm.equals(other$refForm)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$scoreCalcType = this.getScoreCalcType();
        final Object other$scoreCalcType = other.getScoreCalcType();
        if (this$scoreCalcType == null ? other$scoreCalcType != null : !this$scoreCalcType.equals(other$scoreCalcType)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$fixed = this.getFixed();
        final Object other$fixed = other.getFixed();
        if (this$fixed == null ? other$fixed != null : !this$fixed.equals(other$fixed)) return false;
        final Object this$editable = this.getEditable();
        final Object other$editable = other.getEditable();
        if (this$editable == null ? other$editable != null : !this$editable.equals(other$editable)) return false;
        final Object this$canExport = this.getCanExport();
        final Object other$canExport = other.getCanExport();
        if (this$canExport == null ? other$canExport != null : !this$canExport.equals(other$canExport)) return false;
        final Object this$counterEnable = this.getCounterEnable();
        final Object other$counterEnable = other.getCounterEnable();
        if (this$counterEnable == null ? other$counterEnable != null : !this$counterEnable.equals(other$counterEnable)) return false;
        final Object this$modifyAudit = this.getModifyAudit();
        final Object other$modifyAudit = other.getModifyAudit();
        if (this$modifyAudit == null ? other$modifyAudit != null : !this$modifyAudit.equals(other$modifyAudit)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$checkUnique = this.getCheckUnique();
        final Object other$checkUnique = other.getCheckUnique();
        if (this$checkUnique == null ? other$checkUnique != null : !this$checkUnique.equals(other$checkUnique)) return false;
        final Object this$expertShow = this.getExpertShow();
        final Object other$expertShow = other.getExpertShow();
        if (this$expertShow == null ? other$expertShow != null : !this$expertShow.equals(other$expertShow)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$oldId = this.getOldId();
        final Object other$oldId = other.getOldId();
        if (this$oldId == null ? other$oldId != null : !this$oldId.equals(other$oldId)) return false;
        final Object this$flag = this.getFlag();
        final Object other$flag = other.getFlag();
        if (this$flag == null ? other$flag != null : !this$flag.equals(other$flag)) return false;
        final Object this$calForm = this.getCalForm();
        final Object other$calForm = other.getCalForm();
        if (this$calForm == null ? other$calForm != null : !this$calForm.equals(other$calForm)) return false;
        final Object this$isRef = this.getIsRef();
        final Object other$isRef = other.getIsRef();
        if (this$isRef == null ? other$isRef != null : !this$isRef.equals(other$isRef)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$bzType = this.getBzType();
        final Object other$bzType = other.getBzType();
        if (this$bzType == null ? other$bzType != null : !this$bzType.equals(other$bzType)) return false;
        final Object this$originFieldName = this.getOriginFieldName();
        final Object other$originFieldName = other.getOriginFieldName();
        if (this$originFieldName == null ? other$originFieldName != null : !this$originFieldName.equals(other$originFieldName)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        final Object this$fullTips = this.getFullTips();
        final Object other$fullTips = other.getFullTips();
        if (this$fullTips == null ? other$fullTips != null : !this$fullTips.equals(other$fullTips)) return false;
        final Object this$sampleFileUrl = this.getSampleFileUrl();
        final Object other$sampleFileUrl = other.getSampleFileUrl();
        if (this$sampleFileUrl == null ? other$sampleFileUrl != null : !this$sampleFileUrl.equals(other$sampleFileUrl)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$regEx = this.getRegEx();
        final Object other$regEx = other.getRegEx();
        if (this$regEx == null ? other$regEx != null : !this$regEx.equals(other$regEx)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        final Object this$answerItems = this.getAnswerItems();
        final Object other$answerItems = other.getAnswerItems();
        if (this$answerItems == null ? other$answerItems != null : !this$answerItems.equals(other$answerItems)) return false;
        final Object this$formName = this.getFormName();
        final Object other$formName = other.getFormName();
        if (this$formName == null ? other$formName != null : !this$formName.equals(other$formName)) return false;
        final Object this$sampleFileUrls = this.getSampleFileUrls();
        final Object other$sampleFileUrls = other.getSampleFileUrls();
        if (this$sampleFileUrls == null ? other$sampleFileUrls != null : !this$sampleFileUrls.equals(other$sampleFileUrls)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFormField;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $refForm = this.getRefForm();
        result = result * PRIME + ($refForm == null ? 43 : $refForm.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $scoreCalcType = this.getScoreCalcType();
        result = result * PRIME + ($scoreCalcType == null ? 43 : $scoreCalcType.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $fixed = this.getFixed();
        result = result * PRIME + ($fixed == null ? 43 : $fixed.hashCode());
        final Object $editable = this.getEditable();
        result = result * PRIME + ($editable == null ? 43 : $editable.hashCode());
        final Object $canExport = this.getCanExport();
        result = result * PRIME + ($canExport == null ? 43 : $canExport.hashCode());
        final Object $counterEnable = this.getCounterEnable();
        result = result * PRIME + ($counterEnable == null ? 43 : $counterEnable.hashCode());
        final Object $modifyAudit = this.getModifyAudit();
        result = result * PRIME + ($modifyAudit == null ? 43 : $modifyAudit.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $checkUnique = this.getCheckUnique();
        result = result * PRIME + ($checkUnique == null ? 43 : $checkUnique.hashCode());
        final Object $expertShow = this.getExpertShow();
        result = result * PRIME + ($expertShow == null ? 43 : $expertShow.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $oldId = this.getOldId();
        result = result * PRIME + ($oldId == null ? 43 : $oldId.hashCode());
        final Object $flag = this.getFlag();
        result = result * PRIME + ($flag == null ? 43 : $flag.hashCode());
        final Object $calForm = this.getCalForm();
        result = result * PRIME + ($calForm == null ? 43 : $calForm.hashCode());
        final Object $isRef = this.getIsRef();
        result = result * PRIME + ($isRef == null ? 43 : $isRef.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $bzType = this.getBzType();
        result = result * PRIME + ($bzType == null ? 43 : $bzType.hashCode());
        final Object $originFieldName = this.getOriginFieldName();
        result = result * PRIME + ($originFieldName == null ? 43 : $originFieldName.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        final Object $fullTips = this.getFullTips();
        result = result * PRIME + ($fullTips == null ? 43 : $fullTips.hashCode());
        final Object $sampleFileUrl = this.getSampleFileUrl();
        result = result * PRIME + ($sampleFileUrl == null ? 43 : $sampleFileUrl.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $regEx = this.getRegEx();
        result = result * PRIME + ($regEx == null ? 43 : $regEx.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        final Object $answerItems = this.getAnswerItems();
        result = result * PRIME + ($answerItems == null ? 43 : $answerItems.hashCode());
        final Object $formName = this.getFormName();
        result = result * PRIME + ($formName == null ? 43 : $formName.hashCode());
        final Object $sampleFileUrls = this.getSampleFileUrls();
        result = result * PRIME + ($sampleFileUrls == null ? 43 : $sampleFileUrls.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFormField(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", refForm=" + this.getRefForm() + ", refId=" + this.getRefId() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ", paramType=" + this.getParamType() + ", bzType=" + this.getBzType() + ", originFieldName=" + this.getOriginFieldName() + ", scoreLimit=" + this.getScoreLimit() + ", scoreCalcType=" + this.getScoreCalcType() + ", tipMsg=" + this.getTipMsg() + ", fullTips=" + this.getFullTips() + ", sampleFileUrl=" + this.getSampleFileUrl() + ", defaultValue=" + this.getDefaultValue() + ", onShow=" + this.getOnShow() + ", fixed=" + this.getFixed() + ", editable=" + this.getEditable() + ", canExport=" + this.getCanExport() + ", counterEnable=" + this.getCounterEnable() + ", modifyAudit=" + this.getModifyAudit() + ", required=" + this.getRequired() + ", checkUnique=" + this.getCheckUnique() + ", expertShow=" + this.getExpertShow() + ", regEx=" + this.getRegEx() + ", width=" + this.getWidth() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", oldId=" + this.getOldId() + ", option=" + this.getOption() + ", formParamLimit=" + this.getFormParamLimit() + ", answerItems=" + this.getAnswerItems() + ", flag=" + this.getFlag() + ", formName=" + this.getFormName() + ", calForm=" + this.getCalForm() + ", sampleFileUrls=" + this.getSampleFileUrls() + ", isRef=" + this.getIsRef() + ")";
    }
}
