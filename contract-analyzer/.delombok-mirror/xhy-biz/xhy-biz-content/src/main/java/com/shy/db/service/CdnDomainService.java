package com.shy.db.service;

import java.util.List;

/**
 * @author jwb
 * @date 2022/8/11 18:06
 */
public interface CdnDomainService {
    /**
     * 获取所有可用的加速域名
     *
     * @param cdnType 0网页小文件 1音视频点播 传null所有的加速域名
     * @return 所有可用的加速域名
     */
    List<String> getAvailableDomains(Integer cdnType);

    /**
     * 获取一个随机可用的加速域名
     *
     * @param cdnType 0网页小文件 1音视频点播 传null所有的加速域名
     * @return 随机一个可用的加速域名
     */
    String getRandomDomain(Integer cdnType);
}
