package com.shy.common.util;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static java.util.regex.Pattern.compile;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021\1\5
 */
public class HtmlUtils {

    private static final Logger logger = LoggerFactory.getLogger(HtmlUtils.class);

    private HtmlUtils() {

    }

    public static List<String> getSrcByTag(String content, String tag) {
        Document document = Jsoup.parse(content);
        Elements elements = document.getElementsByTag(tag);
        return elements.stream().map(e -> e.attr("src")).collect(Collectors.toList());
    }

    public static String replaceMinaJump(String content,String appId) {
        Document document = Jsoup.parse(content);
        Elements elements = document.getElementsByTag("a");
        for (Element element : elements) {
            String attr = element.attr("xhy-flag");
            if (StringUtils.isNotBlank(attr)) {
                if ("jump_self".equals(attr)) {
                    String path = element.attr("href");
                    element.attr("data-miniprogram-appid", appId);
                    element.attr("data-miniprogram-path", path);
                    element.removeAttr("href");
                } else {
                    element.attr("data-miniprogram-appid", element.attr("xhy-app-id"));
                    element.attr("data-miniprogram-path", element.attr("xhy-path"));
                    element.removeAttr("xhy-app-id");
                    element.removeAttr("xhy-path");
                }
                element.removeAttr("xhy-flag");
            }
        }
        return document.body().html();
    }

    public static boolean checkVideoOrRadio(String content) {
        List<String> videos = getSrcByTag(content, "video");
        if (!videos.isEmpty()) {
            return true;
        }
        return false;
    }

    public static String removeTags(String content, String tag) {
        Document document = Jsoup.parse(content);
        Elements elements = document.getElementsByTag(tag);
        for (Element element : elements) {
            element.remove();
        }
        return document.outerHtml();
    }

    public static String html2Text(String htmlStr) {
        if (StringUtils.isBlank(htmlStr)) {
            return htmlStr;
        }
        String textStr = "";
        try {
            // 定义script的正则表达式{或<script[^>]*?>[\\s\\S]*?<\\\script>
            String regExScript = "<[\\s]*?script[^>]*?>[\\s\\S]*?<[\\s]*?\\[\\s]*?script[\\s]*?>";
            // 定义style的正则表达式{或<style[^>]*?>[\\s\\S]*?<\\\style>
            String regExStyle = "<[\\s]*?style[^>]*?>[\\s\\S]*?<[\\s]*?\\[\\s]*?style[\\s]*?>";
            // 定义HTML标签的正则表达式
            String regExHtml = "<[^>]+>";
            String regExHtml1 = "<[^>]+";
            htmlStr = replaceTag(htmlStr, regExScript, regExStyle);

            htmlStr = replaceTag(htmlStr, regExHtml, regExHtml1);
            textStr = htmlStr;
        } catch (Exception ignored) {
        }
        // 返回文本字符串
        return textStr;
    }

    private static String replaceTag(String htmlStr, String regExHtml, String regExHtml1) {
        Pattern pHtml;
        Matcher mHtml;
        Pattern pHtml1;
        Matcher mHtml1;
        pHtml = Pattern.compile(regExHtml, Pattern.CASE_INSENSITIVE);
        mHtml = pHtml.matcher(htmlStr);
        // 过滤html标签
        htmlStr = mHtml.replaceAll("");

        pHtml1 = Pattern.compile(regExHtml1, Pattern.CASE_INSENSITIVE);
        mHtml1 = pHtml1.matcher(htmlStr);
        //过滤html标签
        htmlStr = mHtml1.replaceAll("");
        return htmlStr;
    }

    public static List<String> getBackImg(String content) {
        List<String> ans = new ArrayList<>();
        Pattern compile = compile("background(-image)?:\\s?url\\((&quot;)?(\\S*)(&quot;)?\\)");
        Matcher matcher = compile.matcher(content);
        while (matcher.find()) {
            String backImg = matcher.group(3);
            logger.info("==========解析背景图地址：{}", backImg);
            ans.add(backImg);
        }
        return ans;
    }

}
