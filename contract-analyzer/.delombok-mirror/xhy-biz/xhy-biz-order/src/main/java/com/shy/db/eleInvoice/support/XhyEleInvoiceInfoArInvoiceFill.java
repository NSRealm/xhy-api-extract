package com.shy.db.eleInvoice.support;

import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.SpecialInfo;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.entity.XhyEleInvoiceInfo;
import org.apache.commons.lang3.StringUtils;

/**
 * 将 {@link XhyEleInvoiceInfo} 中的销方与设备信息写入票税通预开票请求 DTO（原实体方法逻辑，避免 xhy-db-order 对 xhy-db 的 Maven 循环依赖）。
 */
public final class XhyEleInvoiceInfoArInvoiceFill {

    private XhyEleInvoiceInfoArInvoiceFill() {
    }

    public static void apply(ArInvoicePreReceiveDto arInvoicePreReceiveDto, XhyEleInvoiceInfo eleInvoiceInfo) {
        SpecialInfo specialInfo = eleInvoiceInfo.getSpecialInfo();
        if (specialInfo == null) {
            return;
        }
        AppIdVo appIdVo = specialInfo.clerk(eleInvoiceInfo.getClerk());
        if (appIdVo != null) {
            arInvoicePreReceiveDto.setAppid(appIdVo.getJAppId());
            arInvoicePreReceiveDto.setTaxdiscCode(appIdVo.getPlx());
        }
        arInvoicePreReceiveDto.setSellerName(eleInvoiceInfo.getTaxName());
        arInvoicePreReceiveDto.setSellerTaxno(eleInvoiceInfo.getTaxNo());
        arInvoicePreReceiveDto.setTaxNo(eleInvoiceInfo.getTaxNo());
        arInvoicePreReceiveDto.setPayee(specialInfo.getPayee());
        arInvoicePreReceiveDto.setMaker(specialInfo.getMaker());
        // 票税通：开票人（maker）应为所选设备对应的办税人（bsryxm），接口返回该字段时优先于配置值；
        // 兼容旧设备缓存（无 bsryxm）或非票税通平台（无设备/无办税人），回退配置值
        if (appIdVo != null && StringUtils.isNotBlank(appIdVo.getBsryxm())) {
            arInvoicePreReceiveDto.setMaker(appIdVo.getBsryxm());
        }
        arInvoicePreReceiveDto.setReviewer(specialInfo.getReviewer());
        arInvoicePreReceiveDto.setXhdwdh(specialInfo.getSellerPhone());
        arInvoicePreReceiveDto.setXhdwdz(specialInfo.getSellerAddr());
        arInvoicePreReceiveDto.setXhdwzh(specialInfo.getSellerBankNo());
        arInvoicePreReceiveDto.setXhdwyh(specialInfo.getSellerBank());
    }
}
