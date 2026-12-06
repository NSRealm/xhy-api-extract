package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.entity.WxMpMassNewsArticle;
import com.shy.common.enums.Constants;
import me.chanjar.weixin.common.api.WxConsts;
import org.apache.commons.lang3.StringUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.apache.ApacheHttpClientBuilder;
import me.chanjar.weixin.common.util.http.apache.DefaultApacheHttpClientBuilder;
import me.chanjar.weixin.mp.api.WxMpDraftService;
import me.chanjar.weixin.mp.api.WxMpMassMessageService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.WxMpMassNews;
import me.chanjar.weixin.mp.bean.WxMpMassPreviewMessage;
import me.chanjar.weixin.mp.bean.WxMpMassTagMessage;
import me.chanjar.weixin.mp.bean.draft.WxMpAddDraft;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftArticles;
import me.chanjar.weixin.mp.bean.material.WxMpNewsArticle;
import me.chanjar.weixin.mp.bean.result.WxMpMassSendResult;
import me.chanjar.weixin.mp.bean.result.WxMpMassUploadResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/7
 */
@Component
public class WxMpUtils {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String DOT = ".";
    private static final String TICKET_CGI = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=%s";
    private static final String MINA_HTML = "<p><a data-miniprogram-appid=\"%s\" data-miniprogram-path=\"%s\" href=\"\"><img src=\"%s\" alt=\"\" " + "data-width=\"null\" data-ratio=\"NaN\"></a>点击小程序码查看新闻</p>";
    private static final String UPLOAD_VIDEO = "https://api.weixin.qq.com/cgi-bin/media/uploadvideo?access_token=%s";
    private static final String IMG_UPLOAD_URL = "https://api.weixin.qq.com/cgi-bin/media/uploadimg?access_token=%s";
    private static final String THUMB_MEDIA = "https://api.weixin.qq.com/cgi-bin/media/upload?access_token=%s&type=%s";
    private static final String ADD_MATERIAL = "https://api.weixin.qq.com/cgi-bin/material/add_material?access_token=%s&type=%s";
    /** CI图片处理参数：等比缩放到1920px + JPEG质量90%，服务端压缩后下载 */
    private static final String CI_IMG_PROCESS = "imageMogr2/format/jpg/quality/90/thumbnail/1920x";

    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RestTemplate restTemplate;

    public static ApacheHttpClientBuilder getApacheHttpClientBuilder() {
        DefaultApacheHttpClientBuilder builder = DefaultApacheHttpClientBuilder.get();
        //180秒超时
        builder.setConnectionRequestTimeout(180_000);
        builder.setConnectionTimeout(180_000);
        builder.setSoTimeout(180_000);
        builder.setCheckWaitTime(120_000);
        builder.setMaxConnPerHost(100);
        builder.setMaxTotalConn(500);
        return builder;
    }

    /**
     * 公众号预览
     *
     * @return String
     */
    public WxMpMassSendResult previewArticle(WxMpService mpService, List<WxMpMassNewsArticle> news, String wxName,
                                             Integer articleType, String minaAppId, Boolean saveMt) throws WxErrorException {
        WxMpMassPreviewMessage previewMessage = new WxMpMassPreviewMessage();

        previewMessage.setMediaId(uploadArticle(mpService, news, articleType, minaAppId, saveMt));
        previewMessage.setMsgType(WxConsts.MassMsgType.MPNEWS);
        previewMessage.setToWxUserName(wxName);

        return mpService.getMassMessageService().massMessagePreview(previewMessage);
    }

    /**
     * 群发图文消息
     */
    public WxMpMassSendResult sendArticle(WxMpService mpService, List<WxMpMassNewsArticle> news, Integer articleType,
                                          String minaAppId, Boolean saveMt) throws WxErrorException {

        WxMpMassTagMessage massMessage = new WxMpMassTagMessage();

        massMessage.setMediaId(uploadArticle(mpService, news, articleType, minaAppId, saveMt));
        massMessage.setMsgType(WxConsts.MassMsgType.MPNEWS);
        massMessage.setSendIgnoreReprint(true);

        return mpService.getMassMessageService().massGroupMessageSend(massMessage);
    }

