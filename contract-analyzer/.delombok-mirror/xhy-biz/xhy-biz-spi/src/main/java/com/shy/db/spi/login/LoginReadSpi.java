package com.shy.db.spi.login;

import com.shy.common.bo.LoginBo;

import java.util.List;
import java.util.Map;

/**
 * 登录信息只读 SPI。
 */
public interface LoginReadSpi {

    LoginBo getByUserId(Long userId);

    Map<Long, LoginBo> getByUserIds(Integer shId, List<Long> userIds);
}
