package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.AdminBo;
import com.shy.common.client.AdminClient;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.UserClient;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyWebDomainSiteDao;
import com.info.entity.bo.XhyWebDomainSiteBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebDomainSite;
import com.info.service.WbDomainSiteService;
import com.info.service.XhyWebSettingService;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BaiduUrlSubmit;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/24
 */
@Service
public class WbDomainSiteServiceImpl implements WbDomainSiteService {

    @Resource
    private XhyWebDomainSiteDao domainSiteDao;
    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private BaiduUrlSubmit baiduUrlSubmit;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private AdminClient adminClient;
    @Resource
    private XhyWebSettingService xhyWebSettingService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<XhyWebDomainSiteBo> getSitesByShId(Integer shId) {
        return domainSiteDao.getSitesByShId(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(XhyWebDomainSiteBo webSetting) {
        webSetting.setUpdateTime(new Date());
        if (webSetting.getId() == null) {
            webSetting.setCreateTime(new Date());
            domainSiteDao.save(webSetting);
        } else {
            domainSiteDao.updateWebDomainSite(webSetting);
        }
        redisUtil.del(Constants.WEB_DOMAIN_MAPPING_SETTING + webSetting.getDomain());
    }

    @Override
    public XhyWebDomainSiteBo getByDomain(String domain) {
        return domainSiteDao.getByDomain(domain);
    }

    @Override
    public XhyPage<XhyWebDomainSiteBo> getChamberList4Seo(Integer page, Integer size, String chamberName, String domainName,
                                                  Byte openHttps, Byte passedBd, Integer sslTime, Long loginUserId) {
        //获取当前用户
        AdminBo adminBo = adminClient.getByUserId(loginUserId);
        AssertUtils.error(adminBo==null, "当前用户不存在!");

        Long saleId = 0L;
        Long supportId = 0L;
        //判断当前用户是否为超管 超管拥有所有查询权限
        if(AdminTypeEnum.SUPER_ADMIN.getKey() == adminBo.getIsAdmin()){
            saleId = 9999L;
            supportId = 9999L;
        }else if(AdminTypeEnum.TECH_SUPPORT.getKey() == adminBo.getIsAdmin()){
            //判断当前用户是否为技术支持 技术支持仅允许查看自己的客户
            saleId = 9999L;
            supportId = loginUserId;
        }else if(AdminTypeEnum.SENIOR_ADMIN.getKey() == adminBo.getIsAdmin()){
            //判断当前用户是否为销售 销售仅允许查看自己的客户
            saleId = loginUserId;
            supportId = 9999L;
        }
        //获取关联的协会id
        List<Integer> shIds = chamberClient.getRelationShIds(chamberName, saleId, supportId);
        if (CommonUtil.isBlank(domainName)) {
            domainName = null;
        }
        XhyPage<XhyWebDomainSiteBo> rsPage = domainSiteDao.getChamberList4Seo(shIds, domainName, openHttps, passedBd, sslTime, page, size);
        if(CollUtil.isNotEmpty(rsPage.getRecords())){
            shIds = rsPage.getRecords().stream().map(XhyWebDomainSiteBo::getShId).collect(Collectors.toList());
            Map<Integer, ChamberBo> chamberMap = chamberClient.getChamberByIds(shIds);
            rsPage.getRecords().forEach(e -> {
                e.setChamberName(chamberMap.getOrDefault(e.getShId(), new ChamberBo()).getName());
                e.setLogo(chamberMap.getOrDefault(e.getShId(), new ChamberBo()).getLogo());
            });
        }
        return rsPage;
    }

    @Override
    public int updateOpenHttps(Integer siteId, Byte openHttps) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setOpenHttps(openHttps);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        return 1;
    }

    @Override
    public int updatePassedBd(Integer siteId, Byte passedBd) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setPassedBd(passedBd);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        return 1;
    }

