package com.shy.db.service;

import java.util.Map;

/**
 * 专委会关注会员列表的只读查询。
 *
 * <p>为什么单独一个服务、而不是放进 {@code MemberCommitteeService}：
 * 本表要补会员表单答案，必须用 {@code MemberFormService}；而 {@code MemberFormServiceImpl} 注入 {@code MemberUserService}，
 * {@code MemberUserServiceImpl} 又注入 {@code MemberCommitteeService}。本仓
 * {@code spring.main.allow-circular-references=false}（#4049 已清零 @Lazy），把 {@code MemberFormService}
 * 注进 {@code MemberCommitteeServiceImpl} 会形成装配环、启动直接失败。</p>
 *
 * <p>本服务只被 Controller 注入，member 域其它服务都不反向依赖它，环不成立。</p>
 *
 * @author chengzhihui
 * @date 2026/10/20
 */
public interface MemberCommitteeQueryService {

    /**
     * 关注指定专委会的会员列表（表头由会员列表列配置驱动，行数据对齐会员列表）。
     *
     * @param shId       协会 id
     * @param branchId   专委会（分支机构）id
     * @param memberType 会员类型：1 个人 / 2 单位
     * @param page       页码，从 1 开始
     * @param size       每页条数
     */
    Map<String, Object> getCommitteeMembers(Integer shId, Integer branchId, Integer memberType, Integer page, Integer size);

    /**
     * 专委会关注/取关记录（bug 8166）。
     *
     * @param shId     协会 id
     * @param branchId 专委会 id；null = 全部（分会身份由 Controller 强制成本机构）
     * @param opType   1 关注 / 2 取关；null = 全部
     * @param page     页码，从 1 开始
     * @param size     每页条数
     */
    Map<String, Object> getCommitteeFollowLogs(Integer shId, Integer branchId, Integer opType, Integer page, Integer size);
}
