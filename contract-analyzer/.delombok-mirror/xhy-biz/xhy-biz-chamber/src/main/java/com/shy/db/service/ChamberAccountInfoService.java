package com.shy.db.service;

import com.shy.db.entity.ZpChamberAccountInfo;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/11
 */
public interface ChamberAccountInfoService {

    ZpChamberAccountInfo getDetail(Integer shId, Integer type);

    void insert(ZpChamberAccountInfo accountInfo);

    void update(ZpChamberAccountInfo accountInfo);
}
