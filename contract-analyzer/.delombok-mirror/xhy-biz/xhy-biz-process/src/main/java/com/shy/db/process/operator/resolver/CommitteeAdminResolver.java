package com.shy.db.process.operator.resolver;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import org.springframework.stereotype.Component;

/**
 * 专委会管理员（{@code committeeAdmin}）：operate_user 存机构 id（任职审核节点在运行期写入机构 id）。
 */
@Component
public class CommitteeAdminResolver extends AbstractBranchAdminResolver {

    @Override
    public String type() {
        return ProcessUserTypeEnum.COMMITTEE_ADMIN.getType();
    }
}
