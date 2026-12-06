package com.shy.db.service;

import com.shy.db.entity.XhyCache;

public interface CacheService {
    void saveCache(XhyCache cache);

    XhyCache searchCache(Integer shId, String key);

    void removeCache(Integer shId, String key);
}
