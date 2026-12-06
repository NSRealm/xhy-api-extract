package com.shy.db.event;

import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyUserMessage;
import java.util.List;
import java.util.Map;

/**
 * 后台代报名通知事件（signup 域内部事件）—— 代报名写库提交后，由 {@code SignUpAsyncListener} 异步批量推送。
 * <p>
 * 推送属外部副作用：放到事务提交后异步执行，推送失败只记日志、不影响代报名结果。
 * 消息体（含短信内容）由发布方在提交前组装好，监听器只负责投递，避免异步线程再查一次数据。
 */
public class SignUpAdminBatchPushEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 消息类型（xhy_user_message.type）
     */
    private final Integer messageType;
    /**
     * 待推送的站内消息（发布方已组装，含标题与短信内容）
     */
    private final List<XhyUserMessage> messageList;
    /**
     * 收件人资料（按 userId 索引，供回执/短信渠道使用）
     */
    private final Map<Long, XhyUser> userMap;

    public SignUpAdminBatchPushEvent(Integer shId, Integer messageType, List<XhyUserMessage> messageList, Map<Long, XhyUser> userMap) {
        this.shId = shId;
        this.messageType = messageType;
        this.messageList = messageList;
        this.userMap = userMap;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 消息类型（xhy_user_message.type）
     */
    public Integer getMessageType() {
        return this.messageType;
    }

    /**
     * 待推送的站内消息（发布方已组装，含标题与短信内容）
     */
    public List<XhyUserMessage> getMessageList() {
        return this.messageList;
    }

    /**
     * 收件人资料（按 userId 索引，供回执/短信渠道使用）
     */
    public Map<Long, XhyUser> getUserMap() {
        return this.userMap;
    }
}
