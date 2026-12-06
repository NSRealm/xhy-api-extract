package com.shy.common.bo;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.TransparencyEnum;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2025年04月09日 16:05:00
 */
public class ButtonStatusBo {
   private Long id;
   /**
    * 商会id
    */
   private Integer shId;
   private Long suId;
   private Long tagId;
   private Long requestId;
   /**
    * 人员id
    */
   private Long userId;
   /**
    * 会员id
    */
   private Long memberId;
   /**
    * 报名单位
    */
   private Long companyId;
   private String scanCode;
   private String reminder;
   private String certLevel;
   private String scanCodeUrl;
   /**
    * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5 待审核（现场支付） 6 已报名（现场支付）
    */
   private Integer registrationStatus;
   /**
    * 抽签号/考号
    */
   private Integer drawNo;
   /**
    * 考试是否通过 -1未通过 0待批改  1 已通过
    */
   private Integer passed;
   /**
    * 签到时间
    */
   private Date checkTime;
   /**
    * 签到管理员
    */
   private Long checkAdmin;
   /**
    * 签退时间
    */
   private Date checkOutTime;
   /**
    * 到期时间
    */
   private Date expireTime;
   /**
    * 签到状态1-已签到0-未签到 2已签退
    */
   private Integer checkStatus;
   /**
    * 自定义排序号
    */
   private Integer sortOrder;
   /**
    * 备注
    */
   private String adminNote;
   /**
    * 是否软删除1表示删除
    */
   private Integer deleted;
   private Date createTime;
   private Date updateTime;
   /**
    * 参加活动需要的缴纳费用
    */
   private BigDecimal cost;
   /**
    * 参与报名颁发的证书id
    */
   private Long mcId;
   /**
    * 0-秘书处代报名的，-1 自报名的， 大于0为会员代报名的id  -2赠票报名
    */
   private Long registrationId;
   /**
    */
   private Long groupId;
   /**
    * 手签图片
    */
   private String signPic;
   /**
    * 活动开始时间
    */
   private Date activityStartTime;
   /**
    * 活动结束时间
    */
   private Date activityEndTime;
   /**
    * 报名开始时间
    */
   private Date startTime;
   /**
    * 报名结束时间
    */
   private Date endTime;
   /**
    * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
    */
   private Integer activityType;
   /**
    * 0-不用报名，1-需要报名
    */
   private Integer needRegistration;
   /**
    * 0-不用签到，1-需要签到 2 - 跳转
    */
   private Integer needSign;
   private Boolean checkCode;
   /**
    * 报名人数限制
    */
   private Integer registrationLimit;
   /**
    * 审核后缴费
    */
   private Boolean payAfterAudit;
   /**
    * 活动底部按钮显示名
    */
   private String buttonName;
   /**
    * 当前是否活动进行中
    */
   private Boolean goingOn;
   /**
    * 当前是否活动已结束
    */
   private Boolean end;
   /**
    * 当前是否可报名
    */
   private Boolean canRegistration;
   /**
    * 当前是否可签到
    */
   private Boolean canCheck;
   /**
    * 当前是否可支付
    */
   private Boolean canPay;
   /**
    * 是否显示底部按钮
    */
   private Boolean hasButton;
   /**
    * 是否报名已满
    */
   private Boolean registerFull;
   /**
    * 跳转到 -- 1 我的报名 2 通行证 3 h5
    */
   private Integer whereToGo;
   private String buttonColor;
   private String Transparency;
   /**
    * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
    */
   private Integer payType;
   /**
    * 订单支付状态  -4驳回重填 -3未到账  -2微信支付取消  -1 已退款 0 对公待审核 1支付成功
    */
   private Integer payStatus;
   /**
    * 是否开启单位报名
    */
   private Boolean canCompanyRegister;
   /**
    * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
    */
   private Boolean companyAuditRequired;
   /**
    * 单位管理员独立入口：活动开启单位报名时恒为 true，与主按钮本人状态分离
    */
   private Boolean canCompanyPreAdmin;
   /**
    * 单位预报名 request_pre.id
    */
   private Long companyPreId;
   /**
    * 单位预报名状态 0待审 1拒绝
    */
   private Integer companyPreStatus;
   /**
    * 单位拒绝原因
    */
   private String companyPreRejectReason;
   /**
    * formal / companyPre
    */
   private String recordType;

