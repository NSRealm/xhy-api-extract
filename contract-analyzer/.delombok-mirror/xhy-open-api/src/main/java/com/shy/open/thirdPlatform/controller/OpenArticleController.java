package com.shy.open.thirdPlatform.controller;

import com.shy.common.client.InfoClient;
import com.shy.common.client.InfoAuditClient;
import com.shy.common.dto.ArticleDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.*;
import com.shy.common.vo.CategoryVo;
import com.shy.db.service.OpenAccountService;
import com.shy.open.util.ArticleImgUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author lxl
 * @Description 会员相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/article")
public class OpenArticleController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenArticleController.class);
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private InfoAuditClient infoAuditClient;
    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private WxArticleUtil wxArticleUtil;

    @GetMapping("categories")
    @Operation(summary = "获取栏目列表")
    public Object categories(@RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        List<CategoryVo> categoryTree = infoClient.getCategoryTree(shIds.get(0));
        return ResponseUtil.ok(categoryTree);
    }

    @GetMapping("getArticleByOldHtmlId")
    @Operation(summary = "根据原始文章ID，判断文章是否已经爬取过")
    public Object getArticleByOldHtmlId(@RequestParam String appId, @RequestParam String secret, String oldHtmlId) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        Integer shId = shIds.get(0);
        return ResponseUtil.ok(infoClient.getArticleByOldHtmlId(shId, oldHtmlId));
    }

    @PostMapping("pushArticle")
    @Operation(summary = "推送新闻")
    public Object pushArticle(@RequestBody @Validated(Valid.Create.class) ArticleDto articleBo, @RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        Integer shId = shIds.get(0);
        articleBo.setShId(shId);
        //处理文章图片，替换为cos链接
        ArticleImgUtil.replaceImg2Cos(articleBo, wxArticleUtil);
        if (CommonUtil.isNotBlank(articleBo.getContent())) {
            articleBo.setContentUrl(cosClientUtils.uploadFile(articleBo.getContent().getBytes(StandardCharsets.UTF_8), shId, CosFilePathEnum.FULL_INPUT, FileSuffixEnum.TXT));
        }
        infoAuditClient.pushArticle(articleBo);
        return ResponseUtil.ok();
    }
}
