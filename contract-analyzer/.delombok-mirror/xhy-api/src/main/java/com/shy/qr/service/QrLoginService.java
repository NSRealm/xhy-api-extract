package com.shy.qr.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AESUtil;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.IpUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.util.ZxingUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.UserService;
import com.shy.db.util.TokenGenerator;
import com.shy.db.vo.AdminIdentityVo;
import com.shy.login.service.AdminLoginService;
import com.shy.qr.dto.QrCreateRequest;
import com.shy.qr.util.AntiUtil;
import com.shy.qr.util.QrActionEnum;
import com.shy.qr.util.QrV2Constants;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 扫码登录统一服务：旧 console / 旧 MMS / v2 的票创建、扫码、轮询都在这里。
 *
 * <p>旧接口和新接口共用一套双写票（裸 ticket + qr:v2:{ticket}），但轮询保留两套语义：
 * 旧 statusLegacy 无 pollSecret、先删后校验；v2 statusV2 带 pollSecret、锁+二次校验。</p>
 */
@Service
public class QrLoginService {

    private static final Logger log = LoggerFactory.getLogger(QrLoginService.class);

    /** 票号只允许 base36（雪花 id 的 36 进制），防止客户端传入任意 Redis key */
    private static final Pattern TICKET_PATTERN = Pattern.compile("^[0-9a-z]{1,16}$");

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private ChamberService chamberService;
    @Resource
    private UserService userService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private AdminService adminService;
    @Resource
    private AdminLoginService adminLoginService;
    @Resource
    private TokenGenerator tokenGenerator;
    @Resource
    private WxQrCodeUtil wxQrCodeUtil;
    @Resource
    private COSClientUtils cosClientUtils;

    @Value("${shy.qr.url.prefix}")
    private String qrDomain;

