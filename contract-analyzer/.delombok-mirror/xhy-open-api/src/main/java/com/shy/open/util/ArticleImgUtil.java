package com.shy.open.util;

import com.shy.common.dto.ArticleDto;
import com.shy.common.util.WxArticleUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

import static com.shy.common.itfc.BizFormDtoToFieldAnswer.logger;

/**
 * @author lxl
 * @Description
 * @createTime 2026年04月03日 11:08:00
 */
public class ArticleImgUtil {

    public static void replaceImg2Cos(ArticleDto article, WxArticleUtil wxArticleUtil) {
        String articleContent = article.getContent();
        if (StringUtils.isBlank(articleContent)) {
            return;
        }
        try {
            Map<String, Object> map = wxArticleUtil.getArticleNew(article.getShId(), null, articleContent);
            article.setContent(map.get("content").toString());
        } catch (Exception e) {
            logger.error("=======上传外部文章图片链接到cos失败，shId:{},标题：{}", article.getShId(), article.getTitle());
        }
    }
}
