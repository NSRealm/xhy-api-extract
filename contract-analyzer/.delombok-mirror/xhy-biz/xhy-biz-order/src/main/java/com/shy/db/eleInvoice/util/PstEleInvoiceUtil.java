package com.shy.db.eleInvoice.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.*;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.shy.common.exception.BizException;
import com.shy.common.util.Base64FileUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RequestContextUtil;
import com.shy.db.eleInvoice.dto.*;
import com.shy.db.eleInvoice.dto.pst.*;
import com.shy.db.eleInvoice.exception.EleInvoiceApiException;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.entity.XhyInvoiceAgency;
import com.shy.db.entity.XhyInvoiceAgencySetting;
import com.shy.db.entity.XhyUser;
import org.apache.commons.lang3.StringUtils;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 票税通自动开票工具类
 * @createTime 2024年08月13日 18:40:00
 */
public class PstEleInvoiceUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PstEleInvoiceUtil.class);
    private static final String BASE_URL = "https://cube-inv.jcsk100.com/api";
    /**
     * 劳务代开
     */
    private static final String AGENCY_URL = "https://roc-vip.jcsk100.com/external/api";
    private static final String AGENCY_APP_KEY = "940ce059fe4df66cebbd7cb5c34f3699";
    private static final String AGENCY_APP_SECRET = "b95b97f30ece7bb9";
    /**
     * 电子税务局api地址
     */
    private static final String TAX_BUREAU_URL = "https://qd-login-tx.jcsk100.com";
    public static final String REDIRECT_URL = "https://cube-inv.jcsk100.com/#/ar/arInvoice?";
    /**
     * 获取金财数科token需要的权限验证
     */
    public static final String AUTHORIZATION = "Basic bWFnaWNjdWJlX2ludm9pY2U6bWFnaWNjdWJlX2ludm9pY2Vfc2VjcmV0";
    /**
     * PST 建连超时（毫秒）：统一 5s。现状是四个调用入口一个超时都没设（Hutool 全局默认 timeout=-1＝永不超时），
     * 第三方"连上了但不响应"会静默占死线程（批量开票确认线程池 6 个线程被占满后轮询任务直接停摆）。
     */
    private static final int CONNECT_TIMEOUT_MS = 5000;
    /**
     * 登录类（token 获取/刷新、税局登录）读超时（毫秒）：失败要快速回退到账号密码重登
     */
    private static final int READ_TIMEOUT_LOGIN_MS = 10000;
    /**
     * 查询类（发票/待开/设备/登录态/字典/商品编码）读超时（毫秒）：纯读接口，超时交由下一轮重试
     */
    private static final int READ_TIMEOUT_QUERY_MS = 10000;
    /**
     * 写动作（提交待开/发票开具/一键红冲/删除待开/代开请求）读超时（毫秒）：
     * 开票动作本身要几秒到十几秒，给足余量；客户端超时≠第三方没执行，上层一律按"结果未知"处理
     */
    private static final int READ_TIMEOUT_WRITE_MS = 30000;
    /**
     * 一键全额红冲读超时（毫秒）：该接口内部是「红冲 → 上传 → 同步」三段式调用，
     * 实测 30s 不够——30s 超时后票税通其实已经冲红成功，故单独放宽到 60s
     */
    private static final int READ_TIMEOUT_RED_PUNCH_MS = 60000;
    /**
     * 发票查询单页条数：同一订单可能有蓝票+红票多条（重开/红冲），取 1 条会判定错票况
     */
    private static final int INVOICE_QUERY_SIZE = 20;
    /**
     * 待开查询单页条数：接口只支持 bill_number_like 模糊查询，多拉一些便于应用层精确过滤
     */
    private static final int INVOICE_PRE_QUERY_SIZE = 50;
    /**
     * 发票开票类型：1 红票（0 蓝票）
     */
    private static final int INVOICE_MAKE_TYPE_RED = 1;
    /**
     * 发票状态：1 作废（0 正常 / 2 被红冲）
     */
    private static final int INVOICE_STATUS_VOID = 1;
    /**
     * 发票状态：2 被红冲（0 正常 / 1 作废）
     */
    private static final int INVOICE_STATUS_RED = 2;
    /**
     * 红冲标志：1 已红冲（0 正常）
     */
    private static final int INVOICE_RED_YES = 1;
    /**
     * 开票状态：1 已开（0 未开 / 2 开具失败 / 3 开具中 / 4 开具异常 / 5 填开失败）
     */
    private static final int INVOICE_MAKE_STATUS_DONE = 1;
    /**
     * 开票状态：3 开具中（文档《14.销项待开票删除接口》：开具中的待开发票不可删除）
     */
    private static final int INVOICE_MAKE_STATUS_ISSUING = 3;
    /**
     * 一键全额红冲原因固定值：2 开票有误（文档 1 销货退回 / 2 开票有误 / 3 服务终止 / 4 销售折让；本批不做用户可选）
     */
    private static final String RED_PUNCH_REASON = "2";

    private static String getTokenUrl(XhyEleInvoiceInfo eleInvoice) {
        // 原代码 token? 后又拼 ?tenantId= 得到双问号畸形 URL，这里去掉多余 ? 还原成合法查询串
        return BASE_URL + "/cube-auth/oauth/token?" + "tenantId=" + eleInvoice.getTenantId() + "&username=" + eleInvoice.getEiUsername() + "&password=" + eleInvoice.getEiPassword() + "&grant_type=password&scope=all&type=account";
    }

    private static String getRefreshTokenUrl(String refreshToken) {
        // 与 getTokenUrl 同样的双问号问题一并修复
        return BASE_URL + "/cube-auth/oauth/token?" + "refresh_token=" + refreshToken + "&grant_type=refresh_token&scope=all";
    }

    public static void getTokenInfo(XhyEleInvoiceInfo eleInvoice) {
        //如果token有效，直接返回
        if (eleInvoice.getExpireIn() != null && eleInvoice.getExpireIn().after(new Date())) {
            log.info("PST token 有效，直接复用 tenantId={}", eleInvoice.getTenantId());
            return;
        }
        //先尝试刷新token
        String url = getRefreshTokenUrl(eleInvoice.getRefreshToken());
        log.info("PST token 尝试刷新 tenantId={}", eleInvoice.getTenantId());
        HttpResponse response = sendRequest(url, eleInvoice.getTenantId());
        if (response != null && response.getStatus() == HttpStatus.HTTP_OK) {
            saveToken(response, eleInvoice);
            log.info("PST token 刷新成功 tenantId={}", eleInvoice.getTenantId());
            return;
        }
        //如果token刷新失败，重新请求token信息
        log.warn("PST token 刷新失败，改用账号密码重新获取 tenantId={}", eleInvoice.getTenantId());
        url = getTokenUrl(eleInvoice);
        response = sendRequest(url, eleInvoice.getTenantId());
        if (response != null && response.getStatus() == HttpStatus.HTTP_OK) {
            saveToken(response, eleInvoice);
            log.info("PST token 账号密码获取成功 tenantId={}", eleInvoice.getTenantId());
        } else {
            log.error("PST 获取token失败 tenantId={}", eleInvoice.getTenantId());
            if (response != null) {
                String body = response.body();
                JSONObject responseJson = JSONUtil.parseObj(body);
                throw new ValidateException(responseJson.getStr("error_description"));
            }
        }
    }

    private static void saveToken(HttpResponse response, XhyEleInvoiceInfo eleInvoice) {
        String body = response.body();
        JSONObject responseJson = JSONUtil.parseObj(body);
        String accessToken = responseJson.getStr("access_token");
        String refresh = responseJson.getStr("refresh_token");
        eleInvoice.setAccessToken(accessToken);
        eleInvoice.setRefreshToken(refresh);
        //更新token有效期，10分钟
        eleInvoice.setExpireIn(new Date(System.currentTimeMillis() + 10 * 60 * 1000));
    }

    public static void commitPreviewData(XhyEleInvoiceInfo eleInvoice, ArInvoicePreReceiveDto arInvoice) {
        arInvoice.setIsCheck(0);
        String body = JsonUtils.objectToJson(Collections.singletonList(arInvoice));
        log.info("======票税通提交自动开票参数：{}", body);
        String url = BASE_URL + "/cube-ar/arInvoicePre/receiveBatchArInvoicePre";
        post(eleInvoice, url, body);
    }

    /**
     * 删除该订单号下的待开记录（提交待开前的"先删后提"）。
     * 文档《14.销项待开票删除接口》入参是 serialNo 数组，且明确"状态为开具中的待开发票不可删除"：
     * ① 原来只删查询到的第一条，残留的待开会让后续提交报重复，这里一次性提交全部 serialNo；
     * ② "开具中"的记录提交了也必然失败（code=400），先跳过，避免把接口打成错误。
     */
    public static void deleteInvoicePreData(XhyEleInvoiceInfo eleInvoice, String billNumber) {
        List<InvoiceListDto> preList = listInvoicePre(eleInvoice, billNumber);
        if (CollUtil.isEmpty(preList)) {
            return;
        }
        List<String> serialNos = preList.stream().filter(e -> StringUtils.isNotBlank(e.getSerialNo())).filter(e -> !Objects.equals(INVOICE_MAKE_STATUS_ISSUING, e.getInvoiceMakeStatus())).map(InvoiceListDto::getSerialNo).distinct().collect(Collectors.toList());
        if (serialNos.isEmpty()) {
            log.warn("票税通待开记录均处于开具中，跳过删除 billNumber={}", billNumber);
            return;
        }
        String url = BASE_URL + "/cube-ar/arInvoicePre/realDeleteBySerialNos";
        try {
            post(eleInvoice, url, JSONUtil.toJsonStr(serialNos));
        } catch (Exception e) {
            log.error("========== 金财数科发票删除失败 billNumber={} serialNos={}", billNumber, serialNos, e);
            throw new ValidateException(e.getMessage());
        }
    }

    /**
     * 获取预览图字节数组
     * @param eleInvoice 自动开票配置信息
     * @param serialNo 发票唯一流水号
     * @return 获取预览图字节数组
     */
    public static byte[] getInvoicePreImage(XhyEleInvoiceInfo eleInvoice, String serialNo) {
        String accessToken = eleInvoice.getAccessToken();
        String url = BASE_URL + "/cube-ar/arInvoicePre/getInvoiceImage";
        Map<String, Object> formData = new HashMap<>();
        formData.put("Authorization", AUTHORIZATION);
        formData.put("MagicCube-Auth", "bearer " + accessToken);
        formData.put("serialNo", serialNo);
        HttpResponse response = get(eleInvoice, url, formData);
        if (response != null && response.getStatus() == HttpStatus.HTTP_OK) {
            return response.bodyBytes();
        }
        return null;
    }

    /**
     * 同步开票 入参 接收待开serialNo
     * @param eleInvoice 自动开票配置信息
     * @param serialNo 发票唯一流水号 需要以List的方式传一个值
     * @param deviceData 设备信息
     */
    public static void commitInvoice(XhyEleInvoiceInfo eleInvoice, String serialNo, DeviceData deviceData) {
        String url = BASE_URL + "/cube-ar/arInvoicePre/makeAndPrintInvoice";
        Map<String, Object> map = new HashMap<>(4);
        List<String> list = Collections.singletonList(serialNo);
        map.put("serialNos", list);
        map.put("appid", deviceData.getAppid());
        map.put("plx", deviceData.getPlx());
        map.put("sbbh", deviceData.getSbbh());
        map.put("gfxxconfirm", "0");
        String body = JSONUtil.toJsonStr(map);
        post(eleInvoice, url, body);
    }

    ///获取优惠税收项
    public static List<FavouredPolicyItem> getFavouredPolicy(XhyEleInvoiceInfo eleInvoice) {
        String url = BASE_URL + "/cube-system/dict/dictionary";
        Map<String, Object> formData = new HashMap<>();
        formData.put("code", "preferentialType");
        HttpResponse response = get(eleInvoice, url, formData);
        String resp = response.body();
        JSONObject responseJson = JSONUtil.parseObj(resp);
        JSONArray data = responseJson.getJSONArray("data");
        return data.toList(FavouredPolicyItem.class);
    }

    /**
     * 按订单号查已开发票（文档《5.发票查询》）。
     *
     * 该接口支持 billNumber_equal 精确查询，且同一订单可能有多条（作废重开/红冲后会有蓝票+红票），
     * 所以这里一次拉多条返回，由调用方按票况挑权威记录：
     * 原来固定 size=1 取 records[0]，蓝票红票谁排第一不确定 → 出现"票税通后台已冲红、我们有时同步得到有时同步不到"。
     *
     * @param billNumber 订单号、单据编号
     * @return 该订单号对应的发票记录（可能多条，查不到返回空集合）
     */
    public static List<InvoiceListDto> listInvoice(XhyEleInvoiceInfo eleInvoice, String billNumber) {
        String url = BASE_URL + "/cube-ar/arInvoice/list";
        return requestInvoiceDataList(eleInvoice, url, "billNumber_equal", billNumber, INVOICE_QUERY_SIZE);
    }

    /**
     * 按订单号查待开记录（文档《6.待开查询》只提供 bill_number_like 模糊查询）。
     *
     * 模糊条件可能命中"订单号包含关系"的其他单，故拉多条后在应用层按订单号精确过滤，
     * 避免拿别的订单的待开记录去预览/开票/删除。
     */
    public static List<InvoiceListDto> listInvoicePre(XhyEleInvoiceInfo eleInvoice, String billNumber) {
        String url = BASE_URL + "/cube-ar/arInvoicePre/list";
        return requestInvoiceDataList(eleInvoice, url, "bill_number_like", billNumber, INVOICE_PRE_QUERY_SIZE);
    }

    /**
     * 该订单的待开记录（应用层精确匹配；查不到返回 null）。
     * 不抛异常：轮询期间"第三方还没落待开"是正常状态，抛异常会被上层误判成开票失败。
     */
    public static InvoiceListDto getInvoicePreOne(XhyEleInvoiceInfo eleInvoice, String billNumber) {
        List<InvoiceListDto> list = listInvoicePre(eleInvoice, billNumber);
        return CollUtil.isEmpty(list) ? null : list.get(0);
    }

    /**
     * 从同一订单的多条发票里挑"最权威"的一条用于状态判定：
     * ① **有效票优先**（未红冲、未作废）——红冲后重开时同一订单号下会并存"被红冲的旧蓝票 + 红票 + 新蓝票"，
     *    只有取到新蓝票才能把本地状态收敛回「已开票」；原来"已红冲优先"会让重开成功后状态永远回不去。
     * ② 没有有效票时取红冲票 → 判「已红冲」（红冲后未重开的正常形态）。
     * ③ 最后兜底第一条（典型是作废票，上层按"作废兜底 + 原因"处理）。
     */
    public static InvoiceListDto pickAuthoritative(List<InvoiceListDto> invoices) {
        if (CollUtil.isEmpty(invoices)) {
            return null;
        }
        // ① 有效票优先（重开后的新蓝票、首次开出的蓝票都走这里）
        InvoiceListDto valid = pickValidInvoice(invoices);
        if (valid != null) {
            return valid;
        }
        // ② 红冲票（红票 / 被红冲的蓝票）
        InvoiceListDto redPunched = invoices.stream().filter(PstEleInvoiceUtil::isRedPunched).findFirst().orElse(null);
        if (redPunched != null) {
            return redPunched;
        }
        // ③ 兜底：作废票等
        return invoices.get(0);
    }

    /**
     * 挑该订单的**有效票**：未红冲且未作废（查不到返回 null）。
     * 同一订单可能有多张有效票（红冲后重开会再开一张），优先取"已开"(`invoiceMakeStatus=1`) 的那张，
     * 避免把正在开具中的票当成已出票。
     */
    public static InvoiceListDto pickValidInvoice(List<InvoiceListDto> invoices) {
        if (CollUtil.isEmpty(invoices)) {
            return null;
        }
        List<InvoiceListDto> validList = invoices.stream().filter(PstEleInvoiceUtil::isValidInvoice).collect(Collectors.toList());
        if (CollUtil.isEmpty(validList)) {
            return null;
        }
        return validList.stream().filter(PstEleInvoiceUtil::isIssued).findFirst().orElse(validList.get(0));
    }

    /**
     * 是否有效票：未红冲（红票 / 红冲标志 / 被红冲）且未作废
     */
    public static boolean isValidInvoice(InvoiceListDto invoice) {
        return invoice != null && !isRedPunched(invoice) && !isVoided(invoice);
    }

    /**
     * 挑可用于红冲的蓝字发票：必须是蓝票（未红冲）且未作废。
     * 取错对象的后果是"对着红票/作废票发起红冲"，票税通必然报错。
     */
    public static InvoiceListDto pickBlueInvoiceForRedPunch(List<InvoiceListDto> invoices) {
        if (CollUtil.isEmpty(invoices)) {
            return null;
        }
        return invoices.stream().filter(e -> StringUtils.isNotBlank(e.getInvoiceNum())).filter(e -> !isRedPunched(e)).filter(e -> !isVoided(e)).findFirst().orElse(null);
    }

    /**
     * 是否已红冲：红票(invoiceMakeType=1) 或 红冲标志(invoiceRed=1) 或 发票状态=被红冲(invoiceStatus=2)。
     * 票税通发票查询返回的往往是"带被红冲标记的蓝票"（invoiceMakeType 仍为 0），只看票种会漏判。
     */
    public static boolean isRedPunched(InvoiceListDto invoice) {
        if (invoice == null) {
            return false;
        }
        return Objects.equals(INVOICE_MAKE_TYPE_RED, invoice.getInvoiceMakeType()) || Objects.equals(INVOICE_RED_YES, invoice.getInvoiceRed()) || Objects.equals(INVOICE_STATUS_RED, invoice.getInvoiceStatus());
    }

    /**
     * 是否作废（invoiceStatus=1）：作废票不能再红冲，只能重新开具
     */
    public static boolean isVoided(InvoiceListDto invoice) {
        return invoice != null && Objects.equals(INVOICE_STATUS_VOID, invoice.getInvoiceStatus());
    }

    /**
     * 是否已开票（invoiceMakeStatus=1）；字段为空（文档示例里就是空串）按"未开"处理，绝不拆箱
     */
    public static boolean isIssued(InvoiceListDto invoice) {
        return invoice != null && Objects.equals(INVOICE_MAKE_STATUS_DONE, invoice.getInvoiceMakeStatus());
    }

    /**
     * 列表查询公共实现。
     * 与原来相比：① 单页条数由调用方指定（不再固定 1 条）；② data/records 判空，避免 NPE；
     * ③ 传入订单号时在应用层按订单号精确过滤，模糊查询命中"包含关系"的其他单时不会串单。
     */
    private static List<InvoiceListDto> requestInvoiceDataList(XhyEleInvoiceInfo eleInvoice, String url, String fieldName, String keyword, int size) {
        Map<String, Object> formData = new HashMap<>();
        formData.put("current", 1);
        formData.put("size", size);
        formData.put("seller_taxno", eleInvoice.getTaxNo());
        if (StringUtils.isNotBlank(fieldName) && StringUtils.isNotBlank(keyword)) {
            formData.put(fieldName, keyword);
        }
        HttpResponse response = get(eleInvoice, url, formData);
        JSONObject responseJson = JSONUtil.parseObj(response.body());
        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) {
            // data 为空只代表"没查到"，不是业务失败；由调用方按"暂无记录"处理（原来这里会 NPE）
            log.info("PST列表查询无数据 url={} {}={}", maskSensitive(url), fieldName, keyword);
            return new ArrayList<>();
        }
        JSONArray records = data.getJSONArray("records");
        if (CollUtil.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<InvoiceListDto> list = records.toList(InvoiceListDto.class);
        if (StringUtils.isBlank(keyword)) {
            return list;
        }
        List<InvoiceListDto> matched = list.stream().filter(e -> keyword.equals(e.getBillNumber())).collect(Collectors.toList());
        if (matched.isEmpty()) {
            // 精确匹配为空：说明命中的都是"包含本单号"的其他记录（或第三方改写了单号），
            // 记一条 WARN 便于定位，但绝不能把别人的发票当成自己的用
            log.warn("PST列表查询无精确匹配 url={} 查询单号={} 返回单号={}", maskSensitive(url), keyword, list.stream().map(InvoiceListDto::getBillNumber).collect(Collectors.toList()));
        }
        return matched;
    }

    /**
     * 获取设备列表
     * @param appId 办税人id
     * @param eleInvoice 配置信息
     * @return 获取办税人设备列表
     */
    public static DeviceData getDeviceDataByAppId(String appId, XhyEleInvoiceInfo eleInvoice) {
        List<DeviceData> deviceData = getDeviceData(eleInvoice, appId);
        if (deviceData.isEmpty()) {
            return null;
        }
        return deviceData.get(0);
    }

    /**
     * 查询开票账号的授权（登录）态，供自动开票失败分类"取证"用。
     * <p>
     * 口径：
     * ① 逐个设备探测（不同办税人登录态可能不同），任一设备"需重新登录/需人脸"即视为未恢复（保守，避免无效重试）；
     * ② 有设备探不到结果时，只有其余设备明确"需登录/需人脸"才给确定结论，否则一律 UNKNOWN——不能把"没探到"当成"已恢复"；
     * ③ 本方法只读、不抛异常：接口异常/无设备都按 UNKNOWN 返回，由重试策略走慢速兜底。
     */
    public static LoginAuthState getLoginAuthState(XhyEleInvoiceInfo eleInvoice) {
        if (eleInvoice == null) {
            return LoginAuthState.UNKNOWN;
        }
        try {
            List<DeviceData> deviceDataList = getDeviceData(eleInvoice, null);
            if (CollUtil.isEmpty(deviceDataList)) {
                return LoginAuthState.UNKNOWN;
            }
            LoginAuthState result = LoginAuthState.AUTHORIZED;
            boolean hasUnknown = false;
            for (DeviceData deviceData : deviceDataList) {
                LoginAuthState state = getLoginAuthStateOfDevice(eleInvoice, deviceData);
                if (LoginAuthState.UNKNOWN == state) {
                    // 有设备探不到：记下来继续探其余设备（别的设备可能已明确未授权，优先给出确定结论）
                    hasUnknown = true;
                    continue;
                }
                if (state.isUnavailable()) {
                    result = state;
                }
            }
            if (result.isUnavailable()) {
                return result;
            }
            // 没有明确未授权、但有设备探不到：不能当成"已恢复"，按 UNKNOWN 慢速兜底
            return hasUnknown ? LoginAuthState.UNKNOWN : LoginAuthState.AUTHORIZED;
        } catch (Exception e) {
            // 探测失败不能影响主流程（自动开票失败登记/重试），按未知处理即可
            log.warn("查询票税通登录认证状态失败，按未知处理 tenantId={}", eleInvoice.getTenantId(), e);
            return LoginAuthState.UNKNOWN;
        }
    }

    /**
     * 单设备授权态：`state=Y` 需重新登录、`sfsl=Y` 需人脸（文档说明"先执行登录，如果登录返回 Y，则 sfsl 是空值"）。
     * 返回体为空按 UNKNOWN（不当作已授权）。
     */
    private static LoginAuthState getLoginAuthStateOfDevice(XhyEleInvoiceInfo eleInvoice, DeviceData deviceData) {
        String url = BASE_URL + "/cube-ar/arInvoice/getLoginAuthStatus";
        Map<String, Object> formData = new HashMap<>();
        formData.put("appid", deviceData.getAppid());
        formData.put("taxNo", deviceData.getTaxNo());
        formData.put("phone", deviceData.getSbbh());
        // 只读接口：用查询类超时，失败快速返回
        String response = post(eleInvoice, url, JsonUtils.objectToJson(formData), READ_TIMEOUT_QUERY_MS);
        JSONObject dataJson = JSONUtil.parseObj(response).getJSONObject("data");
        if (dataJson == null) {
            log.warn("PST登录认证状态返回为空 appid={} taxNo={}", deviceData.getAppid(), deviceData.getTaxNo());
            return LoginAuthState.UNKNOWN;
        }
        if ("Y".equals(dataJson.getStr("state"))) {
            return LoginAuthState.NEED_LOGIN;
        }
        if ("Y".equals(dataJson.getStr("sfsl"))) {
            return LoginAuthState.NEED_FACE;
        }
        return LoginAuthState.AUTHORIZED;
    }

    /**
     * 清洗第三方返回的 msg，避免内部状态码直接出现在用户可见文案里。
     *
     * 票税通/税局的 msg 常形如「处理成功yjjb=01returncode=0」（内部参数拼接），对用户毫无意义且显得系统不可靠；
     * 这里剥掉 `key=value` 片段与"处理成功"这类自相矛盾的前缀，只保留可读中文并限长，无中文则返回 null（完全丢弃）。
     */
    private static String sanitizeExternalMsg(String msg) {
        if (StringUtils.isBlank(msg)) {
            return null;
        }
        String cleaned = 
        // 去掉清洗后残留的首尾标点（如"处理成功,请重新登录" → ",请重新登录"）
        msg.replaceAll("[A-Za-z_][A-Za-z0-9_]*\\s*=\\s*[A-Za-z0-9_.\\-]*", " ").replace("处理成功", " ").replaceAll("\\s+", " ").replaceAll("^[\\s,，、;；:：.。]+", "").replaceAll("[\\s,，、;；:：]+$", "").trim();
        if (!cleaned.matches(".*[\\u4e00-\\u9fa5].*")) {
            return null;
        }
        return StringUtils.abbreviate(cleaned, 60);
    }

    /**
     * 拼装用户可见提示：主文案固定可读，第三方原文清洗后作为补充（无可读内容就不出现）
     */
    private static String buildTip(String mainTip, String externalMsg) {
        String extra = sanitizeExternalMsg(externalMsg);
        return extra == null ? mainTip : mainTip + "（票税通提示：" + extra + "）";
    }

    /**
     * 红冲失败原因：调用方会再加"红冲失败："前缀，这里只给原因本身，避免出现"红冲失败：红冲失败…"
     */
    private static String buildRedPunchFailMsg(String msg) {
        String extra = sanitizeExternalMsg(msg);
        return extra == null ? "票税通返回异常，请稍后重试或联系客服" : extra;
    }

    /**
     * 获取商品编码表
     * @param eleInvoice 配置信息
     * @return 获取商品编码表
     */
    public static List<ItemNoTree> getProductCodeTree(XhyEleInvoiceInfo eleInvoice) {
        String url = BASE_URL + "/cube-ar/arGoods/spbmTree";
        HttpResponse httpResponse = get(eleInvoice, url, null);
        String body = httpResponse.body();
        JSONObject responseJson = JSONUtil.parseObj(body);
        JSONArray data = responseJson.getJSONArray("data");
        return data.toList(ItemNoTree.class);
    }

    /**
     * 设备列表查询
     * @param eleInvoice 配置信息
     * @param value 查询关键字
     * @return 设备列表查询
     */
    public static List<DeviceData> getDeviceData(XhyEleInvoiceInfo eleInvoice, String value) {
        String taxId = eleInvoice.getTaxNo();
        if (StringUtils.isBlank(taxId)) {
            log.error("自动开发票{}无法获取税号信息", eleInvoice.getTaxName());
            throw new ValidateException("抱歉，无法获取税号信息，请联系管理员添加");
        }
        //拼接远程调用URL
        String url = BASE_URL + "/cube-ar/sstAppid/list";
        Map<String, Object> formData = new HashMap<>();
        formData.put("current", 1);
        formData.put("size", 100);
        formData.put("taxNo_equal", taxId);
        if (StringUtils.isNotBlank(value)) {
            formData.put("appid", value);
        }
        HttpResponse response = get(eleInvoice, url, formData);
        //处理响应数据
        String resp = response.body();
        JSONObject responseJson = JSONUtil.parseObj(resp);
        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) {
            log.error("自动开发票{}没有开票设备", eleInvoice.getTaxName());
            throw new ValidateException("请先维护开票设备");
        }
        JSONArray records = data.getJSONArray("records");
        if (records == null) {
            log.error("自动开发票{}没有开票设备", eleInvoice.getTaxName());
            throw new ValidateException("请先维护开票设备");
        }
        return records.toList(DeviceData.class);
    }

    /**
     * 响应体日志截断长度，避免超长刷屏
     */
    private static final int MAX_LOG_BODY = 2000;

    /**
     * 敏感字段脱敏：token/refreshToken/password/凭证等替换为 ***，避免库外泄露
     */
    private static String maskSensitive(String s) {
        if (s == null) {
            return null;
        }
        return s.replaceAll("(?i)(access_token[\"\']?\\s*[:=]\\s*[\"\']?)[A-Za-z0-9._-]+", "$1***").replaceAll("(?i)(refresh_token[\"\']?\\s*[:=]\\s*[\"\']?)[A-Za-z0-9._-]+", "$1***").replaceAll("(?i)(ei_password[\"\']?\\s*[:=]\\s*[\"\']?)[A-Za-z0-9._+]+", "$1***").replaceAll("(?i)(password[\"\']?\\s*[:=]\\s*[\"\']?)[A-Za-z0-9._+]+", "$1***");
    }

    /**
     * 日志截断
     */
    private static String truncate(String s) {
        if (s == null) {
            return null;
        }
        return s.length() > MAX_LOG_BODY ? s.substring(0, MAX_LOG_BODY) + "...(截断)" : s;
    }

    /**
     * 记录 PST 请求：方法 + URL + 请求体（脱敏、截断）
     */
    private static void logRequest(String method, String url, String body) {
        log.info("PST请求 method={}, url={}, 请求体={}", method, maskSensitive(url), truncate(maskSensitive(body)));
    }

    /**
     * 记录 PST 响应：方法 + URL + 状态码 + 响应体（脱敏、截断），便于出问题时定位是哪次调用
     */
    private static void logResponse(String method, String url, HttpResponse resp) {
        if (resp == null) {
            log.warn("PST响应 method={}, url={}, 响应为空", method, maskSensitive(url));
            return;
        }
        log.info("PST响应 method={}, url={}, 状态码={}, 响应体={}", method, maskSensitive(url), resp.getStatus(), truncate(maskSensitive(resp.body())));
    }

    /**
     * GET 查询（查询类读超时 10s）
     */
    public static HttpResponse get(XhyEleInvoiceInfo eleInvoice, String url, Map<String, Object> formData) {
        return get(eleInvoice, url, formData, READ_TIMEOUT_QUERY_MS);
    }

    /**
     * GET 查询（可指定读超时）
     */
    public static HttpResponse get(XhyEleInvoiceInfo eleInvoice, String url, Map<String, Object> formData, int readTimeout) {
        HttpResponse response;
        logRequest("GET", url, formData == null ? null : JSONUtil.toJsonStr(formData));
        HttpRequest httpRequest = HttpRequest.get(url).header("MagicCube-Auth", "bearer " + eleInvoice.getAccessToken()).header("Authorization", AUTHORIZATION).header("Tenant-Id", eleInvoice.getTenantId()).setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(readTimeout);
        if (formData == null) {
            response = executeForResponse(httpRequest, "查询票税通数据");
        } else {
            response = executeForResponse(httpRequest.form(formData), "查询票税通数据");
        }
        logResponse("GET", url, response);
        validResponse(response, url, "GET");
        return response;
    }

    /**
     * POST 写动作（写动作读超时 30s）
     */
    public static String post(XhyEleInvoiceInfo eleInvoice, String url, String body) {
        return post(eleInvoice, url, body, READ_TIMEOUT_WRITE_MS);
    }

    /**
     * POST（可指定读超时）：只读类 POST 传 {@link #READ_TIMEOUT_QUERY_MS}
     */
    public static String post(XhyEleInvoiceInfo eleInvoice, String url, String body, int readTimeout) {
        HttpResponse response = executePost(eleInvoice, url, body, readTimeout);
        validResponse(response, url, "POST");
        return response.body();
    }

    /**
     * POST 并返回解析后的响应：只校验 HTTP 状态，**业务码交给调用方判定**。
     * 一键全额红冲必须走这里——文档《2.一键全额红冲》的"已受理、转红字确认单"返回的是 {@code code=400}，
     * 走 {@link #validResponse} 会被当失败，导致本地状态被回滚成"已开票"。
     */
    private static JSONObject postJson(XhyEleInvoiceInfo eleInvoice, String url, String body, int readTimeout) {
        HttpResponse response = executePost(eleInvoice, url, body, readTimeout);
        if (response == null) {
            log.error("PST接口返回为空 method=POST url={}", maskSensitive(url));
            throw new BizException("票税通接口返回为空:" + maskSensitive(url));
        }
        if (response.getStatus() != HttpStatus.HTTP_OK) {
            log.error("PST接口HTTP异常 method=POST url={} httpStatus={} 响应体={}", maskSensitive(url), response.getStatus(), truncate(maskSensitive(response.body())));
            throw new BizException("票税通接口异常，请稍后重试");
        }
        try {
            return JSONUtil.parseObj(response.body());
        } catch (Exception e) {
            log.error("PST响应解析异常 method=POST url={} httpStatus={} 响应体={}", maskSensitive(url), response.getStatus(), truncate(maskSensitive(response.body())), e);
            throw new BizException("解析票税通返回响应异常");
        }
    }

    /**
     * 执行 POST（统一超时与三个请求头），返回原始响应供调用方按需判定
     */
    private static HttpResponse executePost(XhyEleInvoiceInfo eleInvoice, String url, String body, int readTimeout) {
        logRequest("POST", url, body);
        HttpRequest httpRequest = HttpRequest.post(url).header("MagicCube-Auth", "bearer " + eleInvoice.getAccessToken()).header("Authorization", AUTHORIZATION).header("Tenant-Id", eleInvoice.getTenantId()).setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(readTimeout);
        HttpResponse response;
        try {
            if (StringUtils.isBlank(body)) {
                response = httpRequest.execute();
            } else {
                response = httpRequest.body(body).execute();
            }
        } catch (Exception e) {
            // 超时/网络中断：请求可能已经到达第三方（实测红冲超时后票税通已冲红成功），
            // 这里必须留下请求上下文 + 异常栈，否则上层只看到"结果未知"无从排查；
            // 对外给可读提示并保留 cause（上层靠因果链判断"结果未知"）
            log.error("PST请求异常（可能已到达第三方但未拿到响应）method=POST url={} 请求体={}", maskSensitive(url), truncate(maskSensitive(body)), e);
            throw networkException("连接票税通", e);
        }
        logResponse("POST", url, response);
        return response;
    }

    private static void validResponse(HttpResponse response, String url, String method) {
        if (response == null) {
            log.error("PST接口返回为空 method={} url={}", method, maskSensitive(url));
            throw new BizException("票税通接口返回为空:" + maskSensitive(url));
        }
        String status;
        String msg;
        boolean successFlag = true;
        String contentType = response.header(Header.CONTENT_TYPE);
        if (contentType != null && (contentType.contains("png") || contentType.contains("jpg"))) {
            status = String.valueOf(response.getStatus());
            msg = "图片获取失败";
        } else {
            String resp = response.body();
            JSONObject responseJson;
            try {
                responseJson = JSONUtil.parseObj(resp);
            } catch (Exception e) {
                log.error("PST响应解析异常 method={} url={} httpStatus={} 响应体={}", method, maskSensitive(url), response.getStatus(), truncate(maskSensitive(resp)), e);
                throw new BizException("解析票税通返回响应异常");
            }
            status = responseJson.get("code") == null ? "" : responseJson.get("code").toString();
            msg = responseJson.get("msg") == null ? "" : responseJson.get("msg").toString();
            // 文档里部分接口（如 5.发票查询）的成功示例是 code=0 + success=true，另一些是 code=200：
            // 两者都按成功放行；同时尊重显式的 success=false（此时即便 code 正常也按失败）
            successFlag = !Boolean.FALSE.equals(responseJson.getBool("success"));
        }
        boolean codeOk = !StringUtils.isNumeric(status) || "0".equals(status) || Integer.parseInt(status) == HttpStatus.HTTP_OK;
        if (response.getStatus() != HttpStatus.HTTP_OK || !codeOk || !successFlag) {
            // 失败时打印完整上下文：方法/URL/http状态/业务code/msg/响应体，方便定位是哪次调用、回了什么
            log.error("PST接口调用失败 method={} url={} httpStatus={} 业务code={} 业务msg={} 响应体={}", method, maskSensitive(url), response.getStatus(), status, msg, truncate(maskSensitive(response.body())));
            // 异常带上厂商 code/msg/动作：对外文案与 errno 不变，自动开票失败分类可据此取证，不必只猜中文文案
            throw new EleInvoiceApiException(buildTip("票税通接口调用失败，请稍后重试或联系客服", msg), method + " " + maskSensitive(url), status, msg);
        }
    }

    /**
     * 是否读超时（沿因果链查找：Hutool 会把 IOException 包一层，只看最外层类型会漏判）
     */
    private static boolean isTimeout(Throwable e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof java.net.SocketTimeoutException || cause instanceof java.io.InterruptedIOException) {
                return true;
            }
            cause = cause.getCause();
        }
        String msg = e == null ? null : e.getMessage();
        return msg != null && msg.toLowerCase().contains("timed out");
    }

    /**
     * 把网络/连接类异常翻译成用户可读提示，并**保留 cause**（上层"结果未知/是否已执行"的判断依赖因果链）。
     *
     * 原来是"系统开小差了，请联系管理员"——等于什么都没说：用户既不知道是票税通慢还是自己网络问题，
     * 也不知道要不要重试、能不能重试。现在超时/连不上分开给文案。
     *
     * @param action 动作短语，直接作为主语，如"查询票税通数据"、"连接票税通"、"登录票税通"
     */
    private static BizException networkException(String action, Exception e) {
        String tip = isTimeout(e) ? action + "超时，请稍后重试" : action + "失败，请稍后重试或联系客服";
        return new BizException(tip, e);
    }

    /**
     * 执行请求并返回响应：网络异常统一翻译成可读提示（保留 cause，供上层判定"结果未知"）
     */
    private static HttpResponse executeForResponse(HttpRequest request, String action) {
        try {
            return request.execute();
        } catch (Exception e) {
            log.error("PST请求异常 action={}", action, e);
            throw networkException(action, e);
        }
    }

    /**
     * 执行请求并返回响应体：网络异常统一翻译成可读提示（税局登录、劳务代开等直连调用共用）
     */
    private static String executeForBody(HttpRequest request, String action) {
        try {
            return request.execute().body();
        } catch (Exception e) {
            log.error("PST请求异常 action={}", action, e);
            throw networkException(action, e);
        }
    }

    private static HttpResponse sendRequest(String url, String tenantId) {
        HttpResponse response;
        try {
            // 记录 token 请求发起：URL 含 password/refresh_token，需脱敏后再落日志
            logRequest("POST", url, null);
            response = HttpRequest.post(url).header("Content-Type", "application/json").header("Authorization", AUTHORIZATION).header("Tenant-Id", tenantId).setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(READ_TIMEOUT_LOGIN_MS).execute();
            // 记录 token 请求响应，便于定位是网络/参数/票据哪一环失败
            logResponse("POST", url, response);
        } catch (Exception e) {
            // 抛异常时打印 URL 与异常栈，否则只能看到一句"访问token失败"无从排查；
            // 对外给可读提示（原来是"系统开小差了，请联系管理员"）
            log.error("PST token 请求异常 url={}", maskSensitive(url), e);
            throw networkException("登录票税通", e);
        }
        return response;
    }

    /**
     * 一键全额红冲（文档《2.一键全额红冲》）。
     *
     * 与原来的三点差别：
     * ① 红冲对象从"该订单的第一条发票"改为"未作废的蓝票"——同一订单可能有蓝票+红票，取错对象会冲错票；
     * ② 返回三态结果（成功/已受理转确认单/失败），不再把 code=400 的"已受理"当失败；
     * ③ 补传 billNumber（文档选填），让 PST 侧红冲单据能按我方订单号追溯。
     *
     * @param appid 开票设备/开票员 id（文档必填）
     */
    public static RedPunchResult redPunch(XhyEleInvoiceInfo invoiceInfo, String billNumber, String appid) {
        InvoiceListDto blueInvoice = pickBlueInvoiceForRedPunch(listInvoice(invoiceInfo, billNumber));
        if (blueInvoice == null) {
            // 前置校验失败：本地就没找到可红冲的蓝票，**第三方根本没被调用** → 属"明确失败"。
            // 返回三态而不是抛异常，上层不必靠异常类型猜"请求到底发出去没有"
            return RedPunchResult.failed("未找到可红冲的蓝字发票记录，请确认发票状态后重试");
        }
        if (StringUtils.isBlank(appid)) {
            return RedPunchResult.failed("请先选择开票设备");
        }
        String url = BASE_URL + "/cube-ar/arInvoiceRedtable/oneKeyRedPunch";
        JSONObject body = new JSONObject();
        body.set("reason", RED_PUNCH_REASON); // 2 开票有误（本批不做用户可选）
        body.set("invoiceSpecial", "00"); // 00 正常
        body.set("cpyType", "1"); // 固定值
        body.set("isSeller", "00000001000"); // 固定值：销方申请
        body.set("reqMemo", "0"); // 固定值
        body.set("sellerTaxno", invoiceInfo.getTaxNo());
        body.set("invoiceNum", blueInvoice.getInvoiceNum());
        body.set("invoiceType", blueInvoice.getInvoiceType());
        body.set("billNumber", billNumber);
        body.set("plx", "QD"); // 数电（需求方确认全部为数电设备，非数电不在本批范围）
        body.set("appid", appid);
        JSONObject resp = postJson(invoiceInfo, url, body.toJSONString(0), READ_TIMEOUT_RED_PUNCH_MS);
        return parseRedPunchResult(resp);
    }

    /**
     * 解析一键红冲响应：
     * · code=200 → 成功（data 即红字发票号码）;
     * · 响应里带 req_bill_no → 已受理、转入红字确认单流程（文档失败示例即此形态，msg 仍是"操作成功"），不是失败；
     * · success=false 或 code 非 200 且无确认单号 → 失败。
     */
    private static RedPunchResult parseRedPunchResult(JSONObject resp) {
        if (resp == null) {
            return RedPunchResult.failed("票税通未返回红冲结果");
        }
        Object data = resp.get("data");
        String reqBillNo = null;
        String redInvoiceNum = null;
        if (data instanceof JSONObject) {
            JSONObject dataJson = (JSONObject) data;
            reqBillNo = dataJson.getStr("req_bill_no");
            redInvoiceNum = dataJson.getStr("invoiceNum");
        } else if (data != null) {
            // 不传 returnFormat 时 data 就是红字发票号码（字符串）
            redInvoiceNum = String.valueOf(data);
        }
        String code = resp.get("code") == null ? "" : String.valueOf(resp.get("code"));
        String msg = resp.getStr("msg");
        if (Boolean.FALSE.equals(resp.getBool("success"))) {
            return RedPunchResult.failed(buildRedPunchFailMsg(msg));
        }
        if (StringUtils.isNotBlank(reqBillNo)) {
            return RedPunchResult.accepted(reqBillNo, msg);
        }
        if ("200".equals(code)) {
            return RedPunchResult.success(redInvoiceNum);
        }
        // 业务码与确认单号都不符合预期：原因给用户可读文案，原始 code 只落日志（避免内部码出现在前端）
        log.error("PST一键红冲返回未识别 code={} msg={} data={}", code, msg, data);
        return RedPunchResult.failed(buildRedPunchFailMsg(msg));
    }

    public static String loginTaxBureau(LoginTaxBureauParam param, XhyUser user, String region) throws Exception {
        //提交登记
        userRegister(user, region);
        //登录税局
        JSONObject nsrInfo = JSONUtil.createObj().putOpt("dlsf", "1").putOpt("dlsfmm", param.getPassword()).putOpt("zjh", user.getMobile()).putOpt("gsnsmm", param.getPassword()).putOpt("sfzjhm", user.getIdCard()).putOpt("bsryxz", user.getUsername()).putOpt("gsnsyhm", user.getMobile());
        JSONObject ywJson = JSONUtil.createObj().putOpt("nsrsbh", "nature").putOpt("loginType", 1).putOpt("nsrdq", region).putOpt("traceno", param.getUserId().toString()).putOpt("zrrLogin", true).putOpt("nsrInfo", nsrInfo).putOpt("sfzrr", "Y");
        String res = executeForBody(HttpUtil.createPost(TAX_BUREAU_URL + "/asyncLogin/zrrLogin").contentType("application/json").setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(READ_TIMEOUT_LOGIN_MS).body(ywJson.toJSONString(0)), "登录电子税局");
        String code = checkResponse(res);
        if (Objects.equals(code, "S000") || Objects.equals(code, "SMS")) {
            return code;
        }
        if (Objects.equals(code, "F000")) {
            JSONObject object = JSONUtil.parseObj(res);
            throw new BizException(object.getStr("msg"));
        }
        throw new BizException("税局业务异常，请稍后再试！");
    }

    private static String checkResponse(String res) {
        log.info("=============票税通税局返回：{}", res);
        JSONObject object = JSONUtil.parseObj(res);
        Boolean success = object.getBool("success");
        if (!success) {
            // 税局的 msg 通常是可读中文（如"短信提交已超时，请重新登录"），清洗后直接用；无中文再兜底
            String extra = sanitizeExternalMsg(object.getStr("msg"));
            throw new BizException(extra == null ? "税局业务处理失败，请稍后重试" : extra);
        }
        return object.getStr("code");
    }

    public static void commitSmsCode(Long userId, String smsCode) {
        JSONObject ywJson = JSONUtil.createObj().putOpt("nsrsbh", "nature").putOpt("traceno", userId.toString()).putOpt("smsCode", smsCode);
        String res = executeForBody(HttpUtil.createPost(TAX_BUREAU_URL + "/asyncLogin/zzrSubmitSms").contentType("application/json").setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(READ_TIMEOUT_LOGIN_MS).body(ywJson.toJSONString(0)), "提交税局短信验证码");
        checkResponse(res);
    }

    public static void obtainLoginStatus(String region, String mobile) {
        JSONObject ywJson = JSONUtil.createObj().putOpt("nsrsbh", "nature").putOpt("nsrdq", region).putOpt("yhm", mobile);
        String res = executeForBody(HttpUtil.createPost(TAX_BUREAU_URL + "/login/obtainLoginStatus").contentType("application/json").setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(READ_TIMEOUT_LOGIN_MS).body(ywJson.toJSONString(0)), "查询税局登录态");
        JSONObject object = JSONUtil.parseObj(res);
        Boolean success = object.getBool("success");
        if (!success) {
            throw new BizException(416, "登录过期，需重新登陆税局！");
        }
        if (!Objects.equals("S000", object.getStr("code"))) {
            throw new BizException(416, "登录过期，需重新登陆税局！");
        }
    }

    public static JSONObject commitAgencyInvoice(XhyInvoiceAgency feedDetail, XhyInvoiceAgencySetting agencySetting, XhyUser user, String note) throws Exception {
        String[] arr = agencySetting.getTaxRegion().split(",");
        JSONObject goodsInfo = JSONUtil.createObj().putOpt("dj", feedDetail.getAmount()).putOpt("je", feedDetail.getAmount()).putOpt("se", feedDetail.getTaxAmount()).putOpt("slv", feedDetail.getTaxRate()).putOpt("spsl", 1).putOpt("ssflbm", agencySetting.getTaxTypeNo()).putOpt("xmmc", StringUtils.isNotBlank(agencySetting.getItemAlias()) ? agencySetting.getItemAlias() : feedDetail.getFeeName()).putOpt("fphxz", 0);
        JSONObject ywJson = JSONUtil.createObj().putOpt("bz", note).putOpt("fpqqlsh", feedDetail.getId().toString()).putOpt("gmfmc", agencySetting.getBuyerName()).putOpt("gmfnsrsbh", agencySetting.getBuyerTaxNo()).putOpt("sfzcncp", false).putOpt("xsfnsrsbh", user.getIdCard()).putOpt("xsfmc", user.getUsername()).putOpt("xsflxdh", user.getMobile()).putOpt("ysfwfsdsfmc", arr[0]).putOpt("ysfwfsdsjmc", arr[1]).putOpt("ysfwfsdqjmc", arr[2]).putOpt("ysfwfsdjdmc", arr.length == 4 ? arr[3] : arr[2]).putOpt("mxList", Collections.singletonList(goodsInfo));
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "zrrlzfpkj");
    }

    public static void userRegister(XhyUser user, String region) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("dlsfmm", "").putOpt("dlfs", 3).putOpt("dlzh", user.getMobile()).putOpt("nsrmc", user.getUsername()).putOpt("nsrsbh", user.getIdCard()).putOpt("bsrysfzjhm", user.getIdCard()).putOpt("sfzrr", "Y");
        request(ywJson, user.getIdCard(), region, "yhdj");
    }

    //公共报文
    public static JSONObject request(JSONObject ywJson, String idCard, String region, String serviceId) throws Exception {
        JSONObject fullJson = JSONUtil.createObj().putOpt("appkey", AGENCY_APP_KEY).putOpt("async", false).putOpt("serviceId", serviceId).putOpt("dqbm", region).putOpt("nsrsbh", idCard).putOpt("bsrysfzjhm", idCard).putOpt("jsonData", ywJson);
        String codeData = AESUtils.encrypt(fullJson.toString(), AGENCY_APP_SECRET);
        long timestamp = System.currentTimeMillis();
        String sig = DigestUtil.md5Hex(AGENCY_APP_KEY + AGENCY_APP_SECRET + codeData + timestamp);
        JSONObject requestBody = JSONUtil.createObj().putOpt("appkey", AGENCY_APP_KEY).putOpt("version", "1").putOpt("encryptStr", codeData).putOpt("timestamp", timestamp).putOpt("sign", sig).putOpt("signType", "AES");//不传默认AES
        log.info("票税通接口:{},serviceId:{},请求报文:{}", RequestContextUtil.getRequestUri(), serviceId, requestBody);
        // 代开请求属"写动作"：原来用 HttpUtil.post 没有任何超时，改为显式设置建连/读取超时
        String result = executeForBody(HttpRequest.post(AGENCY_URL).setConnectionTimeout(CONNECT_TIMEOUT_MS).setReadTimeout(READ_TIMEOUT_WRITE_MS).body(requestBody.toString()), "提交劳务代开请求");
        log.info("票税通接口:{},serviceId:{},原始返回:{}", RequestContextUtil.getRequestUri(), serviceId, result);
        JSONObject data = JSONUtil.parseObj(result);
        if (!"0000".equals(data.getStr("code"))) {
            throw new BizException(data.getStr("msg"));
        }
        String res = AESUtils.decrypt(data.getStr("data"), AGENCY_APP_SECRET);
        log.info("票税通接口:{},serviceId:{},解密返回:{}", RequestContextUtil.getRequestUri(), serviceId, res);
        if (StringUtils.isNotBlank(res)) {
            return JSONUtil.parseObj(res);
        }
        return null;
    }

    /**
     * 检查申请单是否需要上传补充文件。
     * @throws Exception
     */
    public static void checkAgencyNeedFiles(String requestId, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("sqduuid", requestId);
        request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "checkOnCommitFpdksq");
    }

    public static void main(String[] args) throws Exception {
        XhyEleInvoiceInfo xhyEleInvoiceInfo = new XhyEleInvoiceInfo();
        xhyEleInvoiceInfo.setAccessToken(".eyJ0ZW5hbnRfaWQiOiJYS1lfYWRtaW4iLCJiaW5kX2RlcHRfaWQiOiIiLCJlZGl0X3Bhc3MiOjAsInVzZXJfbmFtZSI6IjUxNDUwMDAwMDU2MDQ4MzEwSCIsInJlYWxfbmFtZSI6IiIsImF2YXRhciI6IiIsInRyYWluaW5nRmxhZyI6IjAiLCJhdXRob3JpdGllcyI6WyJhZG1pbiJdLCJjbGllbnRfaWQiOiJtYWdpY2N1YmVfaW52b2ljZSIsInJvbGVfbmFtZSI6IiIsImxpY2Vuc2UiOiJwb3dlcmVkIGJ5IGN1YmUiLCJ1c2VyX2lkIjoiMjA4NjY4OTExMjYzMDE3Nzc5MyIsInJvbGVfaWQiOiIxNjg0NzcxNTc5MjQyNjc2MjI2Iiwic2NvcGUiOlsiYWxsIl0sIm5pY2tfbmFtZSI6IuW5v-ilv-WMu-mZouWNj-S8miIsImV4cCI6MTc4NzgwNzkzMSwiZGVwdF9pZCI6IiIsInJvbGVfYWxpYXMiOiIiLCJqdGkiOiI0ZWNhMjg3NC01M2M3LTRkY2MtOTcyMC0zMWNlOWU5MmFmNTciLCJhY2NvdW50IjoiNTE0NTAwMDAwNTYwNDgzMTBIIiwiYmluZF9kZXB0X25hbWUiOiIiLCJjdXN0b21lciI6ImN1c3RvbWVyIn0.tGeVRb2S3TQ3HsqhP1LR-ysg2buWhIC1RJHKlP0nrig");
        xhyEleInvoiceInfo.setTaxNo("51450000056048310H");
        xhyEleInvoiceInfo.setTaxName("广西医院协会");
        xhyEleInvoiceInfo.setTenantId("XKY_admin");
//        getDeviceDataByAppId("2e66040d-269f-4207-abb1-2c74abd30299", xhyEleInvoiceInfo);
        redPunch(xhyEleInvoiceInfo, "20260727100416254231", "cfee6986-28f6-44fe-8883-feb081f73bc6");
    }

    /**
     * 查看代开明细
     *
     * @throws Exception
     */
    public static JSONObject agencyDetail(String requestId, String idCard, String bureauCode) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("sqduuid", requestId);
        return request(ywJson, idCard, bureauCode, "getFpdksqmx");
    }

    public static JSONObject createFaceAuthQrCode(XhyUser user, XhyInvoiceAgencySetting agencySetting) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("rlsblx", "1");
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "createQRCode");
    }

    public static JSONObject getCurrentLoginLevel(XhyUser user, XhyInvoiceAgencySetting agencySetting) throws Exception {
        JSONObject ywJson = JSONUtil.createObj();
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "checkDqdldj");
    }

    public static JSONObject verifyFaceAuthQrCode(XhyUser user, XhyInvoiceAgencySetting agencySetting, String qrcodeId) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("rlsblx", "1").putOpt("qrcode_id", qrcodeId);
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "verifyQRCode");
    }

    /**
     * 确认代开申请
     * @throws Exception
     */
    public static JSONObject confirmAgencyInvoice(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("fileList", invoiceAgency.getProofFiles()).putOpt("sqduuid", invoiceAgency.getRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "commitFpdksq");
    }

    /**
     * 上传身份证明
     * 支持的文件类型:
     * ①压缩:”zip,rar”
     * ②文档:”pdf,xlsx,xls,doc,docx”
     * ③图片:”heic,jpeg,jpg,bmp,png,jfif”
     * @throws Exception
     */
    public static JSONObject uploadIdentityFile(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user, byte[] fileBytes, boolean front) throws Exception {
        String base64 = Base64FileUtils.bytesToBase64(fileBytes);
        String ext = Base64FileUtils.getExtByBase64(base64);
        if (ext == null) {
            throw new BizException("身份证明文件类型不合法");
        }
        JSONObject ywJson = JSONUtil.createObj().putOpt("flzldm", "003457").putOpt("fileName", "身份证明" + (front ? "正面" : "反面") + ext).putOpt("file", base64).putOpt("sqduuid", invoiceAgency.getRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "uploadFile");
    }

    /**
     * 上传合同材料
     * @throws Exception
     */
    public static JSONObject uploadContractFile(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user, byte[] fileBytes) throws Exception {
        String base64 = Base64FileUtils.bytesToBase64(fileBytes);
        String ext = Base64FileUtils.getExtByBase64(base64);
        if (ext == null) {
            throw new BizException("合同材料文件类型不合法");
        }
        JSONObject ywJson = JSONUtil.createObj().putOpt("flzldm", "002280").putOpt("fileName", "业务合同" + ext).putOpt("file", base64).putOpt("sqduuid", invoiceAgency.getRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "uploadFile");
    }

    /**
     * 上传其他材料
     * @throws Exception
     */
    public static JSONObject uploadOtherFile(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user, String base64Str) throws Exception {
        String ext = Base64FileUtils.getExtByBase64(base64Str);
        if (ext == null) {
            return null;
        }
        JSONObject ywJson = JSONUtil.createObj().putOpt("flzldm", "003197").putOpt("fileName", "其他材料" + ext).putOpt("file", base64Str).putOpt("sqduuid", invoiceAgency.getRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "uploadFile");
    }

    public static JSONObject getAgencyDetail(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("sqduuid", invoiceAgency.getRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "getFpdksqmx");
    }

    public static JSONObject listAgencyHistory(XhyInvoiceAgencySetting agencySetting, XhyUser user, Date startDate, Date endDate, Integer pageNumber, Integer pageSize) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("dksqrqq", DateUtil.formatDate(startDate)).putOpt("dksqrqz", DateUtil.formatDate(endDate)).putOpt("pageNumber", pageNumber).putOpt("pageSize", pageSize);
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "listFpdksqxx");
    }

    public static JSONObject getAgencyPayCode(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("dksqduuid", invoiceAgency.getTaxRequestId());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "hqjkewm");
    }

    public static JSONObject getPayResult(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("dzsphm", invoiceAgency.getETaxNo());
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "jyZtbmcl");
    }

    public static JSONObject agencyInvoice(XhyInvoiceAgency invoiceAgency, XhyInvoiceAgencySetting agencySetting, XhyUser user) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("sqduuid", invoiceAgency.getRequestId());
        JSONObject dkqdfp = request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "dkqdfp");
        ywJson = JSONUtil.createObj().putOpt("jshj", invoiceAgency.getAmount()).putOpt("xsfnsrsbh", invoiceAgency.getRequestId());
        ywJson.putAll(dkqdfp);
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "hqdkfpbswj");
    }

    public static JSONObject getAgencyInvoiceFile(XhyInvoiceAgencySetting agencySetting, XhyUser user, JSONObject info) throws Exception {
        JSONObject ywJson = JSONUtil.createObj().putOpt("fphm", info.getStr("fphm")).putOpt("kprq", info.getStr("kprq")).putOpt("jshj", info.getStr("jshj")).putOpt("xsfnsrsbh", info.getStr("xsfnsrsbh"));
        return request(ywJson, user.getIdCard(), agencySetting.taxBureauCode(), "hqdkfpbswj");
    }
}
