package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报名人（{@code xhy_sign_up_user}）按报名申请维度的只读查询支撑（signup 域，只依赖 {@link XhySignUpUserMapper}）。
 * <p>
 * 4 个方法体整段搬自 {@code SignUpRegistrationServiceImpl}（条件与语句逐字照搬），该服务的同名方法改为转发本支撑，
 * 不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049 最后一环）：{@code SignUpRequestServiceImpl} 原先为这几处只读经聚合门面
 * 绕到 {@code SignUpRegistrationServiceImpl}，而后者又依赖前者（53 处），形成「报名主流程 ⇄ 报名申请单」
 * 的真实双向依赖；只读部分改走本支撑后，Request→Registration 方向只剩真实业务编排调用。
 * <p>
 * 约束：本类只允许注入 Mapper / 公共工具，不得注入任何业务 Service。
 */
@Component
public class SignUpUserQuerySupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpUserQuerySupport.class);
    /**
     * 报名申请 id 的分批大小：500。
     * <p>
     * 审核列表一页、导出全量都可能一次带上千个报名申请，单条超长 IN 会撑大语句与单次返回量，故分批查询后合并。
     * 注意 MySQL {@code eq_range_index_dive_limit} 默认为 200：IN 值超过该数量后优化器改用索引统计估算，
     * 估算偏大就会放弃 {@code request_id} 索引转全表扫（本表约两百万行，线上实测这类查询单次解析行数
     * 曾接近全表、耗时 3.5~4 秒）。取 500 是为减少导出时的查询往返，是否仍走索引以 EXPLAIN 为准；
     * 若实测退化到全表扫，应把该值降到 200 以内。
     */
    private static final int REQUEST_ID_BATCH_SIZE = 500;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;

    /**
     * 按报名申请 id 取报名人列表（按 id 倒序）
     * （搬自 SignUpRegistrationServiceImpl#getListByRequestId）
     */
    public List<XhySignUpUser> getListByRequestId(Long requestId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("requestId", requestId);
        example.setOrderByClause("id desc");
        return signUpUserMapper.selectByExample(example);
    }

    /**
     * 按报名申请 id 集合取报名人（未删除），按 requestId 分组
     * （搬自 SignUpRegistrationServiceImpl#getByRequestIds）
     */
    public Map<Long, List<XhySignUpUser>> getByRequestIds(List<Long> requestIds) {
        if (CollUtil.isEmpty(requestIds)) {
            return new HashMap<>(0);
        }
        // 入参可能夹带 null/0（Map 反查 keySet、历史脏数据）：空 IN 会拼出非法 SQL，0 只会白查一次，先剔除
        List<Long> validRequestIds = requestIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toList());
        if (validRequestIds.isEmpty()) {
            return new HashMap<>(0);
        }
        List<XhySignUpUser> signUpUsers = BatchExecutor.batch(log, validRequestIds, REQUEST_ID_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhySignUpUser.class);
            example.or().andIn("requestId", batch).andEqualTo("deleted", 0);
            return signUpUserMapper.selectByExample(example);
        });
        return signUpUsers.stream().collect(Collectors.groupingBy(XhySignUpUser::getRequestId));
    }

    /**
     * 按关键字（报名人姓名/手机等）反查报名申请 id
     * （搬自 SignUpRegistrationServiceImpl#getRequestIdByCondition）
     */
    public List<Long> getRequestIdByCondition(String keyword, Integer shId, Long suId) {
        return signUpUserMapper.getRequestIdByCondition(keyword, shId, suId);
    }
}
