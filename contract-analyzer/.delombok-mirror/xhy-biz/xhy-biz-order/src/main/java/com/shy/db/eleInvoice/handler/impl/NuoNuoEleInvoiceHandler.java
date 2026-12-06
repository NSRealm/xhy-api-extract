package com.shy.db.eleInvoice.handler.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ZxingUtil;
import com.shy.db.eleInvoice.annotation.EleInvoiceType;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.eleInvoice.dto.nuoNuo.InvoiceCommitDto;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.FavouredPolicyItem;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.dto.pst.RedPunchResult;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.eleInvoice.util.NuoNuoEleInvoiceUtil;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.EleInvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;

/**
 * @author lxl
 * @Description 航天诺诺自动开票处理器
 * @createTime 2024年09月09日 11:11:00
 */
@Component
@EleInvoiceType(EleInvoiceType.EleInvoiceTypeEnum.NUO_NUO)
public class NuoNuoEleInvoiceHandler implements EleInvoiceHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NuoNuoEleInvoiceHandler.class);
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public XhyEleInvoiceInfo getInvoiceData(Integer shId) {
        return eleInvoiceService.getByShId(shId);
    }

    @Override
    public String getRedirectUrl(Integer shId) {
        return NuoNuoEleInvoiceUtil.getAuthUrl(shId);
    }

    @Override
    public void callBack(Integer shId, String code, String taxNum) {
        XhyEleInvoiceInfo invoiceData = getInvoiceData(shId);
        invoiceData.setTaxNo(taxNum);
        NuoNuoEleInvoiceUtil.auth(invoiceData, code);
        eleInvoiceService.updateById(invoiceData);
    }

    @Override
    public List<AppIdVo> getAppIdList(Integer shId, Boolean refresh, Long adminId) {
        return Collections.emptyList();
    }

    @Override
    public Object getProductCodeTree(Integer shId) {
        return redisUtil.get(Constants.INVOICE_PRODUCT_TREE);
    }

    @Override
    public String preview(Integer shId, String billNumber) {
        XhyEleInvoiceInfo invoiceData = getInvoiceData(shId);
        return NuoNuoEleInvoiceUtil.getInvoiceDetail(Collections.singletonList(billNumber), invoiceData, "pdfUrl");
    }

    @Override
    public void commitData(Integer shId, ArInvoicePreReceiveDto arInvoicePreReceiveVoList) {
        // 票面单行文本里的换行会被税局接口整张驳回且页面上看不出来，提交前统一清洗；备注保留换行
        arInvoicePreReceiveVoList.stripLineBreaks();
        XhyEleInvoiceInfo invoiceData = getInvoiceData(shId);
        arInvoicePreReceiveVoList.getArInvoiceDetails().forEach(e -> {
            e.setPreferPolicySign(invoiceData.getSpecialInfo().getPreferPolicySign());
            e.setPreferPolicyName(invoiceData.getSpecialInfo().getPreferPolicyName());
        });
        InvoiceCommitDto invoiceCommitDto = arInvoicePreReceiveVoList.trans2InvoiceCommitDto();
        invoiceCommitDto.setSalerTaxNum(invoiceData.getTaxNo());
        NuoNuoEleInvoiceUtil.commitDate(invoiceCommitDto, invoiceData);
    }

    @Override
    public InvoiceConfirmResult invoiceConfirm(Integer shId, String billNumber) {
        XhyEleInvoiceInfo invoiceData = getInvoiceData(shId);
        String pictureUrl = NuoNuoEleInvoiceUtil.getInvoiceDetail(Collections.singletonList(billNumber), invoiceData, "pictureUrl");
        if (pictureUrl == null) {
            throw new ValidateException("未找到发票信息");
        }
        if (!pictureUrl.startsWith("http")) {
            pictureUrl = "https://" + pictureUrl;
        }
        byte[] bytes = ZxingUtil.encode(pictureUrl, 260, 300, "收票二维码\n请使用手机浏览器、微信、支付宝扫码查看下载");
        String cosUrl = cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
        return new InvoiceConfirmResult(cosUrl, null, InvoiceStatusEnum.FINISHED.getInvoiceStatus(), null, null);
    }

    @Override
    public RedPunchResult redPunch(Integer shId, String billNumber, String invoiceHeader, String appId) {
        // 诺诺无开票设备概念，appId 忽略；诺诺为同步红冲，接口返回即视为红冲完成（失败会抛异常）
        XhyEleInvoiceInfo invoiceData = getInvoiceData(shId);
        NuoNuoEleInvoiceUtil.redPunch(invoiceData, invoiceHeader);
        return RedPunchResult.success(null);
    }

    @Override
    public List<FavouredPolicyItem> getFavouredPolicy(Integer shId) {
        return FavouredPolicyItem.getNuoNuoPolicies();
    }

    /**
     * 从第三方平台同步开票状态及信息
     */
    @Override
    public InvoiceConfirmResult syncInvoiceData(Integer shId, String billNumber) {
        throw new ValidateException("该功能暂不支持");
    }

    @Override
    public void checkLoginStatus(XhyEleInvoiceInfo eleInvoiceInfo, String appId) {
    }
}
