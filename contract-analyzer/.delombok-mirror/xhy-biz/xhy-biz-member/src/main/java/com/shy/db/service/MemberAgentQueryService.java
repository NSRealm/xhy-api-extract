package com.shy.db.service;

import com.shy.db.vo.MemberAgentStatusVo;
import com.shy.db.vo.MemberApplyAgentListVo;
import com.shy.db.vo.MemberCertAgentVo;
import com.shy.db.vo.MemberCertListAgentVo;
import com.shy.db.vo.MemberChangeApplyConfigAgentVo;

/**
 * AI 智能体（xhy-ai-agent）会员域只读查询服务。
 * <p>
 * 口径说明：本服务**只查会籍本身**，不掺入「单位会员员工」「是否享会员价」「专家身份」等判断。
 * {@link MemberEligibilityService#getIsMember(Long, boolean)} 与
 * {@link MemberEligibilityService#checkUserIdIsMember(Integer, Long)} 会按单位与员工角色命中，
 * 用于回答「我是不是会员」会把单位员工答成会员，故不复用。
 * <p>
 * 全部方法只读、无事务、无外部调用。
 */
public interface MemberAgentQueryService {

    /** 查询范围：本人（会籍 + 在任任职），**不做单位会籍判定**——问本人会员信息时不带单位噪音 */
    String SCOPE_SELF = "self";

    /** 查询范围：本人 + 单位会籍判定（只在用户明确问「我的单位是不是会员」时使用） */
    String SCOPE_COMPANY = "company";

    /**
     * 会籍状态 + 在任任职：该用户名下的会籍记录（含已过期） + 在任任职，按 {@code scope} 决定是否附带单位会籍。
     *
     * @param userId 用户id（由开放接口从 Bearer token 解析，不信任客户端传参）
     * @param scope  查询范围：{@link #SCOPE_COMPANY} 才做单位会籍判定；其余（含 null/非法值）一律按
     *               {@link #SCOPE_SELF} 处理——**不报错**，避免模型传错值导致整轮对话失败
     */
    MemberAgentStatusVo getMemberStatus(Long userId, String scope);

    /**
     * 会员证书：会籍上挂的会员证书（取最新一张，其余只回数量）。
     *
     * @param userId 用户id
     */
    MemberCertAgentVo getMemberCert(Long userId);

    /**
     * 我的证书：人员证书 + 企业资质（口径与小程序「我的证书」一致），含欠费拦截标记。
     *
     * @param userId 用户id（由开放接口从 Bearer token 解析）
     */
    MemberCertListAgentVo getMyCerts(Long userId);

    /**
     * 我的入会/任职申请进度：进行中的申请（入会与任职各取最新一条）＋ 没有进行中时的最近已完成记录。
     * <p>
     * 入会申请（apply_type=11）与任职申请（apply_type=13）共用本方法；企业入驻（12）不在范围内。
     *
     * @param userId 用户id
     */
    MemberApplyAgentListVo getMyApplies(Long userId);

    /**
     * 会员变更配置：单位变更流程是否开通 + 联系人是否允许直接编辑。
     * <p>
     * 单位名称变更、更换单位联络人共用 {@code member_change_apply} 模板；模板 id 为空或 0 时，
     * 小程序提交会报“秘书处未设置会员变更申请流程”。联系人另受 {@code contact_editable} 控制，
     * 允许时可直接在「联系人信息」页增删改，不需要走审批。
     * 另返回 hasCompany，表示当前用户是否有可进入「单位基本信息」页的单位。
     *
     * @param userId 用户id（由开放接口从 Bearer token 解析）
     */
    MemberChangeApplyConfigAgentVo getChangeApplyConfig(Long userId);
}
