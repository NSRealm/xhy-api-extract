package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.IpUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.AnswerItemBo;
import com.shy.db.dto.ExaminationCommitDto;
import com.shy.db.entity.*;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.LoginService;
import com.shy.db.service.QuestionnaireService;
import com.shy.common.annotation.RequestUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("${minaCp.name}/wx/questionnaire")
@Tag(name = "问卷调查小程序端api")
public class WxQuestionnaireController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxQuestionnaireController.class);
    @Resource
    private QuestionnaireService questionnaireService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ExaminationService examinationService;

    @GetMapping("/list")
    @Operation(summary = "问卷列表", description = "分页获取小程序端投票/问卷列表，支持按类型、标题筛选")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回问卷列表")})
    public Object getList(@Parameter(description = "商会ID", required = true) @RequestParam Integer shId, @Parameter(description = "问卷标题，模糊搜索") String title, @Parameter(description = "页码", required = true) @RequestParam Integer page, @Parameter(description = "每页条数", required = true) @RequestParam Integer limit, @Parameter(description = "问卷类型：0普通问卷 1考试 2投票", example = "0") @RequestParam(defaultValue = "0") Integer type, @Parameter(description = "是否为选择导入的列表，导入时过滤无法导入字段的问卷", example = "false") @RequestParam(defaultValue = "false") Boolean isForImport) {
        List<TkQuestionnaire> list = questionnaireService.selectQuestionnaireList(shId, 1, title, new Date(), type, page, limit, true, isForImport);
        return ResponseUtil.ok(list);
    }

    /**
     * @param
     * @param sortType 选项排序类型  1按序号 2按投票数
     * @return
     * @desc 根据id查看
     */
    @GetMapping("/questions_list_v2")
    @Operation(summary = "题目列表带选项", description = "获取投票题目列表及选项，支持按序号或得票数排序")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回题目及选项列表")})
    public Object getQuestionsListV2(@Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId, @Parameter(description = "商会ID", required = true) @RequestParam Integer shId, @Parameter(description = "选项排序方式：1按序号 2按投票数", example = "1") @RequestParam(defaultValue = "1") Integer sortType) {
        List<TkQuestionnaireQuestions> questionList = questionnaireService.getQuestionList(shId, questionnaireId, true, sortType);
        return ResponseUtil.ok(questionList);
    }

    @GetMapping("/detail")
    @Operation(summary = "问卷详情", description = "根据问卷ID获取投票/问卷详情")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回问卷详情")})
    public Object getDetail(@Parameter(description = "问卷ID", required = true) @RequestParam Integer id) {
        TkQuestionnaire questionnaire = questionnaireService.getById(id);
        return ResponseUtil.ok(questionnaire);
    }

    @PostMapping("/commitAnswerBatch")
    @Operation(summary = "提交考试答案")
    @ApiDeprecated(version = "4.10")
    @Idempotent
    public Object commitAnswerBatch(@RequestBody List<AnswerItemBo> list, @RequestParam(defaultValue = "0") Long questionnaireId, @RequestParam(defaultValue = "1") Integer examinationType, @RequestUser Long userId) {
        ExaminationCommitDto commitDto = ExaminationCommitDto.builder().list(list).examinationId(questionnaireId).examinationType(examinationType).userId(userId).build();
        ZpExaminationResult result = examinationService.commit(commitDto);
        return ResponseUtil.ok(result);
    }

    @PostMapping("questionnaireCommit")
    @Operation(summary = "提交问卷")
    @Idempotent(uniqSufIdx = {1})
    public Object questionnaireCommit(@RequestBody @Validated ZpQuestionnaireCommitRecord record, @RequestParam("wx_user_openid") String openId) {
        ZpLogin login = loginService.getByOpenId(record.getShId(), openId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        questionnaireService.questionnaireCommit(record, login.getUserId(), login.getWxOpenId(), login.getMemberId());
        return ResponseUtil.ok();
    }

    @PostMapping("/commitAnswerBatchNew")
    @Operation(summary = "提交问卷")
    @ApiDeprecated(version = "3.0.8")
    public Object commitAnswerBatchNew() {
        return ResponseUtil.levelUp();
    }

    /**
     * 考试题目列表
     */
    @GetMapping("questionList")
    @Operation(summary = "考试题目列表")
    @ApiDeprecated(version = "3.0.8")
    public Object questionList() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/getUserAnswerList")
    @Operation(summary = "用户考试答案列表")
    public Object getUserAnswerList(@RequestParam Integer shId, @RequestParam Long examinationId, @RequestParam(defaultValue = "false") boolean includePaperInfo, @RequestUser(false) Long userId) {
        // 旧版小程序仍消费数组，新版在同一次请求中取得答卷对应的试卷信息。
        if (includePaperInfo) {
            return ResponseUtil.ok(examinationService.getExaminationAnswerDetail(shId, examinationId, userId));
        }
        List<TkQuestionnaireQuestions> list = examinationService.getExaminationQuestionsWithResult(shId, examinationId, true);
        return ResponseUtil.ok(list);
    }

    @GetMapping("optionDetail")
    @Operation(summary = "投票项详情", description = "获取指定投票选项的详情")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回选项详情")})
    public Object optionDetail(@Parameter(description = "选项ID", required = true) @RequestParam Integer optionId) {
        TkQuestionnaireOptions optionDetail = questionnaireService.getOptionDetail(optionId, true);
        return ResponseUtil.ok(optionDetail);
    }

    @GetMapping("statisticalData")
    @Operation(summary = "投票数据统计", description = "获取投票的统计数据")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回统计数据")})
    public Object statisticalData(@Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId, @Parameter(description = "商会ID", required = true) @RequestParam Integer shId, HttpServletRequest request) {
        Map<String, Object> result = questionnaireService.getStatisticalData(questionnaireId, shId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("commitVote")
    @Operation(summary = "提交投票", description = "提交投票选择，需传入选项ID列表、问卷ID、用户openId")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功"), @ApiResponse(responseCode = "401", description = "未登录或重复投票")})
    @Idempotent
    public Object commitVote(@Parameter(description = "选项ID列表", required = true) @RequestParam List<Integer> optionIds, @Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId, @Parameter(description = "用户openId", required = true) @RequestParam String openId) {
        String clientIp = IpUtil.getClientIp();
        log.info("commitVote-controller,ip:{},questionnaireId:{},openId:{},optionIds:{}", clientIp, questionnaireId, openId, optionIds.toArray(new Integer[] {}));
        questionnaireService.commitVote(optionIds, questionnaireId, openId, clientIp);
        return ResponseUtil.ok();
    }

    @GetMapping("/markProblem")
    @Operation(summary = "标识题目是否有问题")
    public Object markProblem(@Parameter(description = "题目id") @RequestParam Integer id, @Parameter(description = "是否有问题") @RequestParam Boolean isProblem) {
        questionnaireService.markProblem(id, isProblem);
        return ResponseUtil.ok();
    }
}
