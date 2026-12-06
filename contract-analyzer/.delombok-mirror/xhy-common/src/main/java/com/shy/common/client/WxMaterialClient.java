package com.shy.common.client;

import com.shy.common.dto.WxMpMenuDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "xhy-info-service", contextId = "WxOpenClient", path = "info/server/wxMaterial")
public interface WxMaterialClient {

    @PostMapping("updateMassSyncResult")
    Integer updateMassSyncResult(@RequestParam String appId,@RequestParam Long msgId,@RequestParam String status);

    @PostMapping("initMenu")
    Integer initMenu(@RequestParam String appId);

    @GetMapping("updateMassSyncResult")
    WxMpMenuDto getMenuByKey(@RequestParam String eventKey);

}
