package com.shy.superAdmin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.ImportExpertJson;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.*;
import com.shy.superAdmin.service.SuperExceptionLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/superAdmin/supportTool")
@Tag(name = "技术支持工具api")
public class SuperSupportToolController {

    @Autowired
    private SupportToolService supportToolService;
    @Autowired
    private CertService certService;
    @Resource
    private WxOpenApiService wxOpenApiService;
    @Autowired
    private SuperExceptionLogService superExceptionLogService;

    /**
     * 批量添加业务域名（须传 webDomain，带 http/https）
     */
    @PostMapping("batchAddWebDomain")
    @Idempotent
    public Object batchAddWebDomain(@RequestParam String webDomain) {
        if (StringUtils.isBlank(webDomain)) {
            return ResponseUtil.fail(443, "webDomain 不能为空");
        }
        List<Integer> failIds = wxOpenApiService.batchAddMiniProgramWebViewDomains(webDomain);
        return ResponseUtil.ok(failIds);
    }

    /**
     * 批量 add 已授权小程序的服务器域名，domains 必填（逗号分隔，带 http/https）。
     */
    @PostMapping("batchAddServerDomain")
    @Operation(summary = "批量添加小程序服务器域名")
    public Object batchAddServerDomain(@RequestParam String domains) {
        if (StringUtils.isBlank(domains)) {
            return ResponseUtil.fail(443, "domains 不能为空");
        }
        List<Integer> failIds = wxOpenApiService.batchAddMiniProgramServerDomains(domains);
        return ResponseUtil.ok(failIds);
    }

    @GetMapping("exceptionLogDetail")
    @Operation(summary = "根据 traceId 查询异常日志")
    public Object exceptionLogDetail(@RequestParam Long id, @RequestUser Long userId) {
        return ResponseUtil.ok(superExceptionLogService.detail(userId, id));
    }

    /**
     * 异常日志分页列表（只读）
     * <p>
     * 鉴权、分页、时间窗护栏（默认近 7 天、跨度上限 31 天、单页上限 100 条）与协会名回填都在 Service，
     * 这里只做参数接收与响应包装。
     * 注意入参 {@code userId} 是「被查日志的归属用户」过滤条件，{@code operatorUserId} 是当前登录超管，两者含义不同。
     */
    @GetMapping("exceptionLogList")
    @Operation(summary = "异常日志分页列表")
    public Object exceptionLogList(Date startTime, Date endTime, String exceptionType,
                                   Integer shId, Long userId, Long traceId,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "20") Integer limit,
                                   @RequestUser Long operatorUserId) {
        return ResponseUtil.ok(superExceptionLogService.pageList(operatorUserId, startTime, endTime,
                exceptionType, shId, userId, traceId, page, limit));
    }

    @PostMapping("importExpertFormAnswerJson")
    @Operation(summary = "通过json导入专家信息")
    public Object importExpertFormAnswerJson(@RequestBody ImportExpertJson expertJson) {
        supportToolService.importExpertFormAnswerJson(expertJson.getShId(), expertJson.getFormAnswerJson());
        return ResponseUtil.ok();
    }

    @GetMapping("attachFields")
    @Operation(summary = "获取附件类型的字段列表", parameters = {
        @Parameter(name = "subjectType",description = "导入的主体类型 24 会员信息 25 单位信息 26 个人信息 28专家信息")
    })
    public Object attachFields(@RequestParam Integer shId, @RequestParam Integer subjectType) {
        List<XhyFormField> formFields = supportToolService.attachFields(shId, subjectType);
        return ResponseUtil.ok(formFields);
    }

    @PostMapping("uploadAttach")
    @Operation(summary = "上传某个字段的附件")
    public Object uploadAttach(@RequestPart MultipartFile file, @RequestParam Integer shId,@RequestUser(false) Long userId,
                               @RequestParam Long fieldId) throws IOException {
        List<String> fileNames = supportToolService.uploadAttach(shId, fieldId, file.getInputStream(), userId);
        return ResponseUtil.ok(fileNames);
    }

    @GetMapping("checkMobileRepeat")
    @Operation(summary = "获取某个协会重复的手机号数据")
    public Object checkMobileRepeat(@RequestParam Integer shId) {
        List<String> mobileRepeat = supportToolService.checkMobileRepeat(shId);
        return ResponseUtil.ok(mobileRepeat);
    }

    @GetMapping("certTemplates")
    @Operation(summary = "获取某协会下所有证书模板", parameters = {
        @Parameter(name = "shId", description = "协会ID"),
        @Parameter(name = "type", description = "证书类型，可选"),
        @Parameter(name = "keyword", description = "证书名称关键字，可选")
    })
    public Object getCertTemplates(@RequestParam Integer shId,
                                   @RequestParam(required = false) Integer type,
                                   @RequestParam(required = false) String keyword) {
        return ResponseUtil.ok(certService.getCertByShId(shId, type, keyword));
    }

    @GetMapping("certFields")
    @Operation(summary = "获取证书模板字段", parameters = {
        @Parameter(name = "shId", description = "协会ID"),
        @Parameter(name = "type", description = "证书类型，可选"),
        @Parameter(name = "keyword", description = "证书名称关键字，可选")
    })
    public Object getCertFields(@RequestParam Integer shId,@RequestParam Long formId) {
        return ResponseUtil.ok(supportToolService.attachFields(shId, formId));
    }

    @PostMapping("uploadCertAttach")
    @Operation(summary = "上传证书附件", parameters = {
            @Parameter(name="importFormat",description = "username,idCard,companyName,certNo")
    })
    public Object uploadCertAttach(@RequestPart MultipartFile file, @RequestParam Integer shId,@RequestUser(false) Long userId,
                               @RequestParam String importFormat, @RequestParam Long fieldId, @RequestParam Integer certId) throws IOException {
        List<String> fileNames = supportToolService.uploadCertAttach(shId, fieldId, file.getInputStream(), certId, userId, importFormat);
        return ResponseUtil.ok(fileNames);
    }

    @PostMapping("fixPayStatus")
    @Operation(summary = "修正订单支付状态，用户回调失败后的补救", parameters = {
            @Parameter(name="payId",description = "订单id")
    })
    @Idempotent
    public Object fixPayStatus(@RequestParam Integer payId, String outTradNo, @RequestUser Long userId) {
        supportToolService.fixPayStatus(payId, outTradNo, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("transBranchMemberJob2Chamber")
    @Operation(summary = "迁移分支机构的会员的会籍到总会，同时保留管理机构的id", parameters = {
    })
    public Object transBranchMemberJob2Chamber(@RequestParam Integer shId, @RequestParam Integer branchId) {
        supportToolService.transBranchMemberJob2Chamber(shId, branchId);
        return ResponseUtil.ok();
    }

    @PostMapping("transBranchMemberJob2Offer")
    @Operation(summary = "迁移分支机构的会员的会籍到任职", parameters = {
    })
    public Object transBranchMemberJob2Offer(@RequestParam Integer shId, @RequestParam Integer branchId,@RequestParam Integer memberType,
                                             @RequestParam Integer sourceType, @RequestParam Boolean keepBranchAsManager) {
        String info = supportToolService.transBranchMemberJob2Offer(shId, branchId, memberType, keepBranchAsManager, sourceType);
        return ResponseUtil.ok(info);
    }

    @PostMapping("copyChamberData")
    public Object tmpChamberData(@RequestParam Integer sourceShId, @RequestParam Integer destShId, @RequestParam Integer bit) {
        supportToolService.copyChamberData(sourceShId, destShId, bit);
        return ResponseUtil.ok();
    }

}
