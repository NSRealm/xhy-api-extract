package com.shy.open.thirdPlatform.controller;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CertWithFields;
import com.shy.db.service.CertService;
import com.shy.db.service.OpenAccountService;
import com.shy.open.thirdPlatform.dto.CertAwardDto;
import com.shy.open.thirdPlatform.dto.CertPermit;
import com.shy.open.thirdPlatform.dto.PermitLevel;
import com.shy.open.thirdPlatform.service.OpenThirdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 */
@RestController
@RequestMapping("open/cert")
public class OpenCertController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenCertController.class);
    public static final String CERT_LEVEL = "certLevel";
    @Autowired
    private CertService certService;
    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private OpenThirdService openThirdService;

    @GetMapping("detail")
    public Object certDetail(@RequestParam Integer certId, @RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        CertWithFields permitDto = certService.getPermitList(certId, false);
        AssertUtils.error(!shIds.contains(permitDto.getShId()), "无访问权限 -412");
        List<CertPermit> certPermits = permitDto.getFields().stream().map(e -> {
            CertPermit permit = new CertPermit();
            permit.setId(e.getId());
            permit.setName(e.getFieldName());
            if (e.getOption() != null && CERT_LEVEL.equals(e.getFieldName())) {
                List<PermitLevel> levelList = e.getOption().stream().map(t -> {
                    PermitLevel level = new PermitLevel();
                    level.setLevelValue(t.getV().intValue());
                    level.setLevelName(t.getT());
                    return level;
                }).collect(Collectors.toList());
                permit.setLevels(levelList);
            }
            return permit;
        }).collect(Collectors.toList());
        return ResponseUtil.ok(certPermits);
    }

    /**
     * 上传证书
     *
     * @param certAwardDto 证书字段实体
     */
    @PostMapping("certUpload")
    public Object certUpload(@RequestBody CertAwardDto certAwardDto, @RequestParam String appId, @RequestParam String secret) {
        openThirdService.certUpload(certAwardDto, appId, secret);
        return ResponseUtil.ok();
    }

    /**
     * 删除证书
     */
    @PostMapping("certDelete")
    public Object certDelete(@RequestParam Integer certId, @RequestParam String certNo, @RequestParam String appId, @RequestParam String secret) {
        openThirdService.certDelete(certId, certNo, appId, secret);
        return ResponseUtil.ok();
    }
}
