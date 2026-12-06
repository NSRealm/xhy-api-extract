package com.shy.db.dao;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpOnlineClassroom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpOnlineClassroomMapper extends CustomerMapper<ZpOnlineClassroom> {

    /** 统计课程已上线课时的总学时（按协会收窄，课程 id 全局唯一也不能省 sh_id） */
    Float getTotalHoursByCourseId(@Param("shId") Integer shId, @Param("courseId") Long courseId);

    /**
     * 获取该课程的某个课程类型的最大sortOrder
     *
     * @param shId       商会id
     * @param courseId   课程id
     * @param type       内容类型
     * @param categorySn
     */
    Integer getMaxSortOrder(@Param("shId") Integer shId,
                            @Param("courseId") Long courseId,
                            @Param("type") Integer type,
                            @Param("categorySn") Integer categorySn);

    Float getPartakeHours(@Param("shId") Integer shId,
                          @Param("userId") Long userId,
                          @Param("courseId") Long courseId);
}
