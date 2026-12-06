package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.dao.XhyWebGlobalDao;
import com.info.entity.bo.XhyWebGlobalBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyWebGlobal;
import com.info.mapper.XhyWebGlobalMapper;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @author
 * @since 2025-05-07
 */
@Service
public class XhyWebGlobalDaoImpl extends XhyBaseDaoImpl<XhyWebGlobalMapper, XhyWebGlobal, XhyWebGlobalBo> implements XhyWebGlobalDao {

    @Override
    public XhyWebGlobalBo getGlobalSetting(Integer shId, Integer siteId) {
        LambdaQueryWrapper<XhyWebGlobal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebGlobal::getShId, shId).eq(XhyWebGlobal::getSiteId, siteId);
        return this.selectLimitOne(wrapper);
    }

    /**
     * 更新网站配置 支持空值更新
     * @param global
     * @return
     */
    @Override
    public boolean updateByIdWithNull(XhyWebGlobalBo global) {
        LambdaUpdateWrapper<XhyWebGlobal> wrapper = new LambdaUpdateWrapper<>();
        //根据id更新
        wrapper.eq(XhyWebGlobal::getId, global.getId());

        //特殊处理右侧悬浮图 支持更新为空值
        wrapper.set(XhyWebGlobal::getFloatImage, global.getFloatImage());
        //特殊处理悬浮图链接 支持更新为空值
        wrapper.set(XhyWebGlobal::getFloatLink, global.getFloatLink());
        //特殊处理页面背景图 支持更新为空值
        wrapper.set(XhyWebGlobal::getGlobalBgImg, global.getGlobalBgImg());
        //特殊处理模块标题背景图 支持更新为空值
        wrapper.set(XhyWebGlobal::getTitleBackImg, global.getTitleBackImg());
        //特殊处理全局主题色 支持更新为空值
        wrapper.set(XhyWebGlobal::getThemeColor, global.getThemeColor());
        //特殊处理辅助色 支持更新为空值
        wrapper.set(XhyWebGlobal::getSubColor, global.getSubColor());

        //更新协会id
        wrapper.set(global.getShId()!=null, XhyWebGlobal::getShId, global.getShId());
        //更新站点id
        wrapper.set(global.getSiteId()!=null, XhyWebGlobal::getSiteId, global.getSiteId());
        //更新网站类型
        wrapper.set(global.getWebType()!=null, XhyWebGlobal::getWebType, global.getWebType());
        //更新列表展示形式
        wrapper.set(global.getArticleShowType()!=null, XhyWebGlobal::getArticleShowType, global.getArticleShowType());
        //更新菜单位置
        wrapper.set(global.getMenuAside()!=null, XhyWebGlobal::getMenuAside, global.getMenuAside());
        //更新菜单样式
        wrapper.set(global.getMenuStyleType()!=null, XhyWebGlobal::getMenuStyleType, global.getMenuStyleType());
        //更新悬浮方式
        wrapper.set(global.getFloatType()!=null, XhyWebGlobal::getFloatType, global.getFloatType());
        //更新官网小程序图片开关
        wrapper.set(global.getAppletCodeSwitch()!=null, XhyWebGlobal::getAppletCodeSwitch, global.getAppletCodeSwitch());
        //更新模块标题样式
        wrapper.set(global.getTitleStyle()!=null, XhyWebGlobal::getTitleStyle, global.getTitleStyle());
        //更新模块样式
        wrapper.set(global.getModuleStyle()!=null, XhyWebGlobal::getModuleStyle, global.getModuleStyle());
        //更新是否启用全局调灰样式
        wrapper.set(global.getOpenGrayStyle()!=null, XhyWebGlobal::getOpenGrayStyle, global.getOpenGrayStyle());
        //更新是否显示前言摘要
        wrapper.set(global.getShowForeword()!=null, XhyWebGlobal::getShowForeword, global.getShowForeword());
        //更新是否置顶变黑
        wrapper.set(global.getToppingColor()!=null, XhyWebGlobal::getToppingColor, global.getToppingColor());
        //更新轮播滚动时间间隔
        wrapper.set(global.getFlipSpeed()!=null, XhyWebGlobal::getFlipSpeed, global.getFlipSpeed());
        //更新首页宽度
        wrapper.set(global.getThemeWidth()!=null, XhyWebGlobal::getThemeWidth, global.getThemeWidth());
        //更新浏览量隐藏
        wrapper.set(global.getViewDisplay()!=null, XhyWebGlobal::getViewDisplay, global.getViewDisplay());
        // 更新是否允许复制；null 不覆盖，避免未传该字段时把存量配置改掉
        wrapper.set(global.getAllowCopy()!=null, XhyWebGlobal::getAllowCopy, global.getAllowCopy());
        //更新更新时间
        wrapper.set(XhyWebGlobal::getUpdateTime, new Date());

        return this.update(wrapper);
    }

}
