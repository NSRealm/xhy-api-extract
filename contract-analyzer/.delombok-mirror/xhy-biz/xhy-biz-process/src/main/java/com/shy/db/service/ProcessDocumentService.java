package com.shy.db.service;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.bo.FormPageBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.entity.XhyProcessLog;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 返回实际执行日志和申报上传件字段，不加载无关审核答案。 */
@Service
public class ProcessDocumentService {
    @Resource
    private XhyProcessLogMapper logMapper;
    @Resource
    private FormFileAnswerService fileAnswerService;

    public List<ProcessLogBo> getDocumentLogs(Integer shId, Long processId) {
        List<XhyProcessLog> logs = logMapper.findByProcessIds(shId, Collections.singletonList(processId), null, null);
        Map<Long, Long> recordForms = logs.stream()
                .filter(log -> ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(log.getNodeType()))
                .filter(log -> log.getFormId() != null)
                .collect(Collectors.toMap(XhyProcessLog::getId, XhyProcessLog::getFormId));
        Map<Long, List<FormPageBo>> pages = fileAnswerService.getFilePages(shId, recordForms, "applyDoc");
        return logs.stream().map(log -> {
            ProcessLogBo result = BeanUtil.copyProperties(log, ProcessLogBo.class);
            result.setFormPages(pages.getOrDefault(log.getId(), Collections.emptyList()));
            return result;
        }).collect(Collectors.toList());
    }
}
