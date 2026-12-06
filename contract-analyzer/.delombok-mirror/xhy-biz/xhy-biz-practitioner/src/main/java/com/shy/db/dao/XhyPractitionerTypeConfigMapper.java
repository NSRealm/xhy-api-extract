package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPractitionerTypeConfig;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 从业类型配置 Mapper。
 * <p>
 * 为什么「组装版类型列表」放在这里而不是 {@code XhyActorTypeMapper}：
 * 该查询要左连本表（取 cert_id / manage_branch_id / 各表单 id）并 join {@code zp_cert}，
 * 而 {@code xhy-biz-actor} 不依赖 {@code xhy-biz-practitioner}（依赖方向是 practitioner → actor），
 * 所以只能在从业域这一侧做组装。
 */
@Mapper
public interface XhyPractitionerTypeConfigMapper extends CustomerMapper<XhyPractitionerTypeConfig> {

    /**
     * 组装版类型列表：基础类型（{@code xhy_actor_type}）左连从业配置（本表）+ 证书名。
     * <p>
     * 行数由**基础类型**决定 —— 没有配置行的类型也必须出现在结果里
     * （类型维护要看得到「不用从业」的类型），这是本次解耦的核心。
     * <p>
     * 配置字段（证书 / 管理机构 / 各表单 id）**连软删行一起取**：「关闭登记」只是把配置行软删，
     * 列值都还在，旧库那边关掉登记后证书列与管理机构列照常显示 —— 所以这里不能按 deleted 过滤。
     *
     * @param shId             协会id
     * @param subjectType      主体类型：1 人员 2 单位
     * @param manageBranchId   分支机构 id：> 0 时只返回「管理机构 = 本机构」的类型。
     *                         空/0（总会）不传该条件。过滤条件打在**配置表**上，因此
     *                         「没有配置行（= 总会直管）」的类型天然不落进分支管理员的列表。
     * @param onlyRegistration true = 只返回「**当前要登记**」的类型（配置行存在且未软删）。
     *                         端侧兼容用：等价于旧库前端按 {@code registrationEnable} 过滤的结果，
     *                         所以小程序与 MMS 的类型下拉与旧库逐个一致；
     *                         false / null = 返回全部类型（秘书处类型维护用）
     */
    List<ActorTypeResp> getTypeList(@Param("shId") Integer shId,
                                    @Param("subjectType") Integer subjectType,
                                    @Param("manageBranchId") Integer manageBranchId,
                                    @Param("onlyRegistration") Boolean onlyRegistration);

    /**
     * 单条组装查询（按 id），给 {@code getTypeInfo} 用。
     * <p>
     * 为什么按 id 读也要组装：{@code registrationActive}（当前要不要登记）、登记/评价表单 id、
     * 证书、管理机构都要从配置表取 —— 只查基础类型表读不到这些。
     * <p>
     * 不带 sh_id 条件（与旧实现 {@code selectByPrimaryKey(typeId)} 一致），跨租户校验由调用方负责。
     *
     * @return 不存在或已软删时返回 null
     */
    ActorTypeVo getTypeInfo(@Param("typeId") Long typeId);
}
