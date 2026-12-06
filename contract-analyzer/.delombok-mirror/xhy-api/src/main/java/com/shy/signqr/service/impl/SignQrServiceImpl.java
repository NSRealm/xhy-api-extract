package com.shy.signqr.service.impl;

import com.shy.common.dto.SignQrCreateDto;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.MinaReleaseVersionUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.util.XhyStorageUrlUtils;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.service.ChamberService;
import com.shy.db.service.UserService;
import com.shy.signqr.service.SignQrService;
import com.shy.signqr.util.SignQrConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 扫码签名票据实现：Redis 哈希 + 小程序码 + 小程序提交 + PC 轮询。
 */
@Service
public class SignQrServiceImpl implements SignQrService {

    /** 票号只允许 base36，防止客户端传任意 Redis key */
    private static final Pattern TICKET_PATTERN = Pattern.compile("^[0-9a-z]{1,16}$");

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private MinaReleaseVersionUtil minaReleaseVersionUtil;
    @Resource
    private ChamberService chamberService;
    @Resource
    private UserService userService;
    @Resource
    private WxQrCodeUtil wxQrCodeUtil;

    @Override
    public Map<String, Object> create(Integer shId, Long userId, SignQrCreateDto dto) {
        // 秘书处与会员共用 xhy_user：管理员表 xhy_admin.id 就是 user_id，principal.userId 即会员用户 id
        assertUserTenant(shId, userId);
        checkCreateRate(userId);
        assertMinaVersion(shId);

        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || StringUtils.isBlank(chamber.getAppid()) || StringUtils.isBlank(chamber.getSecret())) {
            throw new BizException("协会小程序信息未配置，暂不能使用扫码签名");
        }

        String ticket = nextTicket();
        String key = ticketKey(ticket);
        redisUtil.hset(key, "shId", shId);
        redisUtil.hset(key, "userId", userId);
        redisUtil.hset(key, "status", SignQrConstants.STATUS_WAIT);
        redisUtil.hset(key, "createAt", System.currentTimeMillis());
        if (dto != null) {
            redisUtil.hset(key, "bizType", StringUtils.defaultString(dto.getBizType()));
            if (dto.getBizId() != null) {
                redisUtil.hset(key, "bizId", dto.getBizId());
            }
            if (dto.getFieldId() != null) {
                redisUtil.hset(key, "fieldId", dto.getFieldId());
            }
            if (dto.getRecordId() != null) {
                redisUtil.hset(key, "recordId", dto.getRecordId());
            }
        }
        redisUtil.expire(key, SignQrConstants.TICKET_TTL_SECONDS);

        String qrUrl;
        try {
            // 微信外部调用放在事务外，失败时让前端重新生成
            qrUrl = wxQrCodeUtil.getWxaCodeUnLimitChecked(chamber.getAppid(), chamber.getSecret(),
                    SignQrConstants.SIGN_PAGE, shId, SignQrConstants.SCENE_PREFIX + ticket, false);
        } catch (BizException e) {
            redisUtil.del(key);
            throw e;
        } catch (Exception e) {
            redisUtil.del(key);
            throw new BizException("二维码生成失败，请重试");
        }
        if (StringUtils.isBlank(qrUrl)) {
            redisUtil.del(key);
            throw new BizException("二维码生成失败，请重试");
        }

