package com.shy.db.entity;

import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.SpecialInfo;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.Date;
import java.util.List;

@Table(name = "xhy_ele_invoice_info")
public class XhyEleInvoiceInfo {
	@Id
	private Integer id;
	@Column(name = "sh_id")
	private Integer shId;
	@Column(name = "tenant_id")
	private String tenantId;
	@Column(name = "ei_username")
	private String eiUsername;
	@Column(name = "ei_password")
	private String eiPassword;
	/**
	 * 是否启用
	 */
	@Column(name = "open_on")
	private Byte openOn;
	/**
	 * 是否自动开票
	 */
	@Column(name = "auto_invoice")
	private Byte autoInvoice;
	@Column(name = "tax_no")
	private String taxNo;
	@Column(name = "tax_name")
	private String taxName;
	@Column(name = "access_token")
	private String accessToken;
	@Column(name = "refresh_token")
	private String refreshToken;
	/**
	 * 第三方类型 1 票税通 2航天诺诺
	 */
	@Column(name = "third_type")
	private Integer thirdType;
	@Column(name = "expire_in")
	private Date expireIn;
	@Column(name = "create_time")
	private Date createTime;
	@Column(name = "update_time")
	private Date updateTime;
	@Column(name = "deleted")
	private Integer deleted;
	/**
	 * 办税员信息
	 */
	@Column(name = "clerk")
	@ColumnType(typeHandler = ListTypeHandler.class)
	@JavaType(AppIdVo.class)
	private List<AppIdVo> clerk;
	/**
	 * 开票配置
	 */
	@Column(name = "special_info")
	@ColumnType(typeHandler = EntityTypeHandler.class)
	private SpecialInfo specialInfo;
	@Transient
	private String redirectUrl;

	public String appId() {
		if (getSpecialInfo() != null) {
			AppIdVo clerk = getSpecialInfo().clerk(getClerk());
			if (clerk != null) {
				return clerk.getJAppId();
			}
		}
		return null;
	}

	public XhyEleInvoiceInfo() {
	}

	public Integer getId() {
		return this.id;
	}

	public Integer getShId() {
		return this.shId;
	}

	public String getTenantId() {
		return this.tenantId;
	}

	public String getEiUsername() {
		return this.eiUsername;
	}

	public String getEiPassword() {
		return this.eiPassword;
	}

	/**
	 * 是否启用
	 */
	public Byte getOpenOn() {
		return this.openOn;
	}

	/**
	 * 是否自动开票
	 */
	public Byte getAutoInvoice() {
		return this.autoInvoice;
	}

	public String getTaxNo() {
		return this.taxNo;
	}

	public String getTaxName() {
		return this.taxName;
	}

	public String getAccessToken() {
		return this.accessToken;
	}

	public String getRefreshToken() {
		return this.refreshToken;
	}

	/**
	 * 第三方类型 1 票税通 2航天诺诺
	 */
	public Integer getThirdType() {
		return this.thirdType;
	}

