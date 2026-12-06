package com.shy.db.process.operator.resolver;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import org.springframework.stereotype.Component;

/**
 * 分会管理员（{@code branchAdmin}）：operate_user 存分支机构 id。
 *
 * <p>两个出处：①「分支机构审核」节点进入时由处理器写入流程实例；②审批节点配置成「分支机构-管理员」。
 */
@Component
public class BranchAdminResolver extends AbstractBranchAdminResolver {

    @Override
    public String type() {
        return ProcessUserTypeEnum.BRANCH_ADMIN.getType();
    }
}
