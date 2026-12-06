package com.shy.db.eleInvoice.util;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.enums.Constants;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.UUIDGen;
import com.shy.db.eleInvoice.dto.nuoNuo.InvoiceCommitDto;
import com.shy.db.entity.XhyEleInvoiceInfo;
import nuonuo.open.sdk.NNOpenSDK;
import java.io.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author lxl
 * @Description 航天诺诺自动开票工具类
 * @createTime 2023年11月02日 16:01:00
 */
public class NuoNuoEleInvoiceUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NuoNuoEleInvoiceUtil.class);
    private static final String APP_KEY = "27306827";
    private static final String APP_SECRET = "REDACTED";
    private static final String BASE_URL = "https://sdk.nuonuo.com/open/v1/services";
    private static final String REDIRECT_URL = "https://www.shanghuiyi.com/admin/eleInvoice/callBack";
    private static final String REDIRECT_URL_DEP = "https://www.zhipingtech.net//admin/eleInvoice/callBack";

    public static String getAuthUrl(Integer shId) {
        String redirectUrl = Constants.isProd() ? REDIRECT_URL : REDIRECT_URL_DEP;
        return "https://open.nuonuo.com/authorize?appKey=" + APP_KEY + "&response_type=code&redirect_uri=" + redirectUrl + "&state=" + shId;
    }

    public static void auth(XhyEleInvoiceInfo invoiceData, String code) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String accessToken = sdk.getISVToken(APP_KEY, APP_SECRET, code, invoiceData.getTaxNo(), REDIRECT_URL);
        log.error("诺诺开票授权结果：{}", accessToken);
        JSONObject jsonObject = JSONObject.parseObject(accessToken);
        invoiceData.setAccessToken(jsonObject.getString("access_token"));
    }

    public static void commitDate(InvoiceCommitDto commitDto, XhyEleInvoiceInfo invoiceData) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String method = "nuonuo.OpeMplatform.requestBillingNew";
        JSONObject content = new JSONObject();
        content.put("order", commitDto);
        log.info("诺诺发票提交参数：{}", JsonUtils.objectToJson(commitDto));
        String res = sdk.sendPostSyncRequest(BASE_URL, UUIDGen.getUUID(), APP_KEY, APP_SECRET, invoiceData.getAccessToken(), invoiceData.getTaxNo(), method, content.toJSONString());
        JSONObject data = JSON.parseObject(res);
        log.info("订单id:{},诺诺发票提交结果：{}", commitDto.getOrderNo(), data);
        if (!"E0000".equals(data.getString("code"))) {
            throw new ValidateException(data.getString("describe"));
        }
    }

    private static void deleteInvoice(String orderNo, XhyEleInvoiceInfo invoiceData) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String method = "nuonuo.OpeMplatform.delInvoice";
        JSONObject content = new JSONObject();
        content.put("saleTaxnum", invoiceData.getTaxNo());
        content.put("orderNo", orderNo);
        String res = sdk.sendPostSyncRequest(BASE_URL, UUIDGen.getUUID(), APP_KEY, APP_SECRET, invoiceData.getAccessToken(), invoiceData.getTaxNo(), method, content.toJSONString());
        JSONObject data = JSON.parseObject(res);
        if (!"E0000".equals(data.getString("code"))) {
            throw new ValidateException(data.getString("describe"));
        }
    }

    public static String getInvoiceDetail(List<String> orderNos, XhyEleInvoiceInfo invoiceData, String fieldName) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String method = "nuonuo.OpeMplatform.queryInvoiceResult";
        JSONObject content = new JSONObject();
        content.put("orderNos", orderNos);
        String res = sdk.sendPostSyncRequest(BASE_URL, UUIDGen.getUUID(), APP_KEY, APP_SECRET, invoiceData.getAccessToken(), invoiceData.getTaxNo(), method, content.toJSONString());
        JSONObject data = JSON.parseObject(res);
        log.info("诺诺发票查询结果：{}", res);
        if ("E0000".equals(data.getString("code"))) {
            JSONObject result = data.getJSONArray("result").getJSONObject(0);
            String status = result.getString("status");
            if ("2".equals(status)) {
                return result.getString(fieldName);
            } else if ("22".equals(status)) {
                try {
                    deleteInvoice(orderNos.get(0), invoiceData);
                } catch (Exception e) {
                    log.error("诺诺删除发票失败：{}", e.getMessage());
                }
                throw new ValidateException("开票失败，失败原因：{}", result.getString("failCause"));
            } else {
                return null;
            }
        } else {
            throw new ValidateException(data.getString("describe"));
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader fileReader = new BufferedReader(new FileReader("example.txt"));
        BufferedWriter writer = new BufferedWriter(new FileWriter("sql.txt"));
        fileReader.lines().forEach(line -> {
            String pictureUrl;
            try {
                pictureUrl = getInvoiceDetail(Collections.singletonList(line), "4fe4bf70a05e2fd2c957ff1lugbs1afi", "51100000500003152X", "pictureUrl");
                String s = "https://" + pictureUrl;
                writer.write("update zp_invoice_record set download_url = \'" + s + "\' where id = (SELECT invoice_id from zp_pay_notify where out_trade_no = \'" + line + "\'); ");
                writer.newLine();
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
        fileReader.close();
        writer.close();
    }

    public static String getInvoiceDetail(List<String> orderNos, String accessToken, String taxNo, String fieldName) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String method = "nuonuo.OpeMplatform.queryInvoiceResult";
        JSONObject content = new JSONObject();
        content.put("orderNos", orderNos);
        String res = sdk.sendPostSyncRequest(BASE_URL, UUIDGen.getUUID(), APP_KEY, APP_SECRET, accessToken, taxNo, method, content.toJSONString());
        JSONObject data = JSON.parseObject(res);
        if ("E0000".equals(data.getString("code"))) {
            JSONArray result = data.getJSONArray("result");
            for (Object object : result) {
                JSONObject item = (JSONObject) object;
                String status = item.getString("status");
                if ("2".equals(status)) {
                    return item.getString(fieldName);
                } else if ("22".equals(status)) {
                    throw new ValidateException("开票失败，失败原因：{}", item.getString("failCause"));
                } else {
                    return null;
                }
            }
        } else {
            throw new ValidateException(data.getString("describe"));
        }
        return null;
    }

    public static String redPunch(XhyEleInvoiceInfo invoiceData, String buyerName) {
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String method = "nuonuo.OpeMplatform.saveInvoiceRedConfirm";
        JSONObject content = new JSONObject();
        content.put("blueInvoiceLine", "pc");
        content.put("applySource", "0");
        content.put("redReason", "2");
        content.put("sellerTaxNo", invoiceData.getTaxNo());
        content.put("sellerName", invoiceData.getTaxName());
        content.put("buyerName", buyerName);
        String res = sdk.sendPostSyncRequest(BASE_URL, UUIDGen.getUUID(), APP_KEY, APP_SECRET, invoiceData.getAccessToken(), invoiceData.getTaxNo(), method, content.toJSONString());
        JSONObject data = JSON.parseObject(res);
        log.info("诺诺提交冲红结果：{}", res);
        if ("E0000".equals(data.getString("code"))) {
            return data.getString("result");
        } else {
            throw new ValidateException(data.getString("describe"));
        }
    }
}
