package com.shy.db.service;

import com.shy.common.vo.FieldStatVo;
import com.shy.db.entity.XhyUser;

import java.util.List;
import java.util.Map;

/**
 * 用户池只读查询（纯 xhy_user + 用户池表单，不加载会籍关系）。
 */
public interface UserQueryService {

    XhyUser getById(Long userId);

    /**
     * 按主键 + 租户查询用户，只用于带 sh_id 的用户表。
     */
    XhyUser getByIdAndShId(Long userId, Integer shId);

    Map<Long, XhyUser> getByIds(List<Long> userIds);

    Map<Long, XhyUser> getByIds(List<Long> userIds, Integer shId);

    List<XhyUser> getListByIds(List<Long> userIds);

    XhyUser getExistMobile(Integer shId, String mobile, Long excludeUserId);

    XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile);

    Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles);

    List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles);

    List<XhyUser> findByEmail(Integer shId, String email);

    XhyUser getOneByIdCard(Integer shId, String idCard);

    Map<String, XhyUser> getByIdCards(Integer shId, List<String> idCardList);

    List<XhyUser> listUsersByKeyword(Integer shId, String keyword);

    List<Long> getIdsByUsername(Integer shId, String keyword);

    List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword);

    List<XhyUser> searchUser(Integer shId, Integer type, String searchText, Integer limit);

    List<XhyUser> getCompanyUser(Integer shId, Long companyId, String keyword);

    List<XhyUser> getCompanyEmployeeList(Integer shId, Long companyId, Boolean authStatus);

    List<XhyUser> getByCompanyNameAndPoliticGroup(Integer shId, String companyName, String politicGroup);

    List<FieldStatVo> ageStat(Integer shId, List<Long> userIds);

    String getAssociatedCompanyName(Integer shId, Long userId);

    Long getAssociatedCompanyId(Integer shId, Long userId);

    Integer statUserData(Integer shId, String startDate, String endDate);

    Map<Long, XhyUser> getReceptionInfoByCompanyIds(Integer shId, List<Long> companyIds);
}
