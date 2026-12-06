package com.shy.db.dao;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.vo.PcCourseHomeRowVo;
import com.shy.db.vo.TrainingUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpTrainingCourseMapper extends CustomerMapper<ZpTrainingCourse> {

    int getMaxSort(@Param("shId") Integer shId, @Param("tagId") String tagId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder, @Param("tagId") String tagId);

    List<ZpTrainingCourse> getByTagId(@Param("shId") Integer shId, @Param("tagId") Integer tagId);

    List<Long> getBindingExamId(@Param("shId") Integer shId);

    void updateCourseEndTimeById(@Param("id") Long id, @Param("endTime") Date endTime, @Param("examinationId") Long examinationId);

    /**
     * 仅更新学时年度：selective 更新跳过 null，年度改回空必须走这条显式 SET。
     */
    void updateClassHourYearById(@Param("id") Long id, @Param("shId") Integer shId,
                                 @Param("classHourYear") Integer classHourYear);

    List<String> getUsedTagId(@Param("shId") Integer shId);

    @Select("select id , title, 6 as resultType, thumb_img as thumbImg, publish_time as publishTime from zp_training_course where sh_id = #{shId} and title like CONCAT('%',#{keyword},'%') and publish_status = 1 and (end_time > now() or end_time is null) and deleted = 0 limit 100")
    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    List<TrainingUserVo> getPartakeHours(@Param("shId") Integer shId,
                                         @Param("courseId") Long courseId,
                                         @Param("userIds") List<Long> userIds);

    /**
     * 被引用课程数：content_source_id = 目标课程 id 的未删除课程数。
     */
    int countByContentSourceId(@Param("shId") Integer shId, @Param("contentSourceId") Long contentSourceId);

    /**
     * 引用方课程名，删除被引用课程时用于提示。
     */
    List<String> listTitlesByContentSourceId(@Param("shId") Integer shId,
                                             @Param("contentSourceId") Long contentSourceId);

    /**
     * 建立内容引用：条件带 content_source_id = 0，并发下防止同一课程被改成环。
     */
    int referenceContent(@Param("shId") Integer shId, @Param("courseId") Long courseId,
                         @Param("sourceCourseId") Long sourceCourseId);

    /**
     * 取消内容引用（回到自有内容）。
     */
    int unreferenceContent(@Param("shId") Integer shId, @Param("courseId") Long courseId);

    List<ZpTrainingCourse> getList(
            @Param("shId") Integer shId,
            @Param("publishStatus") Integer publishStatus,
            @Param("title")String title,
            @Param("tagId") Integer tagId ,
            @Param("isAdmin")Integer isAdmin,
            @Param("adminId")Long adminId);

    List<ZpTrainingCourse> getMyCourse(@Param("userId") Long userId);

    /**
     * 官网培训主页：窗口函数直接查出各区块前 limit 条课程
     */
    List<PcCourseHomeRowVo> listPcCourseHomeRows(@Param("shId") Integer shId,
                                                 @Param("trainingType") Integer trainingType,
                                                 @Param("limit") Integer limit);
}