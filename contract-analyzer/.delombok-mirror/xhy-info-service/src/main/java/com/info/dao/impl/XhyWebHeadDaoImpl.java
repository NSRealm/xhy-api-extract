package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.dao.XhyWebHeadDao;
import com.info.entity.bo.XhyWebHeadBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyWebHead;
import com.info.mapper.XhyWebHeadMapper;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @author
 * @since 2025-05-07
 */
@Service
public class XhyWebHeadDaoImpl extends XhyBaseDaoImpl<XhyWebHeadMapper, XhyWebHead, XhyWebHeadBo> implements XhyWebHeadDao {

    @Override
    public XhyWebHeadBo getHeadSetting(Integer shId, Integer siteId) {
        LambdaQueryWrapper<XhyWebHead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebHead::getShId, shId).eq(XhyWebHead::getSiteId, siteId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public void saveNavBars(Integer shId, String navBars, Integer siteId) {
        LambdaQueryWrapper<XhyWebHead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebHead::getShId, shId).eq(XhyWebHead::getSiteId, siteId);

        XhyWebHead webHead = new XhyWebHead();
        webHead.setNavBars(navBars);
        this.update(webHead, wrapper);
    }

    /**
     * 根据id更新 支持空值
     * @param head
     * @return
     */
    @Override
    public boolean updateByIdWithNull(XhyWebHeadBo head){
        LambdaUpdateWrapper<XhyWebHead> wrapper = new LambdaUpdateWrapper<>();
        //根据id更新
        wrapper.eq(XhyWebHead::getId, head.getId());

        //特殊处理顶部logo 支持更新为空值
        wrapper.set(XhyWebHead::getLogo, head.getLogo());
        //顶部 logo 尺寸/位置：null = 回到默认版式，必须允许写空（不能被下面的"非空才更新"跳过）
        wrapper.set(XhyWebHead::getLogoHeight, head.getLogoHeight());
        wrapper.set(XhyWebHead::getLogoAlign, head.getLogoAlign());
        wrapper.set(XhyWebHead::getLogoOffsetX, head.getLogoOffsetX());
        //特殊处理顶部背景图 支持更新为空值
        wrapper.set(XhyWebHead::getBgImg, head.getBgImg());
        //特殊处理背景颜色 支持更新为空值
        wrapper.set(XhyWebHead::getBgColor, head.getBgColor());
        //特殊处理字体颜色 支持更新为空值
        wrapper.set(XhyWebHead::getFontColor, head.getFontColor());

        wrapper.set(XhyWebHead::getPcWebShowSearch, head.getPcWebShowSearch());
        //搜索分类显示：0表示全部；空串表示六项全不选，需要原样写进库
        wrapper.set(XhyWebHead::getPcWebSearchShowTypes, head.getPcWebSearchShowTypes());

        //更新协会id
        wrapper.set(head.getShId()!=null, XhyWebHead::getShId, head.getShId());
        //更新站点id
        wrapper.set(head.getSiteId()!=null, XhyWebHead::getSiteId, head.getSiteId());
        //更新网站类型
        wrapper.set(head.getWebType()!=null, XhyWebHead::getWebType, head.getWebType());
        //更新顶部高度
        wrapper.set(head.getHeadHeight()!=null, XhyWebHead::getHeadHeight, head.getHeadHeight());
        //更新展示天气
        wrapper.set(head.getShowWeather()!=null, XhyWebHead::getShowWeather, head.getShowWeather());
        //更新展示会员数量
        wrapper.set(head.getShowMemberCount()!=null, XhyWebHead::getShowMemberCount, head.getShowMemberCount());
        //更新导航栏位置
        wrapper.set(head.getNavType()!=null, XhyWebHead::getNavType, head.getNavType());
        //更新导航栏字体
        wrapper.set(head.getNavFont()!=null, XhyWebHead::getNavFont, head.getNavFont());
        //更新字体大小
        wrapper.set(head.getNavFontSize()!=null, XhyWebHead::getNavFontSize, head.getNavFontSize());
        //更新导航栏宽度
        wrapper.set(head.getNavWidth()!=null, XhyWebHead::getNavWidth, head.getNavWidth());
        //更新导航栏单个宽度
        wrapper.set(head.getNavSingleWidth()!=null, XhyWebHead::getNavSingleWidth, head.getNavSingleWidth());
        //更新导航栏栏目
        wrapper.set(head.getNavBars()!=null, XhyWebHead::getNavBars, head.getNavBars());
        //更新官网是否显示登录按钮
        wrapper.set(head.getPcWebShowLogin()!=null, XhyWebHead::getPcWebShowLogin, head.getPcWebShowLogin());
        //更新是否显示入会申请按钮
        wrapper.set(head.getCanUserApply()!=null, XhyWebHead::getCanUserApply, head.getCanUserApply());
        //更新更新时间
        wrapper.set(XhyWebHead::getUpdateTime, new Date());

        return this.update(wrapper);
    }

}
