package com.shy.db.service.impl;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhySignUpFeeMapper;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.support.SignUpInfoQuerySupport;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 报名费用/票种（{@code XhySignUpFee}）行级写支撑（signup 域）：只依赖 {@link XhySignUpFeeMapper}
 * 与 mapper-only 的 {@link SignUpInfoQuerySupport}，不注入任何业务 Service。
 * <p>
 * 方法体整段搬自 {@code SignUpFeeServiceImpl}（条件与语句逐字照搬，含私有助手
 * {@code normalizeTicketGroupFee}/{@code getCount} —— 它们原本只被此处搬走的 write 方法使用）；
 * {@code SignUpFeeServiceImpl} 的同名方法改为转发本支撑，不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049）：{@code SignUpInfoServiceImpl} 原先为"保存报名单时写费用行"
 * 注入 {@code SignUpFeeService}，构成 L1↔L1 的同层横向依赖并参与大环；改走本支撑后该边消失。
 * <p>
 * 路由口径：本类位于 {@code com.shy.db.service.impl} 包内（在 DataSourceAspect 切点内），
 * 按方法名前缀路由到写库；上游事务照旧参与。
 */
@Component
public class SignUpFeeWriteSupport {

    @Autowired
    private XhySignUpFeeMapper feeMapper;
    @Autowired
    private SignUpInfoQuerySupport signUpInfoQuerySupport;

    /**
     * 新增票种：团购价归一 + 生成 id/时间/排序号 + 写库
     * （搬自 SignUpFeeServiceImpl#createFee）
     */
    public void createFee(XhySignUpFee fee) {
        normalizeTicketGroupFee(fee);
        fee.setId(SequenceUtils.getLongSequence());
        fee.setCreateTime(new Date());
        fee.setUpdateTime(new Date());
        fee.setSortOrder(getCount(fee.getSuId(), fee.getFeeType()) + 1);
        if (fee.getOnline() == null) {
            fee.setOnline(true);
        }
        feeMapper.insertSelective(fee);
    }

    /**
     * 编辑票种：团购价归一 + 时间/上线状态处理 + 选择性更新
     * （搬自 SignUpFeeServiceImpl#updateFee）
     */
    public void updateFee(XhySignUpFee fee) {
        // 先按 id + sh_id 确认费用归属，防止用其他协会的 feeId 改票种
        AssertUtils.error(fee.getId() == null || fee.getShId() == null
                || feeMapper.selectByPrimaryKeyWithTenant(fee.getId(), fee.getShId()) == null, "未找到费用信息！");
        normalizeTicketGroupFee(fee);
        fee.setUpdateTime(new Date());
        // 上下线走 updateFeeOnline，避免编辑票种时误改上线状态（兼容老控制台入参）
        fee.setOnline(null);
        feeMapper.updateByPrimaryKeySelective(fee);
    }

    /**
     * 按报名单批量写入票种：补 suId/shId/id 与上线默认值后批量插入
     * （搬自 SignUpFeeServiceImpl#addFeeList）
     */
    public void addFeeList(List<XhySignUpFee> feeList, XhySignUpInfo signUpInfo) {
        if (feeList != null && !feeList.isEmpty()) {
            feeList.forEach(e -> {
                e.setSuId(signUpInfo.getId());
                e.setId(SequenceUtils.getLongSequence());
                e.setShId(signUpInfo.getShId());
                if (e.getOnline() == null) {
                    e.setOnline(true);
                }
            });
            feeMapper.batchInsertSelectiveWithoutGeneratedKeys(feeList);
        }
    }

    /**
     * 团购价归一与校验（搬自 SignUpFeeServiceImpl#normalizeTicketGroupFee，逐字照搬）
     */
    private void normalizeTicketGroupFee(XhySignUpFee fee) {
        if (fee == null || !Objects.equals(fee.getFeeType(), 0)) {
            if (fee != null && !Objects.equals(fee.getFeeType(), 0)) {
                fee.setGroupFee(null);
            }
            return;
        }
        if (fee.getGroupFee() != null) {
            AssertUtils.error(fee.getGroupFee().compareTo(BigDecimal.ZERO) < 0, "票种团购价不能小于0");
        }
        if (fee.getSuId() == null) {
            return;
        }
        // 配置校验不看人数，只要开启了团购价格模式就要求票种团购价必填
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(fee.getSuId());
        if (signUpInfo != null && Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable())
                && Objects.equals(signUpInfo.getGroupPreferType(), 2)) {
            AssertUtils.error(fee.getGroupFee() == null, "开启团购价格后，票种团购价不能为空");
        }
    }

    /**
     * 统计同报名单下同类型票种数量（搬自 SignUpFeeServiceImpl#getCount，逐字照搬）
     */
    private Integer getCount(Long suId, Integer feeType) {
        ZPExample example = new ZPExample(XhySignUpFee.class);
        Example.Criteria criteria = example.and().andEqualTo("suId", suId).andEqualTo("deleted", 0);
        if (feeType > 0) {
            criteria.andGreaterThan("feeType", 0);
        } else {
            criteria.andEqualTo("feeType", feeType);
        }
        return feeMapper.selectCountByExample(example);
    }
}
