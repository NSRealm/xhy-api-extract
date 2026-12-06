package com.shy.admin.controller;

import com.shy.common.util.H5CacheKeyUtil;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * H5缓存URL控制器 - 微信端
 * 用于管理H5页面的动态URL缓存，解决缓存问题
 * 提供URL的存储和获取功能
 */
@RestController
@RequestMapping("admin/h5cache")
@Tag(name = "H5缓存URL管理")
public class AdminH5CacheController {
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

    public AdminH5CacheController(final StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
}
