package com.shy.db.spi.receipt;

import com.shy.common.bo.ActivityResourceMsgBo;

import java.util.Collections;
import java.util.List;

/**
 * 回执消息资源变量解析贡献者：按 paramCode 分派（SPI 注册分发模式）。
 * 各业务域实现本契约（default 空实现），消费方 List 注入遍历——缺失实现天然安全，
 * 消息域不再强依赖活动域。
 */
public interface ReceiptResourceVarSpi {

    /** 活动资源分配（resourceId 维度） */
    String CODE_ACTIVITY_RESOURCE = "activityResource";

    /** 会议排座（activityId 维度） */
    String CODE_MEETING_SEAT = "meetingSeat";

    /**
     * 解析资源标题：返回 null 表示本实现不处理该 code 或资源不存在
     */
    default String resolveTitle(Integer shId, String paramCode, Integer paramId) {
        return null;
    }

    /**
     * 解析资源消息变量列表：返回空列表表示本实现不处理该 code 或无数据
     */
    default List<ActivityResourceMsgBo> resolveVarList(Integer shId, String paramCode, Integer paramId) {
        return Collections.emptyList();
    }
}
