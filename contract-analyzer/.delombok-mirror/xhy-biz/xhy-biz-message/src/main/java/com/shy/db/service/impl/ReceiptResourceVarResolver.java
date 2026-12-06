package com.shy.db.service.impl;

import com.shy.common.bo.ActivityResourceMsgBo;
import com.shy.db.spi.receipt.ReceiptResourceVarSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 回执消息资源变量解析器（SPI 注册分发消费侧支撑件）：
 * List 注入全部 ReceiptResourceVarSpi 贡献者，按 paramCode 依次询问、首个有效结果即返回。
 * 无贡献者（如未引入活动域）时安全降级返回 null/空列表——消息域不再强依赖活动域。
 */
@Component
public class ReceiptResourceVarResolver {

    @Autowired(required = false)
    private List<ReceiptResourceVarSpi> resourceVarSpis;

    /**
     * 解析资源标题：首个返回非 null 的贡献者结果
     */
    public String resolveTitle(Integer shId, String paramCode, Integer paramId) {
        for (ReceiptResourceVarSpi spi : resourceVarSpis) {
            String title = spi.resolveTitle(shId, paramCode, paramId);
            if (title != null) {
                return title;
            }
        }
        return null;
    }

    /**
     * 解析资源消息变量列表：首个返回非空列表的贡献者结果
     */
    public List<ActivityResourceMsgBo> resolveVarList(Integer shId, String paramCode, Integer paramId) {
        for (ReceiptResourceVarSpi spi : resourceVarSpis) {
            List<ActivityResourceMsgBo> varList = spi.resolveVarList(shId, paramCode, paramId);
            if (varList != null && !varList.isEmpty()) {
                return varList;
            }
        }
        return Collections.emptyList();
    }
}
