package com.declare.controller;

import com.declare.entity.dto.CompanySummarySubmitDto;
import com.declare.service.DeclareCompanySummaryService;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 【mmsApi】项目申报-单位审核汇总表
 *
 * @since 2026-11-25
 */
@RestController
@RequestMapping("/mms/declaration/companySummary")
@Tag(name = "【mmsApi】项目申报-单位审核汇总表")
public class MmsDeclareCompanySummaryController {

    @Resource
    private DeclareCompanySummaryService companySummaryService;

    @GetMapping("/config")
    @Operation(summary = "取本单位在各单位审核环节的汇总表配置与提交状态")
    public Object config(@RequestShId Integer shId,
                         @RequestParam Long declarationId,
                         @RequestParam(required = false) Long companyId,
                         @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(companySummaryService.config(shId, declarationId, resolveCompanyId(principal, companyId)));
    }

    @GetMapping("/download")
    @Operation(summary = "按模版和当前数据生成汇总表并下载")
    public Object download(@RequestShId Integer shId,
                           @RequestParam Long declarationId,
                           @RequestParam Long nodeId,
                           @RequestParam(required = false) Integer reviewStatus,
                           @RequestParam(required = false) Integer auditedStatus,
                           @RequestParam(required = false) Long companyId,
                           @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(companySummaryService.downloadWord(shId, declarationId, nodeId,
                resolveCompanyId(principal, companyId), reviewStatus, auditedStatus));
    }

    @PostMapping("/submit")
    @Operation(summary = "提交（覆盖）盖章汇总表")
    public Object submit(@RequestShId Integer shId,
                         @RequestBody CompanySummarySubmitDto dto,
                         @LoginInfo XhyPrincipal principal) {
        AssertUtils.error(dto == null, "参数错误：未提交任何内容");
        Long companyId = resolveCompanyId(principal, dto.getCompanyId());
        companySummaryService.submit(shId, dto.getDeclarationId(), dto.getNodeId(), companyId,
                dto.getFileName(), dto.getFileUrl(),
                principal == null ? null : principal.getId(),
                principal == null ? null : principal.getUsername());
        return ResponseUtil.ok(true);
    }

    /**
     * 汇总表归属哪个单位：登录态带单位时以登录态为准（忽略前端传值）；
     * MMS 存在「管理员账号不属于会员行」的登录方式，令牌里 companyId 为 0，此时回退用前端传的单位。
     */
    private Long resolveCompanyId(XhyPrincipal principal, Long requestCompanyId) {
        Long tokenCompanyId = principal == null ? null : principal.getCompanyId();
        if (tokenCompanyId != null && tokenCompanyId > 0) {
            return tokenCompanyId;
        }
        if (requestCompanyId != null && requestCompanyId > 0) {
            return requestCompanyId;
        }
        throw new BizException("没有单位信息，无法操作汇总表");
    }

}
