package com.shy.common.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(value = "xhy-api")
public interface PeriodicalClient {

    /**
     * 更新会刊照片链接
     */
    @PostMapping("/server/periodical/updatePdfImages")
    void updatePdfImages(@RequestParam Long periodicalId, @RequestBody Map<String, String> img);

}
