package com.shy.db.dao;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyUser;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.UserManageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface XhyUserMapper extends CustomerMapper<XhyUser> {


    List<XhyUser> getGuestListForNotice(@Param("shId") Integer shId, @Param("registered") Boolean registered,
                                        @Param("userIds") List<Long> userIds, @Param("expertTagId") Integer expertTagId,
                                        @Param("keyword") String keyword,
                                        @Param("field") String field, @Param("userType") Integer userType, @Param("tagIds") List<Integer> tagIds);

    XhyPrincipal getById(@Param("userId") long userId);

    Set<String> getPersonalMobiles(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    /**
     * 根据条件查询用户信息
     * @param userSearchBo 查询条件
     * @param identityType 1:person 2:company 3:expert 0:user -1:default
     * @return
     */
    List<UserManageVo> getPersonList(@Param("userSearchBo") UserSearchBo userSearchBo, @Param("identityType") Integer identityType);

    List<UserManageVo> getCompanyListForUserManage(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("companyId") Long companyId, @Param("fieldValue") String fieldValue);

    /**
     * 根据查询字段和关键字查询单位下的单位员工
     *
     * @param companyIds    单位id
     * @param field         字段名
     * @param keyword       关键字
     * @param searchCompany 查询字段是否是单位名称
     */
    List<XhyUser> getCompanyEmployees(@Param("shId") Integer shId, @Param("companyIds") List<Long> companyIds,
                                      @Param("field") String field,
                                      @Param("keyword") String keyword,
                                      @Param("searchCompany") Boolean searchCompany,
                                      @Param("loginUserIds") List<Long> loginUserIds,
                                      @Param("registered") Boolean registered,
                                      @Param("registerUserIds") List<Long> registerUserIds);

    Integer statUserData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<Map<String, Object>> statUserDataList(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<ReceiptSendUserVO> getSendUserInfos(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds);

    void clearBirthDay(@Param("id") Long userId);

    /**
     * 首页生日提醒数量：本周生日且（会员或在任任职），排除本年已处理用户。
     */
    Integer countBirthdayReminderUsers(@Param("shId") Integer shId,
                                       @Param("start") String start,
                                       @Param("end") String end,
                                       @Param("lunarStart") String lunarStart,
                                       @Param("lunarEnd") String lunarEnd,
                                       @Param("yearStart") Date yearStart,
                                       @Param("yearEnd") Date yearEnd);

    List<XhyUser> getBirthdayByShIdAndDate(@Param("shId") Integer shId, @Param("start") String start,
                                              @Param("end") String end, @Param("lunarStart") String lunarStart, @Param("lunarEnd") String lunarEnd);

    void updateId(@Param("id") Long id, @Param("newId") Long newId);

    List<ReceiptSendUserVO> getOfferListForNotice(@Param("shId") Integer shId, @Param("jobIds") List<Integer> jobIds, @Param("branchId") Integer branchId, @Param("keyword") String keyword, @Param("field") String field);

    List<XhyUser> getExistMobileMapWithMember(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("mobiles") List<String> mobiles);

    /**
     * 统计各单位下未认证员工数量
     * @param shId 商会id
     * @param companyIds 单位id列表
     * @return [{companyId=1, cnt=3}, ...]
     */
    List<Map<String, Object>> countUncertifiedUsersByCompanyIds(@Param("shId") Integer shId, @Param("companyIds") List<Long> companyIds);
}
