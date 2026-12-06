package com.info.service;

import com.shy.common.export.TaskTypeEnum;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

@Service
public interface ExportTaskService {

    void addTask(Integer shId, String reqParams, String exportTitle, TaskTypeEnum taskTypeEnum, HttpServletRequest request);

}
