package com.shy.db.process.operator.resolver;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyUser;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.service.UserService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * 指定用户（{@code user}）：operate_user 就是 userId，候选人只有本人。
 */
@Component
public class UserIdResolver implements OperateUserResolver {

    @Resource
    private UserService userService;

    @Override
    public String type() {
        return ProcessUserTypeEnum.USER_ID.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long userId = ctx.getOperateUser();
        // 0 / null 不是合法用户：视为无人，避免把 0 当 userId 参与权限判定
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        return Collections.singletonList(userId);
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        Long userId = ctx.getOperateUser();
        if (userId == null || userId <= 0) {
            return "";
        }
        XhyUser user = userService.getById(userId);
        return user == null || user.getUsername() == null ? "" : user.getUsername();
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 本页指定用户一次性查出来（列表里的操作人基本不重复，去重后一次 IN）
        List<Long> userIds = new ArrayList<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long userId = ctx.getOperateUser();
            if (userId != null && userId > 0) {
                userIds.add(userId);
            }
        }
        Map<Long, XhyUser> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userService.getByIds(new ArrayList<>(new LinkedHashSet<>(userIds)));
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long userId = ctx.getOperateUser();
            OperateUserResolved resolved = new OperateUserResolved();
            if (userId != null && userId > 0) {
                resolved.setUserIds(Collections.singletonList(userId));
                XhyUser user = userMap.get(userId);
                resolved.setDisplayName(user == null || user.getUsername() == null ? "" : user.getUsername());
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }
}
