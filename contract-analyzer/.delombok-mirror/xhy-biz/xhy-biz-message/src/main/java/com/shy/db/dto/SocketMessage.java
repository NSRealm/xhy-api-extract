package com.shy.db.dto;

/**
 * @author lxl
 * @Description webSocket发送消息实体类
 * @createTime 2023年01月10日 10:19:00
 */
public class SocketMessage<T> {
    /**
     * 消息类型 0-心跳 1-签到列表 2-live现场弹幕 3-个人表决结果 4-修改表决状态
     */
    private Integer type;
    private T data;

    public SocketMessage(Integer type, T data) {
        this.type = type;
        this.data = data;
    }

    @Override
    public String toString() {
        return "SocketMessage{" + "type=" + type + ", data=" + data + '}';
    }

    /**
     * 消息类型 0-心跳 1-签到列表 2-live现场弹幕 3-个人表决结果 4-修改表决状态
     */
    public Integer getType() {
        return this.type;
    }

    public T getData() {
        return this.data;
    }

    /**
     * 消息类型 0-心跳 1-签到列表 2-live现场弹幕 3-个人表决结果 4-修改表决状态
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setData(final T data) {
        this.data = data;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SocketMessage)) return false;
        final SocketMessage<?> other = (SocketMessage<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SocketMessage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        return result;
    }
}
