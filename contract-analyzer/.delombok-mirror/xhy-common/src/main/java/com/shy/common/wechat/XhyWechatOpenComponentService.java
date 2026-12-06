package com.shy.common.wechat;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.impl.WxOpenComponentServiceImpl;
import me.chanjar.weixin.open.bean.WxOpenCreateResult;
import me.chanjar.weixin.open.bean.WxOpenGetResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/14
 */
public class XhyWechatOpenComponentService extends WxOpenComponentServiceImpl {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public XhyWechatOpenComponentService(WxOpenService wxOpenService) {
        super(wxOpenService);
    }

    @Override
    public WxOpenCreateResult createOpenAccount(String appId, String appIdType) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("appid", appId);

        String json = post(CREATE_OPEN_URL, param.toString(), "access_token", appId, 1);

        return WxOpenCreateResult.fromJson(json);
    }

    public void addWebDomain(String appId, String domain) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("action", "add");
        param.addProperty("is_modify_published_together", "true");
        param.addProperty("wxa_jump_h5_domain", domain);

        String ADD_WEB_DOMAIN = "https://api.weixin.qq.com/cgi-bin/component/modify_wxa_jump_domain";
        String json = post(ADD_WEB_DOMAIN, param.toString(), "access_token", appId, 1);
        logger.info("=====添加业务域名结果：{}", json);
    }

    @Override
    public Boolean bindOpenAccount(String appId, String appIdType, String openAppid) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("appid", appId);
        param.addProperty("open_appid", openAppid);

        String json = post(BIND_OPEN_URL, param.toString(), "access_token", appId, 1);
        WxOpenResult wxOpenResult = WxOpenResult.fromJson(json);
        return wxOpenResult == null || !wxOpenResult.isSuccess();
    }

    @Override
    public Boolean unbindOpenAccount(String appId, String appIdType, String openAppid) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("appid", appId);
        param.addProperty("open_appid", openAppid);

        String json = post(UNBIND_OPEN_URL, param.toString(), "access_token", appId, 1);

        return WxOpenResult.fromJson(json).isSuccess();
    }

    @Override
    public WxOpenGetResult getOpenAccount(String appId, String appIdType) throws WxErrorException {
        JsonObject param = new JsonObject();
        param.addProperty("appid", appId);

        String json = post(GET_OPEN_URL, param.toString(), "access_token", appId, 1);
        return WxOpenGetResult.fromJson(json);
    }

    private String post(String uri, String postData, String accessTokenKey, String appId, int retry) throws WxErrorException {
        if (retry > 3) {
            return null;
        }
        String componentAccessToken = getAuthorizerAccessToken(appId, false);
        String uriWithComponentAccessToken = uri + (uri.contains("?") ? "&" : "?") + accessTokenKey + "="
                + componentAccessToken;
        try {
            return getWxOpenService().post(uriWithComponentAccessToken, postData);
        } catch (WxErrorException e) {
            WxError error = e.getError();
            logger.error(error.getErrorMsg());
            /*
             * 发生以下情况时尝试刷新access_token 40001 获取access_token时AppSecret错误，或者access_token无效
             * 42001 access_token超时 40014
             * 不合法的access_token，请开发者认真比对access_token的有效性（如是否过期），或查看是否正在为恰当的公众号调用接口
             */
            if (error.getErrorCode() == 42001 || error.getErrorCode() == 40001 || error.getErrorCode() == 40014) {
                // 强制设置wxMpConfigStorage它的access token过期了，这样在下一次请求里就会刷新access token
                this.getWxOpenConfigStorage().expireComponentAccessToken();
                if (this.getWxOpenConfigStorage().autoRefreshToken()) {
                    return this.post(uri, postData, accessTokenKey, appId, retry + 1);
                }
            }
            return null;
        }
    }
}
