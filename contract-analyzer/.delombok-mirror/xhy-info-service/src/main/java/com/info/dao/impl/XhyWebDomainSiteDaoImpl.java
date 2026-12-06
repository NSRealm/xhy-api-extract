package com.info.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.dao.XhyWebDomainSiteDao;
import com.info.entity.bo.XhyWebDomainSiteBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebDomainSite;
import com.info.mapper.XhyWebDomainSiteMapper;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Locale;


/**
 * @author
 * @since 2025-05-07
 */
@Service
public class XhyWebDomainSiteDaoImpl extends XhyBaseDaoImpl<XhyWebDomainSiteMapper, XhyWebDomainSite, XhyWebDomainSiteBo> implements XhyWebDomainSiteDao {

    @Resource
    private XhyWebDomainSiteMapper webDomainSiteMapper;

    @Override
    public List<XhyWebDomainSiteBo> getSitesByShId(Integer shId) {
        LambdaQueryWrapper<XhyWebDomainSite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebDomainSite::getShId, shId);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyWebDomainSiteBo> getSitesByShIds(List<Integer> shIds) {
        LambdaQueryWrapper<XhyWebDomainSite> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyWebDomainSite::getShId, shIds);
        wrapper.eq(XhyWebDomainSite::getDeleted, false);
        return this.selectList(wrapper);
    }

    @Override
    public XhyWebDomainSiteBo getByDomain(String domain) {
        String h = normalizeHost(domain);
        if (h.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<XhyWebDomainSite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebDomainSite::getDomain, h);
        wrapper.orderByAsc(XhyWebDomainSite::getId);
        wrapper.last("LIMIT 1");
        XhyWebDomainSite row = baseMapper.selectOne(wrapper);
        return entityTransPlus.trans(row, boClass);
    }

    private static String normalizeHost(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT);
        int slash = s.indexOf('/');
        if (slash >= 0) {
            s = s.substring(0, slash);
        }
        int colon = s.lastIndexOf(':');
        if (colon > 0) {
            String tail = s.substring(colon + 1);
            if (tail.matches("\\d{1,5}")) {
                s = s.substring(0, colon);
            }
        }
        return s;
    }

    @Override
    public XhyPage<XhyWebDomainSiteBo> getChamberList4Seo(List<Integer> shIds, String domainName, Byte openHttps, Byte passedBd, Integer sslTime, Integer page, Integer size) {
        String sslTimeStr = null;
        if (sslTime != null && sslTime > 0) {
            sslTimeStr = DateUtils.formatDate(DateUtils.addDay(new Date(), sslTime * 30), "yyyy-MM-dd");
        }
        LambdaQueryWrapper<XhyWebDomainSite> wrapper = new LambdaQueryWrapper<>();
        if (CollUtil.isNotEmpty(shIds)) {
            wrapper.in(XhyWebDomainSite::getShId, shIds);
        }
        if(CommonUtil.isNotBlank(domainName)){
            wrapper.like(XhyWebDomainSite::getDomain, domainName);
        }
        if(openHttps != null){
            wrapper.eq(XhyWebDomainSite::getOpenHttps, openHttps);
        }
        if(passedBd != null){
            wrapper.eq(XhyWebDomainSite::getPassedBd, passedBd);
        }
        if(sslTime != null){
            wrapper.ge(XhyWebDomainSite::getHttpsCrtExpireTime, sslTimeStr).eq(XhyWebDomainSite::getOpenHttps, 1);
            wrapper.orderByAsc(XhyWebDomainSite::getHttpsCrtExpireTime);
        }else{
            wrapper.orderByDesc(XhyWebDomainSite::getId);
        }
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public XhyWebDomainSiteBo getMainSiteByShId(Integer shId) {
        LambdaQueryWrapper<XhyWebDomainSite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebDomainSite::getShId, shId).eq(XhyWebDomainSite::getMainSite, 1);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public boolean updateWebDomainSite(XhyWebDomainSiteBo webDomainSiteBo) {
        if (webDomainSiteBo == null || webDomainSiteBo.getId() == null) {
            return false;
        }

        LambdaUpdateWrapper<XhyWebDomainSite> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhyWebDomainSite::getId, webDomainSiteBo.getId());

        // 设置需要更新的字段
        if (webDomainSiteBo.getShId() != null) {
            updateWrapper.set(XhyWebDomainSite::getShId, webDomainSiteBo.getShId());
        }
        if (webDomainSiteBo.getDomain() != null) {
            updateWrapper.set(XhyWebDomainSite::getDomain, webDomainSiteBo.getDomain());
        }
        if (webDomainSiteBo.getDomainExpired() != null) {
            updateWrapper.set(XhyWebDomainSite::getDomainExpired, webDomainSiteBo.getDomainExpired());
        }
        if (webDomainSiteBo.getDomainSource() != null) {
            updateWrapper.set(XhyWebDomainSite::getDomainSource, webDomainSiteBo.getDomainSource());
        }
        if (webDomainSiteBo.getEnglishSite() != null) {
            updateWrapper.set(XhyWebDomainSite::getEnglishSite, webDomainSiteBo.getEnglishSite());
        }
        if (webDomainSiteBo.getMainSite() != null) {
            updateWrapper.set(XhyWebDomainSite::getMainSite, webDomainSiteBo.getMainSite());
        }
        if (webDomainSiteBo.getLogo() != null) {
            updateWrapper.set(XhyWebDomainSite::getLogo, webDomainSiteBo.getLogo());
        }

        // 特殊处理title字段，支持设置为null
        updateWrapper.set(XhyWebDomainSite::getTitle, webDomainSiteBo.getTitle());

        if (webDomainSiteBo.getStyleType() != null) {
            updateWrapper.set(XhyWebDomainSite::getStyleType, webDomainSiteBo.getStyleType());
        }
        if (webDomainSiteBo.getAssistColor() != null) {
            updateWrapper.set(XhyWebDomainSite::getAssistColor, webDomainSiteBo.getAssistColor());
        }
        if (webDomainSiteBo.getKeyword() != null) {
            updateWrapper.set(XhyWebDomainSite::getKeyword, webDomainSiteBo.getKeyword());
        }
        if (webDomainSiteBo.getDescription() != null) {
            updateWrapper.set(XhyWebDomainSite::getDescription, webDomainSiteBo.getDescription());
        }
        if (webDomainSiteBo.getBdStatCode() != null) {
            updateWrapper.set(XhyWebDomainSite::getBdStatCode, webDomainSiteBo.getBdStatCode());
        }
        if (webDomainSiteBo.getBdCode() != null) {
            updateWrapper.set(XhyWebDomainSite::getBdCode, webDomainSiteBo.getBdCode());
        }
        if (webDomainSiteBo.getBingCode() != null) {
            updateWrapper.set(XhyWebDomainSite::getBingCode, webDomainSiteBo.getBingCode());
        }
        if (webDomainSiteBo.getNavBars() != null) {
            updateWrapper.set(XhyWebDomainSite::getNavBars, webDomainSiteBo.getNavBars());
        }
        if (webDomainSiteBo.getOpenHttps() != null) {
            updateWrapper.set(XhyWebDomainSite::getOpenHttps, webDomainSiteBo.getOpenHttps());
        }
        if (webDomainSiteBo.getOpenEnglish() != null) {
            updateWrapper.set(XhyWebDomainSite::getOpenEnglish, webDomainSiteBo.getOpenEnglish());
        }
        if (webDomainSiteBo.getPassedBd() != null) {
            updateWrapper.set(XhyWebDomainSite::getPassedBd, webDomainSiteBo.getPassedBd());
        }
        if (webDomainSiteBo.getHttpsCrtExpireTime() != null) {
            updateWrapper.set(XhyWebDomainSite::getHttpsCrtExpireTime, webDomainSiteBo.getHttpsCrtExpireTime());
        }

        // 设置更新时间
        updateWrapper.set(XhyWebDomainSite::getUpdateTime, new Date());

        return this.update(updateWrapper);
    }

}
