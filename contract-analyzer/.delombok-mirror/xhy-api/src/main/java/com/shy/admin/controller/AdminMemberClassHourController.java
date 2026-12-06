package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.ClassHourExportDto;
import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.MemberClassHourService;
import com.shy.db.vo.ClassHourDeleteVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/classHour")
@Tag(name = "学时统计api")
public class AdminMemberClassHourController {

    @Resource
    private MemberClassHourService memberClassHourService;
    @Resource
    private ExportTaskService exportTaskService;

    @GetMapping("/list")
    @Operation(summary = "学时汇总列表")
    public Object getList(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit,
                          String username,
                          Integer year,
                          Integer branchId,
                          @LoginInfo XhyPrincipal principal) {
        // 学时列表始终按登录主体的协会查询，不接收请求传入的 shId。
        Map<String, Object> map = memberClassHourService.getClassHourListByShId(
                principal.getShId(), page, limit, username, year, branchId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/detail")
    @Operation(summary = "单个主体学时明细")
    public Object detail(Long memberId,
                         Long userId,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer limit,
                         Integer year,
                         String keyword,
                         @LoginInfo XhyPrincipal principal) {
        Map<String, Object> map = memberClassHourService.getClassHourDetail(
                principal.getShId(), memberId, userId, page, limit, year, keyword);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/add")
    @Operation(summary = "添加学时明细")
    public Object add(@Validated(Valid.Create.class) XhyMemberClassHour record,
                      @LoginInfo XhyPrincipal principal) {
        // 学时记录的 shId 由服务端强制覆盖，避免篡改请求体跨协会写入。
        memberClassHourService.addClassHour(principal.getShId(), record);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除学时明细")
    public Object delete(@RequestBody List<ClassHourDeleteVo> list,
                         @LoginInfo XhyPrincipal principal) {
        memberClassHourService.deleteClassHour(principal.getShId(), list);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateContent")
    @Operation(summary = "编辑学时事项")
    public Object updateContent(@RequestParam Long id, @RequestParam String content,
                                @LoginInfo XhyPrincipal principal) {
        memberClassHourService.updateContent(principal.getShId(), id, content);
        return ResponseUtil.ok();
    }

    @PostMapping("/update")
    @Operation(summary = "编辑学时明细（事项/学时类型/学时年度，已占用学时不允许改类型与年度）")
    public Object update(@RequestParam Long id, @RequestParam String content,
                         Integer classHourType, Integer classHourYear,
                         @LoginInfo XhyPrincipal principal) {
        // 协会与记录归属都由服务端按登录主体收敛，不接收请求体里的 shId
        memberClassHourService.updateClassHour(principal.getShId(), id, content, classHourType, classHourYear);
        return ResponseUtil.ok();
    }

    @PostMapping("/excelImport")
    @Operation(summary = "导入学时明细")
    public Object excelImport(@RequestParam MultipartFile file,
                              @LoginInfo XhyPrincipal principal) throws IOException {
        Map<String, Object> ans = memberClassHourService.excelImport(principal.getShId(), file);
        return ResponseUtil.ok(ans);
    }

    @GetMapping("/excelExport")
    @Operation(summary = "导出学时明细")
    public Object excelExport(Integer year, String username,
                              @LoginInfo XhyPrincipal principal) {
        String path = memberClassHourService.excelExport(principal.getShId(), year, username);
        return ResponseUtil.ok(path);
    }

    @PostMapping("/excelExportTask")
    @Operation(summary = "导出学时明细（异步任务）")
    public Object excelExportTask(@RequestBody ClassHourExportDto dto, HttpServletRequest request,
                                  @LoginInfo XhyPrincipal principal) {
        if (dto == null || principal == null || principal.getShId() == null) {
            return ResponseUtil.badArgument();
        }
        // 协会以登录主体为准，避免请求体里的 shId 被用来跨租户导出
        dto.setShId(principal.getShId());
        if (StringUtils.isBlank(dto.getExportTitle())) {
            dto.setExportTitle(TaskTypeEnum.CLASS_HOUR_EXPORT.getTypeName());
        }
        exportTaskService.addTask(principal.getShId(), JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.CLASS_HOUR_EXPORT, request);
        return ResponseUtil.ok();
    }
}
