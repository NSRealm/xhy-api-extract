package com.shy.admin.dao;

import com.shy.common.util.JsonUtils;
import com.shy.db.dto.SocketMessage;
import org.springframework.stereotype.Component;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * @author lxl
 */
@Component
@ServerEndpoint("/websocket/{shId}/{activityId}")
public class WebsocketDao {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WebsocketDao.class);
    public static final CopyOnWriteArraySet<WebsocketDao> WEB_SOCKET_SET = new CopyOnWriteArraySet<>();
    private Session session;
    private Integer shId;
    private Integer activityId;
    private Date checkTime;
    private Boolean needInit;

    /**
     * 打开连接执行
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("shId") Integer shId, @PathParam("activityId") Integer activityId) {
        this.session = session;
        this.shId = shId;
        this.activityId = activityId;
        this.needInit = true;
        WEB_SOCKET_SET.add(this);
    }

    /**
     * 收到消息执行
     */
    @OnMessage
    public void onMessage(String message) {
        log.info("收到来自窗口" + getSid() + "的信息:" + message);
    }

    /**
     * 关闭连接执行
     */
    @OnClose
    public void onClose(Session session) throws IOException {
        log.info("websocket关闭连接:{}", getSid());
        session.close();
        WEB_SOCKET_SET.remove(this);
    }

    /**
     * 连接错误的时候执行
     */
    @OnError
    public void onError(Throwable error, Session session) throws IOException {
        log.error(error.getMessage(), error);
    }

    /**
     * 实现服务器主动推送
     */
    public void sendMessage(SocketMessage<?> message, boolean updateCheck) {
        try {
            this.session.getBasicRemote().sendText(JsonUtils.objectToJson(message));
            this.needInit = false;
            if (updateCheck) {
                checkTime = new Date();
            }
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 群发自定义消息
     */
    public static void sendInfo(SocketMessage<?> message, String sid) {
        log.info("推送消息到窗口{}，推送内容:{}", sid, message);
        for (WebsocketDao item : WEB_SOCKET_SET) {
            //这里可以设定只推送给这个sid的
            if (item.getSid().equals(sid)) {
                item.sendMessage(message, false);
            }
        }
    }

    public Integer getShId() {
        return shId;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public Boolean getNeedInit() {
        return needInit;
    }

    public String getSid() {
        return shId + "-" + activityId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        WebsocketDao that = (WebsocketDao) o;
        return Objects.equals(session, that.session) && Objects.equals(getSid(), that.getSid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(session, getSid());
    }
}
