package com.info.enums;

/**
 * 文章外链资源类型
 */
public enum ArticleResourceTypeEnum {
    OUTER_ARTICLE(0, "外部文章"), PDF(1, "PDF"), DOCUMENT(2, "DOC/DOCX"), OTHER_FILE(3, "其他文件"), AUDIO(4, "直达音频");
    private final Integer resourceType;
    private final String description;

    public Integer getResourceType() {
        return this.resourceType;
    }

    public String getDescription() {
        return this.description;
    }

    private ArticleResourceTypeEnum(final Integer resourceType, final String description) {
        this.resourceType = resourceType;
        this.description = description;
    }
}
