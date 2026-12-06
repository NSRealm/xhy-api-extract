package com.shy.db.service.impl;

import com.shy.common.util.AssertUtils;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.spi.order.PayChamberConfigProvider;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 支付核心所需商会配置 SPI 实现：appid 取自 zp_chamber，发票抬头校验开关取自商会全局配置。
 * 实现放在 chamber 域内，order 域经 SPI 调用，保持「支付核心不反向依赖商会配置域」。
 */
@Service
public class PayChamberConfigProviderImpl implements PayChamberConfigProvider {

    @Resource
    private TkChamberMapper chamberMapper;

    @Resource
    private ChamberConfigService chamberConfigService;

    @Override
    public String getAppId(Integer shId) {
        // 商会记录缺失时返回 null 兜底（原逻辑在此处会 NPE，显式兜底更安全）
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        return chamber == null ? null : chamber.getAppid();
    }

    @Override
    public boolean isInvoiceHeaderCheckEnabled(Integer shId) {
        // 与调用方原逻辑保持一致：配置缺失直接报参数错误
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        AssertUtils.error(globalConfig == null, "参数错误！");
        return globalConfig.getInvoiceHeaderCheck();
    }
}
