package com.info.controller.admin;

import com.info.entity.bo.XhyWxMpMenuBo;
import com.info.service.ArticleService;
import com.info.service.WxMaterialService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * 获取微信公众号文章
 *
 * @author Eric
 */
@RestController
@RequestMapping("/admin/${application.prefix}/wechatNews")
@Tag(name = "获取微信公众号文章api")
public class AdminWechatNewsController {

    public static final String HTTP = "http";
    @Autowired
    private ArticleService articleService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private WxMaterialService wxMaterialService;

    @PostMapping("/getArticle")
    @Operation(summary = "根据公众新闻链接获取微信公众号文章")
    public Object getArticle(@RequestShId Integer shId, @RequestParam String url) {
        if (url == null || !url.startsWith(HTTP)) {
            return ResponseUtil.fail(456, "请输入公众号文章的正确地址！");
        }

        Map<String, Object> article = articleService.getArticleNew(shId, url, null);
        return ResponseUtil.ok(article);
    }

    @PostMapping("batchGetArticle")
    @Operation(summary = "批量获取微信公众号文章")
    public Object batchGetArticle(@RequestParam List<Long> materialIds, @RequestShId Integer shId, @RequestParam Integer online,
                                  @RequestParam List<Integer> categoryIds, @RequestParam(defaultValue = "0") Integer branchId,
                                  @RequestParam String appId) {
        if (materialIds.isEmpty()) {
            return ResponseUtil.badArgument();
        }
        if (!redisUtil.tryLock(Constants.BATCH_GET_ARTICLE + shId, 30 * 60 * 1000)) {
            return ResponseUtil.fail(-1, "文章正在搬运中，请耐心等待！");
        }
        articleService.batchGetArticle(materialIds, shId, online, categoryIds, branchId, appId);
        return ResponseUtil.ok();
    }

    @GetMapping("mpNewsContent")
    @Operation(summary = "根据媒体id获取公众号文章内容")
    public Object mpNewsContent(@RequestParam String appId, @RequestParam String mediaId, @RequestParam String title) {
        String content = wxMaterialService.getNewsByMediaId(appId, mediaId, title);
        return ResponseUtil.ok(content);
    }

    @PostMapping("saveMenu")
    @Operation(summary = "保存公众号菜单")
    public Object saveMenu(@RequestBody @Validated List<XhyWxMpMenuBo> menu, @RequestParam String appId) throws UnsupportedEncodingException, WxErrorException {
        wxMaterialService.saveMenu(menu, appId);
        return ResponseUtil.ok();
    }

    @GetMapping("getMenu")
    @Operation(summary = "获取公众号菜单")
    public Object getMenu(@RequestParam String appId) {
        List<XhyWxMpMenuBo> menu = wxMaterialService.getMenu(appId);
        return ResponseUtil.ok(menu);
    }

}
