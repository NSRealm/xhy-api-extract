package com.shy.server;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.SubscribeTemplateService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/server/message")
public class MessageServer {

    @Resource
    private SubscribeTemplateService subscribeTemplateService;

    @PostMapping("/pushSubscribeTemplate")
    public void pushSubscribeTemplate(@RequestParam Integer shId, @RequestParam Long userId, @RequestParam Long id, @RequestParam int messageType, String formatContent) {
        VarReplaceBo varReplaceBo = VarReplaceBo.builder().content(formatContent).build();
        subscribeTemplateService.push(shId, userId, id, SystemMessageTypeEnum.getByType(messageType), varReplaceBo, null);
    }

    @PostMapping("/pushSubscribeTemplateBatch")
    public void pushSubscribeTemplateBatch(@RequestParam Integer shId, @RequestParam List<Long> userIds, Long id, @RequestParam int messageType, String formatContent) {
        VarReplaceBo varReplaceBo = VarReplaceBo.builder().content(formatContent).build();
        for (Long userId : userIds) {
            subscribeTemplateService.push(shId, userId, id, SystemMessageTypeEnum.getByType(messageType), varReplaceBo, null);
        }
    }

}
