package com.shy.db.order.spi;

import com.shy.db.entity.XhyShipAddress;
import com.shy.db.service.ShipAddressService;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.spi.order.ShipAddressSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ShipAddressSpiImpl implements ShipAddressSpi {

    @Resource
    private ShipAddressService shipAddressService;

    @Override
    public void addOrUpdate(ShipAddressCmd cmd, Long userId, Integer shId) {
        XhyShipAddress address = new XhyShipAddress();
        address.setId(cmd.getId());
        address.setUsername(cmd.getUsername());
        address.setMobile(cmd.getMobile());
        address.setAddress(cmd.getAddress());
        shipAddressService.addOrUpdate(address, userId, shId);
        cmd.setId(address.getId());
    }
}
