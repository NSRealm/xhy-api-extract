package com.shy.db.service;

import com.shy.db.entity.TkUserWxacode;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/16
 */
public interface UserWxAcodeService {

    TkUserWxacode getByUserId(Integer shId, Long userId);

    int insert(TkUserWxacode wxacode);

    void updateWxacodeByUserId(Integer shId, Long userId, String res);

    String getUserWxacode(Integer shId, Long userId);
}
