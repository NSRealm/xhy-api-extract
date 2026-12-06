package com.shy.db.util;

import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.TokenUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 会员域操作日志的「操作人」解析。
 *
 * <p>{@code TokenUtils#getPrincipal()} 依赖请求上下文：后台编辑、行内修改、导入都在请求线程里，
 * 能拿到管理员/会员身份；而 {@code MemberEnrichAfterCreateListener} 是 {@code @Async + AFTER_COMMIT}
 * 的异步线程，取不到请求会抛异常。异步场景必须由**发布事件的请求线程**先取好操作人放进事件，
 * 异步线程只用事件上的值。</p>
 *
 * <p>口径：管理员取账号名；会员侧登录人（代表人 / 联络人 / 单位员工）取登录名，登录名为空时记「会员」；
 * 取不到登录态（异步 / 定时任务）记「系统」。<b>不再产出「会员本人」代号</b>——关注记录要能看出是谁点的
 * （见 docs/design/设计说明书-专委会关注记录会员可点与操作人显示-v1.md）。</p>
 *
 * @author chengzhihui
 * @date 2026/10/27
 */
@Component
public class MemberOperationUserSupport {

    public static final String SYSTEM = "系统";
    public static final String ADMIN_FALLBACK = "管理员";
    /** 会员侧登录名缺失时的兜底展示；不写「会员本人」代号 */
    public static final String MEMBER_FALLBACK = "会员";

    private static final int OP_USER_MAX_LENGTH = 100;

    @Resource
    private TokenUtils tokenUtils;

    /**
     * 关注/取关日志的操作人：当前登录人是谁就记谁，与目标会员行无关，因此不回查会员表。
     * 管理员记账号；会员侧记登录名（代表人、联络人都一样）；登录名缺失时记「会员」，无登录态记「系统」。
     */
    public String currentCommitteeOpUser() {
        try {
            XhyPrincipal principal = tokenUtils.getPrincipal();
            if (principal == null) {
                return SYSTEM;
            }
            if (Objects.equals(principal.getPrincipalType(), PrincipalType.ADMIN.getType())) {
                return limitOpUser(StringUtils.defaultIfBlank(principal.getUsername(), ADMIN_FALLBACK));
            }
            return limitOpUser(StringUtils.defaultIfBlank(principal.getUsername(),
                    principal.isMember() ? MEMBER_FALLBACK : SYSTEM));
        } catch (Exception e) {
            return SYSTEM;
        }
    }

    private String limitOpUser(String name) {
        if (name == null || name.length() <= OP_USER_MAX_LENGTH) {
            return name;
        }
        return name.substring(0, OP_USER_MAX_LENGTH);
    }
}
