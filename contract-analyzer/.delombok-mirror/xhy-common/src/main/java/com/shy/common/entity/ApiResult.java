package com.shy.common.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 通用响应对象
 * @author ：ZhaoYuhao
 * @date   ：2025/3/14 10:34
 */
public class ApiResult<T> implements Serializable {
    @Schema(description = "响应码")
    private Integer errno;
    @Schema(description = "响应信息")
    private String errmsg;
    @Schema(description = "响应数据")
    private T data;

    public static <T> ApiResult<T> ok() {
        return new ApiResult<>(0, "成功", null);
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(0, "成功", data);
    }

    public static <T> ApiResult<T> ok(Integer errno, String errmsg, T data) {
        if (errno == null) {
            errno = 0;
        }
        if (errmsg == null) {
            errmsg = "成功";
        }
        return new ApiResult<>(errno, errmsg, data);
    }

    public static <T> ApiResult<T> fail() {
        return new ApiResult<>(-1, "错误", null);
    }

    public static <T> ApiResult<T> fail(Integer errno, String errmsg) {
        return new ApiResult<>(errno, errmsg, null);
    }

    public static <T> ApiResult<T> fail(Integer errno, String errmsg, T data) {
        if (errno == null) {
            errno = -1;
        }
        if (errmsg == null) {
            errmsg = "错误";
        }
        return new ApiResult<>(errno, errmsg, data);
    }

    public static ApiResult<Object> checkFail() {
        return fail(102, "账号未审核通过");
    }

    public static ApiResult<Object> unauthorized(String msg) {
        return fail(401, msg);
    }

    public static ApiResult<Object> badArgument() {
        return fail(443, "参数不对");
    }

    public static ApiResult<Object> badArgumentValue() {
        return fail(445, "参数值不对");
    }

    public static ApiResult<Object> noResource() {
        return fail(426, "无访问权限！");
    }

    public static ApiResult<Object> unLogin() {
        return fail(556, "请先登录！");
    }

    public static ApiResult<Object> serious() {
        return fail(502, "系统内部错误");
    }

    public static ApiResult<Object> unSupport() {
        return fail(533, "暂不支持！");
    }

    public static ApiResult<Object> reLogin() {
        return fail(556, "未找到登录信息，请重新登录");
    }

    public static ApiResult<Object> levelUp() {
        return fail(509, "请升级小程序版本！");
    }

    public Integer getErrno() {
        return this.errno;
    }

    public String getErrmsg() {
        return this.errmsg;
    }

    public T getData() {
        return this.data;
    }

    public void setErrno(final Integer errno) {
        this.errno = errno;
    }

    public void setErrmsg(final String errmsg) {
        this.errmsg = errmsg;
    }

    public void setData(final T data) {
        this.data = data;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ApiResult)) return false;
        final ApiResult<?> other = (ApiResult<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$errno = this.getErrno();
        final Object other$errno = other.getErrno();
        if (this$errno == null ? other$errno != null : !this$errno.equals(other$errno)) return false;
        final Object this$errmsg = this.getErrmsg();
        final Object other$errmsg = other.getErrmsg();
        if (this$errmsg == null ? other$errmsg != null : !this$errmsg.equals(other$errmsg)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ApiResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $errno = this.getErrno();
        result = result * PRIME + ($errno == null ? 43 : $errno.hashCode());
        final Object $errmsg = this.getErrmsg();
        result = result * PRIME + ($errmsg == null ? 43 : $errmsg.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ApiResult(errno=" + this.getErrno() + ", errmsg=" + this.getErrmsg() + ", data=" + this.getData() + ")";
    }

    public ApiResult() {
    }

    public ApiResult(final Integer errno, final String errmsg, final T data) {
        this.errno = errno;
        this.errmsg = errmsg;
        this.data = data;
    }
}
