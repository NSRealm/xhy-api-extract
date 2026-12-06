package com.shy.db.notice.handler;

import com.shy.common.bo.UserBo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.sms.MailUtil;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeHandler;
import com.shy.db.notice.NoticeParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author ljh
 * @Description 邮件通知
 */
@Component
public class MailNoticeHandler implements NoticeHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MailNoticeHandler.class);
    @Autowired
    private MailUtil mailUtil;

    @Override
    public Integer notice(NoticeParam param) {
        SystemMessageTypeEnum messageType = param.getMessageType();
        if (messageType == null || !param.getSendType().equals(ReceiptSendTypeEnum.ALL.getId()) || param.getUser() == null || StringUtils.isBlank(param.getUser().getEmail())) {
            return -1;
        }
        //链接添加a标签
        String link = param.getVarReplaceBo().getLink();
        link = "<a href=\"" + link + "\"class=\"link\">" + link + "</a>";
        param.getVarReplaceBo().setLink(link);
        String content = genSendContent(param);
        return sendMail(content, messageType.getTag(), param.getUser(), param.getChamber());
    }

    // 发送邮件通知
    private Integer sendMail(String content, String tag, XhyUser user, ChamberBo chamber) {
        // 相关链接
        String css = "<style>*{margin:0;padding:0}.main{}.link{text-decoration:underline;color:blue}" + ".link:hover{text-decoration:underline}</style>";
        // 添加css
        content = css + "<div class=\"main\">" + content + "</div>";
        try {
            mailUtil.sendMail(chamber.getName(), user.getEmail(), content, tag, true);
            return 4;
        } catch (Exception e) {
            log.error("邮件发送失败，地址：{}，{}", user.getEmail(), e.getMessage());
            return -1;
        }
    }

    @Override
    public Integer sortOrder() {
        return 4;
    }
}
