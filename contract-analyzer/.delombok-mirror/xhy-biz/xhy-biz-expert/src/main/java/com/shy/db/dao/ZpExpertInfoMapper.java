package com.shy.db.dao;

import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpExpertInfoMapper extends CustomerMapper<ZpExpertInfo> {

    List<ExpertSimpleInfo> getList(@Param("shId") Integer shId,
                                   @Param("keyword") String keyword,
                                   @Param("tagId") Integer tagId,
                                   @Param("tagIds") List<Integer> tagIds,
                                   @Param("isShow") Integer isShow,
                                   @Param("expertIds") List<Long> expertIds,
                                   @Param("userIds") List<Long> userIds,
                                   @Param("excludeUserIds") List<Long> excludeUserIds,
                                   @Param("adminRegion") String adminRegion,
                                   @Param("status") Integer status);

    Integer getMaxSort(@Param("shId") Integer shId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    void updateSortByAdd(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    /**
     * 根据商会id 和关键字查询专家
     *
     * @param shId    商会id
     * @param keyword 关键字 项目 手机号 所学专业
     */
    List<ExpertSimpleInfo> getExpertsByShId(@Param("shId") Integer shId, @Param("keyword") String keyword);

    List<ExpertReviewVo> getExpertReviewsByIds(@Param("shId") Integer shId, @Param("expertIds") List<Long> expertIds);

    List<ExpertReviewVo> getSimpleExpertReviewsByIds(@Param("shId") Integer shId, @Param("expertIds") List<Long> expertIds);

    List<BatchCreateCertBo> getNoMcExpert(@Param("shId") Integer shId);

    /**
     * 字段统计：先只收目标专家的业务主键(subjectType 决定取专家 id 或专家对应用户 id)，避免直接驱动 xhy_form_answer 大表。
     * 收集后交给 form 域通用 FormService.fieldStat(FieldStatDto) 统一计数。
     */
    List<Long> collectExpertStatRecordIds(@Param("shId") Integer shId, @Param("subjectType") int subjectType);
}
