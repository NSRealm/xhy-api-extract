package com.shy.superAdmin.controller;

import com.shy.common.entity.WxAMPLinkResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.service.ChamberService;
import com.shy.db.service.WxOpenApiService;
import com.shy.db.service.WxOpenFansService;
import com.shy.db.service.WxOpenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.WxOpenGetResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/13
 */
@RestController
@RequestMapping("/superAdmin/open")
@Tag(name = "小程序管理")
public class SuperWxOpenController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private WxOpenService openService;
    @Autowired
    private WxOpenFansService wxOpenFansService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxOpenApiService wxOpenApiService;

    @GetMapping("list")
    @Operation(summary = "小程序和授权公众号列表")
    public Object list(@RequestParam Integer shId) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        List<ZpWxMpAuthorize> mpInfo = wxOpenFansService.getMpInfo(shId, 0);
        if (chamber != null && StringUtils.isNotBlank(chamber.getAppid())) {
            ZpWxMpAuthorize mina = new ZpWxMpAuthorize();
            mina.setAppId(chamber.getAppid());
            mina.setNickname(chamber.getName());
            mina.setHeadImg(chamber.getLogo());
            mina.setType(0);
            mina.setShId(shId);
            mpInfo.add(mina);
        }
        for (ZpWxMpAuthorize authorize : mpInfo) {
            WxOpenGetResult openAccount = null;
            try {
                openAccount = openService.getWxOpenComponentService().getOpenAccount(authorize.getAppId(),
                        authorize.getType() == 0 ? WxConsts.AppIdType.MINI_TYPE : WxConsts.AppIdType.MP_TYPE);
            } catch (WxErrorException e) {
                logger.error(e.getMessage());
            }
            if (openAccount != null) {
                authorize.setOpenAppId(openAccount.getOpenAppid());
            }
        }
        return ResponseUtil.ok(mpInfo);
    }

    @PostMapping("deleteMp")
    @Operation(summary = "删除授权的公众号")
    public Object deleteMp(@RequestParam Integer shId, @RequestParam String appId, String openAppId) {
        try {
            if (StringUtils.isNotBlank(openAppId)) {
                openService.getWxOpenComponentService().unbindOpenAccount(appId, WxConsts.AppIdType.MINI_TYPE, openAppId);
            }
            wxOpenFansService.deleteMpAuth(shId, appId);
        } catch (WxErrorException e) {
            return ResponseUtil.fail(567, e.getError().getErrorMsg());
        }
        return ResponseUtil.ok();
    }

    @PostMapping("unbinding")
    @Operation(summary = "解绑小程序或公众号到开放账户")
    public Object unbinding(@RequestParam String appId, @RequestParam String openAppId) {
        try {
            openService.getWxOpenComponentService().unbindOpenAccount(appId, WxConsts.AppIdType.MINI_TYPE, openAppId);
        } catch (WxErrorException e) {
            return ResponseUtil.fail(567, e.getError().getErrorMsg());
        }
        return ResponseUtil.ok();
    }

    @GetMapping("getComponentAccessToken")
    public Object getComponentAccessToken() throws WxErrorException {
        return openService.getWxOpenComponentService().getComponentAccessToken(false);
    }

    @GetMapping("getAccessToken")
    @Operation(summary = "获取小程序或公众号的访问令牌")
    public Object getAccessToken(@RequestParam String appId) throws WxErrorException {
        return openService.getWxOpenComponentService().getAuthorizerAccessToken(appId, false);
    }

    @GetMapping("bindingOpen")
    @Operation(summary = "创建开放账户，并绑定小程序到开放账户")
    public Object bindingOpen(@RequestParam String appId, Integer shId) throws WxErrorException {
        openService.createAndBindingOpenAccount(appId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("bindingMiniApp")
    @Operation(summary = "绑定小程序到开放账户")
    public String bindingMiniApp(@RequestParam String appId, @RequestParam String minaAppId) {
        return wxOpenApiService.bindingMiniApp(appId, minaAppId);
    }

    @GetMapping("getMiniApp")
    @Operation(summary = "获取小程序绑定的开放账户下所有的应用")
    public List<WxAMPLinkResult> getMiniApp(@RequestParam String appId) {
        return wxOpenApiService.getMiniApp(appId);
    }

    @PostMapping("saveWebDomain")
    @Operation(summary = "添加业务域名")
    public Object saveWebDomain(@RequestParam Integer shId, @RequestParam String domain) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        WxOpenMaService maService = openService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
        maService.setWebViewDomain("add", Arrays.stream(domain.split(",")).distinct().collect(Collectors.toList()));
        return ResponseUtil.ok();
    }
}
