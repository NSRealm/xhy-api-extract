package com.shy.db.service;

import com.shy.db.entity.ZpMemberUserRelation;
import com.shy.db.entity.ZpRelation;
import com.shy.db.vo.UserRelationVO;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/4/13
 * @desc
 */
public interface MemberRelationService {

    Map<String, Object> getRelationList(Integer shId, Integer page, Integer size);

    void insertRelation(ZpRelation relation);

    /**
     * 管理端编辑关系；请求体的 shId 已由 body advice 覆盖为登录租户。
     */
    void updateRelation(ZpRelation relation);

    Map<String, Object> getUserRelations(Integer shId, String keyword, Integer page, Integer size);

    /**
     * 管理端删除绑定关系时按当前登录租户校验归属。
     */
    void deleteUserRelation(Long id, Integer shId);

    List<UserRelationVO> getUserRelationsByUserId(Long userId, Integer shId);

    void createUserRelation(ZpMemberUserRelation relation);

}
