package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyWxMpMenuDao;
import com.info.entity.bo.XhyWxMpMenuBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyWxMpMenu;
import com.info.mapper.XhyWxMpMenuMapper;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author 
 * @since 2025-06-19
 */
@Service
public class XhyWxMpMenuDaoImpl extends XhyBaseDaoImpl<XhyWxMpMenuMapper, XhyWxMpMenu, XhyWxMpMenuBo> implements XhyWxMpMenuDao {

    @Override
    public List<XhyWxMpMenuBo> findByMpAppId(String mpAppId) {
        LambdaQueryWrapper<XhyWxMpMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMenu::getMpAppId, mpAppId);
        return this.selectList(wrapper);
    }

    @Override
    public void deleteMenuByMpAppId(String mpAppId) {
        LambdaQueryWrapper<XhyWxMpMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMenu::getMpAppId, mpAppId);
        this.remove(wrapper);
    }

    @Override
    public XhyWxMpMenu getMenuByKey(String eventKey) {
        LambdaQueryWrapper<XhyWxMpMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMenu::getKey, eventKey);
        return selectLimitOne(wrapper);
    }
}
