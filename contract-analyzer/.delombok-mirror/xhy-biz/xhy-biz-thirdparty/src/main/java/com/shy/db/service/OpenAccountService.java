package com.shy.db.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AppIdSecretGenerator;
import com.shy.common.util.IpUtil;
import com.shy.db.dao.ZpOpenAccountMapper;
import com.shy.db.entity.ZpOpenAccount;
import com.shy.db.entity.TkChamber;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
public class OpenAccountService {

    @Autowired
    private ZpOpenAccountMapper openAccountMapper;

    @Autowired
    private ChamberService chamberService;

    public List<Integer> check(String appId, String appSecret) {
        if (appId == null || appSecret == null) {
            throw new NoAuthorityException();
        }
        ZPExample example = new ZPExample(ZpOpenAccount.class);
        example.or().andEqualTo("appId", appId)
                .andEqualTo("appSecret",appSecret)
                .andEqualTo("deleted", 0);
        ZpOpenAccount openAccount = openAccountMapper.selectByExampleLimitOne(example);
        if (openAccount == null) {
            throw new ValidateException("非法请求-411");
        }
        String clientIp = IpUtil.getClientIp();
        if (CollUtil.isNotEmpty(openAccount.getWhiteList()) && !openAccount.getWhiteList().contains(clientIp)) {
            throw new ValidateException("无访问权限-412");
        }
        if (CollUtil.isEmpty(openAccount.getShIds())) {
            throw new ValidateException("无访问权限-413");
        }

        return openAccount.getShIds();
    }

    /**
     * 按 appId 查询开放账号（不校验 secret）
     */
    public ZpOpenAccount getByAppId(String appId) {
        if (StringUtils.isBlank(appId)) {
            throw new ValidateException("非法请求-411");
        }
        ZPExample example = new ZPExample(ZpOpenAccount.class);
        example.or().andEqualTo("appId", appId).andEqualTo("deleted", 0);
        ZpOpenAccount openAccount = openAccountMapper.selectByExampleLimitOne(example);
        if (openAccount == null) {
            throw new ValidateException("非法请求-411");
        }
        return openAccount;
    }

    public ZpOpenAccount getOpenAccount() {
        ZPExample example = new ZPExample(ZpOpenAccount.class);
        example.and().andEqualTo("deleted", 0);
        return openAccountMapper.selectByExampleLimitOne(example);
    }

    public void insert(ZpOpenAccount openAccount) {
        openAccount.setAppId(AppIdSecretGenerator.genAppId());
        openAccount.setAppSecret(AppIdSecretGenerator.genSecret());
        openAccount.setCreateTime(new Date());
        openAccount.setUpdateTime(new Date());
        openAccountMapper.insertSelective(openAccount);
    }

    public void update(ZpOpenAccount openAccount) {
        openAccount.setAppId(null);
        openAccount.setAppSecret(null);
        openAccount.setUpdateTime(new Date());
        openAccountMapper.updateByPrimaryKeySelective(openAccount);
    }

    public void delete(Integer id) {
        openAccountMapper.logicDeleteById(id);
    }

    public List<ZpOpenAccount> getList() {
        ZPExample example = new ZPExample(ZpOpenAccount.class);
        example.and().andEqualTo("deleted", 0);
        List<ZpOpenAccount> list = openAccountMapper.selectByExample(example);

        // 批量查出所有关联的协会
        List<Integer> shIds = list.stream()
                .flatMap(account -> account.getShIds().stream())
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, TkChamber> chamberMap = chamberService.getNameByIds(shIds);

        // 填充所有关联协会信息
        for (ZpOpenAccount account : list) {
            List<ZpOpenAccount.ChamberSimpleInfo> chambers = account.getShIds().stream()
                    .map(chamberMap::get)
                    .filter(Objects::nonNull)
                    .map(chamber -> {
                        ZpOpenAccount.ChamberSimpleInfo info = new ZpOpenAccount.ChamberSimpleInfo();
                        info.setId(chamber.getId());
                        info.setName(chamber.getName());
                        return info;
                    })
                    .collect(Collectors.toList());
            account.setChambers(chambers);
        }
        return list;
    }
}
