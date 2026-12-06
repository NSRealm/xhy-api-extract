package com.shy.db.service;

import com.shy.common.entity.WxAMPLinkResult;
import com.shy.common.entity.WxMpMaterialNews;
import com.shy.db.entity.ZpOpenTester;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizerInfo;
import com.alibaba.fastjson.JSONObject;
import me.chanjar.weixin.open.bean.result.WxFastMaCheckNickameResult;
import me.chanjar.weixin.open.bean.result.WxFastMaSetNickameResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaDomainResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/11
 */
public interface WxOpenApiService {

    void addTester(ZpOpenTester tester);

    void deleteTester(ZpOpenTester tester);

    List<ZpOpenTester> getTesterList(Integer shId, String appId);

    Integer sendTmpMsg(String appId, String openIds,
                       String message, String title);

    String getAuthorizerInfo(String appId);

    String gotoAuthUrl(Integer id, String host, String authType, Integer branchId);

    void jump(String authorizationCode, Integer id,
              Integer branchId);

    WxOpenMaDomainResult setMinaDomain(WxOpenMaService wxMaService) throws WxErrorException;

    /**
     * add 小程序服务器域名（request / wss / upload / download），domains 必填，逗号分隔。
     */
    void addMiniProgramServerDomains(Integer shId, String domains) throws WxErrorException;

    /**
     * add 小程序业务域名（web-view），domains 必填，逗号分隔。
     */
    void addMiniProgramWebViewDomains(Integer shId, String domains) throws WxErrorException;

    /**
     * 批量 add 服务器域名，domains 必填；返回失败的 shId 列表。
     */
    List<Integer> batchAddMiniProgramServerDomains(String domains);

    /**
     * 批量 add 业务域名，domains 必填；返回失败的 shId 列表。
     */
    List<Integer> batchAddMiniProgramWebViewDomains(String domains);

    Object getVersion(Integer shId);

    WxOpenAuthorizerInfo getMpInfo(String appId);

    /**
     * 官网 JS-SDK 签名。只看待签名 url 的 host，不看该客户在后台有没有自有域名。
     * 预览域名（wx.share.previewDomains）一律用学会易 wx.share.mpAppId 直连；secret 未配置时 enabled=false，不改用客户公众号。
     * 其它 host 才按站点表反查 shId，从授权表取客户自己的号。
     * Referer/Origin 必须与 url 同域，并按 IP 限流。失败也返回 200，enabled=false。
     * 返回 enabled、appId、timestamp、nonceStr、signature，不返回 ticket 和 secret。
     */
    Map<String, Object> createJsSdkSignature(String url);

    List<WxAMPLinkResult> getMiniApp(String appId);

    String bindingMiniApp(String appId, String minaAppId);

    List<WxMpMaterialNews> getMaterialNews(String appId, Integer page,
                                           Integer size);

    String getNewsByMediaId(String appId, String mediaId, String title);

    String addWebDomain(Integer shId, String webDomain) throws WxErrorException;

    WxMpMaterialUploadResult uploadImg(MultipartFile img, String appId) throws IOException, WxErrorException;

    Integer sendSingleTmpMsg(String mpAppId, String mpOpenId, String msg, String mpTemplateId);

    String getMpTemplateId(String appId, String title);

    /**
     * 获取复用公众号主体快速注册小程序的授权页面 URL
     *
     * @param shId         商会 id
     * @param mpAppId      公众号 appid（用于复用资质）
     * @param host         回调域名，需与微信开放平台登录授权发起页域名一致
     * @param copyWxVerify 是否复用公众号的资质进行微信认证 1:申请 0:不申请
     * @return 授权页面 URL，前端可跳转
     */
    String getFastRegisterAuthUrl(Integer shId, String mpAppId, String host, Integer copyWxVerify);

    /**
     * 复用公众号主体快速注册小程序 - 授权回调后完成注册
     *
     * @param ticket   公众号扫码授权的凭证（回调时携带）
     * @param shId     商会 id
     * @param mpAppId  公众号 appid
     */
    void fastRegisterByTicket(String ticket, Integer shId, String mpAppId);

    /**
     * 获取小程序账号基本信息（微信 getaccountbasicinfo），返回接口原始 JSON 字符串。
     */
    String getMiniProgramAccountBasicInfoRaw(String appId) throws WxErrorException;

