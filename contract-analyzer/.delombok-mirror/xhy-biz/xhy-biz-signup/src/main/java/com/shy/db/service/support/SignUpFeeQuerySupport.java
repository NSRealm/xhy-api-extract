package com.shy.db.service.support;

import com.shy.db.dao.XhySignUpFeeMapper;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 报名费用/票种（{@code XhySignUpFee}）只读查询支撑（signup 域，只依赖 {@link XhySignUpFeeMapper}）。
 * <p>
 * 5 个方法体整段搬自 {@code SignUpFeeServiceImpl}（条件与语句逐字照搬），该服务的同名方法改为转发本支撑，
 * 不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049）：{@code SignUpInfoServiceImpl}（共享的报名单读取中枢）原先为这几处
 * 只读注入 {@code SignUpFeeService}，构成"同层横向依赖"（L1↔L1），把它拽进了 signup 核心区的大环；
 * 改走本支撑后该边消失。与 {@link SignUpInfoQuerySupport} / {@link SignUpRequestQuerySupport} 同型。
 * <p>
 * 约束：本类只允许注入 Mapper / 公共工具，不得注入任何业务 Service。
 */
@Component
public class SignUpFeeQuerySupport {

    @Autowired
    private XhySignUpFeeMapper feeMapper;

    /**
     * 按报名单取票种列表（含票种类型信息）
     * （搬自 SignUpFeeServiceImpl#getFeeList）
     */
    public List<XhySignUpFee> getFeeList(Long suId, Integer shId) {
        return feeMapper.getFeeBySuIdWithTypeInfo(shId, suId);
    }

    /**
     * 按报名单取已上线的票种列表
     * （搬自 SignUpFeeServiceImpl#getOnlineFeeList）
     */
    public List<XhySignUpFee> getOnlineFeeList(Long suId, Integer shId) {
        return feeMapper.getOnlineFeeBySuIdWithTypeInfo(shId, suId);
    }

    /**
     * 按报名单取任一条票种（未删除）
     * （搬自 SignUpFeeServiceImpl#getExistBySuId）
     */
    public XhySignUpFee getExistBySuId(Long suId) {
        ZPExample example = new ZPExample(XhySignUpFee.class);
        example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0);
        return feeMapper.selectByExampleLimitOne(example);
    }

    /**
     * 按主键取票种
     * （搬自 SignUpFeeServiceImpl#getFeeById）
     */
    public XhySignUpFee getFeeById(Long feeId) {
        return feeMapper.selectByPrimaryKey(feeId);
    }

    /**
     * 取补考票种（feeType = -1，未删除）
     * （搬自 SignUpFeeServiceImpl#getResitFee）
     */
    public XhySignUpFee getResitFee(Long suId) {
        ZPExample example = new ZPExample(XhySignUpFee.class);
        example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0)
                .andEqualTo("feeType", -1);
        return feeMapper.selectByExampleLimitOne(example);
    }
}
