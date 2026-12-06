package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyPeriodicalListMapper;
import com.shy.db.entity.XhyPeriodicalList;
import com.shy.db.service.PeriodicalListService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class PeriodicalListServiceImpl implements PeriodicalListService {

    @Resource
    private XhyPeriodicalListMapper periodicalListMapper;

    @Override
    public void saveOrUpdate(XhyPeriodicalList periodicalList){
        if(periodicalList.getId() == null){
            periodicalListMapper.insertSelective(periodicalList);
        }else{
            // 编辑前按 id + 登录租户校验归属
            XhyPeriodicalList exist = periodicalListMapper.selectByPrimaryKeyWithTenant(
                    periodicalList.getId(), periodicalList.getShId());
            if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
                throw new ValidateException("未找到期刊配置！");
            }
            periodicalListMapper.updateByPrimaryKeySelective(periodicalList);
        }
    }

    @Override
    public void delete(Long id, Integer shId) {
        // 删除前按 id + 登录租户校验归属
        XhyPeriodicalList exist = periodicalListMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("未找到期刊配置！");
        }
        periodicalListMapper.logicDeleteById(id);
    }

    @Override
    public XhyPeriodicalList getDetail(Integer shId) {
        ZPExample example = new ZPExample(XhyPeriodicalList.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return periodicalListMapper.selectByExampleLimitOne(example);
    }

}
