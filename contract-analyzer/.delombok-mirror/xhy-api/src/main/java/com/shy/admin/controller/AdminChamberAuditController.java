package com.shy.admin.controller;


import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpChamberAudit;
import com.shy.db.service.ChamberAuditService;
import com.shy.db.service.MemberDataImportService;
import com.shy.db.service.MemberService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

/**
 * @author Administrator
 */
@RestController
@RequestMapping("/admin/chamber_audit")
@Tag(name= "入驻商会管理")
public class AdminChamberAuditController {

    public static final String MOBILE = "mobile";
    public static final String COMPANY_NAME = "company_name";
    public static final String USERNAME = "username";

    @Autowired
    private ChamberAuditService auditService;
    @Autowired
    private MemberDataImportService memberDataImportService;
    @Autowired
    private MemberService memberService;

    /**
     * 获取商会审核列表
     *
     * @return
     */
    @GetMapping("GetChamberAuditList")
    @Operation(summary="获取审核列表")
    public Object getChamberAuditList(@RequestShId Integer shId, Integer status, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = auditService.getChamberAuditList(status, shId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("audit")
    @Operation(summary="审核status -1未通过 0未审核 1审核通过")
    @Idempotent(uniqSufIdx = {0})
    public Object audit(Long auditId, Integer status, String classificationIds, String chamberTags, String branchClass,
                        @RequestShId Integer shId) {
        auditService.audit(auditId, status, classificationIds, chamberTags, branchClass, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    @Operation(summary="获取审核详情")
    public Object detail(@RequestShId Integer shId, Long id) {
        ZpChamberAudit chamberAudit = auditService.detail(id, shId);
        return ResponseUtil.ok(chamberAudit);
    }

    @GetMapping("userList")
    @Operation(summary="获取入驻企业列表")
    public Object userList(@RequestShId Integer shId, Integer branchId, @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer limit, String keyword, @RequestParam(defaultValue = USERNAME) String field) {
        if (StringUtils.isNotBlank(field) && !Arrays.asList(USERNAME, MOBILE, COMPANY_NAME).contains(field)) {
            return ResponseUtil.fail(456, "搜索条件不合法!");
        }
        Map<String, Object> map = memberService.getSettleUserList(shId, branchId, page, limit, keyword, field);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/import")
    @Operation(summary="导入入驻企业")
    public Object importUser(@RequestShId Integer shId, @RequestParam Integer branchId,
                             @RequestParam String filePath) {
        Map<String, Object> map = memberDataImportService.fileImport(filePath, shId, branchId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/import_preview")
    @Operation(summary="预览导入入驻企业")
    public Object preview(@RequestShId Integer shId, @RequestParam Integer branchId, @RequestParam(defaultValue = "3") Integer startRow,
                          @RequestParam("file") MultipartFile file) throws IOException, IllegalAccessException {
        Map<String, Object> map = memberDataImportService.fileImportPreview(file, shId, branchId, startRow, 2);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/addUser")
    @AdminOperateLog(AdminOperateEnum.ADD_MEMBER)
    @Operation(summary="添加入驻企业")
    @Idempotent
    public Object add(@OperateLogParam @RequestBody @Validated MemberFullInfoDto memberDetail) {
        memberDetail.setIsSettle(true);
        Long memberId = memberService.createMember(memberDetail);
        return ResponseUtil.ok(memberId);
    }

    @PostMapping("/updateUser")
    @Operation(summary="修改入驻企业")
    @Idempotent
    public Object updateAndBranch(@OperateLogParam @RequestBody @Validated MemberFullInfoDto memberDetail) {
        memberDetail.setIsSettle(true);
        memberService.updateMemberInfo(memberDetail, OpEnum.SYSTEM_ADMIN.getCode());
        return ResponseUtil.ok();
    }

}
