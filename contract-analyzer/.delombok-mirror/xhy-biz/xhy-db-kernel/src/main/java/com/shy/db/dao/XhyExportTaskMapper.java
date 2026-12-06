package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExportTask;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyExportTaskMapper extends CustomerMapper<XhyExportTask> {

    void updateUploadSize(@Param("taskId") Long taskId, @Param("fileSize") Long fileSize);

    /**
     * 查询待办任务并加锁
     */
    List<XhyExportTask> findToDoForUpdate(@Param("types") List<String> types, @Param("limit") Integer limit);
}
