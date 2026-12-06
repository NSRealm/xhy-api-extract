package com.shy.common.itfc;

import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.LoginBo;

/**
 * 安全校验所需的上下文查询扩展点。
 *
 * <p>安全校验拦截器被所有服务共用：持有本地数据源的服务（如 xhy-api）实现本接口后可直接查本地库，
 * 避免同一进程内的 Feign 自调用；没有实现的服务继续走 Feign。</p>
 */
public interface SecContextQuery {

    LoginBo findLogin(Long userId);

    ChamberBo getChamber(Integer shId);
}
