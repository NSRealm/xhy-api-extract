package com.shy.db.spi.backup.impl;

import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 问卷域全量备份贡献：信息收集/问卷调查 + 两类问卷数据量统计。
 * 全量备份 SPI-ize 后由问卷域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class QuestionnaireBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QuestionnaireBackupContributor.class);
    @Resource
    private QuestionnaireService questionnaireService;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //信息收集
        if (Boolean.TRUE.equals(backUpDto.getIsExportCollectInfo())) {
            log.info("【全量数据备份】开始导出信息收集, taskId:{}", taskId);
            questionnaireService.exportWithNoZip(backUpDto.getShId(), backUpDto.getStartTime(), backUpDto.getEndTime(), taskId, tempKey + QuestionnaireTypeEnum.INFO_COLLECT.getAttendSubjectTypeEnum().getTypeName() + "/", QuestionnaireTypeEnum.INFO_COLLECT);
            log.info("【全量数据备份】导出信息收集结束, taskId:{}", taskId);
        }
        //问卷调查
        if (Boolean.TRUE.equals(backUpDto.getIsExportQuestions())) {
            log.info("【全量数据备份】开始导出问卷调查, taskId:{}", taskId);
            questionnaireService.exportWithNoZip(backUpDto.getShId(), backUpDto.getStartTime(), backUpDto.getEndTime(), taskId, tempKey + QuestionnaireTypeEnum.QUESTIONNAIRE.getAttendSubjectTypeEnum().getTypeName() + "/", QuestionnaireTypeEnum.QUESTIONNAIRE);
            log.info("【全量数据备份】导出问卷调查结束, taskId:{}", taskId);
        }
    }

    @Override
    public void count(DataBackUpDto reqVo, DataBackUpNumRespVo sink) {
        //信息收集
        sink.setExportCollectInfoNum(questionnaireService.countByTypeAndPublishTime(reqVo.getShId(), QuestionnaireTypeEnum.INFO_COLLECT.getType(), reqVo.getStartTime(), reqVo.getEndTime()));
        //问卷调查
        sink.setExportQuestionsNum(questionnaireService.countByTypeAndPublishTime(reqVo.getShId(), QuestionnaireTypeEnum.QUESTIONNAIRE.getType(), reqVo.getStartTime(), reqVo.getEndTime()));
    }
}
