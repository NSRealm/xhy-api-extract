package com.shy.db.service;

import com.shy.common.bo.GuideBo;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkMemberGuide;
import com.shy.db.entity.ZpRole;
import com.shy.db.vo.WxMemberGuide;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
public interface MemberGuideService {

    List<WxMemberGuide> getMemberGuides(Integer shId, Integer type, Integer branchId, Integer page, Integer limit, Integer online, String username);

    TkMemberGuide getDetail(Integer shId, Integer id);

    TkMemberGuide getByMemberId(Long memberId, Integer shId, Integer publishStatus);

    void delete(Integer id);

    /**
     * 管理端删除会员风采时按登录租户校验归属
     */
    void delete(Integer id, Integer shId);

    Long insert(TkMemberGuide mem);

    void update(TkMemberGuide mem);

    /**
     * 管理端修改会员风采时按登录租户校验归属
     */
    void update(TkMemberGuide mem, Integer shId);

    List<GuideBo> selectListByJobId(Integer shId, Integer jobId);

    void updateSort(Integer id, Integer sortOrder, Integer branchId);

    /**
     * 管理端调整会员风采排序时按登录租户校验归属
     */
    void updateSort(Integer id, Integer sortOrder, Integer branchId, Integer shId);

    List<Integer> getMemberTabs(Integer shId);

    void recoverByMemberId(Integer shId, Long memberId);

    int online(Integer id, Integer online);

    /**
     * 管理端上下线会员风采时按登录租户校验归属
     */
    int online(Integer id, Integer online, Integer shId);

    void batchCreateMemberGuide(Integer shId, Integer branchId, Integer jobId);

    void sortOrderSorts(Integer shId);

    Map<String,Object> getMemberGuidesByJobId(Integer shId, Integer jobId, Integer branchId, Integer page, Integer size, Integer memberType);

    void batchPublish(Integer shId, List<Integer> ids, Boolean publishStatus);

    void deleteByIds(Integer shId, List<Integer> ids);

    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    /**
     * 获取有会员风采的职级
     *
     * @param shId
     * @param branchId
     * @return
     */
    List<ZpRole> getDataRoles(Integer shId, Integer branchId);

    Map<String, Object> getMemberGuidesByRoleCode(Integer shId, Integer roleCode, Integer branchId, Integer page, Integer limit, String keyword, Integer jobId, Boolean pcWeb);

    List<TKJob> getDataJobs(Integer shId, Integer branchId);
}
