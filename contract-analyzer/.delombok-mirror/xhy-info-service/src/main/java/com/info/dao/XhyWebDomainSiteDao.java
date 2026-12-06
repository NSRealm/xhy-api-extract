package com.info.dao;

import com.info.entity.bo.XhyWebDomainSiteBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebDomainSite;

import java.util.List;

/**
 * @author
 * @since 2025-05-07
 */
public interface XhyWebDomainSiteDao extends XhyBaseDao<XhyWebDomainSite, XhyWebDomainSiteBo> {

    List<XhyWebDomainSiteBo> getSitesByShId(Integer shId);

    List<XhyWebDomainSiteBo> getSitesByShIds(List<Integer> shIds);

    XhyWebDomainSiteBo getByDomain(String domain);

    XhyPage<XhyWebDomainSiteBo> getChamberList4Seo(List<Integer> shIds, String domainName, Byte openHttps, Byte passedBd, Integer sslTime, Integer page, Integer size);

    XhyWebDomainSiteBo getMainSiteByShId(Integer shId);

    /**
     * 更新Web域名站点对象，支持title字段设置为null
     *
     * @param webDomainSiteBo Web域名站点对象
     * @return 是否更新成功
     */
    boolean updateWebDomainSite(XhyWebDomainSiteBo webDomainSiteBo);
}
