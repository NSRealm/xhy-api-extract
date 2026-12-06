package com.shy.common.util;

import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 租户线上发布版本快照（Redis {@code mina_release_version:{shId}}）的统一读取入口。
 * <p>
 * 快照由发布/回退动作实时写入，服务启动时由全量刷新任务兜底。读取方一律走本类、不再各自拼接 key：
 * 该键此前在验签、登录主体、COS、扫码签名、登录版本门禁五处各拼一遍，前缀一旦改动就是静默失效。
 * <p>
 * 本类只统一「怎么取版本」，<b>快照缺失时怎么处置仍由调用方决定</b>——各处口径本就不同：
 * 验签侧缺失视为已启用 token（宁可拒绝）、登录主体侧缺失视为新版本（正常解析 token）、
 * COS 侧缺失视为未升级、登录/扫码侧缺失回源版本表。把兜底策略也收进来会抹平这些差异，属于行为变更。
 */
@Component
public class MinaReleaseVersionUtil {

    /**
     * 会员端接口用 {@code xh_id} 参数标识租户（小程序固定携带），与验签拦截器、登录主体系口径一致。
     */
    private static final String TENANT_PARAM = "xh_id";

    private final RedisUtil redisUtil;

    public MinaReleaseVersionUtil(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    /**
     * 按租户读取线上发布版本。
     *
     * @param shId 租户 id
     * @return 线上发布版本号；未发布过或快照缺失返回 null
     */
    public String getReleaseVersion(Integer shId) {
        if (shId == null) {
            return null;
        }
        Object cached = redisUtil.get(Constants.MINA_RELEASE_VERSION + shId);
        return cached == null ? null : cached.toString();
    }

    /**
     * 按请求读取线上发布版本，租户 id 取自 {@code xh_id} 参数。
     *
     * @param request 当前请求
     * @return 线上发布版本号；租户参数缺失/非数字或快照缺失返回 null
     */
    public String getReleaseVersion(HttpServletRequest request) {
        return getReleaseVersion(resolveShId(request));
    }

    /**
     * 写线上发布版本快照（发布、回退、回源自愈后调用）。
     *
     * @param shId           租户 id
     * @param releaseVersion 线上发布版本号
     * @return 是否写入成功；参数不完整时不写
     */
    public boolean saveReleaseVersion(Integer shId, String releaseVersion) {
        if (shId == null || StringUtils.isBlank(releaseVersion)) {
            return false;
        }
        return redisUtil.set(Constants.MINA_RELEASE_VERSION + shId, releaseVersion);
    }

    /**
     * 版本是否达到阈值，供 token 验签、匿名兼容、扫码签名等各类版本门禁共用。
     *
     * @param version    实际版本号
     * @param minVersion 阈值版本号
     * @return 达到返回 true；任一为空返回 false
     */
    public static boolean isVersionAtLeast(String version, String minVersion) {
        return StringUtils.isNotBlank(version)
                && StringUtils.isNotBlank(minVersion)
                && StrUtil.compareVersion(version, minVersion) >= 0;
    }

    /**
     * 从请求参数里解析租户 id。非数字（含多值拼接）视为未标识租户，交由调用方按「快照缺失」口径处理。
     */
    private Integer resolveShId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String raw = request.getParameter(TENANT_PARAM);
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
