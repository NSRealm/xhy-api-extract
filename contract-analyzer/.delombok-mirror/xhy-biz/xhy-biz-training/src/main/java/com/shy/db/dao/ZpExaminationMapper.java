package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExamination;
import com.shy.db.vo.RaceExaminationVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpExaminationMapper extends CustomerMapper<ZpExamination> {

    /**
     * 统计考试配置与历史答卷的有效试卷引用，防止删除仍需用于作答或判分的试卷。
     */
    int countPaperReferences(@Param("paperId") Long paperId, @Param("shId") Integer shId);

    /**
     * 查询某个知识竞赛的轮次考试
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     */
    List<RaceExaminationVo> getRaceExaminationList(@Param("shId") Integer shId,
                                                   @Param("raceId") Long raceId);


    /**
     * 查询考试列表
     *
     * @param shId
     * @param title
     * @param type
     * @return
     */
    void clearCategoryId(@Param("shId") Integer shId, @Param("categoryId") Integer categoryId);

    List<ZpExamination> selectExaminationList(@Param("shId") Integer shId,
                                              @Param("title") String title,
                                              @Param("publishStatus") Boolean publishStatus,
                                              @Param("isWxApp") Boolean isWxApp,
                                              @Param("type") Integer type,
                                              @Param("categoryId") Long categoryId);

    List<Long> selectWxCategoryIdsWithData(@Param("shId") Integer shId,
                                           @Param("publishStatus") Boolean publishStatus,
                                           @Param("isWxApp") Boolean isWxApp,
                                           @Param("type") Integer type);

}
