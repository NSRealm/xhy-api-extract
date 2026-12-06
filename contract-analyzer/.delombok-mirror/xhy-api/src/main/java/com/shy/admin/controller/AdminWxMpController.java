package com.shy.admin.controller;

import com.google.common.collect.Maps;
import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.WxAMPLinkResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.service.WxOpenApiService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.WxOpenFansService;
import com.shy.db.service.WxOpenService;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.chanjar.weixin.mp.api.WxMpService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("admin/api")
@Tag(name = "微信公众号授权管理")
public class AdminWxMpController {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ChamberService chamberService;

    @Autowired
    private WxOpenApiService wxOpenApiService;

    @Autowired
    private WxOpenFansService openFansService;

    @Value("${openHost}")
    private String openHost;

    @Autowired
    private WxOpenService wxOpenService;

    @GetMapping("/getAuthorizerInfo")
    @ResponseBody
    public Object getAuthorizerInfo(@RequestShId Integer shId) {
        TkChamber chamber = chamberService.findById(shId);

        HashMap<Object, Object> map = Maps.newHashMap();
        map.put("mpAuth", !openFansService.getAuthAppIds().isEmpty());

        if (StringUtils.isBlank(chamber.getAppid())) {
            map.put("minaAuth", false);
            return ResponseUtil.ok(map);
        }

        String authorizerInfo = wxOpenApiService.getAuthorizerInfo(chamber.getAppid());
        map.put("minaAuth", authorizerInfo.equals(chamber.getAppid()));
        return ResponseUtil.ok(map);
    }

    @GetMapping("/auth/goto_auth_url")
    public Object gotoAuthUrl(@RequestParam Integer id, @RequestParam(defaultValue = "0") Integer branchId) {
        String minaUrl = wxOpenApiService.gotoAuthUrl(id, openHost, "2", branchId);
        String mpUrl = wxOpenApiService.gotoAuthUrl(id, openHost, "1", branchId);
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put("minaUrl", minaUrl);
        map.put("mpUrl", mpUrl);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/auth/jump")
    public void jump(HttpServletRequest request, HttpServletResponse response, @RequestParam(defaultValue = "0") Integer branchId,
                     @RequestParam("auth_code") String authorizationCode, @RequestParam Integer id) {
        try {
            wxOpenApiService.jump(authorizationCode, id, branchId);
            //跳转到微信设置页面
            String host = request.getHeader("host");
            logger.info("==the host is:{}", host);
            String origin = request.getHeader("Origin");
            logger.info("==the Origin is:{}", origin);
            host = openHost;
            String url = host + "/console/#/set/Auth";
            logger.info("the jump url is: {}", url);
            if (StringUtils.isNotEmpty(origin)) {
                url = origin + "/console/#/set/Auth";
                logger.info("=========the jump Origin url is:{}", url);
            }
            response.sendRedirect(url);
        } catch (IOException e) {
            logger.error("gotoPreAuthUrl", e);
            throw new RuntimeException(e);
        }
    }

//    /**
//     * @param shId
//     * @param type (1 系统管理员获取二维码  2 商家获取二维码)
//     * @return
//     */
//    @GetMapping("/getQrcode")
//    @ResponseBody
//    public Object getQrcode(Integer shId, @RequestParam Integer type) {
//        if (shId == null) {
//            return ResponseUtil.badArgument();
//        }
//        String appId = null;
//        TkChamber chamber = chamberService.findById(shId);
//        if (chamber != null) {
//            appId = chamber.getAppid();
//        }
//        if (StringUtils.isEmpty(appId)) {
//            return ResponseUtil.badArgument();
//        }
//        String resultUrl = superAdminFeign.getQrCodeUrl(appId, shId);
//        if (StringUtils.isEmpty(resultUrl)) {
//            return ResponseUtil.fail(-1, "请等待发布再预览");
//        }
//        return ResponseUtil.ok(resultUrl);
//    }

    @GetMapping("getMpInfo")
    public Object getMpInfo(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<ZpWxMpAuthorize> mpInfo = openFansService.getMpInfo(shId, branchId);
        return ResponseUtil.ok(mpInfo);
    }

    @PostMapping("bindingMiniApp")
    public Object bindingMiniApp(@RequestParam String appId, @RequestShId Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        String res = wxOpenApiService.bindingMiniApp(appId, chamber.getAppid());
        if ("89015".equals(res)) {
            return ResponseUtil.fail(567, "小程序已绑定，请勿重复操作！");
        }

        return "0".equals(res) ? ResponseUtil.ok() : ResponseUtil.fail(567, "绑定失败！");
    }

    @GetMapping("getMiniApp")
    public Object getMiniApp(@RequestParam String appId) {
        List<WxAMPLinkResult> list = wxOpenApiService.getMiniApp(appId);
        return ResponseUtil.ok(list);
    }

//    @PostMapping("saveMenu")
//    @Transactional(rollbackFor = Exception.class)
//    public Object saveMenu(@RequestBody @Validated List<ZpWxMpMenu> menu, @RequestParam String appId) throws UnsupportedEncodingException, WxErrorException {
//        List<ZpWxMpMenu> menus = openFansService.saveMenu(menu, appId);
//        superAdminFeign.saveMenu(URLEncoder.encode(JSON.toJSONString(menus), StandardCharsets.UTF_8.name()), appId);
//        return ResponseUtil.ok();
//    }
//
//
//    @GetMapping("getMenu")
//    public Object getMenu(@RequestParam String appId) {
//        List<ZpWxMpMenu> menu = openFansService.getMenu(appId);
//        return ResponseUtil.ok(menu);
//    }
//
    @GetMapping("fansList")
    public Object fansList(@RequestParam String appId, @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = openFansService.getFansByAppId(appId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("resetTemplateMsg")
    public Object resetTemplateMsg(@RequestParam String appId) {
        WxMpService mpService = wxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        openFansService.setIndustry(mpService);
        openFansService.addTemplate(mpService);
        return ResponseUtil.ok();
    }

}
