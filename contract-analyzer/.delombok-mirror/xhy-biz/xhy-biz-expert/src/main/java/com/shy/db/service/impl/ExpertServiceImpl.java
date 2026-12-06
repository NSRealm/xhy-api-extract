package com.shy.db.service.impl;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.ExpertExportBo;
import com.shy.common.bo.ExpertSearchBo;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.PcExpertSearchBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.ExpertStatusEnum;
import com.shy.db.service.*;
import com.shy.db.vo.ExpertGuideInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 专家门面服务，委托各子领域 Service 实现
 */
@Service
public class ExpertServiceImpl implements ExpertService {

    @Autowired
    private ExpertListService expertListService;
    @Autowired
    private ExpertGuideService expertGuideService;
    @Autowired
    private ExpertFormService expertFormService;
    @Autowired
    private ExpertImportExportService expertImportExportService;
    @Autowired
    private ExpertCertService expertCertService;
    @Autowired
    private ExpertTagService expertTagService;
    @Autowired
    private ExpertNoService expertNoService;
    @Autowired
    private ExpertStatService expertStatService;
    @Autowired
    private ExpertCoreService expertCoreService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;

    @Override
    public Map<String, Object> getList(Integer shId, String keyword, Integer tagId, Integer page, Integer size) {
        return expertListService.getList(shId, keyword, tagId, page, size);
    }

    @Override
    public void delete(Long id) {
        expertCoreService.delete(id);
    }

    @Override
    public void delete(Long id, Integer shId) {
        AssertUtils.error(expertDetail(shId, id) == null, "专家不存在！");
        expertCoreService.delete(id);
    }

    @Override
    public List<String> importExpert(MultipartFile file, Integer shId) throws IOException {
        return expertImportExportService.importExpert(file, shId);
    }

    @Override
    public List<String> importExpert(MultipartFile file, Integer shId, Long actorTypeId) throws IOException {
        return expertImportExportService.importExpert(file, shId, actorTypeId);
    }

    @Override
    public Integer getMaxSort(Integer shId) {
        return expertCoreService.getMaxSort(shId);
    }

    @Override
    public void updateSort(Long id, Integer sortOrder) {
        expertCoreService.updateSort(id, sortOrder);
    }

    @Override
    public void updateSort(Long id, Integer sortOrder, Integer shId) {
        AssertUtils.error(expertDetail(shId, id) == null, "专家不存在！");
        expertCoreService.updateSort(id, sortOrder);
    }

    @Override
    public Map<String, Object> getGuideList(Integer shId, String keyword, Integer tagId, Boolean publishStatus, Integer page, Integer size, Integer isShow) {
        return expertGuideService.getGuideList(shId, keyword, tagId, publishStatus, page, size, isShow);
    }

    @Override
    public List<Long> getExpertIdsByTagId(Integer shId, Integer tagId) {
        return expertTagService.getExpertIdsByTagId(shId, tagId);
    }

    @Override
    public ExpertGuideInfo getGuideDetail(Integer id) {
        return expertGuideService.getGuideDetail(id);
    }

    @Override
    public ExpertGuideInfo getGuideDetail(Integer id, Integer shId) {
        return expertGuideService.getGuideDetail(id, shId);
    }

    @Override
    public void createGuide(ZpExpertGuide guide) {
        expertGuideService.createGuide(guide);
    }

    @Override
    public void updateGuide(ZpExpertGuide guide) {
        expertGuideService.updateGuide(guide);
    }

    @Override
    public void guidePublish(Integer id, Boolean publishStatus) {
        expertGuideService.guidePublish(id, publishStatus);
    }

    @Override
    public void guidePublish(Integer id, Boolean publishStatus, Integer shId) {
        getGuideDetail(id, shId);
        expertGuideService.guidePublish(id, publishStatus);
    }

    @Override
    public void guideBatchPublish(Integer shId, List<Integer> ids, Boolean publishStatus) {
        expertGuideService.guideBatchPublish(shId, ids, publishStatus);
    }

    @Override
    public void guideDelete(Integer id) {
        expertGuideService.guideDelete(id);
    }

    @Override
    public void guideDelete(Integer id, Integer shId) {
        getGuideDetail(id, shId);
        expertGuideService.guideDelete(id);
    }

    @Override
    public void deleteExpertGuideByIds(Integer shId, List<Integer> ids) {
        expertGuideService.deleteExpertGuideByIds(shId, ids);
    }

    @Override
    public void updateGuideSort(Integer id, Integer sortOrder) {
        expertGuideService.updateGuideSort(id, sortOrder);
    }

