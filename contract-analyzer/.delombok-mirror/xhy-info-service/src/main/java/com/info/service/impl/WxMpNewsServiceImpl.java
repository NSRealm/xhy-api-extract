package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpUtil;
import com.shy.common.client.ChamberClient;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyWxMpNewsSyncDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.entity.common.XhyPage;
import com.info.service.WxMpNewsService;
import com.shy.common.bo.ChamberBo;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.dto.WxSendSubDto;
import com.shy.common.entity.WxMpMassNewsArticle;
import com.shy.common.util.WxMpUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpMassSendResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author jwb
 * @date 2022/1/13 10:07 上午
 */
@Service
public class WxMpNewsServiceImpl implements WxMpNewsService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxMpNewsServiceImpl.class);
    public static final String SUCCESS = "0";
    @Autowired
    private XhyWxMpNewsSyncDao wxMpNewsSyncDao;
    @Resource
    private XhyArticleDao articleDao;
    @Autowired
    private ChamberClient chamberClient;
    @Resource
    private WxMpUtils wxMpUtils;

    @Override
    public void sendWxMpNews(Integer shId, WxMpService mpService, List<WxArticleInfoDto> articleInfoList, String openId, Integer articleType, Integer preview, Boolean saveMt, String mpThumb, int syncId, String picCrop11, String picCrop2351) {
        //内嵌小程序码跳转地址
        String pagePath = "pages/news/article/article?id=";
        ChamberBo chamber = chamberClient.getById(shId);
        List<WxMpMassNewsArticle> articles = new ArrayList<>();
        //顺序问题
        List<Integer> articleIds = articleInfoList.stream().map(WxArticleInfoDto::getArticleId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, XhyArticleBo> newsEventsMap = articleDao.findByIds(articleIds).stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e));
        for (WxArticleInfoDto articleInfo : articleInfoList) {
            XhyArticleBo article = newsEventsMap.get(articleInfo.getArticleId());
            if (article == null) {
                continue;
            }
            WxMpMassNewsArticle massNewsArticle = new WxMpMassNewsArticle();
            massNewsArticle.setTitle(article.getTitle());
            massNewsArticle.setDigest(article.getForeword());
            String content = article.articleContent();
            String source = article.getSource();
            if (StringUtils.isNotBlank(source)) {
                // 追加source
                content = (content == null ? "" : content) + "<div style=\"margin: 10px 0;color: #8a8a8a;\">来源：" + source + "</div>";
            }
            massNewsArticle.setContent(content);
            massNewsArticle.setThumbUrl(article.getThumbImg());
            massNewsArticle.setShowCoverPic(false);
            String wxaCode = StringUtils.isNotBlank(article.getWxCode()) ? article.getWxCode() : chamber.getWxacode();
            massNewsArticle.setContentSourceUrl(articleInfo.getAnnexLink());
            massNewsArticle.setNeedOpenComment(articleInfo.getNeedOpenComment());
            massNewsArticle.setWxAcode(wxaCode);
            massNewsArticle.setPagePath(pagePath + "?id=" + article.getId());
            massNewsArticle.setPicCrop11(picCrop11);
            massNewsArticle.setPicCrop2351(picCrop2351);
            articles.add(massNewsArticle);
        }
        if (StringUtils.isNotBlank(mpThumb)) {
            articles.get(0).setThumbUrl(mpThumb);
        }
        //公众号群发消息发送结果更新
        XhyWxMpNewsSyncBo sync = new XhyWxMpNewsSyncBo();
        sync.setId(syncId);
        sync.setUpdateTime(new Date());
        WxMpMassSendResult result;
        try {
            if (preview == 1) {
                result = wxMpUtils.previewArticle(mpService, articles, openId, articleType, chamber.getAppid(), saveMt);
            } else {
                result = wxMpUtils.sendArticle(mpService, articles, articleType, chamber.getAppid(), saveMt);
            }
            //如果发送成功，将文章设置为已预览或已同步
            if (SUCCESS.equals(result.getErrorCode())) {
                List<XhyArticleBo> articleBoList = articleInfoList.stream().map(e -> {
                    XhyArticleBo events = new XhyArticleBo();
                    if (preview == 1) {
                        events.setHasPreview(1);
                    } else {
                        events.setHasSync(1);
                    }
                    events.setId(e.getArticleId());
                    return events;
                }).collect(Collectors.toList());
                articleDao.batchUpdate(articleBoList);
                sync.setResult(1);
                sync.setMsgId(result.getMsgId());
            } else {
                //发送失败
                sync.setResult(-1);
                sync.setMsgId(result.getMsgId());
                sync.setCause(result.getErrorMsg());
            }
        } catch (WxErrorException e) {
            log.error("", e);
            //发送失败
            sync.setResult(-1);
            sync.setCause(e.getError().getErrorMsg());
        } catch (ValidateException e) {
            log.error("", e);
            sync.setResult(-1);
            sync.setCause(e.getMessage());
        }
        long mpThumbCount = articles.stream().map(WxMpMassNewsArticle::getThumbUrl).filter(StringUtils::isNotBlank).count();
        if (mpThumbCount != articles.size()) {
            sync.setCause("每篇文章都需要设置标题配图，请完善后再试");
        }
        wxMpNewsSyncDao.updateById(sync);
    }

    @Override
    public List<XhyWxMpNewsSyncBo> getFixedMpNewsSyncRecords(Date now, DateTime endTime) {
        return wxMpNewsSyncDao.getFixedMpNewsSyncRecords(now, endTime);
    }

    @Override
    public XhyWxMpNewsSyncBo getSyncRecordById(Integer id) {
        return wxMpNewsSyncDao.findById(id);
    }

    @Override
    public void syncCancel(Integer shId, Integer syncId) {
        XhyWxMpNewsSyncBo sync = new XhyWxMpNewsSyncBo();
        sync.setId(syncId);
        sync.setResult(-3);
        sync.setUpdateTime(new Date());
        wxMpNewsSyncDao.updateById(sync);
    }

    @Override
    public int insertSyncRecord(WxSendSubDto wxSendSubDto) {
        XhyWxMpNewsSyncBo newsSync = new XhyWxMpNewsSyncBo();
        newsSync.create(wxSendSubDto);
        wxMpNewsSyncDao.save(newsSync);
        return newsSync.getId();
    }

    @Override
    public XhyPage<XhyWxMpNewsSyncBo> getMpNewsSyncRecords(Integer shId, Integer page, Integer size) {
        XhyPage<XhyWxMpNewsSyncBo> syncPage = wxMpNewsSyncDao.getMpNewsSyncRecords(shId, page, size);
        if (syncPage.getRecords().isEmpty()) {
            return null;
        }
        List<Integer> articleIds = syncPage.getRecords().stream().flatMap(e -> e.getArticleInfoList().stream().map(WxArticleInfoDto::getArticleId)).collect(Collectors.toList());
        List<XhyArticleBo> articleBoList = articleDao.findByIds(articleIds);
        Map<Integer, XhyArticleBo> articleMap = articleBoList.stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e));
        syncPage.getRecords().forEach(e -> {
            List<XhyArticleBo> articleList = e.getArticleInfoList().stream().map(a -> articleMap.get(a.getArticleId())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(articleList)) {
                e.setArticles(articleList);
            }
        });
        return syncPage;
    }
}
