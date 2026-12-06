package com.shy.db.dao;

import com.shy.db.vo.ExhibitionUserVo;
import com.shy.db.vo.StatSignUpUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 展会报名用户查询 Mapper —— 原散落在 signup 域 XhySignUpUserMapper 的展会数据组装 SQL，
 * 随 G2 上提到 exhibition 域。
 */
@Mapper
public interface ExhibitionSignUpMapper {

    /**
     * 查询展会报名用户列表（JOIN 用户/单位表）
     */
    List<ExhibitionUserVo> getExhibitionUsers(@Param("suId") Long suId, @Param("keyword") String keyword,
                                              @Param("exhibitionId") Long exhibitionId);

    /**
     * 按主体统计报名人数（展会维度）
     */
    List<StatSignUpUser> countBySubjectIdsAndType(@Param("shId") Integer shId, @Param("subjectIds") List<Long> subjectIds,
                                                  @Param("type") Integer type);
}
