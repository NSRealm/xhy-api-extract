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
 * 申请人（{@code applyUser}）：operate_user 不存人，取流程实例上的申请人。
 */
@Component
public class ApplyUserResolver implements OperateUserResolver {

    @Resource
    private UserService userService;

    @Override
    public String type() {
        return ProcessUserTypeEnum.APPLY_USER.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long applyUserId = ctx.resolveApplyUserId();
        // 历史流程可能没有申请人：视为无人，不能把 null 当 userId 传下去
        if (applyUserId == null || applyUserId <= 0) {
            return Collections.emptyList();
        }
        return Collections.singletonList(applyUserId);
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        Long applyUserId = ctx.resolveApplyUserId();
        if (applyUserId == null || applyUserId <= 0) {
            return "";
        }
        XhyUser user = userService.getById(applyUserId);
        return user == null || user.getUsername() == null ? "" : user.getUsername();
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 本页申请人一次性查出来，避免列表逐行查用户表
        Map<Long, Long> applyUserMap = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long applyUserId = ctx.resolveApplyUserId();
            if (applyUserId != null && applyUserId > 0) {
                applyUserMap.put(ctx.getProcessId(), applyUserId);
            }
        }
        Map<Long, XhyUser> userMap = applyUserMap.isEmpty() ? Collections.emptyMap()
                : userService.getByIds(new ArrayList<>(new LinkedHashSet<>(applyUserMap.values())));
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long applyUserId = applyUserMap.get(ctx.getProcessId());
            OperateUserResolved resolved = new OperateUserResolved();
            if (applyUserId != null) {
                resolved.setUserIds(Collections.singletonList(applyUserId));
                XhyUser user = userMap.get(applyUserId);
                resolved.setDisplayName(user == null || user.getUsername() == null ? "" : user.getUsername());
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }
}
