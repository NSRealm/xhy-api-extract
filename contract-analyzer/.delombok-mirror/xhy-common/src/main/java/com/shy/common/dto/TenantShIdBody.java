package com.shy.common.dto;

/**
 * 租户请求体标记。
 *
 * <p>实现该接口的请求体，服务端会在参数校验前用当前登录租户覆盖 body 中的 shId，
 * 业务代码不再需要逐个方法 setShId。仅用于登录后租户内接口；跨租户代操作接口
 * 不要实现该接口，或在方法/控制器上标注 {@code @KeepBodyShId} 跳过覆盖。</p>
 */
public interface TenantShIdBody {

    /**
     * 设置租户 id。
     *
     * @param shId 当前登录租户 id
     */
    void setShId(Integer shId);
}
