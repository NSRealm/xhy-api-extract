package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.annotation.SecCheck;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import com.shy.common.util.CommonUtil;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_activity`")
public class XhyActivity implements Serializable, TenantShIdBody {
    /**
     * 主键id，确定某一活动
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "商会id不能为空！")
    private Integer shId;
    /**
     * 活动主题
     */
    @Column(name = "`title`")
    @NotBlank(message = "活动标题不能为空！")
    @SecCheck
    private String title;
    /**
     * 活动配图；编辑时空串表示清空，未传或 null 表示保留原值。
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 活动简介
     */
    @Column(name = "`foreword`")
    private String foreword;
    /**
     * 活动开始时间
     */
    @Column(name = "`activity_start_time`")
    private Date activityStartTime;
    /**
     * 活动结束时间
     */
    @Column(name = "`activity_end_time`")
    private Date activityEndTime;
    /**
     * 活动地址
     */
    @Column(name = "`activity_address`")
    private String activityAddress;
    /**
     * 主办单位介绍
     */
    @Column(name = "`organizers_introduction`")
    private String organizersIntroduction;
    /**
     * 协办单位介绍
     */
    @Column(name = "`co_organizers_introduction`")
    private String coOrganizersIntroduction;
    @Column(name = "`guidance_unit`")
    private String guidanceUnit;
    /**
     * 赞助单位
     */
    @Column(name = "`sponsor`")
    private String sponsor;
    @Column(name = "`note`")
    private String note;
    /**
     * 参加人员
     */
    @Column(name = "`participants`")
    private String participants;
    /**
     * 发布时间，或上线时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 发布的状态
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    /**
     * 会员大会指定参与的组织架构
     */
    @Column(name = "`org_id`")
    private Integer orgId;
    @Column(name = "`public_status`")
    private Boolean publicStatus;
    /**
     * 是否允许重复签到
     */
    @Column(name = "`check_repeat`")
    private Boolean checkRepeat;
    /**
     * 是否开启签到打卡：1开启 0关闭
     * 打卡与签到分开处理：扫码即记录、免签名免提交，可重复打卡，不回写 check_status
     */
    @Column(name = "`check_in`")
    private Boolean checkIn;
    /**
     * 通行证配置
     */
    @Column(name = "`sign_up_card_config`")
    private String signUpCardConfig;
    /**
     * 活动审核状态 -1: 拒绝 0: 待审核 1: 已通过
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 关联表决分组id 默认0无分组
     */
    @Column(name = "`vote_classification`")
    private Long voteClassification;
    /**
     * 审核拒绝缘由
     */
    @Column(name = "`reject_reason`")
    private String rejectReason;
    @Column(name = "`on_top`")
    private Boolean onTop;
    @Column(name = "`on_hot`")
    private Boolean onHot;
    @Column(name = "`show_registers`")
    private Boolean showRegisters;
    @Column(name = "`search_register_enable`")
    private Boolean searchRegisterEnable;
    @Column(name = "`show_agenda`")
    private Boolean showAgenda;
    /**
     * 活动介绍入口是否显示（长辈版入口清单用），默认 1
     */
    @Column(name = "`show_intro`")
    private Boolean showIntro;
    /**
     * 活动报名页长辈版展示开关，默认 0（关闭时走原详情页）
     */
    @Column(name = "`signup_senior_mode_enable`")
    private Boolean signupSeniorModeEnable;
    /**
     * 长辈版入口顺序，逗号分隔，元素为内置 key 或 icon:{id}
     */
    @Column(name = "`signup_senior_entry_order`")
    private String signupSeniorEntryOrder;
    /**
     * 长辈版主色，空表示跟随协会主题色
     */
    @Column(name = "`signup_senior_theme_color`")
    private String signupSeniorThemeColor;
    @Column(name = "`show_registers_type`")
    private Boolean showRegistersType;
    @Column(name = "branch_partake")
    private Boolean branchPartake;
    @Column(name = "`show_user_num`")
    private Boolean showUserNum;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 活动分类 id，多个逗号分隔
     */
    @Column(name = "`classification_id`")
    private String classificationId;
    /**
     * 0-不用捐赠，1-可以捐赠
     */
    @Column(name = "`allow_donate`")
    private Integer allowDonate;
    /**
     * 分会id，默认为0
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    @Column(name = "`activity_type`")
    @NotNull(message = "活动类型不能为空")
    private Integer activityType;
    /**
     * 承办方介绍
     */
    @Column(name = "`undertaker_introduction`")
    private String undertakerIntroduction;
    /**
     * 1-禁止评论
     */
    @Column(name = "`forbid_comment`")
    private Integer forbidComment;
    /**
     * 活动标签
     */
    @Column(name = "`tag`")
    private String tag;
    /**
     * 活动live现场背景图
     */
    @Column(name = "`live_img`")
    private String liveImg;
    /**
     * 是否可以现场直接签到
     */
    @Column(name = "`live_check`")
    private String liveCheck;
    @Column(name = "`gps`")
    private Integer gps;
    @Column(name = "`check_out_gps`")
    private Integer checkOutGps;
    @Column(name = "`longitude`")
    private String longitude;
    @Column(name = "`latitude`")
    private String latitude;
    @Column(name = "`check_range`")
    private Integer checkRange;
    /**
     * 0-不用报名，1-需要报名
     */
    @Column(name = "`need_registration`")
    private Integer needRegistration;
    @Column(name = "`need_sign`")
    private Integer needSign;
    /**
     * 活动预告
     */
    @Column(name = "`article`")
    @SecCheck
    private String article;
    @Column(name = "`photo_start_time`")
    private Date photoStartTime;
    @Column(name = "`photo_end_time`")
    private Date photoEndTime;
    @Column(name = "`prevention_audit`")
    private Boolean preventionAudit;
    /**
     * 报名时的活动环节(议程)是否集中显示 1:集中显示 0:分开显示
     */
    @Column(name = "`agenda_centralized`")
    private Boolean agendaCentralized;
    @Column(name = "`sign_with_code`")
    private Boolean signWithCode;
    /**
     * 是否开启签到 0不开启 1手写签到 2拍照打卡 ActivitySignTypeEnum
     */
    @Column(name = "hand_signed")
    private Integer handSigned;
    @Column(name = "album_id")
    private Integer albumId;
    /**
     * 活动是否独立管理 false
     */
    @Column(name = "independent_manage")
    private Boolean independentManage;
    /**
     * 关联的问卷调查id/考试ID
     */
    @Column(name = "relate_id")
    private Long relateId;
    /**
     * 关联类型 1 问卷 2 考试
     */
    @Column(name = "relate_type")
    private Integer relateType;
    /**
     * 活动主持人
     */
    @Column(name = "host_user_id")
    private Long hostUserId;
    /**
     * 活动创建人
     */
    @Column(name = "create_user_id")
    private Long createUserId;
    /**
     * 活动管理人
     */
    @Column(name = "`admin_user_list`")
    @ColumnType(typeHandler = JsonArrayTypeHandler.class)
    private JSONArray adminUserList;
    /**
     * 关联的服务窗口id（zp_member_service.id），0或null表示未关联
     */
    @Column(name = "`member_service_id`")
    private Integer memberServiceId;
    /**
     * 服务窗口按钮自定义文字（小程序活动详情页右下角悬浮按钮），最多4个字符，为空则显示默认"服务窗口"
     */
    @Column(name = "`member_service_btn_text`")
    private String memberServiceBtnText;
    /**
     * 费用说明/备注（与 feeDesc 拆分），真源在 xhy_sign_up_info.fee_remark，由报名配置组装；xhy_activity.fee_remark 待稳定后删列
     */
    @Transient
    private String feeRemark;
    @Transient
    private String feeDesc;
    @Transient
    private Integer viewCount;
    @Transient
    private Integer viewDisplay;
    @Transient
    private Boolean liveAudit;
    @Transient
    private String signUpCode;
    /**
     * 是否开启折扣
     */
    @Transient
    private Boolean openDiscount;
    /**
     * 是否开启任职折扣（与会员折扣各自独立开关）
     */
    @Transient
    private Boolean openOfferDiscount;
    /**
     * 参加活动获取活跃度积分
     */
    @Transient
    private Float pointActive;
    @Transient
    private Integer registrationNum;
    @Transient
    private Integer certId;
    /**
     * 参加活动获取贡献度
     */
    @Transient
    private Float pointContribution;
    /**
     * 参加活动需要的缴纳费用
     */
    @Transient
    private BigDecimal cost;
    /**
     * 0 - 不能多人报名 1 - 可以多人报名
     */
    @Transient
    private Boolean canMultiRegister;
    /**
     * 是否允许会员端批量导入报名
     */
    @Transient
    private Boolean canImportRegister;
    /**
     * 0 - 不能本人报名 1 - 可以本人报名
     */
    @Transient
    private Boolean canSelfRegister;
    /**
     * 是否开启单位报名
     */
    @Transient
    private Boolean canCompanyRegister;
    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    @Transient
    private Boolean companyAuditRequired;
    /**
     * 是否支持购买企业码
     */
    @Transient
    private Boolean canCodeBuy;
    /**
     * 0 - 不能取消报名 1 - 可以取消报名
     */
    @Transient
    private Boolean canCancel;
    /**
     * 现场支付
     */
    @Transient
    private Boolean livePay;
    /**
     * 0-不用审核，1-需要审核非会员 2需要审核所有人 3-仅会员可报名 4-仅会员并且需要审核
     */
    @Transient
    private Integer needAudit;
    /**
     * 报名开始 时间
     */
    @Transient
    private Date registrationBeginsTime;
    /**
     * 报名结束时间
     */
    @Transient
    private Date registrationEndTime;
    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）：仅用于「活动设置模板 → 新建活动」时透传给报名配置行
     */
    @Transient
    private String regPayStartTime;
    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    @Transient
    private String regPayEndTime;
    @Transient
    private Date nowTime;
    @Transient
    private String branchName;
    @Transient
    private String typeName;
    @Transient
    private List<TkActivityAgenda> agendaList;
    @Transient
    private List<XhySignUpGroup> groupList;
    @Transient
    private List<XhySignUpFee> feeList;
    // 分账比例信息
    @Transient
    private List<ZpBillingRatioConfig> billingRatioConfigList;
    // 分账延迟天数
    @Transient
    private Integer divideDelayDay;
    @Transient
    private ZpActivityLive activityLive;
    @Transient
    private ZpActivityJump activityJump;
    @Transient
    private ZpTencentMeeting tencentMeeting;
    @Transient
    private Integer registerCount;
    @Transient
    private List<ZpActivityOrganizersConfig> organizersConfigs;
    @Transient
    private Integer canInvoice;
    @Transient
    private Boolean enableSpecialTicket;
    @Transient
    private Boolean offlinePay;
    @Transient
    private String payInstruction;
    @Transient
    private String certLevel;
    @Transient
    private String certName;
    @Transient
    private Boolean needUploadCert;
    @Transient
    private Integer payAccountId;
    /**
     * 0表示不取消，1表示取消活动
     */
    @Transient
    private Integer activityCancel;
    @Transient
    private Long suId;
    /**
     * 已报名人数
     */
    @Transient
    private Integer registrationAlready;
    /**
     * 创建人名称
     */
    @Transient
    private String createUsername;
    /**
     * 主持人/讲师姓名
     */
    @Transient
    private String hostUsername;
    /**
     * 免责声明
     */
    @Transient
    private String disclaimer;
    /**
     * 报名通告
     */
    @Transient
    private String registrationNotice;
    /**
     * 取消报名须知
     */
    @Transient
    private String cancelNotice;
    @Transient
    private Boolean hasSignUp;
    @Transient
    private Integer pointRuleId;
    @Transient
    private Integer questionnaireId;
    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    @Transient
    private Boolean needSignCredit;
    /**
     * 自动发证条件，仅用于创建活动时写入报名配置：0不自动 1报名成功 3签到成功。
     */
    @Transient
    private Integer certAwardCondition;
    /**
     * 该活动是否存在物料信息
     */
    @Transient
    private Boolean isExistMaterial;
    /**
     * 多人报名人数限制
     */
    @Transient
    private Integer multiRegisterLimit;
    /**
     * 报名时必须具有的证书id
     */
    @Transient
    private Integer needCertId;
    /**
     * 审核通过后缴费，创建时由模板/平台默认写入
     */
    @Transient
    private Boolean payAfterAudit;
    /**
     * 选中的活动设置模板
     */
    @Transient
    private Integer settingTemplateId;
    /**
     * 模板母本 formId；创建时按复制活动同一路径 copyForm 再挂报名行，忽略客户端传入
     */
    @Transient
    private Long pendingFormId;
    /**
     * 创建时由模板/平台默认灌入的支付开票快照
     */
    @Transient
    private JSONObject paySet;
    /**
     * 团购开关，创建时由模板/平台默认写入，真源在报名配置
     */
    @Transient
    private Boolean groupDiscountEnable;
    @Transient
    private Integer groupDiscountNum;
    @Transient
    private BigDecimal groupDiscount;
    @Transient
    private Integer groupPreferType;
    /**
     * 黑名单标签，创建时由模板写入报名行
     */
    @Transient
    private Integer blacklistTag;
    /**
     * 是否展示专家，创建时由模板写入报名行
     */
    @Transient
    private Boolean expertShow;

    //为了兼容4.1.0以下微信小程序
    public Integer getQuestionnaireId() {
        if (relateId != null && relateType != null && relateType == 1) {
            return relateId.intValue();
        }
        return questionnaireId;
    }

    //为了兼容4.6以下微信小程序（多分类时取首个）
    public Integer getCategorySn() {
        List<Integer> ids = CommonUtil.parseCsvIds(classificationId);
        return ids.isEmpty() ? 0 : ids.get(0);
    }

    private static final long serialVersionUID = 1L;

    public Date getNowTime() {
        return new Date();
    }

    public XhyActivity() {
    }

    /**
     * 主键id，确定某一活动
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动配图；编辑时空串表示清空，未传或 null 表示保留原值。
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 活动简介
     */
    public String getForeword() {
        return this.foreword;
    }

    /**
     * 活动开始时间
     */
    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    /**
     * 活动地址
     */
    public String getActivityAddress() {
        return this.activityAddress;
    }

    /**
     * 主办单位介绍
     */
    public String getOrganizersIntroduction() {
        return this.organizersIntroduction;
    }

    /**
     * 协办单位介绍
     */
    public String getCoOrganizersIntroduction() {
        return this.coOrganizersIntroduction;
    }

    public String getGuidanceUnit() {
        return this.guidanceUnit;
    }

    /**
     * 赞助单位
     */
    public String getSponsor() {
        return this.sponsor;
    }

    public String getNote() {
        return this.note;
    }

    /**
     * 参加人员
     */
    public String getParticipants() {
        return this.participants;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 会员大会指定参与的组织架构
     */
    public Integer getOrgId() {
        return this.orgId;
    }

    public Boolean getPublicStatus() {
        return this.publicStatus;
    }

    /**
     * 是否允许重复签到
     */
    public Boolean getCheckRepeat() {
        return this.checkRepeat;
    }

    /**
     * 是否开启签到打卡：1开启 0关闭
     * 打卡与签到分开处理：扫码即记录、免签名免提交，可重复打卡，不回写 check_status
     */
    public Boolean getCheckIn() {
        return this.checkIn;
    }

    /**
     * 通行证配置
     */
    public String getSignUpCardConfig() {
        return this.signUpCardConfig;
    }

    /**
     * 活动审核状态 -1: 拒绝 0: 待审核 1: 已通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 关联表决分组id 默认0无分组
     */
    public Long getVoteClassification() {
        return this.voteClassification;
    }

    /**
     * 审核拒绝缘由
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    public Boolean getOnTop() {
        return this.onTop;
    }

    public Boolean getOnHot() {
        return this.onHot;
    }

    public Boolean getShowRegisters() {
        return this.showRegisters;
    }

    public Boolean getSearchRegisterEnable() {
        return this.searchRegisterEnable;
    }

    public Boolean getShowAgenda() {
        return this.showAgenda;
    }

    /**
     * 活动介绍入口是否显示（长辈版入口清单用），默认 1
     */
    public Boolean getShowIntro() {
        return this.showIntro;
    }

    /**
     * 活动报名页长辈版展示开关，默认 0（关闭时走原详情页）
     */
    public Boolean getSignupSeniorModeEnable() {
        return this.signupSeniorModeEnable;
    }

    /**
     * 长辈版入口顺序，逗号分隔，元素为内置 key 或 icon:{id}
     */
    public String getSignupSeniorEntryOrder() {
        return this.signupSeniorEntryOrder;
    }

    /**
     * 长辈版主色，空表示跟随协会主题色
     */
    public String getSignupSeniorThemeColor() {
        return this.signupSeniorThemeColor;
    }

    public Boolean getShowRegistersType() {
        return this.showRegistersType;
    }

    public Boolean getBranchPartake() {
        return this.branchPartake;
    }

    public Boolean getShowUserNum() {
        return this.showUserNum;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 活动分类 id，多个逗号分隔
     */
    public String getClassificationId() {
        return this.classificationId;
    }

    /**
     * 0-不用捐赠，1-可以捐赠
     */
    public Integer getAllowDonate() {
        return this.allowDonate;
    }

    /**
     * 分会id，默认为0
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 承办方介绍
     */
    public String getUndertakerIntroduction() {
        return this.undertakerIntroduction;
    }

    /**
     * 1-禁止评论
     */
    public Integer getForbidComment() {
        return this.forbidComment;
    }

    /**
     * 活动标签
     */
    public String getTag() {
        return this.tag;
    }

    /**
     * 活动live现场背景图
     */
    public String getLiveImg() {
        return this.liveImg;
    }

    /**
     * 是否可以现场直接签到
     */
    public String getLiveCheck() {
        return this.liveCheck;
    }

    public Integer getGps() {
        return this.gps;
    }

    public Integer getCheckOutGps() {
        return this.checkOutGps;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public Integer getCheckRange() {
        return this.checkRange;
    }

    /**
     * 0-不用报名，1-需要报名
     */
    public Integer getNeedRegistration() {
        return this.needRegistration;
    }

    public Integer getNeedSign() {
        return this.needSign;
    }

    /**
     * 活动预告
     */
    public String getArticle() {
        return this.article;
    }

    public Date getPhotoStartTime() {
        return this.photoStartTime;
    }

    public Date getPhotoEndTime() {
        return this.photoEndTime;
    }

    public Boolean getPreventionAudit() {
        return this.preventionAudit;
    }

    /**
     * 报名时的活动环节(议程)是否集中显示 1:集中显示 0:分开显示
     */
    public Boolean getAgendaCentralized() {
        return this.agendaCentralized;
    }

    public Boolean getSignWithCode() {
        return this.signWithCode;
    }

    /**
     * 是否开启签到 0不开启 1手写签到 2拍照打卡 ActivitySignTypeEnum
     */
    public Integer getHandSigned() {
        return this.handSigned;
    }

    public Integer getAlbumId() {
        return this.albumId;
    }

    /**
     * 活动是否独立管理 false
     */
    public Boolean getIndependentManage() {
        return this.independentManage;
    }

    /**
     * 关联的问卷调查id/考试ID
     */
    public Long getRelateId() {
        return this.relateId;
    }

    /**
     * 关联类型 1 问卷 2 考试
     */
    public Integer getRelateType() {
        return this.relateType;
    }

    /**
     * 活动主持人
     */
    public Long getHostUserId() {
        return this.hostUserId;
    }

    /**
     * 活动创建人
     */
    public Long getCreateUserId() {
        return this.createUserId;
    }

    /**
     * 活动管理人
     */
    public JSONArray getAdminUserList() {
        return this.adminUserList;
    }

    /**
     * 关联的服务窗口id（zp_member_service.id），0或null表示未关联
     */
    public Integer getMemberServiceId() {
        return this.memberServiceId;
    }

    /**
     * 服务窗口按钮自定义文字（小程序活动详情页右下角悬浮按钮），最多4个字符，为空则显示默认"服务窗口"
     */
    public String getMemberServiceBtnText() {
        return this.memberServiceBtnText;
    }

    /**
     * 费用说明/备注（与 feeDesc 拆分），真源在 xhy_sign_up_info.fee_remark，由报名配置组装；xhy_activity.fee_remark 待稳定后删列
     */
    public String getFeeRemark() {
        return this.feeRemark;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public Integer getViewDisplay() {
        return this.viewDisplay;
    }

    public Boolean getLiveAudit() {
        return this.liveAudit;
    }

    public String getSignUpCode() {
        return this.signUpCode;
    }

    /**
     * 是否开启折扣
     */
    public Boolean getOpenDiscount() {
        return this.openDiscount;
    }

    /**
     * 是否开启任职折扣（与会员折扣各自独立开关）
     */
    public Boolean getOpenOfferDiscount() {
        return this.openOfferDiscount;
    }

    /**
     * 参加活动获取活跃度积分
     */
    public Float getPointActive() {
        return this.pointActive;
    }

    public Integer getRegistrationNum() {
        return this.registrationNum;
    }

    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 参加活动获取贡献度
     */
    public Float getPointContribution() {
        return this.pointContribution;
    }

    /**
     * 参加活动需要的缴纳费用
     */
    public BigDecimal getCost() {
        return this.cost;
    }

    /**
     * 0 - 不能多人报名 1 - 可以多人报名
     */
    public Boolean getCanMultiRegister() {
        return this.canMultiRegister;
    }

    /**
     * 是否允许会员端批量导入报名
     */
    public Boolean getCanImportRegister() {
        return this.canImportRegister;
    }

    /**
     * 0 - 不能本人报名 1 - 可以本人报名
     */
    public Boolean getCanSelfRegister() {
        return this.canSelfRegister;
    }

    /**
     * 是否开启单位报名
     */
    public Boolean getCanCompanyRegister() {
        return this.canCompanyRegister;
    }

    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    public Boolean getCompanyAuditRequired() {
        return this.companyAuditRequired;
    }

    /**
     * 是否支持购买企业码
     */
    public Boolean getCanCodeBuy() {
        return this.canCodeBuy;
    }

    /**
     * 0 - 不能取消报名 1 - 可以取消报名
     */
    public Boolean getCanCancel() {
        return this.canCancel;
    }

    /**
     * 现场支付
     */
    public Boolean getLivePay() {
        return this.livePay;
    }

    /**
     * 0-不用审核，1-需要审核非会员 2需要审核所有人 3-仅会员可报名 4-仅会员并且需要审核
     */
    public Integer getNeedAudit() {
        return this.needAudit;
    }

    /**
     * 报名开始 时间
     */
    public Date getRegistrationBeginsTime() {
        return this.registrationBeginsTime;
    }

    /**
     * 报名结束时间
     */
    public Date getRegistrationEndTime() {
        return this.registrationEndTime;
    }

    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）：仅用于「活动设置模板 → 新建活动」时透传给报名配置行
     */
    public String getRegPayStartTime() {
        return this.regPayStartTime;
    }

    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    public String getRegPayEndTime() {
        return this.regPayEndTime;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public List<TkActivityAgenda> getAgendaList() {
        return this.agendaList;
    }

    public List<XhySignUpGroup> getGroupList() {
        return this.groupList;
    }

    public List<XhySignUpFee> getFeeList() {
        return this.feeList;
    }

    public List<ZpBillingRatioConfig> getBillingRatioConfigList() {
        return this.billingRatioConfigList;
    }

    public Integer getDivideDelayDay() {
        return this.divideDelayDay;
    }

    public ZpActivityLive getActivityLive() {
        return this.activityLive;
    }

    public ZpActivityJump getActivityJump() {
        return this.activityJump;
    }

    public ZpTencentMeeting getTencentMeeting() {
        return this.tencentMeeting;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public List<ZpActivityOrganizersConfig> getOrganizersConfigs() {
        return this.organizersConfigs;
    }

    public Integer getCanInvoice() {
        return this.canInvoice;
    }

    public Boolean getEnableSpecialTicket() {
        return this.enableSpecialTicket;
    }

    public Boolean getOfflinePay() {
        return this.offlinePay;
    }

    public String getPayInstruction() {
        return this.payInstruction;
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public String getCertName() {
        return this.certName;
    }

    public Boolean getNeedUploadCert() {
        return this.needUploadCert;
    }

    public Integer getPayAccountId() {
        return this.payAccountId;
    }

    /**
     * 0表示不取消，1表示取消活动
     */
    public Integer getActivityCancel() {
        return this.activityCancel;
    }

    public Long getSuId() {
        return this.suId;
    }

    /**
     * 已报名人数
     */
    public Integer getRegistrationAlready() {
        return this.registrationAlready;
    }

    /**
     * 创建人名称
     */
    public String getCreateUsername() {
        return this.createUsername;
    }

    /**
     * 主持人/讲师姓名
     */
    public String getHostUsername() {
        return this.hostUsername;
    }

    /**
     * 免责声明
     */
    public String getDisclaimer() {
        return this.disclaimer;
    }

    /**
     * 报名通告
     */
    public String getRegistrationNotice() {
        return this.registrationNotice;
    }

    /**
     * 取消报名须知
     */
    public String getCancelNotice() {
        return this.cancelNotice;
    }

    public Boolean getHasSignUp() {
        return this.hasSignUp;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    public Boolean getNeedSignCredit() {
        return this.needSignCredit;
    }

    /**
     * 自动发证条件，仅用于创建活动时写入报名配置：0不自动 1报名成功 3签到成功。
     */
    public Integer getCertAwardCondition() {
        return this.certAwardCondition;
    }

    /**
     * 该活动是否存在物料信息
     */
    public Boolean getIsExistMaterial() {
        return this.isExistMaterial;
    }

    /**
     * 多人报名人数限制
     */
    public Integer getMultiRegisterLimit() {
        return this.multiRegisterLimit;
    }

    /**
     * 报名时必须具有的证书id
     */
    public Integer getNeedCertId() {
        return this.needCertId;
    }

    /**
     * 审核通过后缴费，创建时由模板/平台默认写入
     */
    public Boolean getPayAfterAudit() {
        return this.payAfterAudit;
    }

    /**
     * 选中的活动设置模板
     */
    public Integer getSettingTemplateId() {
        return this.settingTemplateId;
    }

    /**
     * 模板母本 formId；创建时按复制活动同一路径 copyForm 再挂报名行，忽略客户端传入
     */
    public Long getPendingFormId() {
        return this.pendingFormId;
    }

    /**
     * 创建时由模板/平台默认灌入的支付开票快照
     */
    public JSONObject getPaySet() {
        return this.paySet;
    }

    /**
     * 团购开关，创建时由模板/平台默认写入，真源在报名配置
     */
    public Boolean getGroupDiscountEnable() {
        return this.groupDiscountEnable;
    }

    public Integer getGroupDiscountNum() {
        return this.groupDiscountNum;
    }

    public BigDecimal getGroupDiscount() {
        return this.groupDiscount;
    }

    public Integer getGroupPreferType() {
        return this.groupPreferType;
    }

    /**
     * 黑名单标签，创建时由模板写入报名行
     */
    public Integer getBlacklistTag() {
        return this.blacklistTag;
    }

    /**
     * 是否展示专家，创建时由模板写入报名行
     */
    public Boolean getExpertShow() {
        return this.expertShow;
    }

    /**
     * 主键id，确定某一活动
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动配图；编辑时空串表示清空，未传或 null 表示保留原值。
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 活动简介
     */
    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    /**
     * 活动开始时间
     */
    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    /**
     * 活动地址
     */
    public void setActivityAddress(final String activityAddress) {
        this.activityAddress = activityAddress;
    }

    /**
     * 主办单位介绍
     */
    public void setOrganizersIntroduction(final String organizersIntroduction) {
        this.organizersIntroduction = organizersIntroduction;
    }

    /**
     * 协办单位介绍
     */
    public void setCoOrganizersIntroduction(final String coOrganizersIntroduction) {
        this.coOrganizersIntroduction = coOrganizersIntroduction;
    }

    public void setGuidanceUnit(final String guidanceUnit) {
        this.guidanceUnit = guidanceUnit;
    }

    /**
     * 赞助单位
     */
    public void setSponsor(final String sponsor) {
        this.sponsor = sponsor;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 参加人员
     */
    public void setParticipants(final String participants) {
        this.participants = participants;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 会员大会指定参与的组织架构
     */
    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    public void setPublicStatus(final Boolean publicStatus) {
        this.publicStatus = publicStatus;
    }

    /**
     * 是否允许重复签到
     */
    public void setCheckRepeat(final Boolean checkRepeat) {
        this.checkRepeat = checkRepeat;
    }

    /**
     * 是否开启签到打卡：1开启 0关闭
     * 打卡与签到分开处理：扫码即记录、免签名免提交，可重复打卡，不回写 check_status
     */
    public void setCheckIn(final Boolean checkIn) {
        this.checkIn = checkIn;
    }

    /**
     * 通行证配置
     */
    public void setSignUpCardConfig(final String signUpCardConfig) {
        this.signUpCardConfig = signUpCardConfig;
    }

    /**
     * 活动审核状态 -1: 拒绝 0: 待审核 1: 已通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 关联表决分组id 默认0无分组
     */
    public void setVoteClassification(final Long voteClassification) {
        this.voteClassification = voteClassification;
    }

    /**
     * 审核拒绝缘由
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    public void setOnHot(final Boolean onHot) {
        this.onHot = onHot;
    }

    public void setShowRegisters(final Boolean showRegisters) {
        this.showRegisters = showRegisters;
    }

    public void setSearchRegisterEnable(final Boolean searchRegisterEnable) {
        this.searchRegisterEnable = searchRegisterEnable;
    }

    public void setShowAgenda(final Boolean showAgenda) {
        this.showAgenda = showAgenda;
    }

    /**
     * 活动介绍入口是否显示（长辈版入口清单用），默认 1
     */
    public void setShowIntro(final Boolean showIntro) {
        this.showIntro = showIntro;
    }

    /**
     * 活动报名页长辈版展示开关，默认 0（关闭时走原详情页）
     */
    public void setSignupSeniorModeEnable(final Boolean signupSeniorModeEnable) {
        this.signupSeniorModeEnable = signupSeniorModeEnable;
    }

    /**
     * 长辈版入口顺序，逗号分隔，元素为内置 key 或 icon:{id}
     */
    public void setSignupSeniorEntryOrder(final String signupSeniorEntryOrder) {
        this.signupSeniorEntryOrder = signupSeniorEntryOrder;
    }

    /**
     * 长辈版主色，空表示跟随协会主题色
     */
    public void setSignupSeniorThemeColor(final String signupSeniorThemeColor) {
        this.signupSeniorThemeColor = signupSeniorThemeColor;
    }

    public void setShowRegistersType(final Boolean showRegistersType) {
        this.showRegistersType = showRegistersType;
    }

    public void setBranchPartake(final Boolean branchPartake) {
        this.branchPartake = branchPartake;
    }

    public void setShowUserNum(final Boolean showUserNum) {
        this.showUserNum = showUserNum;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 活动分类 id，多个逗号分隔
     */
    public void setClassificationId(final String classificationId) {
        this.classificationId = classificationId;
    }

    /**
     * 0-不用捐赠，1-可以捐赠
     */
    public void setAllowDonate(final Integer allowDonate) {
        this.allowDonate = allowDonate;
    }

    /**
     * 分会id，默认为0
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 承办方介绍
     */
    public void setUndertakerIntroduction(final String undertakerIntroduction) {
        this.undertakerIntroduction = undertakerIntroduction;
    }

    /**
     * 1-禁止评论
     */
    public void setForbidComment(final Integer forbidComment) {
        this.forbidComment = forbidComment;
    }

    /**
     * 活动标签
     */
    public void setTag(final String tag) {
        this.tag = tag;
    }

    /**
     * 活动live现场背景图
     */
    public void setLiveImg(final String liveImg) {
        this.liveImg = liveImg;
    }

    /**
     * 是否可以现场直接签到
     */
    public void setLiveCheck(final String liveCheck) {
        this.liveCheck = liveCheck;
    }

    public void setGps(final Integer gps) {
        this.gps = gps;
    }

    public void setCheckOutGps(final Integer checkOutGps) {
        this.checkOutGps = checkOutGps;
    }

    public void setLongitude(final String longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(final String latitude) {
        this.latitude = latitude;
    }

    public void setCheckRange(final Integer checkRange) {
        this.checkRange = checkRange;
    }

    /**
     * 0-不用报名，1-需要报名
     */
    public void setNeedRegistration(final Integer needRegistration) {
        this.needRegistration = needRegistration;
    }

    public void setNeedSign(final Integer needSign) {
        this.needSign = needSign;
    }

    /**
     * 活动预告
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    public void setPhotoStartTime(final Date photoStartTime) {
        this.photoStartTime = photoStartTime;
    }

    public void setPhotoEndTime(final Date photoEndTime) {
        this.photoEndTime = photoEndTime;
    }

    public void setPreventionAudit(final Boolean preventionAudit) {
        this.preventionAudit = preventionAudit;
    }

    /**
     * 报名时的活动环节(议程)是否集中显示 1:集中显示 0:分开显示
     */
    public void setAgendaCentralized(final Boolean agendaCentralized) {
        this.agendaCentralized = agendaCentralized;
    }

    public void setSignWithCode(final Boolean signWithCode) {
        this.signWithCode = signWithCode;
    }

    /**
     * 是否开启签到 0不开启 1手写签到 2拍照打卡 ActivitySignTypeEnum
     */
    public void setHandSigned(final Integer handSigned) {
        this.handSigned = handSigned;
    }

    public void setAlbumId(final Integer albumId) {
        this.albumId = albumId;
    }

    /**
     * 活动是否独立管理 false
     */
    public void setIndependentManage(final Boolean independentManage) {
        this.independentManage = independentManage;
    }

    /**
     * 关联的问卷调查id/考试ID
     */
    public void setRelateId(final Long relateId) {
        this.relateId = relateId;
    }

    /**
     * 关联类型 1 问卷 2 考试
     */
    public void setRelateType(final Integer relateType) {
        this.relateType = relateType;
    }

    /**
     * 活动主持人
     */
    public void setHostUserId(final Long hostUserId) {
        this.hostUserId = hostUserId;
    }

    /**
     * 活动创建人
     */
    public void setCreateUserId(final Long createUserId) {
        this.createUserId = createUserId;
    }

    /**
     * 活动管理人
     */
    public void setAdminUserList(final JSONArray adminUserList) {
        this.adminUserList = adminUserList;
    }

    /**
     * 关联的服务窗口id（zp_member_service.id），0或null表示未关联
     */
    public void setMemberServiceId(final Integer memberServiceId) {
        this.memberServiceId = memberServiceId;
    }

    /**
     * 服务窗口按钮自定义文字（小程序活动详情页右下角悬浮按钮），最多4个字符，为空则显示默认"服务窗口"
     */
    public void setMemberServiceBtnText(final String memberServiceBtnText) {
        this.memberServiceBtnText = memberServiceBtnText;
    }

    /**
     * 费用说明/备注（与 feeDesc 拆分），真源在 xhy_sign_up_info.fee_remark，由报名配置组装；xhy_activity.fee_remark 待稳定后删列
     */
    public void setFeeRemark(final String feeRemark) {
        this.feeRemark = feeRemark;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    public void setViewDisplay(final Integer viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    public void setLiveAudit(final Boolean liveAudit) {
        this.liveAudit = liveAudit;
    }

    public void setSignUpCode(final String signUpCode) {
        this.signUpCode = signUpCode;
    }

    /**
     * 是否开启折扣
     */
    public void setOpenDiscount(final Boolean openDiscount) {
        this.openDiscount = openDiscount;
    }

    /**
     * 是否开启任职折扣（与会员折扣各自独立开关）
     */
    public void setOpenOfferDiscount(final Boolean openOfferDiscount) {
        this.openOfferDiscount = openOfferDiscount;
    }

    /**
     * 参加活动获取活跃度积分
     */
    public void setPointActive(final Float pointActive) {
        this.pointActive = pointActive;
    }

    public void setRegistrationNum(final Integer registrationNum) {
        this.registrationNum = registrationNum;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 参加活动获取贡献度
     */
    public void setPointContribution(final Float pointContribution) {
        this.pointContribution = pointContribution;
    }

    /**
     * 参加活动需要的缴纳费用
     */
    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    /**
     * 0 - 不能多人报名 1 - 可以多人报名
     */
    public void setCanMultiRegister(final Boolean canMultiRegister) {
        this.canMultiRegister = canMultiRegister;
    }

    /**
     * 是否允许会员端批量导入报名
     */
    public void setCanImportRegister(final Boolean canImportRegister) {
        this.canImportRegister = canImportRegister;
    }

    /**
     * 0 - 不能本人报名 1 - 可以本人报名
     */
    public void setCanSelfRegister(final Boolean canSelfRegister) {
        this.canSelfRegister = canSelfRegister;
    }

    /**
     * 是否开启单位报名
     */
    public void setCanCompanyRegister(final Boolean canCompanyRegister) {
        this.canCompanyRegister = canCompanyRegister;
    }

    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    public void setCompanyAuditRequired(final Boolean companyAuditRequired) {
        this.companyAuditRequired = companyAuditRequired;
    }

    /**
     * 是否支持购买企业码
     */
    public void setCanCodeBuy(final Boolean canCodeBuy) {
        this.canCodeBuy = canCodeBuy;
    }

    /**
     * 0 - 不能取消报名 1 - 可以取消报名
     */
    public void setCanCancel(final Boolean canCancel) {
        this.canCancel = canCancel;
    }

    /**
     * 现场支付
     */
    public void setLivePay(final Boolean livePay) {
        this.livePay = livePay;
    }

    /**
     * 0-不用审核，1-需要审核非会员 2需要审核所有人 3-仅会员可报名 4-仅会员并且需要审核
     */
    public void setNeedAudit(final Integer needAudit) {
        this.needAudit = needAudit;
    }

    /**
     * 报名开始 时间
     */
    public void setRegistrationBeginsTime(final Date registrationBeginsTime) {
        this.registrationBeginsTime = registrationBeginsTime;
    }

    /**
     * 报名结束时间
     */
    public void setRegistrationEndTime(final Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）：仅用于「活动设置模板 → 新建活动」时透传给报名配置行
     */
    public void setRegPayStartTime(final String regPayStartTime) {
        this.regPayStartTime = regPayStartTime;
    }

    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    public void setRegPayEndTime(final String regPayEndTime) {
        this.regPayEndTime = regPayEndTime;
    }

    public void setNowTime(final Date nowTime) {
        this.nowTime = nowTime;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setAgendaList(final List<TkActivityAgenda> agendaList) {
        this.agendaList = agendaList;
    }

    public void setGroupList(final List<XhySignUpGroup> groupList) {
        this.groupList = groupList;
    }

    public void setFeeList(final List<XhySignUpFee> feeList) {
        this.feeList = feeList;
    }

    public void setBillingRatioConfigList(final List<ZpBillingRatioConfig> billingRatioConfigList) {
        this.billingRatioConfigList = billingRatioConfigList;
    }

    public void setDivideDelayDay(final Integer divideDelayDay) {
        this.divideDelayDay = divideDelayDay;
    }

    public void setActivityLive(final ZpActivityLive activityLive) {
        this.activityLive = activityLive;
    }

    public void setActivityJump(final ZpActivityJump activityJump) {
        this.activityJump = activityJump;
    }

    public void setTencentMeeting(final ZpTencentMeeting tencentMeeting) {
        this.tencentMeeting = tencentMeeting;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setOrganizersConfigs(final List<ZpActivityOrganizersConfig> organizersConfigs) {
        this.organizersConfigs = organizersConfigs;
    }

    public void setCanInvoice(final Integer canInvoice) {
        this.canInvoice = canInvoice;
    }

    public void setEnableSpecialTicket(final Boolean enableSpecialTicket) {
        this.enableSpecialTicket = enableSpecialTicket;
    }

    public void setOfflinePay(final Boolean offlinePay) {
        this.offlinePay = offlinePay;
    }

    public void setPayInstruction(final String payInstruction) {
        this.payInstruction = payInstruction;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setNeedUploadCert(final Boolean needUploadCert) {
        this.needUploadCert = needUploadCert;
    }

    public void setPayAccountId(final Integer payAccountId) {
        this.payAccountId = payAccountId;
    }

    /**
     * 0表示不取消，1表示取消活动
     */
    public void setActivityCancel(final Integer activityCancel) {
        this.activityCancel = activityCancel;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 已报名人数
     */
    public void setRegistrationAlready(final Integer registrationAlready) {
        this.registrationAlready = registrationAlready;
    }

    /**
     * 创建人名称
     */
    public void setCreateUsername(final String createUsername) {
        this.createUsername = createUsername;
    }

    /**
     * 主持人/讲师姓名
     */
    public void setHostUsername(final String hostUsername) {
        this.hostUsername = hostUsername;
    }

    /**
     * 免责声明
     */
    public void setDisclaimer(final String disclaimer) {
        this.disclaimer = disclaimer;
    }

    /**
     * 报名通告
     */
    public void setRegistrationNotice(final String registrationNotice) {
        this.registrationNotice = registrationNotice;
    }

    /**
     * 取消报名须知
     */
    public void setCancelNotice(final String cancelNotice) {
        this.cancelNotice = cancelNotice;
    }

    public void setHasSignUp(final Boolean hasSignUp) {
        this.hasSignUp = hasSignUp;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    public void setNeedSignCredit(final Boolean needSignCredit) {
        this.needSignCredit = needSignCredit;
    }

    /**
     * 自动发证条件，仅用于创建活动时写入报名配置：0不自动 1报名成功 3签到成功。
     */
    public void setCertAwardCondition(final Integer certAwardCondition) {
        this.certAwardCondition = certAwardCondition;
    }

    /**
     * 该活动是否存在物料信息
     */
    public void setIsExistMaterial(final Boolean isExistMaterial) {
        this.isExistMaterial = isExistMaterial;
    }

    /**
     * 多人报名人数限制
     */
    public void setMultiRegisterLimit(final Integer multiRegisterLimit) {
        this.multiRegisterLimit = multiRegisterLimit;
    }

    /**
     * 报名时必须具有的证书id
     */
    public void setNeedCertId(final Integer needCertId) {
        this.needCertId = needCertId;
    }

    /**
     * 审核通过后缴费，创建时由模板/平台默认写入
     */
    public void setPayAfterAudit(final Boolean payAfterAudit) {
        this.payAfterAudit = payAfterAudit;
    }

    /**
     * 选中的活动设置模板
     */
    public void setSettingTemplateId(final Integer settingTemplateId) {
        this.settingTemplateId = settingTemplateId;
    }

    /**
     * 模板母本 formId；创建时按复制活动同一路径 copyForm 再挂报名行，忽略客户端传入
     */
    public void setPendingFormId(final Long pendingFormId) {
        this.pendingFormId = pendingFormId;
    }

    /**
     * 创建时由模板/平台默认灌入的支付开票快照
     */
    public void setPaySet(final JSONObject paySet) {
        this.paySet = paySet;
    }

    /**
     * 团购开关，创建时由模板/平台默认写入，真源在报名配置
     */
    public void setGroupDiscountEnable(final Boolean groupDiscountEnable) {
        this.groupDiscountEnable = groupDiscountEnable;
    }

    public void setGroupDiscountNum(final Integer groupDiscountNum) {
        this.groupDiscountNum = groupDiscountNum;
    }

    public void setGroupDiscount(final BigDecimal groupDiscount) {
        this.groupDiscount = groupDiscount;
    }

    public void setGroupPreferType(final Integer groupPreferType) {
        this.groupPreferType = groupPreferType;
    }

    /**
     * 黑名单标签，创建时由模板写入报名行
     */
    public void setBlacklistTag(final Integer blacklistTag) {
        this.blacklistTag = blacklistTag;
    }

    /**
     * 是否展示专家，创建时由模板写入报名行
     */
    public void setExpertShow(final Boolean expertShow) {
        this.expertShow = expertShow;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyActivity)) return false;
        final XhyActivity other = (XhyActivity) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$publicStatus = this.getPublicStatus();
        final Object other$publicStatus = other.getPublicStatus();
        if (this$publicStatus == null ? other$publicStatus != null : !this$publicStatus.equals(other$publicStatus)) return false;
        final Object this$checkRepeat = this.getCheckRepeat();
        final Object other$checkRepeat = other.getCheckRepeat();
        if (this$checkRepeat == null ? other$checkRepeat != null : !this$checkRepeat.equals(other$checkRepeat)) return false;
        final Object this$checkIn = this.getCheckIn();
        final Object other$checkIn = other.getCheckIn();
        if (this$checkIn == null ? other$checkIn != null : !this$checkIn.equals(other$checkIn)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$voteClassification = this.getVoteClassification();
        final Object other$voteClassification = other.getVoteClassification();
        if (this$voteClassification == null ? other$voteClassification != null : !this$voteClassification.equals(other$voteClassification)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$onHot = this.getOnHot();
        final Object other$onHot = other.getOnHot();
        if (this$onHot == null ? other$onHot != null : !this$onHot.equals(other$onHot)) return false;
        final Object this$showRegisters = this.getShowRegisters();
        final Object other$showRegisters = other.getShowRegisters();
        if (this$showRegisters == null ? other$showRegisters != null : !this$showRegisters.equals(other$showRegisters)) return false;
        final Object this$searchRegisterEnable = this.getSearchRegisterEnable();
        final Object other$searchRegisterEnable = other.getSearchRegisterEnable();
        if (this$searchRegisterEnable == null ? other$searchRegisterEnable != null : !this$searchRegisterEnable.equals(other$searchRegisterEnable)) return false;
        final Object this$showAgenda = this.getShowAgenda();
        final Object other$showAgenda = other.getShowAgenda();
        if (this$showAgenda == null ? other$showAgenda != null : !this$showAgenda.equals(other$showAgenda)) return false;
        final Object this$showIntro = this.getShowIntro();
        final Object other$showIntro = other.getShowIntro();
        if (this$showIntro == null ? other$showIntro != null : !this$showIntro.equals(other$showIntro)) return false;
        final Object this$signupSeniorModeEnable = this.getSignupSeniorModeEnable();
        final Object other$signupSeniorModeEnable = other.getSignupSeniorModeEnable();
        if (this$signupSeniorModeEnable == null ? other$signupSeniorModeEnable != null : !this$signupSeniorModeEnable.equals(other$signupSeniorModeEnable)) return false;
        final Object this$showRegistersType = this.getShowRegistersType();
        final Object other$showRegistersType = other.getShowRegistersType();
        if (this$showRegistersType == null ? other$showRegistersType != null : !this$showRegistersType.equals(other$showRegistersType)) return false;
        final Object this$branchPartake = this.getBranchPartake();
        final Object other$branchPartake = other.getBranchPartake();
        if (this$branchPartake == null ? other$branchPartake != null : !this$branchPartake.equals(other$branchPartake)) return false;
        final Object this$showUserNum = this.getShowUserNum();
        final Object other$showUserNum = other.getShowUserNum();
        if (this$showUserNum == null ? other$showUserNum != null : !this$showUserNum.equals(other$showUserNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$allowDonate = this.getAllowDonate();
        final Object other$allowDonate = other.getAllowDonate();
        if (this$allowDonate == null ? other$allowDonate != null : !this$allowDonate.equals(other$allowDonate)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$forbidComment = this.getForbidComment();
        final Object other$forbidComment = other.getForbidComment();
        if (this$forbidComment == null ? other$forbidComment != null : !this$forbidComment.equals(other$forbidComment)) return false;
        final Object this$gps = this.getGps();
        final Object other$gps = other.getGps();
        if (this$gps == null ? other$gps != null : !this$gps.equals(other$gps)) return false;
        final Object this$checkOutGps = this.getCheckOutGps();
        final Object other$checkOutGps = other.getCheckOutGps();
        if (this$checkOutGps == null ? other$checkOutGps != null : !this$checkOutGps.equals(other$checkOutGps)) return false;
        final Object this$checkRange = this.getCheckRange();
        final Object other$checkRange = other.getCheckRange();
        if (this$checkRange == null ? other$checkRange != null : !this$checkRange.equals(other$checkRange)) return false;
        final Object this$needRegistration = this.getNeedRegistration();
        final Object other$needRegistration = other.getNeedRegistration();
        if (this$needRegistration == null ? other$needRegistration != null : !this$needRegistration.equals(other$needRegistration)) return false;
        final Object this$needSign = this.getNeedSign();
        final Object other$needSign = other.getNeedSign();
        if (this$needSign == null ? other$needSign != null : !this$needSign.equals(other$needSign)) return false;
        final Object this$preventionAudit = this.getPreventionAudit();
        final Object other$preventionAudit = other.getPreventionAudit();
        if (this$preventionAudit == null ? other$preventionAudit != null : !this$preventionAudit.equals(other$preventionAudit)) return false;
        final Object this$agendaCentralized = this.getAgendaCentralized();
        final Object other$agendaCentralized = other.getAgendaCentralized();
        if (this$agendaCentralized == null ? other$agendaCentralized != null : !this$agendaCentralized.equals(other$agendaCentralized)) return false;
        final Object this$signWithCode = this.getSignWithCode();
        final Object other$signWithCode = other.getSignWithCode();
        if (this$signWithCode == null ? other$signWithCode != null : !this$signWithCode.equals(other$signWithCode)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$albumId = this.getAlbumId();
        final Object other$albumId = other.getAlbumId();
        if (this$albumId == null ? other$albumId != null : !this$albumId.equals(other$albumId)) return false;
        final Object this$independentManage = this.getIndependentManage();
        final Object other$independentManage = other.getIndependentManage();
        if (this$independentManage == null ? other$independentManage != null : !this$independentManage.equals(other$independentManage)) return false;
        final Object this$relateId = this.getRelateId();
        final Object other$relateId = other.getRelateId();
        if (this$relateId == null ? other$relateId != null : !this$relateId.equals(other$relateId)) return false;
        final Object this$relateType = this.getRelateType();
        final Object other$relateType = other.getRelateType();
        if (this$relateType == null ? other$relateType != null : !this$relateType.equals(other$relateType)) return false;
        final Object this$hostUserId = this.getHostUserId();
        final Object other$hostUserId = other.getHostUserId();
        if (this$hostUserId == null ? other$hostUserId != null : !this$hostUserId.equals(other$hostUserId)) return false;
        final Object this$createUserId = this.getCreateUserId();
        final Object other$createUserId = other.getCreateUserId();
        if (this$createUserId == null ? other$createUserId != null : !this$createUserId.equals(other$createUserId)) return false;
        final Object this$memberServiceId = this.getMemberServiceId();
        final Object other$memberServiceId = other.getMemberServiceId();
        if (this$memberServiceId == null ? other$memberServiceId != null : !this$memberServiceId.equals(other$memberServiceId)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$viewDisplay = this.getViewDisplay();
        final Object other$viewDisplay = other.getViewDisplay();
        if (this$viewDisplay == null ? other$viewDisplay != null : !this$viewDisplay.equals(other$viewDisplay)) return false;
        final Object this$liveAudit = this.getLiveAudit();
        final Object other$liveAudit = other.getLiveAudit();
        if (this$liveAudit == null ? other$liveAudit != null : !this$liveAudit.equals(other$liveAudit)) return false;
        final Object this$openDiscount = this.getOpenDiscount();
        final Object other$openDiscount = other.getOpenDiscount();
        if (this$openDiscount == null ? other$openDiscount != null : !this$openDiscount.equals(other$openDiscount)) return false;
        final Object this$openOfferDiscount = this.getOpenOfferDiscount();
        final Object other$openOfferDiscount = other.getOpenOfferDiscount();
        if (this$openOfferDiscount == null ? other$openOfferDiscount != null : !this$openOfferDiscount.equals(other$openOfferDiscount)) return false;
        final Object this$pointActive = this.getPointActive();
        final Object other$pointActive = other.getPointActive();
        if (this$pointActive == null ? other$pointActive != null : !this$pointActive.equals(other$pointActive)) return false;
        final Object this$registrationNum = this.getRegistrationNum();
        final Object other$registrationNum = other.getRegistrationNum();
        if (this$registrationNum == null ? other$registrationNum != null : !this$registrationNum.equals(other$registrationNum)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$pointContribution = this.getPointContribution();
        final Object other$pointContribution = other.getPointContribution();
        if (this$pointContribution == null ? other$pointContribution != null : !this$pointContribution.equals(other$pointContribution)) return false;
        final Object this$canMultiRegister = this.getCanMultiRegister();
        final Object other$canMultiRegister = other.getCanMultiRegister();
        if (this$canMultiRegister == null ? other$canMultiRegister != null : !this$canMultiRegister.equals(other$canMultiRegister)) return false;
        final Object this$canImportRegister = this.getCanImportRegister();
        final Object other$canImportRegister = other.getCanImportRegister();
        if (this$canImportRegister == null ? other$canImportRegister != null : !this$canImportRegister.equals(other$canImportRegister)) return false;
        final Object this$canSelfRegister = this.getCanSelfRegister();
        final Object other$canSelfRegister = other.getCanSelfRegister();
        if (this$canSelfRegister == null ? other$canSelfRegister != null : !this$canSelfRegister.equals(other$canSelfRegister)) return false;
        final Object this$canCompanyRegister = this.getCanCompanyRegister();
        final Object other$canCompanyRegister = other.getCanCompanyRegister();
        if (this$canCompanyRegister == null ? other$canCompanyRegister != null : !this$canCompanyRegister.equals(other$canCompanyRegister)) return false;
        final Object this$companyAuditRequired = this.getCompanyAuditRequired();
        final Object other$companyAuditRequired = other.getCompanyAuditRequired();
        if (this$companyAuditRequired == null ? other$companyAuditRequired != null : !this$companyAuditRequired.equals(other$companyAuditRequired)) return false;
        final Object this$canCodeBuy = this.getCanCodeBuy();
        final Object other$canCodeBuy = other.getCanCodeBuy();
        if (this$canCodeBuy == null ? other$canCodeBuy != null : !this$canCodeBuy.equals(other$canCodeBuy)) return false;
        final Object this$canCancel = this.getCanCancel();
        final Object other$canCancel = other.getCanCancel();
        if (this$canCancel == null ? other$canCancel != null : !this$canCancel.equals(other$canCancel)) return false;
        final Object this$livePay = this.getLivePay();
        final Object other$livePay = other.getLivePay();
        if (this$livePay == null ? other$livePay != null : !this$livePay.equals(other$livePay)) return false;
        final Object this$needAudit = this.getNeedAudit();
        final Object other$needAudit = other.getNeedAudit();
        if (this$needAudit == null ? other$needAudit != null : !this$needAudit.equals(other$needAudit)) return false;
        final Object this$divideDelayDay = this.getDivideDelayDay();
        final Object other$divideDelayDay = other.getDivideDelayDay();
        if (this$divideDelayDay == null ? other$divideDelayDay != null : !this$divideDelayDay.equals(other$divideDelayDay)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$canInvoice = this.getCanInvoice();
        final Object other$canInvoice = other.getCanInvoice();
        if (this$canInvoice == null ? other$canInvoice != null : !this$canInvoice.equals(other$canInvoice)) return false;
        final Object this$enableSpecialTicket = this.getEnableSpecialTicket();
        final Object other$enableSpecialTicket = other.getEnableSpecialTicket();
        if (this$enableSpecialTicket == null ? other$enableSpecialTicket != null : !this$enableSpecialTicket.equals(other$enableSpecialTicket)) return false;
        final Object this$offlinePay = this.getOfflinePay();
        final Object other$offlinePay = other.getOfflinePay();
        if (this$offlinePay == null ? other$offlinePay != null : !this$offlinePay.equals(other$offlinePay)) return false;
        final Object this$needUploadCert = this.getNeedUploadCert();
        final Object other$needUploadCert = other.getNeedUploadCert();
        if (this$needUploadCert == null ? other$needUploadCert != null : !this$needUploadCert.equals(other$needUploadCert)) return false;
        final Object this$payAccountId = this.getPayAccountId();
        final Object other$payAccountId = other.getPayAccountId();
        if (this$payAccountId == null ? other$payAccountId != null : !this$payAccountId.equals(other$payAccountId)) return false;
        final Object this$activityCancel = this.getActivityCancel();
        final Object other$activityCancel = other.getActivityCancel();
        if (this$activityCancel == null ? other$activityCancel != null : !this$activityCancel.equals(other$activityCancel)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$registrationAlready = this.getRegistrationAlready();
        final Object other$registrationAlready = other.getRegistrationAlready();
        if (this$registrationAlready == null ? other$registrationAlready != null : !this$registrationAlready.equals(other$registrationAlready)) return false;
        final Object this$hasSignUp = this.getHasSignUp();
        final Object other$hasSignUp = other.getHasSignUp();
        if (this$hasSignUp == null ? other$hasSignUp != null : !this$hasSignUp.equals(other$hasSignUp)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$needSignCredit = this.getNeedSignCredit();
        final Object other$needSignCredit = other.getNeedSignCredit();
        if (this$needSignCredit == null ? other$needSignCredit != null : !this$needSignCredit.equals(other$needSignCredit)) return false;
        final Object this$certAwardCondition = this.getCertAwardCondition();
        final Object other$certAwardCondition = other.getCertAwardCondition();
        if (this$certAwardCondition == null ? other$certAwardCondition != null : !this$certAwardCondition.equals(other$certAwardCondition)) return false;
        final Object this$isExistMaterial = this.getIsExistMaterial();
        final Object other$isExistMaterial = other.getIsExistMaterial();
        if (this$isExistMaterial == null ? other$isExistMaterial != null : !this$isExistMaterial.equals(other$isExistMaterial)) return false;
        final Object this$multiRegisterLimit = this.getMultiRegisterLimit();
        final Object other$multiRegisterLimit = other.getMultiRegisterLimit();
        if (this$multiRegisterLimit == null ? other$multiRegisterLimit != null : !this$multiRegisterLimit.equals(other$multiRegisterLimit)) return false;
        final Object this$needCertId = this.getNeedCertId();
        final Object other$needCertId = other.getNeedCertId();
        if (this$needCertId == null ? other$needCertId != null : !this$needCertId.equals(other$needCertId)) return false;
        final Object this$payAfterAudit = this.getPayAfterAudit();
        final Object other$payAfterAudit = other.getPayAfterAudit();
        if (this$payAfterAudit == null ? other$payAfterAudit != null : !this$payAfterAudit.equals(other$payAfterAudit)) return false;
        final Object this$settingTemplateId = this.getSettingTemplateId();
        final Object other$settingTemplateId = other.getSettingTemplateId();
        if (this$settingTemplateId == null ? other$settingTemplateId != null : !this$settingTemplateId.equals(other$settingTemplateId)) return false;
        final Object this$pendingFormId = this.getPendingFormId();
        final Object other$pendingFormId = other.getPendingFormId();
        if (this$pendingFormId == null ? other$pendingFormId != null : !this$pendingFormId.equals(other$pendingFormId)) return false;
        final Object this$groupDiscountEnable = this.getGroupDiscountEnable();
        final Object other$groupDiscountEnable = other.getGroupDiscountEnable();
        if (this$groupDiscountEnable == null ? other$groupDiscountEnable != null : !this$groupDiscountEnable.equals(other$groupDiscountEnable)) return false;
        final Object this$groupDiscountNum = this.getGroupDiscountNum();
        final Object other$groupDiscountNum = other.getGroupDiscountNum();
        if (this$groupDiscountNum == null ? other$groupDiscountNum != null : !this$groupDiscountNum.equals(other$groupDiscountNum)) return false;
        final Object this$groupPreferType = this.getGroupPreferType();
        final Object other$groupPreferType = other.getGroupPreferType();
        if (this$groupPreferType == null ? other$groupPreferType != null : !this$groupPreferType.equals(other$groupPreferType)) return false;
        final Object this$blacklistTag = this.getBlacklistTag();
        final Object other$blacklistTag = other.getBlacklistTag();
        if (this$blacklistTag == null ? other$blacklistTag != null : !this$blacklistTag.equals(other$blacklistTag)) return false;
        final Object this$expertShow = this.getExpertShow();
        final Object other$expertShow = other.getExpertShow();
        if (this$expertShow == null ? other$expertShow != null : !this$expertShow.equals(other$expertShow)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$activityAddress = this.getActivityAddress();
        final Object other$activityAddress = other.getActivityAddress();
        if (this$activityAddress == null ? other$activityAddress != null : !this$activityAddress.equals(other$activityAddress)) return false;
        final Object this$organizersIntroduction = this.getOrganizersIntroduction();
        final Object other$organizersIntroduction = other.getOrganizersIntroduction();
        if (this$organizersIntroduction == null ? other$organizersIntroduction != null : !this$organizersIntroduction.equals(other$organizersIntroduction)) return false;
        final Object this$coOrganizersIntroduction = this.getCoOrganizersIntroduction();
        final Object other$coOrganizersIntroduction = other.getCoOrganizersIntroduction();
        if (this$coOrganizersIntroduction == null ? other$coOrganizersIntroduction != null : !this$coOrganizersIntroduction.equals(other$coOrganizersIntroduction)) return false;
        final Object this$guidanceUnit = this.getGuidanceUnit();
        final Object other$guidanceUnit = other.getGuidanceUnit();
        if (this$guidanceUnit == null ? other$guidanceUnit != null : !this$guidanceUnit.equals(other$guidanceUnit)) return false;
        final Object this$sponsor = this.getSponsor();
        final Object other$sponsor = other.getSponsor();
        if (this$sponsor == null ? other$sponsor != null : !this$sponsor.equals(other$sponsor)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$participants = this.getParticipants();
        final Object other$participants = other.getParticipants();
        if (this$participants == null ? other$participants != null : !this$participants.equals(other$participants)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$signUpCardConfig = this.getSignUpCardConfig();
        final Object other$signUpCardConfig = other.getSignUpCardConfig();
        if (this$signUpCardConfig == null ? other$signUpCardConfig != null : !this$signUpCardConfig.equals(other$signUpCardConfig)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$signupSeniorEntryOrder = this.getSignupSeniorEntryOrder();
        final Object other$signupSeniorEntryOrder = other.getSignupSeniorEntryOrder();
        if (this$signupSeniorEntryOrder == null ? other$signupSeniorEntryOrder != null : !this$signupSeniorEntryOrder.equals(other$signupSeniorEntryOrder)) return false;
        final Object this$signupSeniorThemeColor = this.getSignupSeniorThemeColor();
        final Object other$signupSeniorThemeColor = other.getSignupSeniorThemeColor();
        if (this$signupSeniorThemeColor == null ? other$signupSeniorThemeColor != null : !this$signupSeniorThemeColor.equals(other$signupSeniorThemeColor)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$undertakerIntroduction = this.getUndertakerIntroduction();
        final Object other$undertakerIntroduction = other.getUndertakerIntroduction();
        if (this$undertakerIntroduction == null ? other$undertakerIntroduction != null : !this$undertakerIntroduction.equals(other$undertakerIntroduction)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$liveImg = this.getLiveImg();
        final Object other$liveImg = other.getLiveImg();
        if (this$liveImg == null ? other$liveImg != null : !this$liveImg.equals(other$liveImg)) return false;
        final Object this$liveCheck = this.getLiveCheck();
        final Object other$liveCheck = other.getLiveCheck();
        if (this$liveCheck == null ? other$liveCheck != null : !this$liveCheck.equals(other$liveCheck)) return false;
        final Object this$longitude = this.getLongitude();
        final Object other$longitude = other.getLongitude();
        if (this$longitude == null ? other$longitude != null : !this$longitude.equals(other$longitude)) return false;
        final Object this$latitude = this.getLatitude();
        final Object other$latitude = other.getLatitude();
        if (this$latitude == null ? other$latitude != null : !this$latitude.equals(other$latitude)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        final Object this$photoStartTime = this.getPhotoStartTime();
        final Object other$photoStartTime = other.getPhotoStartTime();
        if (this$photoStartTime == null ? other$photoStartTime != null : !this$photoStartTime.equals(other$photoStartTime)) return false;
        final Object this$photoEndTime = this.getPhotoEndTime();
        final Object other$photoEndTime = other.getPhotoEndTime();
        if (this$photoEndTime == null ? other$photoEndTime != null : !this$photoEndTime.equals(other$photoEndTime)) return false;
        final Object this$adminUserList = this.getAdminUserList();
        final Object other$adminUserList = other.getAdminUserList();
        if (this$adminUserList == null ? other$adminUserList != null : !this$adminUserList.equals(other$adminUserList)) return false;
        final Object this$memberServiceBtnText = this.getMemberServiceBtnText();
        final Object other$memberServiceBtnText = other.getMemberServiceBtnText();
        if (this$memberServiceBtnText == null ? other$memberServiceBtnText != null : !this$memberServiceBtnText.equals(other$memberServiceBtnText)) return false;
        final Object this$feeRemark = this.getFeeRemark();
        final Object other$feeRemark = other.getFeeRemark();
        if (this$feeRemark == null ? other$feeRemark != null : !this$feeRemark.equals(other$feeRemark)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$signUpCode = this.getSignUpCode();
        final Object other$signUpCode = other.getSignUpCode();
        if (this$signUpCode == null ? other$signUpCode != null : !this$signUpCode.equals(other$signUpCode)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$registrationBeginsTime = this.getRegistrationBeginsTime();
        final Object other$registrationBeginsTime = other.getRegistrationBeginsTime();
        if (this$registrationBeginsTime == null ? other$registrationBeginsTime != null : !this$registrationBeginsTime.equals(other$registrationBeginsTime)) return false;
        final Object this$registrationEndTime = this.getRegistrationEndTime();
        final Object other$registrationEndTime = other.getRegistrationEndTime();
        if (this$registrationEndTime == null ? other$registrationEndTime != null : !this$registrationEndTime.equals(other$registrationEndTime)) return false;
        final Object this$regPayStartTime = this.getRegPayStartTime();
        final Object other$regPayStartTime = other.getRegPayStartTime();
        if (this$regPayStartTime == null ? other$regPayStartTime != null : !this$regPayStartTime.equals(other$regPayStartTime)) return false;
        final Object this$regPayEndTime = this.getRegPayEndTime();
        final Object other$regPayEndTime = other.getRegPayEndTime();
        if (this$regPayEndTime == null ? other$regPayEndTime != null : !this$regPayEndTime.equals(other$regPayEndTime)) return false;
        final Object this$nowTime = this.getNowTime();
        final Object other$nowTime = other.getNowTime();
        if (this$nowTime == null ? other$nowTime != null : !this$nowTime.equals(other$nowTime)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$agendaList = this.getAgendaList();
        final Object other$agendaList = other.getAgendaList();
        if (this$agendaList == null ? other$agendaList != null : !this$agendaList.equals(other$agendaList)) return false;
        final Object this$groupList = this.getGroupList();
        final Object other$groupList = other.getGroupList();
        if (this$groupList == null ? other$groupList != null : !this$groupList.equals(other$groupList)) return false;
        final Object this$feeList = this.getFeeList();
        final Object other$feeList = other.getFeeList();
        if (this$feeList == null ? other$feeList != null : !this$feeList.equals(other$feeList)) return false;
        final Object this$billingRatioConfigList = this.getBillingRatioConfigList();
        final Object other$billingRatioConfigList = other.getBillingRatioConfigList();
        if (this$billingRatioConfigList == null ? other$billingRatioConfigList != null : !this$billingRatioConfigList.equals(other$billingRatioConfigList)) return false;
        final Object this$activityLive = this.getActivityLive();
        final Object other$activityLive = other.getActivityLive();
        if (this$activityLive == null ? other$activityLive != null : !this$activityLive.equals(other$activityLive)) return false;
        final Object this$activityJump = this.getActivityJump();
        final Object other$activityJump = other.getActivityJump();
        if (this$activityJump == null ? other$activityJump != null : !this$activityJump.equals(other$activityJump)) return false;
        final Object this$tencentMeeting = this.getTencentMeeting();
        final Object other$tencentMeeting = other.getTencentMeeting();
        if (this$tencentMeeting == null ? other$tencentMeeting != null : !this$tencentMeeting.equals(other$tencentMeeting)) return false;
        final Object this$organizersConfigs = this.getOrganizersConfigs();
        final Object other$organizersConfigs = other.getOrganizersConfigs();
        if (this$organizersConfigs == null ? other$organizersConfigs != null : !this$organizersConfigs.equals(other$organizersConfigs)) return false;
        final Object this$payInstruction = this.getPayInstruction();
        final Object other$payInstruction = other.getPayInstruction();
        if (this$payInstruction == null ? other$payInstruction != null : !this$payInstruction.equals(other$payInstruction)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$createUsername = this.getCreateUsername();
        final Object other$createUsername = other.getCreateUsername();
        if (this$createUsername == null ? other$createUsername != null : !this$createUsername.equals(other$createUsername)) return false;
        final Object this$hostUsername = this.getHostUsername();
        final Object other$hostUsername = other.getHostUsername();
        if (this$hostUsername == null ? other$hostUsername != null : !this$hostUsername.equals(other$hostUsername)) return false;
        final Object this$disclaimer = this.getDisclaimer();
        final Object other$disclaimer = other.getDisclaimer();
        if (this$disclaimer == null ? other$disclaimer != null : !this$disclaimer.equals(other$disclaimer)) return false;
        final Object this$registrationNotice = this.getRegistrationNotice();
        final Object other$registrationNotice = other.getRegistrationNotice();
        if (this$registrationNotice == null ? other$registrationNotice != null : !this$registrationNotice.equals(other$registrationNotice)) return false;
        final Object this$cancelNotice = this.getCancelNotice();
        final Object other$cancelNotice = other.getCancelNotice();
        if (this$cancelNotice == null ? other$cancelNotice != null : !this$cancelNotice.equals(other$cancelNotice)) return false;
        final Object this$paySet = this.getPaySet();
        final Object other$paySet = other.getPaySet();
        if (this$paySet == null ? other$paySet != null : !this$paySet.equals(other$paySet)) return false;
        final Object this$groupDiscount = this.getGroupDiscount();
        final Object other$groupDiscount = other.getGroupDiscount();
        if (this$groupDiscount == null ? other$groupDiscount != null : !this$groupDiscount.equals(other$groupDiscount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActivity;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $publicStatus = this.getPublicStatus();
        result = result * PRIME + ($publicStatus == null ? 43 : $publicStatus.hashCode());
        final Object $checkRepeat = this.getCheckRepeat();
        result = result * PRIME + ($checkRepeat == null ? 43 : $checkRepeat.hashCode());
        final Object $checkIn = this.getCheckIn();
        result = result * PRIME + ($checkIn == null ? 43 : $checkIn.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $voteClassification = this.getVoteClassification();
        result = result * PRIME + ($voteClassification == null ? 43 : $voteClassification.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $onHot = this.getOnHot();
        result = result * PRIME + ($onHot == null ? 43 : $onHot.hashCode());
        final Object $showRegisters = this.getShowRegisters();
        result = result * PRIME + ($showRegisters == null ? 43 : $showRegisters.hashCode());
        final Object $searchRegisterEnable = this.getSearchRegisterEnable();
        result = result * PRIME + ($searchRegisterEnable == null ? 43 : $searchRegisterEnable.hashCode());
        final Object $showAgenda = this.getShowAgenda();
        result = result * PRIME + ($showAgenda == null ? 43 : $showAgenda.hashCode());
        final Object $showIntro = this.getShowIntro();
        result = result * PRIME + ($showIntro == null ? 43 : $showIntro.hashCode());
        final Object $signupSeniorModeEnable = this.getSignupSeniorModeEnable();
        result = result * PRIME + ($signupSeniorModeEnable == null ? 43 : $signupSeniorModeEnable.hashCode());
        final Object $showRegistersType = this.getShowRegistersType();
        result = result * PRIME + ($showRegistersType == null ? 43 : $showRegistersType.hashCode());
        final Object $branchPartake = this.getBranchPartake();
        result = result * PRIME + ($branchPartake == null ? 43 : $branchPartake.hashCode());
        final Object $showUserNum = this.getShowUserNum();
        result = result * PRIME + ($showUserNum == null ? 43 : $showUserNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $allowDonate = this.getAllowDonate();
        result = result * PRIME + ($allowDonate == null ? 43 : $allowDonate.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $forbidComment = this.getForbidComment();
        result = result * PRIME + ($forbidComment == null ? 43 : $forbidComment.hashCode());
        final Object $gps = this.getGps();
        result = result * PRIME + ($gps == null ? 43 : $gps.hashCode());
        final Object $checkOutGps = this.getCheckOutGps();
        result = result * PRIME + ($checkOutGps == null ? 43 : $checkOutGps.hashCode());
        final Object $checkRange = this.getCheckRange();
        result = result * PRIME + ($checkRange == null ? 43 : $checkRange.hashCode());
        final Object $needRegistration = this.getNeedRegistration();
        result = result * PRIME + ($needRegistration == null ? 43 : $needRegistration.hashCode());
        final Object $needSign = this.getNeedSign();
        result = result * PRIME + ($needSign == null ? 43 : $needSign.hashCode());
        final Object $preventionAudit = this.getPreventionAudit();
        result = result * PRIME + ($preventionAudit == null ? 43 : $preventionAudit.hashCode());
        final Object $agendaCentralized = this.getAgendaCentralized();
        result = result * PRIME + ($agendaCentralized == null ? 43 : $agendaCentralized.hashCode());
        final Object $signWithCode = this.getSignWithCode();
        result = result * PRIME + ($signWithCode == null ? 43 : $signWithCode.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $albumId = this.getAlbumId();
        result = result * PRIME + ($albumId == null ? 43 : $albumId.hashCode());
        final Object $independentManage = this.getIndependentManage();
        result = result * PRIME + ($independentManage == null ? 43 : $independentManage.hashCode());
        final Object $relateId = this.getRelateId();
        result = result * PRIME + ($relateId == null ? 43 : $relateId.hashCode());
        final Object $relateType = this.getRelateType();
        result = result * PRIME + ($relateType == null ? 43 : $relateType.hashCode());
        final Object $hostUserId = this.getHostUserId();
        result = result * PRIME + ($hostUserId == null ? 43 : $hostUserId.hashCode());
        final Object $createUserId = this.getCreateUserId();
        result = result * PRIME + ($createUserId == null ? 43 : $createUserId.hashCode());
        final Object $memberServiceId = this.getMemberServiceId();
        result = result * PRIME + ($memberServiceId == null ? 43 : $memberServiceId.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $viewDisplay = this.getViewDisplay();
        result = result * PRIME + ($viewDisplay == null ? 43 : $viewDisplay.hashCode());
        final Object $liveAudit = this.getLiveAudit();
        result = result * PRIME + ($liveAudit == null ? 43 : $liveAudit.hashCode());
        final Object $openDiscount = this.getOpenDiscount();
        result = result * PRIME + ($openDiscount == null ? 43 : $openDiscount.hashCode());
        final Object $openOfferDiscount = this.getOpenOfferDiscount();
        result = result * PRIME + ($openOfferDiscount == null ? 43 : $openOfferDiscount.hashCode());
        final Object $pointActive = this.getPointActive();
        result = result * PRIME + ($pointActive == null ? 43 : $pointActive.hashCode());
        final Object $registrationNum = this.getRegistrationNum();
        result = result * PRIME + ($registrationNum == null ? 43 : $registrationNum.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $pointContribution = this.getPointContribution();
        result = result * PRIME + ($pointContribution == null ? 43 : $pointContribution.hashCode());
        final Object $canMultiRegister = this.getCanMultiRegister();
        result = result * PRIME + ($canMultiRegister == null ? 43 : $canMultiRegister.hashCode());
        final Object $canImportRegister = this.getCanImportRegister();
        result = result * PRIME + ($canImportRegister == null ? 43 : $canImportRegister.hashCode());
        final Object $canSelfRegister = this.getCanSelfRegister();
        result = result * PRIME + ($canSelfRegister == null ? 43 : $canSelfRegister.hashCode());
        final Object $canCompanyRegister = this.getCanCompanyRegister();
        result = result * PRIME + ($canCompanyRegister == null ? 43 : $canCompanyRegister.hashCode());
        final Object $companyAuditRequired = this.getCompanyAuditRequired();
        result = result * PRIME + ($companyAuditRequired == null ? 43 : $companyAuditRequired.hashCode());
        final Object $canCodeBuy = this.getCanCodeBuy();
        result = result * PRIME + ($canCodeBuy == null ? 43 : $canCodeBuy.hashCode());
        final Object $canCancel = this.getCanCancel();
        result = result * PRIME + ($canCancel == null ? 43 : $canCancel.hashCode());
        final Object $livePay = this.getLivePay();
        result = result * PRIME + ($livePay == null ? 43 : $livePay.hashCode());
        final Object $needAudit = this.getNeedAudit();
        result = result * PRIME + ($needAudit == null ? 43 : $needAudit.hashCode());
        final Object $divideDelayDay = this.getDivideDelayDay();
        result = result * PRIME + ($divideDelayDay == null ? 43 : $divideDelayDay.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $canInvoice = this.getCanInvoice();
        result = result * PRIME + ($canInvoice == null ? 43 : $canInvoice.hashCode());
        final Object $enableSpecialTicket = this.getEnableSpecialTicket();
        result = result * PRIME + ($enableSpecialTicket == null ? 43 : $enableSpecialTicket.hashCode());
        final Object $offlinePay = this.getOfflinePay();
        result = result * PRIME + ($offlinePay == null ? 43 : $offlinePay.hashCode());
        final Object $needUploadCert = this.getNeedUploadCert();
        result = result * PRIME + ($needUploadCert == null ? 43 : $needUploadCert.hashCode());
        final Object $payAccountId = this.getPayAccountId();
        result = result * PRIME + ($payAccountId == null ? 43 : $payAccountId.hashCode());
        final Object $activityCancel = this.getActivityCancel();
        result = result * PRIME + ($activityCancel == null ? 43 : $activityCancel.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $registrationAlready = this.getRegistrationAlready();
        result = result * PRIME + ($registrationAlready == null ? 43 : $registrationAlready.hashCode());
        final Object $hasSignUp = this.getHasSignUp();
        result = result * PRIME + ($hasSignUp == null ? 43 : $hasSignUp.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $needSignCredit = this.getNeedSignCredit();
        result = result * PRIME + ($needSignCredit == null ? 43 : $needSignCredit.hashCode());
        final Object $certAwardCondition = this.getCertAwardCondition();
        result = result * PRIME + ($certAwardCondition == null ? 43 : $certAwardCondition.hashCode());
        final Object $isExistMaterial = this.getIsExistMaterial();
        result = result * PRIME + ($isExistMaterial == null ? 43 : $isExistMaterial.hashCode());
        final Object $multiRegisterLimit = this.getMultiRegisterLimit();
        result = result * PRIME + ($multiRegisterLimit == null ? 43 : $multiRegisterLimit.hashCode());
        final Object $needCertId = this.getNeedCertId();
        result = result * PRIME + ($needCertId == null ? 43 : $needCertId.hashCode());
        final Object $payAfterAudit = this.getPayAfterAudit();
        result = result * PRIME + ($payAfterAudit == null ? 43 : $payAfterAudit.hashCode());
        final Object $settingTemplateId = this.getSettingTemplateId();
        result = result * PRIME + ($settingTemplateId == null ? 43 : $settingTemplateId.hashCode());
        final Object $pendingFormId = this.getPendingFormId();
        result = result * PRIME + ($pendingFormId == null ? 43 : $pendingFormId.hashCode());
        final Object $groupDiscountEnable = this.getGroupDiscountEnable();
        result = result * PRIME + ($groupDiscountEnable == null ? 43 : $groupDiscountEnable.hashCode());
        final Object $groupDiscountNum = this.getGroupDiscountNum();
        result = result * PRIME + ($groupDiscountNum == null ? 43 : $groupDiscountNum.hashCode());
        final Object $groupPreferType = this.getGroupPreferType();
        result = result * PRIME + ($groupPreferType == null ? 43 : $groupPreferType.hashCode());
        final Object $blacklistTag = this.getBlacklistTag();
        result = result * PRIME + ($blacklistTag == null ? 43 : $blacklistTag.hashCode());
        final Object $expertShow = this.getExpertShow();
        result = result * PRIME + ($expertShow == null ? 43 : $expertShow.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $activityAddress = this.getActivityAddress();
        result = result * PRIME + ($activityAddress == null ? 43 : $activityAddress.hashCode());
        final Object $organizersIntroduction = this.getOrganizersIntroduction();
        result = result * PRIME + ($organizersIntroduction == null ? 43 : $organizersIntroduction.hashCode());
        final Object $coOrganizersIntroduction = this.getCoOrganizersIntroduction();
        result = result * PRIME + ($coOrganizersIntroduction == null ? 43 : $coOrganizersIntroduction.hashCode());
        final Object $guidanceUnit = this.getGuidanceUnit();
        result = result * PRIME + ($guidanceUnit == null ? 43 : $guidanceUnit.hashCode());
        final Object $sponsor = this.getSponsor();
        result = result * PRIME + ($sponsor == null ? 43 : $sponsor.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $participants = this.getParticipants();
        result = result * PRIME + ($participants == null ? 43 : $participants.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $signUpCardConfig = this.getSignUpCardConfig();
        result = result * PRIME + ($signUpCardConfig == null ? 43 : $signUpCardConfig.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $signupSeniorEntryOrder = this.getSignupSeniorEntryOrder();
        result = result * PRIME + ($signupSeniorEntryOrder == null ? 43 : $signupSeniorEntryOrder.hashCode());
        final Object $signupSeniorThemeColor = this.getSignupSeniorThemeColor();
        result = result * PRIME + ($signupSeniorThemeColor == null ? 43 : $signupSeniorThemeColor.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $undertakerIntroduction = this.getUndertakerIntroduction();
        result = result * PRIME + ($undertakerIntroduction == null ? 43 : $undertakerIntroduction.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $liveImg = this.getLiveImg();
        result = result * PRIME + ($liveImg == null ? 43 : $liveImg.hashCode());
        final Object $liveCheck = this.getLiveCheck();
        result = result * PRIME + ($liveCheck == null ? 43 : $liveCheck.hashCode());
        final Object $longitude = this.getLongitude();
        result = result * PRIME + ($longitude == null ? 43 : $longitude.hashCode());
        final Object $latitude = this.getLatitude();
        result = result * PRIME + ($latitude == null ? 43 : $latitude.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        final Object $photoStartTime = this.getPhotoStartTime();
        result = result * PRIME + ($photoStartTime == null ? 43 : $photoStartTime.hashCode());
        final Object $photoEndTime = this.getPhotoEndTime();
        result = result * PRIME + ($photoEndTime == null ? 43 : $photoEndTime.hashCode());
        final Object $adminUserList = this.getAdminUserList();
        result = result * PRIME + ($adminUserList == null ? 43 : $adminUserList.hashCode());
        final Object $memberServiceBtnText = this.getMemberServiceBtnText();
        result = result * PRIME + ($memberServiceBtnText == null ? 43 : $memberServiceBtnText.hashCode());
        final Object $feeRemark = this.getFeeRemark();
        result = result * PRIME + ($feeRemark == null ? 43 : $feeRemark.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $signUpCode = this.getSignUpCode();
        result = result * PRIME + ($signUpCode == null ? 43 : $signUpCode.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $registrationBeginsTime = this.getRegistrationBeginsTime();
        result = result * PRIME + ($registrationBeginsTime == null ? 43 : $registrationBeginsTime.hashCode());
        final Object $registrationEndTime = this.getRegistrationEndTime();
        result = result * PRIME + ($registrationEndTime == null ? 43 : $registrationEndTime.hashCode());
        final Object $regPayStartTime = this.getRegPayStartTime();
        result = result * PRIME + ($regPayStartTime == null ? 43 : $regPayStartTime.hashCode());
        final Object $regPayEndTime = this.getRegPayEndTime();
        result = result * PRIME + ($regPayEndTime == null ? 43 : $regPayEndTime.hashCode());
        final Object $nowTime = this.getNowTime();
        result = result * PRIME + ($nowTime == null ? 43 : $nowTime.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $agendaList = this.getAgendaList();
        result = result * PRIME + ($agendaList == null ? 43 : $agendaList.hashCode());
        final Object $groupList = this.getGroupList();
        result = result * PRIME + ($groupList == null ? 43 : $groupList.hashCode());
        final Object $feeList = this.getFeeList();
        result = result * PRIME + ($feeList == null ? 43 : $feeList.hashCode());
        final Object $billingRatioConfigList = this.getBillingRatioConfigList();
        result = result * PRIME + ($billingRatioConfigList == null ? 43 : $billingRatioConfigList.hashCode());
        final Object $activityLive = this.getActivityLive();
        result = result * PRIME + ($activityLive == null ? 43 : $activityLive.hashCode());
        final Object $activityJump = this.getActivityJump();
        result = result * PRIME + ($activityJump == null ? 43 : $activityJump.hashCode());
        final Object $tencentMeeting = this.getTencentMeeting();
        result = result * PRIME + ($tencentMeeting == null ? 43 : $tencentMeeting.hashCode());
        final Object $organizersConfigs = this.getOrganizersConfigs();
        result = result * PRIME + ($organizersConfigs == null ? 43 : $organizersConfigs.hashCode());
        final Object $payInstruction = this.getPayInstruction();
        result = result * PRIME + ($payInstruction == null ? 43 : $payInstruction.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $createUsername = this.getCreateUsername();
        result = result * PRIME + ($createUsername == null ? 43 : $createUsername.hashCode());
        final Object $hostUsername = this.getHostUsername();
        result = result * PRIME + ($hostUsername == null ? 43 : $hostUsername.hashCode());
        final Object $disclaimer = this.getDisclaimer();
        result = result * PRIME + ($disclaimer == null ? 43 : $disclaimer.hashCode());
        final Object $registrationNotice = this.getRegistrationNotice();
        result = result * PRIME + ($registrationNotice == null ? 43 : $registrationNotice.hashCode());
        final Object $cancelNotice = this.getCancelNotice();
        result = result * PRIME + ($cancelNotice == null ? 43 : $cancelNotice.hashCode());
        final Object $paySet = this.getPaySet();
        result = result * PRIME + ($paySet == null ? 43 : $paySet.hashCode());
        final Object $groupDiscount = this.getGroupDiscount();
        result = result * PRIME + ($groupDiscount == null ? 43 : $groupDiscount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActivity(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", foreword=" + this.getForeword() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", activityAddress=" + this.getActivityAddress() + ", organizersIntroduction=" + this.getOrganizersIntroduction() + ", coOrganizersIntroduction=" + this.getCoOrganizersIntroduction() + ", guidanceUnit=" + this.getGuidanceUnit() + ", sponsor=" + this.getSponsor() + ", note=" + this.getNote() + ", participants=" + this.getParticipants() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", orgId=" + this.getOrgId() + ", publicStatus=" + this.getPublicStatus() + ", checkRepeat=" + this.getCheckRepeat() + ", checkIn=" + this.getCheckIn() + ", signUpCardConfig=" + this.getSignUpCardConfig() + ", auditStatus=" + this.getAuditStatus() + ", voteClassification=" + this.getVoteClassification() + ", rejectReason=" + this.getRejectReason() + ", onTop=" + this.getOnTop() + ", onHot=" + this.getOnHot() + ", showRegisters=" + this.getShowRegisters() + ", searchRegisterEnable=" + this.getSearchRegisterEnable() + ", showAgenda=" + this.getShowAgenda() + ", showIntro=" + this.getShowIntro() + ", signupSeniorModeEnable=" + this.getSignupSeniorModeEnable() + ", signupSeniorEntryOrder=" + this.getSignupSeniorEntryOrder() + ", signupSeniorThemeColor=" + this.getSignupSeniorThemeColor() + ", showRegistersType=" + this.getShowRegistersType() + ", branchPartake=" + this.getBranchPartake() + ", showUserNum=" + this.getShowUserNum() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", classificationId=" + this.getClassificationId() + ", allowDonate=" + this.getAllowDonate() + ", branchId=" + this.getBranchId() + ", activityType=" + this.getActivityType() + ", undertakerIntroduction=" + this.getUndertakerIntroduction() + ", forbidComment=" + this.getForbidComment() + ", tag=" + this.getTag() + ", liveImg=" + this.getLiveImg() + ", liveCheck=" + this.getLiveCheck() + ", gps=" + this.getGps() + ", checkOutGps=" + this.getCheckOutGps() + ", longitude=" + this.getLongitude() + ", latitude=" + this.getLatitude() + ", checkRange=" + this.getCheckRange() + ", needRegistration=" + this.getNeedRegistration() + ", needSign=" + this.getNeedSign() + ", article=" + this.getArticle() + ", photoStartTime=" + this.getPhotoStartTime() + ", photoEndTime=" + this.getPhotoEndTime() + ", preventionAudit=" + this.getPreventionAudit() + ", agendaCentralized=" + this.getAgendaCentralized() + ", signWithCode=" + this.getSignWithCode() + ", handSigned=" + this.getHandSigned() + ", albumId=" + this.getAlbumId() + ", independentManage=" + this.getIndependentManage() + ", relateId=" + this.getRelateId() + ", relateType=" + this.getRelateType() + ", hostUserId=" + this.getHostUserId() + ", createUserId=" + this.getCreateUserId() + ", adminUserList=" + this.getAdminUserList() + ", memberServiceId=" + this.getMemberServiceId() + ", memberServiceBtnText=" + this.getMemberServiceBtnText() + ", feeRemark=" + this.getFeeRemark() + ", feeDesc=" + this.getFeeDesc() + ", viewCount=" + this.getViewCount() + ", viewDisplay=" + this.getViewDisplay() + ", liveAudit=" + this.getLiveAudit() + ", signUpCode=" + this.getSignUpCode() + ", openDiscount=" + this.getOpenDiscount() + ", openOfferDiscount=" + this.getOpenOfferDiscount() + ", pointActive=" + this.getPointActive() + ", registrationNum=" + this.getRegistrationNum() + ", certId=" + this.getCertId() + ", pointContribution=" + this.getPointContribution() + ", cost=" + this.getCost() + ", canMultiRegister=" + this.getCanMultiRegister() + ", canImportRegister=" + this.getCanImportRegister() + ", canSelfRegister=" + this.getCanSelfRegister() + ", canCompanyRegister=" + this.getCanCompanyRegister() + ", companyAuditRequired=" + this.getCompanyAuditRequired() + ", canCodeBuy=" + this.getCanCodeBuy() + ", canCancel=" + this.getCanCancel() + ", livePay=" + this.getLivePay() + ", needAudit=" + this.getNeedAudit() + ", registrationBeginsTime=" + this.getRegistrationBeginsTime() + ", registrationEndTime=" + this.getRegistrationEndTime() + ", regPayStartTime=" + this.getRegPayStartTime() + ", regPayEndTime=" + this.getRegPayEndTime() + ", nowTime=" + this.getNowTime() + ", branchName=" + this.getBranchName() + ", typeName=" + this.getTypeName() + ", agendaList=" + this.getAgendaList() + ", groupList=" + this.getGroupList() + ", feeList=" + this.getFeeList() + ", billingRatioConfigList=" + this.getBillingRatioConfigList() + ", divideDelayDay=" + this.getDivideDelayDay() + ", activityLive=" + this.getActivityLive() + ", activityJump=" + this.getActivityJump() + ", tencentMeeting=" + this.getTencentMeeting() + ", registerCount=" + this.getRegisterCount() + ", organizersConfigs=" + this.getOrganizersConfigs() + ", canInvoice=" + this.getCanInvoice() + ", enableSpecialTicket=" + this.getEnableSpecialTicket() + ", offlinePay=" + this.getOfflinePay() + ", payInstruction=" + this.getPayInstruction() + ", certLevel=" + this.getCertLevel() + ", certName=" + this.getCertName() + ", needUploadCert=" + this.getNeedUploadCert() + ", payAccountId=" + this.getPayAccountId() + ", activityCancel=" + this.getActivityCancel() + ", suId=" + this.getSuId() + ", registrationAlready=" + this.getRegistrationAlready() + ", createUsername=" + this.getCreateUsername() + ", hostUsername=" + this.getHostUsername() + ", disclaimer=" + this.getDisclaimer() + ", registrationNotice=" + this.getRegistrationNotice() + ", cancelNotice=" + this.getCancelNotice() + ", hasSignUp=" + this.getHasSignUp() + ", pointRuleId=" + this.getPointRuleId() + ", questionnaireId=" + this.getQuestionnaireId() + ", needSignCredit=" + this.getNeedSignCredit() + ", certAwardCondition=" + this.getCertAwardCondition() + ", isExistMaterial=" + this.getIsExistMaterial() + ", multiRegisterLimit=" + this.getMultiRegisterLimit() + ", needCertId=" + this.getNeedCertId() + ", payAfterAudit=" + this.getPayAfterAudit() + ", settingTemplateId=" + this.getSettingTemplateId() + ", pendingFormId=" + this.getPendingFormId() + ", paySet=" + this.getPaySet() + ", groupDiscountEnable=" + this.getGroupDiscountEnable() + ", groupDiscountNum=" + this.getGroupDiscountNum() + ", groupDiscount=" + this.getGroupDiscount() + ", groupPreferType=" + this.getGroupPreferType() + ", blacklistTag=" + this.getBlacklistTag() + ", expertShow=" + this.getExpertShow() + ")";
    }
}