   public void dealButtonNameByDate(String themeColor) {
      this.buttonColor = themeColor;
      this.Transparency = TransparencyEnum.TRANSPARENCY_60.getHexValue();
      this.hasButton = true;
      this.end = false;
      this.setWhereToGo(0);
      Date now = new Date();
      this.canRegistration = false;
      this.goingOn = false;
      //无需报名 没有报名时间
      if (this.needRegistration == 0) {
         //活动未开始
         if (activityStartTime.after(now)) {
            this.setButtonName(ButtonName.PREPARE.name);
         }
         //活动进行中
         if (activityStartTime.before(now) && activityEndTime.after(now)) {
            this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
            this.setButtonName(ButtonName.ACT_ING.name);
         }
         //活动已结束
         if (activityEndTime.before(now)) {
            this.buttonColor = ButtonColor.GREY.name;
            this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
            this.setButtonName(ButtonName.END.name);
         }
         return;
      }
      //扫签到码，并且活动没结束
      if (checkCode && (activityEndTime == null || activityEndTime.after(now))) {
         this.setButtonName(ButtonName.CHECK.name);
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
         this.setCanRegistration(true);
         return;
      }
      if (startTime == null || endTime == null) {
         throw new ValidateException("未设置报名时间！");
      }
      //考级活动如果没有活动时间，活动时间为报名时间
      if (activityType == 2 && activityStartTime == null) {
         activityStartTime = startTime;
         activityEndTime = endTime;
      }
      //报名未开始
      if (startTime.after(now)) {
         this.setButtonName(ButtonName.NOT_BEGIN.name);
      }
      //报名中
      if (startTime.before(now) && endTime.after(now)) {
         this.canRegistration = true;
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
         this.setButtonName(ButtonName.TO_REG.name);
      }
      //报名已结束
      if (endTime.before(now)) {
         //活动未开始 或者 活动时间待定
         if (activityStartTime == null || activityStartTime.after(now)) {
            this.setButtonName(ButtonName.REG_END_WAIT_START.name);
         }
      }
      //活动进行中
      if (activityStartTime != null && activityStartTime.before(now) && activityEndTime.after(now)) {
         this.setButtonName(ButtonName.ACT_ING.name);
         this.goingOn = true;
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
      }
      //活动结束
      if ((activityEndTime != null && activityEndTime.before(now))) {
         this.setButtonName(ButtonName.END.name);
         this.end = true;
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
         this.buttonColor = ButtonColor.GREY.name;
      }
   }

