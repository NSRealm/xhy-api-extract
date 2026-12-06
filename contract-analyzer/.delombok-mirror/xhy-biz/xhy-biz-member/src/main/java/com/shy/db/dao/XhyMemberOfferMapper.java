package com.shy.db.dao;

import com.shy.common.vo.OfferListItem;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.vo.ZpPhoneList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyMemberOfferMapper extends CustomerMapper<XhyMemberOffer> {

    List<OfferListItem> getMemberOffersByCondition(@Param("bo") OfferSearchBo searchBo,
                                                   @Param("currentAdmin") Long currentAdmin,
                                                   @Param("sortByName") boolean sortByName);

    void updateSortByAdd(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("sortOrder") Integer sortOrder, @Param("offset") int offset);

    List<ZpPhoneList> getPhoneList(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("username") String username, @Param("jobId") Integer jobId);

    List<Integer> getBranchIdsByShId(@Param("shId") Integer shId);

    List<Integer> getOfferDirectoryBranchIds(@Param("shId") Integer shId);

    /**
     * 批量查这些编号里已被占用的（批量生成编号时做一次占用校验）
     */
    List<String> selectExistingMemberNos(@Param("shId") Integer shId, @Param("memberNos") List<String> memberNos);

    /**
     * 同步任职编号到任职表列；编号为空时置为 NULL（行内清空编号的场景）。
     * 不能用 selective 更新：selective 会忽略 null，清空时列不会被清掉。
     */
    int updateMemberNo(@Param("shId") Integer shId, @Param("offerId") Long offerId,
                       @Param("memberNo") String memberNo);
}
