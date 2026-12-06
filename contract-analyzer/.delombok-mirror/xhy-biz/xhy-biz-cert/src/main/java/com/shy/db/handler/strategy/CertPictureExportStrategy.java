package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.CertService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class CertPictureExportStrategy implements ExportTaskStrategy {

    @Resource
    private CertService certService;

    @Override
    public String execute(ExportTaskBo task) throws Exception {
        CertSearchBo certSearchBo = JsonUtils.jsonToPojo(task.getReqParams(), CertSearchBo.class);
        AssertUtils.error(certSearchBo == null, "参数错误");
        return certService.exportCertImage(certSearchBo, task.getId());
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.CERT_PICTURE_EXPORT.getType();
    }

}
