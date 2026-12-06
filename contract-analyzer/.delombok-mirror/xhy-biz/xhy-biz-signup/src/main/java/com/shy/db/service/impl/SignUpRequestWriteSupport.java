package com.shy.db.service.impl;

import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 报名申请（{@code XhySignUpRequest}）行级写支撑（signup 域）：只依赖 {@link XhySignUpRequestMapper}，
 * 不注入任何业务 Service。
 * <p>
 * 方法体整段搬自 {@code SignUpRequestServiceImpl}（条件与语句逐字照搬）；该服务的同名方法改为转发本支撑，
 * 不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049）：{@code SignUpUserBasicServiceImpl}（原子服务）原先为这处逻辑删
 * 注入 {@code SignUpRequestService}（编排层），构成 L1→L2 的向上依赖并参与大环；改走本支撑后该边消失。
 * <p>
 * 路由口径：本类位于 {@code com.shy.db.service.impl} 包内（在 DataSourceAspect 切点内），
 * 按方法名前缀路由到写库；上游事务照旧参与。
 */
@Component
public class SignUpRequestWriteSupport {

    @Autowired
    private XhySignUpRequestMapper requestMapper;

    /**
     * 按报名单 id 逻辑删除其下报名申请（搬自 SignUpRequestServiceImpl#deleteBySuId）
     */
    public void deleteBySuId(Long suId) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.or().andEqualTo("suId", suId);
        XhySignUpRequest request = new XhySignUpRequest();
        request.setDeleted(true);
        request.setUpdateTime(new Date());
        requestMapper.updateByExampleSelective(request, example);
    }
}
