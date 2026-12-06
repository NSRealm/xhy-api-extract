package com.shy.db.service;

import com.shy.db.entity.XhyShipAddress;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 收货地址service
 * @createTime 2023年05月04日 17:26:00
 */
public interface ShipAddressService {

    /**
     * 新增收货地址
     */
    void add(XhyShipAddress address);

    /**
     * 编辑收货地址
     */
    void update(XhyShipAddress address);

    /**
     * 查询收货地址
     *
     * @return
     */
    XhyShipAddress getAddress(Integer addressId);

    /**
     * 管理端按当前租户取收货地址，避免按 id 跨租户读取。
     */
    XhyShipAddress getAddress(Integer addressId, Integer shId);

    void addOrUpdate(XhyShipAddress address, Long userId, Integer shId);

    Map<Integer,XhyShipAddress> getByIds(List<Integer> addressIds);
}
