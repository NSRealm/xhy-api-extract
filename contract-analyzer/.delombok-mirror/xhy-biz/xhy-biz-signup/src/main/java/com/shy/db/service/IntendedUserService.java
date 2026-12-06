package com.shy.db.service;

import java.util.Map;

public interface IntendedUserService {
    void saveIntendedUser(Integer shId, Integer activityId, Long userId);

    Map<String, Object> pageSearch(int shId, Integer activityId, Integer page, Integer limit);
}
