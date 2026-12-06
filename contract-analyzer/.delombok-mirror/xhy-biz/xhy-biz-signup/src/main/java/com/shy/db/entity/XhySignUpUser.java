package com.shy.db.entity;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.itfc.DisposeJobName;
import com.shy.common.util.Valid;
import com.shy.db.spi.activity.TagInfoInclude;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.spi.order.VoucherRecordInfo;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Table(name = "`xhy_sign_up_user`")
public class XhySignUpUser implements Serializable, TagInfoInclude, DisposeJobName, ListColumnItem, TenantShIdBody {
    /**
     * 主键id，确定某一活动
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`su_id`")
    private Long suId;
    @Column(name = "`tag_id`")
    private Long tagId;
    @Column(name = "`request_id`")
    private Long requestId;
    /**
     * 人员id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 会员id
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 报名单位
     */
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。
     */
    @Column(name = "`company_member_id`")
    private Long companyMemberId;
    /**
     * 单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。
     */
    @Column(name = "`company_delegate_sign_up`")
    private Boolean companyDelegateSignUp;
    @Column(name = "`scan_code`")
    private String scanCode;
    @Column(name = "`reminder`")
    private String reminder;
    @Column(name = "`cert_level`")
    private String certLevel;
    @Column(name = "`scan_code_url`")
    private String scanCodeUrl;
    /**
     * 报名时间
     */
    @Column(name = "`registration_time`")
    private Date registrationTime;
    /**
     * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付）
     * @see com.shy.db.enums.RegistrationStatusEnum
     */
    @Column(name = "`registration_status`")
    private Integer registrationStatus;
    /**
     * 抽签号/考号
     */
    @Column(name = "`draw_no`")
    private Integer drawNo;
    /**
     * 考试是否通过 -1未通过 0待批改  1 已通过
     */
    @Column(name = "`passed`")
    private Integer passed;
    /**
     * 签到时间
     */
    @Column(name = "`check_time`")
    private Date checkTime;
    /**
     * 签到管理员
     */
    @Column(name = "`check_admin`")
    private Long checkAdmin;
    /**
     * 签退时间
     */
    @Column(name = "`check_out_time`")
    private Date checkOutTime;
    /**
     * 胸卡打印时间（null 表示未打印）
     */
    @Column(name = "`name_card_print_time`")
    private Date nameCardPrintTime;
    /**
     * 到期时间
     */
    @Column(name = "`expire_time`")
    private Date expireTime;
    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    @Column(name = "`check_status`")
    private Integer checkStatus;
    /**
     * 自定义排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 备注
     */
    @Column(name = "`admin_note`")
    private String adminNote;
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
     * 实际支付金额
     */
    @Column(name = "`cost`")
    private BigDecimal cost;
    /**
     * 参与报名颁发的证书id
     */
    @Column(name = "`mc_id`")
    private Long mcId;
    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    @Column(name = "`registration_id`")
    private Long registrationId;
    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    @Column(name = "`group_id`")
    private Long groupId;
    /**
     * 手签图片
     */
    @Column(name = "sign_pic")
    private String signPic;
    @Transient
    private Boolean isLive;
    @Transient
    private String gender;
    @Transient
    private String tagName;
    @Transient
    private Integer userType;
    @Transient
    private Integer memberType;
    @Transient
    private String delegateCompanyName;
    @Transient
    private String activityTitle;
    @Transient
    private Integer auditStatus;
    @Transient
    private String feeNames;
    /**
     * 继续教育培训套餐：学时（与 {@link com.shy.db.dto.SignUserFeeNameDto#getPackageClassHours()} 同步）
     */
    @Transient
    private BigDecimal packageClassHours;
    /**
     * 继续教育培训套餐：学分
     */
    @Transient
    private BigDecimal packageStudyCredit;
    /**
     * 继续教育培训套餐：课程名称（逗号分隔）
     */
    @Transient
    private String packageCourses;
    @Transient
    private String memberName;
    /**
     * 多项缴费明细
     */
    @Transient
    private List<MultiFeeDto> multiFees;
    /**
     * 单位报名时选择的代表单位；直接单位报名整批共用同一个代表单位，投票人另见 companyDelegateSignUp
     * 历史遗留：该列 4.4 版本引入（曾表示「参会代表单位」），当前 4.9 已把单位口径收敛到 companyId，
     * 但老版本小程序/历史数据仍依赖 delegateCompany，暂不删除列，观察后随老端全量升级再退场。
     */
    @Transient
    private Long delegateCompany;
    /**
     * 活动id
     */
    @Transient
    private Integer activityId;
    @Transient
    private XhyFormAnswer formAnswers;
    @Transient
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    @Transient
    private List<Long> agendaIds;
    /**
     * 姓名（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    @Column(name = "`username`")
    private String username;
    /**
     * 公司名字（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    @Column(name = "`company_name`")
    private String companyName;
    /**
     * 手机号（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    @Column(name = "`mobile`")
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    /**
     * 姓名拼音首字母（报名时的快照，供报名列表首字母搜索）
     */
    @Column(name = "`first_letter`")
    private String firstLetter;
    @Transient
    @Desensitization(DesensitizationTypeEnum.ID_CARD)
    private String idCard;
    /**
     * 准考证号（报名表单字段，列表展示用）
     */
    @Transient
    private String admissionNo;
    /**
     * 单位职务
     */
    @Transient
    private String jobName;
    /**
     * 报名时填写的公司职务
     */
    @Column(name = "`company_job`")
    private String companyJob;
    /**
     * 报名提交人
     */
    @Transient
    private String committer;
    /**
     * 0-非会员，1-会员
     */
    @Transient
    private Integer isMember;
    /**
     * 是否存在签到记录（签到/签退/打卡任一），列表展示用：
     * 参会者列表据此决定是否显示「查看历史记录」入口，不依赖签到状态。
     */
    @Transient
    private Boolean hasCheckRecord;
    /**
     * 用户头像
     */
    @Transient
    private String ownAvatar;
    @Transient
    private Long subjectId;
    @Transient
    private List<Long> tagIds;
    @Transient
    private String channelSource;
    @Transient
    private String checkAdminName;
    @Transient
    private Double discount;
    @Transient
    private Integer payStatus;
    @Transient
    private Integer payType;
    /**
     * 参与时长
     */
    @Transient
    private String activityDuration;
    @Transient
    private String groupInfo;
    /**
     * 上传凭证图片地址
     */
    @Transient
    private String proofUrl;
    /**
     * 代金券id
     */
    @Transient
    private Long voucherId;
    /**
     * 代金券记录信息
     */
    @Transient
    private VoucherRecordInfo voucherRecordInfo;
    /**
     * 会员管理员id
     */
    @Transient
    private Long adminId;
    /**
     * 会员管理员名称
     */
    @Transient
    private String adminName;
    /**
     * 报名订单审核人用户 id（xhy_sign_up_request.audit_user_id）
     */
    @Transient
    private Long signUpAuditUserId;
    /**
     * 报名订单审核人姓名（与报名审核列表 auditUserName 一致）
     */
    @Transient
    private String auditUserName;
    /**
     * 继续教育/培训报名列表：考试得分（非表字段）
     */
    @Transient
    private Double score;
    /**
     * 在线课程已获得学时（非表字段）。
     */
    @Transient
    private BigDecimal classHours;
    /**
     * 在线课程剩余有效天数；过期时为“已过期”（非表字段）。
     */
    @Transient
    private Object validDays;
    @Transient
    private Integer branchId;
    /**
     * 是否为单位预报名（非表字段）
     */
    @Transient
    private Boolean isCompanyPre;
    /**
     * 是否为「直接单位报名」（非表字段）：前端单位报名入口、审核关闭时提交置 true。
     * 此时 delegateCompany 代表单位会落到 companyId，companyName 仍保留表单单位名称。
     */
    @Transient
    private Boolean directCompanyRegister;
    @Transient
    private Long companyPreId;
    @Transient
    private Integer companyPreStatus;
    @Transient
    private String companyPreRejectReason;

