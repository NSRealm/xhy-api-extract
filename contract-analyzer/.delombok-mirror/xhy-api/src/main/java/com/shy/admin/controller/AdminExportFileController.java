package com.shy.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.XhyExportTask;
import com.shy.db.service.ExportTaskService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("admin/exportFile")
public class AdminExportFileController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminExportFileController.class);
    @Resource
    private ExportTaskService exportTaskService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @RequestMapping("callback")
    public void callback(@RequestBody String body) {
        log.info("=============cos 回调：{}", body);
        if (CommonUtil.isBlank(body)) {
            return;
        }
        JSONObject callbackObj = JSONObject.parseObject(body);
        if (!"TaskFinish".equals(callbackObj.getString("EventName"))) {
            return;
        }
        JSONArray jobsDetail = callbackObj.getJSONArray("JobsDetail");
        if (jobsDetail == null) {
            return;
        }
        for (int i = 0; i < jobsDetail.size(); i++) {
            JSONObject item = jobsDetail.getJSONObject(i);
            // 一个回调里可能带多条打包结果，单条处理失败只影响这一条：
            // 不加 try/catch 时某条更新异常（如字段超长）会让同一回调里后面的任务全部漏写终态
            try {
                handleFinishItem(item);
            } catch (Exception e) {
                log.error("======cos压缩回调处理失败，跳过该条：{}", item, e);
            }
        }
    }

    /**
     * 处理一条打包结果。找不到任务或字段非法只跳过这一条——不能 return 整个回调，
     * 否则同批后面的任务会一直停在「处理中」。
     */
    private void handleFinishItem(JSONObject item) {
        JSONObject operation = item.getJSONObject("Operation");
        String taskId = operation == null ? null : operation.getString("UserData");
        if (CommonUtil.isBlank(taskId) || !StringUtils.isNumeric(taskId)) {
            log.error("======cos压缩回调缺少合法任务ID，已跳过：{}", item.toJSONString());
            return;
        }
        XhyExportTask task = exportTaskService.getById(Long.parseLong(taskId));
        if (task == null) {
            log.error("======cos压缩回调未找到任务记录：{}", taskId);
            return;
        }
        boolean isSuccess = "Success".equals(item.getString("Code"));
        //代码没用删除权限，改为手动删除
//        if (isSuccess) {
//            //删除打包文件
//            String prefix = item.getJSONObject("Operation").getJSONObject("FileCompressConfig").getString("Prefix");
//            if (CommonUtil.isNotBlank(prefix)) {
//                cosClientUtils.deleteDir(prefix);
//            }
//        }
        task.setTaskStatus(isSuccess ? ExportTaskStatusEnum.SUCCESS.getStatus() : ExportTaskStatusEnum.FAIL.getStatus());
        if (!isSuccess) {
            // 失败必须带原因，否则导出任务列表只有一个「处理失败」，运维无法定位
            String failReason = StringUtils.defaultIfBlank(item.getString("Message"), item.getString("Code"));
            task.setErrorMsg(truncateErrorMsg("文件打包失败：" + failReason));
        }
        if (isSuccess) {
            long remoteFileSize = 0;
            try {
                remoteFileSize = cosClientUtils.getCosObjectContentLength(task.getResult());
            } catch (Exception ignored) {
            }
            // 非本桶资源或查询失败时返回 -1，不能当作附件大小写入
            if (remoteFileSize > 0) {
                task.setAttachmentSize(remoteFileSize);
            }
        }
        task.setUpdateTime(new Date());
        exportTaskService.updateTask(task);
    }

    /**
     * error_msg 实际是 varchar(255)，截到 200 给前缀留余量，避免超长导致整条任务更新失败
     */
    private String truncateErrorMsg(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 200 ? message.substring(0, 200) + "…" : message;
    }
}
