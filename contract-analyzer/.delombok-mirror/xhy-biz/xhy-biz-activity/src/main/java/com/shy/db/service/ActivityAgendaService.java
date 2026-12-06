package com.shy.db.service;

import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpActivityAgendaUser;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface ActivityAgendaService {

    Map<String, Object> getList(Integer shId, Integer activityId);

    List<TkActivityAgenda> getAgendaList(Integer shId, Integer activityId);

    Long add(TkActivityAgenda record);

    void update(TkActivityAgenda record);

    void updateAgendaTime(TkActivityAgenda record);

    int delete(Long id, Integer shId);

    TkActivityAgenda getDetail(Long id, Integer shId);

    int moveUp(Integer shId, Long id);

    int moveDown(Integer shId, Long id);

    Map<String, Object> updateAgendaSortByTime(Integer shId, Integer activityId, Integer direction);

    List<TkActivityAgenda> getNeedChosenAgenda(Integer activityId);

    /**
     * 按登录租户查询需选择的议程，避免仅凭活动主键读取其他协会数据。
     */
    List<TkActivityAgenda> getNeedChosenAgenda(Integer activityId, Integer shId);

    void addAgendaUser(XhySignUpUser activityUser);

    void addAgendaUsers(List<XhySignUpUser> activityUsers, XhySignUpInfo signUpInfo);

    List<Long> getActUserByAgendaId(Integer shId, Long agendaId, Integer activityId);

    List<ZpActivityAgendaUser> getAgendaUsersByAgendaId(Integer shId, Integer activityId, Long agendaId, List<Long> longs);

    void addAgendaUser(Long actUserId, Integer activityId, Integer shId, List<Long> agendaId);

    Map<Long, Long> getAgendaIdsByActUserId(Long actUserId, Integer activityId);

    Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds);

    void updateAgendaUser(ZpActivityAgendaUser agendaUser);

    void batchUpdateAgendaUser(List<ZpActivityAgendaUser> agendaUserList);

    void batchInsert(List<TkActivityAgenda> agendaList);
}
