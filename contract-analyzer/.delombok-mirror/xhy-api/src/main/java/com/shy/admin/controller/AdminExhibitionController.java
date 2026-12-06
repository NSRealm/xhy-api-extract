package com.shy.admin.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.itfc.ListView;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyProduct;
import com.shy.db.entity.ZpExhibition;
import com.shy.db.entity.ZpExhibitionCompanyShow;
import com.shy.common.util.Valid;
import com.shy.db.service.CompanyService;
import com.shy.db.service.ExhibitionService;
import com.shy.db.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
@RestController
@RequestMapping("/admin/exhibition")
@Tag(name= "展会api")
public class AdminExhibitionController {

    @Autowired
    private ExhibitionService exhibitionService;
    @Resource
    private CompanyService companyService;
    @Resource
    private ProductService productService;

    @JsonView({ZpExhibition.ListView.class})
    @Operation(summary="展会列表")
    @GetMapping("list")
    public Object list(@RequestShId Integer shId, Boolean publishStatus,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        PageHelper.startPage(page, size);
        List<ZpExhibition> list = exhibitionService.getList(shId, publishStatus);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="创建展会")
    @PostMapping("create")
    public Object create(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) ZpExhibition exhibition) {
        // 新建展会归属登录租户，忽略请求体传入的 shId
        exhibition.setShId(shId);
        exhibitionService.insert(exhibition);
        return ResponseUtil.ok(exhibition.getId());
    }

    @Operation(summary="编辑展会")
    @PostMapping("update")
    public Object update(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) ZpExhibition exhibition) {
        // 编辑前按 id + 登录租户校验归属
        exhibitionService.assertExhibitionTenant(exhibition.getId(), shId);
        exhibition.setShId(shId);
        exhibitionService.update(exhibition);
        return ResponseUtil.ok();
    }

    @Operation(summary="展会详情")
    @GetMapping("detail")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        ZpExhibition detail = exhibitionService.getDetail(id, shId);
        return ResponseUtil.ok(detail);
    }

    @Operation(summary="展会上下线")
    @PostMapping("online")
    public Object online(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean publishStatus) {
        exhibitionService.online(id, publishStatus, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary="展会删除")
    @PostMapping("delete")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        exhibitionService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary="将商品加入展会")
    @PostMapping("addProducts")
    public Object addProducts(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam(name = "productIds") List<Long> productIds, @RequestParam Long companyId) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        exhibitionService.addProducts(shId, exhibitionId, companyId, productIds);
        return ResponseUtil.ok();
    }

    @Operation(summary="将商品移除展会")
    @PostMapping("removeProduct")
    public Object removeProduct(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam Long productId) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        exhibitionService.removeProduct(shId, exhibitionId, productId);
        return ResponseUtil.ok();
    }

    @Operation(summary="将企业展示加入展会")
    @PostMapping("addCompanyShows")
    public Object addCompanyShows(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam(name = "companyShowIds") List<Integer> companyShowIds) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        exhibitionService.addCompanyShow(shId, exhibitionId, companyShowIds);
        return ResponseUtil.ok();
    }

    @Operation(summary="将企业展示移除展会")
    @PostMapping("removeCompanyShow")
    public Object removeCompanyShow(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam Long companyShowId) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        exhibitionService.removeCompanyShow(shId, exhibitionId, companyShowId);
        return ResponseUtil.ok();
    }

    @JsonView({ListView.class})
    @Operation(summary="某展会下的企业展示列表")
    @PostMapping("getCompanyShows")
    public Object getCompanyShows(@RequestShId Integer shId, @RequestParam Long exhibitionId,
                                  @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        PageHelper.startPage(page, size);
        List<ZpExhibitionCompanyShow> list = exhibitionService.getCompanyShows(shId, exhibitionId);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="获取所有单位")
    @GetMapping("getCompanys")
    public Object getCompanys(@RequestShId Integer shId, String companyName) {
        return ResponseUtil.ok(companyService.getByCompanyNameAndLimit(shId, companyName, 100));
    }

    @Operation(summary="获取展会已报名的所有单位")
    @GetMapping("getExhibitionCompanys")
    public Object getExhibitionCompanys(@RequestShId Integer shId, @RequestParam Long exhibitionId, String companyName) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        return ResponseUtil.ok(companyService.getByCompanyNameAndLimit(shId, companyName, 100));
    }

    @Operation(summary="获取单位下的产品")
    @GetMapping("getCompanyProducts")
    public Object getCompanyProducts(@RequestShId Integer shId, @RequestParam Long companyId) {
        List<XhyProduct> list = productService.getByCompanyId(shId, companyId);
        return ResponseUtil.ok(list);
    }

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="展会产品列表")
    @GetMapping("exhibitionProducts")
    public Object exhibitionProducts(@RequestShId Integer shId, @RequestParam Long exhibitionId, String companyName, String productName,
                                     @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {

        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        PageHelper.startPage(page, size);
        List<XhyProduct> list = exhibitionService.exhibitionProducts(shId, exhibitionId, companyName, productName);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="获取展会选中的某单位的产品")
    @GetMapping("getSelectedProducts")
    public Object getSelectedProducts(@RequestShId Integer shId, @RequestParam Long companyId, @RequestParam Long exhibitionId) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        return ResponseUtil.ok(exhibitionService.getSelectedProductIds(shId, companyId, exhibitionId));
    }

    @GetMapping("exhibitionUsers")
    @Operation(summary="展会报名人员列表")
    public Object exhibitionUsers(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam(defaultValue = "1") Integer page, String keyword,
                                  @RequestParam(defaultValue = "10") Integer size) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        Map<String, Object> map = exhibitionService.getExhibitionUsers(exhibitionId, keyword, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("exportUsers")
    @Operation(summary="报名人员导出")
    public Object exportUsers(@RequestShId Integer shId, @RequestParam Long exhibitionId) {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        String url = exhibitionService.exportUsers(exhibitionId);
        return ResponseUtil.ok(url);
    }

    @PostMapping("importUser")
    @Operation(summary="报名人员导入")
    public Object importUser(@RequestShId Integer shId, @RequestParam Long exhibitionId, @RequestParam MultipartFile file) throws IOException {
        exhibitionService.assertExhibitionTenant(exhibitionId, shId);
        exhibitionService.importUser(shId, exhibitionId, file);
        return ResponseUtil.ok();
    }

}
