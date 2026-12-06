package com.shy.db.service;

import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyUser;
import com.shy.common.entity.RegionInfo;
import com.shy.db.vo.ZpCompanyForMemberCard;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/16
 */
public interface WxUserInfoService {

    ZpCompanyForMemberCard getUserInfoForMemberCard(Long userId, Integer shId, Long memberId);

    int updateMemberCard(UserFormDto user, CompanyFormDto company, MemberFormDto memberFormDto, Integer shId);

    List<RegionInfo> getRegionList(Integer shId, Integer branchId, boolean console);

    List<RegionInfo> getNativeList(Integer shId, Integer branchId, boolean console);

    Map<String, Map<Integer, String>> getAllRegion();

    List<RegionInfo> getSubRegionList(Integer shId, Integer branchId, Integer regionCode);

    List<RegionInfo> companyRegions(Integer shId, Boolean needPerson);

    /**
     * 获取单位会员的单位名片信息
     *
     * @param shId
     * @param memberId
     * @return
     */
    Map<String, Object> getCompanyCardInfo(Integer shId, Long memberId);

    /**
     * 根据userId获取单位会员的单位名片信息
     *
     * @param shId
     * @param userId
     * @return
     */
    Map<String, Object> getCompanyCardByUser(Integer shId, Long userId);


    Map<String, Object> getCompanyCardByCompanyId(Integer shId, Long companyId);

    List<RegionInfo> getProvinceList(Integer shId, Integer branchId);
}
