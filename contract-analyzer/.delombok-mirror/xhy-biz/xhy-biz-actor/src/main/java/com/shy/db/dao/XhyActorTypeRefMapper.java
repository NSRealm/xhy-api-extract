package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyActorTypeRef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 主体 ↔ 类型 关联 Mapper。
 * <p>
 * 除下面 3 个自定义查询外，增删改全部走 tk-MyBatis（通用 Mapper 方法 + {@code ZPExample}）。
 * <p>
 * 重要：本表**没有唯一约束**（索引与约束后续自行添加），所以
 * 「同一主体 + 同一类型」不能重复 —— 去重完全靠代码：upsert 前必须先
 * {@link #selectByUniqueKey} 查一次（**含已软删行**），有则恢复 {@code deleted = 0}，无则插入。
 * 直接用 {@code insert} 重插会主键冲突（主键与 {@code xhy_practitioner.id} 共享）。
 */
@Mapper
public interface XhyActorTypeRefMapper extends CustomerMapper<XhyActorTypeRef> {

    /**
     * 按 (sh_id, subject_type, subject_id, type_id) 查一行，<b>含已软删行</b>（查询不带 deleted 条件）。
     * <p>
     * 用途：upsert 关联前的去重判断 —— 有软删行时必须**恢复**（updateById 置 deleted = 0）而不是重插，
     * 否则主键冲突。
     */
    XhyActorTypeRef selectByUniqueKey(@Param("shId") Integer shId,
                                      @Param("subjectType") Integer subjectType,
                                      @Param("subjectId") Long subjectId,
                                      @Param("typeId") Long typeId);

    /**
     * 反查：某主体（人 / 单位）属于哪些基础类型（只返回未软删的关联）。
     * <p>
     * 用途：专家「是什么人」反查 —— 专家只存 userId，需要反查它所属的人员类型。
     * <b>不带审核状态条件</b>：关联不随撤审/离库/退会失效，所以「查从业人员」的场景要另外带上
     * {@code xhy_practitioner.audit_status = 1}（本方法不做这件事）。
     */
    List<Long> selectTypeIdsBySubject(@Param("shId") Integer shId,
                                      @Param("subjectType") Integer subjectType,
                                      @Param("subjectId") Long subjectId);

    /**
     * 正查：某基础类型下有哪些主体（只返回未软删的关联）。
     * <p>
     * 用途：专家库按人员类型分页签、会员列表按类型筛。
     * 同样**不带审核状态条件** —— 需要「只算已审核」的场景（从业人员列表/统计/证书）要自己 join
     * {@code xhy_practitioner} 并带 {@code audit_status = 1}。
     */
    List<Long> selectSubjectIdsByType(@Param("shId") Integer shId,
                                      @Param("subjectType") Integer subjectType,
                                      @Param("typeId") Long typeId);

    /**
     * 按 id 批量查关联行（**不带 deleted 条件**）。
     * <p>
     * 用途：拆表后，从业记录不再自带 {@code subject_id} / {@code type}，
     * 需要这两列的读点改为按"从业记录 id"（= 关联行 id）批量反查，避免在循环里逐条查库。
     * 不过滤 deleted：关联被解除（软删）后，历史从业记录仍要能显示出它当时属于谁/哪个类型。
     */
    List<XhyActorTypeRef> selectByIds(@Param("ids") List<Long> ids);
}
