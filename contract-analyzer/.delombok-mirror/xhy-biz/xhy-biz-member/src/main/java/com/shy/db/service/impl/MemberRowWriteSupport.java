package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 会员行级写支撑（xhy_member 单行/批量更新、会员编号占用校验、主体令牌缓存同步）：
 * 只依赖 {@link XhyMemberMapper}、{@link MemberNoOccupancyChecker}（两者都是 mapper-only）与 {@link TokenUtils}，
 * 不注入任何 member 域业务 Service。
 * <p>
 * 4 个方法体整段搬自 {@code MemberWriteServiceImpl}（条件与语句逐字照搬），
 * MemberWriteServiceImpl 的同名方法改为转发本支撑，不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049）：ChamberBranchServiceImpl / JobServiceImpl / LoginWriteServiceImpl /
 * MemberFormFieldSideEffectHandlerImpl 原先为这几行写/校验注入 MemberWriteService，把「成员写服务 →
 * 各成员子服务 → 成员写服务」拉成装配环；它们改注入本支撑后这 4 条 eager 边消失，
 * 相应 4 处 @Lazy 一并删除，同时也解开了 MemberDepartOrchestrationSupport 与 cert 侧被遮蔽的注入点。
 * <p>
 * 路由与事务口径不变：本类位于 {@code com.shy.db.service.impl} 包下，仍走 DataSourceAspect 的
 * 「按方法名前缀路由」（batchUpdate/update/judge 判为写库）；原方法本就没有 @Transactional，
 * 上游事务照旧参与。
 */
@Component
public class MemberRowWriteSupport {

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberNoOccupancyChecker memberNoOccupancyChecker;
    @Autowired
    private TokenUtils tokenUtils;

    /**
     * 批量更新会员行：统一补 updateTime 后批量提交
     * （搬自 MemberWriteServiceImpl#batchUpdateSelective）
     */
    public void batchUpdateSelective(List<XhyMember> list) {
        if (list.isEmpty()) {
            return;
        }
        list.forEach(e -> {
            e.setUpdateTime(new Date());
        });
        memberMapper.batchUpdateSelective(list);
    }

    /**
     * 单行更新会员：补 updateTime 后按主键选择性更新
     * （搬自 MemberWriteServiceImpl#updateById）
     */
    public void updateById(XhyMember member) {
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
    }

    /**
     * 会员编号占用校验：编号为空直接放过，已被占用则抛业务异常
     * （搬自 MemberWriteServiceImpl#judgeMemberNoWithMemberId）
     */
    public void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId) {
        if (StringUtils.isBlank(memberNo)) {
            return;
        }
        if (existsMemberNo(shId, branchId, memberNo, memberId)) {
            throw new ValidateException("会员编号:{}已存在！", memberNo);
        }
    }

    /**
     * 会员编号是否已被占用（搬自 MemberWriteServiceImpl#existsMemberNo）
     */
    public boolean existsMemberNo(Integer shId, Integer branchId, String memberNo, Long memberId) {
        return memberNoOccupancyChecker.exists(shId, branchId, memberNo, memberId);
    }

    /**
     * 同步主体令牌缓存：公司 id 取自会员行（无会员则为 0）
     * （搬自 MemberWriteServiceImpl#updatePrincipal；原走 memberQueryService.getMemberById，
     * 该方法即 memberMapper.selectByPrimaryKey，故此处直调 mapper 语义等价）
     */
    public void updatePrincipal(Integer shId, Long userId, Long memberId) {
        Long companyId = 0L;
        if (memberId != null && memberId > 0) {
            XhyMember member = memberMapper.selectByPrimaryKey(memberId);
            if (member != null) {
                companyId = member.getCompanyId();
            }
        }
        tokenUtils.updatePrincipal(userId, memberId, companyId);
    }
}
