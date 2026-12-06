package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.FormDataImportService;
import com.shy.db.service.MemberDataImportService;
import com.shy.db.service.QuestionnaireDataImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/import_exl")
@Tag(name = "导入api")
public class AdminImportController {

    // 导入编排已按业务拆分到域：会员/任职归 member、题库归 questionnaire、表单归 form
    @Autowired
    private MemberDataImportService memberDataImportService;
    @Autowired
    private QuestionnaireDataImportService questionnaireDataImportService;
    @Autowired
    private FormDataImportService formDataImportService;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * @param shId
     */
    @GetMapping("getMemberImportExcel")
    @Operation(summary = "获取导入会员的excel模板")
    public Object getMemberImportExcel(@RequestShId Integer shId, @RequestParam Integer memberType) {
        String excel = memberDataImportService.getMemberImportExcel(shId, memberType);
        return ResponseUtil.ok(excel);
    }

    @PostMapping("/offerPreview")
    @Operation(summary = "预览导入任职")
    public Object offerPreview(@RequestShId Integer shId, @RequestParam Integer linkType, @RequestParam(defaultValue = "2") Integer startRow,
                               @RequestPart("file") MultipartFile file) throws IOException {
        Map<String, Object> map = memberDataImportService.offerPreview(file, shId, startRow, linkType);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/offerImport")
    @Operation(summary = "导入任职")
    public Object offerImport(@RequestShId Integer shId, @RequestParam String filePath) {
        String key = Constants.CONTRIBUTE_LOCK + ":OFFER_IMPORT:" + shId;
        if (!redisUtil.tryLock(key, 180000)) {
            return ResponseUtil.fail(456, "系统处理中，请稍后再试！");
        }
        try {
            int offerImport = memberDataImportService.offerImport(filePath, shId);
            return ResponseUtil.ok(offerImport);
        }finally {
            redisUtil.del(key);
        }
    }

    @PostMapping("/import_preview")
    @Operation(summary = "预览导入会员")
    public Object preview(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId,@RequestParam Integer memberType,
                          @RequestParam(defaultValue = "2") Integer startRow, @RequestPart("file") MultipartFile file)
            throws IOException, IllegalAccessException {
        Map<String, Object> map = memberDataImportService.fileImportPreview(file, shId, branchId, startRow, memberType);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/import")
    @Operation(summary = "导入会员")
    public Object importUser(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                             @RequestParam String filePath) {
        String key = Constants.CONTRIBUTE_LOCK + ":MEMBER_IMPORT:" + shId;
        // 幂等锁的 TTL 必须覆盖一次导入的最长执行时间：原先固定 180 秒，而慢环境/大文件下
        // 事务可能更久才提交，锁先过期会让重复点击跑起第二个导入，产生重复会员。锁由 finally 主动释放。
        if (!redisUtil.tryLock(key, 600000)) {
            return ResponseUtil.fail(456, "系统处理中，请稍后再试！");
        }
        try {
            Map<String, Object> map = memberDataImportService.fileImport(filePath, shId, branchId);
            return ResponseUtil.ok(map);
        }finally {
            redisUtil.del(key);
        }
    }

    @PostMapping("/preview/question")
    @Operation(summary = "预览导入题库")
    public Object previewQuestion(@RequestShId Integer shId, Integer questionnaireId,
                                  @RequestParam("file") MultipartFile file) throws IOException {
        Map<String, Object> map = questionnaireDataImportService.previewQuestion(file, shId, questionnaireId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/import/question")
    @Operation(summary = "导入题库")
    public Object importQuestion(@RequestShId Integer shId, @RequestParam Integer questionnaireId,
                                 @RequestParam String filePath) {
        Map<String, Object> map = questionnaireDataImportService.importQuestion(filePath, shId, questionnaireId);
        if (map == null) {
            return ResponseUtil.fail(456, "请重新上传excel文件！");
        }

        return ResponseUtil.ok(map);
    }

    @PostMapping("/import/form")
    @Operation(summary = "导入表单")
    public Object importForm(@RequestShId Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "0") Long pageId,
                             @RequestPart MultipartFile file) throws IOException {
        formDataImportService.importForm(shId, formId, file, pageId);
        return ResponseUtil.ok();
    }

}
