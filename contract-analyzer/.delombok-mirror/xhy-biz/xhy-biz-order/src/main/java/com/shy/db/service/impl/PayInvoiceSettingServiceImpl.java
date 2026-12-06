package com.shy.db.service.impl;

import com.shy.common.enums.Constants;
import com.shy.common.util.FunctionUtils;
import com.shy.db.dao.ZpPayInvoiceSettingMapper;
import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.util.InvoiceNameUtils;
import com.shy.db.service.PayInvoiceSettingService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PayInvoiceSettingServiceImpl implements PayInvoiceSettingService {

    @Autowired
    private ZpPayInvoiceSettingMapper settingMapper;

    @Override
    public ZpPayInvoiceSetting getDetail(Integer shId, Long subjectId, Integer type) {
        Integer queryType = getQueryType(type);
        ZpPayInvoiceSetting setting = getPayInvoiceSetting(shId, subjectId, queryType);
        if (setting == null) {
            setting = getDefaultSetting(shId, subjectId, queryType);
        }
        return setting;
    }

    @Override
    public ZpPayInvoiceSetting getClientDetail(Integer shId, Long subjectId, Integer type) {
        ZpPayInvoiceSetting setting = getDetail(shId, subjectId, type);
        InvoiceNameUtils.fillClientInvoiceNames(setting);
        return setting;
    }

    @Override
    public ZpPayInvoiceSetting getPayInvoiceSetting(Integer shId, Long subjectId, Integer type) {
        Integer queryType = getQueryType(type);
        ZPExample example = new ZPExample(ZpPayInvoiceSetting.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("subjectId", subjectId).andEqualTo("type", queryType);
        return settingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void saveSetting(ZpPayInvoiceSetting setting) {
        setting.setInvoiceName(InvoiceNameUtils.normalizeInvoiceName(setting.getInvoiceName()));
        ZpPayInvoiceSetting exist = getPayInvoiceSetting(setting.getShId(), setting.getSubjectId(), setting.getType());
        setting.setUpdateTime(new Date());
        if (exist == null) {
            setting.setCreateTime(new Date());
            settingMapper.insertSelective(setting);
        } else {
            setting.setId(exist.getId());
            settingMapper.updateByPrimaryKeySelective(setting);
            // selective 跳过 null，关闭单位优惠时单独置空
            if (setting.getCompanyDiscount() == null) {
                settingMapper.clearCompanyDiscount(exist.getId());
            }
        }
    }

    @Override
    public Map<Long, ZpPayInvoiceSetting> getPayInvoiceSettingBySubjectIds(Integer shId, List<Long> subjectIds, Integer orderType) {
        Integer queryType = getQueryType(orderType);
        ZPExample example = new ZPExample(ZpPayInvoiceSetting.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("subjectId", subjectIds).andEqualTo("type", queryType);
        List<ZpPayInvoiceSetting> payInvoiceSettings = settingMapper.selectByExample(example);
        return payInvoiceSettings.stream().collect(Collectors.toMap(ZpPayInvoiceSetting::getSubjectId, Function.identity(), FunctionUtils.mapMerge()));
    }

    private Integer getQueryType(Integer type) {
        if (OrderTypeEnum.MEMBER_APPLY.getOrderType() == type) {
            return OrderTypeEnum.MEMBER_FEE.getOrderType();
        }
        return type;
    }

    private ZpPayInvoiceSetting getDefaultSetting(Integer shId, Long subjectId, Integer type) {
        ZpPayInvoiceSetting setting = new ZpPayInvoiceSetting();
        setting.setShId(shId);
        setting.setCanInvoice(0);
        setting.setEnableSpecialTicket(false);
        setting.setOfflinePay(true);
        setting.setB2bPayOnly(false);
        setting.setPayAccountId(-1);
        setting.setAllowDeferPay(false);
        setting.setType(type);
        setting.setSubjectId(subjectId);
        setting.setCreateTime(new Date());
        setting.setUpdateTime(new Date());
        return setting;
    }
}
