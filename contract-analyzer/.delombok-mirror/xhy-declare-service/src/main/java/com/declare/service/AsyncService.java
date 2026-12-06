package com.declare.service;

import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.entity.po.XhyProjectDeclaration;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.MessagePushClient;
import com.shy.common.client.FormClient;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.enums.DeclareStaticFieldPool;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.UserClient;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.WatermarkUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service("declareAsyncService")
public class AsyncService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ApiClient apiClient;
    @Resource
    private MessagePushClient messagePushClient;
    @Resource
    private FormClient formClient;
    @Resource
    private UserClient userClient;
    @Resource
    private WatermarkUtil watermarkUtil;
    @Autowired
    private XhyProjectDeclareRecordDao declareRecordDao;
    @Autowired
    private XhyProjectDeclarationDao declarationDao;
    @Resource
    private ProcessClient processClient;

    /**
     * 给申报项目添加水印
     */
    @Async("heavyTaskExecutor")
    public void addWaterMark(XhyProjectDeclareRecordBo declareRecord, String waterMark) {
        try {
            //获取申报流程中所有上传申报表节点的答案
            List<ProcessLogBo> processLogBos = processClient.getProcessLogWithFormByProcessId(declareRecord.getShId(),
                    declareRecord.getProcessId(), ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode());
            for (ProcessLogBo processLogBo : processLogBos) {
                //获取上传的申报表url
                FormFieldBo applyDocField = getApplyDoc(processLogBo);
                if(applyDocField == null){
                    continue;
                }
                String applyDoc = applyDocField.getAnswer();
                //查询申请表信息  只对pdf和docx加水印
                if (applyDoc == null || !applyDoc.startsWith("http")
                        || (!applyDoc.endsWith(".pdf") && !applyDoc.endsWith(".docx") && !applyDoc.endsWith(".xlsx"))) {
                    return;
                }
                if (applyDoc.contains(WatermarkUtil.WATER_MARK_FLAG)) {
                    return;
                }
                String newUrl = watermarkUtil.addWaterMark(applyDoc, waterMark, 1);
                if (CommonUtil.isNotBlank(newUrl)) {
                    SingleFieldAnswer singleFieldAnswer = new SingleFieldAnswer();
                    singleFieldAnswer.setRecordId(processLogBo.getId());
                    singleFieldAnswer.setAnswers(Collections.singletonList(new FormAnswerItem(newUrl)));
                    singleFieldAnswer.setFieldId(applyDocField.getId());

                    formClient.updateSingleFieldAns(singleFieldAnswer);
                }
            }
        } catch (Exception e) {
            logger.error("添加水印失败：{},{},{}", declareRecord.getId(), declareRecord.getDeclarer(), CommonUtil.getStackTraceString(e));
        }

    }

    /**
     * 获取表单中的申报表url
     */
    public FormFieldBo getApplyDoc(ProcessLogBo processLogBo) {
        List<FormPageBo> formPages = processLogBo.getFormPages();
        if(CollUtil.isNotEmpty(formPages)){
            List<PageFieldBo> pageFieldAnswers = formPages.get(0).getPageFieldAnswers();
            if(CollUtil.isNotEmpty(pageFieldAnswers)){
                List<FormFieldBo> fields = pageFieldAnswers.get(0).getFields();
                if(CollUtil.isNotEmpty(fields)){
                    return fields.stream().filter(e -> DeclareStaticFieldPool.applyDoc.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
                }
            }
        }
        return null;
    }


    @Async
    public void sendMsg(XhyProjectDeclareRecordBo declareRecord) {
        if (declareRecord.getStatus() == DeclareRecordStageStatusEnum.REJECTED.getValue()
                || declareRecord.getStatus() == DeclareRecordStageStatusEnum.DECLINED.getValue()) {
            Long receiver = declareRecord.getUserId();
            //如果有申报联系人电话，尝试查询联系人userId，如果没有查到新增一条user数据
            if (StringUtils.isNotBlank(declareRecord.getContactMobile())) {
                receiver = userClient.addUserIfNotPresent(declareRecord.getShId(), declareRecord.getContactName(), declareRecord.getContactMobile());
            }

            int messageType = declareRecord.getStatus() == DeclareRecordStageStatusEnum.REJECTED.getValue() ?
                    SystemMessageTypeEnum.PROJECT_DEC_REJECT.getType() : SystemMessageTypeEnum.PROJECT_DEC_REJECT_APPLY.getType();
            try {
                //休眠1s，防止上面添加的user在发送消息时查不到
                Thread.sleep(1000);
                messagePushClient.pushSubscribeTemplate(declareRecord.getShId(), receiver, declareRecord.getDeclarationId(), messageType, null);
            } catch (InterruptedException ignored) {
            }
        }
    }
}
