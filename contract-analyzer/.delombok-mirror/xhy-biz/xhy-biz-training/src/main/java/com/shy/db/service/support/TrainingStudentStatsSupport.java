package com.shy.db.service.support;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TrainingStudentMapper;
import com.shy.db.entity.XhyTrainingStudent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 学员冗余数据（累计学时、最近学习时间）重算。
 * <p>
 * 汇总用普通 SELECT（一致性读、不加锁）再显式批量 upsert，不再用 INSERT ... SELECT 直读学时表：
 * REPEATABLE READ 下那是锁定读，会把命中的学时行（含相邻 user_id 的间隙锁）锁到外层业务事务提交，
 * 与并发的学时写入互相等待甚至死锁。代价是 RR 事务里普通 SELECT 读的是事务快照，
 * 同一用户此刻若有并发学时写入会少算，该用户下一次学时事件会按最终流水重算修正。
 * <p>
 * 只依赖学员 Mapper，<b>禁止在此注入任何业务 Service / Feign</b>：超管应用按 jar 排除了整个培训模块的
 * 组件扫描，只白名单放行回填服务、用户删除监听和本类（见 xhy-super-admin 的 SuperAdminBizJarExcludeFilter）。
 * 回填服务要复用这段重算逻辑，本类一旦带上跨 Bean 依赖，超管启动时就会缺 Bean，
 * 而 Mapper 由超管的 @MapperScan 注册，不受组件扫描排除影响。
 * <p>
 * 本类只做「汇总 + 批量 upsert」，不负责分批与事务边界：调用方用 BatchExecutor 分批，
 * 需要与来源写操作保持原子的场景（学时增删）由来源事务兜住。
 */
@Component
public class TrainingStudentStatsSupport {

    @Resource
    private TrainingStudentMapper trainingStudentMapper;

    /**
     * 按最终数据覆盖累计学时与最近学习时间（换人重算、存量回填），允许学习时间下降或清空。
     * 学员行不存在时按唯一键插入，故软删的学员会被恢复。要求调用方已分批。
     */
    public void updateStudentStats(Integer shId, List<Long> userIds) {
        if (shId == null || userIds == null || userIds.isEmpty()) {
            return;
        }
        List<XhyTrainingStudent> records = buildStudentRows(shId, userIds);
        Map<Long, BigDecimal> hourMap = sumClassHours(shId, userIds);
        Map<Long, Date> studyTimeMap = maxStudyTime(shId, userIds);
        for (XhyTrainingStudent record : records) {
            record.setClassHours(hourMap.getOrDefault(record.getUserId(), BigDecimal.ZERO));
            // 没有观看记录时写空：换人后旧用户不应再显示学习时间。
            record.setLastStudyTime(studyTimeMap.get(record.getUserId()));
        }
        trainingStudentMapper.batchUpsertStudentStats(records);
    }

    /**
     * 按未删除流水校准累计学时并确保学员行存在（报名成功、学时增删）。
     * 学时是未删除流水的合计，不限来源。要求调用方已分批。
     */
    public void updateClassHours(Integer shId, List<Long> userIds) {
        if (shId == null || userIds == null || userIds.isEmpty()) {
            return;
        }
        List<XhyTrainingStudent> records = buildStudentRows(shId, userIds);
        Map<Long, BigDecimal> hourMap = sumClassHours(shId, userIds);
        for (XhyTrainingStudent record : records) {
            // 没有学时流水的人也落 0，与原 LEFT JOIN + COALESCE 口径一致。
            record.setClassHours(hourMap.getOrDefault(record.getUserId(), BigDecimal.ZERO));
        }
        trainingStudentMapper.batchUpsertClassHours(records);
    }

    /**
     * 学习时间事件：已建档只推进时间（更晚才覆盖，异步乱序也不会倒退）；
     * 未建档时先确认有报名/学时来源，再按未删除流水合计建档，避免进度事件把已有学时写成 0。
     */
    public void updateLastStudyTime(Integer shId, Long userId, Date studyTime) {
        if (shId == null || userId == null) {
            return;
        }
        // 未删除的学员行：一条 UPDATE 推进时间，不改累计学时
        if (trainingStudentMapper.updateLastStudyTime(shId, userId, studyTime) > 0) {
            return;
        }
        // 没有学员/报名/学时来源时直接返回，不给只看过视频的人造学员行
        if (trainingStudentMapper.existsStudentSource(shId, userId) == null) {
            return;
        }
        // 首次建档按未删除流水合计写入，写死 0 会把已有学时显示成 0，之后没有新的学时事件就不会再重算
        Map<Long, BigDecimal> hourMap = sumClassHours(shId, Collections.singletonList(userId));
        trainingStudentMapper.insertStudentOnStudy(SequenceUtils.getLongSequence(), shId, userId,
                hourMap.getOrDefault(userId, BigDecimal.ZERO), studyTime);
    }

    private List<XhyTrainingStudent> buildStudentRows(Integer shId, List<Long> userIds) {
        // 按 user_id 升序拼 values：并发批次对同一唯一键（uk_sh_user = sh_id + user_id）的加锁顺序一致，
        // 避免两个重叠批次的 upsert 交叉持锁形成死锁。
        return userIds.stream().filter(Objects::nonNull).sorted().map(userId -> {
            XhyTrainingStudent student = new XhyTrainingStudent();
            // 新行用雪花；已有学员走唯一键更新，不会改掉原来的 id。
            student.setId(SequenceUtils.getLongSequence());
            student.setShId(shId);
            student.setUserId(userId);
            return student;
        }).collect(Collectors.toList());
    }

    private Map<Long, BigDecimal> sumClassHours(Integer shId, List<Long> userIds) {
        return trainingStudentMapper.sumClassHoursByUsers(shId, userIds).stream()
                .filter(row -> row.getUserId() != null && row.getClassHours() != null)
                .collect(Collectors.toMap(XhyTrainingStudent::getUserId, XhyTrainingStudent::getClassHours,
                        (left, right) -> left));
    }

    private Map<Long, Date> maxStudyTime(Integer shId, List<Long> userIds) {
        return trainingStudentMapper.maxStudyTimeByUsers(shId, userIds).stream()
                .filter(row -> row.getUserId() != null && row.getLastStudyTime() != null)
                .collect(Collectors.toMap(XhyTrainingStudent::getUserId, XhyTrainingStudent::getLastStudyTime,
                        (left, right) -> left));
    }
}
