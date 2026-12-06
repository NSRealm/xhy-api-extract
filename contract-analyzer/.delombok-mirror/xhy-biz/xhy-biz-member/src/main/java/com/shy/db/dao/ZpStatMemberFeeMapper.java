package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpStatMemberFee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ZpStatMemberFeeMapper extends CustomerMapper<ZpStatMemberFee> {

    List<Map<String, Object>> statCompanyMemberFee(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("statYears") List<String> statYears, @Param("memberFeeChosen") Boolean memberFeeChosen);

    List<Map<String, Object>> statUserMemberFee(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("statYears") List<String> statYears, @Param("memberFeeChosen") Boolean memberFeeChosen);

    /**
     * 任职缴费统计：一条在任任职一行，按「缴费起始时间所在年 + 覆盖年数」把会籍缴费逐年摊开。
     *
     * @param shId      协会 id
     * @param branchId  机构 id（0 = 总会）
     * @param keyword   姓名/手机号/单位名称模糊匹配，可空
     * @param statYears 本届年份列（如 2024..2028），每个元素对应一个年份列
     */
    List<Map<String, Object>> statOfferFeeByYears(@Param("shId") Integer shId, @Param("branchId") Integer branchId,
                                                  @Param("keyword") String keyword,
                                                  @Param("statYears") List<String> statYears);
}
