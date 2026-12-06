package com.shy.db.process.operator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作人解析策略：一种「操作人类型」一个实现类，取人规则全部收敛在实现里。
 *
 * <p>4 个调用场景（节点通知 / 审批权限 / 当前审批人展示 / 会签成员）都只通过
 * {@link OperateUserResolverRegistry} 委托，不再自己判断类型；新增一种类型只要新增一个实现类。
 */
public interface OperateUserResolver {

    /** 对应的操作人类型，取值见 ProcessUserTypeEnum#getType() */
    String type();

    /** 审批候选人：为空表示「该节点当前没有可审批的人」 */
    List<Long> resolveUserIds(OperateUserContext ctx);

    /** 展示名：为空表示界面不显示审批人 */
    String displayName(OperateUserContext ctx);

    /**
     * 通知对象：默认与审批候选人一致。
     * 单位管理员是例外——审批权覆盖全单位用户，但通知只发主管理员（历史上就这么发，避免一次推几百人）。
     */
    default List<Long> notifyUserIds(OperateUserContext ctx) {
        return resolveUserIds(ctx);
    }

    /** 是否支持 and 会签（全员通过才流转）：目前只有用户组、部门支持 */
    default boolean supportsCountersign() {
        return false;
    }

    /** 会签节点解析不到成员时的提示语；不同容器给不同口径，秘书处才能按对应配置去排查 */
    default String countersignMissMessage() {
        return "会签成员未配置，请联系秘书处检查流程设置！";
    }

    /**
     * 批量解析（列表展示场景）。
     *
     * <p>默认逐条解析；容器型类型（用户组 / 部门 / 单位 / 机构管理员）应覆盖本方法，
     * 把该类型的查询合并成一次 IN，避免列表页 N+1。
     */
    default Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            OperateUserResolved resolved = new OperateUserResolved();
            resolved.setUserIds(resolveUserIds(ctx));
            resolved.setDisplayName(displayName(ctx));
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }
}
