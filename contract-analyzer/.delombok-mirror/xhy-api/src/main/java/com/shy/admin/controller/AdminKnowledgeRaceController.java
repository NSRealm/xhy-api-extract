package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.export.KnowledgeRaceExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyKnowledgeRace;
import com.shy.db.entity.ZpExamination;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.KnowledgeRaceService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/knowledgeRace")
@Tag(name = "知识竞赛管理")
public class AdminKnowledgeRaceController {

    private final KnowledgeRaceService knowledgeRaceService;


    private final ExportTaskService exportTaskService;

    public AdminKnowledgeRaceController(KnowledgeRaceService knowledgeRaceService, ExportTaskService exportTaskService) {
        this.knowledgeRaceService = knowledgeRaceService;
        this.exportTaskService = exportTaskService;
    }

    /**
     * 获取知识竞赛列表
     *
     * @param shId 商会id
     */
    @GetMapping("getKnowledgeRaceList")
    @Operation(summary="获取知识竞赛列表")
    public Object getKnowledgeRaceList( @RequestShId Integer shId,
                                        @RequestParam(required = false) Integer publishStatus,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = knowledgeRaceService.pageSearchKnowledgeRaces(shId, publishStatus, page, size);
        return ResponseUtil.ok(result);
    }

    /**
     * 新建知识竞赛
     *
     * @param knowledgeRace 知识竞赛实体
     */
    @PostMapping("createKnowledgeRace")
    @Operation(summary="新建知识竞赛")
    public Object createKnowledgeRace( @Validated @RequestBody XhyKnowledgeRace knowledgeRace) {
        knowledgeRaceService.createKnowledgeRace(knowledgeRace, knowledgeRace.getShId());
        return ResponseUtil.ok();
    }

    /**
     * 删除知识竞赛
     *
     * @param raceId 知识竞赛id
     */
    @PostMapping("deleteKnowledgeRace")
    @Operation(summary = "删除知识竞赛")
    public Object deleteKnowledgeRace(@RequestParam Long raceId, @RequestShId Integer shId) {
        knowledgeRaceService.deleteKnowledgeRace(raceId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 修改知识竞赛
     *
     * @param knowledgeRace 知识竞赛实体
     */
    @PostMapping("updateKnowledgeRace")
    @Operation(summary = "修改知识竞赛")
    public Object updateKnowledgeRace(@Validated @RequestBody XhyKnowledgeRace knowledgeRace) {
        knowledgeRaceService.updateKnowledgeRace(knowledgeRace, knowledgeRace.getShId());
        return ResponseUtil.ok();
    }

    /**
     * 修改知识竞赛的上下线状态
     *
     * @param raceId        知识竞赛id
     * @param publishStatus 发布状态 0 下线 1 上线
     */
    @PostMapping("updateRacePublishStatus")
    @Operation(summary="修改知识竞赛的上下线")
    public Object updateRacePublishStatus( @RequestParam Long raceId,
                                           @RequestParam Integer publishStatus,
                                           @RequestShId Integer shId) {
        knowledgeRaceService.updateRacePublishStatus(raceId, publishStatus, shId);
        return ResponseUtil.ok();
    }

    /**
     * 获取知识竞赛细节
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     */
    @GetMapping("getKnowledgeRaceDetail")
    @Operation(summary="获取知识竞赛细节")
    public Object getKnowledgeRaceDetail( @RequestShId Integer shId,
                                          @RequestParam Long raceId) {
        XhyKnowledgeRace raceDetail = knowledgeRaceService.getKnowledgeRaceDetail(shId, raceId);
        return ResponseUtil.ok(raceDetail);
    }

    /**
     * 获取知识竞赛的考试轮次列表
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     * @param page   页码
     * @param size   页面大小
     */
    @GetMapping("getRaceExamList")
    @Operation(summary="获取知识竞赛的考试轮次列表")
    public Object getRaceExamList( @RequestShId Integer shId,
                                   @RequestParam Long raceId,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = knowledgeRaceService.pageSearchRaceExamList(shId, raceId, page, size, true);
        return ResponseUtil.ok(result);
    }

    /**
     * 获取知识竞赛的结果排名
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     * @param page   页码
     * @param size   页面大小
     */
    @GetMapping("getKnowledgeRaceRankList")
    @Operation(summary="获取知识竞赛的结果排名")
    public Object getKnowledgeRaceRankList( @RequestShId Integer shId,
                                            @RequestParam Long raceId,
                                            Long examinationId,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = knowledgeRaceService.getKnowledgeRaceRankList(shId, raceId, examinationId, page, size, "");
        return ResponseUtil.ok(result);
    }

    @PostMapping("deleteRaceResult")
    @Operation(summary = "删除某条知识竞赛排名")
    public Object deleteRaceResult(@RequestParam Long id, @RequestShId Integer shId) {
        knowledgeRaceService.deleteRaceResult(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("exportRankList")
    @Operation(summary="导出知识竞赛的结果排名")
    public Object exportRankList(@Validated KnowledgeRaceExportDto knowledgeRaceExportDto, @RequestShId Integer shId, HttpServletRequest request) {
        knowledgeRaceExportDto.setShId(shId);
        exportTaskService.addTask(knowledgeRaceExportDto.getShId(), JsonUtils.objectToJson(knowledgeRaceExportDto), knowledgeRaceExportDto.getExportTitle(), TaskTypeEnum.KNOWLEDGE_RACE_EXPORT, request);
        return ResponseUtil.ok();
    }

    /**
     * 创建知识竞赛的轮次考试
     *
     * @param examination 知识竞赛轮次考试实体
     */
    @PostMapping("createRaceExamination")
    @Operation(summary="创建知识竞赛的轮次考试")
    public Object createRaceExamination( @Validated(Valid.Create.class) @RequestBody ZpExamination examination) {
        knowledgeRaceService.createRaceExamination(examination, examination.getShId());
        return ResponseUtil.ok();
    }

    /**
     * 删除知识竞赛的轮次考试
     *
     * @param examinationId 知识竞赛轮次考试id
     */
    @PostMapping("deleteRaceExamination")
    @Operation(summary="删除知识竞赛的轮次考试")
    public Object deleteRaceExamination( @RequestParam Long examinationId, @RequestShId Integer shId) {
        knowledgeRaceService.deleteRaceExamination(examinationId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 修改知识竞赛的轮次考试
     *
     * @param examination 知识竞赛轮次考试实体
     */
    @PostMapping("updateRaceExamination")
    @Operation(summary="修改知识竞赛的轮次考试")
    public Object updateRaceExamination( @Validated(Valid.Update.class) @RequestBody ZpExamination examination) {
        knowledgeRaceService.updateRaceExamination(examination, examination.getShId());
        return ResponseUtil.ok();
    }

    /**
     * 获取知识竞赛二维码
     */
    @GetMapping("getSignUpCode")
    @Operation(summary = "获取知识竞赛二维码")
    public Object getSignUpCode(@RequestShId Integer shId, @RequestParam Long raceId) {
        return ResponseUtil.ok(knowledgeRaceService.getSignUpCode(shId, raceId));
    }
}
