package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.dao.ZpChamberResourceDemandMapper;
import com.shy.db.dao.ZpChamberResourceSupplyMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpChamberResourceDemand;
import com.shy.db.entity.ZpChamberResourceSupply;
import com.shy.db.service.ChamberResourceService;
import com.shy.db.service.ChamberService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/6
 */
@Service
public class ChamberResourceServiceImpl implements ChamberResourceService {

    @Autowired
    private ZpChamberResourceDemandMapper demandMapper;
    @Autowired
    private ZpChamberResourceSupplyMapper supplyMapper;
    @Autowired
    private ChamberService chamberService;

    @Override
    public List<ZpChamberResourceDemand> getList(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpChamberResourceDemand.class);
        Example.Criteria criteria = example.or().andEqualTo("closed", 0).andEqualTo("deleted", 0);
        criteria.andCondition("(supply_sh_id = 0 or sh_id = " + shId + " or supply_sh_id = " + shId + ")");
        example.setOrderByClause("create_time desc");
        return demandMapper.selectByExample(example);
    }

    @Override
    public ZpChamberResourceDemand getDemandDetail(Integer id, Integer shId) {
        ZpChamberResourceDemand demand = demandMapper.selectByPrimaryKey(id);
        ZpChamberResourceSupply supply = getSupplyByDemandIdAndShId(id, null);
        ZpChamberResourceSupply hasSupply = getSupplyByDemandIdAndShId(id, shId);
        demand.setHasHelp(supply != null);
        demand.setHasSupply(hasSupply != null);
        return demand;
    }

    @Override
    public void createDemand(ZpChamberResourceDemand demand) {
        demand.setCreateTime(new Date());
        demand.setUpdateTime(new Date());
        demandMapper.insertSelective(demand);
    }

    @Override
    public void updateDemand(ZpChamberResourceDemand demand) {
        demand.setUpdateTime(new Date());
        demandMapper.updateByPrimaryKeySelective(demand);
    }

    @Override
    public void supplyHelp(Integer id, Integer shId, XhyPrincipal principal) {
        ZpChamberResourceSupply supply = getSupplyByDemandIdAndShId(id, shId);
        if (supply == null) {
            TkChamber chamber = chamberService.findById(shId);

            supply = new ZpChamberResourceSupply();
            supply.setShId(shId);
            supply.setCreateTime(new Date());
            supply.setUpdateTime(new Date());
            supply.setDemandId(id);
            supply.setSource(chamber.getName());
            supply.setContactMobile(principal.getMobile());
            supply.setContactName(principal.getUsername());

            supplyMapper.insertSelective(supply);
        } else {
            supply.setUpdateTime(new Date());
            supplyMapper.updateByPrimaryKeySelective(supply);
        }
    }

    @Override
    public List<ZpChamberResourceSupply> getSupplyList(Integer id, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpChamberResourceSupply.class);
        example.or().andEqualTo("demandId", id);
        return supplyMapper.selectByExample(example);
    }

    @Override
    public void closeDemand(Integer id, Integer shId) {
        ZpChamberResourceDemand demand = demandMapper.selectByPrimaryKey(id);
        if (demand == null || !demand.getShId().equals(shId)) {
            throw new ValidateException("这不是您发布的求助，无法关闭！");
        }
        demand.setClosed(true);
        demand.setUpdateTime(new Date());
        demandMapper.updateByPrimaryKeySelective(demand);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptHelp(Integer supplyId, Integer demandId, Boolean accept) {
        ZpChamberResourceSupply supply = supplyMapper.selectByPrimaryKey(supplyId);
        supply.setChosen(accept);
        supplyMapper.updateByPrimaryKeySelective(supply);

        ZpChamberResourceDemand demand = new ZpChamberResourceDemand();
        demand.setSupplyShId(accept ? supply.getShId() : 0);
        demand.setUpdateTime(new Date());
        demandMapper.updateByPrimaryKeySelective(demand);
    }

    private ZpChamberResourceSupply getSupplyByDemandIdAndShId(Integer id, Integer shId) {
        ZPExample example = new ZPExample(ZpChamberResourceSupply.class);
        Example.Criteria criteria = example.or().andEqualTo("demandId", id);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return supplyMapper.selectByExampleLimitOne(example);
    }

}
