package com.shy.db.service;

import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpMemberIndustry;
import com.shy.db.vo.IndustryStatVo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
public interface UserIndustryService {

    void updateOrInsertUserIndustry(Integer shId, List<Integer> industryIds, Long companyId);

    List<XhyClassification> getListByShIdWithMember(Integer shId, Boolean used);

    List<Long> getCompanyIdsByIndustryId(Integer industryId);

    void batchInsert(List<ZpMemberIndustry> addAll);

    /**
     * 按单位 id 查询会员行业关系（companyId -> 行业 id 列表），供导入等按文件涉及单位批量取数
     */
    Map<Long, List<Integer>> getMiByCompanyIds(Integer shId, List<Long> companyIds);

    List<ZpMemberIndustry> getMapByShIdAndCompany(Integer shId, Long companyId);

    List<Integer> getByCompanyId(Long memberId);

    Map<String, Object> companyInfoList(Integer shId, String companyName, String tagName, Integer page, Integer size);

    List<String> getTagsByIndustryIds(Integer shId, List<Integer> ids);

    List<String> getTagNamesByMemberId(Integer shId, Long companyId);

    Map<Long, List<ZpMemberIndustry>> getByCompanyIds(List<Long> memberIds);

    void recoverByMemberId(Integer shId, Long companyId);

    /**
     * 会员按行业统计
     *
     * @param shId shId
     */
    List<IndustryStatVo> statIndustry(Integer shId);

    Map<String, Integer> getIndustryIdsByTags(Integer shId, String answer);

    void deleteCompanyIndustry(Integer shId, List<Long> needRemoveIndustryCompanyIds);

    List<Long> getCompanyIdsByIndustryIds(Integer shId, List<Integer> industryIds);
}
