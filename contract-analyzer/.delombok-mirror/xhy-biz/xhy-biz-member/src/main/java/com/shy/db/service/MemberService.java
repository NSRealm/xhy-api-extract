package com.shy.db.service;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.RegionInfo;
import com.shy.common.vo.*;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.dto.CompanyMemberSignUpInfo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.MemberShipJobStatDto;
import com.shy.db.dto.PersonalMemberSignUpInfo;
import com.shy.db.dto.SimpleMemberInfoDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.vo.*;

import javax.annotation.Nullable;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface MemberService {

    void setMemberSort(XhyMember member, List<Integer> jobIds, Integer oldJob);

    /**
     * 根据条件计数
     * @return
     */
    int countMembersByCondition(Integer shId, Date startTime, Date endTime);

    void dealMemberSort(List<XhyMember> addMembers, Integer shId, Integer branchId, int jobType);

    void dealMemberLogin(Integer shId, List<XhyMemberUser> memberUsers);

    void clearMemberCountCache(Integer shId);

    Boolean memberNotExpired(List<XhyMember> memberInfos);

    XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos);

    void setMemberJob(XhyMember member, List<TKJob> jobList, Map<Integer, String> branchMap);

    List<XhyMember> getByJobIds(Integer shId, List<Integer> jobIds);

    /**
     * 会员退会
     * @param departUser
     */
    void userDepartAndBranch(TkUserDepart departUser);

    List<ZpUserListForMap> getUserWithBranchForMap(MemberMapSearchBo searchBo);

    /**
     * 单位地图
     * @param searchBo 搜索条件
     * @return 单位地图数据
     */
    List<CompanyListForMap> getCompanyListForMap(CompanyMapSearchBo searchBo);

    /**
     * 按国际代码统计单位会员数量（只返回有数据的国家/地区）
     * @param shId 商会id
     * @return 国际代码、国家名称、数量
     */
    List<InternationalMemberCountVo> countCompanyMemberByInternationalCode(Integer shId);

    /**
     * 按国际代码分页查询单位会员列表
     * @param shId 商会id
     * @param internationalCode 规范化后的国际区号，如 86、81
     * @param page 页码
     * @param size 每页条数
     * @return list 和 total
     */
    Map<String, Object> getInternationalMemberListForPc(Integer shId, String internationalCode, Integer page, Integer size);

    /**
     * 会员批量退会
     *
     * @param departUserList 退会列表
     */
    void batchDepart(List<TkUserDepart> departUserList);

    Map<String, Object> getUserArchivesList(Integer shId, Long memberId, Integer page, Integer rows);

    int addUserArchives(TkUserArchives record);

    int updateUserArchives(TkUserArchives zpUserArchives);

    int deleteUserArchives(Integer shId, Long id);

    List<HonestyMember> getListByShIdAndPartake(Integer shId, Boolean partake, String key, String... props);

    int getMemberCount(Integer shId, Boolean partake);

    void batchUpdateSelective(List<XhyMember> updates);

    List<XhyMember> getByJobNameLikeBranch(Integer shId, String branchName);

    String exportMemberInfo(Integer shId, Long memberId);

    List<ZpMemberSession> getCurrentMembers(Integer shId);

    void updateExpireTime(Integer shId, List<Long> memberIds, Date expireTime);

    List<XhyMember> getByIds(List<Long> memberIds);

    /**
     * 按用户批量取该用户名下的会籍（`xhy_member.user_id`），供"这个用户有没有个人会籍/单位会籍"这类判断。
     */
    List<XhyMember> getByUserIds(List<Long> userIds);

    XhyMember getMemberById(Long memberId);

    void updateById(XhyMember member);

    void updateShowType(Integer shId, Long memberId, Integer showType);

    List<ZpMyJobList> selectJobList(Long memberId, Integer shId);

    ZpMyJobMemShipList getJobMembership(Long memberId, Integer shId);

    com.shy.db.vo.DefaultMemberFeePayYearsVo getDefaultMemberFeePayYears(Long memberId, Integer shId);

    List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId, List<Integer> notShownJobId, Integer orgId,
                                        String memberRegions, String userNatives, String nativeRegionCode,
                                        Integer sort, List<Long> companyIds, Integer companyRegion);

    void allocateAdmin(Integer shId, List<Long> memberIds, Long adminId);

    Map<String, Object> getExpiredMembers(Integer shId, Date expireTime, String keyword, Integer page, Integer size,
                                          Boolean expired, Long adminId, Date expireSoonEndTime, Date overdueStartTime,
                                          Integer jobId, HttpServletRequest request);

    void recoverMember(Integer departId, Integer shId);

    List<ZpUserListForMap> getCompanyMap(Integer shId, String keyword, String regionCode);

    CommitteeMemberDetailVo getCommitteeMemberDetail(Long memberId, Long userId, Integer shId);

    /**
     * 根据导出类型 导出会员信息
     *
     * @param params     导出参数
     * @param exportType 导出类型 default 默认不带附件 fileExcel带附件导出
     * @param task 任务信息
     */
    String exportMemberInfo(MemberSearchBo params, String exportType, ExportTaskBo task);

    /**
     * 导出全量会员信息
     *
     * @param shId      协会id
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param taskId    任务id
     * @param saveKey   上传路径
     * @param adminId
     */
    void exportAllMemberInfo(Integer shId, Date startTime, Date endTime, Long taskId, @Nullable String saveKey, Long adminId);

    Map<String, Object> staffList(Integer shId, Long companyId, String keyword, Integer pageNum, Integer pageSize);

    Date getJobExpireTime(Date startTime, Integer payYear, TKJob job);

    Date getJobExpireTime(Date startTime, Integer payYear, XhyGlobalConfig chamberSetting, TKJob job);

    /**
     * 维护会员已缴费至（仅依据 endTime）与会员到期时间（依据 effectiveTime）。
     *
     * @param endTime       缴费续至，只参与 payedTo
     * @param effectiveTime 有效期至，参与 expireTime；为 null 时与历史逻辑一致，按 endTime 更新到期
     */
    void updateMemberPayedToAndExpireTime(Long memberId, Date endTime, Date effectiveTime);

    ZpRole getRoleByMemberId(Long memberId, Integer shId);


    void updatePayedTo(Integer shId, Long memberId, Date payedTo);

    /**
     * 批量修改已缴费之
     *
     * @param shId
     * @param memberIds 会员ids
     * @param payedTo   已缴费之
     */
    void batchUpdatePayedTo(Integer shId, List<Long> memberIds, Date payedTo);

    void updateMemberBranchId(Long memberId, Integer branchId);

    /**
     * 获取所有会员的区域信息，初始的会员区域数据是从company表同名字段迁移过来的
     * 区域信息绑定会员member，籍贯信息绑定用户user
     *
     * @param shId       shId
     * @param needPerson
     * @return 所有会员的区域信息
     */
    List<RegionInfo> getMemberRegions(Integer shId, Boolean needPerson);


    BigDecimal getTotalFeeByMemberIds(List<Long> memberIds);

    BigDecimal getMembershipFeeByMemberId(XhyMember member);

    BigDecimal getMembershipFeeByMemberId(XhyMember member, TKJob job);

    BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job);

    BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged);

    BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged,
                                            XhyGlobalConfig chamberSetting);

    BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear);

    BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear,
                                           XhyGlobalConfig chamberSetting);

    void deleteMember(Integer shId, Long memberId);

    XhyMember getByCompanyId(Long companyId);

    XhyMember getByCompanyId(Long companyId, Integer branchId);

    List<XhyMember> getByCompanyId(Integer shId, Long companyId);

    /**
     * 入驻会员列表
     *
     * @param 。。。 搜索条件
     */
    Map<String, Object> getSettleUserList(Integer shId, Integer branchId, Integer page, Integer limit, String keyword, String field);

    XhyMember getExistByJobId(Integer shId, Integer jobId);

    XhyMember getExistByShIdAndBranchId(Integer shId, Integer branchId);


    void sortByName(Integer shId, Integer jobId, Integer branchId);

    void reSort(Integer shId, Integer jobId, Integer branchId);

    List<Integer> getBranchIdsByShId(Integer shId, Boolean isOffer);

    /**
     * 根据单位名称获取单位会员memberId
     *
     * @param companyName
     * @return
     */
    Long getMemberIdByCompanyName(Integer shId, String companyName);

    /**
     * 根据职务获取人员信息
     *
     * @param jobIds 职务id
     * @return map jobId -> user[]
     */
    Map<Integer, List<XhyUser>> getUsersByJobIds(Integer shId, List<Integer> jobIds);

    /**
     * 单位会员添加联系人
     *
     */
    Long addContact(UserFormDto contact, boolean needCheck);

    /**
     * 修改会员排序
     *
     * @param memberId  会员id
     * @param sortOrder 改后值
     */
    void updateSort(Integer shId, Long memberId, Integer sortOrder);

    List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, String jobDesc, String regionCode);


    List<SimpleMemberInfoDto> getAllMember(Integer shId, Integer branchId, Integer memberType);

    /**
     * 按文件里的唯一标识反查会员候选（供导入识别已有会员，不加载整个租户）。
     * tags 由调用方按会员类型准备：单位会员给单位名称，其它类型给手机号。
     */
    List<SimpleMemberInfoDto> getImportCandidates(Integer shId, Integer memberType, List<String> tags);

    void batchInsert(Integer shId, List<XhyMember> addMembers);

    void updateSortByAdd(Integer shId, int sort, Integer branchId, int count);

    /**
     * 判断某人是否存在会员资格（属于会员单位/是会员并且会员在有效期）
     *
     * @param judgePrice 是否用于判断会员价
     */
    boolean getIsMember(Long userId, boolean judgePrice);

    /**
     * 判断某人是否存在会员资格（属于会员单位/是会员并且会员在有效期）
     */
    boolean getIsMember(UserFormDto user);

    Map<String, XhyMember> getIsMemberByCompanyNames(Integer shId, List<String> companyNames);

    /**
     * 查找分会member信息
     *
     * @param shId     shId
     * @param branchId branchId
     * @param jobId
     */
    List<XhyMember> getByShIdAndBranchId(Integer shId, Integer branchId, Integer jobId);

    XhyMember getMemberByMcId(Long mcId, Integer shId);

    int getExpiredCount(Integer shId, boolean expired, Long userId);

    int getExpiredCount(Integer shId, boolean expired, Long userId, Integer branchId);

    /**
     * 会员某个年份缴费情况列表
     *
     * @param shId     shId
     * @param payed    是否已缴
     * @param year     年份
     * @param page     分页页数
     * @param size     分页条数
     * @param keyword
     * @param branchId
     * @param jobId    会员等级id，可选
     * @return map
     */
    Map<String, Object> memberShipStatusList(Integer shId, Boolean payed, String year, Integer page, Integer size, String keyword, Integer branchId, Integer jobId);

    Map<String, Object> statMemberFee(Integer shId, String year, Integer branchId, Integer jobId);

    List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds);

    List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds);

    boolean checkOweFee(Integer shId, Long userId, Long companyId);

    boolean existMemberByCompanyIdAndBranchId(Integer shId, Integer branchId, Long companyId);

    boolean existPersonMember(Integer shId, Long userId, Integer branchId);

    Object getMemberCountByCache(Integer shId);

    Map<Long, List<XhyMember>> getByCompanyIds(Integer shId, List<Long> companyIds);

    /**
     * 批量转会/批量修改任职
     *
     * @param shId         商会id
     * @param branchId     分会id
     * @param memberIds    会员ids（任职修改时可为空）
     * @param jobIds       职务id
     * @param transferType 转会类型 2：迁移 1：新增（任职修改时固定为2）
     * @param offerIds     任职ids（仅任职修改时传）
     * @return
     */
    HashMap<String, Object> batchTransferMember(Integer shId, Integer branchId, List<Long> memberIds, List<Integer> jobIds,
                                                      Integer transferType, List<Long> offerIds);

    String getMemberSubject(Long memberId);

    List<MemberExpireInfo> getMembersByCompanyNameOrUsername(Integer shId, String keyword);

    String exportMemberFeeExpireRecord(Integer shId, Date expireTime, Long adminId, String keyword, Boolean expired,
                                       HttpServletRequest request, List<Long> memberIds, Integer jobId);

    Boolean checkMobileIsMember(Integer shId, String mobile);

    Boolean checkUserInMembers(Long userId, List<Long> memberIds);

    XhyMember checkCompanyIsMember(Integer shId, String companyName, Boolean checkExpired);

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId);

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch);

    Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel);

    /**
     * 按会员等级统计人数（会员列表左侧等级栏的人数徽标），筛选口径与列表一致但不含已选等级。
     */
    List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel);

    List<XhyMember> findAllMembers(Integer shId, String startTime, String endTime);

    Map<String, String> showMemberInfo(Integer shId, String keyword, Integer type, Integer branchId);

    List<XhyMember> getByMemberIds(List<Long> memberIds);

    Boolean checkUserIdIsMember(Integer shId, Long userId);

    List<CompanyMemberSignUpInfo> getCompanyMembers(Integer shId, Integer branchId);

    List<PersonalMemberSignUpInfo> getPersonalMembers(Integer shId, Integer branchId);

    MemberCardInfoVo getMemberCardInfo(Integer shId, Long memberId);

    /**
     * 会员搜索（限制只返回表头展示的字段）
     * @return
     */
    Map<String, Object> searchMemberSimpleInfo(Integer shId, String keyword, Integer searchType,
                                               Integer page, Integer size, Integer listType, Integer subType);

    MemberInfoVo searchMemberDetail(Integer shId, Long memberId);

    Integer statMemberData(Integer shId, String startDate, String endDate);

    List<Map<String, Object>> statMemberDataList(Integer shId, Date startDate, Date endDate, List<String> datas);

    Map<Long, Map<Long, List<List<FormFieldBo>>>> memberAllFields(Integer shId, Long memberId, boolean onlyShow);

    void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String compAdmin);

    void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId);

    void updateWithFields(Integer shId, MemberFormDto memberForm);

    Long createMember(MemberFullInfoDto memberFullInfoDto);

    void changeDelegate(Integer shId, Long memberId, String mobile);

    void updateNote(Integer shId, Long memberId, String note);

    List<XhyMember> findWithOutMemberNo(Integer shId, List<Long> memberIds);

    /**
     * 根据userId获取所在单位的单位会员信息
     */
    XhyMember getByCompanyUser(Integer shId, Long userId);
    /**
     * 判断会员是否需要完善信息
     */
    Integer needImprove(Integer shId, Long memberId);

    /**
     * 获取可分析的字段列表 -- 目前仅支持带选项的字段
     * @param shId shId
     * @param memberType 会员类型
     * @return 可分析的字段列表
     */
    List<FormFieldBo> getStatFields(Integer shId, Integer memberType);
    /**
     * 字段分析结果
     * @param shId shId
     * @param memberType 会员类型
     * @param fieldId 字段id
     * @param branchId 分支机构id
     * @return 字段分析结果
     */
    List<FieldStatVo> fieldStat(Integer shId, Integer memberType, Long fieldId, Integer branchId);

    List<FormPageBo> delegateFields(Integer shId, Long memberId);

    List<FormPageBo> contactFields(Integer shId, Long memberId);

    List<XhyMember> getByMemberNos(Integer shId, Integer branchId, List<String> memberNos);

    List<MemberStatVo> getBranchMemberCountByCache(Integer shId);

    List<MemberStatVo> getMemberJobStatByCache(Integer shId, Integer memberJobStatType);

    List<MemberStatVo> getMemberAgeStatByCache(Integer shId);

    MemberOverviewVo getMemberOverviewVo(Integer shId);

    List<MembershipStatVo> getMembershipStatByCache(Integer shId);

    Map<Long, Boolean> getIsMember(Integer shId, List<UserFormDto> userFormDtos);

    /**
     * 根据单位名称判断是否是有效会员
     */
    boolean getIsMemberByCompanyName(Integer shId, String companyName, Long userId);

    List<RegionStatVo> memberRegionStat(Integer shId, String regionCode);

    void batchGenMemberNo(Integer shId, List<Long> memberIds, String lockKey);

    void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit);

    /**
     * 管理端编辑业务字段答案：按 shId 校验字段归属。
     */
    void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Integer shId);

    void updateCustomFee(Integer shId, Long memberId, BigDecimal customFee, String customFeePriceConfig);

    void deleteContact(Integer shId, Long memberId, Long userId, boolean needCheck);

    List<UserFormDto> getContacts(Integer shId, Long memberId);

    Long getMemberIdByUserId(Long userId);

    /**
     * 获取官网会员列表
     * @param mappingShId 映射商会id
     * @return 会员列表
     */
    Map<String, Object> getMemberListForPc(Integer mappingShId, PcMemberSearchBo searchBo);

    List<FormFieldBo> getMemberDetailForPc(Integer mappingShId, Long recordId, Integer type, Long memberId);

    /**
     * 根据类型对会员计数 <memberType, memberCount>
     * @return
     */
    Map<Integer,Map<Integer, Integer>> countMemberByType(List<Integer> shIds);

    Boolean checkUserIdIsCompanyMember(Integer shId, Long userId);

    void updateMcId(Integer shId, List<ZpMemberCert> mcs, MemberTypeEnum memberTypeEnum);

    MemberFormInfo memberFormInfo(Integer shId, Long memberId);

    /**
     * @param memberId 会籍 id，与 offerId 二选一
     * @param offerId  任职 id，与 memberId 二选一
     */
    CertWithFields permitListWithMemberInfo(Integer shId, Integer certId, Long memberId, Long offerId);

    List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long memberId);


    Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size);

    Map<String, Object> staffListWithApplyInfo(Integer shId, Long companyId, String keyword, Integer page, Integer size);

    Map<String, Object> getOfferListByLinkId(Long memberId, Integer page, Integer size, Integer shId);

    Map<Long, List<MemberListItem>> getOfferByLinkIds(Integer shId, List<Long> memberIds);

    XhyMember getMemberInfoWithStaff(Integer shId, Long userId, Long memberId);

    /**
     * 根据职务统计会费缴纳
     * @return
     */
    List<MemberShipJobStatDto> statMemberFeeByJob(Integer shId, Integer branchId, String year, Integer jobId);

    List<MemberListItem> findNeedSyncEs(Integer shId, Integer memberType);

    void updateEsSync(Integer shId, List<Long> ids);

    List<FormFieldBo> getMemberFields(Integer shId, Integer memberType);

    void batchGenerateMemberRegion(Integer shId);

    List<SearchResultVO> searchEs(Integer shId, String keyword);

    List<XhyMember> getByBranchId(Integer shId, Integer branchId);

    /**
     * 根据单位名称集合 获取会员信息
     */
    Map<String, MemberListItem> getMemberMapByCompanyNames(Integer shId, List<String> companyNames);

    /**
     * 根据用户手机号集合 获取会员信息
     */
    Map<String, MemberListItem> getMemberMapByUserMobiles(Integer shId, List<String> mobiles);

    void deleteByIds(List<Long> deleteMemberIds);

    List<XhyUser> searchMemberUser(Integer shId, String keyword);

    List<XhyUser> getCertReceiverList(Long companyId, Integer shId);

    void updatePrincipal(Integer shId, Long userId, Long memberId);

    /**
     * 按会员 id 生成个人/单位名片小程序码
     */
    String genUserCardInfoQrCode(Integer shId, Long memberId, Integer cardType);

    /**
     * 按已解析的主体参数生成名片小程序码（证书/任职等场景复用）
     *
     * @param cardType 1 个人名片 2 单位名片
     */
    String genMemberCardQrCode(Integer shId, Long userId, Long companyId, Integer cardType);

    String genUserCardInfoQrCodeByOffer(Integer shId, Long offerId);

    String genUserCardInfoQrCode(Integer shId, Long memberCertId);
}
