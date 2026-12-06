package com.shy.db.dao;

import com.shy.db.bo.ClassHourApplyRecordBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.vo.ClassHourCompanyMemberVo;
import com.shy.db.vo.ClassHourRecordVo;
import com.shy.db.vo.ClassHourUserSumVo;
import com.shy.db.vo.MemberClassHourVo;
import com.shy.db.vo.WxClassHourVo;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface XhyMemberClassHourMapper extends CustomerMapper<XhyMemberClassHour> {

    List<MemberClassHourVo> getAllClassHourListByShId(@Param("shId") Integer shId,
                                                      @Param("keyword") String keyword,
                                                      @Param("classHourYear") Integer classHourYear,
                                                      @Param("searchType") Integer searchType,
                                                      @Param("branchId") Integer branchId);

    List<ClassHourRecordVo> getClassHourListByMemberId(@Param("shId") Integer shId,
                                                       @Param("memberId") Long memberId,
                                                       @Param("keyword") String keyword,
                                                       @Param("classHourYear") Integer classHourYear);

    /**
     * 按用户查询全部学时，包含已挂会员和未挂会员的流水。
     */
    List<ClassHourRecordVo> getClassHourListByUserId(@Param("shId") Integer shId,
                                                     @Param("userId") Long userId,
                                                     @Param("keyword") String keyword,
                                                     @Param("classHourYear") Integer classHourYear);

    BigDecimal getClassHourSum(@Param("shId") Integer shId,
                               @Param("memberId") Long memberId,
                               @Param("classHourYear") Integer classHourYear);

    /**
     * 按用户汇总全部学时，classHourYear 为空时统计历年累计。
     */
    BigDecimal getClassHourSumByUserId(@Param("shId") Integer shId,
                                       @Param("userId") Long userId,
                                       @Param("classHourYear") Integer classHourYear);

    /**
     * 学时导出：按「用户」汇总全部未删除流水（一人一行）。
     * 与学员列表的「累计学时」同一口径，不再按会员身份分组，避免同一人被拆成多行。
     */
    List<ClassHourUserSumVo> sumClassHourByUser(@Param("shId") Integer shId,
                                               @Param("keyword") String keyword,
                                               @Param("classHourYear") Integer classHourYear);

    List<ClassHourCompanyMemberVo> getMemberIdByCompanyNames(@Param("shId") Integer shId,
                                                             @Param("companyNames") List<String> companyNames);

    int countBySource(@Param("shId") Integer shId,
                      @Param("userId") Long userId,
                      @Param("sourceType") Integer sourceType,
                      @Param("sourceId") Long sourceId,
                      @Param("courseId") Long courseId);

    /**
     * 把历史在线课堂学时（course_id 为空）归位到课时所属课程。
     * 只在「报名课程 == 课时所属课程」时调用，避免把内容源课程的存量学时错归到引用课程。
     */
    int attachLegacyOnlineClassHours(@Param("shId") Integer shId,
                                     @Param("userId") Long userId,
                                     @Param("courseId") Long courseId,
                                     @Param("sourceIds") List<Long> sourceIds);

    /**
     * 按协会和用户解析当前会员身份，优先代表人会员，再取关联会员。
     */
    Long getCurrentMemberId(@Param("shId") Integer shId, @Param("userId") Long userId);

    /**
     * 锁定原用户的课程学时并返回占用状态，避免换人与证书绑定并发导致归属错乱。
     */
    List<Integer> lockOnlineClassHourOccupation(@Param("shId") Integer shId,
                                                @Param("userId") Long userId,
                                                @Param("sourceIds") List<Long> sourceIds);

    /**
     * 将换人后已由新用户持有的重复且未占用在线课堂流水逻辑删除。
     */
    int deleteDuplicateOnlineClassHours(@Param("shId") Integer shId,
                                        @Param("oldUserId") Long oldUserId,
                                        @Param("newUserId") Long newUserId,
                                        @Param("courseId") Long courseId,
                                        @Param("sourceIds") List<Long> sourceIds);

    /**
     * 将课程范围内剩余在线课堂流水转给新用户。
     */
    int transferOnlineClassHours(@Param("shId") Integer shId,
                                 @Param("oldUserId") Long oldUserId,
                                 @Param("newUserId") Long newUserId,
                                 @Param("newMemberId") Long newMemberId,
                                 @Param("courseId") Long courseId,
                                 @Param("sourceIds") List<Long> sourceIds);

    List<WxClassHourVo> getWxClassHourList(@Param("shId") Integer shId,
                                           @Param("userId") Long userId,
                                           @Param("resubmitMemberCertId") Long resubmitMemberCertId,
                                           @Param("classHourType") Integer classHourType,
                                           @Param("classHourYear") Integer classHourYear);

    /**
     * 我的学时筛选项：当前学时类型下已存在的学时年度（降序）。
     */
    List<Integer> getClassHourYears(@Param("shId") Integer shId,
                                    @Param("userId") Long userId,
                                    @Param("classHourType") Integer classHourType);

    BigDecimal getAvailableSumByUserId(@Param("shId") Integer shId,
                                       @Param("userId") Long userId);

    /**
     * 按证书实例查询关联学时明细。
     * 条件必须带 shId：索引是 (sh_id, member_cert_id)，缺最左列会退化成全表扫描。
     */
    List<CertClassHourRecordBo> getClassHourRecordsByMcId(@Param("shId") Integer shId,
                                                          @Param("mcId") Long mcId);

    /**
     * 批量释放证书占用的学时（member_cert_id 置空）。selective 更新无法写 null，需专用 SQL。
     * 条件必须带 shId：索引是 (sh_id, member_cert_id)，缺最左列会退化成全表扫描，
     * RR 下等于把整表行锁住，阻塞所有学时写入。
     */
    int releaseByMcIds(@Param("shId") Integer shId, @Param("mcIds") List<Long> mcIds);

    /**
     * 仅占用仍空闲的学时；条件带学时类型/年度，避免校验后学时被改导致证书年度与学时不一致。
     * 返回实际更新行数，用于并发下校验。
     */
    int bindByIdsIfFree(@Param("shId") Integer shId,
                        @Param("userId") Long userId,
                        @Param("mcId") Long mcId,
                        @Param("ids") List<Long> ids,
                        @Param("classHourType") Integer classHourType,
                        @Param("classHourYear") Integer classHourYear);

    /**
     * 按 id 批量查所选学时的金额/类型/年度/占用状态，供证书申请一次性校验与汇总。
     */
    List<ClassHourApplyRecordBo> selectApplyClassHours(@Param("shId") Integer shId,
                                                       @Param("userId") Long userId,
                                                       @Param("ids") List<Long> ids,
                                                       @Param("allowOccupiedMcId") Long allowOccupiedMcId);

    /**
     * 编辑学时事项/类型/年度：仅在未被证书占用时更新类型与年度（条件更新，防并发占用后改错口径）。
     */
    int updateClassHourIfFree(@Param("shId") Integer shId,
                              @Param("id") Long id,
                              @Param("content") String content,
                              @Param("classHourType") Integer classHourType,
                              @Param("classHourYear") Integer classHourYear);
}
