package com.shy.common.util;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.shy.common.enums.ArticleTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/6/13
 */
public class ArticleContentUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ArticleContentUtil.class);

    public static String getContentById(Integer shId, Number contentId, ArticleTypeEnum articleTypeEnum, Date lastModifyTime) {
        if (contentId == null || contentId.intValue() == 0) {
            return "";
        }
        String url = "https://" + articleTypeEnum.getContentUrl(shId, contentId, lastModifyTime);
        return COSClientUtils.getContentByUrl(url);
    }

    public static String getContent(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        if (content.startsWith("http") && content.endsWith("txt")) {
            return COSClientUtils.getContentByUrl(content);
        }
        return content;
    }

    public static String getFullContent(String contentUrl, Integer shId, Number id, ArticleTypeEnum articleTypeEnum, Date updateTime) {
        if (StringUtils.isNotBlank(contentUrl)) {
            return COSClientUtils.getContentByUrl(contentUrl);
        }
        return ArticleContentUtil.getContentById(shId, id, articleTypeEnum, updateTime);
    }
}
