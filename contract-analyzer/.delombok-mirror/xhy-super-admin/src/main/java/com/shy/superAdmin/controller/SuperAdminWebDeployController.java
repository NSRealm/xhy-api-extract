package com.shy.superAdmin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.superAdmin.service.NginxCosPublishService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/superAdmin/webDeploy")
public class SuperAdminWebDeployController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperAdminWebDeployController.class);
    @Resource
    private NginxCosPublishService nginxCosPublishService;
    @Resource
    private COSClientUtils cosClientUtils;

    @PostMapping("/publishHttp")
    @Operation(summary = "发布官网 HTTP 配置到 COS")
    public Object publishHttp(@RequestParam String domain, @RequestParam String domainSource, @LoginInfo XhyPrincipal principal) {
        log.info("发布官网HTTP domain={} source={} userId={}", domain, domainSource, principal.getUserId());
        nginxCosPublishService.publishHttp(domain, domainSource);
        return ResponseUtil.ok();
    }

    @PostMapping("/publishHttps")
    @Operation(summary = "发布官网 HTTPS 配置和证书到 COS")
    public Object publishHttps(@RequestParam String domain, @RequestParam String domainSource, @RequestParam String crtUrl, @RequestParam String keyUrl, @LoginInfo XhyPrincipal principal) {
        log.info("发布官网HTTPS domain={} source={} userId={}", domain, domainSource, principal.getUserId());
        if (StringUtils.isAnyBlank(crtUrl, keyUrl)) {
            return ResponseUtil.fail(-1, "证书或私钥为空");
        }
        byte[] crt = cosClientUtils.getFileBytesFromUrl(crtUrl);
        byte[] key = cosClientUtils.getFileBytesFromUrl(keyUrl);
        if (crt == null || crt.length == 0 || key == null || key.length == 0) {
            return ResponseUtil.fail(-1, "证书或私钥为空");
        }
        nginxCosPublishService.publishHttps(domain, domainSource, crt, key);
        return ResponseUtil.ok();
    }

    @PostMapping("/refreshManifest")
    @Operation(summary = "按 COS 现有文件重算 md5 并更新 current.json（手动改配置/证书后调用）")
    public Object refreshManifest(@RequestParam String domain, @LoginInfo XhyPrincipal principal) {
        log.info("刷新官网清单 domain={} userId={}", domain, principal.getUserId());
        if (StringUtils.isBlank(domain)) {
            return ResponseUtil.fail(-1, "域名为空");
        }
        String version = nginxCosPublishService.refreshManifestByDomain(domain);
        return ResponseUtil.ok(version);
    }
}
