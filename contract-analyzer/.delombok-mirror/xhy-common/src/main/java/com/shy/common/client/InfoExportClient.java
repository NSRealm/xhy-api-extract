package com.shy.common.client;

import com.shy.common.dto.export.ArticleExportDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 资讯导出的 Feign 客户端。
 *
 * <p>资讯导出（备份）是分钟级重操作，与 InfoClient 的普通查询分开配置超时。</p>
 */
@FeignClient(value = "xhy-info-service", contextId = "infoExportClient", path = "/info/server")
public interface InfoExportClient {

    @PostMapping("article/exportArticlesWithNoZip")
    void exportArticlesWithNoZip(@RequestBody ArticleExportDto exportDto, @RequestParam String saveKey);

    /**
     * 只导出文章列表 Excel，不下载正文、不拷贝附件。
     * 全量备份先写列表，再按批导出正文，避免列表被分批覆盖。
     */
    @PostMapping("article/exportArticleList")
    void exportArticleList(@RequestBody ArticleExportDto exportDto, @RequestParam String saveKey);
}
