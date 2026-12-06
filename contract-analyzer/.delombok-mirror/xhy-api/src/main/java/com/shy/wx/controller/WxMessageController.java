package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberServiceService;
import com.shy.db.service.MessageService;
import com.shy.db.service.ReceiptMessageService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${minaCp.name}/wx/message")
public class WxMessageController {

    @Autowired
    private MessageService messageService;
    @Autowired
    private ReceiptMessageService receiptMessageService;
    @Autowired
    private MemberServiceService memberServiceService;

    @PostMapping("/{id}/read")
    public Object read(@PathVariable Long id, @RequestParam(defaultValue = "1") Integer readStatus) {
        XhyUserMessage message = messageService.readById(id, readStatus);
        //服务窗口咨询设为待处理
        if(SystemMessageTypeEnum.MEMBER_SERVICE_NOTICE.getType() == message.getType() && readStatus == 1){
            memberServiceService.updateConsultStatus(message.getLinkId(), 0);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("receiptMessages")
    @ApiDeprecated(version = "2.8.9")
    public Object receiptMessages(@RequestParam Long userId, @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "1") Integer version) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("messages")
    public Object messages(@RequestUser Long userId, @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size){
        List<XhyUserMessage> messages = receiptMessageService.getMessages(userId, page, size);
        return ResponseUtil.ok(messages);
    }

    @GetMapping("receiptDetail")
    public Object receiptDetail(@RequestParam Long receiptId, @RequestUser Long userId, Long messageId) {
        ZpReceiptMessage message = receiptMessageService.getDetailWithUser(receiptId, userId, messageId);
        return ResponseUtil.ok(message);
    }

    @PostMapping("updateReceiptAttachment")
    public Object updateReceiptAttachment(@RequestParam Long receiptId, @RequestParam String attachment) {
        receiptMessageService.updateReceiptAttachment(receiptId, attachment);
        return ResponseUtil.ok();
    }

    @PostMapping("deal")
    public Object dealReceipt(@RequestUser Long userId, @RequestParam Long messageId,
                              @RequestParam Long receiptId, String reply) {
        ZpReceiptMessage detail = receiptMessageService.getDetail(receiptId, false);
        if (detail.getConfirmType() == 3 && StringUtils.isBlank(reply)) {
            return ResponseUtil.fail(456, "请填写您的回复！");
        }
        messageService.dealReceipt(userId, messageId, reply);
        return ResponseUtil.ok();
    }

    @GetMapping("unReadCount")
    public Object unReadCount(@RequestUser(false) Long userId, Integer shId) {
        if (userId == 0) {
            return ResponseUtil.ok(0);
        }
        //未读消息数
        int unReadMessageCount = messageService.getUnReadMessageCountForWx(shId, userId);
        
        return ResponseUtil.ok(unReadMessageCount);
    }

}
