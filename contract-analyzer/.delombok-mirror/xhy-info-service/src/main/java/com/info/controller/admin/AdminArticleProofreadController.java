package com.info.controller.admin;

import com.info.entity.dto.ArticleProofreadBatchRequest;
import com.info.entity.dto.ArticleProofreadSyncRequest;
import com.info.entity.dto.ArticleProofreadTaskQuery;
import com.info.service.ArticleProofreadService;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/${application.prefix}/article/proofread")
@Tag(name = "文章审校")
public class AdminArticleProofreadController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminArticleProofreadController.class);
    @Resource
    private ArticleProofreadService articleProofreadService;

    @PostMapping("/sync")
    @Operation(summary = "编辑页智能审校")
    public Object sync(@RequestBody ArticleProofreadSyncRequest request) {
        Integer articleId = request == null ? null : request.getArticleId();
        String html = request == null ? null : request.getHtml();
        return ResponseUtil.ok(articleProofreadService.submitFromEditor(articleId, html));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量智能审校")
    public Object batch(@RequestBody ArticleProofreadBatchRequest request) {
        return ResponseUtil.ok(articleProofreadService.submitBatch(request == null ? null : request.getArticleIds()));
    }

    @PostMapping("/taskList")
    @Operation(summary = "审校结果列表")
    public Object taskList(@RequestBody ArticleProofreadTaskQuery query) {
        return ResponseUtil.ok(articleProofreadService.taskPage(query));
    }

    @GetMapping("/taskDetail")
    @Operation(summary = "审校结果详情")
    public Object taskDetail(@RequestParam("id") Long id) {
        return ResponseUtil.ok(articleProofreadService.taskDetail(id));
    }

    @PostMapping("/taskSync")
    @Operation(summary = "主动同步审校任务状态")
    public Object syncTask(@RequestParam("id") Long id) {
        return ResponseUtil.ok(articleProofreadService.syncTask(id));
    }

    /**
     * 方正审校回调。免登录，按 body 里的 jobId 对上唯一任务。路径含 callback，验签拦截器会跳过。
     */
    @PostMapping(value = "/callback", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> callback(@RequestBody(required = false) String body) {
        try {
            articleProofreadService.acceptCallback(body);
            return ResponseEntity.ok("success");
        } catch (Exception ex) {
            log.error("审校回调落库失败 error={}", ex.getClass().getSimpleName());
            return ResponseEntity.status(500).body("fail");
        }
    }
}
