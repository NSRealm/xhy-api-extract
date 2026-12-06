package com.shy.db.service.impl;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.CertLevelInfo;
import com.shy.common.dto.MemberCertImgDto;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.RegionInfo;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.vo.CertAuditVo;
import com.shy.db.vo.CertPermitLevelUpdateVo;
import com.shy.db.vo.DefaultCertVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/8
 */
@Service
public class CertServiceImpl implements CertService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CertServiceImpl.class);
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertApplyService certApplyService;
    @Autowired
    private CertAutoGenService certAutoGenService;
    @Autowired
    private MemberCertChangeService memberCertChangeService;
    @Autowired
    private MemberCertImportExportService memberCertImportExportService;
    @Autowired
    private MemberCertQueryService memberCertQueryService;

    @Override
    public List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword) {
        return certTemplateService.getCertByShId(shId, type, keyword);
    }

    /**
     * 获取可批量生成证书的证书
     *
     * @param shId 商会id
     * @param type 证书类型
     */
    @Override
    public List<ZpCert> getCertWithPageImg(Integer shId, Integer type) {
        return certTemplateService.getCertWithPageImg(shId, type);
    }

    /**
     * 修改证书的证书图片
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCertImg(CertPermitResultDto dto, Integer shId) {
        memberCertService.updateMemberCertImg(dto.getMemberCertId(), dto.getAnswer(), shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDefaultCert(DefaultCertVo defaultCertVo) {
        memberCertService.updateDefaultCert(defaultCertVo);
    }

    @Override
    public DefaultCertVo getDefaultCert(Integer shId) {
        return memberCertService.getDefaultCert(shId);
    }

    @Override
    public Integer getLevelValueByName(Integer shId, String certLevel, Integer certId) {
        return certTemplateService.getLevelValueByName(shId, certLevel, certId);
    }

    @Override
    public List<FormOption> getCertLevelsByCertId(Integer shId, Integer certId) {
        return certTemplateService.getCertLevelsByCertId(shId, certId);
    }

    @Override
    public void updateCertFee(CertFee certFee, Integer shId) {
        certTemplateService.updateCertFee(certFee.getCertId(), certFee.getCertFee(), certFee.getLevelFees(), shId);
    }

    @Override
    public BigDecimal getMemberCertFee(Long mcId) {
        return memberCertService.getMemberCertFee(mcId);
    }

    @Override
    public ZpMemberCert getMemberCertByMcId(Long mcId) {
        return memberCertService.getMemberCertByMcId(mcId);
    }

    @Override
    public String exportMemberCert(Integer shId, Integer certId) {
        return memberCertImportExportService.exportMemberCert(shId, certId);
    }

    @Override
    public void updatePermitLevels(CertPermitLevelUpdateVo certPermitLevelVo, Integer shId) {
        certTemplateService.updatePermitLevels(certPermitLevelVo.getCertId(), certPermitLevelVo.getDefaultPageId(), certPermitLevelVo.getMultiType(), certPermitLevelVo.getLevelPage(), shId);
    }

    @Override
    public Integer getCertLevelPageIds(Integer shId, Integer certId, String levelName) {
        return certTemplateService.getCertLevelPageIds(shId, certId, levelName);
    }

    @Override
    public List<ZpCertPage> getCertLevelPage(Integer shId, Integer certId, String levelName) {
        return certTemplateService.getCertLevelPage(shId, certId, levelName);
    }

    @Override
    public Map<String, Object> getCertMap(Integer shId, Integer certId, Integer page, Integer size, String keyword, Integer regionCode) {
        return certTemplateService.getCertMap(shId, certId, page, size, keyword, regionCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAudit(Long changeId, Integer auditStatus, String remark) {
        memberCertChangeService.certAudit(changeId, auditStatus, remark);
    }

    @Override
    public Map<String, Object> getAuditDetail(Long changeId, Integer shId) {
        return memberCertChangeService.getAuditDetail(changeId, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyCert(Integer shId, Integer certId, String newCertName) {
        certTemplateService.copyCert(shId, certId, newCertName);
    }

    @Override
    public List<SearchFieldVo> getSearchFields(Integer shId, Integer subjectId, Integer subjectType) {
        return certTemplateService.getSearchFields(shId, subjectId, subjectType);
    }

    @Override
    public Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId) {
        return certTemplateService.getIntersectionFieldMap(shId, classificationId);
    }

    @Override
    public List<Long> getHiddenMemberCert(Integer shId, Integer certId) {
        return memberCertQueryService.getHiddenMemberCert(shId, certId);
    }

    @Override
    public String exportCertImage(CertSearchBo searchBo, Long taskId) {
        return memberCertImportExportService.exportCertImage(searchBo, taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMemberCertImg(Integer shId, List<Long> ids, Long certId) {
        memberCertService.batchDeleteMemberCertImg(shId, ids, certId);
    }

    @Override
    public void batchNoticeRecipients(Integer shId, List<Long> ids) {
        memberCertService.batchNoticeRecipients(shId, ids);
    }

    @Override
    public Map<String, Long> getMcByIdCards(Integer shId, Integer certId, List<String> idCards) {
        return memberCertService.getMcByIdCards(shId, certId, idCards);
    }

    @Override
    public void setRejectReason(Integer shId, Long memberCertId, CertWithPermitDto certDetail) {
        if (shId == null || memberCertId == null || certDetail == null) {
            return;
        }
        certDetail.setRejectReason(memberCertQueryService.getRejectReason(shId, memberCertId));
    }

    /**
     * 异步批量生成证书二维码
     */
    @Async("heavyTaskExecutor")
    @Override
    public void batchGenCertQrCode(Integer certId, Integer shId, String redisKey) {
        memberCertService.batchGenCertQrCode(certId, shId, redisKey);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByIds(Integer shId, List<Long> mcIds, List<Long> hiddenMemberCert) {
        return memberCertService.getMemberCertsByIds(shId, mcIds, hiddenMemberCert);
    }

    @Override
    public Map<String, Object> judgeCertIsRedundant(Integer shId, Integer certId, String idCard, String companyName, Long memberCertId) {
        return memberCertService.judgeCertIsRedundant(shId, certId, idCard, companyName, memberCertId);
    }

    @Override
    public ZpCert getCertByName(Integer shId, String certName) {
        return certTemplateService.getCertByName(shId, certName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertCert(ZpCert cert) {
        certTemplateService.insertCert(cert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCert(ZpCert cert) {
        certTemplateService.updateCert(cert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCert(Integer certId, Integer shId) {
        certTemplateService.deleteCert(certId, shId);
    }

    @Override
    public List<ZpMemberCert> getMemberCertByConditionAndCertIds(Integer shId, List<Integer> certIds, List<SearchFieldVo> conditions, List<Long> hiddenMemberCert) {
        return memberCertQueryService.getMemberCertByConditionAndCertIds(shId, certIds, conditions, hiddenMemberCert);
    }

    @Override
    public List<XhyFormField> getCertAuditFields(Integer shId, Integer certId, Integer type, Long mcId) {
        return memberCertQueryService.getCertAuditFields(shId, certId, type, mcId);
    }

    @Override
    public void batchOnlineMemberCert(Integer shId, List<Long> ids, Boolean online) {
        memberCertService.batchOnlineMemberCert(shId, ids, online);
    }

    @Override
    public void batchInvalidMemberCert(Integer shId, List<Long> ids, Boolean invalid) {
        memberCertService.batchInvalidMemberCert(shId, ids, invalid);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsForAward(Integer shId, Integer certId) {
        return memberCertService.getMemberCertsForAward(shId, certId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpireTime(Long mcId, Date endTime) {
        memberCertService.updateExpireTimeAndRegenerateImg(mcId, endTime);
    }

    @Override
    public void freeApply(ShipAddressCmd address, Long userId) {
        certApplyService.freeApply(address, userId);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByKeywords(Integer shId, Integer certId, String importFormat, List<String> keywords) {
        return memberCertService.getMemberCertsByKeywords(shId, certId, importFormat, keywords);
    }

    @Override
    public CertLevelInfo getCertLevelInfo(Integer shId, Integer certId, String idCard) {
        return memberCertService.getCertLevelInfo(shId, certId, idCard);
    }

    @Override
    public List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType) {
        return certTemplateService.getCertListWithProcess(shId, type, keyword, auditType);
    }

    @Override
    public void batchAudit(List<Long> subjectIds, Integer auditStatus, String rejectReason, Long userId) {
        memberCertChangeService.batchAudit(subjectIds, auditStatus, rejectReason, userId);
    }

    @Override
    public CertWithFields getPermitList(Integer certId, Boolean onlyShow) {
        return certTemplateService.getPermitList(certId, onlyShow);
    }

    @Override
    public CertWithFields getPermitList(Integer certId, Integer shId, Boolean onlyShow) {
        return certTemplateService.getPermitList(certId, shId, onlyShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpMemberCert createMemberCert(MemberCertDto certDto, boolean operateByAdmin) {
        return memberCertService.createMemberCert(certDto, operateByAdmin);
    }

    @Override
    public CertDetail getCertDetail(Long memberCertId, Long myUserId, boolean hiddenField) {
        return memberCertQueryService.getCertDetail(memberCertId, myUserId, hiddenField);
    }

    @Override
    public CertDetail getCertDetail(Long memberCertId, Integer shId, Long myUserId, boolean hiddenField) {
        return memberCertQueryService.getCertDetail(memberCertId, shId, myUserId, hiddenField);
    }

    @Override
    public List<ZpCertPage> findByCertId(Integer shId, Integer certId, Boolean withContent) {
        return certTemplateService.findByCertId(shId, certId, withContent);
    }

    @Override
    public List<ZpCertPageContent> findContentByCertId(Integer shId, Integer certId) {
        return certTemplateService.findContentByCertId(shId, certId);
    }

    @Override
    public List<ZpCertPageContent> findContentByPageId(Integer shId, Integer pageId) {
        return certTemplateService.findContentByPageId(shId, pageId);
    }

    @Override
    public Map<String, Object> getNoticeList(Integer shId, Date endTime, Boolean expired, Integer page, Integer size, Integer certId, String keyword, Integer type) {
        return memberCertService.getNoticeList(shId, endTime, expired, page, size, certId, keyword, type);
    }

    /**
     * @param certDto
     * @param operateByAdmin 小程序端(用户操作)不能修改mobile,同时变更需要审核
     * @param userId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
        return memberCertService.updateMemberCert(certDto, operateByAdmin, userId);
    }

    @Override
    public int getExpiredCount(Integer shId) {
        return memberCertService.getExpiredCount(shId);
    }

    @Override
    public int getExpiredCount(Integer shId, Integer branchId) {
        return memberCertService.getExpiredCount(shId, branchId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMemberCertById(Integer shId, Long id, boolean operateByAdmin, Long requestUser) {
        memberCertService.deleteMemberCertById(shId, id, operateByAdmin, requestUser);
    }

    /**
     * 根据证书编号或者身份证号 查询证书
     *
     * @param certNo      证书编号
     * @param idCard      身份证号
     * @param shId        商会id
     * @param companyName 公司名称
     * @param username
     * @return 证书信息列表
     */
    @Override
    public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId) {
        return memberCertQueryService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId);
    }

    /**
     * 保存或者修改证书图片
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCertImg(Long memberCertId, String certImg) {
        memberCertService.saveCertImg(memberCertId, certImg);
    }

    /**
     * 获取证书存储的已有的唯一标识 （不开启主体唯一时证书编号唯一，开启后单位证书单位名称唯一，个人证书身份证号唯一）
     *
     * @return map
     */
    @Override
    public Map<String, ZpMemberCert> getCertUniqueKeysFromDB(Integer shId, ZpCert cert, List<String> importKeys) {
        return memberCertService.getCertUniqueKeysFromDB(shId, cert, importKeys);
    }

    /**
     * 关联手机号
     */
    @Override
    public void associateCertMobile(Integer shId, Long id, String mobile, String username) {
        memberCertService.associateCertMobile(shId, id, mobile, username);
    }

    /**
     * 获取支持小程序上传的证书列表
     *
     * @param shId
     * @param type
     * @return
     */
    @Override
    public List<ZpCert> getEnableUploadCerts(Integer shId, Integer type) {
        return certTemplateService.getEnableUploadCerts(shId, type);
    }

    @Override
    public Map<String, Object> getMemberCertByUserId(Long userId, Long companyId, Integer certType, Integer page, Integer size, String certName, String certNo, String username, Integer certId, Boolean withField) {
        return memberCertQueryService.getMemberCertByUserId(userId, companyId, certType, page, size, certName, certNo, username, certId, withField);
    }

    /**
     * 个人会员证书查询 根据userId certIds
     * @param shId
     * @param userId
     * @param certIds
     * @param certNo
     * @param username
     * @return
     */
    @Override
    public List<ZpMemberCert> getMemberCertsByUserId(Integer shId, Long userId, List<Integer> certIds, String certNo, String username) {
        return memberCertService.getMemberCertsByUserId(shId, userId, certIds, certNo, username);
    }

    @Override
    public Map<String, Object> getQrCode(Integer shId) {
        return memberCertService.createQrCode(shId);
    }

    @Override
    public ZpCert getCertById(Integer certId) {
        return certTemplateService.getCertById(certId);
    }

    @Override
    public ZpCert getCertById(Integer certId, Boolean needContent) {
        return certTemplateService.getCertById(certId, needContent);
    }

    @Override
    public ZpCert getCertById(Integer certId, Long memberCertId, Boolean needContent, Boolean withMultPageIds, Integer shId) {
        return certTemplateService.getCertById(certId, memberCertId, needContent, withMultPageIds, shId);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsForWxCertCenter(Integer shId, String keyword, Integer classificationId, Integer page, Integer size, Integer certId) {
        List<Long> hiddenMemberCert = getHiddenMemberCert(shId, null);
        return memberCertService.getMemberCertsForWxCertCenter(shId, keyword, classificationId, page, size, certId, hiddenMemberCert);
    }

    @Override
    public String genCertQrCode(Long memberCertId) {
        return memberCertService.genCertQrCode(memberCertId);
    }

    @Override
    public String genCertQrCode(Long memberCertId, Integer shId) {
        return memberCertService.genCertQrCode(memberCertId, shId);
    }

    /**
     * 根据商会 id 和 证书 id 查询某一类证书
     *
     * @param shId   商会 id
     * @param certId 证书 id
     */
    @Override
    public List<ZpMemberCert> getMemberCertsByCertId(Integer shId, Integer certId) {
        return memberCertService.getMemberCertsByCertId(shId, certId);
    }

    @Override
    public void setQrCode(ZpMemberCert mc) {
        memberCertService.setQrCode(mc);
    }

    /**
     * 增加 platform 区别 console 和 mms;
     * console 获取 platform 为 null
     * mms 获取 platform 为 mms
     *
     * @param certId 证书id
     */
    @Override
    @DataSource(DataSourceType.WRITE)
    public String getCertExcel(Integer certId, Integer shId) {
        return memberCertImportExportService.getCertExcel(certId, shId);
    }

    @Override
    public Map<String, Object> importMemberCertPreview(MultipartFile file, Integer shId, Integer certId) {
        return memberCertImportExportService.importMemberCertPreview(file, shId, certId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcelData(String importDataId, Integer shId) {
        memberCertImportExportService.importExcelData(importDataId, shId);
    }

    @Override
    public Map<Integer, ZpCert> getCertByIds(List<Integer> certIds) {
        return certTemplateService.getCertByIds(certIds);
    }

    @Override
    public List<CertAuditVo> getApplySubject(Integer shId, List<Long> subjectIds) {
        return memberCertChangeService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts) {
        certAutoGenService.certAutoGenerateImg(shId, certId, memberCerts);
    }

    @Override
    public void deleteMemberCertsByCertNo(Integer certId, String certNo) {
        memberCertService.deleteMemberCertsByCertNo(certId, certNo);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhyFormField> getStaticFields(Integer shId, Integer certId) {
        return certTemplateService.getStaticFields(shId, certId);
    }

    @Override
    public Map<String, Object> getMemberCerts(Integer shId, Long companyId, Integer certType, Long userId, String certName, Integer page, Integer size) {
        return memberCertQueryService.getMemberCerts(shId, companyId, certType, userId, certName, page, size);
    }

    @Override
    public Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo) {
        return memberCertQueryService.searchMemberCerts(certSearchBo);
    }

    @Override
    public Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText) {
        return memberCertQueryService.getAuditList(shId, certType, page, size, auditStatus, searchText);
    }

    @Override
    public List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId) {
        return memberCertService.getMcByUserIdAndCertId(userId, certId);
    }

    @Override
    public List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId, Integer shId) {
        return memberCertService.getMcByUserIdAndCertId(userId, certId, shId);
    }

    @Override
    public String getCertLevelByUserIdAndCertId(Long userId, Integer certId) {
        return memberCertService.getCertLevelByUserIdAndCertId(userId, certId);
    }

    @Override
    public List<ZpCert> getCertWithLevelByShId(Integer shId) {
        return certTemplateService.getCertWithLevelByShId(shId);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        return certTemplateService.getTitleMapByIds(ids, shId);
    }

    @Override
    public List<ZpCert> getNeedNoticeCert(Integer shId, int certType) {
        return certTemplateService.getNeedNoticeCert(shId, certType);
    }

    @Override
    public List<ZpMemberCert> getExpiredCert(List<Integer> certIds, Date expireTime) {
        return memberCertService.getExpiredCert(certIds, expireTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchCreateCertResultBo batchCreateMemberCert(Integer shId, boolean isOffer, boolean isExpert) {
        return memberCertService.batchCreateMemberCert(shId, isOffer, isExpert);
    }

    @Override
    public void batchGenMcQrCode(Integer shId, List<ZpMemberCert> memberCerts) {
        memberCertService.batchGenMcQrCode(shId, memberCerts);
    }

    @Override
    public void batchGenQrCode(Integer shId, List<BatchCreateCertBo> memberCerts) {
        memberCertService.batchGenQrCode(shId, memberCerts);
    }

    @Override
    public List<ZpMemberCert> batchCreateCert(Integer shId, Integer certId, List<BatchCreateCertBo> batchCreateCertBos) {
        return memberCertService.batchCreateCert(shId, certId, batchCreateCertBos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncMemberExpireTime(Integer shId, Integer certId) {
        memberCertService.syncMemberExpireTime(shId, certId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMemberCerts(Integer shId, List<Long> ids) {
        memberCertService.deleteMemberCerts(shId, ids);
    }

    @Override
    public void addApplyRecord(Integer shId, Long mcId, Long userId, Integer addressId, Integer payId) {
        certApplyService.addApplyRecord(shId, mcId, userId, addressId, payId);
    }

    @Override
    public void updateApplyEffective(Integer shId, Integer payId, boolean effective) {
        certApplyService.updateApplyEffective(shId, payId, effective);
    }

    @Override
    public void deleteApplyRecord(Integer shId, Integer payId) {
        certApplyService.deleteApplyRecord(shId, payId);
    }

    @Override
    public Map<String, Object> getApplyRecordsByShId(Integer shId, Integer page, Integer size) {
        return certApplyService.getApplyRecordsByShId(shId, page, size);
    }

    @Override
    public void updateExpressNo(Long applyId, String expressNo, Integer shId) {
        certApplyService.updateExpressNo(applyId, expressNo, shId);
    }

    @Override
    public List<XhyCertApply> getApplyRecordsByMcId(Integer shId, Long userId, Long mcId) {
        return certApplyService.getApplyRecordsByMcId(shId, userId, mcId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getCertPdf(Integer shId, Long memberCertId) {
        return memberCertImportExportService.getCertPdf(shId, memberCertId);
    }

    @Override
    public Integer getSelfPageIds(Integer shId, Integer certId, Long memberCertId) {
        return certTemplateService.getSelfPageIds(shId, certId, memberCertId);
    }

    @Override
    public void memberCertOnline(Long memberCertId, Integer shId) {
        memberCertService.memberCertOnline(memberCertId, shId);
    }

    /**
     * 根据证书类型批量出证
     * @param shId 协会id
     * @param certId 证书类型id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAutoGenerateImg(Integer shId, Integer certId) {
        certAutoGenService.certAutoGenerateImg(shId, certId);
    }

    /**
     * 根据证书id批量出证
     * @param shId 协会id
     * @param certId 证书类型id
     * @param memberCertIds 证书id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAutoGenerateImgById(Integer shId, Integer certId, List<Long> memberCertIds) {
        certAutoGenService.certAutoGenerateImgById(shId, certId, memberCertIds);
    }

    @Override
    public void certImgTaskComplete(Integer certId, Integer recordId) {
        certAutoGenService.certImgTaskComplete(certId, recordId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAutoCertImg(MemberCertImgDto dto) {
        certAutoGenService.saveAutoCertImg(dto);
    }

    @Override
    public Map<String, Object> certAutoGenerateRecord(Integer shId, Integer page, Integer size) {
        return certAutoGenService.certAutoGenerateRecord(shId, page, size);
    }

    /**
     * 根据字段名批量更新证书内容
     *
     * @param shId
     * @param ids
     * @param fieldName
     * @param fieldValue
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateCertFields(Integer shId, List<Long> ids, String fieldName, String fieldValue) {
        return memberCertService.batchUpdateCertFields(shId, ids, fieldName, fieldValue);
    }

    @Override
    public List<ZpMemberCert> getMemberCertByIds(List<Long> ids, Integer shId) {
        return memberCertService.getMemberCertByIds(ids, shId);
    }

    @Override
    public void offlineCertByExpired(Integer shId) {
        memberCertService.offlineCertByExpired(shId);
    }

    @Override
    public XhyCertAutoGenRecord getCertGenTodoRecord(Integer taskSource) {
        return certAutoGenService.getCertGenTodoRecord(taskSource);
    }

    @Override
    public void updateCertGenRecord(XhyCertAutoGenRecord certGenRecord) {
        certAutoGenService.updateCertGenRecord(certGenRecord);
    }

    @Override
    public List<FormFieldBo> showCertFields(Integer shId, Integer certId, Integer location) {
        return certTemplateService.showCertFields(shId, certId, location);
    }

    @Override
    public List<SearchFieldVo> searchDirectoryFields(Integer shId, Integer certId) {
        return certTemplateService.searchDirectoryFields(shId, certId);
    }

    @Override
    public void updateCertDirectoryShow(Integer certId, Integer shId) {
        certTemplateService.updateCertDirectoryShow(certId, shId);
    }

    @Override
    public List<ZpCert> getDirectoryShowCert(Integer shId, Integer type) {
        return certTemplateService.getDirectoryShowCert(shId, type);
    }

    @Override
    public void updateCertSearchShow(Integer shId, Integer certId) {
        certTemplateService.updateCertSearchShow(shId, certId);
    }

    @Override
    public List<ZpCert> getQueryableCertByClassification(Integer shId, Integer classificationId) {
        return certTemplateService.getQueryableCertByClassification(shId, classificationId);
    }

    @Override
    public List<ZpCert> getQueryableCertByShId(Integer shId, Integer type, String keyword) {
        return certTemplateService.getQueryableCertByShId(shId, type, keyword);
    }

    @Override
    public void checkCertQueryable(Integer shId, Integer certId) {
        certTemplateService.checkCertQueryable(shId, certId);
    }

    /**
     * 获取有效的用户证书
     */
    @Override
    public List<ZpMemberCert> getEffectiveMemberCert(Integer certId, Long userId) {
        return memberCertService.getEffectiveMemberCertByUserId(certId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchGenNo(Integer certId, List<Long> mcIds, Integer shId) {
        memberCertService.batchGenNo(certId, mcIds, shId);
    }

    @Override
    public Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size) {
        return memberCertQueryService.searchCertByCondition(shId, conditions, certId, page, size);
    }

    @Override
    public Map<String, Object> searchByClassification(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, Integer certId) {
        return memberCertQueryService.searchByClassification(shId, conditions, subjectId, page, size, certId);
    }

    @Override
    public Map<String, Object> searchCertByConditionReturnFields(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, boolean canAllEmpty) {
        return memberCertQueryService.searchCertByConditionReturnFields(shId, conditions, subjectId, page, size, canAllEmpty);
    }

    @Override
    public List<RegionInfo> getRegionForCertMap(Integer shId, Integer certId) {
        return memberCertService.getRegionForCertMap(shId, certId);
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(8);
    }
}
