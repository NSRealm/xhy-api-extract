package com.shy.common.util;

import org.apache.commons.lang3.StringUtils;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class XhyStorageUrlUtils {

    private static final Set<String> TRUSTED_HOSTS = new HashSet<>(Arrays.asList(
            "console.shanghuiyidisk.com",
            "wechat1.shanghuiyidisk.com",
            "wechat2.shanghuiyidisk.com",
            "pcweb.shanghuiyidisk.com",
            "mms.shanghuiyidisk.com",
            "dep.xiehuiyi.com",
            // 预发/联调 CDN 域名，内容仍落 COS 桶；模板签署等读取需要按可信地址放行
            "cdn1.xiehuiyi.com",
            // 联调环境的图片/富文本 CDN（application-dep.properties 的 cos.img.cnd.address），富文本正文 .txt 落在这里
            "dep.cdn.xiehuiyi.com",
            "shy-prod-1-1256800999.cos.ap-shanghai.myqcloud.com",
            "shy-dep-1-1256800999.cos.ap-shanghai.myqcloud.com",
            "cos.ap-shanghai.myqcloud.com",
            "www.shanghuiyi.com",
            "www.zhipingtech.net"
    ));

    private XhyStorageUrlUtils() {
    }

    public static boolean isTrustedStorageUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return false;
        }
        try {
            URI uri = URI.create(url.trim());
            String host = StringUtils.lowerCase(uri.getHost(), Locale.ROOT);
            String path = StringUtils.defaultString(uri.getPath());
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getUserInfo() == null
                    && (uri.getPort() == -1 || uri.getPort() == 443)
                    && TRUSTED_HOSTS.contains(host)
                    && path.contains("/shy/");
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isOwnedActivitySignatureUrl(String url, Integer shId, Long userId) {
        if (!isTrustedStorageUrl(url) || shId == null || userId == null) {
            return false;
        }
        try {
            String path = StringUtils.defaultString(URI.create(url.trim()).getPath());
            String ownedPrefix = "/shy/" + shId + "/activity/" + userId + "/";
            String fileName = path.substring(path.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
            return path.contains(ownedPrefix)
                    && fileName.contains("_signa.")
                    && (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg"));
        } catch (Exception e) {
            return false;
        }
    }
}
