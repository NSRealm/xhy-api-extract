package com.shy.db.process.operator.resolver;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.service.AdminService;
import com.shy.db.service.UserService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 「机构管理员」类操作人的公共实现：operate_user 存机构 id（分会 / 专委会），候选人是该机构的管理员。
 *
 * <p>两类共用同一套取人规则，只是类型值不同（{@code committeeAdmin} / {@code branchAdmin}）。
 * 展示名沿用批量列表的历史口径：管理员姓名用逗号拼接。
 */
public abstract class AbstractBranchAdminResolver implements OperateUserResolver {

    @Resource
    protected AdminService adminService;

    @Resource
    protected UserService userService;

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        return distinctUserIds(findAdmins(ctx.getShId(), ctx.getOperateUser()));
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        return joinUsernames(distinctUserIds(findAdmins(ctx.getShId(), ctx.getOperateUser())));
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 本页机构 id 去重后一次查出全部机构管理员，再一次性取姓名，避免逐行查库
        Integer shId = firstShId(ctxList);
        List<Integer> branchIds = new ArrayList<>(new LinkedHashSet<>(ctxList.stream()
                .map(OperateUserContext::getOperateUser)
                .filter(id -> id != null && id > 0)
                .map(Long::intValue)
                .collect(Collectors.toList())));
        List<XhyAdmin> admins = shId == null || branchIds.isEmpty()
                ? Collections.emptyList()
                : safeList(adminService.findAdminByBranch(shId, branchIds));
        // 按机构分组，供逐行取用
        Map<Integer, List<XhyAdmin>> adminMap = admins.stream()
                .filter(admin -> admin.getAdminBranch() != null)
                .collect(Collectors.groupingBy(XhyAdmin::getAdminBranch));
        List<Long> allUserIds = admins.stream()
                .map(XhyAdmin::getUserId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, XhyUser> userMap = allUserIds.isEmpty()
                ? Collections.emptyMap() : userService.getByIds(allUserIds);

        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            OperateUserResolved resolved = new OperateUserResolved();
            Long branchId = ctx.getOperateUser();
            if (branchId != null && branchId > 0) {
                List<XhyAdmin> branchAdmins = adminMap.getOrDefault(branchId.intValue(), Collections.emptyList());
                List<Long> userIds = distinctUserIds(branchAdmins);
                resolved.setUserIds(userIds);
                resolved.setDisplayName(joinUsernames(userIds, userMap));
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }

    /** 取机构管理员：机构 id 非法时直接返回空，不白跑一次查询 */
    protected List<XhyAdmin> findAdmins(Integer shId, Long branchId) {
        if (shId == null || branchId == null || branchId <= 0 || branchId > Integer.MAX_VALUE) {
            return Collections.emptyList();
        }
        return safeList(adminService.findAdminByBranch(shId, Collections.singletonList(branchId.intValue())));
    }

    /** 管理员 → 去重后的 userId（按管理员表顺序，保持展示稳定） */
    private List<Long> distinctUserIds(List<XhyAdmin> admins) {
        if (CollUtil.isEmpty(admins)) {
            return Collections.emptyList();
        }
        return admins.stream()
                .map(XhyAdmin::getUserId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
    }

    private String joinUsernames(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return "";
        }
        return joinUsernames(userIds, userService.getByIds(userIds));
    }

    private String joinUsernames(List<Long> userIds, Map<Long, XhyUser> userMap) {
        if (CollUtil.isEmpty(userIds) || userMap == null || userMap.isEmpty()) {
            return "";
        }
        return userIds.stream()
                .map(userMap::get)
                .filter(Objects::nonNull)
                .map(XhyUser::getUsername)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
    }

    private List<XhyAdmin> safeList(List<XhyAdmin> admins) {
        return admins == null ? Collections.emptyList() : admins;
    }

    private Integer firstShId(List<OperateUserContext> ctxList) {
        for (OperateUserContext ctx : ctxList) {
            if (ctx.getShId() != null) {
                return ctx.getShId();
            }
        }
        return null;
    }
}
