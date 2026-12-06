package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 已分享的链接，id映射兼容
 * @since : 2021/6/21
 */
public enum ArticleNewsMappingEnum {

    M1(11879, 12258),
    M2(13222, 13629),
    M3(14013, 14431),
    M4(14285, 14718),
    M5(14286, 14719),
    M6(14535, 14993),
    M7(14538, 14998),
    M8(14552, 15017),
    M9(14681, 15157),
    M10(14700, 15176),
    M11(14701, 15177),
    M12(15261, 15744),
    M13(15265, 15749),
    M14(15334, 15820),
    M15(15653, 16141),
    M16(15971, 16469),
    M17(16009, 16510),
    M18(16384, 16887),
    M20(15273, 15758),
    M19(16432, 16939);

    private final Integer articleId;

    private final Integer newsId;

    ArticleNewsMappingEnum(Integer articleId, Integer newsId) {
        this.articleId = articleId;
        this.newsId = newsId;
    }

    public static Integer getArticleIdByNewsId(Integer newsId) {
        for (ArticleNewsMappingEnum value : ArticleNewsMappingEnum.values()) {
            if (value.newsId.equals(newsId)) {
                return value.articleId;
            }
        }
        return null;
    }

    public static Integer getNewsIdByArticleId(Integer articleId) {
        for (ArticleNewsMappingEnum value : ArticleNewsMappingEnum.values()) {
            if (value.articleId.equals(articleId)) {
                return value.newsId;
            }
        }
        return null;
    }
}
