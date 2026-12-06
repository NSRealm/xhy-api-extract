package com.shy.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.dto.BusinessCardConfigDto;
import com.shy.common.dto.DashboardConfigDto;
import com.shy.common.dto.GlobalCertConfig;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.mybatis.typeHandler.StringBooleanMapTypeHandler;
import com.shy.common.util.CommonUtil;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Table(name = "`xhy_global_config`")
public class XhyGlobalConfig implements Serializable {
    /**
     * shId
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 原菜单ID清单，默认值由数据库提供，空数组表示主动清空；仅常用功能接口可修改。
     */
    @JsonIgnore
    @Column(name = "`common_menu_route_ids`", updatable = false)
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Integer.class)
    private List<Integer> commonMenuRouteIds;
    /**
     * 允许会员每日发布供应最大次数
     */
    @Column(name = "`supply_limit`")
    private Byte supplyLimit;
    /**
     * 允许会员每日发布需求最大次数
     */
    @Column(name = "`demand_limit`")
    private Byte demandLimit;
    /**
     * 头条显示类型
     */
    @Column(name = "`headline_show`")
    private String headlineShow;
    /**
     * 单位登录初始密码
     */
    @Column(name = "`company_pwd`")
    @JsonIgnore
    private String companyPwd;
    /**
     * 个人登录初始密码
     */
    @Column(name = "`user_pwd`")
    @JsonIgnore
    private String userPwd;
    /**
     * 自定义隐私声明
     */
    @Column(name = "`privacy_statement`")
    private String privacyStatement;
    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    @Column(name = "`comment_type`")
    private String commentType;
    /**
     * 一届年数
     */
    @Column(name = "`session_years`")
    private Integer sessionYears;
    /**
     * 管理员只看自己分配的会员
     */
    @Column(name = "`just_look_follow`")
    private Boolean justLookFollow;
    /**
     * 是否校验发票抬头
     */
    @Column(name = "`invoice_header_check`")
    private Boolean invoiceHeaderCheck;
    /**
     * 是否有独立运营分会
     */
    @Column(name = "`independent_branch`")
    private Boolean independentBranch;
    /**
     * 会员是否可添加编辑联系人信息
     */
    @Column(name = "`contact_editable`")
    private Boolean contactEditable;
    /**
     * 展现形式  1个人 2单位
     */
    @Column(name = "`show_type`")
    private Integer showType;
    /**
     * 视频号ID
     */
    @Column(name = "`wx_channel_id`")
    private String wxChannelId;
    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    @Column(name = "`coupon_config`")
    private String couponConfig;
    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    @Column(name = "`member_cert_template`")
    private Integer memberCertTemplate;
    /**
     * 客户包含的会员类型 1 个人 2 单位 3 个人+单位
     */
    @Column(name = "`member_type_exist`")
    private Integer memberTypeExist;
    /**
     * 分支机构栏目展示
     */
    @Column(name = "`branch_column_config`")
    private String branchColumnConfig;
    /**
     * 分支机构分类展示
     */
    @Column(name = "`branch_category_config`")
    private String branchCategoryConfig;
    /**
     * 会费缴纳说明
     */
    @Column(name = "`payment_description`")
    private String paymentDescription;
    /**
     * 会费缴纳是否可选职务
     */
    @Column(name = "`member_fee_chosen`")
    private Boolean memberFeeChosen;
    /**
     * 会费缴纳可选择缴纳几年
     */
    @Column(name = "`member_fee_year_dynamic`")
    private Boolean memberFeeYearDynamic;
    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度（与按年可选时长互斥，开启时可选时长应关闭）
     */
    @Column(name = "`member_fee_natural_year_current_only`")
    private Boolean memberFeeNaturalYearCurrentOnly;
    /**
     * 允许欠费时长（天）。空=不启用；0=有效期至等于已缴费至。仅固定期限、自然年。
     */
    @Column(name = "`member_fee_arrears_days`")
    private Integer memberFeeArrearsDays;
    /**
     * 本次保存是否写入允许欠费时长（含清空）。不入库，避免其它配置保存把该列写成空。
     */
    @Transient
    private Boolean memberFeeArrearsDaysSet;
    @Column(name = "`show_vote_answer`")
    private Boolean showVoteAnswer;
    /**
     * 管理后台确认支付是否必须上传支付凭证（超管「客户详情-其他设置」维护，默认关闭）
     */
    @Column(name = "`admin_pay_ticket_must`")
    private Boolean adminPayTicketMust;
    /**
     * 入会须知
     */
    @Column(name = "`apply_config`")
    private String applyConfig;
    /**
     * 入会须知
     */
    @Column(name = "`dashboard_config`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private DashboardConfigDto dashboardConfig;
    /**
     * 新会员试用期
     */
    @Column(name = "`member_probation`")
    private Byte memberProbation;
    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    @Column(name = "`access_member_type`")
    private String accessMemberType;
    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    @Column(name = "`access_offer_type`")
    private Byte accessOfferType;
    /**
     * 允许非会员申请任职：0 关 1 开，默认 1。
     * 只控制选择个人任职时，没有会籍的人能否继续申请。
     */
    @Column(name = "`allow_non_member_offer`")
    private Byte allowNonMemberOffer;
    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    @Column(name = "`max_committee_offer`")
    private Integer maxCommitteeOffer;
    /**
     * 本会(总会本级)可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    @Column(name = "`offer_apply_chamber_member_type`")
    private Integer offerApplyChamberMemberType;
    /**
     * 任职申请的会籍缴费限制：申请人本人会籍已缴费至须不早于该日期；NULL 表示不限制
     */
    @Column(name = "`offer_apply_payed_to`")
    private Date offerApplyPayedTo;
    /**
     * 本会(总会本级)可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    @Column(name = "`member_apply_chamber_member_type`")
    private Integer memberApplyChamberMemberType;
    /**
     * 是否开启代申请入会
     */
    @Column(name = "`open_behalf_apply`")
    private Boolean openBehalfApply;
    /**
     * 申请入会的类型配置 1个人会员 2单位会员
     */
    @Column(name = "`apply_type_config`")
    private Byte applyTypeConfig;
    /**
     * mms登录方式配置 位移运算控制
     *        4 是否显示小程序扫码登录
     *        2 是否显示短信登录
     *        1 是否显示账密登录
     */
    @Column(name = "`mms_login_config`")
    private Integer mmsLoginConfig;
    @Column(name = "`default_company_cert`")
    private Integer defaultCompanyCert;
    @Column(name = "`default_personal_cert`")
    private Integer defaultPersonalCert;
    @Column(name = "`default_expert_cert`")
    private Integer defaultExpertCert;
    @Column(name = "`default_offer_cert`")
    private Integer defaultOfferCert;
    @Column(name = "`default_class_hour_cert`")
    private Integer defaultClassHourCert;
    /**
     * 申请成为会员的弹窗提示信息
     */
    @Column(name = "`member_apply_tips`")
    private String memberApplyTips;
    /**
     * 0 简单完善 1 详细完善
     */
    @Column(name = "`mms_improve_type`")
    private Integer mmsImproveType;
    /**
     * {"oweFeeDisplay":true}
     */
    @Column(name = "`cert_config`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private GlobalCertConfig certConfig;
    /**
     * 关闭新闻已读人员
     */
    @Column(name = "`hide_views`")
    private Boolean hideViews;
    /**
     * 版本是否支持海外用户
     */
    @Column(name = "`support_overseas_user`")
    private Boolean supportOverseasUser;
    /**
     * 默认地区
     */
    @Column(name = "`default_area`")
    private String defaultArea;
    /**
     * 文件库文件是否能下载
     */
    @Column(name = "`file_download_enable`")
    private Boolean fileDownloadEnable;
    /**
     * 文件库列表展示全部
     */
    @Column(name = "`file_show_all`")
    private Boolean fileShowAll;
    /**
     * 列表手机号是否掩码
     */
    @Column(name = "`list_cover_mobile`")
    private Boolean listCoverMobile;
    /**
     * 是否开启自动短信发送（仅自动触发生效）
     */
    @Column(name = "`auto_sms_enabled`")
    private Boolean autoSmsEnabled;
    /**
     * 水印配置
     */
    @Column(name = "`water_mark_config`")
    private String waterMarkConfig;
    @Column(name = "`expert_guide_config`")
    private String expertGuideConfig;
    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    @Column(name = "`shared_member_no_rule`")
    private Boolean sharedMemberNoRule;
    /**
     * 3.0.9之后可去除
     */
    @Column(name = "`avatar_must`")
    private Boolean avatarMust;
    /**
     * 文章多少天内显示new标识
     */
    @Column(name = "`article_new_flag`")
    private Integer articleNewFlag;
    /**
     * mms登录页左侧背景图URL
     */
    @Column(name = "`mms_login_bg_img`")
    private String mmsLoginBgImg;
    /**
     * 从业者条件查询配置
     */
    @Column(name = "`practitioner_search_config`")
    @ColumnType(typeHandler = StringBooleanMapTypeHandler.class)
    private Map<String, Boolean> practitionerSearchConfig;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 会员名片配置
     */
    @Column(name = "`business_card_config`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private BusinessCardConfigDto businessCardConfig;
    @Transient
    private Integer shId;
    private static final long serialVersionUID = 1L;

    @Transient
    public Boolean getOpenDiscount() {
        try {
            if (CommonUtil.isNotBlank(couponConfig)) {
                JSONObject couponObj = JSONObject.parseObject(couponConfig);
                if (couponObj.containsKey("discount") && couponObj.getBoolean("discount")) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /**
     * 任职折扣总开关：与会员折扣开关同存 coupon_config，键独立，互不复用
     */
    @Transient
    public Boolean getOpenOfferDiscount() {
        try {
            if (CommonUtil.isNotBlank(couponConfig)) {
                JSONObject couponObj = JSONObject.parseObject(couponConfig);
                if (couponObj.containsKey("offerDiscount") && couponObj.getBoolean("offerDiscount")) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public Integer getId() {
        return id == null ? shId : id;
    }

    public String getPractitionerSearch() {
        return practitionerSearchConfig == null ? null : practitionerSearchConfig.keySet().stream().map(Object::toString).collect(Collectors.joining(","));
    }

    public XhyGlobalConfig() {
    }

    /**
     * 原菜单ID清单，默认值由数据库提供，空数组表示主动清空；仅常用功能接口可修改。
     */
    public List<Integer> getCommonMenuRouteIds() {
        return this.commonMenuRouteIds;
    }

    /**
     * 允许会员每日发布供应最大次数
     */
    public Byte getSupplyLimit() {
        return this.supplyLimit;
    }

    /**
     * 允许会员每日发布需求最大次数
     */
    public Byte getDemandLimit() {
        return this.demandLimit;
    }

    /**
     * 头条显示类型
     */
    public String getHeadlineShow() {
        return this.headlineShow;
    }

    /**
     * 单位登录初始密码
     */
    public String getCompanyPwd() {
        return this.companyPwd;
    }

    /**
     * 个人登录初始密码
     */
    public String getUserPwd() {
        return this.userPwd;
    }

    /**
     * 自定义隐私声明
     */
    public String getPrivacyStatement() {
        return this.privacyStatement;
    }

    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    public String getCommentType() {
        return this.commentType;
    }

    /**
     * 一届年数
     */
    public Integer getSessionYears() {
        return this.sessionYears;
    }

    /**
     * 管理员只看自己分配的会员
     */
    public Boolean getJustLookFollow() {
        return this.justLookFollow;
    }

    /**
     * 是否校验发票抬头
     */
    public Boolean getInvoiceHeaderCheck() {
        return this.invoiceHeaderCheck;
    }

    /**
     * 是否有独立运营分会
     */
    public Boolean getIndependentBranch() {
        return this.independentBranch;
    }

    /**
     * 会员是否可添加编辑联系人信息
     */
    public Boolean getContactEditable() {
        return this.contactEditable;
    }

    /**
     * 展现形式  1个人 2单位
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 视频号ID
     */
    public String getWxChannelId() {
        return this.wxChannelId;
    }

    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    public String getCouponConfig() {
        return this.couponConfig;
    }

    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    public Integer getMemberCertTemplate() {
        return this.memberCertTemplate;
    }

    /**
     * 客户包含的会员类型 1 个人 2 单位 3 个人+单位
     */
    public Integer getMemberTypeExist() {
        return this.memberTypeExist;
    }

    /**
     * 分支机构栏目展示
     */
    public String getBranchColumnConfig() {
        return this.branchColumnConfig;
    }

    /**
     * 分支机构分类展示
     */
    public String getBranchCategoryConfig() {
        return this.branchCategoryConfig;
    }

    /**
     * 会费缴纳说明
     */
    public String getPaymentDescription() {
        return this.paymentDescription;
    }

    /**
     * 会费缴纳是否可选职务
     */
    public Boolean getMemberFeeChosen() {
        return this.memberFeeChosen;
    }

    /**
     * 会费缴纳可选择缴纳几年
     */
    public Boolean getMemberFeeYearDynamic() {
        return this.memberFeeYearDynamic;
    }

    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度（与按年可选时长互斥，开启时可选时长应关闭）
     */
    public Boolean getMemberFeeNaturalYearCurrentOnly() {
        return this.memberFeeNaturalYearCurrentOnly;
    }

    /**
     * 允许欠费时长（天）。空=不启用；0=有效期至等于已缴费至。仅固定期限、自然年。
     */
    public Integer getMemberFeeArrearsDays() {
        return this.memberFeeArrearsDays;
    }

    /**
     * 本次保存是否写入允许欠费时长（含清空）。不入库，避免其它配置保存把该列写成空。
     */
    public Boolean getMemberFeeArrearsDaysSet() {
        return this.memberFeeArrearsDaysSet;
    }

    public Boolean getShowVoteAnswer() {
        return this.showVoteAnswer;
    }

    /**
     * 管理后台确认支付是否必须上传支付凭证（超管「客户详情-其他设置」维护，默认关闭）
     */
    public Boolean getAdminPayTicketMust() {
        return this.adminPayTicketMust;
    }

    /**
     * 入会须知
     */
    public String getApplyConfig() {
        return this.applyConfig;
    }

    /**
     * 入会须知
     */
    public DashboardConfigDto getDashboardConfig() {
        return this.dashboardConfig;
    }

    /**
     * 新会员试用期
     */
    public Byte getMemberProbation() {
        return this.memberProbation;
    }

    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    public String getAccessMemberType() {
        return this.accessMemberType;
    }

    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    public Byte getAccessOfferType() {
        return this.accessOfferType;
    }

    /**
     * 允许非会员申请任职：0 关 1 开，默认 1。
     * 只控制选择个人任职时，没有会籍的人能否继续申请。
     */
    public Byte getAllowNonMemberOffer() {
        return this.allowNonMemberOffer;
    }

    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    public Integer getMaxCommitteeOffer() {
        return this.maxCommitteeOffer;
    }

    /**
     * 本会(总会本级)可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public Integer getOfferApplyChamberMemberType() {
        return this.offerApplyChamberMemberType;
    }

    /**
     * 任职申请的会籍缴费限制：申请人本人会籍已缴费至须不早于该日期；NULL 表示不限制
     */
    public Date getOfferApplyPayedTo() {
        return this.offerApplyPayedTo;
    }

    /**
     * 本会(总会本级)可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public Integer getMemberApplyChamberMemberType() {
        return this.memberApplyChamberMemberType;
    }

    /**
     * 是否开启代申请入会
     */
    public Boolean getOpenBehalfApply() {
        return this.openBehalfApply;
    }

    /**
     * 申请入会的类型配置 1个人会员 2单位会员
     */
    public Byte getApplyTypeConfig() {
        return this.applyTypeConfig;
    }

    /**
     * mms登录方式配置 位移运算控制
     *        4 是否显示小程序扫码登录
     *        2 是否显示短信登录
     *        1 是否显示账密登录
     */
    public Integer getMmsLoginConfig() {
        return this.mmsLoginConfig;
    }

    public Integer getDefaultCompanyCert() {
        return this.defaultCompanyCert;
    }

    public Integer getDefaultPersonalCert() {
        return this.defaultPersonalCert;
    }

    public Integer getDefaultExpertCert() {
        return this.defaultExpertCert;
    }

    public Integer getDefaultOfferCert() {
        return this.defaultOfferCert;
    }

    public Integer getDefaultClassHourCert() {
        return this.defaultClassHourCert;
    }

    /**
     * 申请成为会员的弹窗提示信息
     */
    public String getMemberApplyTips() {
        return this.memberApplyTips;
    }

    /**
     * 0 简单完善 1 详细完善
     */
    public Integer getMmsImproveType() {
        return this.mmsImproveType;
    }

    /**
     * {"oweFeeDisplay":true}
     */
    public GlobalCertConfig getCertConfig() {
        return this.certConfig;
    }

    /**
     * 关闭新闻已读人员
     */
    public Boolean getHideViews() {
        return this.hideViews;
    }

    /**
     * 版本是否支持海外用户
     */
    public Boolean getSupportOverseasUser() {
        return this.supportOverseasUser;
    }

    /**
     * 默认地区
     */
    public String getDefaultArea() {
        return this.defaultArea;
    }

    /**
     * 文件库文件是否能下载
     */
    public Boolean getFileDownloadEnable() {
        return this.fileDownloadEnable;
    }

    /**
     * 文件库列表展示全部
     */
    public Boolean getFileShowAll() {
        return this.fileShowAll;
    }

    /**
     * 列表手机号是否掩码
     */
    public Boolean getListCoverMobile() {
        return this.listCoverMobile;
    }

    /**
     * 是否开启自动短信发送（仅自动触发生效）
     */
    public Boolean getAutoSmsEnabled() {
        return this.autoSmsEnabled;
    }

    /**
     * 水印配置
     */
    public String getWaterMarkConfig() {
        return this.waterMarkConfig;
    }

    public String getExpertGuideConfig() {
        return this.expertGuideConfig;
    }

    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    public Boolean getSharedMemberNoRule() {
        return this.sharedMemberNoRule;
    }

    /**
     * 3.0.9之后可去除
     */
    public Boolean getAvatarMust() {
        return this.avatarMust;
    }

    /**
     * 文章多少天内显示new标识
     */
    public Integer getArticleNewFlag() {
        return this.articleNewFlag;
    }

    /**
     * mms登录页左侧背景图URL
     */
    public String getMmsLoginBgImg() {
        return this.mmsLoginBgImg;
    }

    /**
     * 从业者条件查询配置
     */
    public Map<String, Boolean> getPractitionerSearchConfig() {
        return this.practitionerSearchConfig;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 会员名片配置
     */
    public BusinessCardConfigDto getBusinessCardConfig() {
        return this.businessCardConfig;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * shId
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 原菜单ID清单，默认值由数据库提供，空数组表示主动清空；仅常用功能接口可修改。
     */
    @JsonIgnore
    public void setCommonMenuRouteIds(final List<Integer> commonMenuRouteIds) {
        this.commonMenuRouteIds = commonMenuRouteIds;
    }

    /**
     * 允许会员每日发布供应最大次数
     */
    public void setSupplyLimit(final Byte supplyLimit) {
        this.supplyLimit = supplyLimit;
    }

    /**
     * 允许会员每日发布需求最大次数
     */
    public void setDemandLimit(final Byte demandLimit) {
        this.demandLimit = demandLimit;
    }

    /**
     * 头条显示类型
     */
    public void setHeadlineShow(final String headlineShow) {
        this.headlineShow = headlineShow;
    }

    /**
     * 单位登录初始密码
     */
    @JsonIgnore
    public void setCompanyPwd(final String companyPwd) {
        this.companyPwd = companyPwd;
    }

    /**
     * 个人登录初始密码
     */
    @JsonIgnore
    public void setUserPwd(final String userPwd) {
        this.userPwd = userPwd;
    }

    /**
     * 自定义隐私声明
     */
    public void setPrivacyStatement(final String privacyStatement) {
        this.privacyStatement = privacyStatement;
    }

    /**
     * 小程序展示的评论类型 1活动 2新闻 3相册 4供求
     */
    public void setCommentType(final String commentType) {
        this.commentType = commentType;
    }

    /**
     * 一届年数
     */
    public void setSessionYears(final Integer sessionYears) {
        this.sessionYears = sessionYears;
    }

    /**
     * 管理员只看自己分配的会员
     */
    public void setJustLookFollow(final Boolean justLookFollow) {
        this.justLookFollow = justLookFollow;
    }

    /**
     * 是否校验发票抬头
     */
    public void setInvoiceHeaderCheck(final Boolean invoiceHeaderCheck) {
        this.invoiceHeaderCheck = invoiceHeaderCheck;
    }

    /**
     * 是否有独立运营分会
     */
    public void setIndependentBranch(final Boolean independentBranch) {
        this.independentBranch = independentBranch;
    }

    /**
     * 会员是否可添加编辑联系人信息
     */
    public void setContactEditable(final Boolean contactEditable) {
        this.contactEditable = contactEditable;
    }

    /**
     * 展现形式  1个人 2单位
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 视频号ID
     */
    public void setWxChannelId(final String wxChannelId) {
        this.wxChannelId = wxChannelId;
    }

    /**
     * 优惠设置（json格式）：{discount:false, coupon: false}
     */
    public void setCouponConfig(final String couponConfig) {
        this.couponConfig = couponConfig;
    }

    /**
     * 会员证书生成底板配置，位移运算 （企业低1位，个人低2位），位值为0竖版 1横版
     */
    public void setMemberCertTemplate(final Integer memberCertTemplate) {
        this.memberCertTemplate = memberCertTemplate;
    }

    /**
     * 客户包含的会员类型 1 个人 2 单位 3 个人+单位
     */
    public void setMemberTypeExist(final Integer memberTypeExist) {
        this.memberTypeExist = memberTypeExist;
    }

    /**
     * 分支机构栏目展示
     */
    public void setBranchColumnConfig(final String branchColumnConfig) {
        this.branchColumnConfig = branchColumnConfig;
    }

    /**
     * 分支机构分类展示
     */
    public void setBranchCategoryConfig(final String branchCategoryConfig) {
        this.branchCategoryConfig = branchCategoryConfig;
    }

    /**
     * 会费缴纳说明
     */
    public void setPaymentDescription(final String paymentDescription) {
        this.paymentDescription = paymentDescription;
    }

    /**
     * 会费缴纳是否可选职务
     */
    public void setMemberFeeChosen(final Boolean memberFeeChosen) {
        this.memberFeeChosen = memberFeeChosen;
    }

    /**
     * 会费缴纳可选择缴纳几年
     */
    public void setMemberFeeYearDynamic(final Boolean memberFeeYearDynamic) {
        this.memberFeeYearDynamic = memberFeeYearDynamic;
    }

    /**
     * 自然年缴费模式下仅允许缴纳当前自然年度（与按年可选时长互斥，开启时可选时长应关闭）
     */
    public void setMemberFeeNaturalYearCurrentOnly(final Boolean memberFeeNaturalYearCurrentOnly) {
        this.memberFeeNaturalYearCurrentOnly = memberFeeNaturalYearCurrentOnly;
    }

    /**
     * 允许欠费时长（天）。空=不启用；0=有效期至等于已缴费至。仅固定期限、自然年。
     */
    public void setMemberFeeArrearsDays(final Integer memberFeeArrearsDays) {
        this.memberFeeArrearsDays = memberFeeArrearsDays;
    }

    /**
     * 本次保存是否写入允许欠费时长（含清空）。不入库，避免其它配置保存把该列写成空。
     */
    public void setMemberFeeArrearsDaysSet(final Boolean memberFeeArrearsDaysSet) {
        this.memberFeeArrearsDaysSet = memberFeeArrearsDaysSet;
    }

    public void setShowVoteAnswer(final Boolean showVoteAnswer) {
        this.showVoteAnswer = showVoteAnswer;
    }

    /**
     * 管理后台确认支付是否必须上传支付凭证（超管「客户详情-其他设置」维护，默认关闭）
     */
    public void setAdminPayTicketMust(final Boolean adminPayTicketMust) {
        this.adminPayTicketMust = adminPayTicketMust;
    }

    /**
     * 入会须知
     */
    public void setApplyConfig(final String applyConfig) {
        this.applyConfig = applyConfig;
    }

    /**
     * 入会须知
     */
    public void setDashboardConfig(final DashboardConfigDto dashboardConfig) {
        this.dashboardConfig = dashboardConfig;
    }

    /**
     * 新会员试用期
     */
    public void setMemberProbation(final Byte memberProbation) {
        this.memberProbation = memberProbation;
    }

    /**
     * 可申请入会的类型 1限单位 2限个人 3 单位和个人都可申请
     */
    public void setAccessMemberType(final String accessMemberType) {
        this.accessMemberType = accessMemberType;
    }

    /**
     * 可申请的任职类型 1限个人 2限单位 3单位和个人都可申请任职（库字段 NOT NULL DEFAULT 3）
     */
    public void setAccessOfferType(final Byte accessOfferType) {
        this.accessOfferType = accessOfferType;
    }

    /**
     * 允许非会员申请任职：0 关 1 开，默认 1。
     * 只控制选择个人任职时，没有会籍的人能否继续申请。
     */
    public void setAllowNonMemberOffer(final Byte allowNonMemberOffer) {
        this.allowNonMemberOffer = allowNonMemberOffer;
    }

    /**
     * 每会籍在任任职数量上限；空或 0 表示不限制
     */
    public void setMaxCommitteeOffer(final Integer maxCommitteeOffer) {
        this.maxCommitteeOffer = maxCommitteeOffer;
    }

    /**
     * 本会(总会本级)可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public void setOfferApplyChamberMemberType(final Integer offerApplyChamberMemberType) {
        this.offerApplyChamberMemberType = offerApplyChamberMemberType;
    }

    /**
     * 任职申请的会籍缴费限制：申请人本人会籍已缴费至须不早于该日期；NULL 表示不限制
     */
    public void setOfferApplyPayedTo(final Date offerApplyPayedTo) {
        this.offerApplyPayedTo = offerApplyPayedTo;
    }

    /**
     * 本会(总会本级)可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public void setMemberApplyChamberMemberType(final Integer memberApplyChamberMemberType) {
        this.memberApplyChamberMemberType = memberApplyChamberMemberType;
    }

    /**
     * 是否开启代申请入会
     */
    public void setOpenBehalfApply(final Boolean openBehalfApply) {
        this.openBehalfApply = openBehalfApply;
    }

    /**
     * 申请入会的类型配置 1个人会员 2单位会员
     */
    public void setApplyTypeConfig(final Byte applyTypeConfig) {
        this.applyTypeConfig = applyTypeConfig;
    }

    /**
     * mms登录方式配置 位移运算控制
     *        4 是否显示小程序扫码登录
     *        2 是否显示短信登录
     *        1 是否显示账密登录
     */
    public void setMmsLoginConfig(final Integer mmsLoginConfig) {
        this.mmsLoginConfig = mmsLoginConfig;
    }

    public void setDefaultCompanyCert(final Integer defaultCompanyCert) {
        this.defaultCompanyCert = defaultCompanyCert;
    }

    public void setDefaultPersonalCert(final Integer defaultPersonalCert) {
        this.defaultPersonalCert = defaultPersonalCert;
    }

    public void setDefaultExpertCert(final Integer defaultExpertCert) {
        this.defaultExpertCert = defaultExpertCert;
    }

    public void setDefaultOfferCert(final Integer defaultOfferCert) {
        this.defaultOfferCert = defaultOfferCert;
    }

    public void setDefaultClassHourCert(final Integer defaultClassHourCert) {
        this.defaultClassHourCert = defaultClassHourCert;
    }

    /**
     * 申请成为会员的弹窗提示信息
     */
    public void setMemberApplyTips(final String memberApplyTips) {
        this.memberApplyTips = memberApplyTips;
    }

    /**
     * 0 简单完善 1 详细完善
     */
    public void setMmsImproveType(final Integer mmsImproveType) {
        this.mmsImproveType = mmsImproveType;
    }

    /**
     * {"oweFeeDisplay":true}
     */
    public void setCertConfig(final GlobalCertConfig certConfig) {
        this.certConfig = certConfig;
    }

    /**
     * 关闭新闻已读人员
     */
    public void setHideViews(final Boolean hideViews) {
        this.hideViews = hideViews;
    }

    /**
     * 版本是否支持海外用户
     */
    public void setSupportOverseasUser(final Boolean supportOverseasUser) {
        this.supportOverseasUser = supportOverseasUser;
    }

    /**
     * 默认地区
     */
    public void setDefaultArea(final String defaultArea) {
        this.defaultArea = defaultArea;
    }

    /**
     * 文件库文件是否能下载
     */
    public void setFileDownloadEnable(final Boolean fileDownloadEnable) {
        this.fileDownloadEnable = fileDownloadEnable;
    }

    /**
     * 文件库列表展示全部
     */
    public void setFileShowAll(final Boolean fileShowAll) {
        this.fileShowAll = fileShowAll;
    }

    /**
     * 列表手机号是否掩码
     */
    public void setListCoverMobile(final Boolean listCoverMobile) {
        this.listCoverMobile = listCoverMobile;
    }

    /**
     * 是否开启自动短信发送（仅自动触发生效）
     */
    public void setAutoSmsEnabled(final Boolean autoSmsEnabled) {
        this.autoSmsEnabled = autoSmsEnabled;
    }

    /**
     * 水印配置
     */
    public void setWaterMarkConfig(final String waterMarkConfig) {
        this.waterMarkConfig = waterMarkConfig;
    }

    public void setExpertGuideConfig(final String expertGuideConfig) {
        this.expertGuideConfig = expertGuideConfig;
    }

    /**
     * 个人会员和单位会员是否共用一套编号规则
     */
    public void setSharedMemberNoRule(final Boolean sharedMemberNoRule) {
        this.sharedMemberNoRule = sharedMemberNoRule;
    }

    /**
     * 3.0.9之后可去除
     */
    public void setAvatarMust(final Boolean avatarMust) {
        this.avatarMust = avatarMust;
    }

    /**
     * 文章多少天内显示new标识
     */
    public void setArticleNewFlag(final Integer articleNewFlag) {
        this.articleNewFlag = articleNewFlag;
    }

    /**
     * mms登录页左侧背景图URL
     */
    public void setMmsLoginBgImg(final String mmsLoginBgImg) {
        this.mmsLoginBgImg = mmsLoginBgImg;
    }

    /**
     * 从业者条件查询配置
     */
    public void setPractitionerSearchConfig(final Map<String, Boolean> practitionerSearchConfig) {
        this.practitionerSearchConfig = practitionerSearchConfig;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 会员名片配置
     */
    public void setBusinessCardConfig(final BusinessCardConfigDto businessCardConfig) {
        this.businessCardConfig = businessCardConfig;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyGlobalConfig)) return false;
        final XhyGlobalConfig other = (XhyGlobalConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$supplyLimit = this.getSupplyLimit();
        final Object other$supplyLimit = other.getSupplyLimit();
        if (this$supplyLimit == null ? other$supplyLimit != null : !this$supplyLimit.equals(other$supplyLimit)) return false;
        final Object this$demandLimit = this.getDemandLimit();
        final Object other$demandLimit = other.getDemandLimit();
        if (this$demandLimit == null ? other$demandLimit != null : !this$demandLimit.equals(other$demandLimit)) return false;
        final Object this$sessionYears = this.getSessionYears();
        final Object other$sessionYears = other.getSessionYears();
        if (this$sessionYears == null ? other$sessionYears != null : !this$sessionYears.equals(other$sessionYears)) return false;
        final Object this$justLookFollow = this.getJustLookFollow();
        final Object other$justLookFollow = other.getJustLookFollow();
        if (this$justLookFollow == null ? other$justLookFollow != null : !this$justLookFollow.equals(other$justLookFollow)) return false;
        final Object this$invoiceHeaderCheck = this.getInvoiceHeaderCheck();
        final Object other$invoiceHeaderCheck = other.getInvoiceHeaderCheck();
        if (this$invoiceHeaderCheck == null ? other$invoiceHeaderCheck != null : !this$invoiceHeaderCheck.equals(other$invoiceHeaderCheck)) return false;
        final Object this$independentBranch = this.getIndependentBranch();
        final Object other$independentBranch = other.getIndependentBranch();
        if (this$independentBranch == null ? other$independentBranch != null : !this$independentBranch.equals(other$independentBranch)) return false;
        final Object this$contactEditable = this.getContactEditable();
        final Object other$contactEditable = other.getContactEditable();
        if (this$contactEditable == null ? other$contactEditable != null : !this$contactEditable.equals(other$contactEditable)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$memberCertTemplate = this.getMemberCertTemplate();
        final Object other$memberCertTemplate = other.getMemberCertTemplate();
        if (this$memberCertTemplate == null ? other$memberCertTemplate != null : !this$memberCertTemplate.equals(other$memberCertTemplate)) return false;
        final Object this$memberTypeExist = this.getMemberTypeExist();
        final Object other$memberTypeExist = other.getMemberTypeExist();
        if (this$memberTypeExist == null ? other$memberTypeExist != null : !this$memberTypeExist.equals(other$memberTypeExist)) return false;
        final Object this$memberFeeChosen = this.getMemberFeeChosen();
        final Object other$memberFeeChosen = other.getMemberFeeChosen();
        if (this$memberFeeChosen == null ? other$memberFeeChosen != null : !this$memberFeeChosen.equals(other$memberFeeChosen)) return false;
        final Object this$memberFeeYearDynamic = this.getMemberFeeYearDynamic();
        final Object other$memberFeeYearDynamic = other.getMemberFeeYearDynamic();
        if (this$memberFeeYearDynamic == null ? other$memberFeeYearDynamic != null : !this$memberFeeYearDynamic.equals(other$memberFeeYearDynamic)) return false;
        final Object this$memberFeeNaturalYearCurrentOnly = this.getMemberFeeNaturalYearCurrentOnly();
        final Object other$memberFeeNaturalYearCurrentOnly = other.getMemberFeeNaturalYearCurrentOnly();
        if (this$memberFeeNaturalYearCurrentOnly == null ? other$memberFeeNaturalYearCurrentOnly != null : !this$memberFeeNaturalYearCurrentOnly.equals(other$memberFeeNaturalYearCurrentOnly)) return false;
        final Object this$memberFeeArrearsDays = this.getMemberFeeArrearsDays();
        final Object other$memberFeeArrearsDays = other.getMemberFeeArrearsDays();
        if (this$memberFeeArrearsDays == null ? other$memberFeeArrearsDays != null : !this$memberFeeArrearsDays.equals(other$memberFeeArrearsDays)) return false;
        final Object this$memberFeeArrearsDaysSet = this.getMemberFeeArrearsDaysSet();
        final Object other$memberFeeArrearsDaysSet = other.getMemberFeeArrearsDaysSet();
        if (this$memberFeeArrearsDaysSet == null ? other$memberFeeArrearsDaysSet != null : !this$memberFeeArrearsDaysSet.equals(other$memberFeeArrearsDaysSet)) return false;
        final Object this$showVoteAnswer = this.getShowVoteAnswer();
        final Object other$showVoteAnswer = other.getShowVoteAnswer();
        if (this$showVoteAnswer == null ? other$showVoteAnswer != null : !this$showVoteAnswer.equals(other$showVoteAnswer)) return false;
        final Object this$adminPayTicketMust = this.getAdminPayTicketMust();
        final Object other$adminPayTicketMust = other.getAdminPayTicketMust();
        if (this$adminPayTicketMust == null ? other$adminPayTicketMust != null : !this$adminPayTicketMust.equals(other$adminPayTicketMust)) return false;
        final Object this$memberProbation = this.getMemberProbation();
        final Object other$memberProbation = other.getMemberProbation();
        if (this$memberProbation == null ? other$memberProbation != null : !this$memberProbation.equals(other$memberProbation)) return false;
        final Object this$accessOfferType = this.getAccessOfferType();
        final Object other$accessOfferType = other.getAccessOfferType();
        if (this$accessOfferType == null ? other$accessOfferType != null : !this$accessOfferType.equals(other$accessOfferType)) return false;
        final Object this$allowNonMemberOffer = this.getAllowNonMemberOffer();
        final Object other$allowNonMemberOffer = other.getAllowNonMemberOffer();
        if (this$allowNonMemberOffer == null ? other$allowNonMemberOffer != null : !this$allowNonMemberOffer.equals(other$allowNonMemberOffer)) return false;
        final Object this$maxCommitteeOffer = this.getMaxCommitteeOffer();
        final Object other$maxCommitteeOffer = other.getMaxCommitteeOffer();
        if (this$maxCommitteeOffer == null ? other$maxCommitteeOffer != null : !this$maxCommitteeOffer.equals(other$maxCommitteeOffer)) return false;
        final Object this$offerApplyChamberMemberType = this.getOfferApplyChamberMemberType();
        final Object other$offerApplyChamberMemberType = other.getOfferApplyChamberMemberType();
        if (this$offerApplyChamberMemberType == null ? other$offerApplyChamberMemberType != null : !this$offerApplyChamberMemberType.equals(other$offerApplyChamberMemberType)) return false;
        final Object this$memberApplyChamberMemberType = this.getMemberApplyChamberMemberType();
        final Object other$memberApplyChamberMemberType = other.getMemberApplyChamberMemberType();
        if (this$memberApplyChamberMemberType == null ? other$memberApplyChamberMemberType != null : !this$memberApplyChamberMemberType.equals(other$memberApplyChamberMemberType)) return false;
        final Object this$openBehalfApply = this.getOpenBehalfApply();
        final Object other$openBehalfApply = other.getOpenBehalfApply();
        if (this$openBehalfApply == null ? other$openBehalfApply != null : !this$openBehalfApply.equals(other$openBehalfApply)) return false;
        final Object this$applyTypeConfig = this.getApplyTypeConfig();
        final Object other$applyTypeConfig = other.getApplyTypeConfig();
        if (this$applyTypeConfig == null ? other$applyTypeConfig != null : !this$applyTypeConfig.equals(other$applyTypeConfig)) return false;
        final Object this$mmsLoginConfig = this.getMmsLoginConfig();
        final Object other$mmsLoginConfig = other.getMmsLoginConfig();
        if (this$mmsLoginConfig == null ? other$mmsLoginConfig != null : !this$mmsLoginConfig.equals(other$mmsLoginConfig)) return false;
        final Object this$defaultCompanyCert = this.getDefaultCompanyCert();
        final Object other$defaultCompanyCert = other.getDefaultCompanyCert();
        if (this$defaultCompanyCert == null ? other$defaultCompanyCert != null : !this$defaultCompanyCert.equals(other$defaultCompanyCert)) return false;
        final Object this$defaultPersonalCert = this.getDefaultPersonalCert();
        final Object other$defaultPersonalCert = other.getDefaultPersonalCert();
        if (this$defaultPersonalCert == null ? other$defaultPersonalCert != null : !this$defaultPersonalCert.equals(other$defaultPersonalCert)) return false;
        final Object this$defaultExpertCert = this.getDefaultExpertCert();
        final Object other$defaultExpertCert = other.getDefaultExpertCert();
        if (this$defaultExpertCert == null ? other$defaultExpertCert != null : !this$defaultExpertCert.equals(other$defaultExpertCert)) return false;
        final Object this$defaultOfferCert = this.getDefaultOfferCert();
        final Object other$defaultOfferCert = other.getDefaultOfferCert();
        if (this$defaultOfferCert == null ? other$defaultOfferCert != null : !this$defaultOfferCert.equals(other$defaultOfferCert)) return false;
        final Object this$defaultClassHourCert = this.getDefaultClassHourCert();
        final Object other$defaultClassHourCert = other.getDefaultClassHourCert();
        if (this$defaultClassHourCert == null ? other$defaultClassHourCert != null : !this$defaultClassHourCert.equals(other$defaultClassHourCert)) return false;
        final Object this$mmsImproveType = this.getMmsImproveType();
        final Object other$mmsImproveType = other.getMmsImproveType();
        if (this$mmsImproveType == null ? other$mmsImproveType != null : !this$mmsImproveType.equals(other$mmsImproveType)) return false;
        final Object this$hideViews = this.getHideViews();
        final Object other$hideViews = other.getHideViews();
        if (this$hideViews == null ? other$hideViews != null : !this$hideViews.equals(other$hideViews)) return false;
        final Object this$supportOverseasUser = this.getSupportOverseasUser();
        final Object other$supportOverseasUser = other.getSupportOverseasUser();
        if (this$supportOverseasUser == null ? other$supportOverseasUser != null : !this$supportOverseasUser.equals(other$supportOverseasUser)) return false;
        final Object this$fileDownloadEnable = this.getFileDownloadEnable();
        final Object other$fileDownloadEnable = other.getFileDownloadEnable();
        if (this$fileDownloadEnable == null ? other$fileDownloadEnable != null : !this$fileDownloadEnable.equals(other$fileDownloadEnable)) return false;
        final Object this$fileShowAll = this.getFileShowAll();
        final Object other$fileShowAll = other.getFileShowAll();
        if (this$fileShowAll == null ? other$fileShowAll != null : !this$fileShowAll.equals(other$fileShowAll)) return false;
        final Object this$listCoverMobile = this.getListCoverMobile();
        final Object other$listCoverMobile = other.getListCoverMobile();
        if (this$listCoverMobile == null ? other$listCoverMobile != null : !this$listCoverMobile.equals(other$listCoverMobile)) return false;
        final Object this$autoSmsEnabled = this.getAutoSmsEnabled();
        final Object other$autoSmsEnabled = other.getAutoSmsEnabled();
        if (this$autoSmsEnabled == null ? other$autoSmsEnabled != null : !this$autoSmsEnabled.equals(other$autoSmsEnabled)) return false;
        final Object this$sharedMemberNoRule = this.getSharedMemberNoRule();
        final Object other$sharedMemberNoRule = other.getSharedMemberNoRule();
        if (this$sharedMemberNoRule == null ? other$sharedMemberNoRule != null : !this$sharedMemberNoRule.equals(other$sharedMemberNoRule)) return false;
        final Object this$avatarMust = this.getAvatarMust();
        final Object other$avatarMust = other.getAvatarMust();
        if (this$avatarMust == null ? other$avatarMust != null : !this$avatarMust.equals(other$avatarMust)) return false;
        final Object this$articleNewFlag = this.getArticleNewFlag();
        final Object other$articleNewFlag = other.getArticleNewFlag();
        if (this$articleNewFlag == null ? other$articleNewFlag != null : !this$articleNewFlag.equals(other$articleNewFlag)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$commonMenuRouteIds = this.getCommonMenuRouteIds();
        final Object other$commonMenuRouteIds = other.getCommonMenuRouteIds();
        if (this$commonMenuRouteIds == null ? other$commonMenuRouteIds != null : !this$commonMenuRouteIds.equals(other$commonMenuRouteIds)) return false;
        final Object this$headlineShow = this.getHeadlineShow();
        final Object other$headlineShow = other.getHeadlineShow();
        if (this$headlineShow == null ? other$headlineShow != null : !this$headlineShow.equals(other$headlineShow)) return false;
        final Object this$companyPwd = this.getCompanyPwd();
        final Object other$companyPwd = other.getCompanyPwd();
        if (this$companyPwd == null ? other$companyPwd != null : !this$companyPwd.equals(other$companyPwd)) return false;
        final Object this$userPwd = this.getUserPwd();
        final Object other$userPwd = other.getUserPwd();
        if (this$userPwd == null ? other$userPwd != null : !this$userPwd.equals(other$userPwd)) return false;
        final Object this$privacyStatement = this.getPrivacyStatement();
        final Object other$privacyStatement = other.getPrivacyStatement();
        if (this$privacyStatement == null ? other$privacyStatement != null : !this$privacyStatement.equals(other$privacyStatement)) return false;
        final Object this$commentType = this.getCommentType();
        final Object other$commentType = other.getCommentType();
        if (this$commentType == null ? other$commentType != null : !this$commentType.equals(other$commentType)) return false;
        final Object this$wxChannelId = this.getWxChannelId();
        final Object other$wxChannelId = other.getWxChannelId();
        if (this$wxChannelId == null ? other$wxChannelId != null : !this$wxChannelId.equals(other$wxChannelId)) return false;
        final Object this$couponConfig = this.getCouponConfig();
        final Object other$couponConfig = other.getCouponConfig();
        if (this$couponConfig == null ? other$couponConfig != null : !this$couponConfig.equals(other$couponConfig)) return false;
        final Object this$branchColumnConfig = this.getBranchColumnConfig();
        final Object other$branchColumnConfig = other.getBranchColumnConfig();
        if (this$branchColumnConfig == null ? other$branchColumnConfig != null : !this$branchColumnConfig.equals(other$branchColumnConfig)) return false;
        final Object this$branchCategoryConfig = this.getBranchCategoryConfig();
        final Object other$branchCategoryConfig = other.getBranchCategoryConfig();
        if (this$branchCategoryConfig == null ? other$branchCategoryConfig != null : !this$branchCategoryConfig.equals(other$branchCategoryConfig)) return false;
        final Object this$paymentDescription = this.getPaymentDescription();
        final Object other$paymentDescription = other.getPaymentDescription();
        if (this$paymentDescription == null ? other$paymentDescription != null : !this$paymentDescription.equals(other$paymentDescription)) return false;
        final Object this$applyConfig = this.getApplyConfig();
        final Object other$applyConfig = other.getApplyConfig();
        if (this$applyConfig == null ? other$applyConfig != null : !this$applyConfig.equals(other$applyConfig)) return false;
        final Object this$dashboardConfig = this.getDashboardConfig();
        final Object other$dashboardConfig = other.getDashboardConfig();
        if (this$dashboardConfig == null ? other$dashboardConfig != null : !this$dashboardConfig.equals(other$dashboardConfig)) return false;
        final Object this$accessMemberType = this.getAccessMemberType();
        final Object other$accessMemberType = other.getAccessMemberType();
        if (this$accessMemberType == null ? other$accessMemberType != null : !this$accessMemberType.equals(other$accessMemberType)) return false;
        final Object this$offerApplyPayedTo = this.getOfferApplyPayedTo();
        final Object other$offerApplyPayedTo = other.getOfferApplyPayedTo();
        if (this$offerApplyPayedTo == null ? other$offerApplyPayedTo != null : !this$offerApplyPayedTo.equals(other$offerApplyPayedTo)) return false;
        final Object this$memberApplyTips = this.getMemberApplyTips();
        final Object other$memberApplyTips = other.getMemberApplyTips();
        if (this$memberApplyTips == null ? other$memberApplyTips != null : !this$memberApplyTips.equals(other$memberApplyTips)) return false;
        final Object this$certConfig = this.getCertConfig();
        final Object other$certConfig = other.getCertConfig();
        if (this$certConfig == null ? other$certConfig != null : !this$certConfig.equals(other$certConfig)) return false;
        final Object this$defaultArea = this.getDefaultArea();
        final Object other$defaultArea = other.getDefaultArea();
        if (this$defaultArea == null ? other$defaultArea != null : !this$defaultArea.equals(other$defaultArea)) return false;
        final Object this$waterMarkConfig = this.getWaterMarkConfig();
        final Object other$waterMarkConfig = other.getWaterMarkConfig();
        if (this$waterMarkConfig == null ? other$waterMarkConfig != null : !this$waterMarkConfig.equals(other$waterMarkConfig)) return false;
        final Object this$expertGuideConfig = this.getExpertGuideConfig();
        final Object other$expertGuideConfig = other.getExpertGuideConfig();
        if (this$expertGuideConfig == null ? other$expertGuideConfig != null : !this$expertGuideConfig.equals(other$expertGuideConfig)) return false;
        final Object this$mmsLoginBgImg = this.getMmsLoginBgImg();
        final Object other$mmsLoginBgImg = other.getMmsLoginBgImg();
        if (this$mmsLoginBgImg == null ? other$mmsLoginBgImg != null : !this$mmsLoginBgImg.equals(other$mmsLoginBgImg)) return false;
        final Object this$practitionerSearchConfig = this.getPractitionerSearchConfig();
        final Object other$practitionerSearchConfig = other.getPractitionerSearchConfig();
        if (this$practitionerSearchConfig == null ? other$practitionerSearchConfig != null : !this$practitionerSearchConfig.equals(other$practitionerSearchConfig)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$businessCardConfig = this.getBusinessCardConfig();
        final Object other$businessCardConfig = other.getBusinessCardConfig();
        if (this$businessCardConfig == null ? other$businessCardConfig != null : !this$businessCardConfig.equals(other$businessCardConfig)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyGlobalConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $supplyLimit = this.getSupplyLimit();
        result = result * PRIME + ($supplyLimit == null ? 43 : $supplyLimit.hashCode());
        final Object $demandLimit = this.getDemandLimit();
        result = result * PRIME + ($demandLimit == null ? 43 : $demandLimit.hashCode());
        final Object $sessionYears = this.getSessionYears();
        result = result * PRIME + ($sessionYears == null ? 43 : $sessionYears.hashCode());
        final Object $justLookFollow = this.getJustLookFollow();
        result = result * PRIME + ($justLookFollow == null ? 43 : $justLookFollow.hashCode());
        final Object $invoiceHeaderCheck = this.getInvoiceHeaderCheck();
        result = result * PRIME + ($invoiceHeaderCheck == null ? 43 : $invoiceHeaderCheck.hashCode());
        final Object $independentBranch = this.getIndependentBranch();
        result = result * PRIME + ($independentBranch == null ? 43 : $independentBranch.hashCode());
        final Object $contactEditable = this.getContactEditable();
        result = result * PRIME + ($contactEditable == null ? 43 : $contactEditable.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberCertTemplate = this.getMemberCertTemplate();
        result = result * PRIME + ($memberCertTemplate == null ? 43 : $memberCertTemplate.hashCode());
        final Object $memberTypeExist = this.getMemberTypeExist();
        result = result * PRIME + ($memberTypeExist == null ? 43 : $memberTypeExist.hashCode());
        final Object $memberFeeChosen = this.getMemberFeeChosen();
        result = result * PRIME + ($memberFeeChosen == null ? 43 : $memberFeeChosen.hashCode());
        final Object $memberFeeYearDynamic = this.getMemberFeeYearDynamic();
        result = result * PRIME + ($memberFeeYearDynamic == null ? 43 : $memberFeeYearDynamic.hashCode());
        final Object $memberFeeNaturalYearCurrentOnly = this.getMemberFeeNaturalYearCurrentOnly();
        result = result * PRIME + ($memberFeeNaturalYearCurrentOnly == null ? 43 : $memberFeeNaturalYearCurrentOnly.hashCode());
        final Object $memberFeeArrearsDays = this.getMemberFeeArrearsDays();
        result = result * PRIME + ($memberFeeArrearsDays == null ? 43 : $memberFeeArrearsDays.hashCode());
        final Object $memberFeeArrearsDaysSet = this.getMemberFeeArrearsDaysSet();
        result = result * PRIME + ($memberFeeArrearsDaysSet == null ? 43 : $memberFeeArrearsDaysSet.hashCode());
        final Object $showVoteAnswer = this.getShowVoteAnswer();
        result = result * PRIME + ($showVoteAnswer == null ? 43 : $showVoteAnswer.hashCode());
        final Object $adminPayTicketMust = this.getAdminPayTicketMust();
        result = result * PRIME + ($adminPayTicketMust == null ? 43 : $adminPayTicketMust.hashCode());
        final Object $memberProbation = this.getMemberProbation();
        result = result * PRIME + ($memberProbation == null ? 43 : $memberProbation.hashCode());
        final Object $accessOfferType = this.getAccessOfferType();
        result = result * PRIME + ($accessOfferType == null ? 43 : $accessOfferType.hashCode());
        final Object $allowNonMemberOffer = this.getAllowNonMemberOffer();
        result = result * PRIME + ($allowNonMemberOffer == null ? 43 : $allowNonMemberOffer.hashCode());
        final Object $maxCommitteeOffer = this.getMaxCommitteeOffer();
        result = result * PRIME + ($maxCommitteeOffer == null ? 43 : $maxCommitteeOffer.hashCode());
        final Object $offerApplyChamberMemberType = this.getOfferApplyChamberMemberType();
        result = result * PRIME + ($offerApplyChamberMemberType == null ? 43 : $offerApplyChamberMemberType.hashCode());
        final Object $memberApplyChamberMemberType = this.getMemberApplyChamberMemberType();
        result = result * PRIME + ($memberApplyChamberMemberType == null ? 43 : $memberApplyChamberMemberType.hashCode());
        final Object $openBehalfApply = this.getOpenBehalfApply();
        result = result * PRIME + ($openBehalfApply == null ? 43 : $openBehalfApply.hashCode());
        final Object $applyTypeConfig = this.getApplyTypeConfig();
        result = result * PRIME + ($applyTypeConfig == null ? 43 : $applyTypeConfig.hashCode());
        final Object $mmsLoginConfig = this.getMmsLoginConfig();
        result = result * PRIME + ($mmsLoginConfig == null ? 43 : $mmsLoginConfig.hashCode());
        final Object $defaultCompanyCert = this.getDefaultCompanyCert();
        result = result * PRIME + ($defaultCompanyCert == null ? 43 : $defaultCompanyCert.hashCode());
        final Object $defaultPersonalCert = this.getDefaultPersonalCert();
        result = result * PRIME + ($defaultPersonalCert == null ? 43 : $defaultPersonalCert.hashCode());
        final Object $defaultExpertCert = this.getDefaultExpertCert();
        result = result * PRIME + ($defaultExpertCert == null ? 43 : $defaultExpertCert.hashCode());
        final Object $defaultOfferCert = this.getDefaultOfferCert();
        result = result * PRIME + ($defaultOfferCert == null ? 43 : $defaultOfferCert.hashCode());
        final Object $defaultClassHourCert = this.getDefaultClassHourCert();
        result = result * PRIME + ($defaultClassHourCert == null ? 43 : $defaultClassHourCert.hashCode());
        final Object $mmsImproveType = this.getMmsImproveType();
        result = result * PRIME + ($mmsImproveType == null ? 43 : $mmsImproveType.hashCode());
        final Object $hideViews = this.getHideViews();
        result = result * PRIME + ($hideViews == null ? 43 : $hideViews.hashCode());
        final Object $supportOverseasUser = this.getSupportOverseasUser();
        result = result * PRIME + ($supportOverseasUser == null ? 43 : $supportOverseasUser.hashCode());
        final Object $fileDownloadEnable = this.getFileDownloadEnable();
        result = result * PRIME + ($fileDownloadEnable == null ? 43 : $fileDownloadEnable.hashCode());
        final Object $fileShowAll = this.getFileShowAll();
        result = result * PRIME + ($fileShowAll == null ? 43 : $fileShowAll.hashCode());
        final Object $listCoverMobile = this.getListCoverMobile();
        result = result * PRIME + ($listCoverMobile == null ? 43 : $listCoverMobile.hashCode());
        final Object $autoSmsEnabled = this.getAutoSmsEnabled();
        result = result * PRIME + ($autoSmsEnabled == null ? 43 : $autoSmsEnabled.hashCode());
        final Object $sharedMemberNoRule = this.getSharedMemberNoRule();
        result = result * PRIME + ($sharedMemberNoRule == null ? 43 : $sharedMemberNoRule.hashCode());
        final Object $avatarMust = this.getAvatarMust();
        result = result * PRIME + ($avatarMust == null ? 43 : $avatarMust.hashCode());
        final Object $articleNewFlag = this.getArticleNewFlag();
        result = result * PRIME + ($articleNewFlag == null ? 43 : $articleNewFlag.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $commonMenuRouteIds = this.getCommonMenuRouteIds();
        result = result * PRIME + ($commonMenuRouteIds == null ? 43 : $commonMenuRouteIds.hashCode());
        final Object $headlineShow = this.getHeadlineShow();
        result = result * PRIME + ($headlineShow == null ? 43 : $headlineShow.hashCode());
        final Object $companyPwd = this.getCompanyPwd();
        result = result * PRIME + ($companyPwd == null ? 43 : $companyPwd.hashCode());
        final Object $userPwd = this.getUserPwd();
        result = result * PRIME + ($userPwd == null ? 43 : $userPwd.hashCode());
        final Object $privacyStatement = this.getPrivacyStatement();
        result = result * PRIME + ($privacyStatement == null ? 43 : $privacyStatement.hashCode());
        final Object $commentType = this.getCommentType();
        result = result * PRIME + ($commentType == null ? 43 : $commentType.hashCode());
        final Object $wxChannelId = this.getWxChannelId();
        result = result * PRIME + ($wxChannelId == null ? 43 : $wxChannelId.hashCode());
        final Object $couponConfig = this.getCouponConfig();
        result = result * PRIME + ($couponConfig == null ? 43 : $couponConfig.hashCode());
        final Object $branchColumnConfig = this.getBranchColumnConfig();
        result = result * PRIME + ($branchColumnConfig == null ? 43 : $branchColumnConfig.hashCode());
        final Object $branchCategoryConfig = this.getBranchCategoryConfig();
        result = result * PRIME + ($branchCategoryConfig == null ? 43 : $branchCategoryConfig.hashCode());
        final Object $paymentDescription = this.getPaymentDescription();
        result = result * PRIME + ($paymentDescription == null ? 43 : $paymentDescription.hashCode());
        final Object $applyConfig = this.getApplyConfig();
        result = result * PRIME + ($applyConfig == null ? 43 : $applyConfig.hashCode());
        final Object $dashboardConfig = this.getDashboardConfig();
        result = result * PRIME + ($dashboardConfig == null ? 43 : $dashboardConfig.hashCode());
        final Object $accessMemberType = this.getAccessMemberType();
        result = result * PRIME + ($accessMemberType == null ? 43 : $accessMemberType.hashCode());
        final Object $offerApplyPayedTo = this.getOfferApplyPayedTo();
        result = result * PRIME + ($offerApplyPayedTo == null ? 43 : $offerApplyPayedTo.hashCode());
        final Object $memberApplyTips = this.getMemberApplyTips();
        result = result * PRIME + ($memberApplyTips == null ? 43 : $memberApplyTips.hashCode());
        final Object $certConfig = this.getCertConfig();
        result = result * PRIME + ($certConfig == null ? 43 : $certConfig.hashCode());
        final Object $defaultArea = this.getDefaultArea();
        result = result * PRIME + ($defaultArea == null ? 43 : $defaultArea.hashCode());
        final Object $waterMarkConfig = this.getWaterMarkConfig();
        result = result * PRIME + ($waterMarkConfig == null ? 43 : $waterMarkConfig.hashCode());
        final Object $expertGuideConfig = this.getExpertGuideConfig();
        result = result * PRIME + ($expertGuideConfig == null ? 43 : $expertGuideConfig.hashCode());
        final Object $mmsLoginBgImg = this.getMmsLoginBgImg();
        result = result * PRIME + ($mmsLoginBgImg == null ? 43 : $mmsLoginBgImg.hashCode());
        final Object $practitionerSearchConfig = this.getPractitionerSearchConfig();
        result = result * PRIME + ($practitionerSearchConfig == null ? 43 : $practitionerSearchConfig.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $businessCardConfig = this.getBusinessCardConfig();
        result = result * PRIME + ($businessCardConfig == null ? 43 : $businessCardConfig.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyGlobalConfig(id=" + this.getId() + ", commonMenuRouteIds=" + this.getCommonMenuRouteIds() + ", supplyLimit=" + this.getSupplyLimit() + ", demandLimit=" + this.getDemandLimit() + ", headlineShow=" + this.getHeadlineShow() + ", companyPwd=" + this.getCompanyPwd() + ", userPwd=" + this.getUserPwd() + ", privacyStatement=" + this.getPrivacyStatement() + ", commentType=" + this.getCommentType() + ", sessionYears=" + this.getSessionYears() + ", justLookFollow=" + this.getJustLookFollow() + ", invoiceHeaderCheck=" + this.getInvoiceHeaderCheck() + ", independentBranch=" + this.getIndependentBranch() + ", contactEditable=" + this.getContactEditable() + ", showType=" + this.getShowType() + ", wxChannelId=" + this.getWxChannelId() + ", couponConfig=" + this.getCouponConfig() + ", memberCertTemplate=" + this.getMemberCertTemplate() + ", memberTypeExist=" + this.getMemberTypeExist() + ", branchColumnConfig=" + this.getBranchColumnConfig() + ", branchCategoryConfig=" + this.getBranchCategoryConfig() + ", paymentDescription=" + this.getPaymentDescription() + ", memberFeeChosen=" + this.getMemberFeeChosen() + ", memberFeeYearDynamic=" + this.getMemberFeeYearDynamic() + ", memberFeeNaturalYearCurrentOnly=" + this.getMemberFeeNaturalYearCurrentOnly() + ", memberFeeArrearsDays=" + this.getMemberFeeArrearsDays() + ", memberFeeArrearsDaysSet=" + this.getMemberFeeArrearsDaysSet() + ", showVoteAnswer=" + this.getShowVoteAnswer() + ", adminPayTicketMust=" + this.getAdminPayTicketMust() + ", applyConfig=" + this.getApplyConfig() + ", dashboardConfig=" + this.getDashboardConfig() + ", memberProbation=" + this.getMemberProbation() + ", accessMemberType=" + this.getAccessMemberType() + ", accessOfferType=" + this.getAccessOfferType() + ", allowNonMemberOffer=" + this.getAllowNonMemberOffer() + ", maxCommitteeOffer=" + this.getMaxCommitteeOffer() + ", offerApplyChamberMemberType=" + this.getOfferApplyChamberMemberType() + ", offerApplyPayedTo=" + this.getOfferApplyPayedTo() + ", memberApplyChamberMemberType=" + this.getMemberApplyChamberMemberType() + ", openBehalfApply=" + this.getOpenBehalfApply() + ", applyTypeConfig=" + this.getApplyTypeConfig() + ", mmsLoginConfig=" + this.getMmsLoginConfig() + ", defaultCompanyCert=" + this.getDefaultCompanyCert() + ", defaultPersonalCert=" + this.getDefaultPersonalCert() + ", defaultExpertCert=" + this.getDefaultExpertCert() + ", defaultOfferCert=" + this.getDefaultOfferCert() + ", defaultClassHourCert=" + this.getDefaultClassHourCert() + ", memberApplyTips=" + this.getMemberApplyTips() + ", mmsImproveType=" + this.getMmsImproveType() + ", certConfig=" + this.getCertConfig() + ", hideViews=" + this.getHideViews() + ", supportOverseasUser=" + this.getSupportOverseasUser() + ", defaultArea=" + this.getDefaultArea() + ", fileDownloadEnable=" + this.getFileDownloadEnable() + ", fileShowAll=" + this.getFileShowAll() + ", listCoverMobile=" + this.getListCoverMobile() + ", autoSmsEnabled=" + this.getAutoSmsEnabled() + ", waterMarkConfig=" + this.getWaterMarkConfig() + ", expertGuideConfig=" + this.getExpertGuideConfig() + ", sharedMemberNoRule=" + this.getSharedMemberNoRule() + ", avatarMust=" + this.getAvatarMust() + ", articleNewFlag=" + this.getArticleNewFlag() + ", mmsLoginBgImg=" + this.getMmsLoginBgImg() + ", practitionerSearchConfig=" + this.getPractitionerSearchConfig() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", businessCardConfig=" + this.getBusinessCardConfig() + ", shId=" + this.getShId() + ")";
    }
}
