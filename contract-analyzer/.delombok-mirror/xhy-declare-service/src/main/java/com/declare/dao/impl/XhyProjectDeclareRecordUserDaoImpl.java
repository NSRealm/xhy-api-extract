package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclareRecordUserDao;
import com.declare.entity.bo.XhyProjectDeclareRecordUserBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclareRecordCompany;
import com.declare.entity.po.XhyProjectDeclareRecordUser;
import com.declare.mapper.XhyProjectDeclareRecordUserMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author
 * @since 2024-02-22
 */
@Service
public class XhyProjectDeclareRecordUserDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclareRecordUserMapper, XhyProjectDeclareRecordUser, XhyProjectDeclareRecordUserBo> implements XhyProjectDeclareRecordUserDao {

    @Override
    public List<XhyProjectDeclareRecordUserBo> findByFormAnswer(Long recordId, int answerType) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordUser::getRecordId, recordId)
                .eq(XhyProjectDeclareRecordUser::getAnswerType, answerType);
        return this.selectList(wrapper);
    }

    @Override
    public Map<Long, List<XhyProjectDeclareRecordUserBo>> findByRecordIds(List<Long> recordIds, int answerType){
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclareRecordUser::getRecordId, recordIds)
                .eq(XhyProjectDeclareRecordUser::getAnswerType, answerType);
        List<XhyProjectDeclareRecordUserBo> recordUserBos = this.selectList(wrapper);
        return recordUserBos.stream().collect(Collectors.groupingBy(XhyProjectDeclareRecordUserBo::getRecordId));
    }

    @Override
    public void deleteRecordUsers(Integer shId, Long recordId) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordUser::getRecordId, recordId)
                .eq(XhyProjectDeclareRecordUser::getShId, shId);
        this.remove(wrapper);
    }

    @Override
    public Map<Long, String> getNameMapByRecordIds(Integer shId, List<Long> recordIds) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclareRecordUser::getRecordId, recordIds)
                .eq(XhyProjectDeclareRecordUser::getAnswerType, 1)
                .eq(XhyProjectDeclareRecordUser::getShId, shId);
        wrapper.orderByAsc(XhyProjectDeclareRecordUser::getSortOrder);
        return this.selectList(wrapper).stream().collect(Collectors.groupingBy(XhyProjectDeclareRecordUser::getRecordId,
                Collectors.mapping(XhyProjectDeclareRecordUser::getUsername, Collectors.joining(","))));
    }

    @Override
    public Map<Long, String> getFirstNameMapByRecordIds(Integer shId, List<Long> recordIds) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclareRecordUser::getRecordId, recordIds)
                .eq(XhyProjectDeclareRecordUser::getAnswerType, 1)
                .eq(XhyProjectDeclareRecordUser::getShId, shId);
        wrapper.groupBy(XhyProjectDeclareRecordUser::getRecordId);
        wrapper.orderByAsc(XhyProjectDeclareRecordUser::getSortOrder);
        return this.selectList(wrapper).stream().collect(Collectors.toMap(XhyProjectDeclareRecordUser::getRecordId, XhyProjectDeclareRecordUser::getUsername, (a,b)->a));
    }

    @Override
    public void updateUsername(Long recordId, Long answerId, String username) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordUser::getRecordId, recordId)
                .eq(XhyProjectDeclareRecordUser::getFormAnswerId, answerId);
        XhyProjectDeclareRecordUser recordUser = new XhyProjectDeclareRecordUser();
        recordUser.setUsername(username);
        update(recordUser, wrapper);
    }

    @Override
    public List<Long> findRecordIdsByUserKeyword(Integer shId, String keyword) {
        LambdaQueryWrapper<XhyProjectDeclareRecordUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecordUser::getShId, shId)
                .like(XhyProjectDeclareRecordUser::getUsername, keyword)
                .eq(XhyProjectDeclareRecordUser::getAnswerType, 1);
        wrapper.select(XhyProjectDeclareRecordUser::getRecordId);
        return this.selectList(wrapper).stream()
                .map(XhyProjectDeclareRecordUser::getRecordId)
                .distinct()
                .collect(Collectors.toList());
    }

}
