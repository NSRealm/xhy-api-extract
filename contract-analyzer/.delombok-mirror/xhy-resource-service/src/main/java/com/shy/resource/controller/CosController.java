package com.shy.resource.controller;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.Constants;
import com.shy.common.prop.CosConfig;
import com.shy.common.util.*;
import com.tencent.cloud.CosStsClient;
import com.tencent.cloud.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.TreeMap;

/**
 * 腾讯云COS文件服务器api，来源
 * https://github.com/tencentyun/qcloud-cos-sts-sdk/tree/master/java/src/test
 *
 * @author Eric Qin
 * @date 2020年6月4日 创建
 */
@RestController
@RequestMapping("/resource/cos")
public class CosController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CosController.class);
    private static final String FILE_UPLOAD_ALLOWED_SUFFIX = "FILE_UPLOAD_ALLOWED_SUFFIX";
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private CosConfig cosConfig;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;

    /**
     * 生成COS服务器的访问临时凭据
     */
    @RequestMapping("/auth")
    public Object getCredentialOld(HttpServletRequest request) {
        return ResponseUtil.fail(456, "请升级小程序版本");
    }

    private String getCredential(String key) throws Exception {
        TreeMap<String, Object> config = new TreeMap<>();
        // 云 api 密钥 SecretId
        config.put("secretId", cosConfig.getSecretId());
        // 云 api 密钥 SecretKey
        config.put("secretKey", cosConfig.getSecretKey());
        // 临时密钥有效时长，单位是秒
        config.put("durationSeconds", cosConfig.getCosDuration());
        // 换成你的 bucket（跟随环境）
        config.put("bucket", cosConfig.getCosBucket());
        // 换成 bucket 所在地区
        config.put("region", cosConfig.getCosRegion());
        // 这里改成允许的路径前缀，可以根据自己网站的用户登录态判断允许上传的具体路径，例子： a.jpg 或者 a/* 或者 * (使用通配符*存在重大安全风险, 请谨慎评估使用)
        //config.put("allowPrefix", "exampleobject");
        config.put("allowPrefix", key);
        // 密钥的权限列表。简单上传和分片需要以下的权限，其他权限列表请看 https://cloud.tencent.com/document/product/436/31923
        String[] allowActions = new String[] {
        // 简单上传
        "name/cos:PutObject", "name/cos:PostObject", 
        // 分片上传
        "name/cos:InitiateMultipartUpload", "name/cos:ListMultipartUploads", "name/cos:ListParts", "name/cos:UploadPart", "name/cos:CompleteMultipartUpload"};
        config.put("allowActions", allowActions);
        Response credentials = CosStsClient.getCredential(config);
        return JsonUtils.objectToJson(credentials);
    }

    /**
     * 生成COS服务器的访问临时凭据 加密（旧协议，仅老客户端过渡使用）：
     * 线上发布版本达到阈值后一刀切拒绝（与 loginInfo 509 同口径），
     * 新客户端统一走 authV2（登录态必选 + 服务端生成对象键 + 明文返回）
     */
    @RequestMapping("/authNew")
    public Object getCredentialNew(String key) {
        try {
            if (StringUtils.isBlank(key)) {
                return ResponseUtil.levelUp();
            }
            // 快照达阈值后拒绝：老客户端 COS 上传失效，AES-ECB 密钥随旧协议作废
            Integer shId = parseShIdFromKey(key);
            if (shId != null && isMinaVersionUpgraded(shId)) {
                return ResponseUtil.fail(509, "请升级最新版本小程序！");
            }
            // 只允许特定文件类型
            if (!isAllowedFileType(key)) {
                log.warn("文件类型不在白名单中: {}", key);
                return ResponseUtil.fail(403, "不支持的文件类型");
            }
            return ResponseUtil.ok(AESUtil.aesEncrypt(getCredential(key)));
        } catch (Exception e) {
            log.error("getCredential 抛出异常：", e);
            return ResponseUtil.fail(558, "网络有点忙");
        }
    }

    /**
     * 生成COS临时凭据（新协议，签名重建配套）：
     * 登录态必选（@RequestUser 未登录/游客一律 401），对象键由服务端按 shId/typeName/userId 生成，
     * 客户端不再传完整 key（防伪造跨租户/宽泛前缀），凭证明文 JSON 返回（TLS 保护，废除 AES-ECB）；
     * bucketType=cert 时走证书定制规则（固定生产桶 + https_certs 前缀 + 按域名固定文件名，白名单校验）
     */
    @PostMapping("/authV2")
    public Object authV2(@RequestParam Integer shId, @RequestParam String typeName, @RequestParam String fileName, @RequestParam(defaultValue = "standard") String bucketType, @RequestParam(required = false) String domainName, @RequestParam(required = false) String type, @RequestParam(defaultValue = "false") Boolean fixCrt, @RequestUser Long userId) {
        try {
            if ("cert".equals(bucketType)) {
                // 证书定制：网站 HTTPS 证书上传（super 平台端）
                return certAuth(typeName, fileName, domainName, type, fixCrt);
            }
            if (StringUtils.isBlank(typeName)) {
                return ResponseUtil.fail(456, "业务类型不能为空");
            }
            // 业务类型目录名白名单：仅字母数字下划线，防路径穿越
            if (!typeName.matches("^[a-zA-Z0-9_]{1,32}$")) {
                return ResponseUtil.fail(456, "非法的业务类型");
            }
            // 文件类型白名单（复用旧逻辑）
            if (!isAllowedFileType(fileName)) {
                log.warn("文件类型不在白名单中: {}", fileName);
                return ResponseUtil.fail(403, "不支持的文件类型");
            }
            // 服务端生成对象键：shy/{shId}/{typeName}/{userId}/{yyyyMM}/{guid}.{ext}
            // （tmp 临时区保留旧结构 shy/tmp/{shId}/img/...，供临时上传后服务端处理链路读取）
            String ext = FileUtil.extName(fileName);
            String extWithDot = ext.isEmpty() ? "" : "." + ext;
            String key;
            if ("tmp".equals(typeName)) {
                key = String.format("shy/tmp/%s/img/%s/%s%s", shId, DateUtils.formatDate(new Date(), "yyyyMM"), UUIDGen.getUUID(), extWithDot);
            } else {
                key = String.format("shy/%s/%s/%s/%s/%s", shId, typeName, userId, UUIDGen.getUUID(), fileName);
            }
            JSONObject result = JSONObject.parseObject(getCredential(key));
            result.put("key", key);
            return ResponseUtil.ok(result);
        } catch (Exception e) {
            log.error("authV2 抛出异常：", e);
            return ResponseUtil.fail(558, "网络有点忙");
        }
    }

    /**
     * 证书定制模式（bucketType=cert）：桶跟随环境，https_certs 前缀 + 按域名固定文件名，
     * 域名/目录名/扩展名全部白名单校验，重复上传同一域名会覆盖旧证书文件（业务预期）
     */
    private Object certAuth(String typeName, String fileName, String domainName, String type, Boolean fixCrt) {
        try {
            // 域名白名单：域名格式（供网站 HTTPS 按固定路径取证书）
            if (StringUtils.isBlank(domainName) || !domainName.matches("^[a-zA-Z0-9][a-zA-Z0-9.-]{0,127}$") || !domainName.contains(".")) {
                return ResponseUtil.fail(456, "非法的域名");
            }
            // 目录段白名单（可为空，对应旧 getCustomCosKey 的 typeName 段）
            if (StringUtils.isNotBlank(typeName) && !typeName.matches("^[a-zA-Z0-9_]{1,32}$")) {
                return ResponseUtil.fail(456, "非法的业务类型");
            }
            // 证书类扩展名白名单
            String ext = FileUtil.extName(fileName).toLowerCase();
            if (!Arrays.asList("pem", "crt", "key", "cer", "pfx", "jks").contains(ext)) {
                log.warn("证书文件类型不在白名单中: {}", fileName);
                return ResponseUtil.fail(403, "不支持的文件类型");
            }
            // fixCrt：pem 后缀证书改为 crt（与旧前端逻辑一致）
            if (Boolean.TRUE.equals(fixCrt) && "pem".equals(ext)) {
                ext = "crt";
            }
            // 二级后缀白名单（旧前端 type 段，如 bundle）
            String typeSuffix = StringUtils.isBlank(type) ? "" : ("_" + type.replaceAll("[^a-zA-Z0-9_]", ""));
            String dir = StringUtils.isBlank(typeName) ? "" : (typeName + "/");
            String key = "https_certs/" + dir + domainName + typeSuffix + "." + ext;
            JSONObject result = JSONObject.parseObject(getCredential(key));
            result.put("key", key);
            return ResponseUtil.ok(result);
        } catch (Exception e) {
            log.error("certAuth 抛出异常：", e);
            return ResponseUtil.fail(558, "网络有点忙");
        }
    }

    /**
     * 从旧协议客户端 key（shy/{shId}/...）解析租户 id，非标准 key 返回 null（走旧逻辑兼容）
     */
    private Integer parseShIdFromKey(String key) {
        String[] parts = key.split("/");
        if (parts.length >= 2 && "shy".equals(parts[0])) {
            try {
                return Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 判断租户线上发布版本是否已达 token 签名阈值（读 Redis 快照，与拦截器/登录同口径）。
     * 本处快照缺失视为「未升级」（与验签侧「缺失视为已启用」口径不同，故缺失判断留在调用侧）。
     */
    private boolean isMinaVersionUpgraded(Integer shId) {
        return MinaReleaseVersionUtil.isVersionAtLeast(minaReleaseVersionUtil.getReleaseVersion(shId), Constants.MINA_TOKEN_SIGN_VERSION);
    }

    /**
     * 检查是否为允许的文件类型（白名单集合 FILE_UPLOAD_ALLOWED_SUFFIX 存不带点后缀）
     */
    private boolean isAllowedFileType(String key) {
        String extension = FileUtil.extName(key).toLowerCase();
        //过滤文章搬迁过程中文件名没有后缀的情况
        if (CommonUtil.isBlank(extension) || key.contains("content/article")) {
            return true;
        }
        Set<Object> objects = redisUtil.sGet(FILE_UPLOAD_ALLOWED_SUFFIX);
        // 白名单文件类型
//        Set<String> allowedExtensions = new HashSet<>(Arrays.asList(
//            // 图片
//            "jpg", "jpeg", "png", "gif", "bmp", "webp",
//            // 文档
//            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
//            // 视频
//            "mp4", "avi", "mov", "wmv", "flv", "mkv",
//            // 音频
//            "mp3", "wav", "aac", "ogg",
//            // 压缩文件（如果需要）
//            "zip", "rar", "7z",
//            //证书
//            "crt", "pem", "key"
//        ));
        return objects.contains(extension);
    }

    @RequestMapping("/auth4Inner")
    public Object auth4Inner(String pwd) {
        // 接口下线（渗透整改 N-05）：静态口令换 allowPrefix=* 且含删除权限的凭证，无代码调用方，
        // 保留 456 提示与告警日志便于排查外部脚本残留调用
        log.warn("auth4Inner 被调用（接口已下线），ip:{}", IpUtil.getClientIp());
        return ResponseUtil.fail(456, "接口已下线");
    }

    //    @Test
    //    public void testGetPolicy() {
    //    	List<Scope> scopes = new ArrayList<Scope>();
    //    	Scope scope = new Scope("name/cos:PutObject", "android-ut-persist-bucket-1253653367", "ap-guangzhou", "/test.txt");
    //    	scopes.add(scope);
    //    	System.out.println(new JSONObject(CosStsClient.getPolicy(scopes)).toString(4));
    //
    //    }
    //    @Test
    //    public void testGetCredential2() {
    //    	 TreeMap<String, Object> config = new TreeMap<String, Object>();
    //
    //         try {
    //             Properties properties = new Properties();
    //             File configFile = new File("local.properties");
    //             properties.load(new FileInputStream(configFile));
    //
    //             // 固定密钥 SecretId
    //             config.put("secretId", properties.getProperty("SecretId"));
    //             // 固定密钥 SecretKey
    //             config.put("secretKey", properties.getProperty("SecretKey"));
    //
    //             if (properties.containsKey("https.proxyHost")) {
    //                 System.setProperty("https.proxyHost", properties.getProperty("https.proxyHost"));
    //                 System.setProperty("https.proxyPort", properties.getProperty("https.proxyPort"));
    //             }
    //
    //             // 临时密钥有效时长，单位是秒
    //             config.put("durationSeconds", 1800);
    //
    //             //设置 policy
    //             List<Scope> scopes = new ArrayList<Scope>();
    //             Scope scope = new Scope("name/cos:PutObject", "android-ut-persist-bucket-1253653367", "ap-guangzhou", "/test.txt");
    //             scopes.add(scope);
    //             scopes.add(new Scope("name/cos:GetObject", "android-ut-persist-bucket-1253653367", "ap-guangzhou", "/test.txt"));
    //             config.put("policy", CosStsClient.getPolicy(scopes));
    //
    //             JSONObject credential = CosStsClient.getCredential(config);
    //             System.out.println(credential.toString(4));
    //         } catch (Exception e) {
    //        	 e.printStackTrace();
    //             throw new IllegalArgumentException("no valid secret !");
    //         }
    //    }
    @PostMapping("/snapshot")
    public Object snapshot(String videoUrl, Float seconds, @RequestUser Long userId) {
        try {
            // 频控：按 userId 每分钟最多 10 次（防批量截图消耗资源）
            String rateKey = "snapshot_rate:" + userId;
            Long count = redisUtil.incr(rateKey, 1);
            if (count != null && count == 1) {
                redisUtil.expire(rateKey, 60);
            } else if (count != null && count > 10) {
                return ResponseUtil.fail(456, "操作过于频繁，请稍后再试");
            }
            videoUrl = URLDecoder.decode(videoUrl, "UTF-8");
            // videoUrl 域名白名单：防服务端按客户端 URL 拉取任意地址（SSRF）
            if (!isTrustedVideoUrl(videoUrl)) {
                log.warn("snapshot 非法的视频地址，userId:{}, url:{}", userId, videoUrl);
                return ResponseUtil.fail(456, "非法的视频地址");
            }
            videoUrl = videoUrl.contains("/shy/") ? "shy/" + videoUrl.split("/shy/")[1] : videoUrl;
            String prefix = videoUrl.substring(0, videoUrl.lastIndexOf("/") + 1);
            String snapshotKey = prefix + UUIDGen.getUUID() + ".jpg";
            boolean snapshot = cosClientUtils.snapshot(videoUrl, snapshotKey, seconds);
            return snapshot ? ResponseUtil.ok(cosConfig.getCdnAddress() + snapshotKey) : ResponseUtil.fail(-1, "视频截图失败！");
        } catch (Exception e) {
            log.error("snapshot 抛出异常：", e);
            return ResponseUtil.fail(558, "网络有点忙");
        }
    }

    /**
     * 视频地址域名白名单：仅可信平台/CDN 域（防 SSRF 拉取内网或任意地址）
     */
    private boolean isTrustedVideoUrl(String videoUrl) {
        if (StringUtils.isBlank(videoUrl)) {
            return false;
        }
        try {
            String host = URI.create(videoUrl).getHost();
            if (host == null) {
                return false;
            }
            return host.equals("cos.shanghuiyidisk.com") || host.endsWith(".xiehuiyi.com") || host.endsWith(".shanghuiyi.com") || host.endsWith(".shanghuiyidisk.com") || host.endsWith(".qcloud.com") || host.endsWith(".myqcloud.com");
        } catch (Exception e) {
            return false;
        }
    }

    @GetMapping("/downloadToCos")
    public Object downloadToCos(String path, String picUrl) {
        // 接口下线（无调用方）：服务端按客户端 URL 拉取任意地址存在 SSRF 风险，
        // 保留 456 提示与告警日志便于排查残留调用
        log.warn("downloadToCos 被调用（接口已下线），ip:{}", IpUtil.getClientIp());
        return ResponseUtil.fail(456, "接口已下线");
    }

    /**
     * 直接访问桶域名，需要签名
     */
    @GetMapping("/getCosPrivateDownloadUrl")
    public Object getCosPrivateDownloadUrl(String url) {
        String domain = "https://cos.shanghuiyidisk.com/";
        if (url.startsWith(domain)) {
            String key = url.replace(domain, "");
            return cosClientUtils.getCosUploadPresignedUrl(key, 600);
        }
        return null;
    }
}
