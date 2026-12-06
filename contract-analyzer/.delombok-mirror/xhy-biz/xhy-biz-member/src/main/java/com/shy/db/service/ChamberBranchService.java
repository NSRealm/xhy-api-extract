package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.dto.OfferApplyBranchConfigDto;
import com.shy.db.dto.OfferApplyBranchItemDto;
import com.shy.db.dto.UpdateOfferApplyBranchConfigDto;
import com.shy.db.entity.TkChamberBranch;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface ChamberBranchService {

    Map<String, Object> getList(Integer shId, Integer branchType, Integer tagId, String branchName);

    Map<String, Object> getBranchList(Integer shId, List<Integer> branchType, Integer tagId, String branchName);

    Map<String, Object> getListWithOutSettledChamber(Integer shId, Integer branchType, Integer tagId, String branchName, Integer page, Integer size);

    void update(TkChamberBranch guide);

    /**
     * 管理端按登录租户更新分支机构，避免按 id 跨租户修改。
     */
    void update(TkChamberBranch guide, Integer shId);

    void insert(TkChamberBranch guide);

    /**
     * 管理端按登录租户新增分支机构。
     */
    void insert(TkChamberBranch guide, Integer shId);

    int delete(Integer id);

    /**
     * 管理端按登录租户删除分支机构。
     */
    int delete(Integer id, Integer shId);

    /**
     * 批量查询分支机构数量 Map<shId, 分支机构数量>
     * @param shIds
     * @return
     */
    Map<Integer, Integer> batchSelectCount(List<Integer> shIds);

    TkChamberBranch findByBranchIdAndShId(int shId, Integer branchId);

    List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName);

    /**
     * 对外展示用：仅返回 upline 为 null 或 1 的分支机构
     */
    List<TkChamberBranch> getChamberBranchesOnline(Integer shId, Integer branchType, String branchName);

    Map<String, Object> getListWithOutSettledChamberOnline(Integer shId, Integer branchType, Integer tagId, String branchName, Integer page, Integer size);

    void setUpline(Integer id, Integer upline);

    /**
     * 管理端按登录租户设置分支机构上下线。
     */
    void setUpline(Integer id, Integer upline, Integer shId);

    TkChamberBranch getBranchByName(Integer shId, String branchName);

    void move(Integer id, Integer sortOrder);

    /**
     * 管理端按登录租户移动分支机构排序。
     */
    void move(Integer id, Integer sortOrder, Integer shId);

    void batchUpdate(List<TkChamberBranch> branches);

    TkChamberBranch getById(Integer branchId);

    String getServiceRegionCodeIfServiceCentre(Integer branchId);

    TkChamberBranch detail(Integer id, Boolean needTag);

    /**
     * 管理端按登录租户读取分支机构详情。
     */
    TkChamberBranch detail(Integer id, Boolean needTag, Integer shId);

    Map<Integer, String> getByIds(List<Integer> branchIds);

    List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode);
    /**
     * 获取分会列表，不含入驻商会
     */
    List<TkChamberBranch> getChamberBranchesWithoutSettle(Integer shId);

    Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName);

    List<TkChamberBranch> getListByTagId(Integer shId, Integer tagId);
    /**
     * 获取入驻商会列表
     */
    Map<String, Object> getSettleList(Integer shId, String branchName, Integer page, Integer size);

    boolean getIsCommittee(Integer branchId);

    /**
     * 生成专委会主页码。只给专委会出码，扫码打开该机构的小程序主页。
     *
     * @param shId        协会 id
     * @param branchId    专委会 id
     * @param adminBranch 当前管理员的所属机构，0 或空表示总会；分会身份只能生成本机构的码
     * @return 小程序码地址
     */
    String getCommitteeHomeCode(Integer shId, Integer branchId, Integer adminBranch);

    Integer getBranchType(Integer branchId);

    Map<String, Integer> getBranchNameMap(Integer shId);

    List<TkChamberBranch> getBranchWithMemberExist(Integer shId, Boolean isOffer);

    List<TkChamberBranch> getOfferApplyBranchList(Integer shId, Integer memberType);

    List<TkChamberBranch> getMemberApplyBranchList(Integer shId, Integer memberType);

    boolean isOfferApplyBranchAllowed(Integer shId, Integer branchId, Integer memberType);

    boolean isMemberApplyBranchAllowed(Integer shId, Integer branchId, Integer memberType);

    OfferApplyBranchConfigDto getOfferApplyBranchConfig(Integer shId, String mode);

    void updateOfferApplyBranchConfig(UpdateOfferApplyBranchConfigDto dto);

    /**
     * 更新分支换届状态。0正常 1换届中
     */
    void updateChangeoverStatus(Integer shId, Integer branchId, int changeoverStatus);

    /**
     * 更新分支当前届 id（关联 xhy_org_session.id）
     */
    void updateCurrentSessionId(Integer shId, Integer branchId, Long sessionId);
}
