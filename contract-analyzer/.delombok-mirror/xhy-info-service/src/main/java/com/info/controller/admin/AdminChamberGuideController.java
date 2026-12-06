package com.info.controller.admin;

import com.info.entity.bo.XhyArticleBo;
import com.info.enums.CategoryEnum;
import com.info.service.ArticleGuideService;
import com.info.service.ArticleService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("/admin/${application.prefix}/chamber_guide")
@Tag(name = "协会简介管理")
public class AdminChamberGuideController {

    @Resource
    private ArticleService articleService;
    @Resource
    private ArticleGuideService articleGuideService;

    /**
     * @param shId
     * @param
     * @param
     * @return
     * @desc 分页查询【商会简介】列表
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询【协会简介】列表", parameters = {})
    public Object getChamberGuideList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        Map<String, Object> map = articleGuideService.getList(shId, branchId, CategoryEnum.CHAMBER_GUIDE.getCategorySn());
        return ResponseUtil.ok(map);
    }

    @GetMapping("getDetailByCategorySn")
    @Operation(summary = "通过栏目获取详情")
    public Object getDetailByCategorySn(@RequestShId Integer shId, @RequestParam Integer categorySn, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(articleService.getDetailByCategorySn(shId, categorySn, branchId));
    }

    /**
     * @param id
     * @return
     * @desc 【商会简介】查看详情
     */
    @GetMapping("/{id}/detail")
    @Operation(summary = "【商会简介】查看详情")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, false, false));
    }


    /**
     * @return
     * @desc 【商会简介】添加
     */
    @PostMapping("/add")
    @Operation(summary = "【商会简介】添加")
    @Idempotent
    public Object addChamberGuide(@RequestShId Integer shId, XhyArticleBo guide, HttpServletRequest request) {
        // 租户取登录态，覆盖请求体里的 shId
        guide.setShId(shId);
        return ResponseUtil.ok(articleGuideService.insertGuide(guide, request));
    }


    @PostMapping("/update")
    @Operation(summary = "【商会简介】修改")
    public Object update(@RequestShId Integer shId, XhyArticleBo guide) {
        // 租户取登录态，覆盖请求体里的 shId
        guide.setShId(shId);
        if (guide.getId() == null) {
            return ResponseUtil.badArgument();
        }
        if (guide.getBranchId() == null) {
            guide.setBranchId(0);
        }

        articleGuideService.update(guide);
        return ResponseUtil.ok();
    }


    /**
     * @param shId
     * @return
     * @desc 删除
     */
    @PostMapping("delete")
    @Operation(summary = "删除【商会简介】")
    public Object delete(@RequestParam Integer categoryId, @RequestShId Integer shId) {
        articleGuideService.delete(shId, categoryId);
        return ResponseUtil.ok();
    }


    @PostMapping("/online")
    @Operation(summary = "上线【商会简介】")
    public Object online(@RequestParam Integer id, @RequestShId Integer shId,@RequestParam(defaultValue = "1") Integer publishStatus) {
        articleGuideService.online(id, shId, publishStatus);
        return ResponseUtil.ok();
    }

}
