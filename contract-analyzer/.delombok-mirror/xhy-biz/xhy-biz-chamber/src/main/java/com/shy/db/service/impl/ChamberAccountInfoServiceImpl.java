package com.shy.db.service.impl;

import com.shy.common.util.AESUtil;
import com.shy.db.dao.ZpChamberAccountInfoMapper;
import com.shy.db.entity.ZpChamberAccountInfo;
import com.shy.db.service.ChamberAccountInfoService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/11
 */
@Service
public class ChamberAccountInfoServiceImpl implements ChamberAccountInfoService {

    @Autowired
    private ZpChamberAccountInfoMapper accountInfoMapper;

    @Override
    public ZpChamberAccountInfo getDetail(Integer shId, Integer type) {
        ZPExample example = new ZPExample(ZpChamberAccountInfo.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type);
        ZpChamberAccountInfo accountInfo = accountInfoMapper.selectByExampleLimitOne(example);
        if (accountInfo != null) {
            accountInfo.setPassword(AESUtil.aesDecrypt(accountInfo.getPassword()));
        }

        return accountInfo;
    }

    @Override
    public void insert(ZpChamberAccountInfo accountInfo) {
        accountInfo.setPassword(AESUtil.aesEncrypt(accountInfo.getPassword()));
        accountInfo.setCreateTime(new Date());
        accountInfoMapper.insertSelective(accountInfo);
    }

    @Override
    public void update(ZpChamberAccountInfo accountInfo) {
        accountInfo.setPassword(AESUtil.aesEncrypt(accountInfo.getPassword()));
        accountInfo.setUpdateTime(new Date());
        accountInfoMapper.updateByPrimaryKeySelective(accountInfo);
    }
}
