package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.vo.*;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.vo.CompanyListForMap;
import com.shy.db.vo.InternationalMemberCountVo;
import com.shy.db.vo.MemberJobCountVo;
import com.shy.db.vo.MemberInfoVo;
import com.shy.db.vo.ZpUserListForMap;

import java.util.List;
import java.util.Map;

/**
 * 会员搜索与名录查询（列表、地图、PC 名录、ES 等）。
 */
public interface MemberSearchService {

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId);

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch);

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel);

    List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId);

    List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch);

    List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel);

    /**
     * 按会员等级统计人数（会员列表左侧等级栏的人数徽标）。
     *
     * <p>人数随列表筛选条件变化但<b>忽略</b> {@code jobId}：切换等级时各等级人数保持稳定。</p>
     */
    List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel);

    /**
     * 按条件取会员列表。
     *
     * @param fillAnswers 是否装配动态表单答案（列表展示要，按筛选条件导出只要 id，见 2000 人批量的性能考虑）
     */
    List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch,
                                               Integer adminLevel, boolean fillAnswers);

    /**
     * 补会员标签（名称串）。
     *
     * <p>入参放宽成 `List&lt;? extends MemberListItem&gt;`：专委会关注列表的行对象是 MemberListItem 的子类，
     * 直接复用本方法，避免标签口径在两处漂移。</p>
     */
    void fillMemberTags(Integer shId, List<? extends MemberListItem> list);

    List<XhyMember> findAllMembers(Integer shId, String startTime, String endTime);

    Map<String, String> showMemberInfo(Integer shId, String keyword, Integer type, Integer branchId);

    Map<String, Object> searchMemberSimpleInfo(Integer shId, String keyword, Integer searchType,
                                               Integer page, Integer size, Integer listType, Integer subType);

    MemberInfoVo searchMemberDetail(Integer shId, Long memberId);

    List<FormFieldBo> getMemberDetailForPc(Integer shId, Long recordId, Integer type, Long memberId);

    List<ZpUserListForMap> getUserWithBranchForMap(MemberMapSearchBo searchBo);

    List<CompanyListForMap> getCompanyListForMap(CompanyMapSearchBo searchBo);

    List<InternationalMemberCountVo> countCompanyMemberByInternationalCode(Integer shId);

    Map<String, Object> getInternationalMemberListForPc(Integer shId, String internationalCode, Integer page, Integer size);

    Map<String, Object> getMemberListForPc(Integer shId, PcMemberSearchBo searchBo);

    List<SearchResultVO> searchEs(Integer shId, String keyword);

    List<XhyUser> searchMemberUser(Integer shId, String keyword);

    Map<String, MemberListItem> getMemberMapByCompanyNames(Integer shId, List<String> companyNames);

    Map<String, MemberListItem> getMemberMapByUserMobiles(Integer shId, List<String> mobiles);
}