    /**
     * 上传图文消息，换取mediaId
     *
     * @param mpService   mpService
     * @param news        图文消息
     * @param articleType 图文类型 0发送小程序码通知  1发送全文
     * @param minaAppId   小程序appId
     * @param saveMt      是否保存到草稿箱
     * @return mediaId
     * @throws WxErrorException WxErrorException
     */
    public String uploadArticle(WxMpService mpService, List<WxMpMassNewsArticle> news, Integer articleType, String minaAppId,
                                Boolean saveMt)
            throws WxErrorException {
        String mediaId = "";
        String accessToken = mpService.getAccessToken();

        for (WxMpMassNewsArticle wxMpMassNewsArticle : news) {
            if (articleType == 0) {
                //文章仅带小程序码
                String minaHtml = getMinaHtml(mpService.getAccessToken(), minaAppId, wxMpMassNewsArticle.getPagePath(),
                        wxMpMassNewsArticle.getWxAcode());
                wxMpMassNewsArticle.setContent(minaHtml);
            } else {
                //替换文章内部的图片url----图片需上传到微信素材库
                String content = replaceInnerMedia(wxMpMassNewsArticle, accessToken);
                //替换小程序跳转标签
                wxMpMassNewsArticle.setContent(HtmlUtils.replaceMinaJump(content, minaAppId));
            }
            // 群发图文要求使用临时图片素材 media_id，永久素材 media_id 会被微信判定为非法。
            wxMpMassNewsArticle.setThumbMediaId(uploadMedia(wxMpMassNewsArticle.getThumbUrl(), accessToken, 2));
        }

        WxMpMassMessageService massMessageService = mpService.getMassMessageService();
        //上传图文消息
        WxMpMassNews massNews = new WxMpMassNews();
        List<WxMpNewsArticle> articles = new ArrayList<>();

        for (WxMpMassNewsArticle newsArticle : news) {
            WxMpNewsArticle article = new WxMpNewsArticle();
            BeanUtils.copyProperties(newsArticle, article);
            articles.add(article);
        }
        massNews.setArticles(articles);
        WxMpMassUploadResult result = massMessageService.massNewsUpload(massNews);
        logger.info("上传图文消息，结果：{}", result.toString());
        mediaId = result.getMediaId();

        //保存到草稿箱
        if (saveMt) {
            WxMpDraftService draftService = mpService.getDraftService();
            List<WxMpDraftArticles> articlesList = news.stream().map(e -> {
                WxMpDraftArticles draftArticles = new WxMpDraftArticles();
                BeanUtils.copyProperties(e, draftArticles);
                //上传配图
                draftArticles.setThumbMediaId(uploadMedia(e.getThumbUrl(), accessToken, 4));
                return draftArticles;
            }).collect(Collectors.toList());

            WxMpAddDraft draft = new WxMpAddDraft();
            draft.setArticles(articlesList);
            String res = draftService.addDraft(draft);
            logger.info("图文保存到草稿箱，结果：{}", res);
        }

        return mediaId;
    }

