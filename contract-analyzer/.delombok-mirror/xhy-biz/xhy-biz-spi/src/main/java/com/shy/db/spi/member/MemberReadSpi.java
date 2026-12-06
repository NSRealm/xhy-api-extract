package com.shy.db.spi.member;

import com.shy.common.bo.MemberBo;
import com.shy.db.bo.UserAttendExportSearchBo;

import java.util.List;

/**
 * 会员只读 SPI。
 */
public interface MemberReadSpi {

    List<MemberBo> getByIds(List<Long> memberIds);

    /**
     * 按 id 直查会员（不按 deleted 过滤，与主键直查语义一致——已退会会员的存量动态仍可查看/维护）。
     */
    MemberBo getById(Long memberId);

    /**
     * @return 会员关联单位 id，无则 null
     */
    Long getCompanyId(Long memberId);

    /**
     * 会员所属单位是否与给定 companyId 相同（证书同单位查看不脱敏等场景）
     */
    boolean isSameCompany(Long memberId, Long companyId);

    /**
     * 按职务批量查会员（代金券按职务发放场景）。
     */
    default List<MemberBo> getByJobIds(Integer shId, List<Integer> jobIds) {
        return java.util.Collections.emptyList();
    }

    /**
     * 查会员名片最小信息（「我的参与」年度报告展示：职务/会员类型/展示名/头像）。
     */
    MemberCardInfoBo getMemberCardInfo(Integer shId, Long memberId);

    /**
     * 按会员列表筛选条件查会员（按会员筛选条件导出会员动态场景），返回 map 中 "list" 为 List&lt;MemberListItem&gt;。
     */
    default java.util.Map<String, Object> searchMembers(UserAttendExportSearchBo params, Long userId) {
        return java.util.Collections.emptyMap();
    }
}
