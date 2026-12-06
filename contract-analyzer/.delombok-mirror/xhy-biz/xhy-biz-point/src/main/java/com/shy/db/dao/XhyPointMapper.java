package com.shy.db.dao;

import cn.hutool.core.date.DateTime;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.UserPointExportDto;
import com.shy.db.entity.XhyPoint;
import com.shy.db.vo.MemberPointVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhyPointMapper extends CustomerMapper<XhyPoint> {
    Float getPointSum(@Param("shId") Integer shId, @Param("uId") Long uId, @Param("year") Integer year,
                      @Param("pointType") Integer pointType, @Param("ruleId") Integer ruleId);

    Float getValidPointSum(@Param("shId") Integer shId, @Param("uId") Long uId, @Param("year") Integer year,
                           @Param("pointType") Integer pointType);

    List<MemberPointVo> getMemberPointListByShId(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                                 @Param("year") Integer year, @Param("pointType") Integer pointType,
                                                 @Param("searchType") Integer searchType, @Param("branchId") Integer branchId);

    /**
     * 对外积分榜单（会员积分维度）：从积分表出发，只返回有积分的会员，按积分降序取名次。
     * 与后台台账口径不同：0 分会员不占名次、也不出现在榜上。
     *
     * @param shId       租户 id
     * @param keyword    名称/单位名关键字
     * @param year       统计年度，为空则不按年度过滤
     * @param pointType  积分类型（会员积分）
     * @param searchType 关键字命中范围：0 名称或单位名、2 仅单位名、其它仅姓名
     * @return 榜单行，sort 为并列名次（DENSE_RANK）
     */
    List<MemberPointVo> getMemberPointRankListByShId(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                                     @Param("year") Integer year, @Param("pointType") Integer pointType,
                                                     @Param("searchType") Integer searchType);

    List<XhyPoint> getPointListByUId(@Param("shId") Integer shId, @Param("uId") Long uId,
                                     @Param("pointType") Integer pointType, @Param("keyword") String keyword,
                                     @Param("startTime") String startTime, @Param("endTime") String endTime,
                                     @Param("autoType") Integer autoType, @Param("onlyValid") Boolean onlyValid);

    float getScoreSumByRuleIdAndTime(@Param("shId") Integer shId, @Param("memberId") Long memberId, @Param("ruleId") Integer ruleId,
                                     @Param("startTime") DateTime startTime, @Param("endTime") DateTime endTime, @Param("id") Long id);

    MemberPointVo getPointRankByMemberId(@Param("shId") Integer shId, @Param("memberId") Long memberId,
                                         @Param("year") Integer year, @Param("pointType") Integer pointType);

    Float sumPointByUniqueKey(@Param("shId") Integer shId, @Param("uId") Long uId, @Param("uniqueKey") Long uniqueKey, @Param("pointType") Integer pointType, @Param("ruleId") Integer ruleId);

    Float sumPointByContent(@Param("shId") Integer shId, @Param("uId") Long uId, @Param("content") String content, @Param("pointType") Integer pointType, @Param("ruleId") Integer ruleId);

    List<MemberPointVo> getUserPointListByShId(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("year") Integer year, @Param("pointType") Integer pointType, @Param("searchType") Integer searchType);

    /**
     * 控制台积分列表：以用户为基准，把无积分记录的用户/专家也查出来，便于手动加分（禅道 #4026）。
     *
     * @param expertStatus 专家状态 0-正常 1-离库，null 表示全部；仅 pointType=3（专家积分）时生效
     */
    List<MemberPointVo> getUserPointListIncludeZeroByShId(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                                          @Param("year") Integer year, @Param("pointType") Integer pointType,
                                                          @Param("searchType") Integer searchType,
                                                          @Param("expertStatus") Integer expertStatus);

    MemberPointVo getPointRankByUserId(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("year") Integer year, @Param("pointType") Integer pointType);

    List<UserPointExportDto> getPointExportListByShId(@Param("shId") Integer shId, @Param("year") Integer year,
                                                       @Param("pointType") Integer pointType);

    /**
     * 批量更新积分有效期（expireTime 为 null 时写库清空为永久有效）
     */
    int updateExpireTime(@Param("shId") Integer shId, @Param("ids") List<Long> ids,
                         @Param("expireTime") Date expireTime, @Param("updateTime") Date updateTime);
}
