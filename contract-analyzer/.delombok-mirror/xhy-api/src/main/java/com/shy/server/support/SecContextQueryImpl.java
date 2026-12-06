package com.shy.server.support;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.LoginBo;
import com.shy.common.itfc.SecContextQuery;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.ChamberService;
import com.shy.db.service.LoginService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 安全校验上下文本地查询实现：xhy-api 自身持有用户登录与租户表，直接查库。
 * 实体与对外 BO 字段同名，用属性拷贝转换，保持与 Feign 反序列化后的结构一致。
 */
@Component
public class SecContextQueryImpl implements SecContextQuery {

    @Resource
    private LoginService loginService;
    @Resource
    private ChamberService chamberService;

    @Override
    public LoginBo findLogin(Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        return login == null ? null : BeanUtil.copyProperties(login, LoginBo.class);
    }

    @Override
    public ChamberBo getChamber(Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        return chamber == null ? null : BeanUtil.copyProperties(chamber, ChamberBo.class);
    }
}
