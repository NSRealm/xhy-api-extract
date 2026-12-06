package com.shy.db.service.impl;

import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 报名人（xhy_sign_up_user）行级写支撑：只依赖 {@link XhySignUpUserMapper}，不注入任何业务 Service。
 * <p>
 * 两个方法体整段搬自既有实现（条件与语句逐字照搬）：`updateById` 来自
 * {@code SignUpUserBasicServiceImpl#updateById}、`clearTagId` 来自 {@code SignUpTagServiceImpl#clearTagId}
 * （后者本来就是一行 mapper 透传）；两个服务改为转发本支撑，不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049 环1）：{@code ActivityTagServiceImpl}（activity 域）原先经聚合门面
 * {@code SignUpUserService} 改这两行数据，而该门面反向参与「活动标签 → 报名人 → 报名主流程」装配环；
 * 改注入本支撑后这条 eager 边消失，其上的 @Lazy 才能删除。
 * <p>
 * 路由口径：本类位于 {@code com.shy.db.service.impl} 包内（在 DataSourceAspect 切点内），
 * 按方法名前缀路由到写库；上游事务照旧参与。
 */
@Component
public class SignUpUserWriteSupport {

    @Autowired
    private XhySignUpUserMapper signUpUserMapper;

    /**
     * 更新报名人资料：补 updateTime 后按主键选择性更新，返回受影响行数
     * （搬自 SignUpUserBasicServiceImpl#updateById）
     */
    public Integer updateById(XhySignUpUser signUpUser) {
        signUpUser.setUpdateTime(new Date());
        return signUpUserMapper.updateByPrimaryKeySelective(signUpUser);
    }

    /**
     * 清除报名人的标签（搬自 SignUpTagServiceImpl#clearTagId）
     */
    public void clearTagId(Integer shId, Long signUserId) {
        signUpUserMapper.clearTagId(shId, signUserId);
    }

    /**
     * 按报名申请 id 逻辑删除其下报名人（搬自 SignUpRegistrationServiceImpl#deleteByRequestId，逐字照搬）
     */
    public void deleteByRequestId(XhySignUpRequest request) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("requestId", request.getId());
        XhySignUpUser user = new XhySignUpUser();
        user.setDeleted(1);
        signUpUserMapper.updateByExampleSelective(user, example);
    }
}
