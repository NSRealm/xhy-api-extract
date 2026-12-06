package com.shy.open.ai.admin;

import com.shy.common.client.InfoClient;
import com.shy.common.client.InfoAuditClient;
import com.shy.common.dto.ArticleDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.*;
import com.shy.common.vo.CategoryVo;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.open.util.ArticleImgUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import static com.shy.common.itfc.BizFormDtoToFieldAnswer.logger;

/**
 * @author lxl
 * @Description 新闻相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/article")
public class AiArticleController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiArticleController.class);
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private InfoAuditClient infoAuditClient;
    @Autowired
    private AdminService adminService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private WxArticleUtil wxArticleUtil;

    @GetMapping("categories")
    @Operation(summary = "获取栏目列表")
    public Object categories(@RequestParam String appKey) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        List<CategoryVo> categoryTree = infoClient.getCategoryTree(admin.getShId());
        return ResponseUtil.ok(categoryTree);
    }

    @GetMapping("getArticleByOldHtmlId")
    @Operation(summary = "根据原始文章ID，判断文章是否已经爬取过")
    public Object getArticleByOldHtmlId(@RequestParam String appKey, String oldHtmlId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(infoClient.getArticleByOldHtmlId(admin.getShId(), oldHtmlId));
    }

    @PostMapping("pushArticle")
    @Operation(summary = "推送新闻")
    public Object pushArticle(@RequestBody @Validated(Valid.Create.class) ArticleDto articleBo, @RequestParam String appKey) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        articleBo.setShId(admin.getShId());
        articleBo.setCommitUser(admin.getUserId());
        //处理文章图片，替换为cos链接
        ArticleImgUtil.replaceImg2Cos(articleBo, wxArticleUtil);
        if (CommonUtil.isNotBlank(articleBo.getContent())) {
            articleBo.setContentUrl(cosClientUtils.uploadContent(articleBo.getContent(), admin.getShId()));
            articleBo.setRemoteUrl(null);
            articleBo.setOpenOuterLink(false);
        }
        Integer articleId = infoAuditClient.pushArticle(articleBo);
        return ResponseUtil.ok(articleId);
    }

    @PostMapping("updateArticle")
    @Operation(summary = "编辑新闻")
    public Object updateArticle(@RequestBody ArticleDto articleBo, @RequestParam String appKey) {
        AssertUtils.error(articleBo.getId() == null || StringUtils.isBlank(articleBo.getContent()), "id/内容不能为空！");
        XhyAdmin admin = adminService.getByAppKey(appKey);
        articleBo.setCommitUser(admin.getUserId());
        //处理文章图片，替换为cos链接
        ArticleImgUtil.replaceImg2Cos(articleBo, wxArticleUtil);
        articleBo.setContentUrl(cosClientUtils.uploadContent(articleBo.getContent(), admin.getShId()));
        Integer articleId = infoClient.updateArticleByAi(articleBo);
        return ResponseUtil.ok(articleId);
    }
}
