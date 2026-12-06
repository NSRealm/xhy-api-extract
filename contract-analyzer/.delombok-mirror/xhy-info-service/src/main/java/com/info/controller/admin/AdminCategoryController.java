package com.info.controller.admin;

import com.info.entity.bo.XhyCategoryBo;
import com.info.enums.CategoryEnum;
import com.info.service.CategoryService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.AuthContext;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/${application.prefix}/category")
@Tag(name= "栏目api")
public class AdminCategoryController {

    @Resource
    private CategoryService categoryService;

    @GetMapping("moduleList")
    @Operation(summary = "功能模块列表")
    public Object moduleList(@RequestShId Integer shId){
        return ResponseUtil.ok(categoryService.getModuleList(shId));
    }

    @GetMapping("articleCategories")
    @Operation(summary = "新闻栏目列表")
    public Object articleCategories(@RequestShId Integer shId,@RequestParam(defaultValue = "0")Integer branchId){
        return ResponseUtil.ok(categoryService.getArticleCategories(shId, branchId));
    }

    @GetMapping("/parent_list")
    @Operation(summary = "获取子栏目列表")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer parentSn, @RequestParam(defaultValue = "0") Integer branchId,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "100") Integer limit,
                          @RequestParam(defaultValue = "1") Integer type, Integer isList) {
        Map<String, Object> map = categoryService.getList(shId, parentSn, page, limit, branchId, type, isList, null);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/branchCategory")
    @Operation(summary = "获取分会可用栏目")
    public Object branchCategory(@RequestShId Integer shId, @RequestParam Integer branchId) {
        return ResponseUtil.ok(categoryService.getBranchCategory(shId, branchId, null));
    }

    @GetMapping("/categoryList")
    @Operation(summary = "获取栏目树")
    public Object getCategoryList(@RequestParam(required = false) Integer shId,
                                  @RequestParam(defaultValue = "0") Integer branchId,
                                  @RequestParam(defaultValue = "true") Boolean noSingleArticle,
                                  @RequestParam(defaultValue = "true") Boolean online,
                                  @RequestParam(defaultValue = "0") Integer parentSn,
                                  @RequestParam(defaultValue = "1") Integer type) {
        // 该接口在 dep 的免鉴权白名单里（网站搬迁时由 prod 无登录态调用），没有登录身份时只能用入参 shId；
        // 一旦有登录身份（console 管理端）则强制以令牌租户为准，避免伪造 shId 读到别家协会的栏目树
        Integer loginShId = AuthContext.current().getShId();
        if (loginShId != null && loginShId > 0) {
            shId = loginShId;
        }
        AssertUtils.notNull(shId, "租户id");
        List<XhyCategoryBo> list = categoryService.getCategoryTreeByParentSn(shId, parentSn, branchId,
                noSingleArticle, false, null, type, online);
        //parentSn为0展示所有的栏目，此时需要过滤部分特殊的栏目
        if (parentSn == 0) {
            // 如果是在获取type为2在线课堂的栏目树 就不过滤掉没有子栏目的栏目列表
            list.removeIf(e -> (!Objects.equals(type, 2) && e.getIsList() == 2 && e.getList() == null) ||
                    (e.getIsExtend() == 0 && !CategoryEnum.defaultColumnSet().contains(e.getCategorySn())));

            list.forEach(e -> {
                if (e.getList() != null) {
                    e.getList().removeIf(s -> CategoryEnum.specialColumnSet2().contains(s.getCategorySn()));
                }
            });
        }
        return ResponseUtil.ok(list);
    }

    /**
     * @desc 根据id查看
     */
    @GetMapping("/{id}/detail")
    @Operation(summary = "栏目详情")
    public Object getDetail(@RequestShId Integer shId, @PathVariable(value = "id") Integer id) {
        return ResponseUtil.ok(categoryService.getDetail(shId, id));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除自定义栏目")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer id) {
        categoryService.delete(shId, id);
        return ResponseUtil.ok();
    }


    /**
     * 修改栏目
     */
    @PostMapping("/update")
    @Operation(summary = "编辑栏目")
    public Object update(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyCategoryBo category) {
        // 租户取登录态，覆盖请求体里的 shId
        category.setShId(shId);
        categoryService.update(category);
        return ResponseUtil.ok(category);
    }

    /**
     * 添加栏目
     */
    @PostMapping("/add")
    @Operation(summary = "添加自定义栏目")
    public Object add(@RequestShId Integer shId, @Validated(Valid.Create.class) @RequestBody XhyCategoryBo category) {
        // 租户取登录态，覆盖请求体里的 shId
        category.setShId(shId);
        XhyCategoryBo res = categoryService.add(category);
        return ResponseUtil.ok(res);
    }


    @PostMapping("/online")
    @Operation(summary = "上线栏目")
    public Object publish(@RequestShId Integer shId, @RequestParam Integer id) {
        int num = categoryService.online(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/downLine")
    @Operation(summary = "下线栏目")
    public Object downLine(@RequestShId Integer shId, @RequestParam Integer id) {
        categoryService.downLine(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "调整栏目排序")
    public Object move(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder){
        categoryService.move(shId, id, sortOrder);
        return ResponseUtil.ok();
    }

}
