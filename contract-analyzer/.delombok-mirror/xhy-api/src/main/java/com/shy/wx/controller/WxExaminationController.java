package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.ExaminationResultSignBo;
import com.shy.db.bo.SingleQuestionCommitDto;
import com.shy.db.dto.ExaminationCommitDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.LoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/4/18
 * @desc
 */
@RestController
@RequestMapping("${minaCp.name}/wx/examination")
public class WxExaminationController {

    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ClassificationService classificationService;

    @GetMapping("list")
    public Object list(@RequestParam Integer shId, @RequestParam Integer page, @RequestParam Integer size, Long categoryId) {
        List<ZpExamination> examinations = examinationService.getWxList(shId, page, size, categoryId);
        return ResponseUtil.ok(examinations);
    }

    @GetMapping("categoryList")
    @Operation(summary = "考试分类列表")
    public Object categoryList(@RequestParam Integer shId,
                               @RequestParam(defaultValue = "false") Boolean onlyHasData) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, 18, 1, 0);
        if (Boolean.TRUE.equals(onlyHasData)) {
            Set<Long> categoryIdsWithData = examinationService.getWxCategoryIdsWithData(shId);
            List<XhyClassification> list = (List<XhyClassification>) map.get("list");
            map.put("list", list.stream().filter(item -> {
                Integer id = item.getId();
                return id != null && categoryIdsWithData.contains(id.longValue());
            }).collect(Collectors.toList()));
        }
        return ResponseUtil.ok(map);
    }

    @GetMapping("getExaminationDetail")
    @Operation(summary="考试详情")
    public Object getExaminationDetail(@RequestParam Long id, @RequestUser(false) Long userId,
                                       @RequestParam(required = false) Long signUserId) {
        ZpExamination detail = examinationService.getExaminationDetail(id, userId, signUserId);
        return ResponseUtil.ok(detail);
    }

    /**
     * 参与考试
     */
    @GetMapping("partakeExamination")
    @Operation(summary="参与考试，获取考试题目",parameters = {
            @Parameter(name = "examinationId", description = "考试id", required = true),
            @Parameter(name = "examinationType", description = "考试类型  0 模拟考试 1正式考试", required = true),
            @Parameter(name = "userId", description = "用户id", required = true),
            @Parameter(name = "signUserId", description = "报名记录id，培训进考时传入当前培训报名id"),
            @Parameter(name = "paperId", description = "模拟试卷id，仅模拟且题目来源为试卷时可传；不传兼容首卷"),
    })
    public Object partakeExamination(@RequestParam Integer shId, @RequestParam Long examinationId,
                               @RequestParam(defaultValue = "0") Integer examinationType, @RequestUser Long userId,
                               @RequestParam(required = false) Long signUserId,
                               @RequestParam(required = false) Long paperId) {
        ExaminationResultDto resultDto = examinationService.partakeExamination(examinationId, shId, examinationType, userId, signUserId, paperId);
        return ResponseUtil.ok(resultDto);
    }

    @PostMapping("commitQuestion")
    @Idempotent
    @Operation(summary="提交单个题目答案")
    public Object commitQuestion(@RequestBody @Validated SingleQuestionCommitDto commitDto) {
        examinationService.commitQuestion(commitDto);
        return ResponseUtil.ok();
    }

    @PostMapping("finishExamination")
    @Idempotent
    @Operation(summary="结束考试")
    public Object finishExamination(@RequestParam Long resultId, @RequestUser Long userId) {
        return ResponseUtil.ok(examinationService.finishWxExamination(userId, resultId));
    }

    @PostMapping("confirmResultSign")
    @Operation(summary="确认考试成绩签名")
    public Object confirmResultSign(@RequestBody @Validated ExaminationResultSignBo bo, @RequestUser Long userId) {
        examinationService.confirmResultSign(userId, bo.getResultId(), bo.getSignPic());
        return ResponseUtil.ok();
    }

    @GetMapping("remainExamTimes")
    @Operation(summary="获取剩余可考试次数")
    public Object remainExamTimes(@RequestParam Long signUserId,@RequestParam Long examinationId,@RequestParam(defaultValue = "1")Integer examType){
        int remainExamTimes = examinationService.remainExamTimes(signUserId, examinationId, examType);
        return ResponseUtil.ok(remainExamTimes);
    }

    @GetMapping("resit/offlinePayCheck")
    @Operation(summary = "获取是否有待审核的补考对公转账记录",parameters = {
            @Parameter(name = "signUserId", description = "报名人员id", required = true)
    })
    public Object offlinePayCheck(@RequestParam Integer shId, @RequestParam Long signUserId) {
        Boolean payCheck = examinationService.offlinePayCheck(shId, signUserId);
        return ResponseUtil.ok(payCheck);
    }

    @PostMapping("resitFree")
    @Operation(summary = "免费增加补考次数",parameters = {
            @Parameter(name = "examinationId", description = "考试id", required = true),
            @Parameter(name = "signUserId", description = "报名人员id", required = true)
    })
    public Object resitFree(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long signUserId,
                            @RequestParam Long examinationId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        examinationService.resitFree(login, examinationId, signUserId);
        return ResponseUtil.ok();
    }

    @GetMapping("now")
    public Object now() {
        return ResponseUtil.ok(new Date());
    }

    /**
     * 考试题目列表
     * @param examinationId
     * @return
     */
    @GetMapping("questionList")
    @Operation(summary="考试题目列表",parameters = {
            @Parameter(name = "examinationId", description = "考试id", required = true),
            @Parameter(name = "examinationType", description = "考试类型  0 模拟考试 1正式考试", required = true),
            @Parameter(name = "userId", description = "用户id", required = true),
    })
    @ApiDeprecated(version = "5.0")
    public Object questionList(@RequestParam Integer shId, @RequestParam Long examinationId,
                               @RequestParam(defaultValue = "0") Integer examinationType,@RequestUser Long userId) {
        List<TkQuestionnaireQuestions> questionRandom = examinationService.getQuestionRandom(examinationId, shId, examinationType, userId, true);
        return ResponseUtil.ok(questionRandom);
    }

    @PostMapping("commitExamination")
    @Idempotent
    @ApiDeprecated(version = "5.0")
    public Object commitExamination(@RequestBody @Validated ExaminationCommitDto commitDto) {
        ZpExaminationResult result = examinationService.commit(commitDto);
        return ResponseUtil.ok(result);
    }

    @GetMapping("detail")
    @Operation(summary="考试详情")
    @ApiDeprecated(version = "5.0")
    public Object detail(@RequestParam Long id, @RequestUser(false) Long userId, @RequestParam Integer shId, String cacheKey) {
        ZpExamination detail = examinationService.getExaminationDetail(id, userId, cacheKey);
        return ResponseUtil.ok(detail);
    }
}
