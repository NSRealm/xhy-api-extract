package com.shy.db.service;

import cn.hutool.json.JSONObject;
import com.shy.db.bo.LaborAgencyImportResult;
import com.shy.db.eleInvoice.dto.pst.LoginTaxBureauParam;
import com.shy.db.entity.XhyInvoiceAgency;
import com.shy.db.entity.XhyInvoiceAgencySetting;
import com.shy.db.entity.XhyInvoiceRegion;
import com.shy.db.entity.XhyUser;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 劳务代开api
 * @createTime 2025年12月18日 10:01:00
 */
public interface InvoiceAgencyService {

    List<String> existFeeName(Integer shId, String keyword);

    Map<String, Object> getFeeListByShId(Integer shId, String keyword, Integer page, Integer size, Boolean onlyLoggedIn);

    String exportFeeListToExcel(Integer shId, String keyword, Boolean onlyLoggedIn);

    LaborAgencyImportResult importFeeListFromExcel(MultipartFile file, Integer shId) throws IOException;

    void addFee(XhyInvoiceAgency invoiceAgency);

    /**
     * 管理端修改代开费用时按当前登录租户校验归属，避免按 id 跨租户修改。
     */
    void updateFee(XhyInvoiceAgency invoiceAgency, Integer shId);

    /**
     * 管理端删除代开费用时按当前登录租户校验归属。
     */
    void deleteFee(Long id, Integer shId);

    Map<String, Object> getFeeListByUserId(Long userId, Long invoiceAgencyId, Integer page, Integer size);

    void assertOwnedByUser(Long id, Long userId);

    XhyInvoiceAgency feeDetail(Long id, Integer shId);

    String loginTaxBureau(LoginTaxBureauParam param) throws Exception;

    List<String> taxBureauRegions();

    JSONObject applyAgency(Long id, String note) throws Exception;

    JSONObject applyAgency(Long id, String note, Integer shId) throws Exception;

    void commitSmsCode(Long userId, String smsCode);

    XhyInvoiceAgencySetting getSettingByShId(Integer shId);

    void saveSetting(XhyInvoiceAgencySetting agencySetting);

    JSONObject confirmInvoice(Long id) throws Exception;

    JSONObject confirmInvoice(Long id, Integer shId) throws Exception;

    JSONObject getCurrentLoginLevel(Long id) throws Exception;

    JSONObject createFaceAuthQrCode(Long id) throws Exception;

    JSONObject verifyFaceAuthQrCode(Long id, String qrcodeId) throws Exception;

    JSONObject getAgencyDetail(Long id) throws Exception;

    JSONObject getAgencyDetail(Long id, Integer shId) throws Exception;

    Boolean getLoginStatus(Long id, Integer shId);

    String getPayCode(Long id) throws Exception;

    String getPayCode(Long id, Integer shId) throws Exception;

    JSONObject getPayResult(Long id) throws Exception;

    JSONObject getPayResult(Long id, Integer shId) throws Exception;

    JSONObject agencyInvoice(Long id) throws Exception;

    JSONObject agencyInvoice(Long id, Integer shId) throws Exception;

    List<XhyInvoiceRegion> taxHappenRegions();

    void syncInvoiceStatusFromHistoryQuery(Long userId);

    /**
     * 管理端按当前登录租户同步指定用户的代开状态，防止用其他租户 userId 触发跨租户刷新。
     */
    void syncInvoiceStatusFromHistoryQuery(Long userId, Integer shId);

    void syncUserAgencyStatusFromHistory(XhyUser xhyUser, List<XhyInvoiceAgency> value, XhyInvoiceAgencySetting agencySetting) throws Exception;

    XhyInvoiceAgency getAgencyInfo(Long id, Integer shId);

    XhyInvoiceAgency getAgencyInfoByUserId(Long userId);

    XhyInvoiceAgency getAgencyInfoByUserId(Long userId, Integer shId);

    void syncTaxLoginStatus(Integer shId);
}
