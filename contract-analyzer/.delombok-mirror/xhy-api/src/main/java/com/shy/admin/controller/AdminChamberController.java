package com.shy.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Maps;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.ChamberBaseConfig;
import com.shy.common.vo.ChamberMiniDetail;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.impl.XhyAdminRoleServiceImpl;
import com.shy.db.vo.ChamberInfo;
import com.shy.db.vo.MallBookPayMchVo;
import com.shy.db.vo.SimpleChamberInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import com.shy.db.vo.CommonMenuConfigVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/admin/chamber")
public class AdminChamberController {

    @Resource
    private ChamberService chamberService;
    @Resource
    private ChamberRoutingService chamberRoutingService;
    @Resource
    private PayMchService payMchService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private AdminRoleRouteService adminRoleRouteService;
    @Autowired
    private XhyAdminRoleServiceImpl adminRoleService;
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private WxOpenFansService wxOpenFansService;
    @Autowired
    private ChamberCommonMenuService commonMenuService;

    /**
     * @return
     * @desc 详情
     */
    @GetMapping("/detail")
    public Object getDetail(@RequestShId Integer targetShId, @LoginInfo XhyPrincipal principal) {
        // 租户归属以令牌为准；管理员信息仅用于按钮权限和基础配置展示
        Long userId = principal.getUserId();
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin == null) {
            return ResponseUtil.fail(456, "无访问权限！");
        }

        boolean platformAdmin = admin.getShId() != null && admin.getShId() == 0;

        ChamberInfo chamber = chamberService.getDetail(targetShId);
        HashMap<Object, Object> result = Maps.newHashMap();
        result.put("chamber", chamber);
        List<XhyRoute> routers;

        // 按钮权限与后端接口校验共用同一口径：平台账号、超级管理员、技术支持全放行，其余按角色聚合
        result.put("buttonPermission", adminRoleService.getEffectiveButtonPermission(targetShId, admin, principal.getAdminBranch()));
        if (platformAdmin || admin.getIsAdmin() == 3) {
            //超管登录
            routers = adminRoleRouteService.getRoutersByUserId(targetShId, 0L);
        }else{
            // 这里需要根据角色获取路由 如果管理员等级大于 2 是超管 则返回全部路由 否则根据用户角色获取路由
            routers = adminRoleRouteService.getRoutersByUserId(targetShId, admin.getIsAdmin() > 2 ? 0L : userId, principal.getAdminBranch());
        }

        XhyEleInvoiceInfo eleInvoice = eleInvoiceService.getByShId(targetShId);
        List<TkPayMch> mchList = payMchService.getByShId(targetShId);
        result.put("isAdmin", principal.getIsAdmin());
        result.put("adminShId", admin.getShId());
        result.put("branchId", principal.getAdminBranch());
        result.put("appKey", admin.getAppKey());
        result.put("allowPay", !mchList.isEmpty());
        result.put("autoInvoice", eleInvoice != null && eleInvoice.getOpenOn() == 1);
        result.put("taxId", eleInvoice == null ? "" : eleInvoice.getTaxNo());
        List<CommonMenuConfigVo.Menu> commonMenus = commonMenuService.getEffectiveMenus(targetShId, routers, principal.getAdminBranch());
        // 小程序管理端的旧版本将空 path 解释为不限制权限，保留既有授权结构避免改变空集语义。
        // Console 通过 commonMenus 展示原菜单快捷入口，历史常用授权不转换为原菜单权限。
        result.put("commonMenus", commonMenus);
        result.put("path", adminRoleService.getRoleRoutes(routers));
        result.put("packageNames", chamberRoutingService.getPackageNames(chamber.getPackageIds()));