    @Override
    public void updateGuideSort(Integer id, Integer sortOrder, Integer shId) {
        getGuideDetail(id, shId);
        expertGuideService.updateGuideSort(id, sortOrder);
    }

    @Override
    public ExpertGuideInfo getGuideExist(Long expertId) {
        return expertGuideService.getGuideExist(expertId);
    }

    @Override
    public ExpertGuideInfo getGuideExist(Long expertId, Integer shId) {
        return expertGuideService.getGuideExist(expertId, shId);
    }

    @Override
    public Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> existUserIds) {
        return expertCoreService.getExpertMapByUserIds(existUserIds);
    }

    @Override
    public void processExpertTagItems(Long id, Integer shId, List<Integer> classificationIds) {
        expertTagService.processExpertTagItems(id, shId, classificationIds);
    }

    @Override
    public void batchDelete(Integer shId, List<Long> ids) {
        expertCoreService.batchDelete(shId, ids);
    }

    @Override
    public void batchUpdateTags(Integer shId, List<Long> expertIds, List<Integer> tagIds) {
        expertTagService.batchUpdateTags(shId, expertIds, tagIds);
    }

    @Override
    public void batchCreateGuide(Integer shId) {
        expertGuideService.batchCreateGuide(shId);
    }

    @Override
    public ZpExpertInfo getByUserId(Long userId) {
        return expertCoreService.getByUserId(userId);
    }

    @Override
    public ZpExpertInfo getByUserIdAndShId(Long userId, Integer shId) {
        return expertCoreService.getByUserIdAndShId(userId, shId);
    }

    @Override
    public Map<String, Object> getGuideListForPc(Integer shId, Integer tagId, String keyword, Integer page, Integer size) {
        return expertGuideService.getGuideListForPc(shId, tagId, keyword, page, size);
    }

    @Override
    public String getExcelTemplate(Integer shId, Long actorTypeId) {
        return expertImportExportService.getExcelTemplate(shId, actorTypeId);
    }

    @Override
    public void exportExpert(ExpertExportBo exportBo, Long userId) {
        expertImportExportService.exportExpert(exportBo, userId);
    }

    @Override
    public void exportExpertWithDefinitePath(Integer shId, List<Long> expertIds, String keyword, Integer tagId, Boolean needAttachments, String saveKey, Long taskId) {
        expertImportExportService.exportExpertWithDefinitePath(shId, expertIds, keyword, tagId, needAttachments, saveKey, taskId);
    }

    @Override
    public List<ExpertSimpleInfo> getExpertsByShId(Integer shId, String keyword) {
        return expertListService.getExpertsByShId(shId, keyword);
    }

    @Override
    public List<ZpExpertInfo> getExpertByIds(Integer shId, List<Long> expertIds) {
        return expertCoreService.getExpertByIds(shId, expertIds);
    }

    @Override
    public List<ExpertReviewVo> getExpertReviewsByIds(Integer shId, List<Long> expertIds) {
        return expertCoreService.getExpertReviewsByIds(shId, expertIds);
    }

    @Override
    public void updateAllExpertSort(Integer shId) {
        expertCoreService.updateAllExpertSort(shId);
    }

    @Override
    public BatchCreateCertResultBo batchCreateCert(Integer shId) {
        return expertCertService.batchCreateCert(shId);
    }

    @Override
    public void genExpertCert(Integer shId, Long expertId) {
        expertCertService.genExpertCert(shId, expertId);
    }

    @Override
    public Map<Long, Map<Long, List<List<FormFieldBo>>>> getExpertFields(Integer shId, Long expertId) {
        return expertFormService.getExpertFields(shId, expertId);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getExpertFieldMap(Integer shId, Long userId) {
        return expertFormService.getExpertFieldMap(shId, userId);
    }

    @Override
    public void batchInsert(List<ExpertFormDto> addExpertInfos, Integer shId) {
        expertFormService.batchInsert(addExpertInfos, shId);
    }

    @Override
    public void batchUpdate(List<ExpertFormDto> updateExpertInfos, Integer shId) {
        expertFormService.batchUpdate(updateExpertInfos, shId);
    }

    @Override
    public ZpExpertInfo getExpertById(Long id) {
        return expertCoreService.getExpertById(id);
    }

    @Override
    public List<ZpExpertInfo> findByExpertNos(Integer shId, List<String> expertNos) {
        return expertCoreService.findByExpertNos(shId, expertNos);
    }

    @Override
    public void batchUpdate(List<ZpExpertInfo> expertInfos) {
        expertCoreService.batchUpdate(expertInfos);
    }

    @Override
    public List<ZpExpertInfo> findWithOutExpertNo(Integer shId, List<Long> expertInfoIds) {
        return expertCoreService.findWithOutExpertNo(shId, expertInfoIds);
    }

    @Override
    public Map<String, Object> getListWithFields(ExpertSearchBo expertSearchBo, Long userId) {
        return expertListService.getListWithFields(expertSearchBo, userId);
    }

    @Override
    public List<ExpertSimpleInfo> getExpertsByCondition(ExpertSearchBo expertSearchBo, Long userId) {
        return expertListService.getExpertsByCondition(expertSearchBo, userId);
    }

    @Override
    public void batchGenExpertNo(Integer shId, List<Long> expertInfoIds, String lockKey) {
        expertNoService.batchGenExpertNo(shId, expertInfoIds, lockKey);
    }

    @Override
    public ExpertFormInfo expertDetail(Integer shId, Long expertId) {
        return expertFormService.expertDetail(shId, expertId);
    }

    @Override
    public List<FormPageBo> getExpertFormPages(Integer shId, Long actorTypeId) {
        return expertFormService.getExpertFormPages(shId, actorTypeId);
    }

    @Override
    public void saveExpertInfo(ExpertFormInfo expertFormInfo) {
        expertFormService.saveExpertInfo(expertFormInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveExpertInfoByAdmin(ExpertFormInfo expertFormInfo) {
        AssertUtils.error(expertFormInfo.getActorTypeId() == null, "请选择专家类型");
        AssertUtils.error(!expertApplyTypeService.selectableActorTypeIds(expertFormInfo.getShId())
                        .contains(expertFormInfo.getActorTypeId()),
                "该专家类型不可用，请重新选择！");
        expertFormService.saveExpertInfo(expertFormInfo);
    }
    @Override
    public List<ExpertSimpleInfo> getByIds(Integer shId, List<Long> expertIds) {
        return expertCoreService.getByIds(shId, expertIds);
    }

    @Override
    public List<ExpertSimpleInfo> getByUsername(Integer shId, String keyword) {
        return expertCoreService.getByUsername(shId, keyword);
    }

    @Override
    public Integer updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Long userId) {
        return expertFormService.updateSingleFieldAns(fieldAnswer, isUserEdit, userId);
    }

    @Override
    public void auditField(Long id, Integer auditStatus, String auditRemark) {
        expertFormService.auditField(id, auditStatus, auditRemark);
    }

    @Override
    public void updateMcId(Integer shId, List<ZpMemberCert> mcs) {
        expertCoreService.updateMcId(shId, mcs);
    }

    @Override
    public boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum) {
        return expertCoreService.updateStatusById(expertId, statusEnum);
    }

    @Override
    public boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum, Integer shId) {
        AssertUtils.error(expertDetail(shId, expertId) == null, "专家不存在！");
        return expertCoreService.updateStatusById(expertId, statusEnum);
    }

    @Override
    public void guideSort(Integer shId, String sortBy) {
        expertGuideService.guideSort(shId, sortBy);
    }

    @Override
    public List<XhyFormField> getStatFields(Integer shId) {
        return expertStatService.getStatFields(shId);
    }

    @Override
    public List<FieldStatVo> fieldStat(Integer shId, Long fieldId) {
        return expertStatService.fieldStat(shId, fieldId);
    }

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId) {
        return expertStatService.getSearchField(shId);
    }

    @Override
    public Map<String, Object> getExpertListForPc(Integer mappingShId, PcExpertSearchBo expertSearchBo) {
        return expertListService.getExpertListForPc(mappingShId, expertSearchBo);
    }

    @Override
    public ExpertSimpleInfo expertDetailForPc(Integer mappingShId, Long expertId) {
        return expertListService.expertDetailForPc(mappingShId, expertId);
    }

    @Override
    public void batchUpdateThumbImg(Integer shId, List<Integer> ids, String thumbImg) {
        expertGuideService.batchUpdateThumbImg(shId, ids, thumbImg);
    }

    @Override
    public Map<Long, List<FormAnswerItem>> bringFieldAnswers(Integer shId, Long formId, Long userId) {
        return expertFormService.bringFieldAnswers(shId, formId, userId);
    }

    @Override
    public void updateExpertInfoByForm(ZpExpertInfo expert, List<FormFieldBo> answers) {
        expertFormService.updateExpertInfoByForm(expert, answers);
    }

    @Override
    public String genExpertNo(Integer shId, Long expertInfoId) {
        return expertNoService.genExpertNo(shId, expertInfoId);
    }
}