    public String getActivityDuration(List<XhyCheckRecord> checkRecords) {
        //记录的是最后一次的签到时间
        Date checkTime = getCheckTime();
        if (checkTime == null && CollUtil.isEmpty(checkRecords)) return "未签到";
        if (getCheckOutTime() == null) return "未签退";
        //计算活动时长需要从第一次签到开始算起
        if (CollUtil.isNotEmpty(checkRecords)) {
            checkTime = checkRecords.get(0).getCreateTime();
        }
        long timeDifference = getCheckOutTime().getTime() - checkTime.getTime();
        if (timeDifference < 0) return "提前签退";
        long hours = timeDifference / (1000 * 60 * 60);
        long minutes = (timeDifference % (1000 * 60 * 60)) / (1000 * 60);
        return hours > 0 ? hours + "小时" + minutes + "分钟" : minutes + "分钟";
    }

    private static final long serialVersionUID = 1L;

    /**
     * @return 0 待审核 1 报名通过 2 报名失败
     */
    public Integer getAuditStatus() {
        if (this.auditStatus != null) {
            return this.auditStatus;
        }
        if (this.registrationStatus == null) {
            return -1;
        }
        if (Boolean.TRUE.equals(this.isCompanyPre)) {
            return 0;
        }
        return this.getRegistrationStatus() >= 1 ? 1 : this.getRegistrationStatus() == -2 ? 2 : 0;
    }

    public List<MultiFeeDto> getMultiFees() {
        return multiFees == null ? new ArrayList<>(0) : multiFees;
    }

    @Override
    public Long selfSignUserId() {
        return this.getId();
    }

    @Override
    public void putTagIds(List<Long> tagIds) {
        this.setTagIds(tagIds);
    }

    @Override
    public void putTagName(String tagName) {
        this.setTagName(tagName);
    }

    public Boolean expired() {
        return getExpireTime() != null && getExpireTime().before(new Date());
    }

    public XhySignUpUser() {
    }

    /**
     * 主键id，确定某一活动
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

    public Long getSuId() {
        return this.suId;
    }

    public Long getTagId() {
        return this.tagId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 人员id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 会员id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 报名单位
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。
     */
    public Long getCompanyMemberId() {
        return this.companyMemberId;
    }

    /**
     * 单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。
     */
    public Boolean getCompanyDelegateSignUp() {
        return this.companyDelegateSignUp;
    }

    public String getScanCode() {
        return this.scanCode;
    }

