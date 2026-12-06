package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.superAdmin.service.WebReptileClient;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * 网页爬虫
 *
 * @author jwb
 * @date 2021/9/27 3:25 下午
 */
@RestController
@RequestMapping("/superAdmin/webReptile")
public class SuperAdminWebReptileController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperAdminWebReptileController.class);
    @Autowired
    private WebReptileClient webReptileClient;

    @PostMapping("parseHtml")
    @Operation(summary = "抓取并解析Html网页")
    public Object parseHtml(@RequestParam String htmlUrl, @RequestParam Boolean isGzip, @RequestParam String encoding) {
        Map map = webReptileClient.parseHtml(htmlUrl, (Boolean.TRUE.equals(isGzip) ? "1" : "0"), encoding);
        //log.info("parseHtml,map:{}", JSON.toJSONString(map, true));
        return ResponseUtil.ok(map);
    }
}
