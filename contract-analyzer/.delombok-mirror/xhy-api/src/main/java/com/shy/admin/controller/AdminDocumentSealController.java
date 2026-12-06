package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.AsignAuthUrlDto;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.service.DocumentSealManageService;
import com.shy.db.service.DocumentSealService;
import com.shy.db.vo.AsignAuthInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 公文管理-爱签授权认证 / 印章 / 盖章接口。薄层，只做参数校验 + 调 Service + 包响应。
 */
@RestController
@RequestMapping("/admin/document/seal")
@Tag(name = "公文管理-印章")
public class AdminDocumentSealController {

    @Resource
    private DocumentAsignAuthService documentAsignAuthService;
    @Resource
    private DocumentSealManageService documentSealManageService;
    @Resource
    private DocumentSealService documentSealService;

    @GetMapping("/authInfo")
    @Operation(summary = "爱签授权信息（企业名/经办人/到期实时查爱签）")
    public Object authInfo(@LoginInfo XhyPrincipal principal, String companyName) {
        AsignAuthInfoVo vo = documentAsignAuthService.getAuthInfo(principal.getShId(), principal.getUserId(),
                companyName);
        // 查回来的企业名顺手收敛到本地：写库必须放在读方法外面（读前缀方法会被路由到读库）
        documentAsignAuthService.saveAsignCompanyName(principal.getShId(), vo.getAsignCompanyName());
        return ResponseUtil.ok(vo);
    }

    @PostMapping("/authUrl")
    @Operation(summary = "取爱签认证链接")
    public Object authUrl(@LoginInfo XhyPrincipal principal, @RequestBody AsignAuthUrlDto dto) {
        // 这里只取链接，**不落库企业名**：名称还没被爱签确认（可能填错/中途放弃），
        // 提前写会覆盖掉已确认的名字，反而让后续反查用一个假名字。落库时机只在回调/同步/进页面收敛。
        return ResponseUtil.ok(documentAsignAuthService.getAuthUrl(principal.getShId(), principal.getUserId(), dto));
    }

    @PostMapping("/authSync")
    @Operation(summary = "兜底同步认证信息（回调没到时手动刷新）")
    public Object authSync(@LoginInfo XhyPrincipal principal, String companyName) {
        return ResponseUtil.ok(documentAsignAuthService.updateAuthSync(principal.getShId(), principal.getUserId(),
                companyName));
    }

    @GetMapping("/list")
    @Operation(summary = "印章列表（实时查爱签 + 模板引用计数）")
    public Object list(@LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(documentSealManageService.getSealList(principal.getShId(), principal.getUserId()));
    }

    @PostMapping("/upload")
    @Operation(summary = "上传印章（png 200×200 ≤1MB）")
    public Object upload(@LoginInfo XhyPrincipal principal,
                         @RequestPart MultipartFile file,
                         @RequestParam String sealName) {
        String asignSealId = documentSealManageService.saveSealUpload(principal.getShId(),
                principal.getUserId(), sealName, file);
        Map<String, Object> result = new HashMap<>(2);
        result.put("asignSealId", asignSealId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/remove")
    @Operation(summary = "删除印章（被模板引用时拒绝）")
    public Object remove(@LoginInfo XhyPrincipal principal, @RequestParam String asignSealId) {
        documentSealManageService.removeSeal(principal.getShId(), principal.getUserId(), asignSealId);
        return ResponseUtil.ok();
    }

    @PostMapping("/submit")
    @Operation(summary = "发起/重新盖章（异步立即返回）")
    @Idempotent
    public Object submit(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        documentSealService.updateSealSubmit(principal.getShId(), principal.getUserId(), id);
        return ResponseUtil.ok();
    }
}
