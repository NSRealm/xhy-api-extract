package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/27
 */
public enum UserPointEnum {
    LOGIN(1, "登入微信小程序", true), VIEW(2, "阅读了一篇文章", true), REPLY(3, "对文章活动等进行了评论", true), SEND_MESSAGE(4, "会员名片联系了一次", true), ACTIVITY_ACTIVE(5, "参加了活动,获得积分", false), SUPPLY_DEMAND(6, "发布供求，获得积分", true), ARTICLE_LIKES(7, "对文章活动等进行了点赞", true), PROJECT_DEC_PARTAKE(8, "参与项目申报，获得积分", false), QUESTIONNAIRE_ACTIVE(9, "参加了问卷,获得积分", false), VOTE_ACTIVE(10, "参加了投票,获得积分", false), COLLECT_INFO_ACTIVE(11, "参加了信息收集,获得积分", false), SHEEP_FEE(12, "缴纳会费", true), DONATE(13, "参与活动赞助", true), SUBMISSION_WORKS(14, "作品投稿", false), ONLINE_CLASS_ROOM(15, "参加在线课程,获得积分", false), EXAM(16, "参加考试,获得积分", false), DATA_REPORT(17, "参加数据上报,获得积分", false), ARTICLE_COMMIT(18, "提交投稿,获得积分", true), CERT_COMMIT(19, "申请证书通过,获得积分", false);
    private final Integer autoType;
    private final String content;
    private final boolean isDefault;

    UserPointEnum(Integer autoType, String content, boolean isDefault) {
        this.autoType = autoType;
        this.content = content;
        this.isDefault = isDefault;
    }

    public static UserPointEnum getByType(Integer type) {
        for (UserPointEnum item : UserPointEnum.values()) {
            if (item.getAutoType().equals(type)) {
                return item;
            }
        }
        return null;
    }

    public static UserPointEnum getByQuestionnaire(Integer questType) {
        //参考QuestionnaireTypeEnum
        switch (questType) {
        case 0: 
            return QUESTIONNAIRE_ACTIVE;
        case 2: 
            return VOTE_ACTIVE;
        case 4: 
            return COLLECT_INFO_ACTIVE;
        case 6: 
            return SUBMISSION_WORKS;
        }
        return null;
    }

    public Integer getAutoType() {
        return this.autoType;
    }

    public String getContent() {
        return this.content;
    }

    public boolean isDefault() {
        return this.isDefault;
    }
}