    /**
     * 上传图文内部的多媒体文件到腾讯，并替换原有路径
     *
     * @param article     图文
     * @param accessToken accessToken
     * @return String
     */
    private String replaceInnerMedia(WxMpMassNewsArticle article, String accessToken) {
        String content = article.getContent();
        List<String> images = HtmlUtils.getSrcByTag(content, "img");
        List<String> list = HtmlUtils.getBackImg(content);
        images.addAll(list);
        images = images.stream().distinct().collect(Collectors.toList());

        content = HtmlUtils.removeTags(content, "video");

        if (images.isEmpty()) {
            return content;
        }

        int count = images.size();
        CountDownLatch countDownLatch = new CountDownLatch(count);

        ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        AtomicReference<String> uploadError = new AtomicReference<>();
        for (String img : images) {
            COSClientUtils.IO_POOL.execute(() -> {
                try {
                    String url = uploadMedia(img, accessToken, 1);
                    map.put(img, url);
                } catch (Exception e) {
                    uploadError.compareAndSet(null, img + "：" + e.getMessage());
                    logger.error("=======替换新闻:{},图片链接失败，原地址：{}", article.getTitle(), img, e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            // 有界等待：并行上传若卡在微信接口不能无限等；超时按失败处理，避免发布出未替换图片的正文
            if (!countDownLatch.await(HttpTimeout.PARALLEL_WAIT_MS, TimeUnit.MILLISECONDS)) {
                throw new ValidateException("正文图片上传微信超时，请稍后重试！");
            }
        } catch (InterruptedException e) {
            logger.error("线程中断！", e);
            Thread.currentThread().interrupt();
            throw new ValidateException("正文图片上传微信被中断");
        }
        if (uploadError.get() != null) {
            throw new ValidateException("正文图片上传微信失败，" + uploadError.get());
        }

        for (String image : images) {
            String wxImg = map.get(image);
            if (wxImg != null) {
                content = content.replace(image, wxImg);
            }
        }

        return content.replaceAll("\"", "'");
    }

    /**
     * 上传素材
     *
     * @param filePath    网络地址
     * @param accessToken accessToken
     * @param type        1图文内素材 2临时配图素材  3视频 4永久图片素材
     *                   1 图片仅支持jpg/png格式，大小必须在1MB以下
 *                      2/4 10M，支持bmp/png/jpeg/jpg/gif格式
     * @return String
     */
    private String uploadMedia(String filePath, String accessToken, Integer type) {
        if (StringUtils.isBlank(filePath) || !filePath.startsWith("http")) {
            throw new ValidateException("上传微信素材失败，图片地址不合法：" + filePath);
        }

        String url;
        byte[] bytes;
        switch (type) {
            case 4:
                url = String.format(ADD_MATERIAL, accessToken, WxConsts.MaterialType.IMAGE);
                bytes = cosClientUtils.getFileBytesFromUrl(filePath);
                break;
//            case 3:
//                url = String.format(ADD_MATERIAL, accessToken, WxConsts.MaterialType.VIDEO);
//                bytes = cosClientUtils.getVideoContent(filePath, 4);
//                break;
            case 2:
                url = String.format(THUMB_MEDIA, accessToken, WxConsts.MaterialType.IMAGE);
                bytes = cosClientUtils.getFileBytesFromUrl(filePath);
                break;
            case 1:
            default:
                url = String.format(IMG_UPLOAD_URL, accessToken);
                // CI服务端压缩下载（COS图片），非COS图片回退到普通下载+本地压缩兜底
                bytes = cosClientUtils.getFileBytesFromUrlWithProcess(filePath, CI_IMG_PROCESS);
                break;
        }
        if (bytes == null || bytes.length == 0) {
            throw new ValidateException("上传微信素材失败，无法下载图片：" + filePath);
        }
        String ext = COSClientUtils.getExtBySrcBytes(bytes);
        if (Constants.IMG_EXT_WEBP.equals(ext)) {
            bytes = WebpUtil.webp2Jpg(bytes,"jpg");
        }
        // 图文内素材（type=1）微信要求图片大小在1MB以下，超过则自动压缩
        if (type == 1 && bytes.length > 1024 * 1024) {
            logger.info("图片大小{}kb超过1MB，进行压缩", bytes.length / 1024);
            try {
                bytes = JpegUtil.compressToTargetSize(bytes, 1024 * 1024);
                logger.info("压缩后大小：{}kb", bytes.length / 1024);
            } catch (Exception e) {
                logger.error("图片压缩失败，使用原始图片上传", e);
            }
        }
        MultiValueMap<String, Object> data = new LinkedMultiValueMap<>();

        logger.info("===============网络文件大小：{}kb", bytes.length / 1024);
        byte[] finalBytes = bytes;

        ByteArrayResource bar = new ByteArrayResource(finalBytes) {
            @Override
            public String getFilename() {
                return UUIDGen.getUUID() + COSClientUtils.getExtBySrcBytes(finalBytes);
            }
        };
        data.add("media", bar);
        if (type == 3) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("title", "图文视频");
            jsonObject.put("introduction", "图文视频");
            data.add("description", jsonObject.toJSONString());
        }

        // 上传文件,设置请求头
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        httpHeaders.setContentLength(bytes.length);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(data, httpHeaders);

        // 发起POST请求上传图片
        String result = restTemplate.postForObject(url, requestEntity, String.class);
        if (StringUtils.isBlank(result)) {
            throw new ValidateException("上传微信素材失败，微信未返回结果：" + filePath);
        }
        JSONObject obj = JSONObject.parseObject(result);
        if (obj == null) {
            throw new ValidateException("上传微信素材失败，微信返回无效结果：" + filePath);
        }
        Integer errcode = obj.getInteger("errcode");
        if (errcode != null && errcode != 0) {
            throw new ValidateException("上传微信素材失败：" + obj.getString("errmsg") + "，图片：" + filePath);
        }

        String res = type == 1 ? obj.getString("url") : obj.getString("media_id");
        if (StringUtils.isBlank(res)) {
            logger.error("========多媒体filePath：{}，上传失败，结果：{}", filePath, obj.toJSONString());
            throw new ValidateException("上传微信素材失败，未获取到"
                    + (type == 1 ? "url" : "media_id") + "：" + filePath);
        }
        return res;
    }

    public String getMinaHtml(String accessToken, String appId, String path, String imgUrl) {
        String url = uploadMedia(imgUrl, accessToken, 1);
        return String.format(MINA_HTML, appId, path, url);
    }

}
