package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyFeeMapper;
import com.shy.db.dao.XhyFeeTypeMapper;
import com.shy.db.entity.XhyFee;
import com.shy.db.entity.XhyFeeType;
import com.shy.db.service.XhyFeeService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 服务费用api
 * @createTime 2023年08月29日 17:33:00
 */
@Service
public class XhyFeeServiceImpl implements XhyFeeService {

    @Autowired
    private XhyFeeTypeMapper feeTypeMapper;
    @Autowired
    private XhyFeeMapper feeMapper;

    @Override
    public Map<String, Object> getFeeList(Integer shId, Integer feeType, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyFee.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);

        if (feeType != null) {
            criteria.andEqualTo("feeType", feeType);
        }
        List<XhyFee> fees = feeMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>();
        map.put("list", fees);
        map.put("total", ((int) PageInfo.of(fees).getTotal()));

        return map;
    }

    @Override
    public List<XhyFeeType> getFeeTypes(Integer shId) {
        ZPExample example = new ZPExample(XhyFeeType.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return feeTypeMapper.selectByExample(example);
    }

    @Override
    public void deleteFee(Integer feeId) {
        feeMapper.logicDeleteById(feeId);
    }

    @Override
    public void deleteFee(Integer feeId, Integer shId) {
        // 管理端删除前先确认费用归属
        requireFee(feeId, shId);
        deleteFee(feeId);
    }

    @Override
    public void createFee(XhyFee fee) {
        // 费用类型必须属于同一租户，避免把费用挂到其他协会的类型下
        if (fee.getFeeType() != null && fee.getShId() != null) {
            requireFeeType(fee.getFeeType(), fee.getShId());
        }
        fee.setCreateTime(new Date());
        fee.setUpdateTime(new Date());
        feeMapper.insertSelective(fee);
    }

    @Override
    public void updateFee(XhyFee fee) {
        // 修改费用类型时同样校验新类型归属
        if (fee.getFeeType() != null && fee.getShId() != null) {
            requireFeeType(fee.getFeeType(), fee.getShId());
        }
        fee.setUpdateTime(new Date());
        feeMapper.updateByPrimaryKeySelective(fee);
    }

    @Override
    public void updateFee(XhyFee fee, Integer shId) {
        requireFee(fee.getId(), shId);
        fee.setShId(shId);
        updateFee(fee);
    }

    @Override
    public void deleteFeeType(Integer feeTypeId) {
        feeTypeMapper.logicDeleteById(feeTypeId);
    }

    @Override
    public void deleteFeeType(Integer feeTypeId, Integer shId) {
        // 管理端删除前先确认费用类型归属
        requireFeeType(feeTypeId, shId);
        deleteFeeType(feeTypeId);
    }

    @Override
    public void createFeeType(XhyFeeType feeType) {
        feeType.setCreateTime(new Date());
        feeType.setUpdateTime(new Date());
        feeTypeMapper.insertSelective(feeType);
    }

    @Override
    public void updateFeeType(XhyFeeType feeType) {
        feeType.setUpdateTime(new Date());
        feeTypeMapper.updateByPrimaryKeySelective(feeType);
    }

    @Override
    public void updateFeeType(XhyFeeType feeType, Integer shId) {
        requireFeeType(feeType.getId(), shId);
        feeType.setShId(shId);
        updateFeeType(feeType);
    }

    /**
     * 校验费用属于当前租户且未删除
     */
    private XhyFee requireFee(Integer feeId, Integer shId) {
        XhyFee fee = feeMapper.selectByPrimaryKeyWithTenant(feeId, shId);
        if (fee == null || Boolean.TRUE.equals(fee.getDeleted())) {
            throw new ValidateException("费用不存在！");
        }
        return fee;
    }

    /**
     * 校验费用类型属于当前租户且未删除
     */
    private XhyFeeType requireFeeType(Integer feeTypeId, Integer shId) {
        XhyFeeType feeType = feeTypeMapper.selectByPrimaryKeyWithTenant(feeTypeId, shId);
        if (feeType == null || Boolean.TRUE.equals(feeType.getDeleted())) {
            throw new ValidateException("费用类型不存在！");
        }
        return feeType;
    }

}
