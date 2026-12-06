package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPractitionerApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyPractitionerApplyMapper extends CustomerMapper<XhyPractitionerApply> {

    List<XhyPractitionerApply> listByUserId(@Param("shId") Integer shId, @Param("userId") Long userId,
                                            @Param("applyType") Integer applyType);

    List<XhyPractitionerApply> listByOldRegistrationId(@Param("shId") Integer shId,
                                                       @Param("oldRegistrationId") Long oldRegistrationId);

    /**
     * 查该用户在某从业类型下「处理中」的申请（最近一条）。
     * <p>
     * 注册 / 离职 / 变更三类申请都落在 user_id + practitioner_type_id 上，一条 SQL 覆盖；
     * 用于端侧进入办理页时提前显示「申请审核中」。
     *
     * @param shId               租户
     * @param userId             申请人
     * @param practitionerTypeId 从业类型
     * @return 处理中的申请；没有则 null
     */
    XhyPractitionerApply getPendingApply(@Param("shId") Integer shId, @Param("userId") Long userId,
                                        @Param("practitionerTypeId") Long practitionerTypeId);

    /**
     * 按申请事项（列表显示标题的可搜部分）查流程 id。
     * <p>
     * 从业人员申请的标题是「姓名-类型-动作[-单位]」，姓名/类型/单位分别落在用户、类型、单位表上，
     * 这里做关键词下推；返回的是 <b>process_id</b>（历史实现错返回了业务记录 id，调用方会当成 processId 用）。
     *
     * @param shId         租户
     * @param applySubject 关键词（调用方已 trim）
     * @return 命中的流程 id，最多 1001 条
     */
    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId,
                                              @Param("applySubject") String applySubject);
}
