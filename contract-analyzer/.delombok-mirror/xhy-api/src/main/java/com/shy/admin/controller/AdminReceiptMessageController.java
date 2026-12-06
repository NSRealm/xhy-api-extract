package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.abstracts.notice.context.NoticeContext;
import com.shy.db.abstracts.notice.handler.AbstractNoticeHandler;
import com.shy.db.bo.ReceiptSendDto;
import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.ActivitySignUpNoticeQueryDto;
import com.shy.db.dto.ReceiptUserListQueryDto;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.shy.common.enums.StaticFieldPool.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/29
 */
@RestController
@RequestMapping("/admin/receiptMessage")
@Tag(name = "通知管理")
public class AdminReceiptMessageController {

    @Autowired
    private ReceiptMessageService receiptMessageService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Resource
    private NoticeContext noticeContext;

    @GetMapping("list")
    @Operation(summary = "已发送的通知列表")
    public Object list(@RequestShId Integer shId, Integer branchId, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Boolean sendStatus, String title, Integer type,
                       @LoginInfo XhyPrincipal principal) {
        // 发送机构过滤：分支机构管理员由登录身份强制收口，总会可按机构筛（0=本会，null=全部）
        Map<String, Object> list = receiptMessageService.getList(shId, branchId, principal.getAdminBranch(),
                sendStatus, type, title, page, size);
        return ResponseUtil.ok(list);
    }

