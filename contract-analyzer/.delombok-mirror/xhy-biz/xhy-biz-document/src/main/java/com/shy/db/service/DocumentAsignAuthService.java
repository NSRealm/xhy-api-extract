package com.shy.db.service;

import com.shy.db.dto.AsignAuthUrlDto;
import com.shy.db.vo.AsignAuthInfoVo;
import com.shy.db.vo.AsignAuthSyncVo;
import com.shy.db.vo.AsignAuthUrlVo;

/**
 * 公文-协会爱签授权认证。
 * <p>
 * 本地只存 3 列（企业账号 / 企业名 / 经办人）；认证状态、到期时间仍实时查爱签，不落库。
 */
public interface DocumentAsignAuthService {

    /**
     * 授权信息（接口 1）：认证状态 + 企业名 + 经办人 + 到期。
     * <p>
     * 企业名的取值优先级：入参 {@code companyName}（认证卡里改过的名字） &gt; 本地已落库的名字
     * （授权时确认过，最接近爱签侧真名） &gt; 协会名称（zp_chamber.name，兜底）。
     * 都没有时退化为本地 companyId + 授权信息判可用性。
     */
    AsignAuthInfoVo getAuthInfo(Integer shId, Long userId, String companyName);

    /** 取认证链接（接口 2） */
    AsignAuthUrlVo getAuthUrl(Integer shId, Long userId, AsignAuthUrlDto dto);

    /** 兜底同步（接口 3）：回调没到时按名称回查，补 companyId */
    AsignAuthSyncVo updateAuthSync(Integer shId, Long userId, String companyName);

    /** 处理授权完成回调（接口 4）：写入 companyId + personId，返回是否处理成功 */
    boolean updateAuthFromCallback(String shIdParam, String rawBody);

    /**
     * 落库爱签企业名（爱签 identityInfo 回写的名字：回调 / 手动刷新 / 进页面时读到的才写）。
     * <p>
     * 写方法：必须由 Controller 在读方法（getAuthInfo / getAuthUrl）**之外**调用 ——
     * 读前缀方法体内的写操作会被 DataSourceAspect 路由到读库，prod 上写不进去。
     * 名称与库里一致时不写库（authInfo 每次进页面都会调，避免空刷 update_time）。
     * <p>
     * ⚠️ **不要在 {@code getAuthUrl}（发起授权）时调用**：那时名字还没被爱签确认，可能是错的；
     * 写进去会覆盖已确认的名字，反查就拿着假名字去查。
     */
    void saveAsignCompanyName(Integer shId, String companyName);

    /** 当前协会可用的爱签企业账号；未认证时返回 null（调用方据此给「尚未完成认证」文案） */
    String getAsignCompanyId(Integer shId);

    /** 当前协会的经办人账号；为空说明回调没到，需重新认证 */
    String getAsignPersonId(Integer shId);
}
