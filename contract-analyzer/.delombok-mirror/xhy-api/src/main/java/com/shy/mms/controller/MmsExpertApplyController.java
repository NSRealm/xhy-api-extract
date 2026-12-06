package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormPageBo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpExpertApply;
import com.shy.db.entity.ZpExpertApplyDescribe;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.ExpertApplyService;
import com.shy.db.service.ExpertApplyTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author xxx
 */
@RestController
@RequestMapping("mms/expertApply")
@Tag(name= "专家申请入会api-mms")
public class MmsExpertApplyController {

    @Resource
    private ExpertApplyService expertApplyService;
    @Resource
    private ExpertApplyTypeService expertApplyTypeService;
    @Resource
    private ClassificationService classificationService;

    /**
     * 查找专家入库申请前言配置
     *
     * @param shId 商会id
     */
    @GetMapping("/getApplyDescribeDetail")
    @Operation(summary="查找专家入会申请前言")
    public Object getApplyDescribeDetail(@RequestParam Integer shId, @RequestUser Long userId) {
        ZpExpertApplyDescribe desc = expertApplyService.getApplyDescribeByShId(shId, userId);
        return ResponseUtil.ok(desc);
    }

    /**
     * 查询申请信息
     *
     * @param shId   商会id
     * @param userId 用户id
     */
    @GetMapping("/records")
    @Operation(summary="查找申请记录")
    public Object getExpertApply(@RequestParam Integer shId, @RequestUser Long userId) {
        List<ZpExpertApply> expertApply = expertApplyService.getByApplyUser(shId, userId);
        return ResponseUtil.ok(expertApply);
    }

    /**
     * 获取专家申请答案详情
     */
    @GetMapping("/getExpertApplyAnswers")
    @Operation(summary="获取专家申请答案详情")
    public Object getExpertApplyAnswers(@RequestParam Integer shId, @RequestParam Long applyId, @RequestUser Long userId) {
        Map<String, Object> map = expertApplyService.getApplyAnswerDetail(shId, applyId, userId);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="专家分类")
    @GetMapping("/expertTags")
    public Object expertTags(@RequestParam Integer shId) {
        return ResponseUtil.ok(classificationService.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), true));
    }

    /**
     * 专家字段重构后的 获取申请入库字段
     *
     * @param shId        商会id
     * @param actorTypeId 本次选择的专家类型（人员类型id）；不传 = 默认专家类型，页面与改动前一致
     */
    @GetMapping("/getApplyFields")
    @Operation(summary="专家字段重构后的 获取申请入库字段")
    public Object getApplyFields(@RequestParam Integer shId, Long actorTypeId) {
        return ResponseUtil.ok(expertApplyService.getApplyPageFields(shId, false, actorTypeId));
    }

    /**
     * 申请可选的专家类型（启用中的，默认专家类型恒排第一）。
     * <p>
     * 与小程序同一份口径：只有一个类型时前端不显示类型选择器、也不传 actorTypeId。
     */
    @GetMapping("/applyTypes")
    @Operation(summary="申请可选的专家类型")
    public Object applyTypes(@RequestParam Integer shId) {
        return ResponseUtil.ok(expertApplyTypeService.getEnabledList(shId));
    }

    @PostMapping("getApplyDoc")
    @Operation(summary="获取申请表扫描件")
    public Object getApplyDoc(@RequestBody List<FormPageBo> formPages, @RequestParam Integer shId, @RequestParam String username,
                              Long actorTypeId) {
        // 申请表模板按所选专家类型取；不传（老前端）时用全局专家表单的模板，与改动前一致
        String applyDoc = expertApplyService.genApplyDoc(shId, username, formPages, actorTypeId);
        return ResponseUtil.ok(applyDoc);
    }

    /**
     * 专家申请入库 正式提交
     * 走完整必填校验（手机号等），提交后进入审核流程
     */
    @PostMapping("/commit")
    @Operation(summary="专家申请入库 提交申请")
    @Idempotent
    public Object commit(@Validated @RequestBody ZpExpertApply answers, @RequestUser Long myUserId) {
        expertApplyService.commitApply(answers, myUserId, false);
        return ResponseUtil.ok(answers.getId());
    }

    /**
     * 专家申请入库 保存草稿
     * 草稿场景下不强制必填（手机号等），方便用户中途暂存；返回主键便于前端后续覆盖保存
     */
    @PostMapping("/saveDraft")
    @Operation(summary="专家申请入库 保存草稿")
    @Idempotent
    public Object saveDraft(@RequestBody ZpExpertApply answers, @RequestUser Long myUserId) {
        expertApplyService.commitApply(answers, myUserId, true);
        return ResponseUtil.ok(answers.getId());
    }

    @GetMapping("/revokeApply")
    @Operation(summary = "撤回专家申请 申请人和管理员可操作")
    public Object revokeApply(@RequestParam Long applyId, @RequestUser Long userId, @LoginInfo XhyPrincipal principal) {
        expertApplyService.revokeApply(principal.getShId(), applyId, userId);
        return ResponseUtil.ok();
    }

}
