package com.shy.db.service;

import com.shy.db.dto.ActorTypeBasicDto;
import com.shy.db.entity.XhyActorType;
import com.shy.db.vo.ActorTypeBasicVo;

import java.util.List;

/**
 * 基础类型服务 —— 主体域 {@code xhy-biz-actor}。
 * <p>
 * <b>只做 {@code xhy_actor_type} 单表的 CRUD</b>，不认识「从业配置」表，也不反向依赖
 * {@code xhy-biz-practitioner}（依赖方向是 practitioner → actor，不能倒过来）。
 * <p>
 * <b>职责边界</b>：类型自己的事全在这里 —— 建类型（含它的属人/属单位表单、
 * 字段池回填、名片名录默认字段）、改名、软删、占用校验、列表。**从业的事一概不在本服务**：
 * 开关登记/年审、证书、管理机构、评价、登记/评价表单都在 {@code xhy-biz-practitioner} 的
 * {@code PractitionerTypeService}。因此 {@code admin/actorType/*} 这组「类型接口」只依赖本服务，
 * 不再经过从业服务。
 */
public interface ActorTypeService {

    /**
     * 查某协会、某主体类型下的全部类型（未软删），返回面向前端的 VO（只有类型自己的列）。
     * 不看有没有开登记 —— 「从业类型是子集」这件事只有从业域能判断（配置行在它那边）。
     *
     * @param shId        协会id
     * @param subjectType 主体类型：1 人员 2 单位
     */
    List<ActorTypeBasicVo> listTypes(Integer shId, Integer subjectType);

    /**
     * 查某协会、某主体类型下的全部类型（未软删）实体。不组装从业配置，只给基础类型本身。
     *
     * @param shId        协会id
     * @param subjectType 主体类型：1 人员 2 单位
     */
    List<XhyActorType> listBySubjectType(Integer shId, Integer subjectType);

    /**
     * 按 id 查类型（未软删）。不存在时返回 null。
     * <p>
     * 注意：本方法**不校验 shId**，跨租户校验由调用方负责（编排层已经拿到 shId 上下文）。
     */
    XhyActorType getById(Long typeId);

    /**
     * 按 id + 租户查类型（未软删），跨租户时返回 null。
     */
    XhyActorType getById(Long typeId, Integer shId);

    /**
     * 类型名称查重：同一协会 + 同一主体类型内不允许重名（DB 无唯一约束，靠这里保证）。
     * 重名时抛 {@code ValidateException}。
     *
     * @param type 待校验的类型；带 id 时排除自己（编辑场景）
     */
    void checkTypeName(XhyActorType type);

    /**
     * 新建类型 —— 类型自身要做的事一次性做完：
     * 生成 id、重名校验、落 {@code xhy_actor_type}、建该类型的属人/属单位表单、
     * 把与属人/属单位池同 key 的字段 ref 回池子、初始化「查询字段设置」与「名片名录设置」默认字段。
     * <p>
     * **不碰从业配置**：新类型默认**不开登记**，要开登记走从业侧的
     * {@code saveConfig}。所以本方法只有一个事务，不跨域。
     *
     * @return 新类型的 id（调用方若要接着开登记，需要它）
     */
    Long createType(ActorTypeBasicDto type);

    /**
     * 改类型名称（**只改名称**，主体类型与表单都不动）。
     * 类型不存在 / 不属于该协会时抛 {@code ValidateException}。
     */
    void updateType(ActorTypeBasicDto type);

    /**
     * 软删类型（只置 {@code deleted = 1}，行与数据保留）。
     * <p>
     * 占用校验在这里做：该类型下还有**未软删的主体归属**（{@code xhy_actor_type_ref}）就不允许删 
     * 不只"有从业记录"算占用，"不用从业但被归到该类型"的人/单位也算，删掉会让归属变成悬空引用。
     */
    void deleteType(Long typeId, Integer shId);

    /**
     * 新增类型。id / createTime 由调用方赋值（id 必须先用 {@code SequenceUtils.getLongSequence()} 生成）。
     */
    void insert(XhyActorType type);

    /**
     * 按主键更新非空字段（走 {@code updateByPrimaryKeySelective}）。
     * <p>
     * 注意：它**不会**把字段更新成 null；要显式置 0 / false 请用
     * {@code CustomerUpdateMapper.updateById(id, colName, value)}。
     */
    void updateSelective(XhyActorType type);

    /**
     * 软删类型（只置 {@code deleted = 1}，行与数据保留）。
     * <p>
     * 「能不能删」的判断放在 {@link #deleteType(Long, Integer)}，本方法只负责落库。
     */
    void logicDelete(Long typeId);
}
