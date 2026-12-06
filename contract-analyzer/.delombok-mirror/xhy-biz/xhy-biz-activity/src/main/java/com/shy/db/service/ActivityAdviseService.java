package com.shy.db.service;

import com.shy.db.entity.ZpComment;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/17
 */
public interface ActivityAdviseService {

    void activityReplyForAdvise(ZpComment comment);

    void deleteAdvise(ZpComment comment);

    void initAdvise(Integer shId, Integer activityId, List<ZpComment> comments);
}
