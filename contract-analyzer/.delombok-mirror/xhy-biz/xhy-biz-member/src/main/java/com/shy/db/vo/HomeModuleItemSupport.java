package com.shy.db.vo;

import cn.hutool.core.date.DateUtil;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.bo.JobNameFormatUtil;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * HomeModuleItem 与 member 域 VO 的转换
 */
public final class HomeModuleItemSupport {

    private HomeModuleItemSupport() {
    }

    public static HomeModuleItem fromMemberGuide(WxMemberGuide memberGuide) {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(memberGuide.getId().longValue());
        item.setCategorySn(memberGuide.getJobId());
        item.setParentSn(memberGuide.getCategorySn());
        item.setTitle(memberGuide.getShowType() == 1 ? memberGuide.getUserName() : memberGuide.getCompanyName());
        item.setSubTitle(JobNameFormatUtil.reviseJobName(memberGuide.getJobName(), memberGuide.getShowType()));
        item.setForeword(memberGuide.getShowType() == 1 ? memberGuide.getCompanyName() + " " + memberGuide.getCompanyJob() : "");
        Date publishTime = item.getPublishTime();
        item.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
        item.setThumbImg(memberGuide.getThumbImg());
        return item;
    }

    public static List<HomeModuleItem> fromMemberGuides(List<WxMemberGuide> guides) {
        return guides.stream().map(HomeModuleItemSupport::fromMemberGuide).collect(Collectors.toList());
    }

}