        return ResponseUtil.ok(result);
    }

    /**
     * @param shId
     * @return
     * @desc Mini版商会详情 - 无需登录
     */
    @GetMapping("/detail_mini")
    public Object getMiniDetail(@RequestParam Integer shId) {
        ChamberMiniDetail miniDetail = chamberService.getMiniDetail(shId);
        // 获取公众号AppId (如果存在)
        try {
            ZpWxMpAuthorize mpAuthorize = wxOpenFansService.getMpAppIdByShId(shId, 2); // 2表示服务号
            if (mpAuthorize == null) {
                mpAuthorize = wxOpenFansService.getMpAppIdByShId(shId, 1); // 1表示订阅号
            }
            if (mpAuthorize != null) {
                miniDetail.setWxsAppid(mpAuthorize.getAppId());
            }
        } catch (Exception ignored) {
        }
        return ResponseUtil.ok(miniDetail);
    }

    @GetMapping("/get_wxacode")
    public Object getWxAcode(@RequestShId Integer tokenShId) {
        String wxacode = chamberService.getWxacode(tokenShId);
        return ResponseUtil.ok(wxacode);
    }

    @PostMapping("/update_address")
    public Object updateAddress(@RequestShId Integer tokenShId, String address) {
        TkChamber chamber = new TkChamber();
        chamber.setId(tokenShId);
        chamber.setAddress(address);
        chamberService.updateById(chamber);
        return ResponseUtil.ok();
    }

    @GetMapping("/createNewWxacode")
    public Object createNewWxAcode(@RequestShId Integer tokenShId) {
        String wxacode = chamberService.createNewWxacode(tokenShId);
        if (StringUtils.isEmpty(wxacode)) {
            return ResponseUtil.fail(-1, "获取失败");
        }

        return ResponseUtil.ok(wxacode);
    }

    @GetMapping("chamberList")
    public Object chamberList(@RequestShId Integer tokenShId, @RequestParam String chamberName) {
        List<SimpleChamberInfo> chamberInfos = chamberService.getSimpleChamberInfos(tokenShId, chamberName);
        return ResponseUtil.ok(chamberInfos);
    }

    @PostMapping("saveChamberDiscount")
    public Object saveChamberDiscount(@RequestShId Integer tokenShId, @RequestBody ZpChamberDiscount chamberDiscount) {
        chamberDiscount.setShId(tokenShId);
        chamberService.saveChamberDiscount(chamberDiscount);
        return ResponseUtil.ok();
    }

    @GetMapping("getChamberDiscount")
    @Operation(summary = "获取报名折扣配置", parameters = {
            @Parameter(name = "type", description = "优惠类型 1会员等级折扣 2任职折扣，默认1"),
    })
    public Object getChamberDiscount(@RequestShId Integer tokenShId,
                                     @RequestParam(defaultValue = "1") Integer type) {
        // 任职折扣与会员等级折扣各存一行，按类型取，保证老前端（不传 type）行为不变
        return ResponseUtil.ok(type == 2
                ? chamberService.getOfferChamberDiscount(tokenShId) : chamberService.getChamberDiscount(tokenShId));
    }

    @GetMapping("version")
    public Object version(@RequestShId Integer tokenShId) {
        ZpChamberVersion version = chamberService.getVersion(tokenShId);
        return ResponseUtil.ok(version);
    }

    @GetMapping("contact/detail")
    public Object contactDetail(@RequestShId Integer tokenShId) {
        ZpChamberContact chamberContact = chamberService.getContactDetail(tokenShId);
        return ResponseUtil.ok(chamberContact);
    }

    @PostMapping("updateContact")
    public Object updateContact(@RequestShId Integer tokenShId, ZpChamberContact contact) {
        // zp_chamber_contact.id 即租户 id
        contact.setId(tokenShId);
        chamberService.updateContact(contact);
        return ResponseUtil.ok();
    }

    @GetMapping("payInfo")
    public Object payInfo(@RequestShId Integer tokenShId, Integer type) {
        if (type != null) {
            TkPayMch payMch = payMchService.getByShId(tokenShId, type);
            if (payMch != null) {
                payMch.setCertUpload(StringUtils.isNotBlank(payMch.getPayCert()));
                payMch.setPayCert(null);
                payMch.setMchKey(StrUtil.hide(payMch.getMchKey(), 0, 100));
            }
            return ResponseUtil.ok(payMch);
        } else {
            List<TkPayMch> mchList = payMchService.getByShId(tokenShId);
            mchList.forEach(e -> {
                e.setCertUpload(StringUtils.isNotBlank(e.getPayCert()));
                e.setMchKey(StrUtil.hide(e.getMchKey(), 0, 100));
                e.setPayCert(null);
            });
            return ResponseUtil.ok(mchList);
        }
    }

    @GetMapping("getMBPayInfo")
    public Object getMbPayInfo(@RequestShId Integer tokenShId) {
        MallBookPayMchVo mchVo = payMchService.getMBPayInfo(tokenShId);
        return ResponseUtil.ok(mchVo);
    }

    @GetMapping("getCorporateAccount")
    public Object getCorporateAccount(@RequestShId Integer tokenShId) {
        List<ZpCorporateAccount> corporateAccount = payMchService.getCorporateAccount(tokenShId);
        return ResponseUtil.ok(corporateAccount);
    }

    @PostMapping("updateBaseConfig")
    public Object updateBaseInfo(@RequestShId Integer tokenShId, @Validated ChamberBaseConfig baseInfo){
        baseInfo.setShId(tokenShId);
        chamberService.updateBaseConfig(baseInfo);
        return ResponseUtil.ok();
    }

    @PostMapping("getBaseInfo")
    public Object getBaseInfo(@RequestShId Integer tokenShId){
        ChamberBaseConfig baseInfo = chamberService.getBaseInfo(tokenShId);
        return ResponseUtil.ok(baseInfo);
    }
}
