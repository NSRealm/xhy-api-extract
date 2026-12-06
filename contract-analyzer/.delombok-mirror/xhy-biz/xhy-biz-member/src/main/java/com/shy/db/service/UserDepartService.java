package com.shy.db.service;

import com.shy.db.entity.TkUserDepart;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/12
 */
public interface UserDepartService {

    void insert(TkUserDepart departUser);

    Map<String, Object> getList(int shId, String keyword, int page, int rows, Integer branchId);

    TkUserDepart getDetailById(Integer shId, Integer id);

    TkUserDepart getDetailByMemberId(Integer shId, Long userId);

    int delete(Integer shId, Integer id);

    int update(TkUserDepart departUser);

    /**
     * 管理端编辑退会记录：按登录租户校验归属后再更新。
     */
    int update(TkUserDepart departUser, Integer shId);

    /**
     * 批量插入
     * @param departUserList
     * @return
     */
    int batchInsert(List<TkUserDepart> departUserList);
}
