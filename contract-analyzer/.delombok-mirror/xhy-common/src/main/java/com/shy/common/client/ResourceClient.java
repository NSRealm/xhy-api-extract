package com.shy.common.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "xhy-resource")
public interface ResourceClient {

    @GetMapping("/resource/pdf2Images")
    void pdf2Images(@RequestParam Integer shId,@RequestParam String url,@RequestParam String title,@RequestParam Long id);

    @GetMapping("/resource/Images2pdf")
    String Images2pdf(@RequestParam String url);

}