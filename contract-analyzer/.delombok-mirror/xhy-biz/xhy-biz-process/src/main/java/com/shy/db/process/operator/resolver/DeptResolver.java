package com.shy.db.process.operator.resolver;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.spi.dept.SecretariatDeptReadSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 秘书处部门（{@code dept}）：operate_user 是部门 id，候选人是部门成员。
 *
 * <p>部门是独立业务实体（不是用户组），成员经部门域 SPI 取；部门与用户组是仅有的两种支持 and 会签的类型。
 */
@Component
public class DeptResolver implements OperateUserResolver {

    @Resource
    private SecretariatDeptReadSpi secretariatDeptReadSpi;

    @Override
    public String type() {
        return ProcessUserTypeEnum.DEPT.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long deptId = ctx.getOperateUser();
        if (deptId == null || deptId <= 0 || ctx.getShId() == null) {
            return Collections.emptyList();
        }
        Map<Long, List<Long>> deptUserMap = secretariatDeptReadSpi
                .mapUserIdsByDeptIds(ctx.getShId(), Collections.singletonList(deptId));
        if (deptUserMap == null) {
            return Collections.emptyList();
        }
        return deptUserMap.getOrDefault(deptId, Collections.emptyList());
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        Long deptId = ctx.getOperateUser();
        if (deptId == null || deptId <= 0 || ctx.getShId() == null) {
            return "";
        }
        Map<Long, String> deptNameMap = secretariatDeptReadSpi
                .mapDeptNameByIds(ctx.getShId(), Collections.singletonList(deptId));
        if (deptNameMap == null) {
            return "";
        }
        String deptName = deptNameMap.get(deptId);
        return deptName == null ? "" : deptName;
    }

    @Override
    public boolean supportsCountersign() {
        return true;
    }

    @Override
    public String countersignMissMessage() {
        // 与用户组区分提示，秘书处才能按「部门配置」去排查
        return "会签部门未配置成员，请联系秘书处检查流程设置！";
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 本页部门 id 去重后各查一次（部门名、部门成员），避免逐行调 SPI
        Integer shId = firstShId(ctxList);
        List<Long> deptIds = new ArrayList<>(new LinkedHashSet<>(ctxList.stream()
                .map(OperateUserContext::getOperateUser)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toList())));
        Map<Long, String> deptNameMap = new HashMap<>(deptIds.size());
        Map<Long, List<Long>> deptUserMap = new HashMap<>(deptIds.size());
        if (CollUtil.isNotEmpty(deptIds) && shId != null) {
            Map<Long, String> names = secretariatDeptReadSpi.mapDeptNameByIds(shId, deptIds);
            if (names != null) {
                deptNameMap = names;
            }
            Map<Long, List<Long>> users = secretariatDeptReadSpi.mapUserIdsByDeptIds(shId, deptIds);
            if (users != null) {
                deptUserMap = users;
            }
        }
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long deptId = ctx.getOperateUser();
            OperateUserResolved resolved = new OperateUserResolved();
            if (deptId != null && deptId > 0) {
                resolved.setUserIds(deptUserMap.getOrDefault(deptId, Collections.emptyList()));
                String deptName = deptNameMap.get(deptId);
                resolved.setDisplayName(deptName == null ? "" : deptName);
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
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
