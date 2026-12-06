package com.info.server;

import com.info.entity.po.XhyWxMpMenu;
import com.info.service.*;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("info/server/wxMaterial")
public class WxMaterialServer {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxMaterialServer.class);
    @Resource
    private WxMaterialService wxMaterialService;

    @PostMapping("updateMassSyncResult")
    public Integer updateMassSyncResult(String appId, Long msgId, String status) {
        wxMaterialService.updateMassSyncResult(appId, msgId, status);
        return 1;
    }

    @PostMapping("initMenu")
    public Integer initMenu(String appId) throws WxErrorException {
        wxMaterialService.initMenu(appId);
        return 1;
    }

    @GetMapping("updateMassSyncResult")
    public XhyWxMpMenu getMenuByKey(String eventKey) {
        return wxMaterialService.getMenuByKey(eventKey);
    }
}
