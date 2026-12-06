package com.info.service;

import com.info.entity.bo.XhyWebDomainSiteBo;
import com.info.entity.common.XhyPage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/24
 */
public interface WbDomainSiteService {

    List<XhyWebDomainSiteBo> getSitesByShId(Integer shId);

    void saveOrUpdate(XhyWebDomainSiteBo webSetting);

    XhyWebDomainSiteBo getByDomain(String domain);

    XhyPage<XhyWebDomainSiteBo> getChamberList4Seo(Integer page, Integer limit, String chamberName, String domainName,
                                             Byte openHttps, Byte passedBd, Integer sslTime, Long loginUserId);

    int updateOpenHttps(Integer siteId, Byte openHttps);

    int updatePassedBd(Integer siteId, Byte passedBd);

    int updateBdCode(Integer siteId, String bdCode);

    /**
     * 更新站点 Bing 标签码（官网 head 的 msvalidate.01 取值）
     * @param siteId 站点id
     * @param bingCode Bing 验证 content 值，传空串表示清除
     * @return 1
     */
    int updateBingCode(Integer siteId, String bingCode);

    String queryBdCode(Integer siteId);

    int updateDomain(Integer siteId, String domain, String source);

    HashMap<Integer, XhyWebDomainSiteBo> getDomainMap();

    int updateBdStatCode(Integer siteId, String bdStatCode);

    void updateMainSite(Integer shId, Integer id);

    void asyncPushUrlToBd(Integer siteId);

    XhyWebDomainSiteBo getMainSiteByShId(Integer shId);

    void deleteSite(Integer siteId);

    void copySite(Integer shId, Integer copySiteId);

    /**
     * 根据shIds获取客户域名站点列表
     * @param shIds
     * @return
     */
    Map<Integer, List<XhyWebDomainSiteBo>> getSiteByShIds(List<Integer> shIds);
}
