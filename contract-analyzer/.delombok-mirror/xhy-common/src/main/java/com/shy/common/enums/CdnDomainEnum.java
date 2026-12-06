package com.shy.common.enums;

/**
 * @author jwb
 * @date 2022/7/12 16:59
 */
public enum CdnDomainEnum {
    /**
     * video.xiehuiyi.com
     */
    VIDEO_XIEHUIYI_COM("video.xiehuiyi.com", "xiehuiyi.com视频加速", "CDN-音视频点播"),
    /**
     * cdn.shanghuiyi.com
     */
    CDN_SHANGHUIYI_COM("cdn.shanghuiyi.com", "shanghuiyi.com静态加速", "CDN-网页小文件"),
    /**
     * cdn.xiehuiyi.com
     */
    CDN_XIEHUIYI_COM("cdn.xiehuiyi.com", "xiehuiyi.com静态加速", "CDN-网页小文件");

    private final String domain;
    private final String desc;
    private final String cdnType;

    CdnDomainEnum(String domain, String desc, String cdnType) {
        this.domain = domain;
        this.desc = desc;
        this.cdnType = cdnType;
    }

    public String getDomain() {
        return domain;
    }

    public String getDesc() {
        return desc;
    }

    public String getCdnType() {
        return cdnType;
    }

    @Override
    public String toString() {
        return this.domain;
    }
}
