package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.AnswerItemBo;
import com.shy.db.entity.*;
import com.shy.db.service.KnowledgeRaceService;
import com.shy.db.vo.KnowledgeRaceResultVo;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/knowledgeRace")
public class WxKnowledgeRaceController {

    private final KnowledgeRaceService knowledgeRaceService;

    public WxKnowledgeRaceController(KnowledgeRaceService knowledgeRaceService) {
        this.knowledgeRaceService = knowledgeRaceService;
    }

    /**
     * 获取知识竞赛列表
     *
     * @param shId 商会id
     */
    @GetMapping("getKnowledgeRaceList")
    @Operation(summary="获取知识竞赛列表")
    public Object getKnowledgeRaceList( @RequestParam Integer shId,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = knowledgeRaceService.pageSearchKnowledgeRaces(shId, 1, page, size);
        return ResponseUtil.ok(result);
    }

    /**
     * 获取知识竞赛细节
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     */
    @GetMapping("getKnowledgeRaceDetail")
    @Operation(summary="获取知识竞赛细节")
    public Object getKnowledgeRaceDetail( @RequestParam Integer shId,
                                          @RequestParam Long raceId) {
        XhyKnowledgeRace raceDetail = knowledgeRaceService.getKnowledgeRaceDetail(shId, raceId);
        if (raceDetail == null || raceDetail.getPublishStatus() != 1) {
            throw new ValidateException("竞赛已下线或不存在！");
        }
        return ResponseUtil.ok(raceDetail);
    }

    /**
     * 获取用户竞赛结果以及下一轮考试id
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     */
    @GetMapping("getUserRaceResult")
    @Operation(summary="获取用户竞赛结果")
    public Object getUserRaceResult( @RequestParam Integer shId,
                                     @RequestParam Long raceId,
                                     @RequestUser(false) Long userId,
                                     @RequestParam(name = "openId") String openId) {
        XhyUserKnowledgeRaceResult raceResult = knowledgeRaceService.getUserRaceResult(shId, raceId, userId, openId);
        return ResponseUtil.ok(raceResult);
    }

    /**
     * 提交竞赛的某一轮考试结果
     *
     * @param list          答案列表
     * @param raceId        知识竞赛id
     * @param examinationId 考试轮次id
     * @param openId        微信openId
     * @return 考试结果
     */
    @PostMapping("/commitAnswerBatch")
    @Operation(summary="提交考试答案")
    @Idempotent
    @ApiDeprecated(version = "5.0")
    public Object commitAnswerBatch( @RequestBody(required = false) List<AnswerItemBo> list,
                                     @RequestParam Long raceId,
                                     @RequestParam Long examinationId,
                                     @RequestParam("wx_user_openid") String openId) {
        ZpExaminationResult result = knowledgeRaceService.submitExaminationAnswers(list, raceId, examinationId, openId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/finishExamination")
    @Operation(summary = "结束知识竞赛单轮考试")
    @Idempotent
    public Object finishExamination(@RequestParam Integer shId, @RequestParam Long raceId,
                                    @RequestParam Long resultId) {
        ZpExaminationResult result = knowledgeRaceService.finishExamination(shId, raceId, resultId);
        return ResponseUtil.ok(result);
    }

    /**
     * 知识竞赛排行榜
     *
     * @param shId      商会id
     * @param raceId    竞赛id
     * @return 知识竞赛排行榜结果
     */
    @GetMapping("/rankList")
    @Operation(summary="排行榜")
    public Object rankList( @RequestParam Integer shId,
                            @RequestParam Long raceId,
                           Long examinationId,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size,
                           String keyword) {
        Map<String, Object> result = knowledgeRaceService.getKnowledgeRaceRankList(shId, raceId, examinationId, page, size, keyword);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getUserRaceOrExaminationResult")
    @Operation(summary="获取当前用户的竞赛信息")
    public Object getUserRaceOrExaminationResult(
             @RequestParam Integer shId,
             @RequestParam Long raceId,
             @RequestUser(false) Long userId,
             @RequestParam(name = "openId") String openId,
            Long examinationId) {
        KnowledgeRaceResultVo result = knowledgeRaceService.getUserRaceOrExaminationResult(shId, raceId, examinationId,userId, openId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getRaceExamList")
    @Operation(summary="获取知识竞赛的考试轮次列表")
    public Object getRaceExamList( @RequestParam Integer shId,
                                   @RequestParam Long raceId,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = knowledgeRaceService.pageSearchRaceExamList(shId, raceId, page, size, false);
        return ResponseUtil.ok(result);
    }
}
