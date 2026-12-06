package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.dao.XhyWebFootDao;
import com.info.entity.bo.XhyWebFootBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyWebFoot;
import com.info.mapper.XhyWebFootMapper;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @author
 * @since 2025-05-07
 */
@Service
public class XhyWebFootDaoImpl extends XhyBaseDaoImpl<XhyWebFootMapper, XhyWebFoot, XhyWebFootBo> implements XhyWebFootDao {

    @Override
    public XhyWebFootBo getFootSetting(Integer shId, Integer siteId) {
        LambdaQueryWrapper<XhyWebFoot> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebFoot::getShId, shId).eq(XhyWebFoot::getSiteId, siteId);
        return this.selectLimitOne(wrapper);
    }

    /**
     * 根据id更新 支持空值
     * @param foot
     * @return
     */
    @Override
    public boolean updateByIdWithNull(XhyWebFootBo foot){
        LambdaUpdateWrapper<XhyWebFoot> wrapper = new LambdaUpdateWrapper<>();
        //根据id更新
        wrapper.eq(XhyWebFoot::getId, foot.getId());

        //特殊处理公众号二维码 支持更新为空值
        wrapper.set(XhyWebFoot::getQrCode, foot.getQrCode());
        //特殊处理小程序码 支持更新为空值
        wrapper.set(XhyWebFoot::getMinaCode, foot.getMinaCode());
        //特殊处理视频号二维码 支持更新为空值
        wrapper.set(XhyWebFoot::getVideoQrCode, foot.getVideoQrCode());
        //特殊处理抖音二维码 支持更新为空值
        wrapper.set(XhyWebFoot::getTikTokQrCode, foot.getTikTokQrCode());
        //特殊处理背景色 支持更新为空值
        wrapper.set(XhyWebFoot::getBgColor, foot.getBgColor());

        //更新协会id
        wrapper.set(foot.getShId()!=null, XhyWebFoot::getShId, foot.getShId());
        //更新站点id
        wrapper.set(foot.getSiteId()!=null, XhyWebFoot::getSiteId, foot.getSiteId());
        //更新网站类型
        wrapper.set(foot.getWebType()!=null, XhyWebFoot::getWebType, foot.getWebType());
        //更新展示联系方式
        wrapper.set(foot.getShowContact()!=null, XhyWebFoot::getShowContact, foot.getShowContact());
        //更新备案号
        wrapper.set(foot.getRecordNo()!=null, XhyWebFoot::getRecordNo, foot.getRecordNo());
        //更新英文版权
        wrapper.set(foot.getCopyright()!=null, XhyWebFoot::getCopyright, foot.getCopyright());
        //更新中文版权
        wrapper.set(foot.getZhCopyright()!=null, XhyWebFoot::getZhCopyright, foot.getZhCopyright());
        //更新公众号名称
        wrapper.set(foot.getQrCodeTitle()!=null, XhyWebFoot::getQrCodeTitle, foot.getQrCodeTitle());
        //更新小程序名称
        wrapper.set(foot.getMinaCodeTitle()!=null, XhyWebFoot::getMinaCodeTitle, foot.getMinaCodeTitle());
        //更新视频号名称
        wrapper.set(foot.getVideoQrCodeTitle()!=null, XhyWebFoot::getVideoQrCodeTitle, foot.getVideoQrCodeTitle());
        //更新抖音号名称
        wrapper.set(foot.getTikTokQrCodeTitle()!=null, XhyWebFoot::getTikTokQrCodeTitle, foot.getTikTokQrCodeTitle());
        //更新显示技术支持
        wrapper.set(foot.getShowTechnicalSupport()!=null, XhyWebFoot::getShowTechnicalSupport, foot.getShowTechnicalSupport());
        //更新展示意见反馈
        wrapper.set(foot.getShowSuggest()!=null, XhyWebFoot::getShowSuggest, foot.getShowSuggest());
        //更新底部展现形式
        wrapper.set(foot.getBotType()!=null, XhyWebFoot::getBotType, foot.getBotType());
        //更新公安备案号
        wrapper.set(foot.getPoliceNo()!=null, XhyWebFoot::getPoliceNo, foot.getPoliceNo());
        //更新手机号
        wrapper.set(foot.getMobile()!=null, XhyWebFoot::getMobile, foot.getMobile());
        //更新传真
        wrapper.set(foot.getFax()!=null, XhyWebFoot::getFax, foot.getFax());
        //更新地址
        wrapper.set(foot.getAddress()!=null, XhyWebFoot::getAddress, foot.getAddress());
        //更新邮箱
        wrapper.set(foot.getEmail()!=null, XhyWebFoot::getEmail, foot.getEmail());
        //更新底部自定义富文本
        wrapper.set(foot.getCustomerContent()!=null, XhyWebFoot::getCustomerContent, foot.getCustomerContent());
        //更新更新时间
        wrapper.set(XhyWebFoot::getUpdateTime, new Date());

        return this.update(wrapper);
    }

}