   /**
    * 根据报名状态处理按钮逻辑
    */
   public void dealButtonNameByRegistrationStatus(String s) {
      this.setCanCheck(false);
      this.setWhereToGo(1);
      this.setCanRegistration(false);
      //已签到
      if (Integer.valueOf(1).equals(this.checkStatus)) {
         this.setButtonName(activityType == 3 ? ButtonName.DRAW_ALREADY.name : activityType == 2 || activityType == 5 ? ButtonName.EXAM.name : ButtonName.CHECK_ALREADY.name);
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
         this.setWhereToGo(activityType == 2 || activityType == 5 ? 3 : 2);
         return;
      }
      //已签退
      if (Integer.valueOf(2).equals(this.checkStatus)) {
         this.setButtonName(ButtonName.CHECKOUT_ALREADY.name);
         return;
      }
      //活动进行中并且已报名，可以进行下一次操作（签到、考级、抽签）
      if (this.registrationStatus == 1 && this.goingOn && needSign > 0 && activityType != 1) {
         this.setButtonName(ButtonName.getCheckName(activityType, needSign));
         this.setWhereToGo(activityType == 2 || activityType == 5 ? 3 : 0);
         //现场、抽签、赛事活动此时需要签到，考级活动是跳转，无需签到，棋类赛事如果配置的跳转也不需要跳转
         this.setCanCheck(Arrays.asList(1, 3, 4, 6).contains(activityType) || (activityType == 5 && needSign == 1));
         return;
      }
      //根据报名状态显示按钮名称
      //已报名
      if (this.registrationStatus == 1) {
         this.setButtonName(ButtonName.REG_ALREADY.name);
         this.Transparency = TransparencyEnum.TRANSPARENCY_100.getHexValue();
      }
      //待审核或者对公待审核
      if (this.registrationStatus == -1 || this.getRegistrationStatus() == 4) {
         this.setButtonName(ButtonName.AUDIT.name);
         //对公转账驳回
         if (payType != null && payStatus != null && payType == 3 && payStatus == -4) {
            this.setButtonName(ButtonName.PAY_REJECT.name);
            this.setWhereToGo(1);
         }
      }
      //报名被拒绝
      if (this.getRegistrationStatus() == -2) {
         this.setButtonName(ButtonName.FAIL.name);
      }
      //报名待支付
      if (this.getRegistrationStatus() == 3) {
         this.setButtonName(this.getPayAfterAudit() ? ButtonName.AUDIT_PAY.name : ButtonName.PAY.name);
         this.setWhereToGo(registrationId <= 0 ? 1 : 0);
      }
      //报名待支付
      if (this.getRegistrationStatus() == 5) {
         this.setButtonName(ButtonName.AUDIT_LIVE.name);
      }
      //报名待支付
      if (this.getRegistrationStatus() == 6) {
         this.setButtonName(ButtonName.LIVE_PAY.name);
      }
      // 单位预报名待审（由 recordType + request_pre 区分，不复用 registrationStatus 专用值）
      if ("companyPre".equals(this.recordType) && this.companyPreStatus != null && this.companyPreStatus == 0) {
         this.setButtonName(ButtonName.COMPANY_PRE_PENDING.name);
         this.setCanRegistration(false);
         this.setWhereToGo(1);
      }
   }


   public enum ButtonName {
      NOT_BEGIN("报名未开始"), TO_REG("立即报名"), PREPARE("活动准备中"), REG_END_WAIT_START("报名已截止，待活动开始"), ACT_ING("活动进行中"), END("活动已结束"), AUDIT("待审核"), FAIL("报名失败"), PAY("待支付"), AUDIT_PAY("已报名（待支付）"), LIVE_PAY("已报名（现场支付）"), AUDIT_LIVE("待审核（现场支付）"), REG_ALREADY("已报名"), REG_FULL("报名已满"), CHECK("立即签到"), CHECK_ALREADY("已签到"), DRAW_ALREADY("已抽签"), CHECKOUT_ALREADY("已签退"), DRAW("立即抽签"), PLAY("立即参赛"), EXAM("立即考试"), PAY_REJECT("对公转账驳回"), COMPANY_PRE_PENDING("预报名待单位审核");
      private final String name;

      ButtonName(String name) {
         this.name = name;
      }

      public static String getCheckName(Integer activityType, Integer needSign) {
         if (activityType == 1 || activityType == 6) {
            return CHECK.name;
         }
         if (activityType == 2) {
            return EXAM.name;
         }
         if (activityType == 3) {
            return DRAW.name;
         }
         return needSign == 2 ? CHECK.name : PLAY.name;
      }

      public String getName() {
         return this.name;
      }
   }


   public enum ButtonColor {
      ORANGE("#E4732C"), GREY("#9F9999"), GREEN("#4EAD61");
      private final String name;

      ButtonColor(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }
   }

   public String getButtonColor() {
      return buttonColor + Transparency;
   }

   public ButtonStatusBo() {
   }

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
    * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5 待审核（现场支付） 6 已报名（现场支付）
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
    * 参加活动需要的缴纳费用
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
    * 报名开始时间
    */
   public Date getStartTime() {
      return this.startTime;
   }

