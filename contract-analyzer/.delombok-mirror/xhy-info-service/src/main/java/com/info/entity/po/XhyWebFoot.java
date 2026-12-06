package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
@TableName("xhy_web_foot")
public class XhyWebFoot implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer shId;
    /**
     * 站点id
     */
    private Integer siteId;
    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    private Integer webType;
    /**
     * 展示联系方式
     */
    private Boolean showContact;
    /**
     * 备案号
     */
    private String recordNo;
    /**
     * 英文版权
     */
    private String copyright;
    /**
     * 中文版权
     */
    private String zhCopyright;
    /**
     * 公众号二维码
     */
    private String qrCode;
    /**
     * 公众号名称
     */
    private String qrCodeTitle;
    /**
     * 小程序码
     */
    private String minaCode;
    /**
     * 小程序名称
     */
    private String minaCodeTitle;
    /**
     * 视频号二维码
     */
    private String videoQrCode;
    /**
     * 视频号名称
     */
    private String videoQrCodeTitle;
    /**
     * 抖音二维码
     */
    private String tikTokQrCode;
    /**
     * 抖音号名称
     */
    private String tikTokQrCodeTitle;
    /**
     * 显示技术支持
     */
    private String showTechnicalSupport;
    /**
     * 展示意见反馈
     */
    private Boolean showSuggest;
    /**
     * 底部展现形式
     */
    private Integer botType;
    /**
     * 公安备案号
     */
    private String policeNo;
    private String mobile;
    private String fax;
    private String address;
    private String email;
    /**
     * 背景色
     */
    private String bgColor;
    /**
     * 底部自定义富文本
     */
    private String customerContent;
    private Date createTime;
    private Date updateTime;

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 站点id
     */
    public Integer getSiteId() {
        return this.siteId;
    }

    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    public Integer getWebType() {
        return this.webType;
    }

    /**
     * 展示联系方式
     */
    public Boolean getShowContact() {
        return this.showContact;
    }

    /**
     * 备案号
     */
    public String getRecordNo() {
        return this.recordNo;
    }

    /**
     * 英文版权
     */
    public String getCopyright() {
        return this.copyright;
    }

    /**
     * 中文版权
     */
    public String getZhCopyright() {
        return this.zhCopyright;
    }

    /**
     * 公众号二维码
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 公众号名称
     */
    public String getQrCodeTitle() {
        return this.qrCodeTitle;
    }

    /**
     * 小程序码
     */
    public String getMinaCode() {
        return this.minaCode;
    }

    /**
     * 小程序名称
     */
    public String getMinaCodeTitle() {
        return this.minaCodeTitle;
    }

    /**
     * 视频号二维码
     */
    public String getVideoQrCode() {
        return this.videoQrCode;
    }

    /**
     * 视频号名称
     */
    public String getVideoQrCodeTitle() {
        return this.videoQrCodeTitle;
    }

    /**
     * 抖音二维码
     */
    public String getTikTokQrCode() {
        return this.tikTokQrCode;
    }

    /**
     * 抖音号名称
     */
    public String getTikTokQrCodeTitle() {
        return this.tikTokQrCodeTitle;
    }

    /**
     * 显示技术支持
     */
    public String getShowTechnicalSupport() {
        return this.showTechnicalSupport;
    }

    /**
     * 展示意见反馈
     */
    public Boolean getShowSuggest() {
        return this.showSuggest;
    }

    /**
     * 底部展现形式
     */
    public Integer getBotType() {
        return this.botType;
    }

    /**
     * 公安备案号
     */
    public String getPoliceNo() {
        return this.policeNo;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getFax() {
        return this.fax;
    }

    public String getAddress() {
        return this.address;
    }

    public String getEmail() {
        return this.email;
    }

    /**
     * 背景色
     */
    public String getBgColor() {
        return this.bgColor;
    }

    /**
     * 底部自定义富文本
     */
    public String getCustomerContent() {
        return this.customerContent;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 站点id
     */
    public void setSiteId(final Integer siteId) {
        this.siteId = siteId;
    }

    /**
     * 网站类型：0 中文网站 1 英文网站
     */
    public void setWebType(final Integer webType) {
        this.webType = webType;
    }

    /**
     * 展示联系方式
     */
    public void setShowContact(final Boolean showContact) {
        this.showContact = showContact;
    }

    /**
     * 备案号
     */
    public void setRecordNo(final String recordNo) {
        this.recordNo = recordNo;
    }

    /**
     * 英文版权
     */
    public void setCopyright(final String copyright) {
        this.copyright = copyright;
    }

    /**
     * 中文版权
     */
    public void setZhCopyright(final String zhCopyright) {
        this.zhCopyright = zhCopyright;
    }

    /**
     * 公众号二维码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 公众号名称
     */
    public void setQrCodeTitle(final String qrCodeTitle) {
        this.qrCodeTitle = qrCodeTitle;
    }

    /**
     * 小程序码
     */
    public void setMinaCode(final String minaCode) {
        this.minaCode = minaCode;
    }

    /**
     * 小程序名称
     */
    public void setMinaCodeTitle(final String minaCodeTitle) {
        this.minaCodeTitle = minaCodeTitle;
    }

    /**
     * 视频号二维码
     */
    public void setVideoQrCode(final String videoQrCode) {
        this.videoQrCode = videoQrCode;
    }

    /**
     * 视频号名称
     */
    public void setVideoQrCodeTitle(final String videoQrCodeTitle) {
        this.videoQrCodeTitle = videoQrCodeTitle;
    }

    /**
     * 抖音二维码
     */
    public void setTikTokQrCode(final String tikTokQrCode) {
        this.tikTokQrCode = tikTokQrCode;
    }

    /**
     * 抖音号名称
     */
    public void setTikTokQrCodeTitle(final String tikTokQrCodeTitle) {
        this.tikTokQrCodeTitle = tikTokQrCodeTitle;
    }

    /**
     * 显示技术支持
     */
    public void setShowTechnicalSupport(final String showTechnicalSupport) {
        this.showTechnicalSupport = showTechnicalSupport;
    }

    /**
     * 展示意见反馈
     */
    public void setShowSuggest(final Boolean showSuggest) {
        this.showSuggest = showSuggest;
    }

    /**
     * 底部展现形式
     */
    public void setBotType(final Integer botType) {
        this.botType = botType;
    }

    /**
     * 公安备案号
     */
    public void setPoliceNo(final String policeNo) {
        this.policeNo = policeNo;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setFax(final String fax) {
        this.fax = fax;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * 背景色
     */
    public void setBgColor(final String bgColor) {
        this.bgColor = bgColor;
    }

    /**
     * 底部自定义富文本
     */
    public void setCustomerContent(final String customerContent) {
        this.customerContent = customerContent;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }
}
