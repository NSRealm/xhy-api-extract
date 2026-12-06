package com.shy.db.service;

import com.shy.db.entity.ZpPartyMember;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/22
 */
public interface PartyMemberService {

    List<ZpPartyMember> getList(Integer shId);

    void insert(ZpPartyMember partyMember);

    void update(ZpPartyMember member);

    void delete(Integer id, Integer shId);

    ZpPartyMember getDetail(Integer id);

    ZpPartyMember getDetail(Integer id, Integer shId);

    void move(Integer id, Integer sortOrder, Integer shId);

    void batchUpdate(List<ZpPartyMember> list);
}
