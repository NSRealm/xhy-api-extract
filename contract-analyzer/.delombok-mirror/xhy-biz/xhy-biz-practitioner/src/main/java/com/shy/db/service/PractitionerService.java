package com.shy.db.service;

import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.dto.CertWithFields;
import com.shy.db.bo.PractitionerApplyBo;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import com.shy.db.vo.PractitionerQualificationCertVo;
import com.shy.common.vo.SearchFieldVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 12:07:00
 */
public interface PractitionerService {

    /**
     * 类型列表（组装后的：基础类型 + 从业配置 + 证书名）。
     * 起数据来自新表，行数由**基础类型**决定：没有配置行（不用从业）的类型也会返回。
     *
     * @param subjectType 从业主体类型  1 个人 2 单位
     */
    List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType);

    List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId);

    Map<String,Object> userList(PractitionerSearchDto practitionerDto);

    void removePractitioner(List<Long> id);

    /**
     * 管理端移除从业人员：仅允许移除当前租户下的记录。
     */
    void removePractitioner(List<Long> id, Integer shId);

    String exportUserList(PractitionerSearchDto practitionerDto);

    Map<String, Object> companyList(PractitionerSearchDto dto);

    ActorTypeVo getTypeInfo(Long practitionerType);

    void batchInsert(List<XhyPractitioner> addList);

    void batchUpdate(List<XhyPractitioner> updateList);

    XhyPractitionerRegistration getExistRegistration(Long practitionerType, Long userId, Long companyId);

    List<FormOption> getRegistrationTypes(Integer shId, Long practitionerType);

    Boolean showRegistrationNo(Integer shId, Long practitionerType);

    Map<String, Object> getRegistrations(Long companyId, Integer shId, String keyword, Integer page, Integer size);

    Map<String,Object> getRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus, Integer page, Integer size);

    String exportRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus);

    List<PractitionerRegistrationVo> getRegistrationByPractitionerId(Integer shId, Long practitionerId);

    void auditRegistration(Long registrationId, Integer auditStatus, String reason);

    /**
     * 管理端审核登记：按当前登录租户校验登记所属从业人员。
     */
    void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId);

    void batchAuditRegistration(List<Long> registrationIds, Integer auditStatus, String reason);

    String exportEvaluationList(Integer shId, Long typeId, Integer auditStatus, String keyword);

    String getImportTemplate(Integer shId, Long practitionerType, Boolean needRegistration, Boolean isMms);

    Map<String, Object> importPreview(MultipartFile file, Integer shId, Long practitionerType, Boolean needRegistration, Long companyId) throws IOException;

    Map<String, Object> importPracticingInstitutionData(Integer shId, Long practitionerType, String impKey);

    List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName);

    void saveByApply(PractitionerApplyBo applyBo, List<FormFieldBo> answerList);

    PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId);

    CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId);

    List<PractitionerQualificationCertVo> listQualificationCerts(Integer shId, Long practitionerId);

    void upsertPractitioner(PractitionerFormDto practitionerFormDto, boolean needAudit);

    PractitionerFormDto getRegistrationDetail(Long regId);

    PractitionerFormDto getRegistrationDetailBySubjectIdAndType(Long subjectId, Long practitionerType);

    void saveRegistration(PractitionerFormDto practitionerFormDto, String opUser);

    void registrationDepart(Long registrationId, Date departTime, Long companyId);

    void batchCancelRegistration(List<Long> practitionerIds);

    /**
     * 管理端批量注销登记：仅处理当前租户下的从业人员。
     */
    void batchCancelRegistration(List<Long> practitionerIds, Integer shId);

    List<SearchFieldVo> getSearchField(Long subjectId);

    PractitionerFormDto getPractitionerRegistrationDetail(Integer shId, Long practitionerId);

    /**
     * 获取从业名片详情（mina/官网名录页点击"查看"时使用）
     * 字段按 "名片名录设置-名片详情"（location=3）过滤，与"查询字段设置"（location=1）互不干扰
     */
    PractitionerFormDto getPractitionerCardDetail(Integer shId, Long practitionerId);

    void deleteRegistration(Integer shId, List<Long> registrationId);

    void updateRegistration(PractitionerRegistrationFormDto registration);

    /**
     * 管理端修改登记：按当前登录租户校验登记记录归属。
     */
    void updateRegistration(PractitionerRegistrationFormDto registration, Integer shId);

    void upsertRegistration(PractitionerRegistrationFormDto registrationFormDto, boolean needAudit, Long userId);

    Map<String, Object> getRegistrationsByPractitionerId(Integer shId, Long practitionerId, Integer page, Integer size);

    void auditPractitioner(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId);

    void auditCompanyRegistration(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId);

    String exportCompanyList(PractitionerSearchDto dto);

    void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer);

    Map<String, Object> modifyRecords(Integer shId, Long practitionerId, Integer page, Integer size);

    /**
     * 统计年审数量
     * @param shId
     * @param auditStatus
     * @return
     */
    Integer countPractitionerRegistration(Integer shId, Integer auditStatus, Integer practitionerType);

    /**
     * 查找从业机构 根据单位的经纬度、名称等
     * @param shId
     * @param lng
     * @param lat
     * @return
     */
    List<PractitionerInfo> searchPractitionerByCompany(Integer shId, Double lng, Double lat, Long typeId, String companyName);

    String refreshQrCode(Long practitionerId);

    /**
     * 管理端刷新从业二维码：按当前登录租户校验从业人员归属。
     */
    String refreshQrCode(Long practitionerId, Integer shId);

    Map<String, Object> searchPractitionerByCondition(Integer shId, Long practitionerType, List<SearchFieldVo> conditions,
                                         Integer page, Integer size, boolean canAllEmpty);

    /**
     * 从业名录查询：按 practitionerType 分页返回列表，formAnswers 按 location=4（名片名录-名录列表字段）过滤
     * - 查询条件基于"名片名录设置-名录设置"（location=4）配置的字段
     * - 支持空条件展示全部，用于官网/小程序名录页
     */
    Map<String, Object> searchPractitionerDirectory(Integer shId, Long practitionerType, List<SearchFieldVo> conditions,
                                                    Integer page, Integer size);

    /**
     * 名录页对外搜索字段配置（基于"名片名录设置-名录设置"，即 location=4）
     * 合并主表单 + 登记/年审表单的 location=4 可搜字段
     */
    List<SearchFieldVo> getPractitionerDirectorySearchFields(Integer shId, Long practitionerType);
}
