package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.SecretariatDeptMemberSaveDto;
import com.shy.db.dto.SecretariatDeptMemberUpdateDto;
import com.shy.db.dto.SecretariatDeptSaveDto;
import com.shy.db.service.SecretariatDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 秘书处部门管理（禅道 #4063）。
 * <p>
 * 薄 Controller：只做参数校验 + 调 Service + 包响应；
 * 协会 id 取登录态，不接收前端传入的 shId（与阶段配置、专委会活动同一口径）。
 * 分页/组装/事务/引用检查全部在 {@link SecretariatDeptService}。
 * <p>
 * 入参编码与 console 侧对齐：{@code http.json(...)} 调用（add / update / member/add / member/update）
 * 收 {@code @RequestBody}；{@code http.post(...)}（delete / member/remove，表单编码）无业务入参。
 */
@RestController
@RequestMapping("/admin/secretariatDept")
@Tag(name = "秘书处部门")
public class AdminSecretariatDeptController {

    @Resource
    private SecretariatDeptService secretariatDeptService;

    @GetMapping("/list")
    @Operation(summary = "部门列表")
    public Object list(String keyword,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(secretariatDeptService.getDeptPage(principal.getShId(), keyword, page, size));
    }

    @GetMapping("/all")
    @Operation(summary = "部门清单（不分页，项目申报管理部门下拉用）")
    public Object all(@LoginInfo XhyPrincipal principal) {
        // 出参 [{id, deptName}]（服务层已按 create_time desc, id desc 排序），Controller 不做组装
        return ResponseUtil.ok(secretariatDeptService.getDeptList(principal.getShId()));
    }

    @PostMapping("/add")
    @Operation(summary = "新增部门")
    public Object add(@RequestBody @Validated SecretariatDeptSaveDto dto, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(secretariatDeptService.addDept(principal.getShId(), dto.getDeptName()));
    }

    @PostMapping("/{id}/update")
    @Operation(summary = "编辑部门名称")
    public Object update(@PathVariable("id") Long id,
                         @RequestBody @Validated SecretariatDeptSaveDto dto,
                         @LoginInfo XhyPrincipal principal) {
        secretariatDeptService.updateDeptName(principal.getShId(), id, dto.getDeptName());
        return ResponseUtil.ok();
    }

    @PostMapping("/{id}/delete")
    @Operation(summary = "删除部门")
    public Object delete(@PathVariable("id") Long id, @LoginInfo XhyPrincipal principal) {
        secretariatDeptService.deleteDept(principal.getShId(), id);
        return ResponseUtil.ok();
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "部门成员列表")
    public Object members(@PathVariable("id") Long id,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(secretariatDeptService.getMemberPage(principal.getShId(), id, page, size));
    }

    @PostMapping("/{id}/member/add")
    @Operation(summary = "添加部门成员")
    public Object addMember(@PathVariable("id") Long id,
                            @RequestBody @Validated SecretariatDeptMemberSaveDto dto,
                            @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(secretariatDeptService.addMember(principal.getShId(), id, dto.getUserId(), dto.getDeptJob()));
    }

    @PostMapping("/member/{memberId}/update")
    @Operation(summary = "编辑部门成员（仅部门职务）")
    public Object updateMember(@PathVariable("memberId") Long memberId,
                               @RequestBody @Validated SecretariatDeptMemberUpdateDto dto,
                               @LoginInfo XhyPrincipal principal) {
        secretariatDeptService.updateMemberJob(principal.getShId(), memberId, dto.getDeptJob());
        return ResponseUtil.ok();
    }

    @PostMapping("/member/{memberId}/remove")
    @Operation(summary = "移除部门成员")
    public Object removeMember(@PathVariable("memberId") Long memberId, @LoginInfo XhyPrincipal principal) {
        secretariatDeptService.deleteMember(principal.getShId(), memberId);
        return ResponseUtil.ok();
    }
}
