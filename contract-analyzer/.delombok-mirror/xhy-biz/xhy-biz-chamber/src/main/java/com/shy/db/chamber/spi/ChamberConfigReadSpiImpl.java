package com.shy.db.chamber.spi;

import com.shy.common.bo.GlobalConfigBo;
import com.shy.db.dao.XhyGlobalConfigMapper;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChamberConfigReadSpiImpl implements ChamberConfigReadSpi {

    @Autowired
    private XhyGlobalConfigMapper xhyGlobalConfigMapper;

    @Override
    public GlobalConfigBo getGlobalConfig(Integer shId) {
        if (shId == null) {
            return null;
        }
        XhyGlobalConfig globalConfig = xhyGlobalConfigMapper.selectByPrimaryKey(shId);
        if (globalConfig == null) {
            return null;
        }
        GlobalConfigBo bo = new GlobalConfigBo();
        BeanUtils.copyProperties(globalConfig, bo);
        return bo;
    }
}
