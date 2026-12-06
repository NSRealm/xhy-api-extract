package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.export.MemberFeeExportDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.FieldStatVo;
import com.shy.db.dto.ActivityStatisticsDto;
import com.shy.db.dto.MemberShipJobStatDto;
import com.shy.db.dto.SessionMemberFeeDetail;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.*;
import com.shy.db.vo.PageRespVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/12/12
 */
@RestController
@RequestMapping("/admin/stat")
@Tag(name= "统计接口")
public class AdminStatController {

    @Autowired
    private StatMemberFeeService statMemberFeeService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberApplyPayService memberApplyPayService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ExpertService expertService;
    @Autowired
    private ExportTaskService exportTaskService;

    /**
     * 查询需要缴费的职务
     */
    @GetMapping("jobs")
    public Object jobs(@RequestShId Integer shId) {
        return ResponseUtil.ok(jobService.findNeedFee(shId));
    }

    /**
     * 会费查询统计结果
     */
    @GetMapping("memberFeeResults")
    public Object memberFeeResults(@RequestShId Integer shId, @RequestParam Integer startYear, @RequestParam Integer endYear,
                                   @RequestParam(value = "jobIds[]", required = false) Integer[] jobIds, @RequestParam(defaultValue = "1") Integer showType) {
        return ResponseUtil.ok(statMemberFeeService.memberFeeResults(shId, startYear, endYear, jobIds, showType));
    }

    /**
     * 动态会费统计列表
     * branchId：不传查全部；0 只查总会；>0 查指定分支机构
     */
    @GetMapping("statMemberFee")
    public Object statMemberFee(@RequestShId Integer shId, @RequestParam Integer startYear, @RequestParam Integer endYear,
                                @RequestParam Integer memberType, @RequestParam(required = false) Integer branchId,
                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(statMemberFeeService.statMemberFeePage(shId, startYear, endYear, memberType, branchId, page, size));
    }

    /**
     * 动态会费统计导出
     * branchId：不传查全部；0 只查总会；>0 查指定分支机构
     */
    @GetMapping("exportStatMemberFee")
    public Object exportStatMemberFee(@RequestShId Integer shId, @RequestParam Integer startYear, @RequestParam Integer endYear,
                                      @RequestParam Integer memberType, @RequestParam(required = false) Integer branchId) {
        return ResponseUtil.ok(statMemberFeeService.exportStatMemberFee(shId, startYear, endYear, memberType, branchId));
    }

    @GetMapping("getPayListByDuration")
    @Operation(summary = "按时间统计会员缴费列表",parameters = {
            @Parameter(name = "startYear", description = "起始时间,传yyyy即可"),
            @Parameter(name = "endYear", description = "结束时间,传yyyy即可"),
            @Parameter(name = "keyword", description = "可搜索姓名或单位名称"),
            @Parameter(name = "page", description = "分页页数"),
            @Parameter(name = "size", description = "每页条数"),
            @Parameter(name = "jobId", description = "会员等级id")
    })
    public Object getPayListByDuration(@RequestShId Integer shId, @RequestParam Date startYear, @RequestParam Date endYear,
                                       String keyword, @RequestParam Integer page, @RequestParam Integer size,
                                       @RequestParam(defaultValue = "0") Integer branchId, Integer jobId) {
        Map<String, Object> map = statMemberFeeService.getPayListByDuration(shId, startYear, endYear, keyword, page, size, branchId, jobId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getPayListByMemberId")
    @Operation(summary = "会员时间段内的缴费详情",parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "memberId", description = "memberId"),
            @Parameter(name = "startYear", description = "起始时间,传yyyy即可"),
            @Parameter(name = "endYear", description = "结束时间,传yyyy即可")
    })
    public Object getPayListByMemberId(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Date startYear, @RequestParam Date endYear) {
        List<SessionMemberFeeDetail> detailList = memberApplyPayService.getPayListByMemberId(shId, memberId, startYear, endYear);
        return ResponseUtil.ok(detailList);
    }

