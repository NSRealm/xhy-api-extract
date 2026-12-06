package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyActorTypeRefMapper;
import com.shy.db.entity.XhyActorTypeRef;
import com.shy.db.service.ActorTypeRefService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 主体 ↔ 类型归属关系服务实现。
 * <p>
 * 只操作 {@code xhy_actor_type_ref}：读用 {@code ZPExample} / 自定义查询，写用通用 Mapper 方法。
 * 三条约定的完整说明见 {@link ActorTypeRefService} 的类注释。
 */
@Service
public class ActorTypeRefServiceImpl implements ActorTypeRefService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActorTypeRefServiceImpl.class);
    @Autowired
    private XhyActorTypeRefMapper actorTypeRefMapper;

    @Override
    public XhyActorTypeRef getById(Long refId) {
        return refId == null ? null : actorTypeRefMapper.selectByPrimaryKey(refId);
    }

    @Override
    public Map<Long, XhyActorTypeRef> mapByIds(Collection<Long> refIds) {
        if (CollUtil.isEmpty(refIds)) {
            return Collections.emptyMap();
        }
        // 去重 + 过滤空值：调用方常直接传 stream 收集出来的列表
        List<Long> ids = refIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        // 集合可能超过 1000，用 BatchExecutor 分批（避免超长 IN 退化为全表扫）
        List<XhyActorTypeRef> refs = BatchExecutor.batch(ids, actorTypeRefMapper::selectByIds);
        return refs.stream().collect(Collectors.toMap(XhyActorTypeRef::getId, Function.identity(), (a, b) -> a));
    }

    @Override
    public XhyActorTypeRef findActiveBySubjectAndType(Long subjectId, Long typeId) {
        if (subjectId == null || typeId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyActorTypeRef.class);
        example.or().andEqualTo("subjectId", subjectId).andEqualTo("typeId", typeId).andEqualTo("deleted", 0);
        return actorTypeRefMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyActorTypeRef> listActiveByTypeAndSubjects(Collection<Long> subjectIds, Long typeId) {
        if (CollUtil.isEmpty(subjectIds) || typeId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyActorTypeRef.class);
        example.or().andIn("subjectId", subjectIds).andEqualTo("typeId", typeId).andEqualTo("deleted", 0);
        return actorTypeRefMapper.selectByExample(example);
    }

    @Override
    public List<XhyActorTypeRef> listActiveBySubject(Integer shId, Long subjectId) {
        if (shId == null || subjectId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyActorTypeRef.class);
        example.or().andEqualTo("shId", shId).andEqualTo("subjectId", subjectId).andEqualTo("deleted", 0);
        return actorTypeRefMapper.selectByExample(example);
    }

    @Override
    public List<XhyActorTypeRef> listActiveByType(Integer shId, Long typeId) {
        if (shId == null || typeId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyActorTypeRef.class);
        example.or().andEqualTo("shId", shId).andEqualTo("typeId", typeId).andEqualTo("deleted", 0);
        return actorTypeRefMapper.selectByExample(example);
    }

    @Override
    public List<Long> listTypeIdsBySubject(Integer shId, Integer subjectType, Long subjectId) {
        return actorTypeRefMapper.selectTypeIdsBySubject(shId, subjectType, subjectId);
    }

    @Override
    public List<Long> listSubjectIdsByType(Integer shId, Integer subjectType, Long typeId) {
        return actorTypeRefMapper.selectSubjectIdsByType(shId, subjectType, typeId);
    }

    @Override
    public int countActiveByType(Integer shId, Long typeId) {
        ZPExample example = new ZPExample(XhyActorTypeRef.class);
        example.and().andEqualTo("typeId", typeId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return actorTypeRefMapper.selectCountByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long upsert(Integer shId, Integer subjectType, Long subjectId, Long typeId) {
        // 四个值都是"按唯一键查"的入参：任缺一个，tk-MyBatis 的 andEqualTo(col, null) 会抛
        // "Value for shId cannot be null" 这种看不懂的错（历史上 `updateType` 就这么崩过），这里先拦清楚
        AssertUtils.error(shId == null || subjectType == null || subjectId == null || typeId == null, "协会、主体类型、主体与类型都不能为空！");
        // ① 按去重口径查（含软删行）：先查才能判断"恢复已有行"还是"新建行"
        XhyActorTypeRef exist = actorTypeRefMapper.selectByUniqueKey(shId, subjectType, subjectId, typeId);
        if (exist != null) {
            // ② 曾经解除过归属：恢复同一行（列值都还在），不新建 —— 否则历史从业记录会与旧归属脱钩
            if (Boolean.TRUE.equals(exist.getDeleted())) {
                actorTypeRefMapper.updateById(exist.getId(), "deleted", false);
            }
            return exist.getId();
        }
        // ③ 全新归属：id 用序列生成（调用方拿它当从业记录 id）
        Long refId = SequenceUtils.getLongSequence();
        actorTypeRefMapper.insertSelective(buildRef(refId, shId, subjectType, subjectId, typeId, new Date()));
        return refId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreate(Integer shId, Integer subjectType, Long typeId, Map<Long, Long> refIdBySubjectId) {
        if (CollUtil.isEmpty(refIdBySubjectId)) {
            return;
        }
        AssertUtils.error(shId == null || subjectType == null || typeId == null, "协会、主体类型与类型都不能为空！");
        // 归属行 id 由调用方给（= 它刚生成的从业记录 id）：缺了就不能建行，否则 id 为空的插入只会在库里报一句
        // 难懂的 SQL 错，这里先拦住并说清是哪几个主体
        AssertUtils.error(refIdBySubjectId.containsKey(null), "批量建归属行时主体 id 不能为空！");
        AssertUtils.error(refIdBySubjectId.containsValue(null), "批量建归属行时缺少归属行 id（主体 id：" + limitForMessage(refIdBySubjectId.entrySet().stream().filter(e -> e.getValue() == null).map(Map.Entry::getKey).collect(Collectors.toList())) + "）");
        List<Long> subjectIds = refIdBySubjectId.keySet().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (subjectIds.isEmpty()) {
            return;
        }
        // 按去重口径查一次（**含已软删行**）：主体可能很多，用 BatchExecutor 分批
        List<XhyActorTypeRef> existing = BatchExecutor.batch(subjectIds, batch -> {
            ZPExample example = new ZPExample(XhyActorTypeRef.class);
            example.and().andEqualTo("shId", shId).andEqualTo("typeId", typeId).andIn("subjectId", batch);
            return actorTypeRefMapper.selectByExample(example);
        });
        Set<Long> activeSubjects = new HashSet<>();
        Set<Long> releasedSubjects = new HashSet<>();
        for (XhyActorTypeRef ref : existing) {
            if (Boolean.TRUE.equals(ref.getDeleted())) {
                releasedSubjects.add(ref.getSubjectId());
            } else {
                activeSubjects.add(ref.getSubjectId());
            }
        }
        // 只存在"已解除"的历史归属行时不能插新行：归属行 id 与从业记录 id 共享，
        // 插新行会让历史那条从业记录与旧归属脱钩（正确做法是先 upsert 恢复原行、复用它的 id）。
        // 报错时把主体 id 带出来，否则导入了上千行只报一句"有冲突"，排查不动。
        AssertUtils.error(!releasedSubjects.isEmpty(), "以下主体在该类型下已有被解除过的归属记录，请先恢复原归属再导入：" + limitForMessage(releasedSubjects));
        // 已经有有效归属行的主体：**跳过但记账**（调用方的"新建/更新"判断本应把它们走更新路径，
        // 走到这里说明判断口径有偏差；静默跳过会让人以为都建好了，所以留一行 warn 便于追）
        Set<Long> skipped = new HashSet<>(activeSubjects);
        List<XhyActorTypeRef> toInsert = subjectIds.stream().filter(subjectId -> !skipped.contains(subjectId)).map(subjectId -> buildRef(refIdBySubjectId.get(subjectId), shId, subjectType, subjectId, typeId, new Date())).collect(Collectors.toList());
        if (!toInsert.isEmpty()) {
            // 归属行 id 由调用方生成并与从业记录共享，必须显式插入；batchInsertSelective 会跳过 id
            actorTypeRefMapper.batchInsertSelectiveWithoutGeneratedKeys(toInsert);
        }
        if (!skipped.isEmpty()) {
            // 不抛异常：这些主体本来就已经是有效归属，插进去才是错的（会出现两条有效归属 / 重复从业记录）
            log.warn("批量建归属行时跳过 {} 个已有有效归属的主体（shId={}, typeId={}）：{}", skipped.size(), shId, typeId, limitForMessage(skipped));
        }
    }

    /**
     * 把 id 集合裁成适合放进报错/日志的一小段（最多 10 个），避免上千行导入时刷屏。
     */
    private String limitForMessage(Collection<Long> ids) {
        return ids.stream().limit(10).map(String::valueOf).collect(Collectors.joining(",")) + (ids.size() > 10 ? "…（共 " + ids.size() + " 个）" : "");
    }

    /**
     * 组装一条归属行。id 由调用方给（与从业记录共享同一个 id），所以这里不做任何 id 生成。
     */
    private XhyActorTypeRef buildRef(Long refId, Integer shId, Integer subjectType, Long subjectId, Long typeId, Date now) {
        XhyActorTypeRef ref = new XhyActorTypeRef();
        ref.setId(refId);
        ref.setShId(shId);
        ref.setSubjectType(subjectType);
        ref.setSubjectId(subjectId);
        ref.setTypeId(typeId);
        ref.setCreateTime(now);
        ref.setUpdateTime(now);
        ref.setDeleted(false);
        return ref;
    }
}
