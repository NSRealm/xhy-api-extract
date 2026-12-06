package com.shy.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 幂等标记：防「同一个操作的并发重复请求」（双击、弱网重试、客户端重复提交）。
 *
 * <p>两种粒度（由 {@code IdempotentAspect} 统一实现，见 docs/design/2026-09-11-幂等拦截器优化.md）：</p>
 * <ul>
 *   <li><b>不写参数</b>（推荐，POST 写接口）：按 {@code idem:{登录人userId}:{类名}#{方法名}} 互斥，
 *       同一人不会并发重复提交同一接口；<b>需登录态</b>（匿名抛「请先登录」）。</li>
 *   <li><b>指定 {@link #uniqSufIdx()} </b>（GET / 查询导出类）：按
 *       {@code IDEMPOTENT:{方法名}:{参数材料}} 互斥，参数材料取「稳定值」（标量直取、对象按字段取值、
 *       过长则 MD5），<b>不使用 {@code Object#hashCode()}</b>——未重写 hashCode 的对象是身份哈希，
 *       同一份内容两次请求会得到不同 key，幂等会完全失效。</li>
 * </ul>
 *
 * <p>两条路径都是「处理中互斥」：方法结束后立即删除 key（成功/失败都删），不做"完成后保留 N 秒"，
 * 因此"第一次已完成、第二次紧接着来"不会被拦（由业务自身的唯一约束兜底）。</p>
 *
 * <p><b>TTL 与慢接口</b>：key 的 TTL 只用于"进程崩溃后自动解锁"，默认取全局 {@code shy.idempotent.ttl-seconds}
 * （30 秒）。<b>耗时可能超过该值的接口必须在注解上声明 {@link #ttlSeconds()}</b>——否则方法还在跑锁就过期了，
 * 用户重试会真的再起一份（服务端上一份仍在跑），负载成倍叠加（2026-09-28 线上排查确认过这条链路）。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Idempotent {

    /**
     * 参与幂等 key 的实参下标（仅查询/导出类接口需要）。
     *
     * <p>为兼容历史调用点保留；语义为"这些下标的参数值决定幂等粒度"。参数材料由
     * {@code IdempotentKeyUtil} 生成稳定值（不再用 hashCode）；下标越界只告警并跳过。</p>
     */
    int[] uniqSufIdx() default {};

    /**
     * 处理中标记的 TTL（<b>秒</b>）：不大于 0 表示用全局配置 {@code shy.idempotent.ttl-seconds}（默认 30 秒）。
     *
     * <p>用秒而不是毫秒是为了可读性：调用处写 {@code @Idempotent(ttlSeconds = 600)} 一眼能看出是 10 分钟。
     * 导出、生成申报表、批量导入等"分钟级"接口应显式声明，让锁覆盖整个执行过程，
     * 避免中途过期被用户重试叠加（2026-09-28 线上排查确认过这条链路）。</p>
     */
    long ttlSeconds() default -1L;
}
