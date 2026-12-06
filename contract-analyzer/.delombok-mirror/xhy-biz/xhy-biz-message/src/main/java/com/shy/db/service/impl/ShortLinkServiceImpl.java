package com.shy.db.service.impl;

import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.XhyShortLinkMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyShortLink;
import com.shy.db.service.ShortLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author lxl
 * @Description 短链api
 * @createTime 2024年05月22日 10:43:00
 */
@Service
public class ShortLinkServiceImpl implements ShortLinkService {

    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private XhyShortLinkMapper shortLinkMapper;

    @Override
    public XhyShortLink getById(String id) {
        return shortLinkMapper.selectByPrimaryKey(id);
    }

    @Override
    public String getDefaultLink(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        return wxQrCodeUtil.genUrl(chamber.getAppid(), chamber.getSecret(), "pages/mine/toolbar/message/mymessage", null);
    }

    @Override
    public String genShortLink(Integer shId, String pagePath, String query) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        return wxQrCodeUtil.genUrl(chamber.getAppid(), chamber.getSecret(), pagePath, query);
    }

    @Override
    public void genShortLink(String id, Integer shId, String pagePath, String query) {
        XhyShortLink shortLink = new XhyShortLink();
        shortLink.setId(id);
        shortLink.setShId(shId);
        shortLink.setPagePath(pagePath);
        shortLink.setQuery(query);
        shortLink.setCreateTime(new Date());
        shortLink.setUpdateTime(new Date());
        shortLinkMapper.insertSelective(shortLink);
    }
}
