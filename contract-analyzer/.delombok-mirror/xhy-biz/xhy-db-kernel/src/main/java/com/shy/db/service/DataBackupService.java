package com.shy.db.service;

import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;

/**
 * 数据备份：按域分发备份导出与数据量统计（经 {@code DataBackupContributorSpi} 契约，kernel 不依赖业务域）。
 */
public interface DataBackupService {

    /**
     * 根据请求创建任务
     */
    void addTask(@RequestBody DataBackUpDto reqVo, HttpServletRequest request);

    /**
     * 全量数据备份
     *
     * @param backUpDto 数据备份请求vo
     * @param taskId    任务Id
     * @param adminId
     * @return 备份数据url
     */
    String exportBackUp(DataBackUpDto backUpDto, Long taskId, Long adminId);

    /**
     * 获取待导出的数据量
     * @param reqVo
     * @return
     */
    DataBackUpNumRespVo countBackUpDataNum(DataBackUpDto reqVo);

}
