package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.json.JSONUtil;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.DateUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.DataBackUpNumRespVo;
import com.shy.db.entity.XhyExportTask;
import com.shy.db.service.DataBackupService;
import com.shy.db.service.ExportTaskService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * 数据备份编排器：导出任务创建 + 按域分发备份导出/数据量统计 + zip 打包管道。
 * 由 xhy-api 装配层迁入 kernel——原实现直接注入 12 个业务域 Service，改为 SPI 契约后
 * kernel 仅依赖 spi/common（COS/导出任务均为 kernel 侧能力），依赖方向「业务域 → kernel/spi」不破。
 *
 * @author ：ZhaoYuhao
 * @date   ：2025/4/2 16:57
 */
@Service
public class DataBackupServiceImpl implements DataBackupService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataBackupServiceImpl.class);
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private ExportTaskService exportTaskService;
    /**
     * Spring 自动收集 classpath 上全部备份贡献者（各业务域实现）
     */
    @Autowired
    private List<DataBackupContributorSpi> contributors;

    /**
     * 创建备份任务。限额校验须读到该账号刚提交的任务，因此走写库。
     */
    @Override
    @DataSource(DataSourceType.WRITE)
    public void addTask(DataBackUpDto backUpDto, HttpServletRequest request) {
        String dateStr = DateUtil.format(backUpDto.getStartTime(), "yyyyMMdd") + "-" + DateUtil.format(backUpDto.getEndTime(), "yyyyMMdd");
        //创建任务
        exportTaskService.addTask(backUpDto.getShId(), JsonUtils.objectToJson(backUpDto), "全量数据备份_" + dateStr, TaskTypeEnum.ALL_DATA_BACKUP, request);
    }

    /**
     * 全量数据备份
     *
     * @param backUpDto 数据备份请求vo
     * @param taskId    任务Id
     * @param adminId
     * @return 备份数据url
     */
    @Override
    public String exportBackUp(DataBackUpDto backUpDto, Long taskId, Long adminId) {
        AssertUtils.error(backUpDto == null || taskId == null, "数据全量备份参数异常！");
        log.info("【全量数据备份】全量数据备份任务开始, taskId:{}, backUpDto:{}", taskId, JSONUtil.toJsonStr(backUpDto));
        //对象存储临时路径
        String baseKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + backUpDto.getShId();
        String tempKey = baseKey + "/zipTemp/" + taskId + "/save/";
        TimeInterval timer = DateUtil.timer();
        // 1.将所有待备份数据保存到对象存储临时目录中——按域分发，各贡献者自判开关、写入各自子目录
        contributors.forEach(c -> c.export(backUpDto, taskId, tempKey, adminId));
        // 2.将临时目录中的数据打包成一整个压缩包
        log.info("【全量数据备份】开始打包压缩包, taskId:{}", taskId);
        String saveKey = baseKey + "/zip/allDataBackup/" + taskId + "/全量数据备份_" + DateUtil.format(backUpDto.getStartTime(), "yyyyMMdd") + "-" + DateUtil.format(backUpDto.getEndTime(), "yyyyMMdd") + ".zip";
        // 压缩回调会读取结果地址并写终态，须在提交 COS 任务前保存地址和打包中状态。
        XhyExportTask task = new XhyExportTask();
        task.setId(taskId);
        task.setResult(cosClientUtils.genKey(saveKey, 1));
        task.setTaskStatus(ExportTaskStatusEnum.DEALING.getStatus());
        exportTaskService.updateTask(task);
        String url = cosClientUtils.fileCompress(saveKey, tempKey, taskId);
        log.info("【全量数据备份】已提交压缩任务,url:{}, taskId:{}, 耗时:{}ms", url, taskId, timer.intervalRestart());
        return url;
    }

    /**
     * 获取待导出的数据量（按域分发统计）
     * @param reqVo
     * @return
     */
    @Override
    public DataBackUpNumRespVo countBackUpDataNum(DataBackUpDto reqVo) {
        DataBackUpNumRespVo respVo = new DataBackUpNumRespVo();
        contributors.forEach(c -> c.count(reqVo, respVo));
        return respVo;
    }
}
