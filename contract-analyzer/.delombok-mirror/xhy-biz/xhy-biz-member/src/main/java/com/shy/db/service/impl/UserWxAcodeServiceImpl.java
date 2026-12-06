package com.shy.db.service.impl;

import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dao.TkUserWxacodeMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkUserWxacode;
import com.shy.db.service.ChamberService;
import com.shy.db.service.UserWxAcodeService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/16
 */
@Service
public class UserWxAcodeServiceImpl implements UserWxAcodeService {

    @Autowired
    private TkUserWxacodeMapper wxacodeMapper;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    @Override
    public TkUserWxacode getByUserId(Integer shId, Long userId) {
        TkUserWxacode wxacode = new TkUserWxacode();
        wxacode.setMemberId(userId);
        wxacode.setShId(shId);
        wxacode.setDeleted(0);
        return wxacodeMapper.selectLimitOne(wxacode, null, null);
    }

    @Override
    public int insert(TkUserWxacode wxacode) {
        return wxacodeMapper.insertSelective(wxacode);
    }

    @Override
    public void updateWxacodeByUserId(Integer shId, Long userId, String res) {
        ZPExample example = new ZPExample(TkUserWxacode.class);
        example.or().andEqualTo("memberId", userId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        TkUserWxacode wxacode = new TkUserWxacode();
        wxacode.setWxacode(res);
        wxacode.setUpdateTime(new Date());
        wxacodeMapper.updateByExampleSelective(wxacode, example);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getUserWxacode(Integer shId, Long userId) {
        //判断有没有二维码
        TkUserWxacode userWxacode = getByUserId(shId, userId);

        if (null != userWxacode && StringUtils.isNoneEmpty(userWxacode.getWxacode())) {
            return userWxacode.getWxacode();
        } else {
            TkChamber chamber = chamberService.findById(shId);
            if (chamber == null || chamber.getDeleted() == 1) {
                return null;
            }

            String path = "/package-mine/pages/myCard/myCard?userId=" + userId;
            String res = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, shId, false);
            if (StringUtils.isBlank(res)) {
                return null;
            }

            TkUserWxacode wxacode = new TkUserWxacode();
            wxacode.setShId(shId);
            wxacode.setMemberId(userId);
            wxacode.setWxacode(res);
            wxacode.setDeleted(0);
            wxacode.setCreateTime(new Date());

            insert(wxacode);
            // 多条记录的话，都更新一遍
            updateWxacodeByUserId(shId, userId, res);

            return res;
        }
    }
}
