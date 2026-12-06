package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.shy.common.client.ChamberClient;
import com.info.dao.XhyWxMpMaterialDao;
import com.info.dao.XhyWxMpMenuDao;
import com.info.dao.XhyWxMpNewsSyncDao;
import com.info.entity.bo.XhyWxMpMaterialBo;
import com.info.entity.bo.XhyWxMpMenuBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpMenu;
import com.info.service.WxMaterialService;
import com.info.service.WxMpNewsService;
import com.shy.common.wechat.XhyWxOpenService;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.entity.WxMpMaterialNews;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.mp.api.*;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftArticles;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftInfo;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftItem;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftList;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishInfo;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishItem;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishList;
import me.chanjar.weixin.mp.bean.material.*;
import me.chanjar.weixin.mp.bean.menu.WxMpSelfMenuInfo;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.open.api.WxOpenMpService;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static java.util.regex.Pattern.compile;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
@Service
public class WxMaterialServiceImpl implements WxMaterialService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxMaterialServiceImpl.class);
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private XhyWxMpMaterialDao wxMpMaterialDao;
    @Resource
    private XhyWxMpMenuDao wxMpMenuDao;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private XhyWxMpNewsSyncDao wxMpNewsSyncDao;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private XhyWxOpenService xhyWxOpenService;
    @Resource
    private WxMpNewsService wxMpNewsService;

    @Override
    @Async("heavyTaskExecutor")
    @DataSource(DataSourceType.WRITE)
    public void syncMaterials(String appId, Integer shId) {
        WxMpService mpService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        WxMpMaterialCountResult countResult;
        try {
            WxMpDraftService draftService = mpService.getDraftService();
            Map<String, String> mediaIds = getExistMediaIdByAppId(appId);
            WxMpMaterialService materialService = mpService.getMaterialService();
            countResult = materialService.materialCount();
            Long countDraft = draftService.countDraft();
            int newsCount = countResult.getNewsCount();
            int imageCount = countResult.getImageCount();
            int videoCount = countResult.getVideoCount();
            int voiceCount = countResult.getVoiceCount();
            logger.info("========公众号：{}， 图文总数：{}============", appId, newsCount);
            logger.info("========公众号：{}， 图片总数：{}============", appId, imageCount);
            logger.info("========公众号：{}， 视频总数：{}============", appId, videoCount);
            logger.info("========公众号：{}， 音频总数：{}============", appId, voiceCount);
            logger.info("========公众号：{}， 草稿箱总数：{}============", appId, countDraft);
            Map<String, String> img;
            try {
                img = addImg(materialService, appId, imageCount, mediaIds, shId);
                logger.info("===============img--size:{}", img.size());
                mediaIds.putAll(img);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                    mpService.clearQuota(appId);
                }
            }
            try {
                addNews(mpService, appId, newsCount, mediaIds, shId);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                    mpService.clearQuota(appId);
                }
            }
            try {
            } catch (
            //考虑到服务器配置，暂时不搬运视频素材
//                addVideo(materialService, appId, videoCount, mediaIds, shId);
            Exception e) {
                logger.error(e.getMessage(), e);
                if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                    mpService.clearQuota(appId);
                }
            }
            try {
                addVoice(materialService, appId, voiceCount, mediaIds, shId);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                    mpService.clearQuota(appId);
                }
            }
            try {
                addDraft(draftService, appId, countDraft, mediaIds, materialService, shId);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                    mpService.clearQuota(appId);
                }
            }
        } catch (WxErrorException e) {
            logger.error(e.getMessage(), e);
        } finally {
            redisUtil.del(Constants.MATERIAL_SYNC + appId);
        }
    }

    private void addDraft(WxMpDraftService draftService, String appId, Long countDraft, Map<String, String> mediaIds, WxMpMaterialService materialService, Integer shId) throws WxErrorException {
        List<XhyWxMpMaterialBo> materials = new ArrayList<>();
        int offset = 0;
        Date now = new Date();
        while (offset < countDraft) {
            WxMpDraftList wxMpDraftList = draftService.listDraft(offset, 20);
            for (WxMpDraftItem draftItem : wxMpDraftList.getItems()) {
                String mediaId = draftItem.getMediaId();
                if (mediaIds.containsKey(mediaId)) {
                    continue;
                }
                WxMpDraftInfo draftInfo = draftItem.getContent();
                List<WxMpDraftArticles> newsItem = draftInfo.getNewsItem();
                for (WxMpDraftArticles news : newsItem) {
                    XhyWxMpMaterialBo mpMaterial = new XhyWxMpMaterialBo();
                    mpMaterial.setAppId(appId);
                    mpMaterial.setCreateTime(now);
                    mpMaterial.setUpdateTime(now);
                    mpMaterial.setId(SequenceUtils.getLongSequence());
                    mpMaterial.setMediaId(mediaId);
                    mpMaterial.setTitle(news.getTitle());
                    String thumbMediaId = news.getThumbMediaId();
                    logger.info("title:{}, thumb_media_id:{}", mpMaterial.getTitle(), thumbMediaId);
                    if (StringUtils.isNotBlank(thumbMediaId) && mediaIds.get(thumbMediaId) == null) {
                        InputStream inputStream = materialService.materialImageOrVoiceDownload(thumbMediaId);
                        try {
                            String url = cosClientUtils.uploadFile(IOUtils.toByteArray(inputStream), shId, CosFilePathEnum.MP_MATERIAL, FileSuffixEnum.JPG);
                            mpMaterial.setThumbUrl(url);
                        } catch (IOException e) {
                            logger.error("图文配图未找到-----thumb_media_id:{}", thumbMediaId);
                        }
                    } else {
                        mpMaterial.setThumbUrl(mediaIds.get(thumbMediaId));
                    }
                    mpMaterial.setType(4);
                    if (news.getContentSourceUrl() != null && news.getContentSourceUrl().contains("mp.weixin.qq.com")) {
                        mpMaterial.setUrl(news.getContentSourceUrl());
                    }
                    materials.add(mpMaterial);
                }
            }
            offset += 20;
        }
        if (!materials.isEmpty()) {
            wxMpMaterialDao.batchInsert(materials);
        }
    }

    private void addVoice(WxMpMaterialService materialService, String appId, int voiceCount, Map<String, String> mediaIds, Integer shId) throws WxErrorException {
        long offset = wxMpMaterialDao.getExistMediaByAppIdAndType(appId, 3, voiceCount);
        List<XhyWxMpMaterialBo> materials = new ArrayList<>();
        while (offset < voiceCount) {
            WxMpMaterialFileBatchGetResult batchGetResult = materialService.materialFileBatchGet(WxConsts.MaterialType.VOICE, (int) offset, 20);
            List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = batchGetResult.getItems();
            for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                if (mediaIds.containsKey(item.getMediaId())) {
                    continue;
                }
                InputStream inputStream = materialService.materialImageOrVoiceDownload(item.getMediaId());
                try {
                    byte[] bytes = IOUtils.toByteArray(inputStream);
                    XhyWxMpMaterialBo mpMaterial = new XhyWxMpMaterialBo();
                    String url = cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.MP_MATERIAL, FileSuffixEnum.MP3);
                    mpMaterial.setUrl(url);
                    mpMaterial.setMediaId(item.getMediaId());
                    mpMaterial.setType(3);
                    mpMaterial.setTitle(item.getName());
                    mpMaterial.setAppId(appId);
                    mpMaterial.setCreateTime(item.getUpdateTime());
                    mpMaterial.setUpdateTime(item.getUpdateTime());
                    mpMaterial.setId(SequenceUtils.getLongSequence());
                    materials.add(mpMaterial);
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            offset += 20;
        }
        if (!materials.isEmpty()) {
            wxMpMaterialDao.batchInsert(materials);
        }
    }

    private void addVideo(WxMpMaterialService materialService, String appId, int videoCount, Map<String, String> mediaIds, Integer shId) throws WxErrorException {
        long offset = wxMpMaterialDao.getExistMediaByAppIdAndType(appId, 2, videoCount);
        List<XhyWxMpMaterialBo> materials = new ArrayList<>();
        while (offset < videoCount) {
            WxMpMaterialFileBatchGetResult batchGetResult = materialService.materialFileBatchGet(WxConsts.MaterialType.VIDEO, (int) offset, 20);
            List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = batchGetResult.getItems();
            for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                if (mediaIds.containsKey(item.getMediaId())) {
                    continue;
                }
                WxMpMaterialVideoInfoResult videoInfo = materialService.materialVideoInfo(item.getMediaId());
                XhyWxMpMaterialBo mpMaterial = new XhyWxMpMaterialBo();
                String downUrl = videoInfo.getDownUrl();
                Pattern compile = compile("&?vid=(\\w+)&?");
                Matcher matcher = compile.matcher(downUrl);
                if (matcher.find()) {
                    String vId = matcher.group(1);
                    try {
                        String mpVideo = cosClientUtils.uploadMpVideo(shId, vId);
                        if (mpVideo != null) {
                            mpMaterial.setUrl(mpVideo);
                            mpMaterial.setMediaId(item.getMediaId());
                            mpMaterial.setType(2);
                            mpMaterial.setTitle(item.getName());
                            mpMaterial.setAppId(appId);
                            mpMaterial.setCreateTime(item.getUpdateTime());
                            mpMaterial.setUpdateTime(item.getUpdateTime());
                            mpMaterial.setId(SequenceUtils.getLongSequence());
                            materials.add(mpMaterial);
                        }
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e.getCause());
                    }
                }
            }
            offset += 20;
        }
        if (!materials.isEmpty()) {
            wxMpMaterialDao.batchInsert(materials);
        }
    }

    @Override
    public Map<String, Object> getMaterials(String appId, Integer type, Boolean hasSync, Integer shId, String title, Integer page, Integer size) {
        List<String> appIds = null;
        if (shId != null) {
            appIds = chamberClient.getAuthAppIds(shId);
            if (CollUtil.isEmpty(appIds)) {
                return null;
            }
        }
        XhyPage<XhyWxMpMaterialBo> rsPage = wxMpMaterialDao.getMaterials(appId, type, hasSync, title, page, size, appIds);
        Map<String, Object> map = new HashMap<>();
        map.put("total", rsPage.getCount());
        if (StringUtils.isNotBlank(appId)) {
            map.put("syncCount", wxMpMaterialDao.getSyncMaterialCount(appId));
        }
        map.put("list", rsPage.getRecords());
        return map;
    }

    @Override
    public void batchUpdateMaterial(List<XhyWxMpMaterialBo> materials) {
        wxMpMaterialDao.batchUpdate(materials);
    }

    @Override
    public void syncPublishList(WxMpFreePublishService freePublishService, String appId, Integer shId) {
        try {
            Map<String, String> existMediaIds = getExistMediaIdByAppId(appId);
            WxMpFreePublishList records = freePublishService.getPublicationRecords(0, 20, 1);
            Integer totalCount = records.getTotalCount();
            Integer offset = 0;
            while (offset < totalCount) {
                records = freePublishService.getPublicationRecords(offset, 20, 1);
                List<XhyWxMpMaterialBo> addItems = new ArrayList<>();
                for (WxMpFreePublishItem item : records.getItems()) {
                    String articleId = item.getArticleId();
                    if (existMediaIds.containsKey(articleId)) {
                        continue;
                    }
                    WxMpFreePublishInfo publishInfo = freePublishService.getArticleFromId(articleId);
                    List<XhyWxMpMaterialBo> materialList = publishInfo.getNewsItem().stream().map(e -> {
                        XhyWxMpMaterialBo material = new XhyWxMpMaterialBo();
                        material.setAppId(appId);
                        material.setType(5);
                        material.setMediaId(articleId);
                        byte[] bytes = cosClientUtils.getFileBytesFromUrl(e.getThumbUrl());
                        String imgUrl = cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.MP_MATERIAL, FileSuffixEnum.JPG);
                        material.setThumbUrl(imgUrl);
                        material.setTitle(e.getTitle());
                        material.setUrl(e.getUrl());
                        material.setId(SequenceUtils.getLongSequence());
                        material.setCreateTime(new Date(Long.parseLong(item.getUpdateTime()) * 1000));
                        material.setUpdateTime(material.getCreateTime());
                        return material;
                    }).collect(Collectors.toList());
                    addItems.addAll(materialList);
                }
                if (!addItems.isEmpty()) {
                    wxMpMaterialDao.batchInsert(addItems);
                }
                offset += records.getItemCount();
            }
        } catch (WxErrorException e) {
            logger.error(e.getMessage(), e);
        } finally {
            redisUtil.del(Constants.PUBLISH_LIST_SYNC + appId);
        }
    }

    @Override
    public void insertMaterial(String appId, WxMpMaterialUploadResult result) {
        XhyWxMpMaterialBo material = new XhyWxMpMaterialBo();
        material.setAppId(appId);
        material.setUrl(result.getUrl());
        material.setMediaId(result.getMediaId());
        material.setType(11);
        material.setId(SequenceUtils.getLongSequence());
        material.setCreateTime(new Date());
        material.setUpdateTime(new Date());
        wxMpMaterialDao.save(material);
    }

    @Override
    public XhyPage<XhyWxMpMaterialBo> getPublishList(String appId, String title, Integer page, Integer size) {
        return wxMpMaterialDao.getPublishList(appId, title, page, size);
    }

    @Override
    public void updateMassSyncResult(String appId, Long msgId, String status) {
        wxMpNewsSyncDao.updateMassSyncResult(appId, msgId, status);
    }

    @Override
    public XhyWxMpMaterialBo getNewsByMediaId(String mediaId) {
        return wxMpMaterialDao.getNewsByMediaId(mediaId);
    }

    private Map<String, String> addImg(WxMpMaterialService materialService, String appId, int imageCount, Map<String, String> mediaIds, Integer shId) throws WxErrorException {
        Map<String, String> map = new HashMap<>();
        //int offset = getExistMediaByAppIdAndType(appId, 1, imageCount);
        int offset = 0;
        List<XhyWxMpMaterialBo> materials = new ArrayList<>();
        int onePageCount = 20;
        while (offset < imageCount) {
            WxMpMaterialFileBatchGetResult batchGetResult = materialService.materialFileBatchGet(WxConsts.MaterialType.IMAGE, offset, onePageCount);
            List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = batchGetResult.getItems();
            for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                if (mediaIds.containsKey(item.getMediaId()) || StringUtils.isBlank(item.getUrl())) {
                    continue;
                }
                XhyWxMpMaterialBo mpMaterial = new XhyWxMpMaterialBo();
                mpMaterial.setUrl(item.getUrl());
                mpMaterial.setMediaId(item.getMediaId());
                mpMaterial.setType(11);
                mpMaterial.setTitle(item.getName());
                mpMaterial.setAppId(appId);
                mpMaterial.setCreateTime(item.getUpdateTime());
                mpMaterial.setUpdateTime(item.getUpdateTime());
                mpMaterial.setId(SequenceUtils.getLongSequence());
                materials.add(mpMaterial);
            }
            offset += onePageCount;
        }
        for (XhyWxMpMaterialBo material : materials) {
            String ext = cosClientUtils.getExtByUrl(material.getUrl());
            logger.info("==========媒体文件后缀：{}", ext);
            String cosUrl = cosClientUtils.uploadFile(material.getUrl(), "shy/" + shId + "/mp_material/" + UUIDGen.getUUID() + ext);
            material.setUrl(cosUrl);
            map.put(material.getMediaId(), cosUrl);
        }
        if (!materials.isEmpty()) {
            wxMpMaterialDao.batchInsert(materials);
        }
        return map;
    }

    private void addNews(WxMpService mpService, String appId, int newsCount, Map<String, String> mediaIds, Integer shId) throws WxErrorException {
        List<XhyWxMpMaterialBo> materials = new ArrayList<>();
        long offset = wxMpMaterialDao.getExistMediaByAppIdAndType(appId, 4, newsCount);
        while (offset < newsCount) {
            Map<String, Object> params = new HashMap<>(4);
            params.put("type", WxConsts.MaterialType.NEWS);
            params.put("offset", offset);
            params.put("count", 20);
            String res = mpService.post(WxMpApiUrl.Material.MATERIAL_BATCHGET_URL, WxGsonBuilder.create().toJson(params));
            //logger.info("addNews,res:{}", res);
            JSONObject jsonObject = JSON.parseObject(res);
            JSONArray item = jsonObject.getJSONArray("item");
            for (Object newsObj : item) {
                JSONObject newsJson = (JSONObject) newsObj;
                String mediaId = newsJson.getString("media_id");
                if (mediaIds.containsKey(mediaId)) {
                    continue;
                }
                JSONObject content = newsJson.getJSONObject("content");
                JSONArray newsItem = content.getJSONArray("news_item");
                for (Object newSubObj : newsItem) {
                    JSONObject newsSubJson = (JSONObject) newSubObj;
                    XhyWxMpMaterialBo mpMaterial = new XhyWxMpMaterialBo();
                    mpMaterial.setAppId(appId);
                    mpMaterial.setCreateTime(new Date(content.getLong("create_time") * 1000));
                    mpMaterial.setUpdateTime(new Date(content.getLong("update_time") * 1000));
                    mpMaterial.setId(SequenceUtils.getLongSequence());
                    mpMaterial.setMediaId(mediaId);
                    mpMaterial.setTitle(newsSubJson.getString("title"));
                    String thumbMediaId = newsSubJson.getString("thumb_media_id");
                    logger.info("title:{}, thumb_media_id:{}", mpMaterial.getTitle(), thumbMediaId);
                    if (StringUtils.isBlank(thumbMediaId)) {
                        String thumbUrl = newsSubJson.getString("thumb_url");
                        String ext = cosClientUtils.getExtByUrl(thumbUrl);
                        logger.info("==========媒体文件后缀：ext:{},thumbUrl:{}", ext, thumbUrl);
                        String cosUrl = cosClientUtils.uploadFile(thumbUrl, "shy/" + shId + "/mp_material/" + UUIDGen.getUUID() + ext);
                        mpMaterial.setThumbUrl(cosUrl);
                    } else {
                        mpMaterial.setThumbUrl(mediaIds.get(thumbMediaId));
                    }
                    mpMaterial.setType(4);
                    mpMaterial.setUrl(newsSubJson.getString("url"));
                    materials.add(mpMaterial);
                }
            }
            offset += 20;
        }
        if (!materials.isEmpty()) {
            wxMpMaterialDao.batchInsert(materials);
        }
    }

    private Map<String, String> getExistMediaIdByAppId(String appId) {
        List<XhyWxMpMaterialBo> list = wxMpMaterialDao.getMaterialsByAppId(appId);
        return list.stream().filter(e -> e.getMediaId() != null).collect(Collectors.toMap(XhyWxMpMaterialBo::getMediaId, e -> e.getUrl() == null ? "" : e.getUrl(), (a, b) -> a));
    }

    private Predicate<? super XhyWxMpMaterialBo> distinctByKey(Function<? super XhyWxMpMaterialBo, ?> key) {
        ConcurrentHashMap.KeySetView<Object, Boolean> keySet = ConcurrentHashMap.newKeySet();
        return t -> keySet.add(key.apply(t));
    }

    @Async("heavyTaskExecutor")
    @Override
    public void sendWxMpNews(Integer shId, String appId, List<WxArticleInfoDto> articleInfoList, String openId, Integer articleType, Integer preview, Boolean saveMt, String mpThumb, int syncId, String picCrop11, String picCrop2351) {
        WxMpService mpService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        wxMpNewsService.sendWxMpNews(shId, mpService, articleInfoList, openId, articleType, preview, saveMt, mpThumb, syncId, picCrop11, picCrop2351);
    }

    @Override
    public List<WxMpMaterialNews> getMaterialNews(String appId, Integer page, Integer size) {
        WxMpService mpService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        try {
            List<com.shy.common.entity.WxMpMaterialNews> result = new ArrayList<>();
            WxMpMaterialFileBatchGetResult wxMpMaterialFileBatchGetResult = mpService.getMaterialService().materialFileBatchGet(WxConsts.MaterialType.NEWS, (page - 1) * size, size);
            List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = wxMpMaterialFileBatchGetResult.getItems();
            for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                me.chanjar.weixin.mp.bean.material.WxMpMaterialNews materialNews = mpService.getMaterialService().materialNewsInfo(item.getMediaId());
                com.shy.common.entity.WxMpMaterialNews news = new com.shy.common.entity.WxMpMaterialNews();
                BeanUtils.copyProperties(materialNews, news);
                news.setMediaId(item.getMediaId());
                materialNews.getArticles().forEach(e -> e.setContent(null));
                result.add(news);
            }
            return result;
        } catch (WxErrorException e) {
            log.error("获取公众号发布记录失败：{}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void publishMaterial(String appId, String articleId) {
        XhyWxMpMaterialBo material = wxMpMaterialDao.getNewsByMediaId(articleId);
        if (material == null || material.getType() != 4) {
            throw new ValidateException("未找到图文信息！");
        }
        if (material.getType() != 5) {
            WxMpFreePublishService freePublishService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getFreePublishService();
            try {
                freePublishService.submit(articleId);
            } catch (WxErrorException e) {
                throw new ValidateException(e.getError().getErrorMsg());
            }
        }
    }

    @Override
    public String getNewsByMediaId(String appId, String mediaId, String title) {
        WxOpenMpService mpService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId);
        try {
            WxMpDraftInfo draft = mpService.getDraftService().getDraft(mediaId);
            WxMpDraftArticles draftArticle = draft.getNewsItem().stream().filter(e -> e.getTitle().equals(title)).findFirst().orElse(null);
            return draftArticle == null ? null : draftArticle.getContent();
        } catch (WxErrorException e) {
            log.error("获取公众号草稿失败：{}", e.getMessage());
        }
        return null;
    }

    @Override
    @Async("heavyTaskExecutor")
    public void syncPublishList(String appId, Integer shId) {
        WxMpFreePublishService freePublishService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getFreePublishService();
        syncPublishList(freePublishService, appId, shId);
    }

    @Override
    public WxMpMaterialUploadResult uploadImg(MultipartFile img, String appId) throws IOException, WxErrorException {
        WxMpMaterialService materialService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getMaterialService();
        String fileName = img.getOriginalFilename();
        String ext = fileName == null ? "jpg" : fileName.substring(fileName.lastIndexOf(".") + 1);
        File file = FileUtils.createTmpFile(img.getInputStream(), ext);
        WxMpMaterial material = new WxMpMaterial();
        material.setFile(file);
        material.setName(fileName);
        return materialService.materialFileUpload(WxConsts.MediaFileType.IMAGE, material);
    }

    @Override
    public void initMenu(String appId) throws WxErrorException {
        WxMpMenuService menuService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(appId).getMenuService();
        WxMpSelfMenuInfo selfMenuInfo = menuService.getSelfMenuInfo().getSelfMenuInfo();
        AtomicInteger no = new AtomicInteger(0);
        List<XhyWxMpMenuBo> menuBoList = selfMenuInfo.getButtons().stream().map(e -> {
            XhyWxMpMenuBo menuBo = new XhyWxMpMenuBo();
            menuBo.copyFrom(e);
            menuBo.setNo(no.incrementAndGet());
            menuBo.setAppId(appId);
            if (e.getSubButtons() != null) {
                List<XhyWxMpMenuBo> subList = e.getSubButtons().getSubButtons().stream().map(s -> {
                    XhyWxMpMenuBo sub = new XhyWxMpMenuBo();
                    sub.copyFrom(s);
                    menuBo.setAppId(appId);
                    return sub;
                }).collect(Collectors.toList());
                menuBo.setSubMenu(subList);
            }
            return menuBo;
        }).collect(Collectors.toList());
        saveMenu(menuBoList, appId);
    }

    @Override
    public List<XhyWxMpMenuBo> getMenu(String mpAppId) {
        List<XhyWxMpMenuBo> menus = wxMpMenuDao.findByMpAppId(mpAppId);
        if (menus.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer, List<XhyWxMpMenuBo>> parentMap = menus.stream().collect(Collectors.groupingBy(XhyWxMpMenu::getParentNo));
        List<XhyWxMpMenuBo> mpMenus = parentMap.get(0);
        mpMenus.forEach(e -> e.setSubMenu(parentMap.get(e.getNo())));
        return mpMenus;
    }

    @Override
    public void saveMenu(List<XhyWxMpMenuBo> menu, String mpAppId) throws WxErrorException {
        wxMpMenuDao.deleteMenuByMpAppId(mpAppId);
        menu.forEach(e -> {
            e.setId(null);
            e.setCreateTime(new Date());
            e.setMpAppId(mpAppId);
            e.setUpdateTime(new Date());
            e.setParentNo(0);
            e.setKey(mpAppId + "menu_no:" + e.getNo());
            if (e.getSubMenu() != null) {
                for (int i = 0; i < e.getSubMenu().size(); i++) {
                    XhyWxMpMenuBo subMenu = e.getSubMenu().get(i);
                    subMenu.setNo(e.getNo() * 10 + i);
                    subMenu.setParentNo(e.getNo());
                    subMenu.setId(null);
                    subMenu.setMpAppId(mpAppId);
                    subMenu.setCreateTime(new Date());
                    subMenu.setUpdateTime(new Date());
                    subMenu.setKey(mpAppId + "menu_no:" + subMenu.getNo());
                }
            }
        });
        List<XhyWxMpMenuBo> subMenus = menu.stream().filter(e -> e.getSubMenu() != null).flatMap(e -> e.getSubMenu().stream()).collect(Collectors.toList());
        subMenus.addAll(menu);
        wxMpMenuDao.batchInsert(subMenus);
        WxMpMenuService menuService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId).getMenuService();
        WxMenu wxMenu = new WxMenu();
        List<WxMenuButton> mainButton = new ArrayList<>();
        for (XhyWxMpMenuBo mpMenu : subMenus) {
            if (mpMenu.getParentNo() > 0) {
                continue;
            }
            WxMenuButton wxMenuButton = new WxMenuButton();
            if (mpMenu.getSubMenu() != null) {
                List<WxMenuButton> subButtons = new ArrayList<>();
                for (XhyWxMpMenuBo subMenu : mpMenu.getSubMenu()) {
                    WxMenuButton subButton = new WxMenuButton();
                    BeanUtils.copyProperties(subMenu, subButton);
                    subButtons.add(subButton);
                }
                wxMenuButton.setSubButtons(subButtons);
                wxMenuButton.setName(mpMenu.getName());
            } else {
                BeanUtils.copyProperties(mpMenu, wxMenuButton);
            }
            mainButton.add(wxMenuButton);
        }
        wxMenu.setButtons(mainButton);
        menuService.menuCreate(wxMenu);
    }

    @Override
    public XhyWxMpMenu getMenuByKey(String eventKey) {
        return wxMpMenuDao.getMenuByKey(eventKey);
    }
}
