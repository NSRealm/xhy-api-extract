package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.export.WorkCommissionExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyWorksCommission;
import com.shy.db.service.ArticleInteractiveService;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.WorksCommissionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author lxl
 * @Description 作品投稿api
 * @createTime 2023年04月03日 16:54:00
 */
@RestController
@RequestMapping("admin/worksCommission")
@Tag(name= "作品投稿api")
public class AdminWorksCommissionController {

    @Autowired
    private WorksCommissionService worksCommissionService;
    @Autowired
    private ArticleInteractiveService articleInteractiveService;
    @Resource
    private ExportTaskService exportTaskService;

    @GetMapping("list")
    @Operation(summary = "投稿作品列表")
    public Object list(@RequestShId Integer shId, @RequestParam Integer questionnaireId, Integer type,
                       Integer auditStatus, @RequestParam Integer page, @RequestParam Integer size,
                        @RequestParam(defaultValue = "") String prizeResult) {
        Map<String, Object> commissionList = worksCommissionService.getCommissionList(shId, type, auditStatus, page,
                size, null, false, questionnaireId, prizeResult);
        return ResponseUtil.ok(commissionList);
    }

    @GetMapping("detail")
    @Operation(summary = "投稿作品详情")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        XhyWorksCommission detail = worksCommissionService.getCommissionDetail(shId, id);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("delete")
    @Operation(summary = "删除投稿作品")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        worksCommissionService.delete(id, -1L, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("audit")
    @Operation(summary = "审核投稿作品")
    public Object audit(@RequestParam Long id, @RequestParam Integer auditStatus, @RequestParam String prizeResult,@RequestShId Integer shId, String remark) {
        worksCommissionService.audit(id, auditStatus, prizeResult, remark, shId);
        return ResponseUtil.ok();
    }

    /**
     * 导出作品投稿记录
     *
     * @return 导出文件url
     */
    @GetMapping("exportWorkCommissions")
    @Operation(summary = "导出作品投稿记录")
    public Object exportWorkCommissions(WorkCommissionExportDto workCommissionExportDto, @RequestShId Integer shId,
                                        HttpServletRequest request) {
        workCommissionExportDto.setShId(shId);
        exportTaskService.addTask(shId, JsonUtils.objectToJson(workCommissionExportDto), workCommissionExportDto.getExportTitle(), TaskTypeEnum.WORK_COMMISSION_EXPORT, request);
        return ResponseUtil.ok();
    }

    /**
     * 更新用于展示的浏览数和点赞数
     *
     * @param worksCommissionId 作品投稿id
     * @param viewNum           浏览数
     * @param likeNum           点赞数
     */
    @GetMapping("updateViewAndLikeDisplay")
    @Operation(summary = "更新用于展示的浏览数和点赞数")
    public Object updateViewAndLikeDisplay( @RequestParam Long worksCommissionId,
                                           @RequestShId Integer shId,
                                            @RequestParam Integer viewNum,
                                            @RequestParam Integer likeNum) {
        articleInteractiveService.updateInteractiveDisplay(worksCommissionId, shId, viewNum, 6, likeNum);
        return ResponseUtil.ok();
    }


}
