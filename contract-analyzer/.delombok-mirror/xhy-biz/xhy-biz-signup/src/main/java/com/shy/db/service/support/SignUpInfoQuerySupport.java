package com.shy.db.service.support;

import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.entity.XhySignUpInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 报名活动信息（{@code XhySignUpInfo}）只读查询支撑（signup 域，只依赖 {@link XhySignUpInfoMapper}）。
 * <p>
 * 由 {@code SignUpInfoServiceImpl#getSignUpInfoById}（一行 mapper 透传）下沉而来，逻辑完全一致。
 * 目的：signup 域内多处（如 {@code SignUpFeeServiceImpl}）需要按 id 取报名信息，
 * 原先直接注入 {@code SignUpInfoService}，与 SignUpInfoServiceImpl 互注形成循环依赖；
 * 改走本支撑类后依赖方向回到无环（xhy Bean 循环依赖治理 #4049 环2）。
 * <p>
 * 约束：本类只允许注入 Mapper / 公共工具，不得注入任何业务 Service。
 */
@Component
public class SignUpInfoQuerySupport {

    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;

    /**
     * 按 id 取报名活动信息（与原 SignUpInfoService.getSignUpInfoById 等价）
     */
    public XhySignUpInfo getSignUpInfoById(Long id) {
        return signUpInfoMapper.selectByPrimaryKey(id);
    }
}
