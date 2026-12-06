package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkActivityAgendaMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.ZpActivityAgendaUserMapper;
import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpActivityAgendaUser;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.db.service.ActivityAgendaService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class ActivityAgendaServiceImpl implements ActivityAgendaService {

    @Autowired
    private TkActivityAgendaMapper activityAgendaMapper;
    @Autowired
    private XhyActivityMapper activityMapper;
    @Autowired
    private ZpActivityAgendaUserMapper activityAgendaUserMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;

    @Override
    public Map<String, Object> getList(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(TkActivityAgenda.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");

        List<TkActivityAgenda> list = activityAgendaMapper.selectByExample(example);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", list.size());

        return map;
    }

    @Override
    public List<TkActivityAgenda> getAgendaList(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(TkActivityAgenda.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        return activityAgendaMapper.selectByExample(example);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long add(TkActivityAgenda record) {
        requireActivity(record.getActivityId(), record.getShId());
        record.setId(SequenceUtils.getLongSequence());
        activityAgendaMapper.updateSort(record.getShId(), record.getActivityId(), record.getSortOrder(), 1);

        activityAgendaMapper.insertSelective(record);
        return record.getId();
    }

    @Override
    public void update(TkActivityAgenda record) {
        // 管理端编辑时先按登录租户校验议程归属，避免仅凭主键修改其他协会的议程。
        if (record.getShId() != null) {
            TkActivityAgenda oldRecord = getDetail(record.getId(), record.getShId());
            if (oldRecord == null || Integer.valueOf(1).equals(oldRecord.getDeleted())) {
                throw new ValidateException("议程不存在！");
            }
        }
        requireActivity(record.getActivityId(), record.getShId());
        record.setSortOrder(null);
        activityAgendaMapper.updateByPrimaryKeySelective(record);
    }

    /**
     * 更新时间为空
     */
    @Override
    public void updateAgendaTime(TkActivityAgenda record) {
        activityAgendaMapper.updateAgendaTime(record.getId(), record.getStartTime(), record.getEndTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int delete(Long id, Integer shId) {
        TkActivityAgenda record = getDetail(id, shId);
        if (record == null || Integer.valueOf(1).equals(record.getDeleted())) {
            throw new ValidateException("删除失败，数据不存在！");
        }
        Integer sort = record.getSortOrder();
        int result = activityAgendaMapper.logicDeleteById(id);
        if (result < 1) {
            throw new ValidateException("删除失败，数据不存在！");
        }

        Integer sortShId = shId != null ? shId : record.getShId();
        if (sortShId != null) {
            activityAgendaMapper.updateSort(sortShId, record.getActivityId(), sort, -1);
        }
        return result;
    }

    @Override
    public TkActivityAgenda getDetail(Long id, Integer shId) {
        if (shId == null) {
            return activityAgendaMapper.selectByPrimaryKey(id);
        }
        return activityAgendaMapper.selectByPrimaryKeyWithTenant(id, shId);
    }

    /**
     * 校验议程所属活动与登录租户一致，防止通过请求体传入其他协会的活动主键。
     */
    private void requireActivity(Integer activityId, Integer shId) {
        if (activityId != null && shId != null) {
            XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
            if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
                throw new ValidateException("活动不存在！");
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int moveUp(Integer shId, Long id) {
        TkActivityAgenda record = getDetail(id, shId);
        if (null == record || Integer.valueOf(1).equals(record.getDeleted())) {
            throw new ValidateException("移动失败，记录不存在！");
        }

        Integer effectiveShId = shId != null ? shId : record.getShId();
        TkActivityAgenda record2 = activityAgendaMapper.getUpDownLine(effectiveShId, record.getActivityId(), record.getSortOrder(), 1);
        return exchangeSort(record, record2);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int moveDown(Integer shId, Long id) {
        TkActivityAgenda record = getDetail(id, shId);
        if (null == record || Integer.valueOf(1).equals(record.getDeleted())) {
            throw new ValidateException("移动失败，记录不存在！");
        }

        Integer effectiveShId = shId != null ? shId : record.getShId();
        TkActivityAgenda record2 = activityAgendaMapper.getUpDownLine(effectiveShId, record.getActivityId(), record.getSortOrder(), -1);
        return exchangeSort(record, record2);
    }

    /**
     * 按日程时间重排序号：日期+时间正序/倒序，未填日期时间的日程固定排在最后。
     * 编辑态的日程逐行落库、update 又会忽略 sortOrder，因此只能由服务端一次重排。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Map<String, Object> updateAgendaSortByTime(Integer shId, Integer activityId, Integer direction) {
        if (shId == null || shId <= 0 || activityId == null || activityId <= 0) {
            throw new ValidateException("协会和活动不能为空！");
        }
        // 即使没有日程，也必须先验证活动归属和软删除状态，避免把越权请求当作空列表成功。
        ZPExample activityExample = new ZPExample(XhyActivity.class);
        activityExample.or().andEqualTo("id", activityId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (activityMapper.selectByExampleLimitOne(activityExample) == null) {
            throw new ValidateException("活动不存在或无权操作！");
        }
        Map<String, Object> result = new HashMap<>(4);
        result.put("total", 0);
        result.put("noTime", 0);

        // 按原序号、主键排序，作为「同一时间保持原先后」的稳定基准
        ZPExample example = new ZPExample(TkActivityAgenda.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order, id");
        List<TkActivityAgenda> list = activityAgendaMapper.selectByExample(example);
        result.put("total", list.size());
        List<TkActivityAgenda> timed = new ArrayList<>(list.size());
        List<TkActivityAgenda> noTimed = new ArrayList<>();
        for (TkActivityAgenda item : list) {
            if (item.getStartTime() == null) {
                noTimed.add(item);
            } else {
                timed.add(item);
            }
        }

        // 单条也要先统计缺失时间，再跳过无需执行的排序和写入。
        result.put("noTime", noTimed.size());
        if (list.size() < 2) {
            return result;
        }

        // 时间相同的条目保持原有先后（List.sort 稳定）；倒序用反向比较器，避免把同时间的条目也反转
        Comparator<TkActivityAgenda> timeComparator = Comparator.comparing(TkActivityAgenda::getStartTime);
        timed.sort(Objects.equals(direction, 2) ? timeComparator.reversed() : timeComparator);

        List<TkActivityAgenda> ordered = new ArrayList<>(list.size());
        ordered.addAll(timed);
        ordered.addAll(noTimed);

        // 只回写序号变化的行；实体只带 id + sortOrder，避免把其它列按旧值覆盖一遍
        List<TkActivityAgenda> changed = new ArrayList<>();
        for (int i = 0; i < ordered.size(); i++) {
            int newSortOrder = i + 1;
            if (!Objects.equals(ordered.get(i).getSortOrder(), newSortOrder)) {
                TkActivityAgenda update = new TkActivityAgenda();
                update.setId(ordered.get(i).getId());
                update.setSortOrder(newSortOrder);
                changed.add(update);
            }
        }
        if (!changed.isEmpty()) {
            activityAgendaMapper.batchUpdateSelective(changed);
        }

        return result;
    }

    @Override
    public List<TkActivityAgenda> getNeedChosenAgenda(Integer activityId) {
        return getNeedChosenAgenda(activityId, null);
    }

    @Override
    public List<TkActivityAgenda> getNeedChosenAgenda(Integer activityId, Integer shId) {
        ZPExample example = new ZPExample(TkActivityAgenda.class);
        example.or().andEqualTo("activityId", activityId).andEqualTo("deleted", 0)
                .andEqualTo("needChosen", true);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        example.setOrderByClause("sort_order");

        return activityAgendaMapper.selectByExample(example);
    }

    @Override
    public void addAgendaUser(XhySignUpUser signUpUser) {
        if (signUpUser.getAgendaIds() == null || signUpUser.getAgendaIds().isEmpty()) {
            return;
        }
        Date now = new Date();
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        List<ZpActivityAgendaUser> agendaUsers = genAgendaUsers(signUpInfo, now, signUpUser);
        activityAgendaUserMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaUsers);
    }

    @Override
    public void addAgendaUsers(List<XhySignUpUser> activityUsers, XhySignUpInfo signUpInfo) {
        Date now = new Date();
        List<ZpActivityAgendaUser> list = new ArrayList<>();
        for (XhySignUpUser signUpUser : activityUsers) {
            List<Long> agendaIds = signUpUser.getAgendaIds();
            if (agendaIds == null || agendaIds.isEmpty()) {
                continue;
            }
            List<ZpActivityAgendaUser> agendaUsers = genAgendaUsers(signUpInfo, now, signUpUser);
            list.addAll(agendaUsers);
        }
        if (list.size() > 0) {
            activityAgendaUserMapper.batchInsertSelectiveWithoutGeneratedKeys(list);
        }
    }

    private List<ZpActivityAgendaUser> genAgendaUsers(XhySignUpInfo signUpInfo, Date now, XhySignUpUser signUpUser) {
        return signUpUser.getAgendaIds().stream().map(e -> {
            ZpActivityAgendaUser agendaUser = new ZpActivityAgendaUser();
            agendaUser.setId(SequenceUtils.getLongSequence());
            agendaUser.setShId(signUpUser.getShId());
            agendaUser.setActivityId(signUpInfo.getSubjectId().intValue());
            agendaUser.setActUserId(signUpUser.getId());
            agendaUser.setAgendaId(e);
            agendaUser.setCreateTime(now);
            agendaUser.setUpdateTime(now);
            return agendaUser;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Long> getActUserByAgendaId(Integer shId, Long agendaId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
                .andEqualTo("agendaId", agendaId).andEqualTo("deleted", 0);
        return activityAgendaUserMapper.selectByExample(example).stream().map(ZpActivityAgendaUser::getActUserId).collect(Collectors.toList());
    }

    @Override
    public List<ZpActivityAgendaUser> getAgendaUsersByAgendaId(Integer shId, Integer activityId, Long agendaId, List<Long> actUserIds) {
        if (actUserIds == null || actUserIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("activityId", activityId)
                .andEqualTo("agendaId", agendaId)
                .andIn("actUserId", actUserIds)
                .andEqualTo("deleted", 0);
        return activityAgendaUserMapper.selectByExample(example);
    }

    @Override
    public void addAgendaUser(Long actUserId, Integer activityId, Integer shId, List<Long> agendaId) {
        Map<Long, Long> existAgendaIds = getAgendaIdsByActUserId(actUserId, activityId);

        List<ZpActivityAgendaUser> userList = agendaId.stream().map(e -> {
            ZpActivityAgendaUser agendaUser = new ZpActivityAgendaUser();
            agendaUser.setId(SequenceUtils.getLongSequence());
            agendaUser.setShId(shId);
            agendaUser.setActivityId(activityId);
            agendaUser.setActUserId(actUserId);
            agendaUser.setAgendaId(e);
            agendaUser.setCreateTime(new Date());
            agendaUser.setUpdateTime(new Date());
            return agendaUser;
        }).collect(Collectors.toList());
        //移除已经存在的
        userList.removeIf(e -> existAgendaIds.containsKey(e.getAgendaId()));
        if (!userList.isEmpty()) {
            activityAgendaUserMapper.batchInsertSelectiveWithoutGeneratedKeys(userList);
        }

        //找到需要删除的数据
        List<Long> deleteIds = existAgendaIds.entrySet().stream().filter(e -> !agendaId.contains(e.getKey()))
                .map(Map.Entry::getValue).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteAgendaUserByIds(deleteIds);
        }
    }

    private void deleteAgendaUserByIds(List<Long> deleteIds) {
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andIn("id", deleteIds);
        ZpActivityAgendaUser record = new ZpActivityAgendaUser();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        activityAgendaUserMapper.updateByExampleSelective(record, example);
    }

    @Override
    public Map<Long, Long> getAgendaIdsByActUserId(Long actUserId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andEqualTo("activityId", activityId).andEqualTo("actUserId", actUserId)
                .andEqualTo("deleted", 0);
        return activityAgendaUserMapper.selectByExample(example).stream().collect(Collectors
                .toMap(ZpActivityAgendaUser::getAgendaId, ZpActivityAgendaUser::getId));
    }

    @Override
    public Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds) {
        ZPExample example = new ZPExample(ZpActivityAgendaUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
                .andIn("actUserId", actUserIds).andEqualTo("deleted", 0);
        return activityAgendaUserMapper.selectByExample(example).stream()
                .collect(Collectors.groupingBy(ZpActivityAgendaUser::getActUserId, Collectors
                        .mapping(ZpActivityAgendaUser::getAgendaId, Collectors.toList())));
    }

    @Override
    public void updateAgendaUser(ZpActivityAgendaUser agendaUser) {
        // 管理端更新赛事成绩时，成绩记录和关联议程都必须属于当前登录租户。
        if (agendaUser.getShId() != null) {
            if (agendaUser.getId() == null) {
                throw new ValidateException("赛事成绩记录不存在！");
            }
            ZpActivityAgendaUser oldRecord = activityAgendaUserMapper.selectByPrimaryKeyWithTenant(agendaUser.getId(), agendaUser.getShId());
            if (oldRecord == null || Boolean.TRUE.equals(oldRecord.getDeleted())) {
                throw new ValidateException("赛事成绩记录不存在！");
            }
            if (agendaUser.getActivityId() != null) {
                XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(agendaUser.getActivityId(), agendaUser.getShId());
                if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
                    throw new ValidateException("活动不存在！");
                }
            }
            if (agendaUser.getAgendaId() != null) {
                TkActivityAgenda agenda = getDetail(agendaUser.getAgendaId(), agendaUser.getShId());
                if (agenda == null || Integer.valueOf(1).equals(agenda.getDeleted())) {
                    throw new ValidateException("议程不存在！");
                }
                // 成绩所属活动必须与议程一致，避免把成绩挂到其他活动或其他租户的活动下。
                if (agendaUser.getActivityId() != null && !Objects.equals(agenda.getActivityId(), agendaUser.getActivityId())) {
                    throw new ValidateException("议程不存在！");
                }
            }
        }
        agendaUser.setUpdateTime(new Date());
        activityAgendaUserMapper.updateByPrimaryKeySelective(agendaUser);
    }

    @Override
    public void batchUpdateAgendaUser(List<ZpActivityAgendaUser> agendaUserList) {
        agendaUserList.forEach(e -> e.setUpdateTime(new Date()));
        activityAgendaUserMapper.batchUpdateSelective(agendaUserList);
    }

    @Override
    public void batchInsert(List<TkActivityAgenda> agendaList) {
        activityAgendaMapper.batchInsertSelectiveWithoutGeneratedKeys(agendaList);
    }

    @EventListener(MemberCertCreateEvent.class)
    public void updateCertAward(MemberCertCreateEvent event) {
        Long agendaUserId = event.getAgendaUserId();
        if (agendaUserId == null) {
            return;
        }
        ZpActivityAgendaUser agendaUser = new ZpActivityAgendaUser();
        agendaUser.setId(agendaUserId);
        agendaUser.setMcId(event.getMemberCertId());
        agendaUser.setUpdateTime(new Date());
        activityAgendaUserMapper.updateByPrimaryKeySelective(agendaUser);
    }

    public int exchangeSort(TkActivityAgenda record, TkActivityAgenda record2) {
        if (null == record2) {
            throw new ValidateException("移动失败，相邻记录不存在！");
        }

        int temp = record.getSortOrder();
        record.setSortOrder(record2.getSortOrder());
        activityAgendaMapper.updateByPrimaryKeySelective(record);
        record2.setSortOrder(temp);
        return activityAgendaMapper.updateByPrimaryKeySelective(record2);
    }
}