	public Date getExpireIn() {
		return this.expireIn;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public Date getUpdateTime() {
		return this.updateTime;
	}

	public Integer getDeleted() {
		return this.deleted;
	}

	/**
	 * 办税员信息
	 */
	public List<AppIdVo> getClerk() {
		return this.clerk;
	}

	/**
	 * 开票配置
	 */
	public SpecialInfo getSpecialInfo() {
		return this.specialInfo;
	}

	public String getRedirectUrl() {
		return this.redirectUrl;
	}

	public void setId(final Integer id) {
		this.id = id;
	}

	public void setShId(final Integer shId) {
		this.shId = shId;
	}

	public void setTenantId(final String tenantId) {
		this.tenantId = tenantId;
	}

	public void setEiUsername(final String eiUsername) {
		this.eiUsername = eiUsername;
	}

	public void setEiPassword(final String eiPassword) {
		this.eiPassword = eiPassword;
	}

	/**
	 * 是否启用
	 */
	public void setOpenOn(final Byte openOn) {
		this.openOn = openOn;
	}

	/**
	 * 是否自动开票
	 */
	public void setAutoInvoice(final Byte autoInvoice) {
		this.autoInvoice = autoInvoice;
	}

	public void setTaxNo(final String taxNo) {
		this.taxNo = taxNo;
	}

	public void setTaxName(final String taxName) {
		this.taxName = taxName;
	}

	public void setAccessToken(final String accessToken) {
		this.accessToken = accessToken;
	}

	public void setRefreshToken(final String refreshToken) {
		this.refreshToken = refreshToken;
	}

	/**
	 * 第三方类型 1 票税通 2航天诺诺
	 */
	public void setThirdType(final Integer thirdType) {
		this.thirdType = thirdType;
	}

	public void setExpireIn(final Date expireIn) {
		this.expireIn = expireIn;
	}

	public void setCreateTime(final Date createTime) {
		this.createTime = createTime;
	}

	public void setUpdateTime(final Date updateTime) {
		this.updateTime = updateTime;
	}

	public void setDeleted(final Integer deleted) {
		this.deleted = deleted;
	}

	/**
	 * 办税员信息
	 */
	public void setClerk(final List<AppIdVo> clerk) {
		this.clerk = clerk;
	}

	/**
	 * 开票配置
	 */
	public void setSpecialInfo(final SpecialInfo specialInfo) {
		this.specialInfo = specialInfo;
	}

	public void setRedirectUrl(final String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyEleInvoiceInfo)) return false;
		final XhyEleInvoiceInfo other = (XhyEleInvoiceInfo) o;
		if (!other.canEqual((Object) this)) return false;
		final Object this$id = this.getId();
		final Object other$id = other.getId();
		if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
		final Object this$shId = this.getShId();
		final Object other$shId = other.getShId();
		if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
		final Object this$openOn = this.getOpenOn();
		final Object other$openOn = other.getOpenOn();
		if (this$openOn == null ? other$openOn != null : !this$openOn.equals(other$openOn)) return false;
		final Object this$autoInvoice = this.getAutoInvoice();
		final Object other$autoInvoice = other.getAutoInvoice();
		if (this$autoInvoice == null ? other$autoInvoice != null : !this$autoInvoice.equals(other$autoInvoice)) return false;
		final Object this$thirdType = this.getThirdType();
		final Object other$thirdType = other.getThirdType();
		if (this$thirdType == null ? other$thirdType != null : !this$thirdType.equals(other$thirdType)) return false;
		final Object this$deleted = this.getDeleted();
		final Object other$deleted = other.getDeleted();
		if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
		final Object this$tenantId = this.getTenantId();
		final Object other$tenantId = other.getTenantId();
		if (this$tenantId == null ? other$tenantId != null : !this$tenantId.equals(other$tenantId)) return false;
		final Object this$eiUsername = this.getEiUsername();
		final Object other$eiUsername = other.getEiUsername();
		if (this$eiUsername == null ? other$eiUsername != null : !this$eiUsername.equals(other$eiUsername)) return false;
		final Object this$eiPassword = this.getEiPassword();
		final Object other$eiPassword = other.getEiPassword();
		if (this$eiPassword == null ? other$eiPassword != null : !this$eiPassword.equals(other$eiPassword)) return false;
		final Object this$taxNo = this.getTaxNo();
		final Object other$taxNo = other.getTaxNo();
		if (this$taxNo == null ? other$taxNo != null : !this$taxNo.equals(other$taxNo)) return false;
		final Object this$taxName = this.getTaxName();
		final Object other$taxName = other.getTaxName();
		if (this$taxName == null ? other$taxName != null : !this$taxName.equals(other$taxName)) return false;
		final Object this$accessToken = this.getAccessToken();
		final Object other$accessToken = other.getAccessToken();
		if (this$accessToken == null ? other$accessToken != null : !this$accessToken.equals(other$accessToken)) return false;
		final Object this$refreshToken = this.getRefreshToken();
		final Object other$refreshToken = other.getRefreshToken();
		if (this$refreshToken == null ? other$refreshToken != null : !this$refreshToken.equals(other$refreshToken)) return false;
		final Object this$expireIn = this.getExpireIn();
		final Object other$expireIn = other.getExpireIn();
		if (this$expireIn == null ? other$expireIn != null : !this$expireIn.equals(other$expireIn)) return false;
		final Object this$createTime = this.getCreateTime();
		final Object other$createTime = other.getCreateTime();
		if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
		final Object this$updateTime = this.getUpdateTime();
		final Object other$updateTime = other.getUpdateTime();
		if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
		final Object this$clerk = this.getClerk();
		final Object other$clerk = other.getClerk();
		if (this$clerk == null ? other$clerk != null : !this$clerk.equals(other$clerk)) return false;
		final Object this$specialInfo = this.getSpecialInfo();
		final Object other$specialInfo = other.getSpecialInfo();
		if (this$specialInfo == null ? other$specialInfo != null : !this$specialInfo.equals(other$specialInfo)) return false;
		final Object this$redirectUrl = this.getRedirectUrl();
		final Object other$redirectUrl = other.getRedirectUrl();
		if (this$redirectUrl == null ? other$redirectUrl != null : !this$redirectUrl.equals(other$redirectUrl)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyEleInvoiceInfo;
	}

