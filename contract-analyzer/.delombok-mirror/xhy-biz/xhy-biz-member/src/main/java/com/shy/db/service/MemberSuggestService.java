package com.shy.db.service;

import com.shy.db.entity.ZpMemberSuggest;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/29
 */
public interface MemberSuggestService {

    void commit(ZpMemberSuggest suggest);

    Map<String, Object> getList(Integer shId, Integer page, Integer size);
}