    public String getReminder() {
        return this.reminder;
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public String getScanCodeUrl() {
        return this.scanCodeUrl;
    }

    /**
     * 报名时间
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付）
     * @see com.shy.db.enums.RegistrationStatusEnum
     */
    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 抽签号/考号
     */
    public Integer getDrawNo() {
        return this.drawNo;
    }

    /**
     * 考试是否通过 -1未通过 0待批改  1 已通过
     */
    public Integer getPassed() {
        return this.passed;
    }

    /**
     * 签到时间
     */
    public Date getCheckTime() {
        return this.checkTime;
    }

    /**
     * 签到管理员
     */
    public Long getCheckAdmin() {
        return this.checkAdmin;
    }

    /**
     * 签退时间
     */
    public Date getCheckOutTime() {
        return this.checkOutTime;
    }

    /**
     * 胸卡打印时间（null 表示未打印）
     */
    public Date getNameCardPrintTime() {
        return this.nameCardPrintTime;
    }

    /**
     * 到期时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    /**
     * 自定义排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 备注
     */
    public String getAdminNote() {
        return this.adminNote;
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
     * 实际支付金额
     */
    public BigDecimal getCost() {
        return this.cost;
    }

    /**
     * 参与报名颁发的证书id
     */
    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    public Long getRegistrationId() {
        return this.registrationId;
    }

    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 手签图片
     */
    public String getSignPic() {
        return this.signPic;
    }

    public Boolean getIsLive() {
        return this.isLive;
    }

    public String getGender() {
        return this.gender;
    }

    public String getTagName() {
        return this.tagName;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getDelegateCompanyName() {
        return this.delegateCompanyName;
    }

    public String getActivityTitle() {
        return this.activityTitle;
    }

    public String getFeeNames() {
        return this.feeNames;
    }

    /**
     * 继续教育培训套餐：学时（与 {@link com.shy.db.dto.SignUserFeeNameDto#getPackageClassHours()} 同步）
     */
    public BigDecimal getPackageClassHours() {
        return this.packageClassHours;
    }

    /**
     * 继续教育培训套餐：学分
     */
    public BigDecimal getPackageStudyCredit() {
        return this.packageStudyCredit;
    }

    /**
     * 继续教育培训套餐：课程名称（逗号分隔）
     */
    public String getPackageCourses() {
        return this.packageCourses;
    }

    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 单位报名时选择的代表单位；直接单位报名整批共用同一个代表单位，投票人另见 companyDelegateSignUp
     * 历史遗留：该列 4.4 版本引入（曾表示「参会代表单位」），当前 4.9 已把单位口径收敛到 companyId，
     * 但老版本小程序/历史数据仍依赖 delegateCompany，暂不删除列，观察后随老端全量升级再退场。
     */
    public Long getDelegateCompany() {
        return this.delegateCompany;
    }

    /**
     * 活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    public XhyFormAnswer getFormAnswers() {
        return this.formAnswers;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public List<Long> getAgendaIds() {
        return this.agendaIds;
    }

    /**
     * 姓名（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 公司名字（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 手机号（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 姓名拼音首字母（报名时的快照，供报名列表首字母搜索）
     */
    public String getFirstLetter() {
        return this.firstLetter;
    }

    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 准考证号（报名表单字段，列表展示用）
     */
    public String getAdmissionNo() {
        return this.admissionNo;
    }

    /**
     * 单位职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 报名时填写的公司职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 报名提交人
     */
    public String getCommitter() {
        return this.committer;
    }

    /**
     * 0-非会员，1-会员
     */
    public Integer getIsMember() {
        return this.isMember;
    }

    /**
     * 是否存在签到记录（签到/签退/打卡任一），列表展示用：
     * 参会者列表据此决定是否显示「查看历史记录」入口，不依赖签到状态。
     */
    public Boolean getHasCheckRecord() {
        return this.hasCheckRecord;
    }

    /**
     * 用户头像
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public List<Long> getTagIds() {
        return this.tagIds;
    }

    public String getChannelSource() {
        return this.channelSource;
    }

    public String getCheckAdminName() {
        return this.checkAdminName;
    }

    public Double getDiscount() {
        return this.discount;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getPayType() {
        return this.payType;
    }

    /**
     * 参与时长
     */
    public String getActivityDuration() {
        return this.activityDuration;
    }

    public String getGroupInfo() {
        return this.groupInfo;
    }

    /**
     * 上传凭证图片地址
     */
    public String getProofUrl() {
        return this.proofUrl;
    }

    /**
     * 代金券id
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 代金券记录信息
     */
    public VoucherRecordInfo getVoucherRecordInfo() {
        return this.voucherRecordInfo;
    }

    /**
     * 会员管理员id
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 会员管理员名称
     */
    public String getAdminName() {
        return this.adminName;
    }

    /**
     * 报名订单审核人用户 id（xhy_sign_up_request.audit_user_id）
     */
    public Long getSignUpAuditUserId() {
        return this.signUpAuditUserId;
    }

    /**
     * 报名订单审核人姓名（与报名审核列表 auditUserName 一致）
     */
    public String getAuditUserName() {
        return this.auditUserName;
    }

    /**
     * 继续教育/培训报名列表：考试得分（非表字段）
     */
    public Double getScore() {
        return this.score;
    }

    /**
     * 在线课程已获得学时（非表字段）。
     */
    public BigDecimal getClassHours() {
        return this.classHours;
    }

    /**
     * 在线课程剩余有效天数；过期时为“已过期”（非表字段）。
     */
    public Object getValidDays() {
        return this.validDays;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 是否为单位预报名（非表字段）
     */
    public Boolean getIsCompanyPre() {
        return this.isCompanyPre;
    }

    /**
     * 是否为「直接单位报名」（非表字段）：前端单位报名入口、审核关闭时提交置 true。
     * 此时 delegateCompany 代表单位会落到 companyId，companyName 仍保留表单单位名称。
     */
    public Boolean getDirectCompanyRegister() {
        return this.directCompanyRegister;
    }

    public Long getCompanyPreId() {
        return this.companyPreId;
    }

    public Integer getCompanyPreStatus() {
        return this.companyPreStatus;
    }

    public String getCompanyPreRejectReason() {
        return this.companyPreRejectReason;
    }

    /**
     * 主键id，确定某一活动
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

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 人员id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 会员id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 报名单位
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 本场报名单位的有效会员身份；0 表示无单位会籍，历史未记录时为 null。
     */
    public void setCompanyMemberId(final Long companyMemberId) {
        this.companyMemberId = companyMemberId;
    }

    /**
     * 单位报名是否代表单位行使会员单位参会权利；1=投票人，0=普通参会。
     */
    public void setCompanyDelegateSignUp(final Boolean companyDelegateSignUp) {
        this.companyDelegateSignUp = companyDelegateSignUp;
    }

    public void setScanCode(final String scanCode) {
        this.scanCode = scanCode;
    }

    public void setReminder(final String reminder) {
        this.reminder = reminder;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setScanCodeUrl(final String scanCodeUrl) {
        this.scanCodeUrl = scanCodeUrl;
    }

    /**
     * 报名时间
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5现场支付（待审核） 6 报名成功（现场支付）
     * @see com.shy.db.enums.RegistrationStatusEnum
     */
    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    /**
     * 抽签号/考号
     */
    public void setDrawNo(final Integer drawNo) {
        this.drawNo = drawNo;
    }

    /**
     * 考试是否通过 -1未通过 0待批改  1 已通过
     */
    public void setPassed(final Integer passed) {
        this.passed = passed;
    }

    /**
     * 签到时间
     */
    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    /**
     * 签到管理员
     */
    public void setCheckAdmin(final Long checkAdmin) {
        this.checkAdmin = checkAdmin;
    }

    /**
     * 签退时间
     */
    public void setCheckOutTime(final Date checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    /**
     * 胸卡打印时间（null 表示未打印）
     */
    public void setNameCardPrintTime(final Date nameCardPrintTime) {
        this.nameCardPrintTime = nameCardPrintTime;
    }

    /**
     * 到期时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 签到状态1-已签到0-未签到 2已签退
     */
    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 自定义排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 备注
     */
    public void setAdminNote(final String adminNote) {
        this.adminNote = adminNote;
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
     * 实际支付金额
     */
    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    /**
     * 参与报名颁发的证书id
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    /**
     * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 手签图片
     */
    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setIsLive(final Boolean isLive) {
        this.isLive = isLive;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setDelegateCompanyName(final String delegateCompanyName) {
        this.delegateCompanyName = delegateCompanyName;
    }

    public void setActivityTitle(final String activityTitle) {
        this.activityTitle = activityTitle;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    /**
     * 继续教育培训套餐：学时（与 {@link com.shy.db.dto.SignUserFeeNameDto#getPackageClassHours()} 同步）
     */
    public void setPackageClassHours(final BigDecimal packageClassHours) {
        this.packageClassHours = packageClassHours;
    }

    /**
     * 继续教育培训套餐：学分
     */
    public void setPackageStudyCredit(final BigDecimal packageStudyCredit) {
        this.packageStudyCredit = packageStudyCredit;
    }

    /**
     * 继续教育培训套餐：课程名称（逗号分隔）
     */
    public void setPackageCourses(final String packageCourses) {
        this.packageCourses = packageCourses;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 多项缴费明细
     */
    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    /**
     * 单位报名时选择的代表单位；直接单位报名整批共用同一个代表单位，投票人另见 companyDelegateSignUp
     * 历史遗留：该列 4.4 版本引入（曾表示「参会代表单位」），当前 4.9 已把单位口径收敛到 companyId，
     * 但老版本小程序/历史数据仍依赖 delegateCompany，暂不删除列，观察后随老端全量升级再退场。
     */
    public void setDelegateCompany(final Long delegateCompany) {
        this.delegateCompany = delegateCompany;
    }

    /**
     * 活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setFormAnswers(final XhyFormAnswer formAnswers) {
        this.formAnswers = formAnswers;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setAgendaIds(final List<Long> agendaIds) {
        this.agendaIds = agendaIds;
    }

    /**
     * 姓名（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 公司名字（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 手机号（报名时的快照，来源：报名表单答案；列表展示与综合搜索同源）
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 姓名拼音首字母（报名时的快照，供报名列表首字母搜索）
     */
    public void setFirstLetter(final String firstLetter) {
        this.firstLetter = firstLetter;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 准考证号（报名表单字段，列表展示用）
     */
    public void setAdmissionNo(final String admissionNo) {
        this.admissionNo = admissionNo;
    }

    /**
     * 单位职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 报名时填写的公司职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 报名提交人
     */
    public void setCommitter(final String committer) {
        this.committer = committer;
    }

    /**
     * 0-非会员，1-会员
     */
    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    /**
     * 是否存在签到记录（签到/签退/打卡任一），列表展示用：
     * 参会者列表据此决定是否显示「查看历史记录」入口，不依赖签到状态。
     */
    public void setHasCheckRecord(final Boolean hasCheckRecord) {
        this.hasCheckRecord = hasCheckRecord;
    }

    /**
     * 用户头像
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setTagIds(final List<Long> tagIds) {
        this.tagIds = tagIds;
    }

    public void setChannelSource(final String channelSource) {
        this.channelSource = channelSource;
    }

    public void setCheckAdminName(final String checkAdminName) {
        this.checkAdminName = checkAdminName;
    }

    public void setDiscount(final Double discount) {
        this.discount = discount;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    /**
     * 参与时长
     */
    public void setActivityDuration(final String activityDuration) {
        this.activityDuration = activityDuration;
    }

    public void setGroupInfo(final String groupInfo) {
        this.groupInfo = groupInfo;
    }

    /**
     * 上传凭证图片地址
     */
    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    /**
     * 代金券id
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 代金券记录信息
     */
    public void setVoucherRecordInfo(final VoucherRecordInfo voucherRecordInfo) {
        this.voucherRecordInfo = voucherRecordInfo;
    }

    /**
     * 会员管理员id
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 会员管理员名称
     */
    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    /**
     * 报名订单审核人用户 id（xhy_sign_up_request.audit_user_id）
     */
    public void setSignUpAuditUserId(final Long signUpAuditUserId) {
        this.signUpAuditUserId = signUpAuditUserId;
    }

    /**
     * 报名订单审核人姓名（与报名审核列表 auditUserName 一致）
     */
    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    /**
     * 继续教育/培训报名列表：考试得分（非表字段）
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    /**
     * 在线课程已获得学时（非表字段）。
     */
    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    /**
     * 在线课程剩余有效天数；过期时为“已过期”（非表字段）。
     */
    public void setValidDays(final Object validDays) {
        this.validDays = validDays;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 是否为单位预报名（非表字段）
     */
    public void setIsCompanyPre(final Boolean isCompanyPre) {
        this.isCompanyPre = isCompanyPre;
    }

    /**
     * 是否为「直接单位报名」（非表字段）：前端单位报名入口、审核关闭时提交置 true。
     * 此时 delegateCompany 代表单位会落到 companyId，companyName 仍保留表单单位名称。
     */
    public void setDirectCompanyRegister(final Boolean directCompanyRegister) {
        this.directCompanyRegister = directCompanyRegister;
    }

    public void setCompanyPreId(final Long companyPreId) {
        this.companyPreId = companyPreId;
    }

    public void setCompanyPreStatus(final Integer companyPreStatus) {
        this.companyPreStatus = companyPreStatus;
    }

    public void setCompanyPreRejectReason(final String companyPreRejectReason) {
        this.companyPreRejectReason = companyPreRejectReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpUser)) return false;
        final XhySignUpUser other = (XhySignUpUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$companyMemberId = this.getCompanyMemberId();
        final Object other$companyMemberId = other.getCompanyMemberId();
        if (this$companyMemberId == null ? other$companyMemberId != null : !this$companyMemberId.equals(other$companyMemberId)) return false;
        final Object this$companyDelegateSignUp = this.getCompanyDelegateSignUp();
        final Object other$companyDelegateSignUp = other.getCompanyDelegateSignUp();
        if (this$companyDelegateSignUp == null ? other$companyDelegateSignUp != null : !this$companyDelegateSignUp.equals(other$companyDelegateSignUp)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$drawNo = this.getDrawNo();
        final Object other$drawNo = other.getDrawNo();
        if (this$drawNo == null ? other$drawNo != null : !this$drawNo.equals(other$drawNo)) return false;
        final Object this$passed = this.getPassed();
        final Object other$passed = other.getPassed();
        if (this$passed == null ? other$passed != null : !this$passed.equals(other$passed)) return false;
        final Object this$checkAdmin = this.getCheckAdmin();
        final Object other$checkAdmin = other.getCheckAdmin();
        if (this$checkAdmin == null ? other$checkAdmin != null : !this$checkAdmin.equals(other$checkAdmin)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$isLive = this.getIsLive();
        final Object other$isLive = other.getIsLive();
        if (this$isLive == null ? other$isLive != null : !this$isLive.equals(other$isLive)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$delegateCompany = this.getDelegateCompany();
        final Object other$delegateCompany = other.getDelegateCompany();
        if (this$delegateCompany == null ? other$delegateCompany != null : !this$delegateCompany.equals(other$delegateCompany)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$hasCheckRecord = this.getHasCheckRecord();
        final Object other$hasCheckRecord = other.getHasCheckRecord();
        if (this$hasCheckRecord == null ? other$hasCheckRecord != null : !this$hasCheckRecord.equals(other$hasCheckRecord)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$discount = this.getDiscount();
        final Object other$discount = other.getDiscount();
        if (this$discount == null ? other$discount != null : !this$discount.equals(other$discount)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$signUpAuditUserId = this.getSignUpAuditUserId();
        final Object other$signUpAuditUserId = other.getSignUpAuditUserId();
        if (this$signUpAuditUserId == null ? other$signUpAuditUserId != null : !this$signUpAuditUserId.equals(other$signUpAuditUserId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$isCompanyPre = this.getIsCompanyPre();
        final Object other$isCompanyPre = other.getIsCompanyPre();
        if (this$isCompanyPre == null ? other$isCompanyPre != null : !this$isCompanyPre.equals(other$isCompanyPre)) return false;
        final Object this$directCompanyRegister = this.getDirectCompanyRegister();
        final Object other$directCompanyRegister = other.getDirectCompanyRegister();
        if (this$directCompanyRegister == null ? other$directCompanyRegister != null : !this$directCompanyRegister.equals(other$directCompanyRegister)) return false;
        final Object this$companyPreId = this.getCompanyPreId();
        final Object other$companyPreId = other.getCompanyPreId();
        if (this$companyPreId == null ? other$companyPreId != null : !this$companyPreId.equals(other$companyPreId)) return false;
        final Object this$companyPreStatus = this.getCompanyPreStatus();
        final Object other$companyPreStatus = other.getCompanyPreStatus();
        if (this$companyPreStatus == null ? other$companyPreStatus != null : !this$companyPreStatus.equals(other$companyPreStatus)) return false;
        final Object this$scanCode = this.getScanCode();
        final Object other$scanCode = other.getScanCode();
        if (this$scanCode == null ? other$scanCode != null : !this$scanCode.equals(other$scanCode)) return false;
        final Object this$reminder = this.getReminder();
        final Object other$reminder = other.getReminder();
        if (this$reminder == null ? other$reminder != null : !this$reminder.equals(other$reminder)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$scanCodeUrl = this.getScanCodeUrl();
        final Object other$scanCodeUrl = other.getScanCodeUrl();
        if (this$scanCodeUrl == null ? other$scanCodeUrl != null : !this$scanCodeUrl.equals(other$scanCodeUrl)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$checkOutTime = this.getCheckOutTime();
        final Object other$checkOutTime = other.getCheckOutTime();
        if (this$checkOutTime == null ? other$checkOutTime != null : !this$checkOutTime.equals(other$checkOutTime)) return false;
        final Object this$nameCardPrintTime = this.getNameCardPrintTime();
        final Object other$nameCardPrintTime = other.getNameCardPrintTime();
        if (this$nameCardPrintTime == null ? other$nameCardPrintTime != null : !this$nameCardPrintTime.equals(other$nameCardPrintTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$adminNote = this.getAdminNote();
        final Object other$adminNote = other.getAdminNote();
        if (this$adminNote == null ? other$adminNote != null : !this$adminNote.equals(other$adminNote)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$delegateCompanyName = this.getDelegateCompanyName();
        final Object other$delegateCompanyName = other.getDelegateCompanyName();
        if (this$delegateCompanyName == null ? other$delegateCompanyName != null : !this$delegateCompanyName.equals(other$delegateCompanyName)) return false;
        final Object this$activityTitle = this.getActivityTitle();
        final Object other$activityTitle = other.getActivityTitle();
        if (this$activityTitle == null ? other$activityTitle != null : !this$activityTitle.equals(other$activityTitle)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        final Object this$packageClassHours = this.getPackageClassHours();
        final Object other$packageClassHours = other.getPackageClassHours();
        if (this$packageClassHours == null ? other$packageClassHours != null : !this$packageClassHours.equals(other$packageClassHours)) return false;
        final Object this$packageStudyCredit = this.getPackageStudyCredit();
        final Object other$packageStudyCredit = other.getPackageStudyCredit();
        if (this$packageStudyCredit == null ? other$packageStudyCredit != null : !this$packageStudyCredit.equals(other$packageStudyCredit)) return false;
        final Object this$packageCourses = this.getPackageCourses();
        final Object other$packageCourses = other.getPackageCourses();
        if (this$packageCourses == null ? other$packageCourses != null : !this$packageCourses.equals(other$packageCourses)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$agendaIds = this.getAgendaIds();
        final Object other$agendaIds = other.getAgendaIds();
        if (this$agendaIds == null ? other$agendaIds != null : !this$agendaIds.equals(other$agendaIds)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$firstLetter = this.getFirstLetter();
        final Object other$firstLetter = other.getFirstLetter();
        if (this$firstLetter == null ? other$firstLetter != null : !this$firstLetter.equals(other$firstLetter)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$admissionNo = this.getAdmissionNo();
        final Object other$admissionNo = other.getAdmissionNo();
        if (this$admissionNo == null ? other$admissionNo != null : !this$admissionNo.equals(other$admissionNo)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$committer = this.getCommitter();
        final Object other$committer = other.getCommitter();
        if (this$committer == null ? other$committer != null : !this$committer.equals(other$committer)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$channelSource = this.getChannelSource();
        final Object other$channelSource = other.getChannelSource();
        if (this$channelSource == null ? other$channelSource != null : !this$channelSource.equals(other$channelSource)) return false;
        final Object this$checkAdminName = this.getCheckAdminName();
        final Object other$checkAdminName = other.getCheckAdminName();
        if (this$checkAdminName == null ? other$checkAdminName != null : !this$checkAdminName.equals(other$checkAdminName)) return false;
        final Object this$activityDuration = this.getActivityDuration();
        final Object other$activityDuration = other.getActivityDuration();
        if (this$activityDuration == null ? other$activityDuration != null : !this$activityDuration.equals(other$activityDuration)) return false;
        final Object this$groupInfo = this.getGroupInfo();
        final Object other$groupInfo = other.getGroupInfo();
        if (this$groupInfo == null ? other$groupInfo != null : !this$groupInfo.equals(other$groupInfo)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$voucherRecordInfo = this.getVoucherRecordInfo();
        final Object other$voucherRecordInfo = other.getVoucherRecordInfo();
        if (this$voucherRecordInfo == null ? other$voucherRecordInfo != null : !this$voucherRecordInfo.equals(other$voucherRecordInfo)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$validDays = this.getValidDays();
        final Object other$validDays = other.getValidDays();
        if (this$validDays == null ? other$validDays != null : !this$validDays.equals(other$validDays)) return false;
        final Object this$companyPreRejectReason = this.getCompanyPreRejectReason();
        final Object other$companyPreRejectReason = other.getCompanyPreRejectReason();
        if (this$companyPreRejectReason == null ? other$companyPreRejectReason != null : !this$companyPreRejectReason.equals(other$companyPreRejectReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $companyMemberId = this.getCompanyMemberId();
        result = result * PRIME + ($companyMemberId == null ? 43 : $companyMemberId.hashCode());
        final Object $companyDelegateSignUp = this.getCompanyDelegateSignUp();
        result = result * PRIME + ($companyDelegateSignUp == null ? 43 : $companyDelegateSignUp.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $drawNo = this.getDrawNo();
        result = result * PRIME + ($drawNo == null ? 43 : $drawNo.hashCode());
        final Object $passed = this.getPassed();
        result = result * PRIME + ($passed == null ? 43 : $passed.hashCode());
        final Object $checkAdmin = this.getCheckAdmin();
        result = result * PRIME + ($checkAdmin == null ? 43 : $checkAdmin.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $isLive = this.getIsLive();
        result = result * PRIME + ($isLive == null ? 43 : $isLive.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $delegateCompany = this.getDelegateCompany();
        result = result * PRIME + ($delegateCompany == null ? 43 : $delegateCompany.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $hasCheckRecord = this.getHasCheckRecord();
        result = result * PRIME + ($hasCheckRecord == null ? 43 : $hasCheckRecord.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $discount = this.getDiscount();
        result = result * PRIME + ($discount == null ? 43 : $discount.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $signUpAuditUserId = this.getSignUpAuditUserId();
        result = result * PRIME + ($signUpAuditUserId == null ? 43 : $signUpAuditUserId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $isCompanyPre = this.getIsCompanyPre();
        result = result * PRIME + ($isCompanyPre == null ? 43 : $isCompanyPre.hashCode());
        final Object $directCompanyRegister = this.getDirectCompanyRegister();
        result = result * PRIME + ($directCompanyRegister == null ? 43 : $directCompanyRegister.hashCode());
        final Object $companyPreId = this.getCompanyPreId();
        result = result * PRIME + ($companyPreId == null ? 43 : $companyPreId.hashCode());
        final Object $companyPreStatus = this.getCompanyPreStatus();
        result = result * PRIME + ($companyPreStatus == null ? 43 : $companyPreStatus.hashCode());
        final Object $scanCode = this.getScanCode();
        result = result * PRIME + ($scanCode == null ? 43 : $scanCode.hashCode());
        final Object $reminder = this.getReminder();
        result = result * PRIME + ($reminder == null ? 43 : $reminder.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $scanCodeUrl = this.getScanCodeUrl();
        result = result * PRIME + ($scanCodeUrl == null ? 43 : $scanCodeUrl.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $checkOutTime = this.getCheckOutTime();
        result = result * PRIME + ($checkOutTime == null ? 43 : $checkOutTime.hashCode());
        final Object $nameCardPrintTime = this.getNameCardPrintTime();
        result = result * PRIME + ($nameCardPrintTime == null ? 43 : $nameCardPrintTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $adminNote = this.getAdminNote();
        result = result * PRIME + ($adminNote == null ? 43 : $adminNote.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $delegateCompanyName = this.getDelegateCompanyName();
        result = result * PRIME + ($delegateCompanyName == null ? 43 : $delegateCompanyName.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        final Object $packageClassHours = this.getPackageClassHours();
        result = result * PRIME + ($packageClassHours == null ? 43 : $packageClassHours.hashCode());
        final Object $packageStudyCredit = this.getPackageStudyCredit();
        result = result * PRIME + ($packageStudyCredit == null ? 43 : $packageStudyCredit.hashCode());
        final Object $packageCourses = this.getPackageCourses();
        result = result * PRIME + ($packageCourses == null ? 43 : $packageCourses.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $agendaIds = this.getAgendaIds();
        result = result * PRIME + ($agendaIds == null ? 43 : $agendaIds.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $firstLetter = this.getFirstLetter();
        result = result * PRIME + ($firstLetter == null ? 43 : $firstLetter.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $admissionNo = this.getAdmissionNo();
        result = result * PRIME + ($admissionNo == null ? 43 : $admissionNo.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $committer = this.getCommitter();
        result = result * PRIME + ($committer == null ? 43 : $committer.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $channelSource = this.getChannelSource();
        result = result * PRIME + ($channelSource == null ? 43 : $channelSource.hashCode());
        final Object $checkAdminName = this.getCheckAdminName();
        result = result * PRIME + ($checkAdminName == null ? 43 : $checkAdminName.hashCode());
        final Object $activityDuration = this.getActivityDuration();
        result = result * PRIME + ($activityDuration == null ? 43 : $activityDuration.hashCode());
        final Object $groupInfo = this.getGroupInfo();
        result = result * PRIME + ($groupInfo == null ? 43 : $groupInfo.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $voucherRecordInfo = this.getVoucherRecordInfo();
        result = result * PRIME + ($voucherRecordInfo == null ? 43 : $voucherRecordInfo.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $validDays = this.getValidDays();
        result = result * PRIME + ($validDays == null ? 43 : $validDays.hashCode());
        final Object $companyPreRejectReason = this.getCompanyPreRejectReason();
        result = result * PRIME + ($companyPreRejectReason == null ? 43 : $companyPreRejectReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpUser(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", tagId=" + this.getTagId() + ", requestId=" + this.getRequestId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", companyMemberId=" + this.getCompanyMemberId() + ", companyDelegateSignUp=" + this.getCompanyDelegateSignUp() + ", scanCode=" + this.getScanCode() + ", reminder=" + this.getReminder() + ", certLevel=" + this.getCertLevel() + ", scanCodeUrl=" + this.getScanCodeUrl() + ", registrationTime=" + this.getRegistrationTime() + ", registrationStatus=" + this.getRegistrationStatus() + ", drawNo=" + this.getDrawNo() + ", passed=" + this.getPassed() + ", checkTime=" + this.getCheckTime() + ", checkAdmin=" + this.getCheckAdmin() + ", checkOutTime=" + this.getCheckOutTime() + ", nameCardPrintTime=" + this.getNameCardPrintTime() + ", expireTime=" + this.getExpireTime() + ", checkStatus=" + this.getCheckStatus() + ", sortOrder=" + this.getSortOrder() + ", adminNote=" + this.getAdminNote() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", cost=" + this.getCost() + ", mcId=" + this.getMcId() + ", registrationId=" + this.getRegistrationId() + ", groupId=" + this.getGroupId() + ", signPic=" + this.getSignPic() + ", isLive=" + this.getIsLive() + ", gender=" + this.getGender() + ", tagName=" + this.getTagName() + ", userType=" + this.getUserType() + ", memberType=" + this.getMemberType() + ", delegateCompanyName=" + this.getDelegateCompanyName() + ", activityTitle=" + this.getActivityTitle() + ", auditStatus=" + this.getAuditStatus() + ", feeNames=" + this.getFeeNames() + ", packageClassHours=" + this.getPackageClassHours() + ", packageStudyCredit=" + this.getPackageStudyCredit() + ", packageCourses=" + this.getPackageCourses() + ", memberName=" + this.getMemberName() + ", multiFees=" + this.getMultiFees() + ", delegateCompany=" + this.getDelegateCompany() + ", activityId=" + this.getActivityId() + ", formAnswers=" + this.getFormAnswers() + ", fieldAnswers=" + this.getFieldAnswers() + ", agendaIds=" + this.getAgendaIds() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", firstLetter=" + this.getFirstLetter() + ", idCard=" + this.getIdCard() + ", admissionNo=" + this.getAdmissionNo() + ", jobName=" + this.getJobName() + ", companyJob=" + this.getCompanyJob() + ", committer=" + this.getCommitter() + ", isMember=" + this.getIsMember() + ", hasCheckRecord=" + this.getHasCheckRecord() + ", ownAvatar=" + this.getOwnAvatar() + ", subjectId=" + this.getSubjectId() + ", tagIds=" + this.getTagIds() + ", channelSource=" + this.getChannelSource() + ", checkAdminName=" + this.getCheckAdminName() + ", discount=" + this.getDiscount() + ", payStatus=" + this.getPayStatus() + ", payType=" + this.getPayType() + ", activityDuration=" + this.getActivityDuration() + ", groupInfo=" + this.getGroupInfo() + ", proofUrl=" + this.getProofUrl() + ", voucherId=" + this.getVoucherId() + ", voucherRecordInfo=" + this.getVoucherRecordInfo() + ", adminId=" + this.getAdminId() + ", adminName=" + this.getAdminName() + ", signUpAuditUserId=" + this.getSignUpAuditUserId() + ", auditUserName=" + this.getAuditUserName() + ", score=" + this.getScore() + ", classHours=" + this.getClassHours() + ", validDays=" + this.getValidDays() + ", branchId=" + this.getBranchId() + ", isCompanyPre=" + this.getIsCompanyPre() + ", directCompanyRegister=" + this.getDirectCompanyRegister() + ", companyPreId=" + this.getCompanyPreId() + ", companyPreStatus=" + this.getCompanyPreStatus() + ", companyPreRejectReason=" + this.getCompanyPreRejectReason() + ")";
    }
}
