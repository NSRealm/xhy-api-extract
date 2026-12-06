package com.shy.db.service;

import com.shy.db.bo.UserAttendExportSearchBo;
import com.shy.db.entity.XhyUserAttend;
import com.shy.db.vo.UserAttendListVo;
import com.shy.db.vo.UserAttendYearReportVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员动态（我的参与）读侧服务 —— kernel 域。
 * 跨域标题/会员/单位/登录信息一律经 SPI 契约获取，本服务不依赖任何业务域模块。
 * 写入收敛在 signup 域 UserAttendWriteService（报名场景）与 spi.attend.UserAttendWriteSpi（非报名场景）。
 */
public interface UserAttendService {

    Map<String, Object> getList(Integer shId, Integer type, Integer status, Long userId, Integer page, Integer size);

    /**
     * 超管删除会员动态记录。
     * 传入单位会员 memberId 时，删除该单位在同一参与主体（subjectType+subjectId）下的全部动态；个人会员或未传 memberId 时只删这一条。
     */
    void deleteByAdmin(Integer shId, Long id, Long memberId);

    /**
     * 获取动态列表：传 memberId 时按会员类型查（单位会员按 companyId，个人会员按 userId），或直接传 userId 查询。
     * 列表会回填 participantNames（单位会员为该主体下全部参与者姓名逗号拼接）。
     * @param subjectType 参与对象类型：1现场活动、6在线培训、7在线考试、8问卷调查、9信息收集、10投票评选、11会员投稿、12供求、14项目合作、15数据上报
     */
    List<UserAttendListVo> getAttendList(Integer shId, Long memberId, Long userId, Integer page, Integer size,
                                         Integer subjectType, Date startTime, Date endTime);

    /**
     * 解析当前登录用户可查看的会员 ID。优先 login.memberId；传入 myMemberId 时须为本人或该会员下人员。
     */
    Long getSelfMemberId(Integer shId, Long userId, Long myMemberId);

    /**
     * 会员动态年度报告：按自然年、按类型计数。单位会员同一主体(subjectType+subjectId)去重后计数。
     */
    UserAttendYearReportVo getAttendYearReport(Integer shId, Long memberId, Integer year);

    /**
     * 会员动态列表。year 为空查全部；有值时按自然年 1月1日～12月31日。
     * keyword：未选类型时按参与者姓名；已选类型时按事项标题或参与者姓名（或）。
     */
    List<UserAttendListVo> getAttendListByYear(Integer shId, Long memberId, Integer year, Integer subjectType,
                                               Integer page, Integer size, String keyword);

    String export(Integer shId, List<Long> memberIds, Date startTime, Date endTime);

    /**
     * 校验会员动态导出时间：开始、结束必填，且间隔不超过一年。
     */
    void validateAttendExportTime(Date startTime, Date endTime);

    /**
     * 按会员列表筛选条件导出动态（跨页，不含勾选）。动态时间用 attendStartTime / attendEndTime。
     * 由异步导出任务调用，userId 为任务操作人。
     * 会员与动态均按批次查询（每批 500），不要一次拉全量会员。
     */
    String exportBySearch(UserAttendExportSearchBo params, Long userId);
}