    /**
     * 创建票：唯一 ID 重试、旧票 + v2 双写、二维码生成、MMS 版本降级。
     */
    public Map<String, Object> create(QrCreateRequest request) {
        if (request.isRateLimit()) {
            checkRate("ticket", IpUtil.getClientIp(), 30, 60);
        }
        AntiUtil.checkAnti(request.getAnti(), redisUtil);

        Integer actionId = request.getActionId();
        if (actionId == null || (request.isValidateAction() && !isValidAction(actionId))) {
            throw new BizException(400, "登录类型不合法！");
        }

        Integer shId = request.getShId();
        boolean mina = request.getCodeType() == QrCreateRequest.CodeType.MINA;
        if (mina && (shId == null || shId <= 0)) {
            throw new BizException(400, "缺少协会信息！");
        }

        TkChamber chamber = null;
        if (mina) {
            chamber = chamberService.findById(shId);
            if (chamber == null) {
                // 旧 /minaCode 用 ValidateException（447），v2 保持 456
                if (request.isRequireMinaVersion()) {
                    throw new ValidateException("未找到协会信息");
                }
                throw new BizException(456, "未找到协会信息！");
            }
            if (request.isCheckMinaVersion()) {
                ZpChamberVersion version = chamberService.getVersion(shId);
                if (request.isRequireMinaVersion() && version == null) {
                    // 旧 /minaCode 原有校验：无小程序版本信息直接报错
                    throw new ValidateException("未找到小程序信息");
                }
                // MMS 旧版 <3.2.2 不支持直接扫小程序码，降级普通二维码
                if (version != null && StrUtil.compareVersion("3.2.2", version.getReleaseVersion()) > 0) {
                    mina = false;
                }
            }
        }

        String ticket = nextTicket();
        String pollSecret = newSecret();
        String v2Key = QrV2Constants.TICKET_KEY_PREFIX + ticket;

        // 旧票：老版本只认这个 key，必须始终存在
        redisUtil.hset(ticket, "userId", 0);
        redisUtil.hset(ticket, "actionId", actionId);
        redisUtil.expire(ticket, QrV2Constants.TICKET_TTL_SECONDS);

        // v2 旁路：pollSecret 只返回给新 PC，不进二维码
        redisUtil.hset(v2Key, "actionId", actionId);
        if (shId != null && shId > 0) {
            redisUtil.hset(v2Key, "shId", shId);
        }
        redisUtil.hset(v2Key, "status", QrV2Constants.STATUS_WAIT);
        redisUtil.hset(v2Key, "pollSecretHash", DigestUtils.sha256Hex(pollSecret));
        redisUtil.hset(v2Key, "createAt", System.currentTimeMillis());
        redisUtil.expire(v2Key, QrV2Constants.TICKET_TTL_SECONDS);

        String qrUrl;
        boolean isMinaCode;
        if (mina) {
            qrUrl = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(),
                    QrV2Constants.MINA_SCAN_PAGE, shId, ticket, false);
            isMinaCode = true;
        } else {
            byte[] bytes = ZxingUtil.encode(qrDomain + ticket, 200, 200);
            qrUrl = cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);
            isMinaCode = false;
        }

        Map<String, Object> result = new HashMap<>(8);
        result.put("ticket", ticket);
        if (request.isWithPollSecret()) {
            result.put("pollSecret", pollSecret);
        }
        result.put("qrUrl", qrUrl);
        result.put("isMinaCode", isMinaCode);
        return result;
    }

    /**
     * 旧 /qr/checkCode：校验二维码域名前缀并返回 actionId。
     */
    public Integer checkCode(String code) {
        if (!code.startsWith(qrDomain)) {
            throw new BizException(456, "二维码不合法！");
        }
        String ticket = code.replace(qrDomain, "");
        Object actionId = redisUtil.hget(ticket, "actionId");
        if (actionId == null) {
            throw new BizException(456, "二维码已过期！");
        }
        return Integer.valueOf(actionId.toString());
    }

    /**
     * 旧 /qr/code：老小程序用裸 userId 写旧票。
     */
    public void scanByUserId(String ticket, Long userId) {
        Object actionIdObj = redisUtil.hget(ticket, "actionId");
        if (actionIdObj == null) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new BizException(466, "用户不存在！");
        }

        if (actionIdObj.equals(QrActionEnum.CONSOLE_LOGIN.getActionId())) {
            if (StringUtils.isBlank(user.getMobile())) {
                throw new BizException(477, "请先完善您的手机号码信息！");
            }
            XhyAdmin admin = adminService.getByUserId(user.getId());
            if (admin == null || admin.getIsAdmin() == 0) {
                throw new BizException(466, "当前登录账号非管理员，无法扫码登录！");
            }
            Object t = redisUtil.hget(ticket, "userId");
            if (t == null) {
                throw new BizException(456, "二维码已过期！");
            }
            redisUtil.hset(ticket, "userId", userId, 60);
            return;
        }

        if (actionIdObj.equals(QrActionEnum.MMS_LOGIN.getActionId())) {
            Object t = redisUtil.hget(ticket, "userId");
            if (t == null) {
                throw new BizException(456, "二维码已过期！");
            }
            redisUtil.hset(ticket, "userId", userId, 60);
        }
    }

    /**
     * 已登录小程序换一次性 scanCode。
     */
    public Map<String, Object> createScanCode(String ticket, Long userId, Integer principalType) {
        ticket = normalizeTicket(ticket);
        if (userId == null || userId <= 0) {
            throw new BizException(466, "用户未登录！");
        }
        checkRate("scanCode", String.valueOf(userId), 20, 60);

        TicketRef ref = findTicket(ticket);
        if (ref == null) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new BizException(466, "用户不存在！");
        }

        if (ref.v2) {
            String status = hgetString(ref.key, "status");
            if (QrV2Constants.STATUS_CONSUMED.equals(status)) {
                throw new BizException(456, "二维码已过期，请重新获取！");
            }
            if (QrV2Constants.STATUS_SCANNED.equals(status)) {
                Long scannedUserId = hgetLong(ref.key, "userId");
                if (scannedUserId != null && !scannedUserId.equals(userId)) {
                    throw new BizException(466, "二维码状态已变化，请重新获取！");
                }
            }
            Integer ticketShId = hgetInt(ref.key, "shId");
            if (ticketShId != null && ticketShId > 0 && user.getShId() != null
                    && !ticketShId.equals(user.getShId())) {
                throw new BizException(466, "协会信息不匹配！");
            }
        } else {
            Long scannedUserId = hgetLong(ref.key, "userId");
            if (scannedUserId != null && scannedUserId != 0L && !scannedUserId.equals(userId)) {
                throw new BizException(466, "二维码状态已变化，请重新获取！");
            }
        }

        String scanCode = newSecret();
        String scanKey = QrV2Constants.SCAN_KEY_PREFIX + DigestUtils.sha256Hex(scanCode);
        redisUtil.hset(scanKey, "ticket", ticket);
        redisUtil.hset(scanKey, "userId", userId);
        if (user.getShId() != null) {
            redisUtil.hset(scanKey, "shId", user.getShId());
        }
        redisUtil.hset(scanKey, "actionId", ref.actionId);
        redisUtil.expire(scanKey, QrV2Constants.SCAN_TTL_SECONDS);

        log.info("qr scanCode issued, ticket:{}, userId:{}, principalType:{}", ticket, userId, principalType);
        Map<String, Object> result = new HashMap<>(2);
        result.put("scanCode", scanCode);
        return result;
    }

    /**
     * v2 扫码：用一次性 scanCode 写入身份，同时双写旧票。
     */
    public void scanByScanCode(String ticket, String scanCode) {
        if (StringUtils.isBlank(scanCode)) {
            throw new BizException(400, "扫码参数不完整！");
        }
        ticket = normalizeTicket(ticket);
        checkRate("scan", ticket + ":" + IpUtil.getClientIp(), 60, 60);

        String scanKey = QrV2Constants.SCAN_KEY_PREFIX + DigestUtils.sha256Hex(scanCode);
        String scanTicket = hgetString(scanKey, "ticket");
        if (StringUtils.isBlank(scanTicket) || !ticket.equals(scanTicket)) {
            throw new BizException(466, "扫码凭证无效或已过期！");
        }
        Long userId = hgetLong(scanKey, "userId");
        Integer userShId = hgetInt(scanKey, "shId");
        redisUtil.del(scanKey);

        if (userId == null || userId <= 0) {
            throw new BizException(466, "扫码凭证无效！");
        }
        TicketRef ref = findTicket(ticket);
        if (ref == null) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }

        if (ref.v2) {
            Integer ticketShId = hgetInt(ref.key, "shId");
            if (ticketShId != null && ticketShId > 0 && userShId != null
                    && !ticketShId.equals(userShId)) {
                throw new BizException(466, "协会信息不匹配！");
            }
            String status = hgetString(ref.key, "status");
            Long scannedUserId = hgetLong(ref.key, "userId");
            if (QrV2Constants.STATUS_CONSUMED.equals(status)) {
                throw new BizException(456, "二维码已过期，请重新获取！");
            }
            if (QrV2Constants.STATUS_SCANNED.equals(status)) {
                if (scannedUserId != null && scannedUserId.equals(userId)) {
                    return;
                }
                throw new BizException(466, "二维码已被其他账号扫描！");
            }
            redisUtil.hset(ref.key, "userId", userId);
            redisUtil.hset(ref.key, "status", QrV2Constants.STATUS_SCANNED);
            redisUtil.hset(ref.key, "scanProofType", QrV2Constants.PROOF_SCAN_CODE);
            redisUtil.hset(ref.key, "scanAt", System.currentTimeMillis());
            redisUtil.hset(ref.key, "scanIp", IpUtil.getClientIp());
            redisUtil.expire(ref.key, QrV2Constants.TICKET_TTL_SECONDS);
            writeLegacyScan(ticket, userId, ref.actionId);
        } else {
            Long scannedUserId = hgetLong(ref.key, "userId");
            if (scannedUserId != null && scannedUserId != 0L && !scannedUserId.equals(userId)) {
                throw new BizException(466, "二维码已被其他账号扫描！");
            }
            writeLegacyScan(ticket, userId, ref.actionId);
        }
    }

    /**
     * 旧 /qr/qrStatus：无 pollSecret，保留 loginLock 与先删后校验。
     */
    public Map<String, Object> statusLegacy(String ticket, String anti) {
        AntiUtil.checkAnti(anti, redisUtil);
        Object uId = redisUtil.hget(ticket, "userId");
        Object actionIdObj = redisUtil.hget(ticket, "actionId");
        if (uId == null || actionIdObj == null) {
            throw new BizException(456, "二维码已过期！");
        }
        int actionId = Integer.parseInt(actionIdObj.toString());
        long ttl = redisUtil.getExpire(ticket);
        if (Long.parseLong(uId.toString()) == 0L) {
            throw new BizException(554, String.valueOf(ttl));
        }

        long userId = Long.parseLong(uId.toString());
        String lockKey = "loginLock:" + ticket;
        if (!redisUtil.tryLock(lockKey, 60000)) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        Object currentUserId = redisUtil.hget(ticket, "userId");
        if (currentUserId == null || Long.parseLong(currentUserId.toString()) != userId) {
            redisUtil.del(lockKey);
            throw new BizException(456, "二维码已过期！！");
        }
        redisUtil.del(ticket);

        Map<String, Object> res = new HashMap<>(4);
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        if (user == null) {
            throw new BizException(466, "用户不存在！");
        }
        TkChamber chamber = chamberService.findById(user.getShId());
        if (chamber == null) {
            throw new BizException(456, "未找到协会信息！");
        }
        chamber.setSecret(null);
        if (DateUtil.offsetDay(chamber.getExpireTime(), 0).before(new Date())) {
            throw new ValidateException("无法登录，抱歉您的产品已停用！");
        }

        if (actionId == QrActionEnum.CONSOLE_LOGIN.getActionId()) {
            XhyAdmin admin = adminService.getByUserId(userId);
            if (admin == null) {
                throw new BizException(567, "当前账号非管理员，无法登陆！");
            }
            AdminIdentityVo currentIdentity = adminLoginService.applyDefaultAdminIdentity(res, admin, chamber.getId());
            adminLoginService.putBranchName(res, currentIdentity);
        } else {
            memberUserService.disposeJobNameForWxUserInfo(user);
            AccessToken accessToken = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
            res.put("token", accessToken.getTokenValue());
            res.put("admin", user);
        }
        res.put("chamberInfo", chamber);
        res.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
        return res;
    }

    /**
     * v2 status：必须带 pollSecret，锁+二次校验，失败不删票。
     */
    public Map<String, Object> statusV2(String ticket, String pollSecret) {
        if (StringUtils.isBlank(pollSecret)) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        ticket = normalizeTicket(ticket);
        checkRate("status", ticket + ":" + IpUtil.getClientIp(), 120, 60);

        String key = QrV2Constants.TICKET_KEY_PREFIX + ticket;
        Object actionIdObj = redisUtil.hget(key, "actionId");
        if (actionIdObj == null) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        String storedHash = hgetString(key, "pollSecretHash");
        if (StringUtils.isBlank(storedHash)
                || !constantTimeEquals(storedHash, DigestUtils.sha256Hex(pollSecret))) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }

        String status = hgetString(key, "status");
        if (QrV2Constants.STATUS_WAIT.equals(status)) {
            Long legacyUserId = hgetLong(ticket, "userId");
            if (legacyUserId != null && legacyUserId > 0) {
                redisUtil.hset(key, "userId", legacyUserId);
                redisUtil.hset(key, "status", QrV2Constants.STATUS_SCANNED);
                redisUtil.hset(key, "scanProofType", QrV2Constants.PROOF_LEGACY);
                status = QrV2Constants.STATUS_SCANNED;
            } else {
                long ttl = redisUtil.getExpire(key);
                throw new BizException(554, String.valueOf(ttl));
            }
        }
        if (!QrV2Constants.STATUS_SCANNED.equals(status)) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }

        int actionId = Integer.parseInt(actionIdObj.toString());
        String lockKey = QrV2Constants.LOCK_KEY_PREFIX + ticket;
        if (!redisUtil.tryLock(lockKey, QrV2Constants.LOCK_TTL_MILLIS)) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }

        Long userId = hgetLong(key, "userId");
        if (userId == null || userId <= 0) {
            userId = hgetLong(ticket, "userId");
        }
        String currentStatus = hgetString(key, "status");
        if (userId == null || userId <= 0 || !QrV2Constants.STATUS_SCANNED.equals(currentStatus)) {
            throw new BizException(456, "二维码状态已变化，请重新获取！");
        }

        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        if (user == null || Boolean.TRUE.equals(user.getDeleted())) {
            // 用户可能已被注销；这张票已经不能再换 token，清票并让前端重新扫码
            clearQrTicket(ticket);
            throw new BizException(466, "二维码已失效，请重新扫码登录");
        }
        TkChamber chamber = chamberService.findById(user.getShId());
        if (chamber == null) {
            throw new BizException(456, "未找到协会信息！");
        }
        chamber.setSecret(null);
        if (chamber.getExpireTime() != null
                && DateUtil.offsetDay(chamber.getExpireTime(), 0).before(new Date())) {
            throw new BizException(456, "无法登录，抱歉您的产品已停用！");
        }

        Map<String, Object> result = new HashMap<>(8);
        if (QrActionEnum.CONSOLE_LOGIN.getActionId().equals(actionId)) {
            XhyAdmin admin = adminService.getByUserId(userId);
            if (admin == null) {
                throw new BizException(567, "当前账号非管理员，无法登陆！");
            }
            AdminIdentityVo currentIdentity = adminLoginService.applyDefaultAdminIdentity(result, admin, chamber.getId());
            adminLoginService.putBranchName(result, currentIdentity);
        } else {
            memberUserService.disposeJobNameForWxUserInfo(user);
            try {
                AccessToken accessToken = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
                result.put("token", accessToken.getTokenValue());
                result.put("admin", user);
            } catch (AuthenticationCredentialsNotFoundException e) {
                // 校验后用户被删除/主从不一致：票同样失效，返回业务错误而不是 401/NPE
                clearQrTicket(ticket);
                throw new BizException(466, "二维码已失效，请重新扫码登录");
            }
        }
        result.put("chamberInfo", chamber);
        result.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));

        redisUtil.hset(key, "status", QrV2Constants.STATUS_CONSUMED);
        redisUtil.del(key);
        redisUtil.del(ticket);
        return result;
    }

    /**
     * 清掉 v2 票和旧票，避免无效二维码被反复轮询。
     */
    private void clearQrTicket(String ticket) {
        redisUtil.del(QrV2Constants.TICKET_KEY_PREFIX + ticket);
        redisUtil.del(ticket);
    }

    private String nextTicket() {
        for (int i = 0; i < 10; i++) {
            String ticket = Long.toString(SequenceUtils.getLongSequence(), 36);
            if (!redisUtil.hasKey(ticket)) {
                return ticket;
            }
            log.warn("生成的 qrId {} 已存在，重新生成（重试次数：{}/10）", ticket, i + 1);
        }
        throw new ValidateException("生成二维码失败，请稍后重试");
    }

    private void writeLegacyScan(String ticket, Long userId, Integer actionId) {
        redisUtil.hset(ticket, "userId", userId);
        redisUtil.hset(ticket, "actionId", actionId);
        redisUtil.hset(ticket, "scanProofType", QrV2Constants.PROOF_SCAN_CODE);
        redisUtil.hset(ticket, "scanAt", System.currentTimeMillis());
        redisUtil.expire(ticket, QrV2Constants.TICKET_TTL_SECONDS);
    }

    private TicketRef findTicket(String ticket) {
        String v2Key = QrV2Constants.TICKET_KEY_PREFIX + ticket;
        Object v2ActionId = redisUtil.hget(v2Key, "actionId");
        if (v2ActionId != null) {
            return new TicketRef(v2Key, true, Integer.parseInt(v2ActionId.toString()));
        }
        Object legacyActionId = redisUtil.hget(ticket, "actionId");
        if (legacyActionId != null) {
            return new TicketRef(ticket, false, Integer.parseInt(legacyActionId.toString()));
        }
        return null;
    }

    private void checkRate(String scene, String suffix, int limit, int windowSeconds) {
        String key = QrV2Constants.RATE_KEY_PREFIX + scene + ":" + suffix;
        Long count = redisUtil.incr(key, 1);
        if (count != null && count == 1L) {
            redisUtil.expire(key, windowSeconds);
        }
        if (count != null && count > limit) {
            throw new BizException(456, "请求过于频繁，请稍后再试！");
        }
    }

    private boolean isValidAction(Integer actionId) {
        return QrActionEnum.CONSOLE_LOGIN.getActionId().equals(actionId)
                || QrActionEnum.MMS_LOGIN.getActionId().equals(actionId);
    }

    private String normalizeTicket(String ticket) {
        if (StringUtils.isBlank(ticket)) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        String value = ticket;
        if (value.startsWith(QrV2Constants.QR_VERSION_PREFIX)) {
            value = value.substring(QrV2Constants.QR_VERSION_PREFIX.length());
        }
        if (!TICKET_PATTERN.matcher(value).matches()) {
            throw new BizException(456, "二维码已过期，请重新获取！");
        }
        return value;
    }

    private String newSecret() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private String hgetString(String key, String field) {
        Object value = redisUtil.hget(key, field);
        return value == null ? null : value.toString();
    }

    private Long hgetLong(String key, String field) {
        String value = hgetString(key, field);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer hgetInt(String key, String field) {
        Long value = hgetLong(key, field);
        return value == null ? null : value.intValue();
    }

    private static class TicketRef {
        private final String key;
        private final boolean v2;
        private final Integer actionId;

        private TicketRef(String key, boolean v2, Integer actionId) {
            this.key = key;
            this.v2 = v2;
            this.actionId = actionId;
        }
    }
}
