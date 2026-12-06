package com.shy.wx.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.itfc.ListView;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyProduct;
import com.shy.db.entity.ZpExhibition;
import com.shy.db.entity.ZpExhibitionCompanyShow;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.ExhibitionService;
import com.shy.db.service.LoginService;
import com.shy.db.service.ProductService;
import com.shy.db.vo.ExhibitionActivityVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/7
 */
@RestController
@RequestMapping("${minaCp.name}/exhibition")
@Tag(name= "展会小程序api")
public class WxExhibitionController {

    @Resource
    private ExhibitionService exhibitionService;
    @Resource
    private LoginService loginService;

    @Operation(summary="展会详情")
    @GetMapping("detail")
    public Object detail(@RequestParam Long id, @RequestParam(defaultValue = "") String openId, @RequestParam Integer shId) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        ZpExhibition detail = exhibitionService.getDetail(id, login);
        return ResponseUtil.ok(detail);
    }

    @Operation(summary="展会活动")
    @GetMapping("getActivitys")
    public Object getActivitys(@RequestParam Integer shId, @RequestParam Long id) {
        List<ExhibitionActivityVo> list = exhibitionService.getActivitys(shId, id);
        return ResponseUtil.ok(list);
    }

    @Operation(summary="展会产品展示")
    @GetMapping("getProducts")
    public Object getProducts(@RequestParam Integer shId, @RequestParam Long id) {
        List<XhyProduct> list = exhibitionService.getShowProducts(shId, id);
        return ResponseUtil.ok(list);
    }

    @JsonView({ListView.class})
    @Operation(summary="某展会下的企业展示列表")
    @PostMapping("getCompanyShows")
    public Object getCompanyShows(@RequestParam Integer shId, @RequestParam Long exhibitionId) {
        List<ZpExhibitionCompanyShow> list = exhibitionService.getCompanyShows(shId, exhibitionId);
        return ResponseUtil.ok(list);
    }

    @Operation(summary="判断当前登录人是否具有展会发布产品权限")
    @GetMapping("checkCanAddProducts")
    public Object checkCanAddProducts(@RequestParam Integer shId, @RequestUser Long myUserId, Long myMemberId, @RequestParam Long exhibitionId) {
        return ResponseUtil.ok(exhibitionService.checkCanAddProducts(shId, myUserId, myMemberId, exhibitionId));
    }

    @Operation(summary="获取展会选中的某单位的产品")
    @GetMapping("getSelectedProducts")
    public Object getSelectedProducts(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam Long exhibitionId) {
        return ResponseUtil.ok(exhibitionService.getSelectedProductIds(shId, companyId, exhibitionId));
    }

    @Operation(summary="将商品加入展会")
    @PostMapping("addProducts")
    @Idempotent
    public Object addProducts(@RequestParam Integer shId, @RequestParam Long exhibitionId, @RequestParam(name = "productIds") List<Long> productIds, @RequestParam Long companyId) {
        exhibitionService.addProducts(shId, exhibitionId, companyId, productIds);
        return ResponseUtil.ok();
    }

}
