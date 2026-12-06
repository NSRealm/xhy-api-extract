package com.shy.common.sms;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import com.shy.common.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import javax.mail.internet.MimeMessage;

/**
 * @author Administrator
 */
@Service
public class MailUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MailUtil.class);
    @Autowired(required = false)
    private JavaMailSender javaMailSender;
    @Value("${spring.mail.username:notice@xiehuiyi.com}")
    private String fromMail;
    @Value("${mail.template.html.verCode}")
    private String emailHtml;

    public String sendVerifyCode(String email) {
        String nick = "协会易";
        String subject = "登录验证码";
        String verifyCode = RandomUtil.randomNumbers(4);
        String text = emailHtml.replace("@verCode", verifyCode);
        sendMail(nick, email, text, subject, true);
        return verifyCode;
    }

    @Async
    public String sendVerifyCode(String email, String verifyCode) {
        String nick = "协会易";
        String subject = "登录验证码";
        String text = emailHtml.replace("@verCode", verifyCode);
        sendMail(nick, email, text, subject, true);
        return verifyCode;
    }

    /**
     * 发送验证码邮件
     *
     * @param nick    发送人昵称
     * @param to      发送的邮件地址
     * @param text    邮件内容
     * @param subject 主题
     * @param isHtml  邮件内容是否为html
     */
    public void sendMail(String nick, String to, String text, String subject, boolean isHtml) {
        MimeMessage message;
        try {
            message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            if (CommonUtil.isBlank(nick)) {
                nick = "协会易";
            }
            helper.setFrom(fromMail, nick);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, isHtml);
            javaMailSender.send(message);
            log.info("邮件内容:" + text);
        } catch (Exception e) {
            log.error("邮件发送失败:" + e.getMessage());
            throw new ValidateException("邮件发送失败!");
        }
    }
}
