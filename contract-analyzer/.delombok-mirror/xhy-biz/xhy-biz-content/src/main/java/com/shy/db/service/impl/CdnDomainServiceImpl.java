package com.shy.db.service.impl;

import com.shy.db.dao.ZpCdnDomainMapper;
import com.shy.db.entity.ZpCdnDomain;
import com.shy.db.service.CdnDomainService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * @author jwb
 * @date 2022/8/11 18:08
 */
@Service
public class CdnDomainServiceImpl implements CdnDomainService {

    @Autowired
    private ZpCdnDomainMapper cdnDomainMapper;

    private static final Map<Integer, DomainData> DOMAIN_DATA_MAP = new HashMap<>(4);

    /**
     * CDN加速域名集合缓存时间(单位：毫秒)
     */
    private static final Long DOMAIN_CACHE_TIME = 1800_000L;

    private final Random random = new Random();

    /**
     * 获取所有可用的加速域名
     *
     * @param cdnType 类型 0网页小文件 1音视频点播 传null所有的加速域名
     * @return 所有可用的加速域名
     */
    @Override
    public List<String> getAvailableDomains(Integer cdnType) {
        DomainData domainData = DOMAIN_DATA_MAP.get(cdnType);
        //缓存一段时间,放Redis缓存亦可,放内存中最佳
        if (domainData == null || System.currentTimeMillis() - domainData.getLastTime() >= DOMAIN_CACHE_TIME) {
            ZPExample example = new ZPExample(ZpCdnDomain.class);
            Example.Criteria criteria = example.or().andEqualTo("available", true);
            if (cdnType != null) {
                criteria.andEqualTo("cdnType", cdnType);
            }
            example.selectProperties("domain");
            List<ZpCdnDomain> domainList = cdnDomainMapper.selectByExample(example);
            if (domainList.size() > 0) {
                List<String> domainStrList = domainList.stream().map(ZpCdnDomain::getDomain).collect(Collectors.toList());
                DOMAIN_DATA_MAP.put(cdnType, new DomainData(System.currentTimeMillis(), domainStrList));
                return domainStrList;
            }
        } else {
            return domainData.getDomainList();
        }
        return null;
    }

    /**
     * 获取一个随机可用的加速域名
     *
     * @param cdnType 类型 0网页小文件 1音视频点播 传null所有的加速域名
     * @return 随机一个可用的加速域名
     */
    @Override
    public String getRandomDomain(Integer cdnType) {
        DomainData domainData = DOMAIN_DATA_MAP.get(cdnType);
        List<String> domainList;
        //缓存一段时间,放Redis缓存亦可,放内存中最佳
        if (domainData == null || System.currentTimeMillis() - domainData.getLastTime() >= DOMAIN_CACHE_TIME) {
            domainList = getAvailableDomains(cdnType);
            DOMAIN_DATA_MAP.put(cdnType, new DomainData(System.currentTimeMillis(), domainList));
        } else {
            domainList = domainData.getDomainList();
        }

        if (domainList.size() >= 2) {
            //获取一个随机加速域名
            return domainList.get(random.nextInt(domainList.size()));
        } else if (domainList.size() == 1) {
            return domainList.get(0);
        }
        return null;
    }

    static class DomainData {
        private long lastTime;
        private List<String> domainList;

        public DomainData() {
        }

        public DomainData(long lastTime, List<String> domainList) {
            this.lastTime = lastTime;
            this.domainList = domainList;
        }

        public long getLastTime() {
            return lastTime;
        }

        public void setLastTime(long lastTime) {
            this.lastTime = lastTime;
        }

        public List<String> getDomainList() {
            return domainList;
        }

        public void setDomainList(List<String> domainList) {
            this.domainList = domainList;
        }
    }
}