    @Override
    public int updateBdCode(Integer siteId, String bdCode) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setBdCode(bdCode);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        return 1;
    }

    @Override
    public int updateBingCode(Integer siteId, String bingCode) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setBingCode(bingCode);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        // 官网 head 用的站点配置整体缓存了 30 分钟（ShIdDomainMappingResolver），改完必须失效，否则新 meta 迟迟不生效
        clearDomainSettingCache(siteId);
        return 1;
    }

    /**
     * 清除站点配置的域名缓存（只清 head 用的 SETTING 缓存，不动 shId 映射缓存）
     * @param siteId 站点id
     */
    private void clearDomainSettingCache(Integer siteId) {
        XhyWebDomainSiteBo site = domainSiteDao.findById(siteId);
        // 用库里保存的域名做 key，与解析器回写缓存时的域名口径一致
        if (site != null && CommonUtil.isNotBlank(site.getDomain())) {
            redisUtil.del(Constants.WEB_DOMAIN_MAPPING_SETTING + site.getDomain());
        }
    }

    @Override
    public String queryBdCode(Integer siteId) {
        XhyWebDomainSiteBo webSetting = domainSiteDao.findById(siteId);
        return webSetting.getBdCode();
    }

    @Override
    public int updateDomain(Integer siteId, String domain, String source) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setDomain(domain);
        webSetting.setDomainSource(source);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        return 1;
    }

    @Override
    public HashMap<Integer, XhyWebDomainSiteBo> getDomainMap() {
        List<XhyWebDomainSiteBo> webSettings = domainSiteDao.findAll();
        HashMap<Integer, XhyWebDomainSiteBo> result = new HashMap<>();
        for (XhyWebDomainSiteBo domainSite : webSettings) {
            result.putIfAbsent(domainSite.getShId(), domainSite);
        }
        return result;
    }

    @Override
    public int updateBdStatCode(Integer siteId, String bdStatCode) {
        XhyWebDomainSiteBo webSetting = new XhyWebDomainSiteBo();
        webSetting.setBdStatCode(bdStatCode);
        webSetting.setId(siteId);
        domainSiteDao.updateById(webSetting);
        return 1;
    }

    @Override
    public void updateMainSite(Integer shId, Integer id) {
        List<XhyWebDomainSiteBo> sites = domainSiteDao.getSitesByShId(shId);
        if (sites.isEmpty()) {
            return;
        }
        for (XhyWebDomainSiteBo eachSetting : sites) {
            eachSetting.setMainSite(id.equals(eachSetting.getId()));
        }
        domainSiteDao.batchUpdate(sites);
    }

    @Async
    @Override
    public void asyncPushUrlToBd(Integer siteId) {
        XhyWebDomainSite domainSite = domainSiteDao.findById(siteId);
        if (domainSite != null) {
            int offset = 0;
            int pageSize = 20;
            List<Integer> idList;
            String site = domainSite.getDomain();
            //非正常的域名不推送给百度
            if (CommonUtil.isBlank(site) || site.length() <= 4) {
                return;
            }
            boolean openHttps = (domainSite.getOpenHttps() != null && domainSite.getOpenHttps() == (byte) 1);
            do {
                idList = articleDao.getIdList(domainSite.getShId(), offset, pageSize);
                if (idList != null && !idList.isEmpty()) {
                    List<String> urlList = new ArrayList<>();
                    idList.forEach((id) -> urlList
                            .add((openHttps ? "https://" : "http://") + site + "/article/" + id + ".html"));
                    baiduUrlSubmit.post(domainSite.getDomain(), urlList);
                    offset += pageSize;
                }
            } while (idList != null && idList.size() >= pageSize);
        }
    }

    @Override
    public XhyWebDomainSiteBo getMainSiteByShId(Integer shId) {
        return domainSiteDao.getMainSiteByShId(shId);
    }

    @Override
    public void deleteSite(Integer siteId) {
        domainSiteDao.removeById(siteId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copySite(Integer shId, Integer copySiteId) {
        XhyWebDomainSite copySite = domainSiteDao.getById(copySiteId);
        Integer copySiteShId = copySite.getShId();
        copySite.setShId(shId);
        copySite.setMainSite(false);
        copySite.setId(null);
        copySite.setDomain("");
        copySite.setCreateTime(new Date());
        domainSiteDao.save(copySite);

        xhyWebSettingService.copySiteSetting(shId, copySite.getId(), copySiteId, copySiteShId);
    }

    /**
     * 根据shIds获取客户域名站点列表
     * @param shIds
     * @return
     */
    @Override
    public Map<Integer, List<XhyWebDomainSiteBo>> getSiteByShIds(List<Integer> shIds){
        List<XhyWebDomainSiteBo> webSiteBos = domainSiteDao.getSitesByShIds(shIds);
        return webSiteBos.stream().collect(Collectors.groupingBy(XhyWebDomainSiteBo::getShId));
    }

}
