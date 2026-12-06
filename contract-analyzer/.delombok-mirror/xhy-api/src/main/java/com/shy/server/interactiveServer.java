package com.shy.server;

import com.shy.common.bo.ArticleInteractiveData;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.service.ArticleInteractiveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server/interactive")
public class interactiveServer {

    @Resource
    private ArticleInteractiveService articleInteractiveService;

    @GetMapping("getDataByTypeAndArticleIds")
    Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(@RequestParam Integer shId, @RequestParam int type, @RequestParam List<Long> ids){
        return articleInteractiveService.getDataByTypeAndArticleIds(shId, type, ids);
    }

    /**
     * 批量取互动数据（ids 走请求体）。
     * GET 版本在大列表时会把 ids 展开成上千个查询参数，超过 Undertow 参数上限直接 400；
     * 保留 GET 以兼容滚动发布期间的旧客户端，新客户端统一走 POST。
     */
    @PostMapping("getDataByTypeAndArticleIds")
    Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIdsByPost(@RequestParam Integer shId,
                                                                       @RequestParam int type,
                                                                       @RequestBody List<Long> ids) {
        return articleInteractiveService.getDataByTypeAndArticleIds(shId, type, ids);
    }

    @GetMapping("getStatisticsByArticleId")
    Map<String, Object> getStatisticsByArticleId(@RequestParam Integer shId, @RequestParam Long articleId, @RequestParam String openId,
                                                 @RequestParam(required = false) Long userId, @RequestParam Integer type){
        return articleInteractiveService.getStatisticsByArticleId(shId, articleId, openId, type, userId);
    }

    @GetMapping("addViews")
    ArticleInteractiveData addViews(@RequestParam Integer mappingShId, @RequestParam Integer id, @RequestParam(required = false) Long userId){
        articleInteractiveService.addOrUpdateInteractive(mappingShId, id.longValue(), userId, 1);
        return articleInteractiveService.getArticleInteractiveData(mappingShId, id.longValue(), 1);
    }

    @GetMapping("getViewList")
    List<ZpArticleInteractive> getViewList(@RequestParam Long articleId, @RequestParam Integer shId, @RequestParam int type){
        return articleInteractiveService.getViewList(articleId, shId, type);
    }
}