    @PostMapping("create")
    @Operation(summary = "创建回执消息")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpReceiptMessage message,
                         @LoginInfo XhyPrincipal principal) {
        // 发送机构由登录身份决定，不接收前端传值
        receiptMessageService.insert(message, principal.getAdminBranch());
        return ResponseUtil.ok(message.getId());
    }

    @PostMapping("update")
    @Operation(summary = "编辑回执消息")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpReceiptMessage message,
                         @LoginInfo XhyPrincipal principal) {
        // 编辑只补空的发送机构，不覆盖已有归属（总会编辑机构消息时不改归属）
        receiptMessageService.update(message, principal.getAdminBranch(), message.getShId());
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    @Operation(summary = "回执消息详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        ZpReceiptMessage message = receiptMessageService.getDetail(id, true, shId);
        return ResponseUtil.ok(message);
    }

    @PostMapping("delete")
    @Operation(summary = "删除回执消息")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        receiptMessageService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("userList")
    @Operation(summary = "获取通知对象列表")
    public Object userList(@RequestBody @Validated ReceiptUserListQueryDto query) {
        if (!Arrays.asList(USERNAME.getColumnName(), MOBILE.getColumnName(), COMPANY_NAME.getColumnName()).contains(query.getField())) {
            return ResponseUtil.badArgumentValue();
        }
        Map<String, Object> userList = memberUserService.getUserListForNotice(query);
        return ResponseUtil.ok(userList);
    }

    @PostMapping("activityMemberList")
    @Operation(summary = "活动通知-会员维度对象列表")
    public Object activityMemberList(@RequestBody @Validated ActivityMemberNoticeQueryDto query) {
        if (!Arrays.asList(USERNAME.getColumnName(), MOBILE.getColumnName(), COMPANY_NAME.getColumnName()).contains(query.getField())) {
            return ResponseUtil.badArgumentValue();
        }
        Map<String, Object> userList = signUpUserService.getActivityMemberListForNotice(query);
        return ResponseUtil.ok(userList);
    }

    /**
     * 活动进行中的通知对象列表
     *
     * @param query status 1已报名 2未签到 3已签到
     */
    @PostMapping("activityUsers")
    @Operation(summary = "活动进行中的通知对象列表")
    public Object activityUsers(@RequestBody @Validated ActivitySignUpNoticeQueryDto query) {
        Map<String, Object> userList = signUpUserService.getUserListToNotice(query);
        return ResponseUtil.ok(userList);
    }

    /**
     * 资源分配中的通知对象列表
     */
    @GetMapping("noticeUsers")
    @Operation(summary = "资源分配中的通知对象列表",parameters = {
            @Parameter(name = "subjectId", description = "资源分配：resourceId, 在线培训：courseId, 会议排座：activityId"),
            @Parameter(name = "subjectType", description = "资源分配：1, 在线培训：2, 会议排座：3")
    })
    public Object noticeUsers(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam int subjectType) {
        AbstractNoticeHandler handler = noticeContext.getNoticeHandler(subjectType);
        return ResponseUtil.ok(handler.getUsersToNotice(shId, subjectId));
    }

    @PostMapping("noticeUsersSend")
    @Operation(summary = "发送通知",parameters = {
            @Parameter(name = "subjectId", description = "资源分配：resourceId, 在线培训：courseId, 会议排座：activityId"),
            @Parameter(name = "subjectType", description = "资源分配：1, 在线培训：2, 会议排座：3")
    })
    public Object noticeUsersSend(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam int subjectType,
                                  @RequestParam Long messageId, @RequestParam Integer sendType) {
        AbstractNoticeHandler handler = noticeContext.getNoticeHandler(subjectType);
        handler.sendUsersNotice(shId, subjectId, messageId, sendType);
        return ResponseUtil.ok();
    }

    @GetMapping("getSendUserInfos")
    @Operation(summary = "根据userId获取发送消息的用户信息")
    public Object getSendUserInfos(@RequestShId Integer shId, @RequestParam List<Long> userIds) {
        return ResponseUtil.ok(memberUserService.getSendUserInfos(shId, userIds));
    }

    /**
     * 消息通知支持excel模板 导入Excel获取 发送消息的对象，以及优惠码作为内容
     */
    @Operation(summary = "消息通知支持excel模板 导入Excel获取 发送消息的对象，以及优惠码作为内容")
    @PostMapping("uploadMessageTemplate")
    public Object uploadMessageTemplate(@RequestPart MultipartFile file, @RequestShId Integer shId) {
        return ResponseUtil.ok(receiptMessageService.uploadMessageTemplate(file, shId, true));
    }

    /**
     * 发送短信支持excel模板 导入Excel获取 发送短信的对象，以及内容
     */
    @Operation(summary="发送短信支持excel模板 导入Excel获取 发送短信的对象，以及内容")
    @PostMapping("uploadSmsTemplate")
    public Object uploadSmsTemplate(@RequestPart MultipartFile file, @RequestShId Integer shId) {
        return ResponseUtil.ok(receiptMessageService.uploadMessageTemplate(file, shId, false));
    }

    @Operation(summary="发送消息")
    @PostMapping("send")
    // 会真发短信（花钱）：同一管理员并发重复提交（双击/弱网重试）只放行一次；
    // 发送链路含 COS 上传，耗时可能超过默认 30 秒，故显式声明 10 分钟 TTL
    @Idempotent(ttlSeconds = 600)
    public Object send(@RequestBody @Validated ReceiptSendDto receiptDto) {
        // 收件人去重计数、短信余额校验、Excel 模板消息的每人正文渲染都在服务层（Controller 只做转发与响应包装）
        receiptMessageService.sendToMembers(receiptDto);
        return ResponseUtil.ok();
    }

    @GetMapping("receiptList")
    @Operation(summary="通知结果列表")
    public Object receiptList(@RequestShId Integer shId, @RequestParam Long id, Integer readStatus, @RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size, String keyword) {
        Map<String, Object> receiptList = receiptMessageService.getReceiptList(id, readStatus, keyword, page, size, shId);
        return ResponseUtil.ok(receiptList);
    }

    @GetMapping("notifyAgain")
    @Operation(summary="重新发送通知")
    public Object notifyAgain(@RequestShId Integer shId, @RequestParam Long receiptId) {
        receiptMessageService.notifyAgain(shId, receiptId);
        return ResponseUtil.ok();
    }
}
