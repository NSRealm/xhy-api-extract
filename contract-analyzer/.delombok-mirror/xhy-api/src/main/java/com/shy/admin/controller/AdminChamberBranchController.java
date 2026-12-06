package com.shy.admin.controller;


import com.shy.admin.aop.AdminPerm;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.service.ChamberBranchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/chamber_branch")
@Tag(name= "分支机构api接口")
public class AdminChamberBranchController {

    @Resource
    private ChamberBranchService chamberBranchService;

    @GetMapping("/list")
    @Operation(summary = "获取分支机构列表，无分页")
    public Object getList(@RequestShId Integer shId, Integer branchType, Integer tagId, String branchName) {
        Map<String, Object> map = chamberBranchService.getList(shId, branchType, tagId, branchName);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/listWithOutSettledChamber")
    @Operation(summary = "获取不包含入驻商会的分支机构列表，分页")
    public Object getListWithOutSettledChamber(@RequestShId Integer shId, Integer branchType, Integer tagId, String branchName,
                                               @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = chamberBranchService.getListWithOutSettledChamber(shId, branchType, tagId, branchName, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/settleList")
    @Operation(summary = "获取入驻商会的列表，分页")
    public Object getSettleList(@RequestShId Integer shId, String branchName,
                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = chamberBranchService.getSettleList(shId, branchName, page, size);

        return ResponseUtil.ok(map);
    }

    @PostMapping("/update")
    @AdminPerm("orgSetting.edit")
    @Operation(summary = "修改分支机构")
    @Idempotent
    public Object update(@RequestShId Integer shId, @Validated TkChamberBranch branch) {
        if (branch.getId() == null) {
            return ResponseUtil.badArgument();
        }

        branch.setShId(shId);
        chamberBranchService.update(branch, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/detail")
    @Operation(summary = "获取分支机构详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "false") Boolean needTag) {
        return ResponseUtil.ok(chamberBranchService.detail(id, needTag, shId));
    }

    @GetMapping("/committeeHomeCode")
    @Operation(summary = "生成专委会主页码，扫码打开该专委会小程序主页")
    public Object committeeHomeCode(@RequestShId Integer shId, @RequestParam Integer branchId,
                                    @LoginInfo XhyPrincipal principal) {
        // 租户取登录令牌，出码前由 service 再校验机构归属
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        return ResponseUtil.ok(chamberBranchService.getCommitteeHomeCode(shId, branchId, adminBranch));
    }

    @PostMapping("/add")
    @AdminPerm("orgSetting.edit")
    @Operation(summary = "添加分支机构")
    public Object add(@RequestShId Integer shId, @Validated TkChamberBranch branch) {
        branch.setShId(shId);
        chamberBranchService.insert(branch, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除分支机构")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer id) {
        chamberBranchService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary="上下移",parameters = {
            @Parameter(name = "upDown", description = "1 上移 -1下移")
    })
    public Object move(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "1") Integer sortOrder) {
        chamberBranchService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/upline")
    @Operation(summary = "分支机构上/下线（撤销对外展示/恢复）")
    public Object upline(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer upline) {
        chamberBranchService.setUpline(id, upline, shId);
        return ResponseUtil.ok();
    }

}
