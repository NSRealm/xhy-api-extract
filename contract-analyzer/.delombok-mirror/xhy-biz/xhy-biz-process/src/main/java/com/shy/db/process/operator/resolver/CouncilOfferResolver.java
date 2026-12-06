package com.shy.db.process.operator.resolver;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import org.springframework.stereotype.Component;

/**
 * 理事会任职（{@code councilOffer}）：operate_user 固定为总会(0)，职务 id 在节点的 operate_user_id 上，
 * 候选人是「总会 + 该职务」的在任任职人。
 *
 * <p>与分支机构任职只有机构口径不同（固定 0 vs 发起分会），取人与取名规则完全一样，
 * 故直接继承 {@link BranchOfferResolver}（它内部按上下文里的 operateUserType 分发到
 * {@link com.shy.db.process.pipeline.node.OrgOperatorSupport}），本类只登记自己的类型。
 */
@Component
public class CouncilOfferResolver extends BranchOfferResolver {

    @Override
    public String type() {
        return ProcessUserTypeEnum.COUNCIL_OFFER.getType();
    }
}
