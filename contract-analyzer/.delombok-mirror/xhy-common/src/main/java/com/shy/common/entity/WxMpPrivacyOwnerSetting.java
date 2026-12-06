package com.shy.common.entity;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/9
 */
public class WxMpPrivacyOwnerSetting {

    private String contact_email;
    private String contact_phone;
    private String contact_qq;
    private String contact_weixin;
    private String ext_file_media_id;
    private String notice_method;

    private Integer store_region;

    private String store_expire_timestamp;

    public Integer getStore_region() {
        return store_region;
    }

    public void setStore_region(Integer store_region) {
        this.store_region = store_region;
    }

    public String getContact_email() {
        return contact_email;
    }

    public void setContact_email(String contact_email) {
        this.contact_email = contact_email;
    }

    public String getContact_phone() {
        return contact_phone;
    }

    public void setContact_phone(String contact_phone) {
        this.contact_phone = contact_phone;
    }

    public String getContact_qq() {
        return contact_qq;
    }

    public void setContact_qq(String contact_qq) {
        this.contact_qq = contact_qq;
    }

    public String getContact_weixin() {
        return contact_weixin;
    }

    public void setContact_weixin(String contact_weixin) {
        this.contact_weixin = contact_weixin;
    }

    public String getExt_file_media_id() {
        return ext_file_media_id;
    }

    public void setExt_file_media_id(String ext_file_media_id) {
        this.ext_file_media_id = ext_file_media_id;
    }

    public String getNotice_method() {
        return notice_method;
    }

    public void setNotice_method(String notice_method) {
        this.notice_method = notice_method;
    }

    public String getStore_expire_timestamp() {
        return store_expire_timestamp;
    }

    public void setStore_expire_timestamp(String store_expire_timestamp) {
        this.store_expire_timestamp = store_expire_timestamp;
    }
}
