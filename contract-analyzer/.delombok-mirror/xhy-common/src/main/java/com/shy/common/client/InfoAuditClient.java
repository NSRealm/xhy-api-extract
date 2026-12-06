package com.shy.common.client;

import com.shy.common.dto.ArticleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 资讯审核与推送的 Feign 客户端。
 *
 * <p>审核会推进流程、推送会调用微信接口，均属于秒级操作；
 * 与 InfoClient 的普通查询分开配置超时。</p>
 */
@FeignClient(value = "xhy-info-service", contextId = "infoAuditClient", path = "/info/server")
public interface InfoAuditClient {

    @PostMapping("article/auditArticle")
    void auditArticle(@RequestParam int articleId, @RequestParam int status,
                      @RequestParam(required = false) String remark);

    @PostMapping("pushArticle")
    Integer pushArticle(@RequestBody ArticleDto articleBo);
}
