package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormOption;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpCertPage;
import com.shy.db.entity.ZpCertPageContent;
import com.shy.db.vo.CertMapVo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 证书模板域：模板定义、页面内容与权限字段。
 * <p>
 * 职责包括：模板 CRUD、模板页/内容管理、权限字段与静态字段、多模板规则、
 * 从会员/报名表单预填权限字段、证书分类与地图展示配置等。不含实例数据（见 {@link MemberCertService}）。
 */
public interface CertTemplateService {

    List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword);

    List<ZpCert> certList(Integer shId, Integer type, String keyword, Integer classificationId);

    List<ZpCert> getCertWithPageImg(Integer shId, Integer type);

    void insertCert(ZpCert cert);

    void updateCert(ZpCert cert);

    void deleteCert(Integer certId, Integer shId);

    ZpCert getCertByName(Integer shId, String certName);

    ZpCert getCertById(Integer certId);

    ZpCert getCertById(Integer certId, Boolean needContent);

    ZpCert getCertById(Integer certId, Integer shId, Boolean needContent);

    ZpCert getCertById(Integer certId, Long memberCertId, Boolean needContent, Boolean withMultPageIds, Integer shId);

    CertWithFields getPermitList(Integer certId, Boolean onlyShow);

    /**
     * 按租户获取证书字段配置；shId 非空时同时校验证书归属，公开链路传 null。
     */
    CertWithFields getPermitList(Integer certId, Integer shId, Boolean onlyShow);

    List<ZpCertPage> findByCertId(Integer shId, Integer certId, Boolean withContent);

    List<ZpCertPageContent> findContentByCertId(Integer shId, Integer certId);

    List<ZpCertPageContent> findContentByPageId(Integer shId, Integer pageId);

    void copyCert(Integer shId, Integer certId, String newCertName);

    List<SearchFieldVo> getSearchFields(Integer shId, Integer subjectId, Integer subjectType);

    /**
     * 分类下各模板「共有」的字段（按 fieldProperty 交集）。
     * 必须带 shId：分类 id 来自请求，单靠它会跨租户取到别家的模板与字段
     */
    Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId);

    Integer getLevelValueByName(Integer shId, String certLevel, Integer certId);

    List<FormOption> getCertLevelsByCertId(Integer shId, Integer certId);

    void updateCertFee(Integer certId, BigDecimal certFee, Map<String, BigDecimal> levelFees, Integer shId);

    void updatePermitLevels(Integer certId, Integer defaultPageId, Integer multiType, Map<String, Integer> levelPage, Integer shId);

    Integer getCertLevelPageIds(Integer shId, Integer certId, String levelName);

    List<ZpCertPage> getCertLevelPage(Integer shId, Integer certId, String levelName);

    Map<String, Object> getCertMap(Integer shId, Integer certId, Integer page, Integer size, String keyword, Integer regionCode);

    Map<Integer, ZpCert> getCertByIds(List<Integer> certIds);

    /**
     * 按 id 集合 + 租户查询证书模板，跨租户 id 由 SQL 直接过滤掉。
     */
    Map<Integer, ZpCert> getCertByIds(List<Integer> certIds, Integer shId);

    List<ZpCert> getNeedNoticeCert(Integer shId, int certType);

    List<ZpCert> getCertWithLevelByShId(Integer shId);

    List<ZpCert> getEnableUploadCerts(Integer shId, Integer type);

    List<XhyFormField> getStaticFields(Integer shId, Integer certId);

    List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType);

    void updateCertDirectoryShow(Integer certId, Integer shId);

    List<ZpCert> getDirectoryShowCert(Integer shId, Integer type);

    /**
     * 翻转「是否对外可查」开关（官网/小程序证书查询总闸）；只改标记，不清空已配的查询字段。
     * 必须带 shId：certId 来自请求，需校验模板归属，避免跨协会改开关
     */
    void updateCertSearchShow(Integer shId, Integer certId);

    /**
     * 分类下「对外可查」的证书模板（search_show=1，deleted=0）。
     * 必须带 shId：分类 id 来自请求，只靠 classification_id 会跨租户查出别家的模板
     */
    List<ZpCert> getQueryableCertByClassification(Integer shId, Integer classificationId);

    /**
     * 协会下「对外可查」的证书模板（search_show=1，deleted=0），条件同 {@link #getCertByShId}
     */
    List<ZpCert> getQueryableCertByShId(Integer shId, Integer type, String keyword);

    /**
     * 校验证书模板是否对外开放查询：关闭「开启查询」或模板不存在时抛业务异常「该证书暂不支持查询」。
     * 用于官网/小程序进入查询前取查询条件的接口，避免前端渲染出可填但查不到的表单
     */
    void checkCertQueryable(Integer shId, Integer certId);

    List<FormFieldBo> showCertFields(Integer shId, Integer certId, Integer location);

    List<Long> getShowFieldIds(Integer shId, Integer certId, Integer location);

    List<SearchFieldVo> searchDirectoryFields(Integer shId, Integer certId);

    Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId);

    Integer getSelfPageIds(Integer shId, Integer certId, Long memberCertId);

    XhyFormField getLevelPermitField(Integer certId, Integer shId);

    Integer getMultiTemplatePageIds(Integer shId, Integer multiType, Integer certId, Long memberCertId);

    CertWithFields fillPermitFromMemberForm(Integer certId, com.shy.common.dto.MemberFormInfo memberFormInfo);

    /**
     * 按租户填充会员信息；shId 非空时同时校验证书归属，公开链路传 null。
     */
    CertWithFields fillPermitFromMemberForm(Integer certId, Integer shId, com.shy.common.dto.MemberFormInfo memberFormInfo);

    /**
     * 解析发证日期（发放证书时写死的「发证日期」，即证书上的颁发时间）。
     * <p>
     * 取值顺序：① 模板「发证日期」字段默认值 → ② 主体起始时间（会员证＝会员入会时间，任职证＝任职开始时间）
     * → ③ 发证当天。所有发证链路（入会自动发证、批量生成、专家发证）统一走这里，避免各写一套条件。
     * 注意：发证日期只在发证动作发生时确定，重跑批量生成、会员资料变更都不应改写。
     *
     * @param certFields       证书模板字段列表（用于取发证日期字段的默认值），可为空
     * @param subjectStartTime 主体起始时间，可为空（如专家证无起始时间）
     * @param now              发证当天，为空时取当前时间
     * @return 发证日期（精确到天）
     */
    Date resolveAwardDate(List<FormFieldBo> certFields, Date subjectStartTime, Date now);
}