	@Override
	public int hashCode() {
		final int PRIME = 59;
		int result = 1;
		final Object $id = this.getId();
		result = result * PRIME + ($id == null ? 43 : $id.hashCode());
		final Object $shId = this.getShId();
		result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
		final Object $openOn = this.getOpenOn();
		result = result * PRIME + ($openOn == null ? 43 : $openOn.hashCode());
		final Object $autoInvoice = this.getAutoInvoice();
		result = result * PRIME + ($autoInvoice == null ? 43 : $autoInvoice.hashCode());
		final Object $thirdType = this.getThirdType();
		result = result * PRIME + ($thirdType == null ? 43 : $thirdType.hashCode());
		final Object $deleted = this.getDeleted();
		result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
		final Object $tenantId = this.getTenantId();
		result = result * PRIME + ($tenantId == null ? 43 : $tenantId.hashCode());
		final Object $eiUsername = this.getEiUsername();
		result = result * PRIME + ($eiUsername == null ? 43 : $eiUsername.hashCode());
		final Object $eiPassword = this.getEiPassword();
		result = result * PRIME + ($eiPassword == null ? 43 : $eiPassword.hashCode());
		final Object $taxNo = this.getTaxNo();
		result = result * PRIME + ($taxNo == null ? 43 : $taxNo.hashCode());
		final Object $taxName = this.getTaxName();
		result = result * PRIME + ($taxName == null ? 43 : $taxName.hashCode());
		final Object $accessToken = this.getAccessToken();
		result = result * PRIME + ($accessToken == null ? 43 : $accessToken.hashCode());
		final Object $refreshToken = this.getRefreshToken();
		result = result * PRIME + ($refreshToken == null ? 43 : $refreshToken.hashCode());
		final Object $expireIn = this.getExpireIn();
		result = result * PRIME + ($expireIn == null ? 43 : $expireIn.hashCode());
		final Object $createTime = this.getCreateTime();
		result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
		final Object $updateTime = this.getUpdateTime();
		result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
		final Object $clerk = this.getClerk();
		result = result * PRIME + ($clerk == null ? 43 : $clerk.hashCode());
		final Object $specialInfo = this.getSpecialInfo();
		result = result * PRIME + ($specialInfo == null ? 43 : $specialInfo.hashCode());
		final Object $redirectUrl = this.getRedirectUrl();
		result = result * PRIME + ($redirectUrl == null ? 43 : $redirectUrl.hashCode());
		return result;
	}

	@Override
	public String toString() {
		return "XhyEleInvoiceInfo(id=" + this.getId() + ", shId=" + this.getShId() + ", tenantId=" + this.getTenantId() + ", eiUsername=" + this.getEiUsername() + ", eiPassword=" + this.getEiPassword() + ", openOn=" + this.getOpenOn() + ", autoInvoice=" + this.getAutoInvoice() + ", taxNo=" + this.getTaxNo() + ", taxName=" + this.getTaxName() + ", accessToken=" + this.getAccessToken() + ", refreshToken=" + this.getRefreshToken() + ", thirdType=" + this.getThirdType() + ", expireIn=" + this.getExpireIn() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", clerk=" + this.getClerk() + ", specialInfo=" + this.getSpecialInfo() + ", redirectUrl=" + this.getRedirectUrl() + ")";
	}
}
