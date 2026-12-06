package com.shy.superAdmin.controller;

import cn.binarywang.wx.miniapp.bean.WxMaAuditMediaUploadResult;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.*;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.entity.ZpOpenTester;
import com.shy.db.service.WxOpenApiService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ChamberMinaVersionService;
import com.shy.db.service.WxOpenService;
import com.shy.superAdmin.entity.OpenDomain;
import com.shy.superAdmin.service.SuperChamberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.WxOpenMaCodeTemplate;
import me.chanjar.weixin.open.bean.ma.WxMaOpenCommitExtInfo;
import me.chanjar.weixin.open.bean.ma.WxMaOpenWindow;
import me.chanjar.weixin.open.bean.message.WxOpenMaSubmitAuditMessage;
import me.chanjar.weixin.open.bean.result.*;
import org.apache.commons.io.IOUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequestMapping("/superAdmin/api")
@RestController
public class SuperWxMaController {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /** 与 admin 改名材料一致：单文件不超过 10M */
    private static final long NICKNAME_TEMP_IMAGE_MAX_BYTES = 10L * 1024 * 1024;
    /** 与 admin 头像一致：单图不超过 2M */
    private static final long HEAD_TEMP_IMAGE_MAX_BYTES = 2L * 1024 * 1024;
    /** 微信认证补充材料 uploadauthmaterial：单图不超过 2M，官方列 PNG/JPEG/JPG/GIF */
    private static final long WX_AUTH_MATERIAL_MAX_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_MINIPROGRAM_IMAGE_EXTS =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("bmp", "png", "jpg", "gif")));
    private static final Set<String> ALLOWED_WX_AUTH_MATERIAL_IMAGE_EXTS =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("png", "jpg", "gif")));

    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ChamberMinaVersionService chamberMinaVersionService;
    @Resource
    private WxOpenService wxOpenService;
    @Resource
    private WxOpenApiService wxOpenApiService;
    @Resource
    private SuperChamberService superChamberService;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;

    @Value("${openHost}")
    private String openHost;

    @GetMapping("/auth/goto_auth_url123")
    public void gotoAuthUrl123(@RequestParam("id") Integer id, HttpServletResponse response)
            throws WxErrorException, IOException {
        String url = "http://wx.zhipingtech.net/api/auth/jump?id=" + id;
        logger.info("==the url is:{}", url);
        url = wxOpenService.getWxOpenComponentService().getPreAuthUrl(url);
        if (url != null) {
            response.sendRedirect(url);
        }
    }

    //系统管理员获取指定商会授权基本信息
    @GetMapping("/getAuthorizerBaseInfo")
    public Object getAuthorizerBaseInfo(@RequestParam String appId, @RequestParam Integer shId)
            throws WxErrorException {
        WxOpenAuthorizerInfoResult authorizerInfo = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
        return ResponseUtil.ok(authorizerInfo);
    }

    //获取体验用户
    @GetMapping("/getTesterList")
    public Object getTesterList(@RequestParam String appId, @RequestParam Integer shId) {
        List<ZpOpenTester> tester = wxOpenApiService.getTesterList(shId, appId);
        return ResponseUtil.ok(tester);
    }

    @GetMapping("/getVersions")
    public Object getVersions() {
        List<String> versions = chamberMinaVersionService.getExistVersions();
        return ResponseUtil.ok(versions);
    }

    //获取所有商会小程序版本信息
    @GetMapping("/getAllVersionList")
    public Object getAllVersionList(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer limit,
                                    @RequestParam(required = false) String version,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(required = false) Integer auditStatus,
                                    @RequestParam(required = false) String orderBy,
                                    @RequestParam(required = false) String sortOrder,
                                    @LoginInfo XhyPrincipal principal) {
        Map<String, Object> result = new HashMap<>(2);
        List<ZpChamberVersion> versionLs = chamberMinaVersionService.getAllVersionList(principal, name, version, page, limit, auditStatus, orderBy, sortOrder);
        PageInfo<ZpChamberVersion> info = new PageInfo<>(versionLs);
        result.put("total", info.getTotal());
        result.put("items", versionLs);
        return ResponseUtil.ok(result);
    }

    //更新商会小程序版本信息的管理员备注
    @PostMapping("/updateNote")
    public Object updateAdminNote(@RequestParam Integer id, @RequestParam String adminNote) {
        chamberMinaVersionService.updateAdminNote(id, adminNote);
        return ResponseUtil.ok();
    }

    /**
     * 查询小程序认证信息（获取基本信息），将微信返回的认证相关信息写入 zp_chamber_version.wx_auth_info（JSON）并返回
     * 使用 wxJava 的 WxOpenMaService.getAccountBasicInfo() 接口
     */
    @GetMapping("/getAccountBasicInfo")
    @Operation(summary = "查询小程序认证信息")
    public Object getAccountBasicInfo(@RequestParam Integer shId, @RequestParam String appId) throws WxErrorException {
        String response = wxOpenApiService.getMiniProgramAccountBasicInfoRaw(appId);

        JSONObject json = JSONObject.parseObject(response);
        if (json.getInteger("errcode") != null && json.getInteger("errcode") != 0) {
            return ResponseUtil.fail(json.getInteger("errcode"), json.getString("errmsg"));
        }

        Long annualReviewEndTime = null;
        JSONObject wxVerifyInfo = json.getJSONObject("wx_verify_info");
        if (wxVerifyInfo != null && wxVerifyInfo.containsKey("annual_review_end_time")) {
            annualReviewEndTime = wxVerifyInfo.getLong("annual_review_end_time");
        }

        JSONObject wxAuthStore = new JSONObject();
        wxAuthStore.put("syncedAt", System.currentTimeMillis());
        wxAuthStore.put("annualReviewEndTime", annualReviewEndTime);
        wxAuthStore.put("basicInfo", json);
        String wxAuthJson = wxAuthStore.toJSONString();
        chamberMinaVersionService.updateWxAuthInfo(shId, wxAuthJson);

        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        Map<String, Object> result = new HashMap<>(8);
        result.put("basicInfo", json);
        result.put("annualReviewEndTime", annualReviewEndTime);
        result.put("wxAuthInfo", wxAuthJson);
        try {
            WxOpenMaCategoryListResult categoryListResult = maService.getCategoryList();
            result.put("categoryList", categoryListResult);
        } catch (Exception e) {
            logger.warn("getCategoryList failed, appId={}", appId, e);
        }
        try {
            WxOpenAuthorizerInfoResult auth = wxOpenService.getWxOpenComponentService().getAuthorizerInfo(appId);
            if (auth != null && auth.getAuthorizerInfo() != null) {
                Map<String, Object> brief = new HashMap<>(4);
                brief.put("nickName", auth.getAuthorizerInfo().getNickName());
                brief.put("headImg", auth.getAuthorizerInfo().getHeadImg());
                result.put("authorizerBrief", brief);
            }
        } catch (Exception e) {
            logger.warn("getAuthorizerInfo failed for brief, appId={}", appId, e);
        }
        return ResponseUtil.ok(result);
    }

    /**
     * 提交小程序微信认证任务（开放平台接口 secwxaapi_wxaauth，POST wxa/sec/wxaauth）。
     * 文档：开放平台「小程序认证」secwxaapi_wxaauth（wxa/sec/wxaauth）。
     * <p>
     * 第三方平台需具备权限集 18；使用 authorizer_access_token，由 WxJava 代取。
     * <p>
     * 请求 JSON 示例：
     * <pre>{@code
     * {
     *   "shId": 123,
     *   "appId": "wx...",
     *   "authData": {
     *     "customer_type": 1,
     *     "contact_info": { "name": "...", "email": "..." },
     *     "account_name": "...",
     *     "account_name_type": 1,
     *     "pay_type": 2,
     *     "third_party_phone": "...",
     *     "invoice_info": { "invoice_type": 1 },
     *     "qualification": "media_id..."
     *   }
     * }
     * }</pre>
     * <ul>
     *   <li>{@code pay_type=1}（服务商预购包）时由服务端写入 {@code service_appid}（见 {@code WxOpenApiServiceImpl} 常量）；代缴时可不传 {@code invoice_info}。</li>
     *   <li>打回重审时 {@code authData.taskid} 必填，服务端走微信 {@code wxa/sec/reauth}；无 taskid 时走 {@code wxa/sec/wxaauth}。</li>
     *   <li>非个人主体须传主体资质 {@code qualification}（media_id）；个人可选 {@code auth_identification}、{@code auth_ident_material}。</li>
     * </ul>
     * <p>
     * 成功时返回 {@code taskid}、{@code authUrl}（管理员授权链接，须在 24 小时内完成授权与支付），
     * 并合并写入 {@code zp_chamber_version.wx_progress_refs}：{@code wxaAuthTaskId}、{@code wxaAuthUrl}（微信 {@code auth_url}）、{@code wxaAuthSubmitAt}（毫秒时间戳）。
     * <p>
     * TODO 可选：对接组件接收授权事件 {@code notify_3rd_wxa_auth} 更新进度（task_status / apply_status）。
     */
    @PostMapping("/submitWxaAuth")
    @Operation(summary = "提交小程序微信认证（wxa/sec/wxaauth）")
    public Object submitWxaAuth(@RequestBody JSONObject body) {
        Integer shId = body.getInteger("shId");
        String appId = body.getString("appId");
        JSONObject authData = body.getJSONObject("authData");
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        if (authData == null || authData.isEmpty()) {
            return ResponseUtil.fail(443, "缺少认证资料 authData");
        }
        try {
            JSONObject wx = wxOpenApiService.submitMiniProgramWxaAuth(appId, authData);
            Integer ec = wx.getInteger("errcode");
            if (ec != null && ec != 0) {
                return ResponseUtil.fail(ec, StringUtils.defaultIfBlank(wx.getString("errmsg"), "微信返回错误"));
            }
            JSONObject wxaAuthRefs = new JSONObject();
            wxaAuthRefs.put("wxaAuthTaskId", wx.getString("taskid"));
            wxaAuthRefs.put("wxaAuthUrl", wx.getString("auth_url"));
            wxaAuthRefs.put("wxaAuthSubmitAt", System.currentTimeMillis());
            chamberMinaVersionService.mergeWxProgressRefs(shId, wxaAuthRefs);
            Map<String, Object> data = new HashMap<>(8);
            data.put("taskid", wx.getString("taskid"));
            data.put("authUrl", wx.getString("auth_url"));
            data.put("raw", wx);
            return ResponseUtil.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    /**
     * 小程序认证进度查询（微信 wxa/sec/queryauth，secwxaapi_queryauth）。
     * 返回 {@code task_status}、{@code apply_status}、{@code auth_url}、{@code refill_reason}、{@code fail_reason} 等，参见开放平台文档。
     */
    @GetMapping("/queryWxaAuthProgress")
    @Operation(summary = "查询小程序微信认证进度（wxa/sec/queryauth）")
    public Object queryWxaAuthProgress(@RequestParam Integer shId,
                                       @RequestParam String appId,
                                       @RequestParam String taskId) {
        if (StringUtils.isBlank(taskId)) {
            return ResponseUtil.fail(443, "缺少 taskId");
        }
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        try {
            JSONObject wx = wxOpenApiService.queryMiniProgramWxaAuthProgress(appId, taskId.trim());
            Integer ec = wx.getInteger("errcode");
            if (ec != null && ec != 0) {
                return ResponseUtil.fail(ec, StringUtils.defaultIfBlank(wx.getString("errmsg"), "微信返回错误"));
            }
            Map<String, Object> data = new HashMap<>(12);
            data.put("taskStatus", wx.getInteger("task_status"));
            data.put("applyStatus", wx.getInteger("apply_status"));
            data.put("authUrl", wx.getString("auth_url"));
            data.put("orderid", wx.get("orderid"));
            data.put("refillReason", wx.getString("refill_reason"));
            data.put("failReason", wx.getString("fail_reason"));
            data.put("raw", wx);
            return ResponseUtil.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    private boolean assertShAppIdMatches(Integer shId, String appId) {
        if (shId == null || StringUtils.isBlank(appId)) {
            return false;
        }
        TkChamber chamber = chamberService.findById(shId);
        return chamber != null && appId.equals(chamber.getAppid());
    }

    private static int wxOpenResultErrCode(String errcode) {
        if (StringUtils.isBlank(errcode)) {
            return 0;
        }
        try {
            return Integer.parseInt(errcode);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** 微信 modifysignature 常见业务错误码（文档：设置小程序介绍） */
    private static String mapModifySignatureErrMsg(int errcode, String raw) {
        switch (errcode) {
            case 53200:
                return "本月功能介绍修改次数已用完，请下个月再试";
            case 53201:
                return "功能介绍内容命中黑名单关键字，请修改后再试";
            case 53204:
                return "功能介绍不合法：长度须在 4～120 个字符，须为合法 UTF-8，且至少包含 4 个汉字";
            case 40097:
                return "参数错误，请检查介绍内容";
            default:
                return StringUtils.defaultIfBlank(raw, "设置功能介绍失败");
        }
    }

    /**
     * 小程序名称检测（微信 checkwxverifynickname），业务错误码在 data.errcode 中返回，便于前端展示。
     */
    @PostMapping("/checkMiniProgramNickname")
    @Operation(summary = "小程序名称检测")
    public Object checkMiniProgramNickname(@RequestParam Integer shId,
                                           @RequestParam String appId,
                                           @RequestParam String nickName) {
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        if (StringUtils.isBlank(nickName)) {
            return ResponseUtil.fail(443, "请输入小程序名称");
        }
        try {
            WxFastMaCheckNickameResult r = wxOpenApiService.checkMiniProgramNickname(appId, nickName.trim());
            Map<String, Object> data = new HashMap<>(6);
            data.put("errcode", wxOpenResultErrCode(r.getErrcode()));
            data.put("errmsg", r.getErrmsg());
            data.put("hitCondition", r.isHitCondition());
            data.put("wording", r.getWording());
            return ResponseUtil.ok(data);
        } catch (WxErrorException e) {
            Map<String, Object> data = new HashMap<>(6);
            data.put("errcode", e.getError().getErrorCode());
            data.put("errmsg", e.getError().getErrorMsg());
            data.put("hitCondition", false);
            data.put("wording", "");
            return ResponseUtil.ok(data);
        }
    }

    /**
     * 上传小程序改名用临时图片素材（微信 media/upload?type=image）。校验扩展名 bmp/png/jpeg/jpg/gif、单文件不超过 10M。
     */
    @PostMapping("/uploadMiniProgramNicknameMaterial")
    @Operation(summary = "上传小程序改名临时素材")
    public Object uploadMiniProgramNicknameMaterial(@RequestPart MultipartFile file,
                                                    @RequestParam Integer shId,
                                                    @RequestParam String appId) {
        return doUploadMiniProgramTempImageMaterial(file, shId, appId,
                wxOpenApiService::uploadMiniProgramTempImage, "uploadMiniProgramNicknameMaterial",
                SuperWxMaController::validateNicknameTempImageMaterial);
    }

    /**
     * 上传小程序头像用临时图片素材（微信 media/upload?type=image）。校验同上格式、单图不超过 2M（正方形仍由前端在提交前校验）。
     */
    @PostMapping("/uploadMiniProgramHeadImageMaterial")
    @Operation(summary = "上传小程序头像临时素材")
    public Object uploadMiniProgramHeadImageMaterial(@RequestPart MultipartFile file,
                                                     @RequestParam Integer shId,
                                                     @RequestParam String appId) {
        return doUploadMiniProgramTempImageMaterial(file, shId, appId,
                wxOpenApiService::uploadMiniProgramHeadImageTemp, "uploadMiniProgramHeadImageMaterial",
                SuperWxMaController::validateHeadImageTempMaterial);
    }

    /**
     * 小程序认证上传补充材料（微信 wxa/sec/uploadauthmaterial，字段 media）。与改名临时素材（cgi-bin/media/upload）不同。
     */
    @PostMapping("/uploadMiniProgramWxAuthMaterial")
    @Operation(summary = "上传小程序微信认证补充材料")
    public Object uploadMiniProgramWxAuthMaterial(@RequestPart MultipartFile file,
                                                  @RequestParam Integer shId,
                                                  @RequestParam String appId) {
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        try {
            validateWxAuthMaterialImage(file);
            String mediaId = wxOpenApiService.uploadMiniProgramWxAuthMaterial(appId, file);
            Map<String, Object> data = new HashMap<>(2);
            data.put("mediaId", mediaId);
            return ResponseUtil.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        } catch (IOException e) {
            logger.error("uploadMiniProgramWxAuthMaterial", e);
            return ResponseUtil.fail(-1, "上传失败");
        }
    }

    private Object doUploadMiniProgramTempImageMaterial(MultipartFile file, Integer shId, String appId,
                                                        MiniProgramTempImageUploader uploader, String logName,
                                                        MiniProgramTempImagePreValidator preValidator) {
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        try {
            preValidator.validate(file);
            String mediaId = uploader.upload(appId, file);
            Map<String, Object> data = new HashMap<>(2);
            data.put("mediaId", mediaId);
            return ResponseUtil.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        } catch (IOException e) {
            logger.error(logName, e);
            return ResponseUtil.fail(-1, "上传失败");
        }
    }

    @FunctionalInterface
    private interface MiniProgramTempImageUploader {
        String upload(String appId, MultipartFile file) throws IOException, WxErrorException;
    }

    @FunctionalInterface
    private interface MiniProgramTempImagePreValidator {
        void validate(MultipartFile file);
    }

    /**
     * 与 WxOpenApiServiceImpl.normalizeUploadFileTypeFromOriginalFilename 规则一致，用于入口白名单校验。
     */
    private static String normalizedImageExtFromOriginalFilename(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return null;
        }
        String base = originalFilename.trim();
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0 && slash < base.length() - 1) {
            base = base.substring(slash + 1);
        }
        int dot = base.lastIndexOf('.');
        if (dot < 0 || dot >= base.length() - 1) {
            return null;
        }
        String ext = base.substring(dot + 1).toLowerCase().trim();
        if (!ext.matches("[a-z0-9]{1,8}")) {
            return null;
        }
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        return ext;
    }

    private static void validateNicknameTempImageMaterial(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }
        String ext = normalizedImageExtFromOriginalFilename(file.getOriginalFilename());
        if (ext == null || !ALLOWED_MINIPROGRAM_IMAGE_EXTS.contains(ext)) {
            throw new IllegalArgumentException("仅支持 bmp、png、jpeg、jpg、gif");
        }
        if (file.getSize() > NICKNAME_TEMP_IMAGE_MAX_BYTES) {
            throw new IllegalArgumentException("文件不能超过 10M");
        }
    }

    private static void validateHeadImageTempMaterial(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的图片");
        }
        String ext = normalizedImageExtFromOriginalFilename(file.getOriginalFilename());
        if (ext == null || !ALLOWED_MINIPROGRAM_IMAGE_EXTS.contains(ext)) {
            throw new IllegalArgumentException("图片格式须为 png、bmp、jpeg、jpg、gif");
        }
        if (file.getSize() > HEAD_TEMP_IMAGE_MAX_BYTES) {
            throw new IllegalArgumentException("图片不可大于 2M");
        }
    }

    private static void validateWxAuthMaterialImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的图片");
        }
        String ext = normalizedImageExtFromOriginalFilename(file.getOriginalFilename());
        if (ext == null || !ALLOWED_WX_AUTH_MATERIAL_IMAGE_EXTS.contains(ext)) {
            throw new IllegalArgumentException("认证补充材料仅支持 png、jpeg、jpg、gif（单张不超过 2M）");
        }
        if (file.getSize() > WX_AUTH_MATERIAL_MAX_BYTES) {
            throw new IllegalArgumentException("图片不可大于 2M");
        }
    }

    /**
     * 修改小程序头像（微信 cgi-bin/account/modifyheadimage）。裁剪坐标 x1,y1,x2,y2 为 [0,1] 内字符串，由前端传入。
     */
    @PostMapping("/setMiniProgramHeadImage")
    @Operation(summary = "修改小程序头像")
    public Object setMiniProgramHeadImage(@RequestBody JSONObject body) {
        Integer shId = body.getInteger("shId");
        String appId = body.getString("appId");
        String headImgMediaId = body.getString("headImgMediaId");
        String x1 = body.getString("x1");
        String y1 = body.getString("y1");
        String x2 = body.getString("x2");
        String y2 = body.getString("y2");
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        try {
            JSONObject wx = wxOpenApiService.setMiniProgramHeadImage(appId, headImgMediaId, x1, y1, x2, y2);
            Map<String, Object> data = new HashMap<>(4);
            data.put("errcode", wx.getInteger("errcode"));
            data.put("errmsg", wx.getString("errmsg"));
            Integer ec = wx.getInteger("errcode");
            if (ec != null && ec != 0) {
                return ResponseUtil.fail(ec, wx.getString("errmsg"));
            }
            return ResponseUtil.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    /**
     * 设置小程序功能介绍（微信 cgi-bin/account/modifysignature）。额度与合法性以微信为准；参见开放平台文档错误码 53200、53201、53204 等。
     */
    @PostMapping("/setMiniProgramSignature")
    @Operation(summary = "设置小程序功能介绍")
    public Object setMiniProgramSignature(@RequestBody JSONObject body) {
        Integer shId = body.getInteger("shId");
        String appId = body.getString("appId");
        String signature = body.getString("signature");
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        try {
            JSONObject wx = wxOpenApiService.setMiniProgramSignature(appId, signature);
            Integer ec = wx.getInteger("errcode");
            if (ec != null && ec != 0) {
                String msg = mapModifySignatureErrMsg(ec, wx.getString("errmsg"));
                return ResponseUtil.fail(ec, msg);
            }
            return ResponseUtil.ok(wx);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.fail(443, e.getMessage());
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    /**
     * 设置小程序名称（微信 setnickname）。hitCondition 为 true 时需传 primaryMediaId（个人号对应 id_card，组织对应 license）。
     */
    @PostMapping("/setMiniProgramNickname")
    @Operation(summary = "设置小程序名称")
    public Object setMiniProgramNickname(@RequestBody JSONObject body) {
        Integer shId = body.getInteger("shId");
        String appId = body.getString("appId");
        String nickName = body.getString("nickName");
        Boolean hitCondition = body.getBoolean("hitCondition");
        String primaryMediaId = body.getString("primaryMediaId");
        String supplementMediaId = body.getString("supplementMediaId");
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        if (StringUtils.isBlank(nickName)) {
            return ResponseUtil.fail(443, "请输入小程序名称");
        }
        String rawBasic;
        try {
            rawBasic = wxOpenApiService.getMiniProgramAccountBasicInfoRaw(appId);
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
        Integer principalType = wxOpenApiService.parsePrincipalTypeFromBasicInfoRaw(rawBasic);
        // 微信 principal_type：0 个人 1 企业 2 媒体 3 政府 4 其他组织；仅个人填 id_card
        boolean personal = principalType != null && principalType == 0;

        String idCard = "";
        String license = "";
        String n1 = StringUtils.isBlank(supplementMediaId) ? "" : supplementMediaId.trim();
        if (Boolean.TRUE.equals(hitCondition)) {
            if (StringUtils.isBlank(primaryMediaId)) {
                return ResponseUtil.fail(443, personal ? "请上传身份证照片材料" : "请上传营业执照或组织代码证");
            }
            if (personal) {
                idCard = primaryMediaId.trim();
            } else {
                license = primaryMediaId.trim();
            }
        }
        try {
            WxFastMaSetNickameResult r = wxOpenApiService.setMiniProgramNickname(appId, nickName.trim(),
                    idCard, license, n1, "");
            int code = wxOpenResultErrCode(r.getErrcode());
            if (code != 0) {
                return ResponseUtil.fail(code, StringUtils.defaultIfBlank(r.getErrmsg(), "设置名称失败"));
            }
            if (r.getAuditId() != null) {
                chamberMinaVersionService.mergeWxProgressRef(shId, "nicknameAuditId", r.getAuditId());
            }
            Map<String, Object> data = new HashMap<>(4);
            data.put("auditId", r.getAuditId());
            data.put("wording", r.getWording());
            data.put("directSuccess", r.getAuditId() == null);
            return ResponseUtil.ok(data);
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    /**
     * 查询小程序名称审核状态（微信 getNickNameStatus / api_wxa_querynickname）；审核成功时清除 {@code wx_progress_refs.nicknameAuditId}。
     */
    @PostMapping("/getMiniProgramNicknameAuditStatus")
    @Operation(summary = "查询小程序名称审核状态")
    public Object getMiniProgramNicknameAuditStatus(@RequestBody JSONObject body) {
        Integer shId = body.getInteger("shId");
        String appId = body.getString("appId");
        Long auditId = body.getLong("auditId");
        if (auditId == null && body.containsKey("auditId")) {
            Object raw = body.get("auditId");
            if (raw instanceof Number) {
                auditId = ((Number) raw).longValue();
            } else if (raw instanceof String && StringUtils.isNotBlank((String) raw)) {
                try {
                    auditId = Long.parseLong(((String) raw).trim());
                } catch (NumberFormatException ignored) {
                    auditId = null;
                }
            }
        }
        if (!assertShAppIdMatches(shId, appId)) {
            return ResponseUtil.fail(443, "appId 与商会不匹配");
        }
        if (auditId == null) {
            return ResponseUtil.fail(443, "缺少 auditId");
        }
        try {
            JSONObject j = wxOpenApiService.queryMiniProgramNicknameAuditStatus(appId, auditId);
            Integer ec = j.getInteger("errcode");
            if (ec == null) {
                ec = -1;
            }
            if (ec != 0) {
                return ResponseUtil.fail(ec, StringUtils.defaultIfBlank(j.getString("errmsg"), "查询失败"));
            }
            Integer stat = j.getInteger("audit_stat");
            if (stat != null && stat == 3) {
                chamberMinaVersionService.removeWxProgressRefKey(shId, "nicknameAuditId");
            }
            Map<String, Object> data = new HashMap<>(8);
            data.put("nickname", j.getString("nickname"));
            data.put("auditStat", stat);
            data.put("failReason", j.getString("fail_reason"));
            data.put("createTime", j.get("create_time"));
            data.put("auditTime", j.get("audit_time"));
            data.put("nicknameAuditCleared", stat != null && stat == 3);
            return ResponseUtil.ok(data);
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    @GetMapping("/getIcpEntranceInfo")
    @Operation(summary = "查询小程序ICP备案状态")
    public Object getIcpEntranceInfo(@RequestParam Integer shId, @RequestParam String appId) throws WxErrorException {
        String response = wxOpenService.getIcpEntranceInfo(appId);
        JSONObject json = JSONObject.parseObject(response);
        Integer errcode = json.getInteger("errcode");
        if (errcode != null && errcode != 0) {
            return ResponseUtil.fail(errcode, json.getString("errmsg"));
        }
        JSONObject info = json.getJSONObject("info");
        if (info != null) {
            chamberMinaVersionService.updateIcpInfo(shId, info.toJSONString());
        }
        return ResponseUtil.ok(json);
    }

    @GetMapping("/getAuthorizerInfo")
    public String getAuthorizerInfo(@RequestParam String appId) {
        return wxOpenApiService.getAuthorizerInfo(appId);
    }

    @GetMapping("/auth/goto_auth_url")
    public String goToAuthUrl(@RequestParam("id") Integer id, @RequestParam("host") String host, String authType,
                              @RequestParam(defaultValue = "0") Integer branchId) {
        return wxOpenApiService.gotoAuthUrl(id, host, authType, branchId);
    }

    @GetMapping("/auth/jump")
    public void jump(@RequestParam("auth_code") String authorizationCode, @RequestParam("id") Integer id,
                     @RequestParam(defaultValue = "0") Integer branchId) {
        wxOpenApiService.jump(authorizationCode, id, branchId);
    }

    /**
     * 获取复用公众号主体快速注册小程序的授权页面 URL
     * 参考一键授权 goto_auth_url，返回 URL 供前端跳转
     * redirect_uri 由后端根据当前请求自行拼接
     *
     * @param shId         商会 id
     * @param mpAppId      公众号 appid（用于复用资质，需已授权给第三方平台）
     * @param copyWxVerify 是否复用公众号的资质进行微信认证 1:申请 0:不申请，默认 1
     */
    @GetMapping("/auth/fastRegister/goto_auth_url")
    @Operation(summary = "获取复用公众号快速注册小程序的授权URL")
    public Object getFastRegisterAuthUrl(@RequestParam Integer shId,
                                         @RequestParam String mpAppId,
                                         @RequestParam(defaultValue = "1") Integer copyWxVerify) {
        String url = wxOpenApiService.getFastRegisterAuthUrl(shId, mpAppId, openHost, copyWxVerify);
        if (url == null) {
            return ResponseUtil.fail(-1, "生成授权链接失败");
        }
        return ResponseUtil.ok(url);
    }

    /**
     * 复用公众号主体快速注册小程序 - 授权回调
     * 公众号管理员扫码授权后，微信会跳转至此接口并携带 ticket
     * 授权完成后跳转回超管页，使用请求的 Origin 动态构建跳转地址
     */
    @GetMapping("/auth/fastRegister/jump")
    public void fastRegisterJump(HttpServletRequest request, HttpServletResponse response,
                                 @RequestParam String ticket,
                                 @RequestParam Integer shId,
                                 @RequestParam String mpAppId) throws IOException {
        try {
            wxOpenApiService.fastRegisterByTicket(ticket, shId, mpAppId);
            // 使用请求的 Origin 动态构建跳转地址，否则用 openHost
            String origin = request.getHeader("Origin");
            String base = StringUtils.isNotEmpty(origin) ? origin : openHost;
            String url = base + "/super/#/customer/versionList";
            logger.info("快速注册小程序成功，跳转: {}", url);
            response.sendRedirect(url);
        } catch (Exception e) {
            logger.error("快速注册小程序失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 修改域名信息
     *
     * @param shId
     * @return
     */
    @GetMapping("/modifyDomain")
    public Object modifyDomain(@RequestParam Integer shId) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        WxOpenMaService maService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());

        WxOpenMaDomainResult domain = wxOpenApiService.setMinaDomain(maService);

        return ResponseUtil.ok(domain);
    }

    /**
     * 添加业务域名
     *
     * @param shId
     * @return
     */
    @PostMapping("/addWebDomain")
    public Object addWebDomain(@RequestParam Integer shId, String webDomain) throws WxErrorException {
        String res = wxOpenApiService.addWebDomain(shId, webDomain);
        return ResponseUtil.ok(res);
    }

    //获取小程序版本号信息
    @GetMapping("/getVersion")
    public Object getVersion(@RequestParam Integer shId) {
        Object version = wxOpenApiService.getVersion(shId);
        return ResponseUtil.ok(version);
    }

    //--------------------------------------------------------------------------------------------
    // 获取代码模版库中的所有小程序代码模版
    @GetMapping("/getTemplateList")
    public Object getTemplateList() throws WxErrorException {
        List<WxOpenMaCodeTemplate> templateList = wxOpenService.getWxOpenComponentService().getTemplateList();
        templateList.sort((o1, o2) -> {
            Long id1 = o1.getTemplateId();
            Long id2 = o2.getTemplateId();
            if (id1.equals(id2)) {
                return 0;
            } else {
                // 从大到小
                return id1 > id2 ? -1 : 1;
            }
        });
        return ResponseUtil.ok(templateList);
    }

    /**
     * 删除代码模板库中的指定模板（微信 wxa/deletetemplate，需 component_access_token）。
     */
    @PostMapping("/deleteTemplate")
    @Operation(summary = "删除代码模板")
    public Object deleteTemplate(@RequestParam Long templateId) {
        if (templateId == null || templateId <= 0) {
            return ResponseUtil.fail(443, "templateId 无效");
        }
        try {
            wxOpenService.getWxOpenComponentService().deleteTemplate(templateId);
            return ResponseUtil.ok();
        } catch (WxErrorException e) {
            return ResponseUtil.fail(e.getError().getErrorCode(), e.getError().getErrorMsg());
        }
    }

    /**
     * 拉取第三方平台草稿箱列表，将其中上传时间最新的一条加入代码模板库（gettemplatedraftlist + addtotemplate）。
     *
     * @param templateType 可选，0 普通模板（默认），1 标准模板库，与微信 addtotemplate 一致
     */
    @PostMapping("/promoteLatestDraftToTemplate")
    public Object promoteLatestDraftToTemplate(@RequestParam(required = false) Integer templateType)
            throws WxErrorException {
        List<WxOpenMaCodeTemplate> drafts = wxOpenService.getWxOpenComponentService().getTemplateDraftList();
        if (drafts == null || drafts.isEmpty()) {
            return ResponseUtil.fail(423, "草稿箱为空");
        }
        drafts.sort((a, b) -> {
            long ta = a.getCreateTime() != null ? a.getCreateTime() : 0L;
            long tb = b.getCreateTime() != null ? b.getCreateTime() : 0L;
            int c = Long.compare(tb, ta);
            if (c != 0) {
                return c;
            }
            long ida = a.getDraftId() != null ? a.getDraftId() : 0L;
            long idb = b.getDraftId() != null ? b.getDraftId() : 0L;
            return Long.compare(idb, ida);
        });
        WxOpenMaCodeTemplate latest = drafts.get(0);
        Long draftId = latest.getDraftId();
        if (draftId == null) {
            return ResponseUtil.fail(423, "最新草稿缺少 draftId");
        }
        if (templateType != null) {
            wxOpenService.getWxOpenComponentService().addToTemplate(draftId, templateType);
        } else {
            wxOpenService.getWxOpenComponentService().addToTemplate(draftId);
        }
        Map<String, Object> data = new HashMap<>(6);
        data.put("draftId", draftId);
        data.put("userVersion", latest.getUserVersion());
        data.put("userDesc", latest.getUserDesc());
        data.put("createTime", latest.getCreateTime());
        data.put("sourceMiniProgramAppid", latest.getSourceMiniProgramAppid());
        return ResponseUtil.ok(data);
    }

    //查看域名
    @GetMapping("/getDomain")
    public Object getDomain(@RequestParam String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        WxOpenMaDomainResult domain = wxMaService.getDomain();
        return ResponseUtil.ok(domain);
    }

    /**
     * 设置小程序服务状态
     */
    @PostMapping("/changeVisitstatus")
    public Object changeVisitStatus(@RequestParam Integer shId, @RequestParam Integer status) throws WxErrorException {
        superChamberService.changeVisitStatus(shId, status);
        return ResponseUtil.ok();
    }

    /**
     * 获取商家体验小程序的体验二维码
     *
     * @param appId
     * @return
     */
    @GetMapping("/getTestQrcode")
    public Object getTestQrcode(@RequestParam Integer shId, @RequestParam String appId)
            throws WxErrorException, IOException {
        List<ZpChamberVersion> versionLs = chamberMinaVersionService.getChamberVersionByAppId(appId);
        if (versionLs.size() > 0) {
            String resultUrl;
            //由于重新发布小程序体验二维码会过期，需要重新生成
            WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
            File testQrcode = wxMaService.getTestQrcode(null, null);
            String canonicalPath = testQrcode.getCanonicalPath();
            logger.info("canonicalPath:" + canonicalPath);
            // 以流的形式下载文件。
            InputStream fis = Files.newInputStream(testQrcode.toPath());
            byte[] buffer = IOUtils.toByteArray(fis);
            resultUrl = cosClientUtils.uploadFile(buffer, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
            //更新数据库记录
            ZpChamberVersion version = new ZpChamberVersion();
            version.setQrcodeUrl(resultUrl);
            version.setShId(shId);
            version.setAppId(appId);
            version.setUpdateTime(new Date());
            chamberMinaVersionService.updateChamberVersion(version);
            return ResponseUtil.ok(resultUrl);
        } else {
            return ResponseUtil.fail(-1, "还没上传小程序代码，请先上传");
        }
    }

    //为授权的小程序帐号上传小程序代码
    @GetMapping("/codeCommit")
    public Object codeCommit(@RequestParam Integer shId, Long templateId, String wxVersion, String orgType,
                             String orgName) throws WxErrorException {
        //1.查询商会相关信息
        TkChamber chamber = chamberService.findById(shId);
        String appId = chamber.getAppid();
        if (StringUtils.isEmpty(appId) || StringUtils.isEmpty(chamber.getName())) {
            return ResponseUtil.fail(-2, "请先至设置好小程序AppId");
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        WxMaOpenCommitExtInfo wxExtInfo = WxMaOpenCommitExtInfo.INSTANCE();

        try {
            //插件申请 : 天御验证码
            wxOpenService.applyPlugin(appId, "wxb302e0fc8ab232b4");
        }catch (Exception e){
//            logger.error(e.getMessage(), e);
        }

        //2.设置授权appid
        wxExtInfo.setExtAppid(appId);
        WxMaOpenWindow window = new WxMaOpenWindow();
        //3.设置商会名称
        //小程序商会展示
        window.setNavigationBarTitleText(chamber.getName());
        wxExtInfo.setWindow(window);
        //页面引用会用到
        wxExtInfo.addExt("name", chamber.getName());
        wxExtInfo.addExt("shid", String.valueOf(shId));
        wxExtInfo.addExt("lazyCodeLoading", "requiredComponents");
        //1-商会 2-协会 3-校友会 4-研究会
        wxExtInfo.addExt("orgType", orgType);
        wxExtInfo.addExt("orgName", orgName);
        wxExtInfo.addExt("version", wxVersion);
        wxExtInfo.addExt("env", SpringUtil.getActiveProfile());

        //4.提交代码
        wxMaService.codeCommit(templateId, wxVersion, "上线啦！！！", wxExtInfo);

        Integer orgTypeInt = null;
        try {
            orgTypeInt = Integer.parseInt(orgType);
        } catch (Exception ignored) {}
        ZpChamberVersion chamberVersion = chamberMinaVersionService.addOrUpdateChamberVersion(shId, wxVersion, orgTypeInt, orgName);

        return ResponseUtil.ok(chamberVersion);
    }

    @PostMapping("/updateOrgType")
    @Operation(summary = "更新小程序版本类型")
    public Object updateOrgType(@RequestParam Integer shId,
                                @RequestParam Integer orgType,
                                @RequestParam(required = false) String orgName) {
        chamberMinaVersionService.updateOrgType(shId, orgType, orgName);
        return ResponseUtil.ok();
    }

    //绑定体验用户
    @GetMapping("/bindTester")
    public Object bindTester(@RequestParam Integer shId, @RequestParam String appId, @RequestParam String wechatId)
            throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        logger.info("the bind wechatId is:" + wechatId);
        wxMaService.bindTester(wechatId);
        //插入到数据库表中
        ZpOpenTester tester = new ZpOpenTester();
        tester.setShId(shId);
        tester.setAppId(appId);
        tester.setWechatId(wechatId);
        tester.setAddTime(new Date());
        tester.setDeleted(false);
        tester.setId(UUIDGen.getUUID());
        //插入异常不影响返回结果
        wxOpenApiService.addTester(tester);
        return ResponseUtil.ok();
    }

    //解绑体验用户
    @GetMapping("/unbindTester")
    public Object unbindTester(@RequestParam Integer shId, @RequestParam String appId, @RequestParam String wechatId)
            throws WxErrorException {
        Map<String, Object> resultMap = new HashMap<>();
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        wxMaService.unbindTester(wechatId);
        ZpOpenTester tester = new ZpOpenTester();
        tester.setShId(shId);
        tester.setAppId(appId);
        tester.setWechatId(wechatId);
        //删除异常不影响返回结果
        wxOpenApiService.deleteTester(tester);
        resultMap.put("errmsg", "成功");
        resultMap.put("errno", 0);
        resultMap.put("success", true);
        return resultMap;
    }

    @PostMapping("applyPrivacy")
    public Object applyPrivacy(@RequestParam String appId) throws WxErrorException {
        String res = wxOpenService.applyPrivacy(appId);
        return ResponseUtil.ok(res);
    }

    @GetMapping("getPrivacyStatus")
    public Object getPrivacyStatus(String appId) throws WxErrorException {
        String res = wxOpenService.getPrivacyStatus(appId);
        return ResponseUtil.ok(res);
    }

    @GetMapping("applyPlugin")
    public Object applyPlugin(String appId, String pluginId) throws WxErrorException {
        String res = wxOpenService.applyPlugin(appId, pluginId);
        return ResponseUtil.ok(res);
    }

    @PostMapping("uploadMediaToCodeAudit")
    @Operation(summary = "上传提审素材")
    public Object uploadMediaToCodeAudit(@RequestPart MultipartFile file,@RequestParam String appId) throws WxErrorException, IOException {
        if (file.getOriginalFilename() == null) {
            return ResponseUtil.fail(-1, "<文件读取失败>");
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService()
                .getWxMaServiceByAppid(appId);
        File tmpFile = FileUtils.createTmpFile(file.getInputStream(), FileUtils.getExt(file.getOriginalFilename()));
        WxMaAuditMediaUploadResult uploadedMedia = wxMaService.uploadMedia(tmpFile);
        return ResponseUtil.ok(uploadedMedia);
    }

    //将第三方提交的代码包提交审核
    @PostMapping("/submitAudit")
    @Operation(summary = "将第三方提交的代码包提交审核")
    public Object submitAudit(@RequestBody OpenDomain openDomain) throws WxErrorException {
        try {
            String res = wxOpenService.setPrivacySetting(openDomain.getAppId());
            logger.info("=================appId：{},隐私设置结果：{}", openDomain.getAppId(), res);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService()
                .getWxMaServiceByAppid(openDomain.getAppId());
        WxOpenMaSubmitAuditMessage submitAuditMessage = new WxOpenMaSubmitAuditMessage();
        BeanUtils.copyProperties(openDomain, submitAuditMessage);
        WxOpenMaSubmitAuditResult submitAuditResult = wxMaService.submitAudit(submitAuditMessage);
        logger.info("the submitAudit is:" + submitAuditResult);
        //提交成功后，插入到数据库,不影响结果返回
        ZpChamberVersion version = new ZpChamberVersion();
        version.setShId(openDomain.getShId());
        version.setAppId(openDomain.getAppId());
        version.setShName(openDomain.getShName());
        version.setAuditVersion(openDomain.getAppVersion());
        version.setAuditStatus(1);
        version.setUpdateTime(new Date());
        version.setSubmitTime(version.getUpdateTime());
        chamberMinaVersionService.updateChamberVersion(version);
        return ResponseUtil.ok(version);
    }

    @PostMapping("speedupCodeAudit")
    @Operation(summary = "审核加急")
    public Object speedupCodeAudit(@RequestParam Integer shId) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null) {
            return ResponseUtil.fail(-2, "没有查询到相关授权信息");
        }
        if (StringUtils.isEmpty(chamber.getAppid())) {
            return ResponseUtil.fail(-2, "请先至个人中心设置好小程序AppId和协会名称");
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService()
                .getWxMaServiceByAppid(chamber.getAppid());
        WxOpenMaQueryAuditResult auditResult = wxMaService.getLatestAuditStatus();
        WxOpenMaQueryQuotaResult quota = wxMaService.queryQuota();
        wxMaService.speedAudit(auditResult.getAuditId());
        return ResponseUtil.ok(quota);
    }

    //查询最新一次提交的审核状态
    @GetMapping("/getLatestAuditStatus")
    public Object getLatestAuditStatus(@RequestParam Integer shId) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null) {
            return ResponseUtil.fail(-2, "没有查询到相关授权信息");
        }
        if (StringUtils.isEmpty(chamber.getAppid()) || StringUtils.isEmpty(chamber.getName())) {
            return ResponseUtil.fail(-2, "请先至个人中心设置好小程序AppId和协会名称");
        }
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService()
                .getWxMaServiceByAppid(chamber.getAppid());
        WxOpenMaQueryAuditResult auditResult = wxMaService.getLatestAuditStatus();

        chamberMinaVersionService.updateAuditStatus(shId, auditResult.getStatus(), auditResult.getReason());

        return ResponseUtil.ok(auditResult);
    }

    //发布已通过审核的小程序
    @PostMapping("/releaseAudited")
    public Object releaseAudited(OpenDomain openDomain) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService()
                .getWxMaServiceByAppid(openDomain.getAppId());
        wxMaService.releaseAudited();//发布小程序
        ZpChamberVersion version = new ZpChamberVersion();
        version.setShId(openDomain.getShId());
        version.setAppId(openDomain.getAppId());
        version.setShName(openDomain.getShName());
        //当前要发布的版本
        version.setReleaseVersion(openDomain.getAppVersion());
        //上一个发布版本
        version.setLastReleaseVersion(openDomain.getLastVersion());
        version.setAuditStatus(3);
        version.setUpdateTime(new Date());
        version.setReleaseTime(version.getUpdateTime());
        //将小程序码上传到服务器
        String accessToken = wxMaService.getAccessToken();
        byte[] buffer = wxQrCodeUtil.getQrCodeUnLimit("-", accessToken,"pages/home/index",false);
        String newQrcodeUrl = cosClientUtils.uploadFile(buffer, openDomain.getShId(), CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);

        version.setQrcodeUrl(newQrcodeUrl);
        chamberMinaVersionService.updateChamberVersion(version);
        // 同步线上发布版本快照到 Redis：签名验签/登录版本阈值按该快照分流（拦截器只读 Redis 不查库）
        minaReleaseVersionUtil.saveReleaseVersion(openDomain.getShId(), openDomain.getAppVersion());
        return ResponseUtil.ok(version);
    }

    //小程序版本回退
    @PostMapping("/revertCodeRelease")
    public Object revertCodeRelease(Integer shId, String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        wxMaService.revertCodeRelease();
        //查询发布版本
        ZpChamberVersion chamberVersion = chamberMinaVersionService.getChamberVersion(shId);
        if (chamberVersion != null) {
            chamberVersion.setShId(shId);
            //将发布版本的上一个版本作为当前版本
            chamberVersion.setReleaseVersion(chamberVersion.getLastReleaseVersion());
            chamberMinaVersionService.updateChamberVersion(chamberVersion);
            // 回退后同步 Redis 快照：签名验签/登录版本阈值随回退自动恢复旧规则
            minaReleaseVersionUtil.saveReleaseVersion(shId, chamberVersion.getReleaseVersion());
        }
        return ResponseUtil.ok();
    }

    //小程序审核撤回
    @PostMapping("/undoCodeAudit")
    public Object undoCodeAudit(Integer shId, String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        wxMaService.undoCodeAudit();
        //数据库中将审核版本状态改为已撤回
        ZpChamberVersion version = new ZpChamberVersion();
        version.setShId(shId);
        version.setAppId(appId);
        version.setAuditStatus(4);
        version.setUpdateTime(new Date());
        chamberMinaVersionService.updateChamberVersion(version);
        return ResponseUtil.ok();
    }

    //获取小程序的第三方提交代码的页面配置
    @GetMapping("/getPageList")
    public Object getPageList(@RequestParam String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        WxOpenMaPageListResult pageListResult = wxMaService.getPageList();
        return ResponseUtil.ok(pageListResult);
    }

    //获取授权小程序帐号的可选类目
    @GetMapping("/getCategoryList")
    public Object getCategoryList(@RequestParam String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        WxOpenMaCategoryListResult categoryListResult = wxMaService.getCategoryList();
        return ResponseUtil.ok(categoryListResult);
    }

    //获取授权小程序token
    @GetMapping("/getAccessToken")
    public Object getAccessToken(@RequestParam String appId) throws WxErrorException {
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(appId);
        String accessToken = wxMaService.getAccessToken();
        return ResponseUtil.ok(accessToken);
    }
}
