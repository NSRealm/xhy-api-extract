package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExamPaper;
import com.shy.db.vo.ExamPaperListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpExamPaperMapper extends CustomerMapper<ZpExamPaper> {

    /**
     * 试卷列表（含固定题目数量），配合 PageHelper 使用。
     *
     * @param shId        商会id
     * @param composeType 组卷方式过滤，null 表示不过滤
     */
    List<ExamPaperListVo> getList(@Param("shId") Integer shId, @Param("composeType") Integer composeType);
}
