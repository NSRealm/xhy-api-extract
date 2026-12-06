package com.shy.db.service.impl;

import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.Md5Util;
import com.shy.db.dao.XhyCacheMapper;
import com.shy.db.entity.XhyCache;
import com.shy.db.service.CacheService;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/17
 */
@Service
public class CacheServiceImpl implements CacheService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyCacheMapper cacheMapper;

    @DataSource(DataSourceType.WRITE)
    @Override
    public void saveCache(XhyCache cache){
        try{
            XhyCache dbCache = searchCache(cache.getShId(), cache.getCacheKey());
            if(dbCache == null){
                cache.setCacheKeyMd5(null);
                cacheMapper.insertSelective(cache);
            }else{
                dbCache.setCacheKeyMd5(null);
                dbCache.setCacheValue(cache.getCacheValue());
                dbCache.setUpdateTime(new Date());
                cacheMapper.updateByPrimaryKeySelective(dbCache);
            }
        }catch (Exception e){
            logger.error(e.getMessage());
        }
    }

    @Override
    public XhyCache searchCache(Integer shId, String key){
        String keyMd5 = Md5Util.encoder32ByMd5(key);
        ZPExample example = new ZPExample(XhyCache.class);
        example.and().andEqualTo("shId", shId).andEqualTo("cacheKeyMd5", keyMd5).andEqualTo("deleted", false);
        return cacheMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void removeCache(Integer shId, String key) {
        String keyMd5 = Md5Util.encoder32ByMd5(key);
        ZPExample example = new ZPExample(XhyCache.class);
        example.and().andEqualTo("shId", shId).andEqualTo("cacheKeyMd5", keyMd5);
        cacheMapper.deleteByExample(example);
    }

}
