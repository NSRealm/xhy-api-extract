package com.shy.db.service;

import com.shy.db.entity.XhyExpertApplyType;

import java.util.List;

/**
 * 专家申请类型服务 —— 专家库域 {@code xhy-biz-expert}。
 * <p>
 * 一个专家类型只声明三件事：<b>类型名称</b>（专家库 tab 名 / 申请页选项名）、<b>关联的人员类型</b>、
 * <b>该类型的申请表模板</b>。它不持有字段集合、不复制表单：
 * 该类型的资料字段来自它关联的人员类型表单（{@code xhy_actor_type.form_id}），
 * 专家属性字段仍是全局专家表单上那一份通用配置。
 * <p>
 * 「某个专家属于哪些类型」不在这里判断 —— 那看主体与类型的归属（{@code xhy_actor_type_ref}），
 * 所以本服务只负责"有哪些专家类型可选"，不负责"谁属于哪个类型"。
 */
public interface ExpertApplyTypeService {

    /**
     * 默认专家类型：不关联任何人员类型，沿用全局专家表单的字段与模板。
     */
    Long DEFAULT_ACTOR_TYPE_ID = 0L;

    /**
     * 查某协会的专家类型。
     *
     * @param shId   协会id
     * @param enable 只看启用；传 null 表示不限
     */
    List<XhyExpertApplyType> getList(Integer shId, Boolean enable);

    /**
     * 按 id 查专家类型（未软删，**带协会校验**）。不存在或不属于该协会时返回 null。
     */
    XhyExpertApplyType getById(Integer shId, Long id);

    /**
     * 新增专家类型。只落配置行，不建表单、不复制字段、不写申请字段清单。
     *
     * @param shId        协会id
     * @param typeName    类型名称
     * @param actorTypeId 关联的人员类型id（{@code xhy_actor_type.id}）
     * @return 新增行的 id
     */
    Long add(Integer shId, String typeName, Long actorTypeId);

    /**
     * 改类型名称 / 启停 / 软删 / 存模板。
     * <p>
     * 约束：默认专家类型不可删、不可停用；该类型下还有人员归属（{@code xhy_actor_type_ref}）时不可删；
     * 传了模板时先校验模板里的字段占位符再落库。
     *
     * @param shId 协会id：按 (协会, id) 定位，避免拿别的协会的行 id 改到别人的配置
     */
    void update(Integer shId, XhyExpertApplyType applyType);

    /**
     * 同协会内重排（决定专家库 tab 与申请页选项的顺序），从 1 开始连续编号；默认专家类型恒占第 1 位。
     *
     * @param shId 协会id：同样带协会校验
     */
    void move(Integer shId, Long id, Integer sortOrder);

    /**
     * 取该专家类型的资料表单 id —— 也就是它关联的人员类型表单（{@code xhy_actor_type.form_id}）。
     * <p>
     * 这是"按类型取字段"的唯一入口：申请页、审核页、专家详情、导出都从这里拿表单 id，
     * 再交给字段替换逻辑。
     *
     * @return 资料表单 id；默认专家类型、或参数为空时返回 null（表示不替换、用全局专家表单原样）
     */
    Long getTypeFormId(Integer shId, Long actorTypeId);

    /**
     * 取该专家类型可选的类型列表（启用中的），用于申请页与专家库 tab。
     */
    List<XhyExpertApplyType> getEnabledList(Integer shId);

    /**
     * 该协会"已经被归到某个**启用中的非默认**专家类型"的人员 id 集合。
     * <p>
     * 默认专家类型不建归属行（老数据也没有归属），所以它那一栏的口径只能是"没有被归到其它专家类型"，
     * 用这个集合当排除项：专家库的默认类型 tab、按默认类型的筛选都走它。
     * 按"类型 → 该类型下的主体集合"反查（专家类型是配置数据，每协会个位数），不会在循环里查库。
     */
    List<Long> listTypedSubjectIds(Integer shId);

    /**
     * 该协会当前可选的专家类型所对应的**人员类型 id 集合**（恒含默认专家类型的 0）。
     * <p>
     * 用于校验"手工添加专家时选的类型是否可用"——被停用或已删除的类型不能再用，
     * 但已经属于它的专家不受影响。
     */
    java.util.Set<Long> selectableActorTypeIds(Integer shId);

    /**
     * 存该专家类型的申请表模板。
     * <p>
     * 与 {@link #update(XhyExpertApplyType)} 的模板分支同一套校验（占位符检查），
     * 单独开一个入口是为了让"上传模板"这件事不必带上整行字段。
     *
     * @param actorTypeId  人员类型id（{@code xhy_actor_type.id}；默认专家类型传 0）——按它定位配置行，
     *                     不用配置行 id：调用方（申请、导出、小程序）手上只有人员类型 id
     * @param docTemplate  模板文件的地址（文件本身先由上传链路落到 COS）
     */
    void saveDocTemplate(Integer shId, Long actorTypeId, String docTemplate);

    /**
     * 取该专家类型的申请表模板地址。
     * <p>
     * 类型没配模板时回退全局专家表单上的那一份 —— 默认专家类型、以及拿不到类型的老调用方都走这条回退，
     * 所以存量协会的导出行为不变。
     *
     * @param actorTypeId 人员类型id（{@code xhy_actor_type.id}；默认专家类型传 0）；为空时直接用全局模板
     */
    String getDocTemplate(Integer shId, Long actorTypeId);
}
