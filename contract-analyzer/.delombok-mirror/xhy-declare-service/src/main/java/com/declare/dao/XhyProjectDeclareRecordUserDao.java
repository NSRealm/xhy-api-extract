package com.declare.dao;

import com.declare.entity.po.XhyProjectDeclareRecordUser;
import com.declare.entity.bo.XhyProjectDeclareRecordUserBo;
import com.declare.entity.common.XhyBaseDao;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author
 * @since 2024-02-22
 */
public interface XhyProjectDeclareRecordUserDao extends XhyBaseDao<XhyProjectDeclareRecordUser, XhyProjectDeclareRecordUserBo> {

    List<XhyProjectDeclareRecordUserBo> findByFormAnswer(Long recordId, int answerType);

    Map<Long, List<XhyProjectDeclareRecordUserBo>> findByRecordIds(List<Long> recordIds, int answerType);

    void deleteRecordUsers(Integer shId, Long recordId);

    Map<Long, String> getNameMapByRecordIds(Integer shId, List<Long> recordIds);

    Map<Long, String> getFirstNameMapByRecordIds(Integer shId, List<Long> recordIds);

    void updateUsername(Long recordId, Long answerId, String username);

    /**
     * 根据人员姓名关键字搜索关联的申报记录ID
     */
    List<Long> findRecordIdsByUserKeyword(@Param("shId") Integer shId, @Param("keyword") String keyword);
}
