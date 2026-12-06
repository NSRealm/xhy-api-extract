package com.shy.db.service.impl;

import com.shy.db.dao.ZpLoginMapper;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.LoginQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoginQueryServiceImpl implements LoginQueryService {

    @Autowired
    private ZpLoginMapper loginMapper;

    @Override
    public ZpLogin getByOpenId(Integer shId, String openId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        Example.Criteria criteria = example.or().andEqualTo("wxOpenId", openId).andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return loginMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpLogin getByUserId(Long userId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        return loginMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpLogin getByUserId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        Example.Criteria criteria = example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return loginMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<Long> getMembersByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("shId", shId).andGreaterThan("userId", 0).andGreaterThan("memberId", 0);
        List<ZpLogin> logins = loginMapper.selectByExample(example);
        if (logins == null || logins.isEmpty()) {
            return Collections.emptyList();
        }
        return logins.stream().map(ZpLogin::getMemberId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getUserIdsByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("shId", shId).andGreaterThan("userId", 0).andGreaterThan("memberId", 0);
        List<ZpLogin> logins = loginMapper.selectByExample(example);
        if (logins == null || logins.isEmpty()) {
            return Collections.emptyList();
        }
        return logins.stream().map(ZpLogin::getUserId).collect(Collectors.toList());
    }

}
