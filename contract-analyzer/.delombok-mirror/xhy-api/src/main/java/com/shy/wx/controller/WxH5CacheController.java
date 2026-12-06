package com.shy.wx.controller;

import com.shy.common.util.H5CacheKeyUtil;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * H5缓存URL控制器 - 微信端
 * 用于管理H5页面的动态URL缓存，解决缓存问题
 * 提供URL的存储和获取功能
 */
@RestController
@RequestMapping("${minaCp.name}/wx/h5cache")
@Tag(name = "H5缓存URL管理 - 微信端")
public class WxH5CacheController {
    /**
     * 允许写入的 CDN 域名白名单：该接口位于免鉴权的 /wx/** 下，
     * 只能接受自有 CDN 地址，避免缓存被改成外部钓鱼页面。
     */
    private static final Set<String> ALLOWED_HOSTS = new HashSet<>(Arrays.asList("static.xiehuiyi.com", "dep.xiehuiyi.com", "dep.cdn.xiehuiyi.com"));
    private final StringRedisTemplate redisTemplate;

    @GetMapping("/getUrl")
    @Operation(summary = "获取H5缓存URL")
    public Object getUrl(@RequestParam(required = false) @Parameter(description = "缓存key，不传默认console_h5_url") String key) {
        String url = redisTemplate.opsForValue().get(H5CacheKeyUtil.resolve(key));
        if (url == null) {
            return ResponseUtil.fail(-1, "URL不存在");
        }
        return ResponseUtil.ok(url);
    }

    @PostMapping("/setUrl")
    @Operation(summary = "设置H5缓存URL")
    public Object setUrl(@RequestParam String url, @RequestParam(required = false) @Parameter(description = "缓存key，不传默认console_h5_url") String key) {
        if (url == null || url.trim().isEmpty()) {
            return ResponseUtil.fail(-1, "URL不能为空");
        }
        // 只允许自有 CDN 的 https 地址，防止免鉴权接口被写入外部钓鱼地址
        if (!isSafeUrl(url.trim())) {
            return ResponseUtil.fail(-1, "URL格式不合法");
        }
        redisTemplate.opsForValue().set(H5CacheKeyUtil.resolve(key), url.trim());
        return ResponseUtil.ok("URL设置成功");
    }

    /**
     * 通过 URI 解析出真实 host 再比对白名单，避免用字符串匹配时被
     * {@code static.xiehuiyi.com.evil.com} 这类域名绕过。
     */
    private boolean isSafeUrl(String url) {
        try {
            URI uri = URI.create(url);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return false;
            }
            String host = uri.getHost();
            return host != null && ALLOWED_HOSTS.contains(host.toLowerCase());
        } catch (Exception e) {
            return false;
        }
    }

    public WxH5CacheController(final StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
}
