package com.shy.common.mybatis.aspect;

import com.shy.common.annotation.Idempotent;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.IdempotentKeyUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RequestContextUtil;
import com.shy.common.util.TokenUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 幂等切面：防「同一个操作的并发重复请求」（双击、弱网重试、客户端重复提交）。
 *
 * <p>按 HTTP 方法两种粒度（见 docs/design/2026-09-11-幂等拦截器优化.md）：</p>
 * <ul>
 *   <li><b>参数粒度</b>（{@code @Idempotent(uniqSufIdx = {...})}，用于 GET/查询导出类）：
 *       key = {@code IDEMPOTENT:{方法名}:{参数材料}}，参数材料由
 *       {@link IdempotentKeyUtil} 生成稳定值（<b>不再用 {@code Object#hashCode()}</b>，
 *       未重写 hashCode 的对象是身份哈希，会导致同一份内容两次请求得到不同 key、幂等失效）；</li>
 *   <li><b>粗粒度</b>（{@code @Idempotent} 无参数，用于 POST 写接口）：
 *       key = {@code idem:{登录人userId}:{类名}#{方法名}}，同一人同一操作互斥；需登录态，匿名抛「请先登录」。</li>
 * </ul>
 *
 * <p>两条路径都是「处理中互斥」：{@code tryLock} 失败即返回「系统处理中，请稍后重试！」，
 * 方法结束 finally 必删 key（成功/失败都删）；TTL 仅防进程崩溃把 key 卡死，
 * 默认取 {@code shy.idempotent.ttl-seconds}（30 秒），慢接口用 {@code @Idempotent(ttlSeconds = ...)} 单独声明。</p>
 */
@Component
@Aspect
public class IdempotentAspect {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IdempotentAspect.class);
    /**
     * 处理中标记的默认 TTL（秒）：正常结束会 finally 删除，此处仅防进程崩溃导致 key 卡住。
     * 慢接口可用 {@code @Idempotent(ttlSeconds = ...)} 单独声明（见 {@link Idempotent#ttlSeconds()}）——
     * TTL 小于方法耗时时锁会中途过期，用户重试就会真的再起一份。
     */
    @Value("${shy.idempotent.ttl-seconds:30}")
    private long defaultTtlSeconds;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private TokenUtils tokenUtils;

    @Pointcut("@annotation(com.shy.common.annotation.Idempotent)")
    public void idempotent() {
    }

    @Around("idempotent()")
    public Object idempotentAspect(ProceedingJoinPoint jp) throws Throwable {
        MethodSignature signature = (MethodSignature) jp.getSignature();
        Method method = signature.getMethod();
        Idempotent annotation = method.getAnnotation(Idempotent.class);
        // 注解显式声明了参数下标：按参数粒度去重（GET/查询导出类，同一用户不同参数不能被误拦）
        if (annotation.uniqSufIdx().length > 0) {
            return paramGranularityIdempotent(jp, method, annotation);
        }
        // 未声明参数下标：按「登录人 + 类#方法」粗粒度去重（POST 写接口，一人不会并发重复提交同一接口）
        Long userId = currentUserId();
        if (userId == null || userId <= 0) {
            // 这类接口需登录态，匿名直接抛（避免把全匿名归成一个 key）
            throw new BizException("请先登录");
        }
        // 用声明类而不是 getTarget().getClass()：CGLIB 代理下前者才是稳定的业务类名
        String key = "idem:" + userId + ":" + signature.getDeclaringType().getSimpleName() + "#" + method.getName();
        if (log.isDebugEnabled()) {
            log.debug("幂等互斥（粗粒度）：key={}", key);
        }
        return lockAndProceed(jp, key, resolveTtlMs(annotation));
    }

    /**
     * 取当前登录人 userId（匿名/无登录返回 null）
     */
    private Long currentUserId() {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            return null;
        }
        try {
            return tokenUtils.getPrincipalWithOutCheck(request).getUserId();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 参数粒度路径（GET/查询导出类）：key = {@code IDEMPOTENT:方法名:参数材料}。
     * 参数材料由 {@link IdempotentKeyUtil} 生成稳定值，下标越界只告警并跳过（不让注解笔误把接口打成 500）。
     */
    private Object paramGranularityIdempotent(ProceedingJoinPoint jp, Method method, Idempotent annotation) throws Throwable {
        String material = IdempotentKeyUtil.buildMaterial(jp.getArgs(), annotation.uniqSufIdx());
        StringBuilder key = new StringBuilder(Constants.IDEMPOTENT_PREFIX).append(method.getName());
        if (!material.isEmpty()) {
            key.append(':').append(material);
        }
        if (log.isDebugEnabled()) {
            log.debug("幂等互斥（参数粒度）：key={}", key);
        }
        return lockAndProceed(jp, key.toString(), resolveTtlMs(annotation));
    }

    /**
     * 取本次操作的处理中标记 TTL（毫秒）：注解声明（秒）优先，否则用全局默认 shy.idempotent.ttl-seconds
     */
    private long resolveTtlMs(Idempotent annotation) {
        long ttlSeconds = annotation.ttlSeconds() > 0 ? annotation.ttlSeconds() : defaultTtlSeconds;
        // 注解与配置统一用秒（可读性），这里换算成毫秒交给 RedisUtil
        return TimeUnit.SECONDS.toMillis(ttlSeconds);
    }

    /**
     * 处理中互斥：抢锁失败即提示；结束（含异常）必删 key
     */
    private Object lockAndProceed(ProceedingJoinPoint jp, String key, long ttlMs) throws Throwable {
        if (!redisUtil.tryLock(key, ttlMs)) {
            throw new BizException("系统处理中，请稍后重试！");
        }
        try {
            return jp.proceed();
        } finally {
            redisUtil.del(key);
        }
    }
}
