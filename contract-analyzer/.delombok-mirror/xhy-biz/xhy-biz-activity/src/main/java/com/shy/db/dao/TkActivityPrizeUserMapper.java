package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkActivityPrize;
import com.shy.db.entity.TkActivityPrizeUser;
import com.shy.db.vo.PrizeItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface TkActivityPrizeUserMapper extends CustomerMapper<TkActivityPrizeUser> {
    /**
     * 现场中奖名单读取本场报名姓名，兼容早期中奖记录保存的用户姓名。
     */
    List<TkActivityPrizeUser> getListWithSignUpUser(@Param("shId") Integer shId,
                                                 @Param("activityId") Integer activityId,
                                                 @Param("prizeId") Integer prizeId);

    List<Map<String, Object>> findPrizeUserNum(@Param("isMember") Boolean isMember,
                                               @Param("activityId") Integer activityId, @Param("shId") Integer shId);

    List<PrizeItemVo> findPrizeUseList(@Param("activityId") Integer activityId,
                                       @Param("prizeLevel") String prizeLevel,
                                       @Param("shId") Integer shId);

    List<TkActivityPrize> getByActUserId(@Param("activityId") Integer activityId, @Param("actUserId") Long actUserId);
}
