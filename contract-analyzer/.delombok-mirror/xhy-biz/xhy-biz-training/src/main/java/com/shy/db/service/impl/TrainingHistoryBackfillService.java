package com.shy.db.service.impl;

import com.shy.common.util.BatchExecutor;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.OnlineClassHourCandidate;
import com.shy.db.dao.TrainingHistoryBackfillMapper;
import com.shy.db.dao.XhyMemberClassHourMapper;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.dao.ZpArticleInteractiveMapper;
import com.shy.db.dao.ZpOnlineClassroomMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.entity.XhyMemberUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.service.ChamberService;
import com.shy.db.service.support.TrainingStudentStatsSupport;
import com.shy.db.util.ZPExample;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.ToIntFunction;

/**
 * 5.10.0 数据迁移：历史在线课堂学时、学员回填。放在培训模块，超管只负责调用。
 * 主键用雪花。可重复执行：已有在线来源（含已删除）不再插入；已有学员按唯一键更新，不改原 id。
 * 先补学时，再回填学员。补学时不发学员变更事件，避免只重算刚插入的人。
 * 外层不加事务，每批单独提交。中断后从头再跑：已写入的来源不会再插，学员按唯一键更新。
 * 已删除或查不到的用户不再补学时，也不再写入学员。
 */
@Service
public class TrainingHistoryBackfillService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TrainingHistoryBackfillService.class);
    /**
     * 在线课堂学时来源。已删除的来源也视为补过，不能再插回来。
     */
    private static final int SOURCE_TYPE_ONLINE = 2;
    /**
     * 观看记录里的课时类型。
     */
    private static final int INTERACTIVE_TYPE_LESSON = 7;
    /**
     * 学时事项列长度。课时标题更长时截断，避免整批被严格模式打回。
     */
    private static final int CONTENT_MAX_LENGTH = 200;
    @Resource
    private ChamberService chamberService;
    @Resource
    private TrainingHistoryBackfillMapper backfillMapper;
    @Resource
    private TrainingStudentStatsSupport trainingStudentStatsSupport;
    @Resource
    private ZpArticleInteractiveMapper interactiveMapper;
    @Resource
    private ZpOnlineClassroomMapper classroomMapper;
    @Resource
    private XhyMemberClassHourMapper classHourMapper;
    @Resource
    private XhyMemberMapper memberMapper;
    @Resource
    private XhyMemberUserMapper memberUserMapper;
    @Resource
    private XhyUserMapper userMapper;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Resource
    private RedisUtil redisUtil;

    /**
     * 5.10.0 数据迁移：补历史在线课堂学时。不重算学员，累计留给回填学员接口。
     */
    public Map<String, Object> addHistoricalOnlineClassHours(Integer single) {
        return runChambers("补历史在线课堂学时", single, this::addClassHoursForChamber);
    }

    /**
     * 5.10.0 数据迁移：回填学员累计学时和最近学习时间。需要先补完学时，新流水才会算进去。
     */
    public Map<String, Object> saveHistoricalTrainingStudents(Integer single) {
        return runChambers("回填培训学员", single, this::saveStudentsForChamber);
    }

    private Map<String, Object> runChambers(String action, Integer single, ToIntFunction<Integer> chamberTask) {
        List<Integer> shIds = chamberService.selectShIdList(null);
        List<Integer> failedShIds = new ArrayList<>();
        int total = 0;
        int count = 0;
        if (shIds != null) {
            for (Integer shId : shIds) {
                // single 只跑一个协会，正式库先看耗时。不按协会 id 跳过：中断后从头再跑，靠来源和唯一键避开已写入的数据。
                if (shId == null || (single != null && !Objects.equals(shId, single))) {
                    continue;
                }
                total++;
                // 学时来源没有唯一键。两个接口共用这把锁，避免补学时和回填学员叠在同一协会上。
                String lockKey = "training:history:backfill:" + shId;
                RLock lock = redisUtil.getLock(lockKey);
                if (!tryBackfillLock(lock, action, shId)) {
                    failedShIds.add(shId);
                    continue;
                }
                try {
                    // 一个协会失败不影响其他协会，已提交的批次靠来源判断跳过，可以再调一次。
                    count += chamberTask.applyAsInt(shId);
                    log.error("{}完成 shId={}", action, shId);
                } catch (Exception exception) {
                    failedShIds.add(shId);
                    log.error("{}失败 shId={}", action, shId, exception);
                } finally {
                    unlockBackfill(lock, action, shId);
                }
            }
        }
        Map<String, Object> data = new HashMap<>(4);
        data.put("total", total);
        data.put("count", count);
        data.put("failedShIds", failedShIds);
        return data;
    }

    private boolean tryBackfillLock(RLock lock, String action, Integer shId) {
        try {
            // 不等待。看门狗续期，避免协会数据量大时锁先过期、第二个请求插进来。
            if (lock.tryLock(0, TimeUnit.SECONDS)) {
                return true;
            }
            log.error("{}未拿到迁移锁，该协会已有迁移在执行 shId={}", action, shId);
            return false;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.error("{}获取迁移锁被中断 shId={}", action, shId, exception);
            return false;
        } catch (Exception exception) {
            // Redis 异常时不继续写，避免没锁住仍插入重复学时。
            log.error("{}获取迁移锁失败 shId={}", action, shId, exception);
            return false;
        }
    }

    private void unlockBackfill(RLock lock, String action, Integer shId) {
        try {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        } catch (Exception exception) {
            // 释放失败不能打断后面的协会，锁会随看门狗超时释放。
            log.error("{}释放迁移锁失败 shId={}", action, shId, exception);
        }
    }

    private int addClassHoursForChamber(Integer shId) {
        // 课时侧驱动：先取本协会未删除且有学时的课时，再按课时批查观看。
        // 原实现按观看主键翻页，第 2 页起优化器会改走主键、跨协会扫表；从课时侧查只走 idx_sh_art(sh_id, article_id)。
        List<ZpOnlineClassroom> lessons = listChamberLessons(shId);
        if (lessons.isEmpty()) {
            return 0;
        }
        AtomicInteger inserted = new AtomicInteger();
        // 课时按批处理：一批只带这些课时的观看，内存和 IN 长度都受控，不再是"全协会候选聚合"。
        BatchExecutor.batch(lessons, lessonBatch -> {
            // 同一课时的全部观看必然落在同一批里，所以批内去重就够，不需要跨批或全协会聚合。
            List<OnlineClassHourCandidate> candidates = collectCandidates(shId, lessonBatch);
            if (candidates.isEmpty()) {
                return Collections.emptyList();
            }
            List<Long> userIds = new ArrayList<>(candidates.size());
            for (OnlineClassHourCandidate row : candidates) {
                userIds.add(row.getUserId());
            }
            Set<Long> aliveUserIds = findAliveUserIds(shId, userIds);
            // 已注销或不属于本协会的用户不再补学时，避免删掉的人被迁移写回来。
            candidates.removeIf(row -> !aliveUserIds.contains(row.getUserId()));
            if (candidates.isEmpty()) {
                return Collections.emptyList();
            }
            userIds.clear();
            for (OnlineClassHourCandidate row : candidates) {
                userIds.add(row.getUserId());
            }
            // 会员身份按批解析，插入时不再按人查库。
            Map<Long, Long> memberIds = findMemberIds(shId, userIds);
            inserted.addAndGet(insertClassHours(shId, candidates, memberIds));
            return Collections.emptyList();
        });
        return inserted.get();
    }

    /**
     * 5.10.0 数据迁移：本协会未删除、且配置了正学时的课时。
     * 课时表只有"课程 × 课时"量级，按 sh_id 扫没有压力；课时的 deleted 是 Boolean，与观看记录的 Integer 不是同一套写法。
     */
    private List<ZpOnlineClassroom> listChamberLessons(Integer shId) {
        ZPExample example = new ZPExample(ZpOnlineClassroom.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andGreaterThan("classHours", 0);
        example.selectProperties("id", "shId", "title", "classHours", "deleted");
        List<ZpOnlineClassroom> list = classroomMapper.selectByExample(example);
        return list == null ? Collections.emptyList() : list;
    }

    /**
     * 5.10.0 数据迁移：按课时批取"已获得学时"的观看记录。
     * 走 idx_sh_art(sh_id, article_id)：等值 sh_id + 课时 IN，不排序、不翻页，只读本协会的候选。
     */
    private List<OnlineClassHourCandidate> collectCandidates(Integer shId, List<ZpOnlineClassroom> lessons) {
        Map<Long, ZpOnlineClassroom> lessonMap = new HashMap<>(lessons.size() * 2);
        List<Long> lessonIds = new ArrayList<>(lessons.size());
        for (ZpOnlineClassroom lesson : lessons) {
            if (lesson.getId() == null) {
                continue;
            }
            lessonMap.put(lesson.getId(), lesson);
            lessonIds.add(lesson.getId());
        }
        if (lessonIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpArticleInteractive.class);
        
        // 观看记录的 deleted 存的是 0/1。
        // 只认已经获得学时、并且有最后改写时间的观看；没有改写时间就排不出先后。
        example.and().andEqualTo("shId", shId).andIn("articleId", lessonIds).andEqualTo("type", INTERACTIVE_TYPE_LESSON).andEqualTo("deleted", 0).andGreaterThan("userId", 0L).andEqualTo("hoursAdd", true).andIsNotNull("updateTime");
        example.selectProperties("id", "userId", "articleId", "updateTime");
        List<ZpArticleInteractive> rows = interactiveMapper.selectByExample(example);
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>(0);
        }
        Map<String, OnlineClassHourCandidate> chosen = new LinkedHashMap<>();
        for (ZpArticleInteractive row : rows) {
            // 学时是否大于 0 在这里判断：课时学时为空、或折成两位后不大于 0 的不补。
            OnlineClassHourCandidate candidate = toCandidate(row, lessonMap.get(row.getArticleId()));
            if (candidate == null) {
                continue;
            }
            String key = sourceKey(candidate.getUserId(), candidate.getSourceId());
            OnlineClassHourCandidate current = chosen.get(key);
            // 同一人同一课时有多条观看时只留更晚的一条；时间相同留互动 id 更小的，重复执行选中的是同一条。
            if (current == null || preferLater(candidate, current)) {
                chosen.put(key, candidate);
            }
        }
        return new ArrayList<>(chosen.values());
    }

    private OnlineClassHourCandidate toCandidate(ZpArticleInteractive row, ZpOnlineClassroom classroom) {
        if (classroom == null || classroom.getClassHours() == null) {
            return null;
        }
        // 课时学时是 Float。用 toString 再转 BigDecimal，避免二进制小数被放大。
        // 折成两位后再丢掉不大于 0 的，避免补出 0 学时。
        BigDecimal hours = new BigDecimal(classroom.getClassHours().toString()).setScale(2, RoundingMode.HALF_UP);
        if (hours.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        OnlineClassHourCandidate candidate = new OnlineClassHourCandidate();
        candidate.setInteractiveId(row.getId());
        candidate.setUserId(row.getUserId());
        candidate.setSourceId(row.getArticleId());
        // 观看表没有单独的“获得学时时间”，发生时间用这条观看的最后改写时间。
        candidate.setWatchedAt(row.getUpdateTime());
        candidate.setClassHours(hours);
        candidate.setTitle(classroom.getTitle());
        return candidate;
    }

    /**
     * 时间相同留互动 id 更小的一条，重复执行时选中的是同一条观看。
     */
    private boolean preferLater(OnlineClassHourCandidate incoming, OnlineClassHourCandidate current) {
        int compared = incoming.getWatchedAt().compareTo(current.getWatchedAt());
        if (compared != 0) {
            return compared > 0;
        }
        return incoming.getInteractiveId() < current.getInteractiveId();
    }

    private int insertClassHours(Integer shId, Collection<OnlineClassHourCandidate> candidates, Map<Long, Long> memberIds) {
        AtomicInteger inserted = new AtomicInteger();
        BatchExecutor.batch(candidates, batch -> {
            List<OnlineClassHourCandidate> fresh = excludeExisting(shId, batch);
            if (fresh.isEmpty()) {
                return Collections.emptyList();
            }
            Date now = new Date();
            List<XhyMemberClassHour> records = new ArrayList<>();
            for (OnlineClassHourCandidate row : fresh) {
                records.add(buildClassHour(shId, row, memberIds.get(row.getUserId()), now));
            }
            // 每批单独提交。不发学员变更事件，避免只重算拿到新学时的人，学员名单由下一个接口统一回填。
            transactionTemplate.executeWithoutResult(status -> classHourMapper.batchInsertSelectiveWithoutGeneratedKeys(records));
            inserted.addAndGet(records.size());
            return Collections.emptyList();
        });
        return inserted.get();
    }

    private List<OnlineClassHourCandidate> excludeExisting(Integer shId, List<OnlineClassHourCandidate> batch) {
        List<Long> userIds = new ArrayList<>();
        List<Long> sourceIds = new ArrayList<>();
        for (OnlineClassHourCandidate row : batch) {
            userIds.add(row.getUserId());
            sourceIds.add(row.getSourceId());
        }
        ZPExample example = new ZPExample(XhyMemberClassHour.class);
        // 不带 deleted：秘书处删过或换人转走的来源不能再补回来。
        example.and().andEqualTo("shId", shId).andEqualTo("sourceType", SOURCE_TYPE_ONLINE).andIn("userId", userIds).andIn("sourceId", sourceIds);
        example.selectProperties("userId", "sourceId");
        // 两个 IN 会把交叉组合上真实存在的流水也查出来。这里只收下库里实际的 userId:sourceId。
        // 已有 (u1, 5) 不会让待插的 (u1, 7) 被当成已存在。表上那个索引不是唯一键，插重只能靠这一步挡住。
        Set<String> existed = new HashSet<>();
        for (XhyMemberClassHour row : classHourMapper.selectByExample(example)) {
            existed.add(sourceKey(row.getUserId(), row.getSourceId()));
        }
        List<OnlineClassHourCandidate> fresh = new ArrayList<>();
        for (OnlineClassHourCandidate row : batch) {
            if (!existed.contains(sourceKey(row.getUserId(), row.getSourceId()))) {
                fresh.add(row);
            }
        }
        return fresh;
    }

    private XhyMemberClassHour buildClassHour(Integer shId, OnlineClassHourCandidate row, Long memberId, Date now) {
        XhyMemberClassHour record = new XhyMemberClassHour();
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(shId);
        // 没有会员身份时 memberId 为空。选择性插入会省掉该列，普通用户允许不挂会籍。
        record.setMemberId(memberId);
        record.setUserId(row.getUserId());
        record.setClassHours(row.getClassHours());
        record.setEventTime(row.getWatchedAt());
        record.setContent(trimContent(row.getTitle()));
        record.setSourceType(SOURCE_TYPE_ONLINE);
        record.setSourceId(row.getSourceId());
        record.setDeleted(false);
        record.setCreateTime(now);
        record.setUpdateTime(now);
        return record;
    }

    private String trimContent(String title) {
        if (title == null || title.length() <= CONTENT_MAX_LENGTH) {
            return title;
        }
        return title.substring(0, CONTENT_MAX_LENGTH);
    }

    private Set<Long> findAliveUserIds(Integer shId, List<Long> userIds) {
        Set<Long> alive = new HashSet<>();
        if (userIds == null || userIds.isEmpty()) {
            return alive;
        }
        // 按批查未删除用户。观看记录里的 userId 可能已经注销，不能再当成迁移对象。
        BatchExecutor.batch(userIds, batch -> {
            ZPExample example = new ZPExample(XhyUser.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", batch);
            example.selectProperties("id");
            for (XhyUser user : userMapper.selectByExample(example)) {
                if (user.getId() != null) {
                    alive.add(user.getId());
                }
            }
            return Collections.emptyList();
        });
        return alive;
    }

    private Map<Long, Long> findMemberIds(Integer shId, List<Long> userIds) {
        // 与 getCurrentMemberId 同一规则：未删除代表人会员取最大 id，否则取仍有效的关联会员最大 id。
        // 不走 getMemberIdByUserId。那个方法不带协会，多个会员时取查询结果第一条，和学时换人用的规则不是一套。
        Map<Long, Long> memberIds = findDirectMemberIds(shId, userIds);
        List<Long> missing = new ArrayList<>();
        for (Long userId : userIds) {
            if (!memberIds.containsKey(userId)) {
                missing.add(userId);
            }
        }
        if (!missing.isEmpty()) {
            // 没有代表人会员时，再取仍有效的关联会员，多个时留 id 更大的。
            memberIds.putAll(findLinkedMemberIds(shId, missing));
        }
        return memberIds;
    }

    private Map<Long, Long> findDirectMemberIds(Integer shId, List<Long> userIds) {
        Map<Long, Long> memberIds = new HashMap<>();
        BatchExecutor.batch(userIds, batch -> {
            ZPExample example = new ZPExample(XhyMember.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("userId", batch);
            example.selectProperties("id", "userId");
            for (XhyMember member : memberMapper.selectByExample(example)) {
                if (member.getUserId() != null && member.getId() != null) {
                    memberIds.merge(member.getUserId(), member.getId(), Math::max);
                }
            }
            return Collections.emptyList();
        });
        return memberIds;
    }

    private Map<Long, Long> findLinkedMemberIds(Integer shId, List<Long> userIds) {
        Map<Long, Long> memberIds = new HashMap<>();
        BatchExecutor.batch(userIds, batch -> {
            ZPExample userExample = new ZPExample(XhyMemberUser.class);
            userExample.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("userId", batch);
            userExample.selectProperties("userId", "memberId");
            List<XhyMemberUser> links = memberUserMapper.selectByExample(userExample);
            Set<Long> aliveMemberIds = findAliveMemberIds(shId, links);
            for (XhyMemberUser link : links) {
                if (link.getUserId() != null && aliveMemberIds.contains(link.getMemberId())) {
                    memberIds.merge(link.getUserId(), link.getMemberId(), Math::max);
                }
            }
            return Collections.emptyList();
        });
        return memberIds;
    }

    private Set<Long> findAliveMemberIds(Integer shId, List<XhyMemberUser> links) {
        List<Long> memberIds = new ArrayList<>();
        for (XhyMemberUser link : links) {
            if (link.getMemberId() != null) {
                memberIds.add(link.getMemberId());
            }
        }
        Set<Long> alive = new HashSet<>();
        if (memberIds.isEmpty()) {
            return alive;
        }
        BatchExecutor.batch(memberIds, batch -> {
            ZPExample example = new ZPExample(XhyMember.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", batch);
            example.selectProperties("id");
            for (XhyMember member : memberMapper.selectByExample(example)) {
                alive.add(member.getId());
            }
            return Collections.emptyList();
        });
        return alive;
    }

    private int saveStudentsForChamber(Integer shId) {
        Set<Long> userIds = collectStudentUserIds(shId);
        if (userIds.isEmpty()) {
            return 0;
        }
        AtomicInteger processed = new AtomicInteger();
        BatchExecutor.batch(userIds, batch -> {
            // 只调只依赖 Mapper 的重算组件：超管按 jar 排除了培训模块的业务 Service，注入 Service 会让超管启动时缺 Bean。
            // 累计学时、最近学习时间走换人重算同一套逻辑，避免回填和日常维护各算一套。
            // 学时是未删除流水的合计，不限来源；最近学习时间是全部课时观看的最大修改时间，不要求已经获得学时。
            // 没有观看时学习时间为空，已有学员也会被写成空。软删的学员会被恢复。
            // 不发学员事件。学时监听只重算拿到新学时的人，报名成功但还没有学时的人会漏掉。
            trainingStudentStatsSupport.updateStudentStats(shId, batch);
            processed.addAndGet(batch.size());
            return Collections.emptyList();
        });
        return processed.get();
    }

    private Set<Long> collectStudentUserIds(Integer shId) {
        Set<Long> userIds = new LinkedHashSet<>();
        // 两条 SQL 都只返回本协会未删除用户。已注销的人即使有报名或学时也不再回填。
        List<Long> signupUserIds = backfillMapper.listSuccessfulSignUserIds(shId);
        if (signupUserIds != null) {
            // 报名成功的人即使当前学时合计不大于 0 也保留。
            userIds.addAll(signupUserIds);
        }
        List<Long> hourUserIds = backfillMapper.listUserIdsWithPositiveClassHours(shId);
        if (hourUserIds != null) {
            userIds.addAll(hourUserIds);
        }
        return userIds;
    }

    private String sourceKey(Long userId, Long sourceId) {
        return userId + ":" + sourceId;
    }
}
