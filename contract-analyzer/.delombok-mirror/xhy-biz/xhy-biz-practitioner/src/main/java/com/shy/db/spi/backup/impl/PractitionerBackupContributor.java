package com.shy.db.spi.backup.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.service.PractitionerService;
import com.shy.db.service.PractitionerTypeService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import com.shy.db.support.BackupCosSupport;
import com.shy.db.vo.ActorTypeResp;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;

/**
 * 从业域全量备份贡献：从业人员/从业机构（按从业类型分别导出）。
 * 全量备份 SPI-ize 后由从业域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class PractitionerBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PractitionerBackupContributor.class);
    @Resource
    private PractitionerService practitionerService;
    @Resource
    private PractitionerTypeService practitionerTypeService;
    @Resource
    private BackupCosSupport backupCosSupport;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //从业人员
        if (Boolean.TRUE.equals(backUpDto.getIsExportPractitioner())) {
            log.info("【全量数据备份】开始导出从业人员, taskId:{}", taskId);
            exportPractitionerBySubjectType(backUpDto.getShId(), 1, tempKey + "从业人员/", "从业人员");
            log.info("【全量数据备份】导出从业人员结束, taskId:{}", taskId);
        }
        //从业机构
        if (Boolean.TRUE.equals(backUpDto.getIsExportPracticalCompany())) {
            log.info("【全量数据备份】开始导出从业机构, taskId:{}", taskId);
            exportPractitionerBySubjectType(backUpDto.getShId(), 2, tempKey + "从业机构/", "从业机构");
            log.info("【全量数据备份】导出从业机构结束, taskId:{}", taskId);
        }
    }

    /**
     * 按主体类型导出从业数据
     *
     * @param subjectType 1从业人员 2从业机构
     */
    private void exportPractitionerBySubjectType(Integer shId, Integer subjectType, String saveKey, String title) {
        List<ActorTypeResp> typeList = practitionerTypeService.getTypeList(shId, subjectType);
        if (CollUtil.isEmpty(typeList)) {
            log.info("【全量数据备份】{}无从业类型，跳过导出", title);
            return;
        }
        for (ActorTypeResp type : typeList) {
            PractitionerSearchDto dto = new PractitionerSearchDto();
            dto.setShId(shId);
            dto.setTypeId(type.getId());
            dto.setNeedPage(false);
            try {
                String exportUrl = subjectType == 1 ? practitionerService.exportUserList(dto) : practitionerService.exportCompanyList(dto);
                backupCosSupport.copyExportUrlToTemp(exportUrl, saveKey + type.getTypeName() + ".xlsx", title + "-" + type.getTypeName());
            } catch (ValidateException e) {
                // 某类型无数据时跳过，不影响其他类型
                log.info("【全量数据备份】{}类型[{}]无数据，跳过: {}", title, type.getTypeName(), e.getMessage());
            }
        }
    }
}
