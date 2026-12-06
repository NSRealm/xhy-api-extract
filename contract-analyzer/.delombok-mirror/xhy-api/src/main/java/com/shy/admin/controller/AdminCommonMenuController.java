package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ChamberCommonMenuService;
import com.shy.db.vo.CommonMenuConfigVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/admin/commonMenu")
public class AdminCommonMenuController {
    @Autowired
    private ChamberCommonMenuService commonMenuService;

    /** 读取本协会清单，候选范围按协会产品能力而非个人原菜单授权计算。 */
    @GetMapping("/config")
    public Object getConfig(@RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
        if (!canConfigure(principal)) {
            return ResponseUtil.noResource();
        }
        return ResponseUtil.ok(commonMenuService.getConfig(shId));
    }

    /** 全量替换清单；空数组合法，不自动授予任何角色。 */
    @PostMapping("/config")
    public Object saveConfig(@RequestBody CommonMenuConfigVo.SaveRequest request, @RequestShId Integer shId,
                             @LoginInfo XhyPrincipal principal) {
        // 保存请求里的 shId 不再作为租户依据，统一使用登录令牌
        if (request == null || request.getRouteIds() == null) {
            return ResponseUtil.badArgument();
        }
        if (!canConfigure(principal)) {
            return ResponseUtil.noResource();
        }
        return ResponseUtil.ok(commonMenuService.saveConfig(shId, request.getRouteIds()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public Object invalidRequest() {
        return ResponseUtil.badArgument();
    }

    private boolean canConfigure(XhyPrincipal principal) {
        return principal != null && principal.getPrincipalType() == 1
                && principal.getShId() != null && principal.getShId() > 0
                && principal.getAdminBranch() == 0
                && principal.getIsAdmin() > 1;
    }
}
