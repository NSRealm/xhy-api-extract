package com.shy.db.service;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.CertLevelInfo;
import com.shy.common.dto.MemberCertImgDto;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.RegionInfo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.vo.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/8
 */
public interface CertService extends OrderTitleService {

    List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword);

    List<ZpCert> getCertWithPageImg(Integer shId, Integer type);

    List<ZpMemberCert> getMemberCertsByIds(Integer shId, List<Long> mcIds, List<Long> hiddenMemberCert);

    void insertCert(ZpCert cert);

    Map<String, Object> judgeCertIsRedundant(Integer shId, Integer certId, String idCard, String companyName, Long memberCertId);

    void updateCert(ZpCert cert);

    void deleteCert(Integer certId, Integer shId);

    CertWithFields getPermitList(Integer certId, Boolean onlyShow);

    /**
     * 按协会查询证书模板许可字段；shId 非空时只允许本协会模板。
     */
    CertWithFields getPermitList(Integer certId, Integer shId, Boolean onlyShow);

    ZpMemberCert createMemberCert(MemberCertDto certDto, boolean operateByAdmin) throws IllegalAccessException;

    CertDetail getCertDetail(Long memberCertId, Long myUserId, boolean hiddenField);

    /**
     * 按租户查询会员证书详情；shId 非空时只返回属于该租户的证书。
     */
    CertDetail getCertDetail(Long memberCertId, Integer shId, Long myUserId, boolean hiddenField);

    List<ZpCertPage> findByCertId(Integer shId, Integer certId, Boolean withContent);

    List<ZpCertPageContent> findContentByCertId(Integer shId, Integer certId);

    List<ZpCertPageContent> findContentByPageId(Integer shId, Integer pageId);

    Map<String, Object> getNoticeList(Integer shId, Date endTime, Boolean expired, Integer page, Integer size,
                                      Integer levelId, String keyword, Integer type);

    Long updateMemberCert(MemberCertDto memberCert, Boolean operateByAdmin, Long userId);

    int getExpiredCount(Integer shId);

    int getExpiredCount(Integer shId, Integer branchId);

    void deleteMemberCertById(Integer shId, Long id, boolean operateByAdmin, Long requestUser);

    ZpCert getCertById(Integer certId);

    ZpCert getCertById(Integer certId, Boolean needContent);

    ZpCert getCertById(Integer certId, Long memberCertId, Boolean needContent, Boolean withMultPageIds, Integer shId);

    List<ZpMemberCert> getMemberCertsForWxCertCenter(Integer shId, String keyword, Integer classificationId, Integer page, Integer size, Integer certId);

    String genCertQrCode(Long memberCertId);

    /**
     * 按租户生成会员证书二维码；shId 非空时只允许本租户的会员证书。
     */
    String genCertQrCode(Long memberCertId, Integer shId);


    List<ZpMemberCert> getMemberCertsByCertId(Integer shId, Integer certId);

    void setQrCode(ZpMemberCert mc);

    String getCertExcel(Integer certId, Integer shId);

    /**
     * 证书导入预检：按前端选定的证书模板解析 Excel（不再按 sheet 名反查模板）。
     */
    Map<String, Object> importMemberCertPreview(MultipartFile file, Integer shId, Integer certId);

    void importExcelData(String importDataId, Integer shId);

    ZpCert getCertByName(Integer shId, String certName);


    Map<String, Object> getMemberCerts(Integer shId, Long memberId, Integer certType, Long userId, String certName, Integer page, Integer size);

    Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo);

    List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId);

    void saveCertImg(Long memberCertId, String certImg);

    Map<String, ZpMemberCert> getCertUniqueKeysFromDB(Integer shId, ZpCert cert, List<String> importKeys);

    void associateCertMobile(Integer shId, Long id, String mobile, String username);

    List<ZpCert> getEnableUploadCerts(Integer shId, Integer type);

    Map<String, Object> getMemberCertByUserId(Long userId, Long companyId, Integer certType, Integer page, Integer size, String certName, String certNo, String username, Integer certId, Boolean withField);

    /**
     * 个人会员证书查询 根据userId certIds
     * @param shId
     * @param userId
     * @param certIds
     * @param certNo
     * @param username
     * @return
     */
    List<ZpMemberCert> getMemberCertsByUserId(Integer shId, Long userId, List<Integer> certIds, String certNo,
                                              String username);

    Map<String, Object> getQrCode(Integer shId);


    Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText);

    List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId);

    /**
     * 管理端按租户查询用户证书，避免只凭 userId+certId 跨租户读取。
     */
    List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId, Integer shId);

    String getCertLevelByUserIdAndCertId(Long userId, Integer certId);

    List<ZpCert> getCertWithLevelByShId(Integer shId);

    void updateMemberCertImg(CertPermitResultDto result, Integer shId);

    void updateDefaultCert(DefaultCertVo defaultCertVo);

    DefaultCertVo getDefaultCert(Integer shId);

    Integer getLevelValueByName(Integer shId, String certLevel, Integer certId);

    /**
     * 根据证书id获取证书的所有等级
     *
     * @param shId   协会id
     * @param certId 证书id
     * @return 证书的所有等级
     */
    List<FormOption> getCertLevelsByCertId(Integer shId, Integer certId);

    /**
     * 编辑证书费用
     *
     * @param certFee
     */
    void updateCertFee(CertFee certFee, Integer shId);

    /**
     * 获取证书费用
     */
    BigDecimal getMemberCertFee(Long mcId);


    /**
     * 根据mcId获取证书记录
     */
    ZpMemberCert getMemberCertByMcId(Long mcId);

    /**
     * 导出证书
     */
    String exportMemberCert(Integer shId, Integer certId) throws IOException;


    void updatePermitLevels(CertPermitLevelUpdateVo certPermitLevelVo, Integer shId);

    Integer getCertLevelPageIds(Integer shId, Integer certId, String levelName);

    List<ZpCertPage> getCertLevelPage(Integer shId, Integer certId, String levelName);

    Map<String, Object> getCertMap(Integer shId, Integer certId, Integer page, Integer size, String keyword, Integer regionCode);

    void certAudit(Long changeId, Integer auditStatus, String remark);

    Map<String, Object> getAuditDetail(Long changeId, Integer shId);


    /**
     * 证书模板复制
     */
    void copyCert(Integer shId, Integer certId, String newCertName);

    List<SearchFieldVo> getSearchFields(Integer shId, Integer subjectId, Integer subjectType);

    Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId);

    List<Long> getHiddenMemberCert(Integer shId, Integer certId);

    String exportCertImage(CertSearchBo certSearchBo, Long taskId);

    /**
     * 批量删除会员证书图片
     *
     * @param shId   商会id
     * @param ids    会员证书ids
     * @param certId
     */
    void batchDeleteMemberCertImg(Integer shId, List<Long> ids, Long certId);

    /**
     * 批量通知接收人
     *
     * @param shId 商会id
     * @param ids  会员证书ids
     */
    void batchNoticeRecipients(Integer shId, List<Long> ids);

    Map<String, Long> getMcByIdCards(Integer shId, Integer certId, List<String> idCards);

    /**
     * 给证书设置最新审核记录的拒绝理由
     *
     * @param shId         商会id
     * @param memberCertId 证书id
     * @param certDetail   证书详情
     */
    void setRejectReason(Integer shId, Long memberCertId, CertWithPermitDto certDetail);

    void batchGenCertQrCode(Integer certId, Integer shId, String redisKey);

    List<ZpCert> getNeedNoticeCert(Integer shId, int certType);

    List<ZpMemberCert> getExpiredCert(List<Integer> certIds, Date expireTime);

    BatchCreateCertResultBo batchCreateMemberCert(Integer shId, boolean isOffer, boolean isExpert);

    void batchGenMcQrCode(Integer shId, List<ZpMemberCert> memberCerts);

    void batchGenQrCode(Integer shId, List<BatchCreateCertBo> memberCerts);

    List<ZpMemberCert> batchCreateCert(Integer shId, Integer certId, List<BatchCreateCertBo> batchCreateCertBos);

    void syncMemberExpireTime(Integer shId, Integer certId);

    void deleteMemberCerts(Integer shId, List<Long> ids);

    void addApplyRecord(Integer shId, Long mcId, Long userId, Integer addressId, Integer payId);

    void updateApplyEffective(Integer shId, Integer payId, boolean effective);

    void deleteApplyRecord(Integer shId, Integer payId);

    Map<String, Object> getApplyRecordsByShId(Integer shId, Integer page, Integer size);

    void updateExpressNo(Long applyId, String expressNo, Integer shId);

    List<XhyCertApply> getApplyRecordsByMcId(Integer shId, Long userId, Long mcId);

    String getCertPdf(Integer shId, Long memberCertId);

    Integer getSelfPageIds(Integer shId, Integer certId, Long memberCertId);

    void memberCertOnline(Long memberCertId, Integer shId);

    /**
     * 根据证书类型批量出证
     * @param shId 协会id
     * @param certId 证书类型id
     */
    void certAutoGenerateImg(Integer shId, Integer certId);

    /**
     * 根据证书id批量出证
     * @param shId 协会id
     * @param certId 证书类型id
     * @param memberCertIds 证书id
     */
    void certAutoGenerateImgById(Integer shId, Integer certId, List<Long> memberCertIds);

    void certImgTaskComplete(Integer certId, Integer recordId);

    void saveAutoCertImg(MemberCertImgDto dto);

    Map<String, Object> certAutoGenerateRecord(Integer shId, Integer page, Integer size);

    Map<Integer, ZpCert> getCertByIds(List<Integer> certIds);

    List<CertAuditVo> getApplySubject(Integer shId, List<Long> subjectIds);

    void certAutoGenerateImg(Integer shId, Integer certId, List<ZpMemberCert> memberCerts);

    /**
     * 根据证书编号删除证书
     * @param certId 证书模板id
     * @param certNo 证书编号
     * @return 动态字段结果
     */
    void deleteMemberCertsByCertNo(Integer certId, String certNo);

    List<XhyFormField> getStaticFields(Integer shId, Integer certId);

    List<ZpMemberCert> getMemberCertByConditionAndCertIds(Integer shId, List<Integer> certIds, List<SearchFieldVo> conditions, List<Long> hiddenMemberCert);

    /**
     * @param type 1 添加证书  2 编辑证书
     * @param mcId
     */
    List<XhyFormField> getCertAuditFields(Integer shId, Integer certId, Integer type, Long mcId);

    void batchOnlineMemberCert(Integer shId, List<Long> ids, Boolean online);

    void batchInvalidMemberCert(Integer shId, List<Long> ids, Boolean invalid);

    List<ZpMemberCert> getMemberCertsForAward(Integer shId, Integer certId);

    void updateExpireTime(Long mcId, Date endTime);

    void freeApply(ShipAddressCmd address, Long userId);

    List<ZpMemberCert> getMemberCertsByKeywords(Integer shId, Integer certId, String importFormat, List<String> keywords);

    CertLevelInfo getCertLevelInfo(Integer shId, Integer certId, String idCard);

    List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType);

    void batchAudit(List<Long> subjectIds, Integer auditStatus, String rejectReason, Long userId);

    Boolean batchUpdateCertFields(Integer shId, List<Long> ids, String fieldName, String fieldValue);

    List<ZpMemberCert> getMemberCertByIds(List<Long> ids, Integer shId);

    void offlineCertByExpired(Integer shId);

    XhyCertAutoGenRecord getCertGenTodoRecord(Integer taskSource);

    void updateCertGenRecord(XhyCertAutoGenRecord certGenRecord);

    List<FormFieldBo> showCertFields(Integer shId, Integer certId, Integer location);

    List<SearchFieldVo> searchDirectoryFields(Integer shId, Integer certId);

    void updateCertDirectoryShow(Integer certId, Integer shId);

    List<ZpCert> getDirectoryShowCert(Integer shId, Integer type);

    /**
     * 翻转「是否对外可查」开关（官网/小程序证书查询总闸，带 shId 校验归属）
     */
    void updateCertSearchShow(Integer shId, Integer certId);

    /**
     * 分类下「对外可查」的证书模板（必须带 shId，避免按分类 id 跨租户查询）
     */
    List<ZpCert> getQueryableCertByClassification(Integer shId, Integer classificationId);

    /**
     * 协会下「对外可查」的证书模板（条件同 getCertByShId，额外要求 search_show=1）
     */
    List<ZpCert> getQueryableCertByShId(Integer shId, Integer type, String keyword);

    /**
     * 校验证书模板是否对外开放查询（关闭「开启查询」时抛「该证书暂不支持查询」）
     */
    void checkCertQueryable(Integer shId, Integer certId);

    /**
     * 获取该用户有效的证书
     */
    List<ZpMemberCert> getEffectiveMemberCert(Integer certId, Long userId);

    void batchGenNo(Integer certId, List<Long> mcIds, Integer shId);

    Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size);

    /**
     * 根据默认字段搜索某个分类下的所有证书
     * @param shId shId
     * @param conditions 查询条件
     * @param subjectId 证书模板id
     * @return 动态字段结果
     */
    Map<String, Object> searchByClassification(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, Integer certId);

    /**
     * 动态搜索某个证书模板，返回动态字段结果
     *
     * @param shId        shId
     * @param conditions  查询条件
     * @param subjectId   证书模板id
     * @param canAllEmpty
     * @return 动态字段结果
     */
    Map<String, Object> searchCertByConditionReturnFields(Integer shId, List<SearchFieldVo> conditions, Long subjectId,
                                                          Integer page, Integer size, boolean canAllEmpty);

    List<RegionInfo> getRegionForCertMap(Integer shId, Integer certId);
}
