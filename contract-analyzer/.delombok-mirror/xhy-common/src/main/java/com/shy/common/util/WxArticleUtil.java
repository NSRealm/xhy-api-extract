package com.shy.common.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.enums.Constants;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.shy.common.itfc.BizFormDtoToFieldAnswer.logger;
import static java.util.regex.Pattern.compile;

@Component
public class WxArticleUtil {

    private static final Integer THREAD_COUNT = 4;
    @Resource
    private COSClientUtils cosClientUtils;

    public Map<String, Object> getArticleNew(Integer shId, String url, String content) {
        Document doc;
        if (content == null) {
            doc = JsoupUtil.getUrlHtml(url);
            if (doc == null) {
                logger.error("获取公众号文章失败！#1,{}", url);
                return null;
            }
            //判断是否是一篇分享文章
            int shareSize = doc.select("#js_share_source").size();
            if (shareSize > 0) {
                //获取分享文章的地址
                url = doc.select("#js_share_source").attr("data-url");
                //url解码
                url = CommonUtil.urlDecoder(url);
                doc = JsoupUtil.getUrlHtml(url);
            }
            if (doc == null) {
                logger.error("获取公众号文章失败！#2,{}", url);
                return null;
            }
            content = doc.select("#js_content").html();
            content = HtmlUtils.removeTags(content, "mpvoice");
        } else {
            content = HtmlUtils.removeTags(content, "mpvoice");
            doc = Jsoup.parse(content);
        }
        //文章标题
        String title = doc.select("#activity-name").text();

        // 获取html中的全部图片
        Elements elements = doc.select("img[data-src]");
        Elements elements2 = doc.select("img[src]");
        elements.addAll(elements2);
        Elements backImg = getBackImg(content);
        elements.addAll(backImg);
        List<String> shyImageList = new LinkedList<>();

        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);

        HashMap<Integer, List<Element>> map = Maps.newHashMap();
        for (int i = 0; i < elements.size(); i++) {
            int key = i & THREAD_COUNT - 1;
            if (map.get(key) == null) {
                ArrayList<Element> list = Lists.newArrayList();
                list.add(elements.get(i));
                map.put(key, list);
            } else {
                map.get(key).add(elements.get(i));
            }
        }

        ConcurrentHashMap<String, String> urlMap = new ConcurrentHashMap<>();
        for (Integer i = 0; i < THREAD_COUNT; i++) {
            List<Element> elementList = map.get(i);
            COSClientUtils.IO_POOL.execute(new uploadTask(latch, elementList, shId, urlMap));
        }
        logger.info("=================开始上传公众号视频==========");
        long start = System.currentTimeMillis();
        Map<Element, String> videoUrl = getVideoUrl(doc, shId);
        long end = System.currentTimeMillis();
        logger.info("================公众号视频上传结束，耗时：{}s", (end - start) / 1000);
        for (Map.Entry<Element, String> entry : videoUrl.entrySet()) {
            Element element = entry.getKey();
            element.parent().append("<br/><div>\n" +
                    "       <video controls=\"\" preload=\"meta\" src=\"" + entry.getValue() + "\" style=\"width: 100%\">\n" +
                    "        <source src=\"" + entry.getValue() + "\" type=\"video/mp4\"/>\n" +
                    "       </video>\n" +
                    "      </div><br/>");
            element.remove();
        }

        try {
            // 有界等待：并行抓取若卡在微信接口不能无限等；超时按已完成部分继续（下次同步会补齐）
            if (!latch.await(HttpTimeout.PARALLEL_WAIT_MS, TimeUnit.MILLISECONDS)) {
                logger.error("=====公众号内容抓取等待超时（{}ms），按已完成部分继续", HttpTimeout.PARALLEL_WAIT_MS);
            }
        } catch (InterruptedException e) {
            logger.error("线程中断", e);
            Thread.currentThread().interrupt();
        }

        replaceWxImg(elements, shyImageList, urlMap);

        String html = doc.select("#js_content").html();
        if (StringUtils.isBlank(html)) {
            html = doc.html();
        }
        html = replaceBackgroundImg(backImg, urlMap, html, shyImageList);

        Map<String, Object> obj = new HashMap<>(4);
        String publishTime = getPublishTime(doc);
        if (CommonUtil.isBlank(publishTime)) {
            //单张图片的情况,https://mp.weixin.qq.com/s/Nj9Eu2TjrXP00_30YP4Kvg
            publishTime = doc.select("#publish_time").text();
        }
        obj.put("title", title);
        obj.put("publishTime", publishTime);
        obj.put("content", html);
        obj.put("imgs", shyImageList);