   /**
    * 报名结束时间
    */
   public Date getEndTime() {
      return this.endTime;
   }

   /**
    * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
    */
   public Integer getActivityType() {
      return this.activityType;
   }

   /**
    * 0-不用报名，1-需要报名
    */
   public Integer getNeedRegistration() {
      return this.needRegistration;
   }

   /**
    * 0-不用签到，1-需要签到 2 - 跳转
    */
   public Integer getNeedSign() {
      return this.needSign;
   }

   public Boolean getCheckCode() {
      return this.checkCode;
   }

   /**
    * 报名人数限制
    */
   public Integer getRegistrationLimit() {
      return this.registrationLimit;
   }

   /**
    * 审核后缴费
    */
   public Boolean getPayAfterAudit() {
      return this.payAfterAudit;
   }

   /**
    * 活动底部按钮显示名
    */
   public String getButtonName() {
      return this.buttonName;
   }

   /**
    * 当前是否活动进行中
    */
   public Boolean getGoingOn() {
      return this.goingOn;
   }

   /**
    * 当前是否活动已结束
    */
   public Boolean getEnd() {
      return this.end;
   }

   /**
    * 当前是否可报名
    */
   public Boolean getCanRegistration() {
      return this.canRegistration;
   }

   /**
    * 当前是否可签到
    */
   public Boolean getCanCheck() {
      return this.canCheck;
   }

   /**
    * 当前是否可支付
    */
   public Boolean getCanPay() {
      return this.canPay;
   }

   /**
    * 是否显示底部按钮
    */
   public Boolean getHasButton() {
      return this.hasButton;
   }

   /**
    * 是否报名已满
    */
   public Boolean getRegisterFull() {
      return this.registerFull;
   }

   /**
    * 跳转到 -- 1 我的报名 2 通行证 3 h5
    */
   public Integer getWhereToGo() {
      return this.whereToGo;
   }

   public String getTransparency() {
      return this.Transparency;
   }

   /**
    * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
    */
   public Integer getPayType() {
      return this.payType;
   }

