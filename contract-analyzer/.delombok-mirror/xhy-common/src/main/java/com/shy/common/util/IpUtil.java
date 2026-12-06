package com.shy.common.util;

import cn.hutool.core.net.Ipv4Util;
import com.shy.common.enums.Constants;
import org.apache.commons.lang3.StringUtils;
import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author jwb
 */
public class IpUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IpUtil.class);

    /**
     * 获取客户端ip
     * @return
     */
    public static String getClientIp() {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            return null;
        }
        String ip = request.getHeader("X-Real-IP");
        //只信任X-Real-IP这个请求头，nginx转发携带的客户端ip地址
        if (StringUtils.isNotBlank(ip)) {
            return ip;
        }
        //没走转发，获取直连的ip
        return request.getRemoteAddr();
    }

    /**
     * 判断IP是否属于内部网络
     */
    public static boolean isInnerIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        try {
            InetAddress address = InetAddress.getByName(ip);
            // 检查是否为本地回环地址
            if (address.isLoopbackAddress()) {
                return true;
            }
            // 检查是否为链路本地地址
            if (address.isLinkLocalAddress()) {
                return true;
            }
            // 检查是否为站点本地地址（IPv4的内网地址）
            if (address.isSiteLocalAddress()) {
                return true;
            }
            // 手动检查私有IP范围
            byte[] addrBytes = address.getAddress();
            // IPv4
            if (addrBytes.length == 4) {
                int firstOctet = addrBytes[0] & 255;
                int secondOctet = addrBytes[1] & 255;
                // 10.0.0.0/8
                if (firstOctet == 10) {
                    return true;
                }
                // 172.16.0.0/12
                if (firstOctet == 172 && (secondOctet >= 16 && secondOctet <= 31)) {
                    return true;
                }
                // 192.168.0.0/16
                if (firstOctet == 192 && secondOctet == 168) {
                    return true;
                }
                // 127.0.0.0/8
                if (firstOctet == 127) {
                    return true;
                }
                // 169.254.0.0/16
                if (firstOctet == 169 && secondOctet == 254) {
                    return true;
                }
                // 0.0.0.0/8
                return firstOctet == 0;
            }
            return false;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public static long getClientIpNum() {
        // 获取客户端ip
        String clientIp = getClientIp();
        try {
            return Ipv4Util.ipv4ToLong(clientIp);
        } catch (Exception e) {
            log.info("=====ipv4转换异常：{}", clientIp);
            return 0;
        }
    }
}
