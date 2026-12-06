package com.shy.admin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.SmsRecordForSendDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.vo.SmsRecordReqVo;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 短信管理 Controller
 * <p>提供短信充值记录、发送记录、批量发送、导出、短链接、小程序码等功能</p>
 *
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/sms")
@Tag(name = "短信管理")
public class AdminSmsController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminSmsController.class);
    private static final String DEFAULT_EXPORT_TITLE = "短信发送记录导出";
    @Resource
    private SmsService smsService;
    @Resource
    private OrderService orderService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private WxQrCodeUtil wxQrCodeUtil;
    @Resource
    private ShortLinkService shortLinkService;
    @Resource
    private ExportTaskService exportTaskService;

    /**
     * 获取充值短信记录
     *
     * @param shId  协会 id
     * @param page  页码
     * @param limit 每页条数
     * @return 充值记录列表及分页信息
     */
    @GetMapping("/recharge_list")
    @Operation(summary = "获取充值短信记录")
    public Object getRechargeList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer limit) {
        Map<String, Object> map = orderService.getSmSRechargeList(shId, page, limit);
        return ResponseUtil.ok(map);
    }

    /**
     * 获取短信发送记录
     *
     * @param shId     协会 id
     * @param page     页码
     * @param limit    每页条数
     * @param type     短信模板 id
     * @param mobile   手机号模糊匹配
     * @param result   发送状态：1 成功 0 失败 -1 状态不明
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param batchId  短信批次 id（选填）：批次详情弹窗只查该批次的记录
     * @return 发送记录列表及分页信息
     */
    @GetMapping("/record_list")
    @Operation(summary = "获取短信发送记录", parameters = {@Parameter(name = "type", description = "短信模板 id"), @Parameter(name = "mobile", description = "手机号模糊匹配"), @Parameter(name = "result", description = "短信发送状态，1 成功 0 失败 -1 状态不明"), @Parameter(name = "startTime", description = "短信发送日期时间范围"), @Parameter(name = "endTime", description = "短信发送日期时间范围"), @Parameter(name = "batchId", description = "短信批次 id，批次详情弹窗用")})
    public Object getSmsRecordList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) Integer type, @RequestParam(required = false) String mobile, @RequestParam(required = false) Integer result, @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime, @RequestParam(required = false) Long batchId) {
        Map<String, Object> map = smsService.getSmSRecordList(shId, page, limit, type, mobile, result, startTime, endTime, batchId);
        return ResponseUtil.ok(map);
    }

    /**
     * 导出短信发送记录
     *
     * @param reqVo   导出条件及标题
     * @param request HTTP 请求
     * @return 操作结果
     */
    @PostMapping("/exportRecords")
    @Operation(summary = "导出短信发送记录")
    public Object exportRecords(@RequestShId Integer shId, @RequestBody SmsRecordReqVo reqVo, HttpServletRequest request) {
        // 导出任务按登录租户落库，忽略请求体传入的 shId
        reqVo.setShId(shId);
        if (CommonUtil.isBlank(reqVo.getExportTitle())) {
            reqVo.setExportTitle(DEFAULT_EXPORT_TITLE);
        }
        exportTaskService.addTask(reqVo.getShId(), JsonUtils.objectToJson(reqVo), reqVo.getExportTitle(), TaskTypeEnum.SMS_RECORD_EXPORT, request);
        return ResponseUtil.ok();
    }

    /**
     * 获取短信批次列表（手动群发记录）
     * <p>成功/失败/状态不明 按短信记录实时聚合，不存冗余计数（网关回执会异步改状态）。</p>
     *
     * @param shId      协会 id
     * @param page      页码
     * @param limit     每页条数
     * @param startTime 群发时间起
     * @param endTime   群发时间止
     * @return 批次列表及分页信息
     */
    @GetMapping("/batch_list")
    @Operation(summary = "获取短信批次列表", parameters = {@Parameter(name = "startTime", description = "群发日期时间范围"), @Parameter(name = "endTime", description = "群发日期时间范围")})
    public Object getSmsBatchList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime) {
        return ResponseUtil.ok(smsService.getSmsBatchList(shId, page, limit, startTime, endTime));
    }

    /**
     * 获取单个短信批次详情（含实时计数）
     * <p>详情弹窗按批次号打开：一是「已重发」要跳到重发后的批次（不一定在列表当前分页里），
     * 二是停在弹窗时回执会改计数，按接口取最新更准。</p>
     *
     * @param shId    协会 id
     * @param batchId 批次 id
     * @return 批次详情
     */
    @GetMapping("/batch_detail")
    @Operation(summary = "获取短信批次详情")
    public Object getSmsBatchDetail(@RequestShId Integer shId, @RequestParam Long batchId) {
        return ResponseUtil.ok(smsService.getSmsBatchDetail(shId, batchId));
    }

    // 重发同样是"分钟级"操作（批量调网关）：处理中标记放到 5 分钟，避免执行期间锁过期被重试再起一份造成重复发送
    /**
     * 失败重发：把该批次发送失败（result=0）的短信作为一个新批次再发一次
     *
     * @param shId       协会 id
     * @param batchId    源批次 id
     * @param operatorId 操作人用户 id（登录态）
     * @return 重发产生的新批次 id
     */
    @PostMapping("/batch_resend")
    @AdminOperateLog(AdminOperateEnum.SMS_SEND)
    @Idempotent(ttlSeconds = 300)
    @Operation(summary = "失败短信重发")
    public Object resendFailedBatch(@RequestShId Integer shId, @RequestParam Long batchId, @RequestUser Long operatorId) {
        return ResponseUtil.ok(smsService.resendFailedBatch(shId, batchId, operatorId));
    }

    /**
     * 获取小程序页面短链接
     *
     * @param shId     协会 id
     * @param pagePath 小程序页面路径
     * @param query    查询参数
     * @return 短链接
     */
    @GetMapping("/getShortLink")
    @Operation(summary = "获取小程序页面短链接")
    public Object getShortLink(@RequestShId Integer shId, @RequestParam String pagePath, @RequestParam(required = false) String query) {
        String shortLink = shortLinkService.genShortLink(shId, pagePath, query);
        return ResponseUtil.ok(shortLink);
    }

    /**
     * 生成小程序码（无数量限制，参数为 scene）
     *
     * @param shId  协会 id
     * @param path  小程序页面路径
     * @param scene 场景值
     * @return 小程序码 base64 或 URL
     */
    @GetMapping("/getWxCode")
    @Operation(summary = "生成小程序码--无数量限制，参数为scene")
    public Object getWxCode(@RequestShId Integer shId, @RequestParam String path, @RequestParam String scene) {
        TkChamber chamber = chamberService.findById(shId);
        String wxaCode = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, shId, scene, false);
        return ResponseUtil.ok(wxaCode);
    }

    // 批量接口是"分钟级"操作（上千人的网关调用 + 逐行回查）：把处理中标记放到 5 分钟，避免执行期间锁过期、
    // 用户重试再起一份造成重复发送（按 @Idempotent 的约定，耗时可能超过默认 30 秒的接口必须显式声明）
    /**
     * 批量发送短信提醒
     *
     * @param dto        发送入参（公共字段在外层 + 逐行收件人标识；Excel 导入路径另带批次号）
     * @param operatorId 操作人用户 id（登录态），落短信批次的操作人
     * @return 操作结果
     */
    @PostMapping("/foreach_notice")
    @AdminOperateLog(AdminOperateEnum.SMS_SEND)
    @Idempotent(ttlSeconds = 300)
    @Operation(summary = "批量发送短信")
    public Object batchSendSms(@RequestShId Integer shId, @OperateLogParam @RequestBody SmsRecordForSendDto dto, @RequestUser Long operatorId) {
        dto.setShId(shId);
        smsService.sendMessageByParam(dto, operatorId);
        return ResponseUtil.ok();
    }

    /**
     * 短信发送密码
     *
     * @param dto 发送入参（含密码占位符）
     * @return 操作结果
     */
    @PostMapping("/sendPassword")
    @AdminOperateLog(AdminOperateEnum.SMS_SEND)
    @Operation(summary = "短信发送密码")
    @Idempotent
    public Object sendPassword(@RequestShId Integer shId, @OperateLogParam @RequestBody SmsRecordForSendDto dto) {
        dto.setShId(shId);
        smsService.sendPasswordByParam(dto);
        return ResponseUtil.ok();
    }

    /**
     * 按类型统计短信发送数量
     *
     * @param shId 协会 id
     * @return 各类型短信统计
     */
    @GetMapping("/getRecordCountByType")
    @Operation(summary = "短信统计")
    public Object getRecordCountByType(@RequestShId Integer shId) {
        Map<String, Object> map = smsService.getSmsRecordCountByType(shId);
        return ResponseUtil.ok(map);
    }

    /**
     * 修改某类短信的开关状态
     *
     * @param shId 协会 id
     * @param type 短信类型
     * @param id   配置 id
     * @return 操作结果
     */
    @PostMapping("/updateSmsCloseById")
    @Operation(summary = "修改某类短信的开关状态")
    public Object updateSmsCloseById(@RequestShId Integer shId, @RequestParam Integer type, @RequestParam String id) {
        chamberService.updateChamberCloseSmsById(shId, type, id);
        return ResponseUtil.ok();
    }

    /**
     * 短信服务商回调通知（发送状态回执）
     * <p>注意：返回格式需符合第三方约定，勿改为 ResponseUtil 包装</p>
     *
     * @param report 回执报告
     * @return 第三方约定的响应格式
     */
    @PostMapping("/dhNotify")
    @Operation(summary = "短信回执回调")
    public Object dhNotify(@RequestParam String report) {
        smsService.updateSendStatus(report);
        Map<String, String> map = new HashMap<>();
        map.put("status", "success");
        return map;
    }
}