    @GetMapping("getFeeInfoByDuration")
    @Operation(summary = "按届数统计会员缴费总数",parameters = {
            @Parameter(name = "startYear", description = "起始时间,传yyyy即可"),
            @Parameter(name = "endYear", description = "结束时间,传yyyy即可"),
            @Parameter(name = "jobId", description = "会员等级id")
    })
    public Object getFeeInfoByDuration(@RequestShId Integer shId, @RequestParam Date startYear, @RequestParam Date endYear,
                                       @RequestParam(defaultValue = "0") Integer branchId, Integer jobId) {
        Map<String, Object> map = statMemberFeeService.getFeeInfoByDuration(shId, startYear, endYear, branchId, jobId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("fields")
    @Operation(summary = "可统计的字段")
    public Object fields(@RequestShId Integer shId, @RequestParam Integer memberType) {
        List<FormFieldBo> statFields = memberService.getStatFields(shId, memberType);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("fieldStat")
    @Operation(summary = "字段统计结果")
    public Object fieldStat(@RequestShId Integer shId, @RequestParam Integer memberType, @RequestParam Long fieldId,
                         Integer branchId) {
        List<FieldStatVo> statFields = memberService.fieldStat(shId, memberType, fieldId, branchId);
        return ResponseUtil.ok(statFields);
    }

    /**
     * 活动统计
     */
    @GetMapping("/activityStat")
    @Operation(summary = "活动统计", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "tagName", description = "标签名称"),
            @Parameter(name = "pageNum", description = "分页参数"),
            @Parameter(name = "pageSize", description = "分页参数")
    })
    public ApiResult<PageRespVo<ActivityStatisticsDto>> activityStat(@RequestShId Integer shId,
                                                                     @RequestParam(required = false) String tagName,
                                                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                                                     @RequestParam(defaultValue = "10") Integer pageSize){
        PageRespVo<ActivityStatisticsDto> respVo = activityService.activityStatistics(shId, tagName, pageNum, pageSize);
        return ApiResult.ok(respVo);
    }

    /**
     * 活动统计导出
     */
    @GetMapping("/activityStatExport")
    @Operation(summary = "活动统计导出", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "tagName", description = "标签名称")
    })
    public ApiResult<String> activityStatExport(@RequestShId Integer shId,
                                     @RequestParam(required = false) String tagName){
        String url = activityService.activityStatExport(shId, tagName);
        return ApiResult.ok(url);
    }

    @GetMapping("/statMemberFeeByJob")
    @Operation(summary = "会费缴纳 按会员等级统计",parameters = {
            @Parameter(name = "year", description = "具体年份"),
            @Parameter(name = "jobId", description = "会员等级id")
    })
    public ApiResult<List<MemberShipJobStatDto>> statMemberFeeByJob(@RequestShId Integer shId,
                                                                    @RequestParam(defaultValue = "0") Integer branchId,
                                                                    @RequestParam(required = false) String year,
                                                                    @RequestParam(required = false) Integer jobId) {
        return ApiResult.ok(memberService.statMemberFeeByJob(shId, branchId, year, jobId));
    }

    @GetMapping("/expertFields")
    @Operation(summary = "专家可统计的字段")
    public ApiResult<List<XhyFormField>> expertFields(@RequestShId Integer shId) {
        return ApiResult.ok(expertService.getStatFields(shId));
    }

    @GetMapping("/expertFieldStat")
    @Operation(summary = "专家字段统计结果")
    public ApiResult<List<FieldStatVo>> expertFieldStat(@RequestShId Integer shId, @RequestParam Long fieldId) {
        return ApiResult.ok(expertService.fieldStat(shId, fieldId));
    }

    /**
     * 会员参与活动次数统计导出
     */
    @GetMapping("/memberActivityStatExport")
    @Operation(summary = "会员参与活动次数统计导出", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "year", description = "年份")
    })
    public ApiResult<String> memberActivityStatExport(@RequestShId Integer shId,
                                                      @RequestParam(required = false) Integer year){
        String url = activityService.memberActivityStatExport(shId, year);
        return ApiResult.ok(url);
    }

    /**
     * 会费缴纳统计-按年导出（提交导出任务，完成后到导出列表下载）
     */
    @PostMapping("exportMemberShipStatusList")
    @Operation(summary = "会费缴纳统计-按年导出")
    public Object exportMemberShipStatusList(@RequestShId Integer shId, @RequestBody MemberFeeExportDto dto, HttpServletRequest request) {
        if (dto == null) {
            return ResponseUtil.badArgument();
        }
        // 导出任务按登录租户落库，忽略请求体传入的 shId
        dto.setShId(shId);
        // 标题兜底，保证导出任务标题与导出文件名不为空
        if (StringUtils.isBlank(dto.getExportTitle())) {
            dto.setExportTitle("会费缴纳统计_" + dto.getYear() + "年");
        }
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.MEMBER_FEE_YEAR_EXPORT, request);
        return ResponseUtil.ok();
    }

    /**
     * 会费缴纳统计-按届导出（提交导出任务，完成后到导出列表下载）
     */
    @PostMapping("exportPayListByDuration")
    @Operation(summary = "会费缴纳统计-按届导出")
    public Object exportPayListByDuration(@RequestShId Integer shId, @RequestBody MemberFeeExportDto dto, HttpServletRequest request) {
        if (dto == null) {
            return ResponseUtil.badArgument();
        }
        // 导出任务按登录租户落库，忽略请求体传入的 shId
        dto.setShId(shId);
        // 标题兜底，保证导出任务标题与导出文件名不为空
        if (StringUtils.isBlank(dto.getExportTitle())) {
            dto.setExportTitle("会费缴纳统计_第" + dto.getSessionNum() + "届");
        }
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.MEMBER_FEE_SESSION_EXPORT, request);
        return ResponseUtil.ok();
    }

}
