package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormPageBo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpExpertApply;
import com.shy.db.entity.ZpExpertApplyDescribe;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.ExpertApplyService;
import com.shy.db.service.ExpertApplyTypeService;
import com.shy.db.vo.ExpertApplyAnswerVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhaoli
 * @date 2022/12/25
 * @desc
 */
@Tag(name= "小程序端专家入会申请")
@RestController
@RequestMapping("${minaCp.name}/wx/expertApply")
public class WxExpertApplyController {

    @Autowired
    private ExpertApplyService expertApplyService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;
    @Autowired
    private ClassificationService classificationService;

    @Operation(summary="专家分类")
    @GetMapping("/expertTags")
    public Object expertTags(@RequestParam Integer shId) {
        return ResponseUtil.ok(classificationService.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), true));
    }

    @Operation(summary="查找专家入会申请前言")
    @GetMapping("/getApplyDescribeDetail")
    public Object getApplyDescribeDetail(@RequestParam Integer shId, @RequestUser(false) Long userId) {
        ZpExpertApplyDescribe desc = expertApplyService.getApplyDescribeByShId(shId, userId);
        return ResponseUtil.ok(desc);
    }

    @Operation(summary="查找申请信息")
    @GetMapping("/getExpertApply")
    public Object getExpertApply(@RequestParam Integer shId, @RequestUser Long myUserId,
                                 @RequestParam(required = false) Integer applyId) {
        return ResponseUtil.ok(expertApplyService.findByApplyUserWithProcess(shId, myUserId, applyId));
    }

    @Operation(summary="查找申请记录")
    @GetMapping("/records")
    public Object records(@RequestParam Integer shId, @RequestUser Long userId) {
        List<ZpExpertApply> list = expertApplyService.getByApplyUser(shId, userId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/applyPageFields")
    public Object applyPageFields( @RequestParam Integer shId,@RequestUser Long myUserId, Long actorTypeId) {
        List<FormPageBo> applyFields = expertApplyService.getApplyPageFields(shId, myUserId, actorTypeId);
        return ResponseUtil.ok(applyFields);
    }

    @GetMapping("/applyTypes")
    @Operation(summary = "申请可选的专家类型")
    public Object applyTypes(@RequestParam Integer shId) {
        return ResponseUtil.ok(expertApplyTypeService.getEnabledList(shId));
    }

    /**
     * 获取专家申请答案详情（驳回重填回显，按 applyId 精确取数，与 mms 端一致）
     */
    @GetMapping("/getExpertApplyAnswers")
    @Operation(summary="获取专家申请答案详情")
    public Object getExpertApplyAnswers(@RequestParam Integer shId, @RequestParam Long applyId, @RequestUser Long userId) {
        return ResponseUtil.ok(expertApplyService.getApplyAnswerDetail(shId, applyId, userId));
    }

    @Operation(summary="查找申请字段")
    @GetMapping("/getApplyConfig")
    public Object getApplyConfig(@RequestParam Integer shId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 专家字段重构后的 获取申请入库字段
     *
     * @param shId 商会id
     */
    @GetMapping("/getExpertApplyFields")
    @ApiDeprecated(version = "3.1.1")
    @Operation(summary="专家字段重构后的 获取申请入库字段")
    public Object getExpertApplyFields(@RequestParam Integer shId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 专家字段重构后的 获取申请入库字段
     *
     * @param shId 商会id
     */
    @GetMapping("/getApplyFields")
    @Operation(summary="专家字段重构后的 获取申请入库字段")
    @ApiDeprecated(version = "3.2.3")
    public Object getApplyFields(@RequestParam Integer shId,@RequestUser Long myUserId) {
        return ResponseUtil.ok(expertApplyService.getApplyFields(shId, myUserId));
    }

    /**
     * 专家字段重构后的 获取申请入库字段
     *
     * @param shId 商会id
     */
    @GetMapping("/applyFields")
    @Operation(summary="获取申请入库字段")
    public Object applyFields(@RequestParam Integer shId, Long actorTypeId) {
        return ResponseUtil.ok(expertApplyService.getApplyPageFields(shId, false, actorTypeId));
    }

    /**
     * 重构后的专家申请入库 提交申请
     */
    @PostMapping("/commit")
    @Operation(summary="专家申请入库 提交申请")
    @Idempotent
    public Object commit(@Validated @RequestBody ZpExpertApply answers,@RequestUser Long myUserId) {
        expertApplyService.commitApply(answers, myUserId, false);
        return ResponseUtil.ok();
    }

    @PostMapping("getApplyDoc")
    @Operation(summary="获取申请表扫描件")
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestBody List<FormPageBo> formPages, @RequestParam Integer shId, @RequestParam String username,
                              Long actorTypeId) {
        // 申请表的模板按所选专家类型取：不传（老版本小程序）时用全局专家表单的模板，与改动前一致
        String applyDoc = expertApplyService.genApplyDoc(shId, username, formPages, actorTypeId);
        return ResponseUtil.ok(applyDoc);
    }

    /**
     * 重构后的专家申请入库 提交申请
     */
    @PostMapping("/expertApplySubmit")
    @Operation(summary="重构后的专家申请入库 提交申请")
    @ApiDeprecated(version = "3.1.1")
    public Object expertApplySubmit( @RequestParam(name = "xh_id") Integer shId,
                                     @RequestParam Long myUserId,
                                     @RequestBody ExpertApplyAnswerVo answers) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary="提交申请")
    @PostMapping("/submit")
    public Object submit() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/revokeApply")
    @Operation(summary = "撤回专家申请 申请人和管理员可操作")
    public Object revokeApply(@RequestParam Long applyId, @RequestUser Long userId, @LoginInfo XhyPrincipal principal) {
        expertApplyService.revokeApply(principal.getShId(), applyId, userId);
        return ResponseUtil.ok();
    }

}