        Map<String, Object> result = new HashMap<>(8);
        result.put("ticket", ticket);
        result.put("qrUrl", qrUrl);
        result.put("expireSeconds", SignQrConstants.TICKET_TTL_SECONDS);
        return result;
    }

    @Override
    public Map<String, Object> status(String ticket, Integer shId, Long userId) {
        String key = requireTicketKey(ticket);
        if (!redisUtil.hasKey(key)) {
            return statusResult(SignQrConstants.STATUS_EXPIRED, null, 0);
        }
        assertTicketOwner(key, shId, userId);
        String status = hgetString(key, "status");
        String signUrl = hgetString(key, "signUrl");
        long expire = Math.max(redisUtil.getExpire(key), 0L);
        return statusResult(StringUtils.defaultIfBlank(status, SignQrConstants.STATUS_WAIT), signUrl, expire);
    }

    @Override
    public void scan(String ticket, Long userId) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        String key = requireTicketKey(ticket);
        if (!redisUtil.hasKey(key)) {
            throw new BizException("二维码已过期，请重新生成");
        }
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new BizException("请先登录");
        }
        assertTicketOwner(key, user.getShId(), userId);
        // 已签到的票不降级状态，重复扫码保持 signed
        if (SignQrConstants.STATUS_WAIT.equals(hgetString(key, "status"))) {
            redisUtil.hset(key, "status", SignQrConstants.STATUS_SCANNED);
        }
        // 以扫码时间为起点重新计时，避免用户扫码后还没签完票就过期
        redisUtil.expire(key, SignQrConstants.TICKET_TTL_SECONDS);
    }

    @Override
    public void submit(String ticket, String signUrl, Long userId) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        String key = requireTicketKey(ticket);
        if (!redisUtil.hasKey(key)) {
            throw new BizException("二维码已过期，请重新生成");
        }
        Integer shId = hgetInt(key, "shId");
        Long ownerId = hgetLong(key, "userId");
        if (shId == null || ownerId == null || !Objects.equals(ownerId, userId)) {
            throw new BizException("该二维码不属于当前账号");
        }
        XhyUser user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getShId(), shId)) {
            throw new BizException("协会信息不匹配");
        }
        if (!isOwnedSignature(signUrl, shId, userId)) {
            throw new BizException("签名文件无效");
        }

        // 同一票据并发提交只允许一次成功
        String lockKey = SignQrConstants.LOCK_KEY_PREFIX + ticket;
        if (!redisUtil.tryLock(lockKey, 5000)) {
            throw new BizException("签名提交中，请稍候");
        }
        try {
            if (SignQrConstants.STATUS_SIGNED.equals(hgetString(key, "status"))) {
                throw new BizException("签名已提交");
            }
            redisUtil.hset(key, "status", SignQrConstants.STATUS_SIGNED);
            redisUtil.hset(key, "signUrl", signUrl);
            redisUtil.expire(key, SignQrConstants.TICKET_TTL_SECONDS);
        } finally {
            redisUtil.del(lockKey);
        }
    }

    private void assertUserTenant(Integer shId, Long userId) {
        if (shId == null || userId == null) {
            throw new BizException("参数错误");
        }
        XhyUser user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getShId(), shId)) {
            throw new BizException("协会信息不匹配");
        }
    }

    /** 按用户限流，避免刷码 */
    private void checkCreateRate(Long userId) {
        String key = SignQrConstants.RATE_KEY_PREFIX + userId;
        Long count = redisUtil.incr(key, 1);
        if (count != null && count == 1L) {
            redisUtil.expire(key, 60);
        }
        if (count != null && count > SignQrConstants.CREATE_LIMIT_PER_MINUTE) {
            throw new BizException("签名码生成过于频繁，请稍后再试");
        }
    }

    /** 小程序线上版本需达到 5.10；Redis 快照优先，缺失时回源版本表。非生产环境放行便于联调 */
    private void assertMinaVersion(Integer shId) {
        String releaseVersion = minaReleaseVersionUtil.getReleaseVersion(shId);
        // 快照缺失回源版本表，拿不到按「版本过低」处理（本处口径：缺失不等于放行）
        if (StringUtils.isBlank(releaseVersion)) {
            ZpChamberVersion version = chamberService.getVersion(shId);
            releaseVersion = version == null ? null : version.getReleaseVersion();
        }
        boolean supported = MinaReleaseVersionUtil.isVersionAtLeast(releaseVersion, SignQrConstants.MIN_MINA_VERSION);
        if (!supported && Constants.isProd()) {
            throw new BizException("当前小程序版本过低（需 " + SignQrConstants.MIN_MINA_VERSION
                    + " 及以上），请升级后再使用扫码签名");
        }
    }

    private String requireTicketKey(String ticket) {
        if (StringUtils.isBlank(ticket) || !TICKET_PATTERN.matcher(ticket).matches()) {
            throw new BizException("二维码已过期，请重新生成");
        }
        return ticketKey(ticket);
    }

    private String ticketKey(String ticket) {
        return SignQrConstants.TICKET_KEY_PREFIX + ticket;
    }

    private void assertTicketOwner(String key, Integer shId, Long userId) {
        Integer ticketShId = hgetInt(key, "shId");
        Long ownerId = hgetLong(key, "userId");
        if (shId == null || userId == null || !Objects.equals(ticketShId, shId)
                || !Objects.equals(ownerId, userId)) {
            throw new BizException("该二维码不属于当前账号");
        }
    }

    /** 签名图必须可信 COS 且落在当前协会、当前用户的签名目录 */
    private boolean isOwnedSignature(String url, Integer shId, Long userId) {
        if (!XhyStorageUrlUtils.isTrustedStorageUrl(url)) {
            return false;
        }
        try {
            String path = StringUtils.defaultString(URI.create(url).getPath());
            return path.contains("/shy/" + shId + "/sign/" + userId + "/")
                    || path.contains("/shy/" + shId + "/activity/" + userId + "/");
        } catch (Exception e) {
            return false;
        }
    }

    private String nextTicket() {
        for (int i = 0; i < 10; i++) {
            // 用随机 UUID 片段而不是可预测的雪花 id，避免签名票被猜到
            String ticket = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            if (!redisUtil.hasKey(ticketKey(ticket))) {
                return ticket;
            }
        }
        throw new BizException("签名码生成失败，请重试");
    }

    private Map<String, Object> statusResult(String status, String signUrl, long expireSeconds) {
        Map<String, Object> result = new HashMap<>(4);
        result.put("status", status);
        result.put("signUrl", signUrl);
        result.put("expireSeconds", expireSeconds);
        return result;
    }

    private String hgetString(String key, String field) {
        Object value = redisUtil.hget(key, field);
        return value == null ? null : value.toString();
    }

    private Long hgetLong(String key, String field) {
        String value = hgetString(key, field);
        return StringUtils.isBlank(value) ? null : Long.valueOf(value);
    }

    private Integer hgetInt(String key, String field) {
        String value = hgetString(key, field);
        return StringUtils.isBlank(value) ? null : Integer.valueOf(value);
    }
}
