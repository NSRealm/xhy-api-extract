package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExpertCommentExportBo;
import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.XhyProcessLogMapper;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ProcessExpertService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.spi.export.ExportTaskSubmitSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link ProcessExpertService} 默认实现。
 */
@Service
public class ProcessExpertServiceImpl implements ProcessExpertService {

    @Resource
    private XhyProcessMapper processMapper;
    @Resource
    private XhyProcessLogMapper processLogMapper;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ExportTaskSubmitSpi exportTaskSubmitSpi;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private UserService userService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public List<ExpertCommentProcessLog> getProcessLastExpertComments(Integer shId, Long processId, boolean onlyPreviousNode) {
        XhyProcess process = processMapper.selectByPrimaryKey(processId);
        if (process == null) {
            return null;
        }
        List<XhyProcessNode> nodeList = processTemplateService.findNodesByTemplateId(process.getShId(), process.getProcessTemplateId(), true);
        nodeList = nodeList.stream().sorted(Comparator.comparing(XhyProcessNode::getSortOrder).reversed()).collect(Collectors.toList());
        int sortOrder = 0;
        List<Long> nodeIds = new ArrayList<>();
        for (XhyProcessNode processNode : nodeList) {
            if (processNode.getId().equals(process.getNodeId())) {
                sortOrder = processNode.getSortOrder();
            }
            if (sortOrder > processNode.getSortOrder() && ProcessNodeTypeEnum.EXPERT_COMMENT.getCode().equals(processNode.getType())) {
                nodeIds.add(processNode.getId());
                if (onlyPreviousNode) {
                    break;
                }
            }
        }
        if (nodeIds.isEmpty()) {
            return null;
        }
        return processMapper.getProcessLastExpertCommentLogs(shId, processId, nodeIds);
    }

    @Override
    public String exportProcessNodeLogs(Integer shId, Long processId, Long nodeId, String title) {
        ZPExample example = new ZPExample(XhyProcessLog.class);
        example.and().andEqualTo("shId", shId).andEqualTo("processId", processId)
                .andEqualTo("nodeId", nodeId).andEqualTo("deleted", false);
        List<XhyProcessLog> logs = processLogMapper.selectByExample(example);
        AssertUtils.error(CollUtil.isEmpty(logs), "没有审批记录！");
        Long formId = logs.get(0).getFormId();
        if (formId == null || formId == 0) {
            return exportExpertLogWithoutForm(shId, title, logs);
        }

        List<Long> recordIds = logs.stream().map(XhyProcessLog::getId).collect(Collectors.toList());
        FormExportDto formExportDto = new FormExportDto();
        formExportDto.setFormId(formId);
        formExportDto.setRecordIds(recordIds);
        formExportDto.setTaskType(TaskTypeEnum.PROCESS_LOG_EXPORT.getType());
        formExportDto.setExportTitle(title + "_评审");
        formExportDto.setShId(shId);
        formExportDto.setExportTitle(title + "_评审");
        formExportDto.setNeedAttachments(true);
        XhyPrincipal principal = tokenUtils.getPrincipal();
        exportTaskSubmitSpi.addTask(formExportDto.getShId(), JsonUtils.objectToJson(formExportDto), formExportDto.getExportTitle(),
                TaskTypeEnum.PROCESS_LOG_EXPORT.getType(), principal.getUserId());
        return null;
    }

    private String exportExpertLogWithoutForm(Integer shId, String title, List<XhyProcessLog> logs) {
        List<Long> userIds = logs.stream().map(XhyProcessLog::getOperateUser).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        List<ExpertCommentExportBo> list = logs.stream().map(e -> {
            ExpertCommentExportBo bo = new ExpertCommentExportBo();
            XhyUser user = userMap.getOrDefault(e.getOperateUser(), new XhyUser());
            BeanUtils.copyProperties(user, bo);
            bo.setRemark(e.getRemark());
            return bo;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(list, "专家评审记录", null, ExpertCommentExportBo.class);

        return cosClientUtils.uploadFile(bytes, shId, title, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }
}
