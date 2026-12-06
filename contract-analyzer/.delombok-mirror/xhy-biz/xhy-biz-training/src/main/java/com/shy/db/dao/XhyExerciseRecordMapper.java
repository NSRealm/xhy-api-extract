package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExerciseRecord;
import com.shy.db.entity.ZpExamination;
import com.shy.db.vo.ExerciseRecordVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyExerciseRecordMapper extends CustomerMapper<XhyExerciseRecord> {

    List<ExerciseRecordVo> getExerciseRecord(@Param("examination") ZpExamination examination);
}