        return obj;
    }

    private String getPublishTime(Document doc) {
        if (doc != null) {
            String html = doc.html();
            //从JavaScript中找时间
            //JavaScript中代码大致如下:
            // e(0, "1647854001", 0, document.getElementById("publish_time")), window.__setPubTime = e
            int startIndex = html.indexOf("document.getElementById(\"publish_time\")") - 20;
            startIndex = html.indexOf("\"", startIndex);
            int endIndex = html.indexOf("\"", startIndex + 1);
            String publishTimeStr = html.substring(startIndex + 1, endIndex);
            if (StringUtils.isNotBlank(publishTimeStr) && CommonUtil.isNumeric(publishTimeStr)) {
                long publishTime = Long.parseLong(publishTimeStr);
                if (publishTimeStr.length() == 10) {
                    publishTime *= 1000;
                }
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return sdf.format(new Date(publishTime));
            } else {
                Pattern pattern = compile("var createTime = '(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2})';");
                Matcher matcher = pattern.matcher(html);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        }
        return null;
    }

    private String replaceBackgroundImg(Elements backImg, ConcurrentHashMap<String, String> urlMap, String html, List<String> shyImageList) {
        for (Element element : backImg) {
            String bg = element.attr("data-src");
            if (urlMap.containsKey(bg)) {
                String cosUrl = urlMap.get(bg);
                html = html.replace(bg, cosUrl);
                shyImageList.add(cosUrl);
            }
        }
        return html;
    }

    public Map<Element, String> getVideoUrl(Document doc, Integer shId) {
        Elements elements = doc.getElementsByTag("iframe");
        Map<Element, String> videos = new HashMap<>();
        for (Element element : elements) {
            if (element.className().contains("video_iframe")) {
                String video = element.attr("data-src");
                videos.put(element, video);
            }
        }

        for (Map.Entry<Element, String> video : videos.entrySet()) {
            String[] params = video.getValue().split("&");
            for (String param : params) {
                if (param.contains("vid=")) {
                    String vid = param.split("=")[1];
                    String mpVideo = cosClientUtils.uploadMpVideo(shId, vid);
                    if (mpVideo != null) {
                        videos.put(video.getKey(), mpVideo);
                    }
                }
            }
        }
        return videos;
    }

    private void replaceWxImg(Elements elements, List<String> shyImageList, ConcurrentHashMap<String, String> urlMap) {
        int i = 0;
        for (Element element : elements) {
            String backImg = element.attr("backImg");
            if (StringUtils.isNotBlank(backImg)) {
                continue;
            }
            // 获取到src的值
            String wxImageUrl = element.attr("data-src");
            if (StringUtils.isBlank(wxImageUrl)) {
                wxImageUrl = element.attr("src");
            }
            String shyImageUrl;

            if (StringUtils.isBlank(wxImageUrl)) {
                shyImageUrl = "";
            } else {
                // 由原来的图片本地存储，换成腾讯云COS路径
                shyImageUrl = urlMap.get(wxImageUrl);
            }

            if (StringUtils.isBlank(shyImageUrl)) {
                // 如果本地图片保存失败，默认使用微信图片
                shyImageUrl = wxImageUrl;
            } else {
                // 将微信图片地址替换为本地图片地址
                element.attr("data-src", shyImageUrl);
                element.attr("src", shyImageUrl);
            }
            //放入list中
            shyImageList.add(i, shyImageUrl);

            i++;
        }
    }

    public Elements getBackImg(String content) {
        Elements elements = new Elements();

        Pattern compile1 = compile("background-image: url\\(&quot;([\\w.:/?&_=]+)(&quot;)+?\\)");
        Matcher matcher1 = compile1.matcher(content);
        while (matcher1.find()) {
            String backImg = matcher1.group(1);
            logger.info("==========解析背景图地址：{}", backImg);
            if (!backImg.contains("mmbiz")) {
                continue;
            }
            Element element = new Element("img");
            element.attr("data-src", backImg);
            element.attr("backImg", "true");
            elements.add(element);
        }
        return elements;
    }

    private class uploadTask implements Runnable {

        private final CountDownLatch latch;

        private final List<Element> elements;

        private final Integer shId;

        private final ConcurrentHashMap<String, String> urlMap;

        private final Set<String> imgExt;

        uploadTask(CountDownLatch latch, List<Element> elements, Integer shId, ConcurrentHashMap<String, String> urlMap) {
            this.latch = latch;
            this.elements = elements;
            this.shId = shId;
            this.urlMap = urlMap;
            imgExt = new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png", ".bmp", ".gif"));
        }

        @Override
        public void run() {
            try {
                if (elements != null) {
                    for (Element element : elements) {
                        String wxImageUrl = element.attr("data-src");// 获取到src的值
                        if (StringUtils.isBlank(wxImageUrl)) {
                            wxImageUrl = element.attr("src");
                        }
                        String wxImageType = element.attr("data-type");// 获取到图片格式
                        if (StringUtils.isNotBlank(wxImageType)) {
                            wxImageType = "." + wxImageType;
                        }
                        String shyImageUrl;

                        if (!urlMap.containsKey(wxImageUrl)) {
                            if (StringUtils.isNotBlank(wxImageUrl)) {
                                if (StringUtils.isBlank(wxImageType) || "other".equals(wxImageType)) {
                                    wxImageType = cosClientUtils.getExtByUrl(wxImageUrl);
                                }
                                logger.info("图片后缀：{}", wxImageType);
                                if (!imgExt.contains(wxImageType.toLowerCase())) {
                                    continue;
                                }
                                // 由原来的图片本地存储，换成腾讯云COS路径
                                shyImageUrl = cosClientUtils.uploadFile(wxImageUrl, "shy/" + shId + "/news/" + UUIDGen.getUUID() + wxImageType);

                                urlMap.put(wxImageUrl, shyImageUrl + Constants.IMG_VIEW_PARAM);
                            }
                        }
                    }
                }
            } finally {
                latch.countDown();
            }
        }
    }
}
