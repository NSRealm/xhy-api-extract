package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.ExpertTagInfo;
import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.vo.ExpertGuideInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpExpertGuideMapper extends CustomerMapper<ZpExpertGuide> {

    int getGuideMaxSort(@Param("shId") Integer shId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    void updateSortByAdd(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    List<ExpertTagInfo> getExpertTagNameByExpertIds(List<Long> expertIds, @Param("isShow") Integer isShow);

    /**
     * 根据条件查询专家风采列表
     * @param shId 商会ID
     * @param userIds 用户ID列表
     * @param includeExpertIds 包含的专家ID列表
     * @param publishStatus 发布状态
     * @param excludeExpertIds 排除的专家ID列表
     * @return 专家风采列表
     */
    List<ZpExpertGuide> getGuideList(@Param("shId") Integer shId,
                                     @Param("userIds") List<Long> userIds,
                                     @Param("includeExpertIds") List<Long> includeExpertIds,
                                     @Param("publishStatus") Boolean publishStatus,
                                     @Param("excludeExpertIds") List<Long> excludeExpertIds);

}
