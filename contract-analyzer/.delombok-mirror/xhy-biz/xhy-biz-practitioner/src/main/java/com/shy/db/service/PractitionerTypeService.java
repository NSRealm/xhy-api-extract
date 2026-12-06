package com.shy.db.service;

import com.shy.db.dto.PractitionerTypeConfigDto;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;

import java.util.List;

/**
 * 从业类型服务 —— 从业域 {@code xhy-biz-practitioner}。
 * <p>
 * <b>职责边界</b>：本服务只管**从业**的事 
 * 从业配置行（开关登记 / 年审、证书、管理机构、评价、登记与评价表单）以及「类型 + 从业配置」的
 * 组装视图。**类型自身的事不在这里**：建类型、改名、软删、占用校验、类型列表都在主体域的
 * {@code ActorTypeService}（对应 {@code admin/actorType/*} 那组接口）。
 * <p>
 * 两条口径贯穿本服务：
 * <ol>
 *   <li><b>「要不要登记」= 配置行存在且未软删</b>，没有独立开关列。关掉登记只是软删配置行，
 *       列值全部保留，再开启时恢复同一行（不新建表单、不割断历史答题）。</li>
 *   <li><b>从业类型是人员/单位类型的子集</b>：只有开了登记的类型才是"从业类型"。</li>
 * </ol>
 * <p>
 * 因此本服务（从业域）的类型列表<b>一律只返回「当前要登记」的子集</b>：全量类型（含"不用从业"的
 * 类型）走 {@code ActorTypeService}（{@code admin/actorType/*}）—— 类型维护页看的是那一份，
 * 否则关掉登记的类型会从维护入口消失、再也开不回来。
 */
public interface PractitionerTypeService {

    /**
     * 组装版类型列表（基础类型 + 从业配置 + 证书名）—— 「类型 + 从业」的复合视图，只有从业域拼得出来。
     * <p>
     * 只返回「当前要登记」的类型（从业子集）。需要全量类型请用 {@code ActorTypeService}。
     */
    List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType);

    /**
     * 同上，额外按分支机构过滤：manageBranchId > 0 时只返回「管理机构 = 本机构」的类型。
     * 过滤条件打在**配置表**上，所以「没有配置行（= 总会直管）」的类型不会出现在分支管理员的列表里。
     */
    List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId);

    /**
     * 同上，额外按「当前要不要登记」过滤 —— 从业域内部的口径开关。
     * <p>
     * 过滤放在**服务端**（SQL 的 {@code AND c.deleted = 0}）而不是各前端各自 {@code filter}：
     * 前端过滤会让同一业务规则散在多处、漏一处就露出来（曾经列表页就漏过）。
     * <p>
     * 对外接口（{@code admin/practitionerType/typeList}）只服务从业域，恒按 true 取；
     * 传 false 仅用于「确实要连"不用从业"的类型一起看」的个别内部场景，
     * 页面侧的全量类型应走 {@code ActorTypeService}，否则关掉登记的类型会从维护入口消失。
     *
     * @param onlyRegistration true = 只返回「当前要登记」（配置行存在且未软删）的类型；false / null = 全部
     */
    List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId, Boolean onlyRegistration);

    /**
     * 端侧类型列表（小程序 / MMS）：只返回「当前要登记」的类型。
     * <p>
     * 拆表后"不用从业也能有类型"，若不额外过滤，端侧从业页面的类型下拉会多出这些类型。
     * 把过滤**下沉到端侧接口**，前端一行不改、无需发版。
     */
    List<ActorTypeResp> getClientTypeList(Integer shId, Integer subjectType);

    /**
     * 按 id 读组装后的类型信息（基础类型 + 从业配置）。
     * 上一级（个人/单位字段）的编辑弹窗用它回填"开没开登记"，从而不必把开关状态塞进类型列表接口。
     */
    ActorTypeVo getTypeInfo(Long practitionerType);

    /**
     * 管理端按租户读取从业类型配置。
     */
    ActorTypeVo getTypeInfo(Long practitionerType, Integer shId);

    /**
     * 保存从业配置：开关登记（年审）+ 证书 + 管理机构 + 评价 + 基础分。
     * <p>
     * <b>只写调用方给的列</b>（DTO 里为 null 的列一律不动）—— 所以"上一级"的弹窗只提交
     * {@code registrationEnable} 就只动开关，不会把证书 / 管理机构 / 评价清掉。
     * <p>
     * 配置行的生命周期：开启登记时"没有则建行、有软删行则恢复"（恢复不重建表单），
     * 关闭登记时只软删、不覆盖任何列值。分支机构管理员只能维护本机构管理的类型。
     */
    void saveConfig(PractitionerTypeConfigDto config, Integer currentAdminBranch);
}
