package com.shy.db.dao;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpSupplyDemand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpSupplyDemandMapper extends CustomerMapper<ZpSupplyDemand> {

    int selectCountForHome(@Param("shId") Integer shId);

    void addCountByType(@Param("id") Long id, @Param("type") Integer type);

    List<ZpSupplyDemand> getSupplyOrDemandList(@Param("branchId") Integer branchId, @Param("type") Integer type, @Param("keyword") String keyword);

    List<ZpSupplyDemand> getAllSupplyOrDemandList(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                                  @Param("tagName") String tagName, @Param("type") Integer type,
                                                  @Param("merge") Boolean merge);

    @Select("SELECT count(*) todayNum FROM `zp_supply_demand` WHERE sh_id = #{shId} AND user_id = #{useId} AND SUBSTRING(now(), 1, 10) = SUBSTRING(create_time, 1, 10) AND type = #{type}")
    Byte getReleaseNumber(Integer shId, Long useId, Byte type);

    @Select("select id , title, 5 as resultType, thumb_img as thumbImg, publish_time as publishTime from zp_supply_demand where sh_id = #{shId} and title like CONCAT('%',#{keyword},'%') and online = 1 and deleted = 0 limit 100")
    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    void clearExpireTime(@Param(("id")) Long id);

    List<ZpSupplyDemand> getListByTagId(@Param("shId") Integer shId, @Param("tagId") Integer tagId);
}