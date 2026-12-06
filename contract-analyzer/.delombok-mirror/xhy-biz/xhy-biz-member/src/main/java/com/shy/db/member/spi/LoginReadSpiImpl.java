package com.shy.db.member.spi;

import com.shy.common.bo.LoginBo;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.support.LoginQuerySupport;
import com.shy.db.spi.login.LoginReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 登录信息只读 SPI（供其它业务域读取登录/用户关联信息）。
 * <p>
 * 只注入 mapper-only 的 {@link LoginQuerySupport}，不注入聚合门面 LoginService：
 * 本 SPI 被活动/报名/证书/订单等多个域注入，一旦在这里注入门面，就会把 member 域整张图谱
 * 拉进这些域的创建路径并形成装配环（#4049 环治理，与 MemberReadSpiImpl 改薄同款做法）。
 */
@Service
public class LoginReadSpiImpl implements LoginReadSpi {

    @Autowired
    private LoginQuerySupport loginQuerySupport;

    @Override
    public LoginBo getByUserId(Long userId) {
        return toBo(loginQuerySupport.getByUserId(userId));
    }

    @Override
    public Map<Long, LoginBo> getByUserIds(Integer shId, List<Long> userIds) {
        Map<Long, ZpLogin> loginMap = loginQuerySupport.getByUserIds(shId, userIds);
        return loginMap.values().stream()
                .filter(Objects::nonNull)
                .map(this::toBo)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(LoginBo::getUserId, e -> e, (a, b) -> a, LinkedHashMap::new));
    }

    private LoginBo toBo(ZpLogin login) {
        if (login == null) {
            return null;
        }
        LoginBo bo = new LoginBo();
        BeanUtils.copyProperties(login, bo);
        return bo;
    }
}
