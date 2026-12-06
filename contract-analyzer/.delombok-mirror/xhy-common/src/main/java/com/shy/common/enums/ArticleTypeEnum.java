package com.shy.common.enums;

import com.shy.common.util.DateUtils;

import java.util.Date;

/**
 * @author zhaoli
 * @Description 富文本框类型枚举
 * @createTime 2023年06月14日 10:49:00
 */
public enum ArticleTypeEnum {

    ARTICLE("article", "文章内容"),

    AD_SPACE("ad", "广告"),

    EXPERT_GUIDE("expertGuide", "专家风采"),

    MEMBER_SERVICE("memberService", "服务窗口"),

    MESSAGE("message", "消息模板"),

    PROJECT_DECLARATION("projectDeclaration", "项目申报"),

    QUESTIONNAIRE_OPTIONS("questionnaireOptions", "投票选项");


    private String type;

    private String typeName;

    ArticleTypeEnum(String type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public String getContentUrl(Integer shId, Number contentId, Date lastModifyTime) {
        shId = shId == null ? 0 : shId;
        String key = "shy/" + shId + "/content/" + this.getType() + "/" + contentId;
        //cdn缓存有效期为15天
        if (lastModifyTime != null && lastModifyTime.after(DateUtils.addDay(new Date(), -16))) {
            key = key + "?t=" + lastModifyTime.getTime();
        }
        return key;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
