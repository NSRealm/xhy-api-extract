package com.shy.third.fddprint.dto;
/**
 * @author timel
 * @date 2023/3/9
 */
public class BaseApiResponse<T> {
    private Integer code;

    private String desc;

    private T data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

}
