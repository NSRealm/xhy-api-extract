package com.shy.db.process.operator;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.CommonUtil;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 操作人解析统一出口：按「操作人类型」找到对应实现，4 个调用场景只依赖本类。
 *
 * <p>未知 / 空类型不猜含义：通知与展示按「无人」处理（不再把 operateUser 当 userId），
 * 审批权限按「无权限」拒绝 —— 静默兜底会把机构 id 当用户 id 用，比明确失败危险得多。
 */
@Component
public class OperateUserResolverRegistry {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OperateUserResolverRegistry.class);
    /**
     * 操作人类型 → 解析器
     */
    private final Map<String, OperateUserResolver> resolverMap;

    public OperateUserResolverRegistry(List<OperateUserResolver> resolvers) {
        Map<String, OperateUserResolver> map = new HashMap<>(16);
        for (OperateUserResolver resolver : resolvers) {
            OperateUserResolver previous = map.put(resolver.type(), resolver);
            if (previous != null) {
                // 同一类型挂了两个实现：宁可启动失败，也不要运行时随机命中其中一个
                throw new IllegalStateException("操作人类型重复注册：" + resolver.type() + "，冲突实现：" + previous.getClass().getName() + " / " + resolver.getClass().getName());
            }
        }
        this.resolverMap = Collections.unmodifiableMap(map);
    }

    /**
     * 解析结果（候选人 + 展示名）：未知类型返回空结果
     */
    public OperateUserResolved resolve(OperateUserContext ctx) {
        OperateUserResolver resolver = findResolver(ctx);
        if (resolver == null) {
            return OperateUserResolved.empty();
        }
        OperateUserResolved resolved = new OperateUserResolved();
        resolved.setUserIds(safeUserIds(resolver.resolveUserIds(ctx)));
        String displayName = resolver.displayName(ctx);
        resolved.setDisplayName(displayName == null ? "" : displayName);
        return resolved;
    }

    /**
     * 通知对象：未知类型返回空列表（不发通知）
     */
    public List<Long> notifyUserIds(OperateUserContext ctx) {
        OperateUserResolver resolver = findResolver(ctx);
        if (resolver == null) {
            return Collections.emptyList();
        }
        return safeUserIds(resolver.notifyUserIds(ctx));
    }

    /**
     * 审批权限：当前登录人是否在本节点候选人内；未知类型拒绝
     */
    public boolean canAudit(OperateUserContext ctx) {
        if (ctx == null || ctx.getAuditUserId() == null) {
            return false;
        }
        OperateUserResolver resolver = findResolver(ctx);
        if (resolver == null) {
            // 未知类型已在上面的 findResolver 里打过 warn，这里直接拒绝
            return false;
        }
        return safeUserIds(resolver.resolveUserIds(ctx)).contains(ctx.getAuditUserId());
    }

    /**
     * 批量解析：按类型分组后交给对应实现预取，避免列表页逐行查库。
     * 未知类型按「无人」处理，只按类型打一次 warn（不逐行刷日志）。
     */
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        Map<Long, OperateUserResolved> result = new HashMap<>(16);
        if (CollUtil.isEmpty(ctxList)) {
            return result;
        }
        // 保持顺序分组，日志与结果稳定；空类型统一归到空串键上，便于只 warn 一次
        Map<String, List<OperateUserContext>> grouped = new LinkedHashMap<>();
        for (OperateUserContext ctx : ctxList) {
            if (ctx == null || ctx.getProcessId() == null) {
                continue;
            }
            String type = ctx.getOperateUserType() == null ? "" : ctx.getOperateUserType();
            grouped.computeIfAbsent(type, key -> new ArrayList<>()).add(ctx);
        }
        for (Map.Entry<String, List<OperateUserContext>> entry : grouped.entrySet()) {
            OperateUserResolver resolver = resolverMap.get(entry.getKey());
            if (resolver == null) {
                warnUnknownType(entry.getValue().get(0));
                for (OperateUserContext ctx : entry.getValue()) {
                    result.put(ctx.getProcessId(), OperateUserResolved.empty());
                }
                continue;
            }
            Map<Long, OperateUserResolved> resolvedMap = resolver.resolveBatch(entry.getValue());
            if (resolvedMap != null) {
                result.putAll(resolvedMap);
            }
        }
        return result;
    }

    /**
     * 该类型是否支持 and 会签
     */
    public boolean supportsCountersign(String operateUserType) {
        OperateUserResolver resolver = resolverMap.get(normalizeType(operateUserType));
        return resolver != null && resolver.supportsCountersign();
    }

    /**
     * 会签成员：类型不支持会签时返回空（调用方已用 supportsCountersign 拦过，这里不再 warn）
     */
    public List<Long> countersignUserIds(OperateUserContext ctx) {
        OperateUserResolver resolver = resolverMap.get(normalizeType(ctx == null ? null : ctx.getOperateUserType()));
        if (resolver == null || !resolver.supportsCountersign()) {
            return Collections.emptyList();
        }
        return safeUserIds(resolver.resolveUserIds(ctx));
    }

    /**
     * 会签解析不到成员时的提示语
     */
    public String countersignMissMessage(String operateUserType) {
        OperateUserResolver resolver = resolverMap.get(normalizeType(operateUserType));
        return resolver == null ? "会签成员未配置，请联系秘书处检查流程设置！" : resolver.countersignMissMessage();
    }

    /**
     * 找解析器；找不到时打 warn 并返回 null
     */
    private OperateUserResolver findResolver(OperateUserContext ctx) {
        if (ctx == null) {
            return null;
        }
        OperateUserResolver resolver = resolverMap.get(normalizeType(ctx.getOperateUserType()));
        if (resolver == null) {
            warnUnknownType(ctx);
        }
        return resolver;
    }

    private void warnUnknownType(OperateUserContext ctx) {
        log.warn("未识别的操作人类型，按无人处理：shId={}, processId={}, nodeId={}, operateUserType={}, operateUser={}", ctx.getShId(), ctx.getProcessId(), ctx.getNodeId(), ctx.getOperateUserType(), ctx.getOperateUser());
    }

    /**
     * null 类型统一成空串，避免 map.get(null) 在不同 Map 实现上的行为差异
     */
    private String normalizeType(String operateUserType) {
        return CommonUtil.isBlank(operateUserType) ? "" : operateUserType;
    }

    /**
     * 解析器可能返回 null / 含 null 的列表，统一清洗掉，避免把 null 当 userId 传下去
     */
    private List<Long> safeUserIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        // LinkedHashSet 去重又保序：候选人顺序影响界面上的展示顺序
        Set<Long> cleaned = new LinkedHashSet<>(userIds.size());
        for (Long userId : userIds) {
            if (userId != null && userId > 0) {
                cleaned.add(userId);
            }
        }
        return new ArrayList<>(cleaned);
    }
}
