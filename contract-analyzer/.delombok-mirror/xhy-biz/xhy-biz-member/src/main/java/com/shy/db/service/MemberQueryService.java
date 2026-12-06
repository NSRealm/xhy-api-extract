package com.shy.db.service;

import com.shy.common.bo.MemberBo;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dto.CompanyMemberSignUpInfo;
import com.shy.db.dto.PersonalMemberSignUpInfo;
import com.shy.db.dto.SimpleMemberInfoDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.ZpMemberSession;
import com.shy.db.vo.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员只读查询服务
 *
 * <p>用于打破 {@link MemberService}、{@link UserService}、{@link MemberUserService}
 * 之间的循环依赖。所有方法必须满足以下约束：</p>
 * <ul>
 *     <li>只读、无事务副作用；</li>
 *     <li>实现仅依赖 Mapper 层，不得依赖任何业务 Service。</li>
 * </ul>
 */
public interface MemberQueryService {

    List<XhyMember> getByIds(List<Long> memberIds);

    List<XhyMember> getByCompanyId(Integer shId, Long companyId);

    Map<Long, List<XhyMember>> getByCompanyIds(Integer shId, List<Long> companyIds);

    XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos);

    Boolean memberNotExpired(List<XhyMember> memberInfos);

    XhyMember getById(Long memberId);

    List<XhyMember> getByUserId(Long userId);

    List<XhyMember> getByUserIds(List<Long> userIds);

    List<XhyMember> getByAdminId(Integer shId, Long adminId);

    XhyMember getByCompanyId(Long companyId);

    XhyMember getByCompanyId(Long companyId, Integer branchId);

    default XhyMember getMemberById(Long memberId) {
        return getById(memberId);
    }

    /**
     * 按主键 + 租户查询会员，管理端按 memberId 取数时必须走这里。
     */
    XhyMember getByIdAndShId(Long memberId, Integer shId);

    List<XhyMember> getByCompanyIds(Integer shId, Integer branchId, List<Long> companyIds);

    XhyMember getMemberByMcId(Long mcId, Integer shId);

    List<XhyMember> getByShIdAndBranchId(Integer shId, Integer branchId, Integer jobId);

    XhyMember getExistByJobId(Integer shId, Integer jobId);

    XhyMember getExistByShIdAndBranchId(Integer shId, Integer branchId);

    boolean existMemberByCompanyIdAndBranchId(Integer shId, Integer branchId, Long companyId);

    boolean existPersonMember(Integer shId, Long userId, Integer branchId);

    List<XhyMember> getByJobIds(Integer shId, List<Integer> jobIds);

    List<XhyMember> getByMemberIds(List<Long> memberIds);

    boolean isNotExpired(XhyMember member);

    boolean isNotExpired(MemberBo member);

    List<MemberListItem> getMemberOffers(Integer shId, Long memberId);

    List<MemberListItem> getMemberOffersByMemberIds(Integer shId, List<Long> memberIds);

    List<Integer> getJobIdsByShIdAndBranchId(Integer shId, Integer branchId);

    List<XhyMember> getByJobNameLikeBranch(Integer shId, String branchName);

    List<Integer> getBranchIdsByShId(Integer shId, Boolean isOffer);

    List<ZpMemberSession> getCurrentMembers(Integer shId);

    Long getMemberIdByCompanyName(Integer shId, String companyName);

    Long getPrimaryMemberIdByCompanyId(Integer shId, Long companyId);

    List<MemberWithUserVo> getSettleUserList(Integer shId, Integer branchId, String keyword, String field);

    List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, Date expireTime, String keyword,
                                             Boolean expired, Long adminId, String sort, String regionCode, Integer jobId);

    List<SimpleMemberInfoDto> getAllMember(Integer shId, Integer branchId, Integer memberType);

    /**
     * 按文件里的唯一标识反查会员候选（键驱动，供导入识别已有会员，避免加载整个租户）。
     * tags 由调用方按会员类型准备：单位会员给单位名称，其它类型给手机号。
     */
    List<SimpleMemberInfoDto> getImportCandidates(Integer shId, Integer memberType, List<String> tags);

    List<MemberExpireInfo> getMembersByCompanyNameOrUsername(Integer shId, String keyword);

    List<CompanyMemberSignUpInfo> getCompanyMembers(Integer shId, Integer branchId);

    List<PersonalMemberSignUpInfo> getPersonalMembers(Integer shId, Integer branchId);

    XhyMember getByCompanyUser(Integer shId, Long userId);

    List<XhyMember> getByMemberNos(Integer shId, Integer branchId, List<String> memberNos);

    List<HonestyMember> getListByShIdAndPartake(Integer shId, Boolean partake, String mobile, String username);

    int countActiveMembers(Integer shId);

    List<ZpMyJobList> selectJobList(Long memberId, Integer shId);

    ZpMyJobMemShipList getJobMembership(Long memberId, Integer shId);

    List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId,
                                        List<Integer> notShownJobIds, Integer orgId, String memberRegions,
                                        String nativeCodes, String nativeCode, Integer sort,
                                        List<Long> companyIds, Integer companyRegion);

    List<ZpUserListForMap> getCompanyMap(Integer shId, String keyword, String regionCode);

    List<String> getDistinctMemberRegionCodes(Integer shId, boolean personalOnly);

    Map<Integer, Map<Integer, Integer>> countMemberByType(List<Integer> shIds);

    List<StaffVo> getPersonalMembersByCompanyId(Integer shId, Long companyId, String keyword);

    List<StaffVo> getStaffListWithApplyInfo(Integer shId, Long companyId, String keyword);

    List<XhyMember> listNeedEsSync(Integer shId, Integer memberType, int limit);

    List<XhyMember> getByBranchId(Integer shId, Integer branchId);

    List<XhyMember> listCompanyMembers(Integer shId);

    List<TKJob> getJobListWithCompany(Integer shId);

    /**
     * 分页查询会员入会/任职/变更/退会申请流程
     *
     * @param shId     协会 id
     * @param memberId 会员 id
     * @param page     页码，从 1 开始
     * @param size     每页条数
     */
    PageRespVo<MemberProcessListVo> getMemberProcessList(Integer shId, Long memberId, Integer page, Integer size);
}
