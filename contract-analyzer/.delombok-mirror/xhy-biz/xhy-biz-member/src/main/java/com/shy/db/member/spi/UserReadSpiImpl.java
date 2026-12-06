package com.shy.db.member.spi;

import com.shy.common.bo.UserBo;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserQueryService;
import com.shy.db.spi.user.UserReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * {@link UserReadSpi} 实现：只依赖 UserQueryService（其实现仅注入 XhyUserMapper），
 * 不注入任何写服务，因此不会成为 Bean 环的一环（xhy Bean 循环依赖治理 #4049 环1）。
 */
@Service
public class UserReadSpiImpl implements UserReadSpi {

    @Autowired
    private UserQueryService userQueryService;

    @Override
    public UserBo getById(Long userId) {
        if (userId == null) {
            return null;
        }
        return toBo(userQueryService.getById(userId));
    }

    @Override
    public Map<Long, UserBo> getByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhyUser> users = userQueryService.getByIds(userIds);
        if (users.isEmpty()) {
            return Collections.emptyMap();
        }
        // 保持查询返回顺序（LinkedHashMap），供导出等场景稳定输出
        return users.values().stream()
                .filter(Objects::nonNull)
                .map(this::toBo)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(UserBo::getId, dto -> dto, (a, b) -> a, LinkedHashMap::new));
    }

    private UserBo toBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
