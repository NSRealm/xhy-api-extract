package com.shy.db.spi.member;

import com.shy.common.bo.UserBo;
import com.shy.common.itfc.DisposeJobName;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 用户会籍语义跨模块 SPI：会员关系、职务名、单位关联等。
 * 用户主体池 CRUD 请直接依赖 {@code xhy-biz-actor} 的 {@code UserService}。
 */
public interface MemberUserSpi {

    Map<Long, UserBo> getByIds(List<Long> userIds);

    UserBo getByIdWithMemberInfo(Long userId);

    UserBo getOneByMobile(Integer shId, String mobile);

    void disposeJobName(Integer shId, List<? extends DisposeJobName> list);

    List<Long> getCompanyIdsByUserMemberInfo(Long userId, Integer memberType);

    /**
     * 证书关联手机号：按手机号查用户（含会籍），不存在则创建后返回 userId。
     */
    Long resolveUserIdForCertMobile(Integer shId, String mobile, String username);

    List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId);

    /**
     * 用户与目标单位是否存在服务端可确认的关联：单位会籍/任职、用户所属单位或单位管理员关系。
     * 单位报名、单位券查询用它校验客户端所选单位，不能只信任请求里的 companyId。
     */
    boolean belongsToCompany(Integer shId, Long userId, Long companyId);

    /**
     * 按会员 id 取该会员所属单位 id（会员行 company_id；会员不存在或未挂单位时返回 null）。
     * 与 {@link #findCompanyIdByUser}（按用户反查关联单位）不同：这里直接读会员行归属。
     * 证书等跨域场景读会员单位归属用（xhy Bean 循环依赖治理 #4049：证书域原经 MemberReadSpi 取，
     * 会把 MemberReadSpiImpl 的会员卡/会员检索依赖拉进环）。
     */
    default Long getCompanyIdByMemberId(Long memberId) {
        return null;
    }

    List<Long> getCompanyContactUser(Integer shId, Long companyId);

    /**
     * 按秘书处管理员 id 反查其管辖的用户 id 列表（订单列表管理员范围过滤用）。
     * 返回 null 表示无实现（不限制）；空集合表示无匹配（调用方短路）。
     */
    default List<Long> getUserIdsByAdminId(Integer shId, Long adminId) {
        return null;
    }

    /**
     * 会员下可查看动态的人员列表（含单位员工，userType 传 null 表示不限定）。
     */
    List<UserBo> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId);

    /**
     * 按用户名模糊反查用户 id（会员动态按参与者姓名筛选）。
     */
    default List<Long> getIdsByUsername(Integer shId, String keyword) {
        return java.util.Collections.emptyList();
    }
}
