package com.shy.db.vo;

import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.entity.*;
import com.shy.db.enums.CategoryEnum;

import java.util.Date;

/**
 * HomeModuleItem 与 xhy-db 实体的转换
 */
public final class HomeModuleItemSupport2 {

    private HomeModuleItemSupport2() {
    }

    public static HomeModuleItem fromActivity(XhyActivity activity, Integer parentSn) {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(activity.getId().longValue());
        item.setCategorySn(activity.getCategorySn());
        item.setParentSn(parentSn);
        item.setForeword(activity.getForeword());
        item.setTitle(activity.getTitle());
        item.setPublishTime(activity.getActivityStartTime());
        item.setIsTop(activity.getOnTop());
        Date publishTime = item.getPublishTime();
        item.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
        item.setThumbImg(activity.getThumbImg() == null ? "" : activity.getThumbImg().split(",")[0]);
        return item;
    }

    public static HomeModuleItem fromPartyMember(ZpPartyMember partyMember) {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(partyMember.getId().longValue());
        item.setCategorySn(CategoryEnum.PARTY_MEMBERS.getCategorySn());
        item.setParentSn(CategoryEnum.PARTY_BUILD.getCategorySn());
        item.setTitle(partyMember.getUsername() + Constants.BLANK + partyMember.getCompanyName() + Constants.BLANK + partyMember.getPartyJob());
        item.setPublishTime(partyMember.getCreateTime());
        item.setThumbImg(partyMember.getThumbImg());
        return item;
    }


}
