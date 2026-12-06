package com.shy.db.service.impl;

import com.shy.db.dao.XhyShipAddressMapper;
import com.shy.db.entity.XhyShipAddress;
import com.shy.db.service.ShipAddressService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年05月04日 17:30:00
 */
@Service
public class ShipAddressServiceImpl implements ShipAddressService {

    @Autowired
    private XhyShipAddressMapper addressMapper;

    @Override
    public void add(XhyShipAddress address) {
        addressMapper.insertSelective(address);
    }

    @Override
    public void update(XhyShipAddress address) {
        addressMapper.updateByPrimaryKeySelective(address);
    }

    @Override
    public XhyShipAddress getAddress(Integer addressId) {
        return addressMapper.selectByPrimaryKey(addressId);
    }

    @Override
    public XhyShipAddress getAddress(Integer addressId, Integer shId) {
        if (addressId == null || shId == null) {
            return null;
        }
        return addressMapper.selectByPrimaryKeyWithTenant(addressId, shId);
    }

    @Override
    public void addOrUpdate(XhyShipAddress address, Long userId, Integer shId) {
        Date now = new Date();
        if (address.getId() == null) {
            address.setUserId(userId);
            address.setShId(shId);
            address.setCreateTime(now);
            address.setUpdateTime(now);
            add(address);
        } else {
            address.setUpdateTime(now);
            update(address);
        }
    }

    @Override
    public Map<Integer, XhyShipAddress> getByIds(List<Integer> addressIds) {
        if (addressIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyShipAddress.class);
        example.or().andIn("id", addressIds);
        return addressMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyShipAddress::getId, e -> e));
    }
}
