package com.shy.db.spi.process;

/**
 * 流程节点引用只读 SPI（禅道 #4063）：由 {@code xhy-biz-process} 实现，供 {@code xhy-biz-admin} 消费。
 * <p>
 * 为什么方向是「process 出接口」：{@code xhy-biz-process} 已经依赖 {@code xhy-biz-admin}
 * （process 的 pom 依赖 admin），admin 不能反向依赖 process（会构成 Maven 环），
 * 所以「部门删除前查它是否被流程节点引用」这件事只能由 process 提供接口。
 */
public interface ProcessNodeRefReadSpi {

    /**
     * 是否存在引用该操作人的流程节点（未删除）。
     *
     * @param operateUserType 操作人类型，如 {@code "dept"}
     * @param operateUserId   操作人id（部门id）
     */
    boolean existsNodeUsingOperateUser(Integer shId, String operateUserType, Long operateUserId);

    /**
     * 同步节点上冗余的操作人名（部门改名时调用）。
     * <p>
     * 为什么要同步写：节点的 {@code operate_user_name} 是保存时的快照，而 {@code transNode()} 是按节点逐个调用的
     * （流程设置页列表、待办通过/驳回节点），若改成回显时经 SPI 实时查部门名会变成循环内查库；
     * 因此在部门改名时一次性 UPDATE 更划算，回显仍读快照。
     *
     * @return 受影响行数
     */
    int updateNodeOperateUserName(Integer shId, String operateUserType, Long operateUserId, String operateUserName);
}
