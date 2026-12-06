package com.shy.db.service;

import com.shy.db.entity.ZpAdSpace;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/17
 */
public interface AdSpaceService {

    List<ZpAdSpace> getList(Integer shId, Boolean online);

    void create(ZpAdSpace adSpace);

    void update(ZpAdSpace adSpace);

    void move(Integer id, Integer sortOrder, Integer shId);

    ZpAdSpace getDetail(Integer id);

    ZpAdSpace getDetail(Integer id, Integer shId);

    void batchInsert(List<ZpAdSpace> adSpaces);
}