   /**
    * 订单支付状态  -4驳回重填 -3未到账  -2微信支付取消  -1 已退款 0 对公待审核 1支付成功
    */
   public Integer getPayStatus() {
      return this.payStatus;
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
    * 单位管理员独立入口：活动开启单位报名时恒为 true，与主按钮本人状态分离
    */
   public Boolean getCanCompanyPreAdmin() {
      return this.canCompanyPreAdmin;
   }

   /**
    * 单位预报名 request_pre.id
    */
   public Long getCompanyPreId() {
      return this.companyPreId;
   }

   /**
    * 单位预报名状态 0待审 1拒绝
    */
   public Integer getCompanyPreStatus() {
      return this.companyPreStatus;
   }

   /**
    * 单位拒绝原因
    */
   public String getCompanyPreRejectReason() {
      return this.companyPreRejectReason;
   }

   /**
    * formal / companyPre
    */
   public String getRecordType() {
      return this.recordType;
   }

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
    * 报名状态 -2 拒绝 -1待审核 0取消 1报名成功  3 待支付 4 对公待复核 5 待审核（现场支付） 6 已报名（现场支付）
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
    * 参加活动需要的缴纳费用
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
    * 报名开始时间
    */
   public void setStartTime(final Date startTime) {
      this.startTime = startTime;
   }

   /**
    * 报名结束时间
    */
   public void setEndTime(final Date endTime) {
      this.endTime = endTime;
   }

   /**
    * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动 5-棋类赛事
    */
   public void setActivityType(final Integer activityType) {
      this.activityType = activityType;
   }

   /**
    * 0-不用报名，1-需要报名
    */
   public void setNeedRegistration(final Integer needRegistration) {
      this.needRegistration = needRegistration;
   }

   /**
    * 0-不用签到，1-需要签到 2 - 跳转
    */
   public void setNeedSign(final Integer needSign) {
      this.needSign = needSign;
   }

   public void setCheckCode(final Boolean checkCode) {
      this.checkCode = checkCode;
   }

   /**
    * 报名人数限制
    */
   public void setRegistrationLimit(final Integer registrationLimit) {
      this.registrationLimit = registrationLimit;
   }

   /**
    * 审核后缴费
    */
   public void setPayAfterAudit(final Boolean payAfterAudit) {
      this.payAfterAudit = payAfterAudit;
   }

   /**
    * 活动底部按钮显示名
    */
   public void setButtonName(final String buttonName) {
      this.buttonName = buttonName;
   }

   /**
    * 当前是否活动进行中
    */
   public void setGoingOn(final Boolean goingOn) {
      this.goingOn = goingOn;
   }

   /**
    * 当前是否活动已结束
    */
   public void setEnd(final Boolean end) {
      this.end = end;
   }

   /**
    * 当前是否可报名
    */
   public void setCanRegistration(final Boolean canRegistration) {
      this.canRegistration = canRegistration;
   }

   /**
    * 当前是否可签到
    */
   public void setCanCheck(final Boolean canCheck) {
      this.canCheck = canCheck;
   }

   /**
    * 当前是否可支付
    */
   public void setCanPay(final Boolean canPay) {
      this.canPay = canPay;
   }

   /**
    * 是否显示底部按钮
    */
   public void setHasButton(final Boolean hasButton) {
      this.hasButton = hasButton;
   }

   /**
    * 是否报名已满
    */
   public void setRegisterFull(final Boolean registerFull) {
      this.registerFull = registerFull;
   }

   /**
    * 跳转到 -- 1 我的报名 2 通行证 3 h5
    */
   public void setWhereToGo(final Integer whereToGo) {
      this.whereToGo = whereToGo;
   }

   public void setButtonColor(final String buttonColor) {
      this.buttonColor = buttonColor;
   }

   public void setTransparency(final String Transparency) {
      this.Transparency = Transparency;
   }

   /**
    * 支付类型 1-小程序支付，2-支付宝转账，3-对公转账，4-其他  5-微信转账
    */
   public void setPayType(final Integer payType) {
      this.payType = payType;
   }

   /**
    * 订单支付状态  -4驳回重填 -3未到账  -2微信支付取消  -1 已退款 0 对公待审核 1支付成功
    */
   public void setPayStatus(final Integer payStatus) {
      this.payStatus = payStatus;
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
    * 单位管理员独立入口：活动开启单位报名时恒为 true，与主按钮本人状态分离
    */
   public void setCanCompanyPreAdmin(final Boolean canCompanyPreAdmin) {
      this.canCompanyPreAdmin = canCompanyPreAdmin;
   }

   /**
    * 单位预报名 request_pre.id
    */
   public void setCompanyPreId(final Long companyPreId) {
      this.companyPreId = companyPreId;
   }

   /**
    * 单位预报名状态 0待审 1拒绝
    */
   public void setCompanyPreStatus(final Integer companyPreStatus) {
      this.companyPreStatus = companyPreStatus;
   }

   /**
    * 单位拒绝原因
    */
   public void setCompanyPreRejectReason(final String companyPreRejectReason) {
      this.companyPreRejectReason = companyPreRejectReason;
   }

   /**
    * formal / companyPre
    */
   public void setRecordType(final String recordType) {
      this.recordType = recordType;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) return true;
      if (!(o instanceof ButtonStatusBo)) return false;
      final ButtonStatusBo other = (ButtonStatusBo) o;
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
      final Object this$activityType = this.getActivityType();
      final Object other$activityType = other.getActivityType();
      if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
      final Object this$needRegistration = this.getNeedRegistration();
      final Object other$needRegistration = other.getNeedRegistration();
      if (this$needRegistration == null ? other$needRegistration != null : !this$needRegistration.equals(other$needRegistration)) return false;
      final Object this$needSign = this.getNeedSign();
      final Object other$needSign = other.getNeedSign();
      if (this$needSign == null ? other$needSign != null : !this$needSign.equals(other$needSign)) return false;
      final Object this$checkCode = this.getCheckCode();
      final Object other$checkCode = other.getCheckCode();
      if (this$checkCode == null ? other$checkCode != null : !this$checkCode.equals(other$checkCode)) return false;
      final Object this$registrationLimit = this.getRegistrationLimit();
      final Object other$registrationLimit = other.getRegistrationLimit();
      if (this$registrationLimit == null ? other$registrationLimit != null : !this$registrationLimit.equals(other$registrationLimit)) return false;
      final Object this$payAfterAudit = this.getPayAfterAudit();
      final Object other$payAfterAudit = other.getPayAfterAudit();
      if (this$payAfterAudit == null ? other$payAfterAudit != null : !this$payAfterAudit.equals(other$payAfterAudit)) return false;
      final Object this$goingOn = this.getGoingOn();
      final Object other$goingOn = other.getGoingOn();
      if (this$goingOn == null ? other$goingOn != null : !this$goingOn.equals(other$goingOn)) return false;
      final Object this$end = this.getEnd();
      final Object other$end = other.getEnd();
      if (this$end == null ? other$end != null : !this$end.equals(other$end)) return false;
      final Object this$canRegistration = this.getCanRegistration();
      final Object other$canRegistration = other.getCanRegistration();
      if (this$canRegistration == null ? other$canRegistration != null : !this$canRegistration.equals(other$canRegistration)) return false;
      final Object this$canCheck = this.getCanCheck();
      final Object other$canCheck = other.getCanCheck();
      if (this$canCheck == null ? other$canCheck != null : !this$canCheck.equals(other$canCheck)) return false;
      final Object this$canPay = this.getCanPay();
      final Object other$canPay = other.getCanPay();
      if (this$canPay == null ? other$canPay != null : !this$canPay.equals(other$canPay)) return false;
      final Object this$hasButton = this.getHasButton();
      final Object other$hasButton = other.getHasButton();
      if (this$hasButton == null ? other$hasButton != null : !this$hasButton.equals(other$hasButton)) return false;
      final Object this$registerFull = this.getRegisterFull();
      final Object other$registerFull = other.getRegisterFull();
      if (this$registerFull == null ? other$registerFull != null : !this$registerFull.equals(other$registerFull)) return false;
      final Object this$whereToGo = this.getWhereToGo();
      final Object other$whereToGo = other.getWhereToGo();
      if (this$whereToGo == null ? other$whereToGo != null : !this$whereToGo.equals(other$whereToGo)) return false;
      final Object this$payType = this.getPayType();
      final Object other$payType = other.getPayType();
      if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
      final Object this$payStatus = this.getPayStatus();
      final Object other$payStatus = other.getPayStatus();
      if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
      final Object this$canCompanyRegister = this.getCanCompanyRegister();
      final Object other$canCompanyRegister = other.getCanCompanyRegister();
      if (this$canCompanyRegister == null ? other$canCompanyRegister != null : !this$canCompanyRegister.equals(other$canCompanyRegister)) return false;
      final Object this$companyAuditRequired = this.getCompanyAuditRequired();
      final Object other$companyAuditRequired = other.getCompanyAuditRequired();
      if (this$companyAuditRequired == null ? other$companyAuditRequired != null : !this$companyAuditRequired.equals(other$companyAuditRequired)) return false;
      final Object this$canCompanyPreAdmin = this.getCanCompanyPreAdmin();
      final Object other$canCompanyPreAdmin = other.getCanCompanyPreAdmin();
      if (this$canCompanyPreAdmin == null ? other$canCompanyPreAdmin != null : !this$canCompanyPreAdmin.equals(other$canCompanyPreAdmin)) return false;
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
      final Object this$checkTime = this.getCheckTime();
      final Object other$checkTime = other.getCheckTime();
      if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
      final Object this$checkOutTime = this.getCheckOutTime();
      final Object other$checkOutTime = other.getCheckOutTime();
      if (this$checkOutTime == null ? other$checkOutTime != null : !this$checkOutTime.equals(other$checkOutTime)) return false;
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
      final Object this$activityStartTime = this.getActivityStartTime();
      final Object other$activityStartTime = other.getActivityStartTime();
      if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
      final Object this$activityEndTime = this.getActivityEndTime();
      final Object other$activityEndTime = other.getActivityEndTime();
      if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
      final Object this$startTime = this.getStartTime();
      final Object other$startTime = other.getStartTime();
      if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
      final Object this$endTime = this.getEndTime();
      final Object other$endTime = other.getEndTime();
      if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
      final Object this$buttonName = this.getButtonName();
      final Object other$buttonName = other.getButtonName();
      if (this$buttonName == null ? other$buttonName != null : !this$buttonName.equals(other$buttonName)) return false;
      final Object this$buttonColor = this.getButtonColor();
      final Object other$buttonColor = other.getButtonColor();
      if (this$buttonColor == null ? other$buttonColor != null : !this$buttonColor.equals(other$buttonColor)) return false;
      final Object this$Transparency = this.getTransparency();
      final Object other$Transparency = other.getTransparency();
      if (this$Transparency == null ? other$Transparency != null : !this$Transparency.equals(other$Transparency)) return false;
      final Object this$companyPreRejectReason = this.getCompanyPreRejectReason();
      final Object other$companyPreRejectReason = other.getCompanyPreRejectReason();
      if (this$companyPreRejectReason == null ? other$companyPreRejectReason != null : !this$companyPreRejectReason.equals(other$companyPreRejectReason)) return false;
      final Object this$recordType = this.getRecordType();
      final Object other$recordType = other.getRecordType();
      if (this$recordType == null ? other$recordType != null : !this$recordType.equals(other$recordType)) return false;
      return true;
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ButtonStatusBo;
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
      final Object $activityType = this.getActivityType();
      result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
      final Object $needRegistration = this.getNeedRegistration();
      result = result * PRIME + ($needRegistration == null ? 43 : $needRegistration.hashCode());
      final Object $needSign = this.getNeedSign();
      result = result * PRIME + ($needSign == null ? 43 : $needSign.hashCode());
      final Object $checkCode = this.getCheckCode();
      result = result * PRIME + ($checkCode == null ? 43 : $checkCode.hashCode());
      final Object $registrationLimit = this.getRegistrationLimit();
      result = result * PRIME + ($registrationLimit == null ? 43 : $registrationLimit.hashCode());
      final Object $payAfterAudit = this.getPayAfterAudit();
      result = result * PRIME + ($payAfterAudit == null ? 43 : $payAfterAudit.hashCode());
      final Object $goingOn = this.getGoingOn();
      result = result * PRIME + ($goingOn == null ? 43 : $goingOn.hashCode());
      final Object $end = this.getEnd();
      result = result * PRIME + ($end == null ? 43 : $end.hashCode());
      final Object $canRegistration = this.getCanRegistration();
      result = result * PRIME + ($canRegistration == null ? 43 : $canRegistration.hashCode());
      final Object $canCheck = this.getCanCheck();
      result = result * PRIME + ($canCheck == null ? 43 : $canCheck.hashCode());
      final Object $canPay = this.getCanPay();
      result = result * PRIME + ($canPay == null ? 43 : $canPay.hashCode());
      final Object $hasButton = this.getHasButton();
      result = result * PRIME + ($hasButton == null ? 43 : $hasButton.hashCode());
      final Object $registerFull = this.getRegisterFull();
      result = result * PRIME + ($registerFull == null ? 43 : $registerFull.hashCode());
      final Object $whereToGo = this.getWhereToGo();
      result = result * PRIME + ($whereToGo == null ? 43 : $whereToGo.hashCode());
      final Object $payType = this.getPayType();
      result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
      final Object $payStatus = this.getPayStatus();
      result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
      final Object $canCompanyRegister = this.getCanCompanyRegister();
      result = result * PRIME + ($canCompanyRegister == null ? 43 : $canCompanyRegister.hashCode());
      final Object $companyAuditRequired = this.getCompanyAuditRequired();
      result = result * PRIME + ($companyAuditRequired == null ? 43 : $companyAuditRequired.hashCode());
      final Object $canCompanyPreAdmin = this.getCanCompanyPreAdmin();
      result = result * PRIME + ($canCompanyPreAdmin == null ? 43 : $canCompanyPreAdmin.hashCode());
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
      final Object $checkTime = this.getCheckTime();
      result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
      final Object $checkOutTime = this.getCheckOutTime();
      result = result * PRIME + ($checkOutTime == null ? 43 : $checkOutTime.hashCode());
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
      final Object $activityStartTime = this.getActivityStartTime();
      result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
      final Object $activityEndTime = this.getActivityEndTime();
      result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
      final Object $startTime = this.getStartTime();
      result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
      final Object $endTime = this.getEndTime();
      result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
      final Object $buttonName = this.getButtonName();
      result = result * PRIME + ($buttonName == null ? 43 : $buttonName.hashCode());
      final Object $buttonColor = this.getButtonColor();
      result = result * PRIME + ($buttonColor == null ? 43 : $buttonColor.hashCode());
      final Object $Transparency = this.getTransparency();
      result = result * PRIME + ($Transparency == null ? 43 : $Transparency.hashCode());
      final Object $companyPreRejectReason = this.getCompanyPreRejectReason();
      result = result * PRIME + ($companyPreRejectReason == null ? 43 : $companyPreRejectReason.hashCode());
      final Object $recordType = this.getRecordType();
      result = result * PRIME + ($recordType == null ? 43 : $recordType.hashCode());
      return result;
   }

   @Override
   public String toString() {
      return "ButtonStatusBo(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", tagId=" + this.getTagId() + ", requestId=" + this.getRequestId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", scanCode=" + this.getScanCode() + ", reminder=" + this.getReminder() + ", certLevel=" + this.getCertLevel() + ", scanCodeUrl=" + this.getScanCodeUrl() + ", registrationStatus=" + this.getRegistrationStatus() + ", drawNo=" + this.getDrawNo() + ", passed=" + this.getPassed() + ", checkTime=" + this.getCheckTime() + ", checkAdmin=" + this.getCheckAdmin() + ", checkOutTime=" + this.getCheckOutTime() + ", expireTime=" + this.getExpireTime() + ", checkStatus=" + this.getCheckStatus() + ", sortOrder=" + this.getSortOrder() + ", adminNote=" + this.getAdminNote() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", cost=" + this.getCost() + ", mcId=" + this.getMcId() + ", registrationId=" + this.getRegistrationId() + ", groupId=" + this.getGroupId() + ", signPic=" + this.getSignPic() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", activityType=" + this.getActivityType() + ", needRegistration=" + this.getNeedRegistration() + ", needSign=" + this.getNeedSign() + ", checkCode=" + this.getCheckCode() + ", registrationLimit=" + this.getRegistrationLimit() + ", payAfterAudit=" + this.getPayAfterAudit() + ", buttonName=" + this.getButtonName() + ", goingOn=" + this.getGoingOn() + ", end=" + this.getEnd() + ", canRegistration=" + this.getCanRegistration() + ", canCheck=" + this.getCanCheck() + ", canPay=" + this.getCanPay() + ", hasButton=" + this.getHasButton() + ", registerFull=" + this.getRegisterFull() + ", whereToGo=" + this.getWhereToGo() + ", buttonColor=" + this.getButtonColor() + ", Transparency=" + this.getTransparency() + ", payType=" + this.getPayType() + ", payStatus=" + this.getPayStatus() + ", canCompanyRegister=" + this.getCanCompanyRegister() + ", companyAuditRequired=" + this.getCompanyAuditRequired() + ", canCompanyPreAdmin=" + this.getCanCompanyPreAdmin() + ", companyPreId=" + this.getCompanyPreId() + ", companyPreStatus=" + this.getCompanyPreStatus() + ", companyPreRejectReason=" + this.getCompanyPreRejectReason() + ", recordType=" + this.getRecordType() + ")";
   }
}