    /**
     * 小程序名称检测（微信 checkwxverifynickname）。
     */
    WxFastMaCheckNickameResult checkMiniProgramNickname(String appId, String nickName) throws WxErrorException;

    /**
     * 上传小程序改名用临时图片素材（微信 cgi-bin/media/upload，type=image）。类型与大小由前端校验。
     */
    String uploadMiniProgramTempImage(String appId, MultipartFile file) throws IOException, WxErrorException;

    /**
     * 上传小程序头像用临时图片素材（同上）。类型与大小由前端校验。
     * 与 {@link #uploadMiniProgramTempImage} 为同一微信能力，仅语义区分调用场景。
     */
    default String uploadMiniProgramHeadImageTemp(String appId, MultipartFile file)
            throws IOException, WxErrorException {
        return uploadMiniProgramTempImage(appId, file);
    }

    /**
     * 小程序认证上传补充材料（微信 wxa/sec/uploadauthmaterial，multipart 字段 media；与改名临时素材接口不同）。
     *
     * @return 微信返回的 mediaid，用于认证 auth_data 中的资质等字段
     */
    String uploadMiniProgramWxAuthMaterial(String appId, MultipartFile file) throws IOException, WxErrorException;

    /**
     * 修改小程序头像（微信 cgi-bin/account/modifyheadimage，需 authorizer_access_token 取得的 media_id）。
     *
     * @return 微信返回 JSON（含 errcode、errmsg）
     */
    JSONObject setMiniProgramHeadImage(String appId, String headImgMediaId,
                                       String x1, String y1, String x2, String y2) throws WxErrorException;

    /**
     * 设置小程序功能介绍（微信 cgi-bin/account/modifysignature）。
     *
     * @return 微信返回 JSON（含 errcode、errmsg）；参见开放平台文档注意事项与 53200/53201/53204 等错误码
     */
    JSONObject setMiniProgramSignature(String appId, String signature) throws WxErrorException;

    /**
     * 设置小程序名称（微信 setnickname）。材料字段按主体类型传入，未使用传空串。
     */
    WxFastMaSetNickameResult setMiniProgramNickname(String appId, String nickName,
                                                    String idCardMediaId, String licenseMediaId,
                                                    String namingOtherStuff1, String namingOtherStuff2) throws WxErrorException;

    /**
     * 查询小程序名称审核状态（微信 api_wxa_querynickname / getNickNameStatus）。
     *
     * @return 微信原始 JSON（含 errcode、nickname、audit_stat、fail_reason、create_time、audit_time 等）
     */
    JSONObject queryMiniProgramNicknameAuditStatus(String appId, long auditId) throws WxErrorException;

    /**
     * 从基本信息原始 JSON 解析 principal_type：0 个人 1 企业 2 媒体 3 政府 4 其他组织；解析失败返回 null。
     */
    Integer parsePrincipalTypeFromBasicInfoRaw(String basicInfoRaw);

    /**
     * 小程序微信认证：首次 POST {@code https://api.weixin.qq.com/wxa/sec/wxaauth}；若 {@code auth_data} 含非空 {@code taskid} 则走打回重审
     * {@code https://api.weixin.qq.com/wxa/sec/reauth}。均使用代小程序的 authorizer_access_token。
     * <p>
     * {@code authData} 须与官方文档 {@code Body.auth_data} 字段一致（如 customer_type、contact_info、pay_type 等），
     * 由调用方按主体类型组装；{@code pay_type=1} 时实现类会写入 {@code service_appid} 并忽略请求中的同名字段。
     *
     * @param appId    小程序 appId
     * @param authData 认证资料，将作为 JSON 根下 {@code auth_data} 发送
     * @return 微信返回 JSON（含 errcode、errmsg；成功时含 taskid、auth_url）
     */
    JSONObject submitMiniProgramWxaAuth(String appId, JSONObject authData) throws WxErrorException;

    /**
     * 小程序认证进度查询（开放平台 secwxaapi_queryauth）：POST {@code https://api.weixin.qq.com/wxa/sec/queryauth}。
     *
     * @param appId  小程序 appId
     * @param taskid 认证任务 id
     * @return 微信返回 JSON（含 task_status、apply_status、auth_url、refill_reason、fail_reason 等）
     */
    JSONObject queryMiniProgramWxaAuthProgress(String appId, String taskid) throws WxErrorException;
}
