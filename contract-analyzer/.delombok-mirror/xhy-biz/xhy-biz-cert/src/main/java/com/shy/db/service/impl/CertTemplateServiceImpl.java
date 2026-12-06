package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.MultiTypeRuleBo;
import com.shy.db.dao.XhyCertAuditMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpCertPageContentMapper;
import com.shy.db.dao.ZpCertPageMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.enums.CertMultiTypeEnum;
import com.shy.db.multiTemplateRule.MultiTypeRuleFactory;
import com.shy.db.multiTemplateRule.MultiTypeRuleStrategy;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.*;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.CertTemplateService;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.FormService;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.spi.practitioner.PractitionerReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CertMapVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;
import static java.util.stream.Collectors.groupingBy;

@Service
public class CertTemplateServiceImpl implements CertTemplateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CertTemplateServiceImpl.class);
    /**
     * 个人证书可选特殊字段（新建模板不自动带上，可在证书设置中勾选）
     */
    private static final Set<String> PERSONAL_CERT_OPTIONAL_PACKAGE_FIELDS = Stream.of("feeNames", "packageClassHours", "packageStudyCredit", "packageCourses", "totalClassHours", "classHourYear", "classHourType", "projectName", "finishCompany", "finishUsers", "declareResult", "examFinishTime", "examScore").collect(Collectors.toSet());
    /**
     * 单位证书可选特殊字段（新建模板不自动带上，可在证书设置中勾选）
     */
    private static final Set<String> COMPANY_CERT_OPTIONAL_PACKAGE_FIELDS = Stream.of("projectName", "finishCompany", "finishUsers", "declareResult", "practitionerTypeName", "examFinishTime", "examScore").collect(Collectors.toSet());
    /**
     * 从业机构类型名称字段 property（单位证书可选特殊字段）
     */
    private static final String PRACTITIONER_TYPE_NAME_FIELD = "practitionerTypeName";
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpCertPageMapper certPageMapper;
    @Resource
    private ZpCertPageContentMapper certPageContentMapper;
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private XhyCertAuditMapper certAuditMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private CertAuditService certAuditService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private MultiTypeRuleFactory multiTypeRuleFactory;
    @Resource
    private ChamberReadSpi chamberReadSpi;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Resource
    private PractitionerReadSpi practitionerReadSpi;
    @Value("${cert.max.page}")
    private Integer maxCertPage;

    @Override
    public List<ZpCert> getCertByShId(Integer shId, Integer type, String keyword) {
        return certList(shId, type, keyword, null);
    }

    @Override
    public List<ZpCert> certList(Integer shId, Integer type, String keyword, Integer classificationId) {
        ZPExample example = new ZPExample(ZpCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("certName", "%" + keyword + "%");
        }
        if (classificationId != null) {
            criteria.andEqualTo("classificationId", classificationId);
        }
        example.setOrderByClause("create_time desc");
        return certMapper.selectByExample(example);
    }

    @Override
    public List<ZpCert> getCertWithPageImg(Integer shId, Integer type) {
        List<ZpCert> certList = getCertByShId(shId, type, null);
        if (certList.isEmpty()) {
            return null;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        List<ZpCertPage> pages = getCertPages(certIds, shId);
        if (pages.isEmpty()) {
            return null;
        }
        List<Integer> certIdsWithPageImg = pages.stream().filter(e -> e.getSortOrder() == 1 && StringUtils.isNotBlank(e.getTemplateUrl())).map(ZpCertPage::getCertId).collect(Collectors.toList());
        return certList.stream().filter(e -> certIdsWithPageImg.contains(e.getId())).collect(Collectors.toList());
    }

    @Override
    public void insertCert(ZpCert cert) {
        ZpCert exist = getCertByName(cert.getShId(), cert.getCertName());
        if (exist != null) {
            throw new ValidateException("证书名称已存在！");
        }
        if (cert.getPages() != null && cert.getPages().size() > maxCertPage) {
            throw new ValidateException("证书最多不能超过10页！");
        }
        Date now = new Date();
        SubjectEnum subjectEnum = cert.getType() == 1 ? SubjectEnum.CERT_COMPANY : SubjectEnum.CERT_PERSONAL;
        cert.setFormId(formService.initForm(cert.getShId(), subjectEnum, 1));
        removeOptionalFieldsFromNewCertTemplate(cert, subjectEnum);
        cert.setCreateTime(now);
        cert.setUpdateTime(now);
        certMapper.insertSelective(cert);
        dynamicFieldShowService.initShowField(cert.getShId(), cert.getFormId());
        if (cert.getPages() != null && !cert.getPages().isEmpty()) {
            for (int i = 0; i < cert.getPages().size(); i++) {
                ZpCertPage certPage = cert.getPages().get(i);
                certPage.setCertId(cert.getId());
                certPage.setShId(cert.getShId());
                certPage.setSortOrder(i + 1);
                certPageMapper.insertSelective(certPage);
                addCertPageContent(certPage);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCert(ZpCert cert) {
        ZpCert exist = getCertByName(cert.getShId(), cert.getCertName());
        if (exist != null && !exist.getId().equals(cert.getId())) {
            throw new ValidateException("修改失败，证书名称重复！");
        }
        // 先按主键 + 租户查回，跨租户 certId 直接查不到；后续页面操作也只作用于当前租户
        exist = getCertById(cert.getId(), cert.getShId(), false);
        if (exist == null) {
            throw new ValidateException("未找到证书模板！");
        }
        if (!exist.getIsOnlyOne().equals(cert.getIsOnlyOne())) {
            checkCertExistOnlyOne(cert);
        }
        cert.setUpdateTime(new Date());
        certMapper.updateWithNull(cert);
        if (CollUtil.isEmpty(cert.getPages())) {
            certPageMapper.deletePages(cert.getId(), cert.getShId(), null);
        } else {
            List<Integer> needIds = cert.getPages().stream().map(ZpCertPage::getId).filter(Objects::nonNull).collect(Collectors.toList());
            certPageMapper.deletePages(cert.getId(), cert.getShId(), StringUtils.join(needIds, ","));
            for (int i = 0; i < cert.getPages().size(); i++) {
                ZpCertPage certPage = cert.getPages().get(i);
                certPage.setCertId(cert.getId());
                certPage.setShId(cert.getShId());
                certPage.setSortOrder(i + 1);
                if (certPage.getId() == null) {
                    certPageMapper.insertSelective(certPage);
                } else {
                    // 页面 id 来自请求体，更新时同样带 shId，避免按 id 改到其它协会的页面
                    ZPExample pageExample = new ZPExample(ZpCertPage.class);
                    pageExample.and().andEqualTo("id", certPage.getId()).andEqualTo("shId", cert.getShId());
                    int rows = certPageMapper.updateByExampleSelective(certPage, pageExample);
                    if (rows == 0) {
                        throw new ValidateException("证书页面不存在！");
                    }
                }
                addCertPageContent(certPage);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCert(Integer certId, Integer shId) {
        ZpCert cert = getCertById(certId, shId, false);
        if (cert == null) {
            throw new ValidateException("未找到证书模板！");
        }
        ZpMemberCert memberCert = getMemberCertByCertId(certId);
        if (memberCert != null) {
            throw new ValidateException("当前有{}持有此证书，无法删除！", cert.getType() == 1 ? "单位" : "人员");
        }
        // 证书已按主键 + 租户查回，删除直接走主键；只写变更字段，避免整行覆盖
        ZpCert update = new ZpCert();
        update.setId(certId);
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        certMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public ZpCert getCertByName(Integer shId, String certName) {
        ZPExample example = new ZPExample(ZpCert.class);
        example.or().andEqualTo("shId", shId).andEqualTo("certName", certName).andEqualTo("deleted", 0);
        return certMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpCert getCertById(Integer certId) {
        return getCertById(certId, false);
    }

    @Override
    public ZpCert getCertById(Integer certId, Boolean needContent) {
        return fillCertContent(certMapper.selectByPrimaryKey(certId), needContent);
    }

    @Override
    public ZpCert getCertById(Integer certId, Integer shId, Boolean needContent) {
        // 主键 + 租户一次查回，跨租户 certId 直接查不到
        return fillCertContent(certMapper.selectByPrimaryKeyWithTenant(certId, shId), needContent);
    }

    private ZpCert fillCertContent(ZpCert cert, Boolean needContent) {
        if (cert != null && Boolean.TRUE.equals(needContent)) {
            List<ZpCertPage> certPages = findByCertId(cert.getShId(), cert.getId(), true);
            cert.setPages(certPages);
            if (cert.getMultiTemplate() && cert.getDefaultPageId() != null) {
                Map<Integer, String> certNameMap = certPages.stream().filter(e -> e.getPageName() != null).collect(Collectors.toMap(ZpCertPage::getId, ZpCertPage::getPageName));
                cert.setDefaultPageName(certNameMap.get(cert.getDefaultPageId()));
            }
        }
        return cert;
    }

    @Override
    public ZpCert getCertById(Integer certId, Long memberCertId, Boolean needContent, Boolean withMultPageIds, Integer shId) {
        ZpCert cert = getCertById(certId, shId, needContent);
        if (cert != null && Boolean.TRUE.equals(withMultPageIds) && Boolean.TRUE.equals(cert.getMultiTemplate())) {
            cert.setMultPageIds(getMultiTemplatePageIds(cert.getShId(), cert.getMultiType(), certId, memberCertId));
        }
        return cert;
    }

    @Override
    public Integer getMultiTemplatePageIds(Integer shId, Integer multiType, Integer certId, Long memberCertId) {
        CertMultiTypeEnum multiTypeEnum = CertMultiTypeEnum.getType(multiType);
        if (multiTypeEnum == null) {
            return null;
        }
        MultiTypeRuleStrategy multiTypeRuleStrategy = multiTypeRuleFactory.getByType(multiTypeEnum);
        if (multiTypeRuleStrategy == null) {
            return null;
        }
        MultiTypeRuleBo ruleBo = new MultiTypeRuleBo();
        ruleBo.setCertId(certId);
        ruleBo.setShId(shId);
        ruleBo.setMemberCertId(memberCertId);
        return multiTypeRuleStrategy.getPageIds(ruleBo);
    }

    @Override
    public CertWithFields getPermitList(Integer certId, Boolean onlyShow) {
        return getPermitList(certId, null, onlyShow);
    }

    @Override
    public CertWithFields getPermitList(Integer certId, Integer shId, Boolean onlyShow) {
        ZpCert cert = shId == null ? certMapper.selectByPrimaryKey(certId) : certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "证书模板不存在");
        List<XhyFormField> fieldList = formService.getFields(cert.getShId(), cert.getFormId(), onlyShow);
        List<FormFieldBo> permitList = fieldList.stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, fieldBo);
            return fieldBo;
        }).collect(Collectors.toList());
        CertWithFields certWithPermitDto = new CertWithFields();
        certWithPermitDto.setFields(permitList);
        certWithPermitDto.setCertId(certId);
        certWithPermitDto.setFormId(cert.getFormId());
        certWithPermitDto.setShId(cert.getShId());
        certWithPermitDto.setCertName(cert.getCertName());
        certWithPermitDto.setCertType(cert.getType());
        certWithPermitDto.setIsOnlyOne(cert.getIsOnlyOne());
        certWithPermitDto.setMultiType(cert.getMultiType());
        certWithPermitDto.setValidPeriod(cert.getValidPeriod());
        if (Boolean.TRUE.equals(cert.getMultiTemplate())) {
            certWithPermitDto.setMultPageIds(getMultiTemplatePageIds(cert.getShId(), cert.getMultiType(), cert.getId(), null));
        }
        return certWithPermitDto;
    }

    @Override
    public List<ZpCertPage> findByCertId(Integer shId, Integer certId, Boolean withContent) {
        ZPExample example = new ZPExample(ZpCertPage.class);
        example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order ");
        List<ZpCertPage> pages = certPageMapper.selectByExample(example);
        if (withContent && pages != null && !pages.isEmpty()) {
            List<ZpCertPageContent> pageContents = findContentByCertId(shId, certId);
            if (pageContents != null && !pageContents.isEmpty()) {
                Map<Integer, List<ZpCertPageContent>> contentMap = pageContents.stream().collect(groupingBy(ZpCertPageContent::getPageId));
                for (ZpCertPage page : pages) {
                    if (contentMap.containsKey(page.getId())) {
                        page.setCertPageContentList(contentMap.get(page.getId()));
                    }
                }
            }
        }
        return pages;
    }

    @Override
    public List<ZpCertPageContent> findContentByCertId(Integer shId, Integer certId) {
        ZPExample example = new ZPExample(ZpCertPageContent.class);
        example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return certPageContentMapper.selectByExample(example);
    }

    @Override
    public List<ZpCertPageContent> findContentByPageId(Integer shId, Integer pageId) {
        ZPExample example = new ZPExample(ZpCertPageContent.class);
        example.and().andEqualTo("pageId", pageId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return certPageContentMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyCert(Integer shId, Integer certId, String newCertName) {
        ZpCert exist = getCertByName(shId, newCertName);
        if (exist != null) {
            throw new ValidateException("证书名称已存在！");
        }
        Date now = new Date();
        ZpCert certDetail = getCertById(certId, shId, true);
        if (certDetail == null) {
            throw new ValidateException("复制失败！原证书数据异常！");
        }
        ZpCert copyCert = new ZpCert();
        BeanUtils.copyProperties(certDetail, copyCert);
        copyCert.setId(null);
        // 以当前上下文租户为准，不沿用源对象里的 shId
        copyCert.setShId(shId);
        copyCert.setFormId(formService.copyForm(certDetail.getFormId(), newCertName));
        copyCert.setCertName(newCertName);
        copyCert.setCreateTime(now);
        copyCert.setUpdateTime(now);
        certMapper.insertUseGeneratedKeys(copyCert);
        List<ZpCertPage> oldPages = certDetail.getPages();
        if (oldPages != null && !oldPages.isEmpty()) {
            insertPageAndContent(copyCert.getId(), oldPages, now);
        }
    }

    @Override
    public List<SearchFieldVo> getSearchFields(Integer shId, Integer subjectId, Integer subjectType) {
        if (subjectType == SubjectEnum.CLASSIFICATION.getSubjectType()) {
            Map<String, XhyFormField> result = getIntersectionFieldMap(shId, subjectId);
            AssertUtils.error(result.isEmpty(), "该分类下的证书未找到共同的默认字段，无法配置查询条件！");
            return result.entrySet().stream().map(e -> {
                XhyFormField formField = e.getValue();
                if (!FormFieldTypeEnum.canSearch(formField.getParamType()) || FormFieldTypeEnum.SELECT.getCode().equals(formField.getParamType())) {
                    return null;
                }
                SearchFieldVo fieldVo = new SearchFieldVo();
                fieldVo.setFieldName(formField.getFieldName());
                fieldVo.setParamType(formField.getParamType());
                fieldVo.setFieldId(StaticFieldPool.getIdByFieldProperty(e.getKey()));
                fieldVo.setCanVague(FormFieldTypeEnum.canVague(formField.getParamType()));
                return fieldVo;
            }).filter(Objects::nonNull).collect(Collectors.toList());
        }
        ZpCert cert = certMapper.selectByPrimaryKey(subjectId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        List<XhyFormField> permitList = formService.getFields(cert.getShId(), cert.getFormId(), false);
        return permitList.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType())).map(e -> {
            SearchFieldVo fieldVo = new SearchFieldVo();
            fieldVo.fromField(e.trans2Bo());
            return fieldVo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, XhyFormField> getIntersectionFieldMap(Integer shId, Integer classificationId) {
        List<XhyFormField> classificationFields = getClassificationFields(shId, classificationId);
        Map<Long, List<String>> formPropertyMap = classificationFields.stream().filter(e -> CERT_PROPERTY_ID_MAP.containsKey(e.getFieldProperty())).collect(groupingBy(XhyFormField::getFormId, Collectors.mapping(XhyFormField::getFieldProperty, Collectors.toList())));
        List<List<String>> groupFields = new ArrayList<>(formPropertyMap.values());
        List<String> result = groupFields.get(0);
        for (List<String> groupField : groupFields) {
            result = (List<String>) CollUtil.intersection(result, groupField);
        }
        Map<String, XhyFormField> propertyMap = classificationFields.stream().filter(e -> CERT_PROPERTY_ID_MAP.containsKey(e.getFieldProperty())).collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e, (a, b) -> a));
        return result.stream().collect(Collectors.toMap(e -> e, propertyMap::get));
    }

    @Override
    public Integer getLevelValueByName(Integer shId, String certLevel, Integer certId) {
        XhyFormField levelPermit = getLevelPermitField(certId, shId);
        if (levelPermit == null || levelPermit.getOption() == null) {
            return 0;
        }
        FormOption formOption = levelPermit.getOption().stream().filter(e -> certLevel.equals(e.getT())).findAny().orElse(null);
        return formOption == null ? 0 : formOption.getV().intValue();
    }

    @Override
    public List<FormOption> getCertLevelsByCertId(Integer shId, Integer certId) {
        XhyFormField levelPermit = getLevelPermitField(certId, shId);
        if (levelPermit == null) {
            return new ArrayList<>(0);
        }
        return levelPermit.getOption();
    }

    @Override
    public void updateCertFee(Integer certId, BigDecimal certFee, Map<String, BigDecimal> levelFees, Integer shId) {
        ZpCert cert = new ZpCert();
        Date date = new Date();
        cert.setCertFee(certFee);
        cert.setUpdateTime(date);
        // 更新条件带 shId，跨租户 certId 直接更新不到
        ZPExample example = new ZPExample(ZpCert.class);
        example.and().andEqualTo("id", certId).andEqualTo("shId", shId);
        int rows = certMapper.updateByExampleSelective(cert, example);
        AssertUtils.error(rows == 0, "未找到证书模板！");
        if (levelFees == null || levelFees.isEmpty()) {
            return;
        }
        XhyFormField levelPermit = getLevelPermitField(certId, shId);
        if (levelPermit == null || levelPermit.getOption() == null) {
            return;
        }
        levelPermit.getOption().forEach(e -> e.setF(levelFees.get(e.getT())));
        formService.updateField(levelPermit);
    }

    @Override
    public void updatePermitLevels(Integer certId, Integer defaultPageId, Integer multiType, Map<String, Integer> levelPage, Integer shId) {
        ZpCert cert = new ZpCert();
        cert.setDefaultPageId(defaultPageId);
        cert.setMultiType(multiType);
        // 更新条件带 shId，跨租户 certId 直接更新不到
        ZPExample example = new ZPExample(ZpCert.class);
        example.and().andEqualTo("id", certId).andEqualTo("shId", shId);
        int rows = certMapper.updateByExampleSelective(cert, example);
        AssertUtils.error(rows == 0, "未找到证书模板！");
        if (CollUtil.isEmpty(levelPage)) {
            return;
        }
        XhyFormField levelPermit = getLevelPermitField(certId, shId);
        levelPermit.getOption().forEach(e -> e.setPage(levelPage.get(e.getT())));
        formService.updateField(levelPermit);
    }

    @Override
    public Integer getCertLevelPageIds(Integer shId, Integer certId, String levelName) {
        // shId 非空时按 id + 租户取证书；截图/公开链路传 null，仍以证书自身归属为准
        ZpCert cert = shId == null ? getCertById(certId) : getCertById(certId, shId, false);
        if (cert == null) {
            return null;
        }
        shId = cert.getShId();
        XhyFormField levelPermit = getLevelPermitField(certId, cert.getShId());
        Integer levelPage = null;
        if (levelName == null && levelPermit != null) {
            levelName = levelPermit.getDefaultValue();
        }
        if (StringUtils.isNotBlank(levelName)) {
            if (levelPermit == null || levelPermit.getOption() == null) {
                return null;
            }
            String finalLevelName = levelName;
            FormOption option = levelPermit.getOption().stream().filter(x -> x.getT().equals(finalLevelName)).findAny().orElse(null);
            levelPage = option == null ? null : option.getPage();
        }
        if (levelPage != null) {
            return levelPage;
        }
        Integer defaultPageId = cert.getDefaultPageId();
        if (defaultPageId == null || defaultPageId == 0) {
            List<ZpCertPage> certPages = findByCertId(shId, certId, false);
            if (certPages.isEmpty()) {
                return null;
            }
            return certPages.get(0).getId();
        }
        return defaultPageId;
    }

    @Override
    public List<ZpCertPage> getCertLevelPage(Integer shId, Integer certId, String levelName) {
        // 同 getCertLevelPageIds：shId 非空时先按租户校验证书归属
        ZpCert cert = shId == null ? getCertById(certId) : getCertById(certId, shId, false);
        if (cert == null) {
            return Collections.emptyList();
        }
        shId = cert.getShId();
        Integer pageId = getCertLevelPageIds(shId, certId, levelName);
        if (pageId != null) {
            ZpCertPage certPage = certPageMapper.selectByPrimaryKey(pageId);
            List<ZpCertPageContent> pageContents = findContentByCertId(shId, certId);
            Map<Integer, List<ZpCertPageContent>> contentMap = pageContents.stream().collect(groupingBy(ZpCertPageContent::getPageId));
            certPage.setCertPageContentList(contentMap.get(certPage.getId()));
            return Collections.singletonList(certPage);
        }
        return findByCertId(shId, certId, true);
    }

    @Override
    public Map<String, Object> getCertMap(Integer shId, Integer certId, Integer page, Integer size, String keyword, Integer regionCode) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        if (cert.getShId() != 0 && !cert.getShId().equals(shId)) {
            throw new ValidateException("参数错误！");
        }
        if (cert.getType() != 1) {
            throw new ValidateException("证书类型错误！");
        }
        PageHelper.startPage(page, size);
        if (keyword != null) {
            keyword = keyword.replaceAll("\\s+", "");
            if (StringUtils.isNotBlank(keyword)) {
                keyword = "%" + keyword + "%";
            }
        }
        String regionCodeStr = null;
        if (regionCode != null) {
            regionCodeStr = regionCode.toString();
            if (regionCodeStr.endsWith("0000")) {
                regionCodeStr = regionCodeStr.substring(0, 2).concat("%");
            } else if (regionCodeStr.endsWith("00")) {
                regionCodeStr = regionCodeStr.substring(0, 4).concat("%");
            }
        }
        List<CertMapVo> certMap = memberCertMapper.getCertMap(shId, certId, keyword, regionCodeStr);
        if (!certMap.isEmpty()) {
            certMap = certMap.stream().filter(e -> e.getLatitude() != null && e.getLongitude() != null && StringUtils.isNotBlank(e.getLongitude()) && StringUtils.isNotBlank(e.getLatitude())).collect(Collectors.toList());
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(certMap).getTotal()));
        map.put("list", certMap);
        return map;
    }

    @Override
    public Map<Integer, ZpCert> getCertByIds(List<Integer> certIds) {
        if (CollUtil.isEmpty(certIds)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpCert.class);
        example.or().andIn("id", certIds).andEqualTo("deleted", 0);
        List<ZpCert> certs = certMapper.selectByExample(example);
        return certs.stream().collect(Collectors.toMap(ZpCert::getId, e -> e));
    }

    @Override
    public Map<Integer, ZpCert> getCertByIds(List<Integer> certIds, Integer shId) {
        if (CollUtil.isEmpty(certIds) || shId == null) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpCert.class);
        example.or().andIn("id", certIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<ZpCert> certs = certMapper.selectByExample(example);
        return certs.stream().collect(Collectors.toMap(ZpCert::getId, e -> e));
    }

    @Override
    public List<ZpCert> getNeedNoticeCert(Integer shId, int certType) {
        ZPExample example = new ZPExample(ZpCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", certType).andEqualTo("expiredNotice", 1);
        return certMapper.selectByExample(example);
    }

    @Override
    public List<ZpCert> getCertWithLevelByShId(Integer shId) {
        List<ZpCert> certList = getCertByShId(shId, 2, null);
        if (certList.isEmpty()) {
            return null;
        }
        List<Long> formIds = certList.stream().map(ZpCert::getFormId).collect(Collectors.toList());
        List<XhyFormField> fieldList = formService.getFieldsByFormIds(shId, formIds, false);
        Set<Long> hasLevelFormIds = fieldList.stream().filter(e -> CERT_LEVEL.getFieldProperty().equals(e.getFieldProperty()) && CollUtil.isNotEmpty(e.getOption())).map(XhyFormField::getFormId).collect(Collectors.toSet());
        return certList.stream().filter(e -> hasLevelFormIds.contains(e.getFormId())).collect(Collectors.toList());
    }

    @Override
    public List<ZpCert> getEnableUploadCerts(Integer shId, Integer type) {
        List<XhyCertAudit> certAuditList = certAuditService.findByType(shId, 1);
        if (certAuditList.isEmpty()) {
            return null;
        }
        List<Integer> certIds = certAuditList.stream().map(XhyCertAudit::getCertId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", certIds);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        example.setOrderByClause("id desc");
        List<ZpCert> zpCerts = certMapper.selectByExample(example);
        zpCerts.forEach(e -> {
            if (e.getType() == 1) {
                e.setText(e.getCertName() + "(单位证书)");
            } else {
                e.setText(e.getCertName() + "(人员证书)");
            }
        });
        return zpCerts;
    }

    @Override
    public List<XhyFormField> getStaticFields(Integer shId, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        SubjectEnum certSubjectEnum = cert.getType() == 1 ? SubjectEnum.CERT_COMPANY : SubjectEnum.CERT_PERSONAL;
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long formId = cert.getType() == 1 ? formConfig.getCompanyPool() : formConfig.getUserPool();
        List<XhyStaticFormField> staticCertField = formService.getStaticField(certSubjectEnum);
        List<XhyFormField> subjectPoolField = formService.getFields(shId, formId, false);
        Set<String> existProp = staticCertField.stream().map(XhyStaticFormField::getFieldProperty).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        subjectPoolField.removeIf(e -> existProp.contains(e.getFieldProperty()));
        List<XhyFormField> staticFields = staticCertField.stream().map(e -> {
            XhyFormField field = new XhyFormField();
            BeanUtils.copyProperties(e, field);
            field.setParamType(e.getParamType());
            field.setId(e.getId());
            field.setIsRef(false);
            return field;
        }).collect(Collectors.toList());
        subjectPoolField.addAll(staticFields);
        List<XhyFormField> fields = formService.getFields(cert.getShId(), cert.getFormId(), false);
        Set<String> optionalFields = cert.getType() == 1 ? COMPANY_CERT_OPTIONAL_PACKAGE_FIELDS : PERSONAL_CERT_OPTIONAL_PACKAGE_FIELDS;
        Set<String> existAnswerMapKeys = fields.stream().map(XhyFormField::getAnswerMapKey).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<String> existOptionalProps = fields.stream().map(XhyFormField::getFieldProperty).filter(StringUtils::isNotBlank).filter(optionalFields::contains).collect(Collectors.toSet());
        // 从业机构类型名称仅「默认单位会员证」可选：普通单位证不走会员证链路，带不出该字段
        boolean defaultCompanyMemberCert = isDefaultCompanyMemberCert(cert);
        return subjectPoolField.stream().filter(e -> {
            String fieldProperty = e.getFieldProperty();
            if (StringUtils.isNotBlank(fieldProperty) && optionalFields.contains(fieldProperty)) {
                if (PRACTITIONER_TYPE_NAME_FIELD.equals(fieldProperty) && !defaultCompanyMemberCert) {
                    return false;
                }
                return !existOptionalProps.contains(fieldProperty);
            }
            return !existAnswerMapKeys.contains(e.getAnswerMapKey());
        }).collect(Collectors.toList());
    }

    /**
     * 是否为默认单位会员证（从业机构类型名称字段仅此类证书可选）
     */
    private boolean isDefaultCompanyMemberCert(ZpCert cert) {
        GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(cert.getShId());
        return config != null && cert.getId().equals(config.getDefaultCompanyCert());
    }

    @Override
    public List<ZpCert> getCertListWithProcess(Integer shId, Integer type, String keyword, Integer auditType) {
        List<ZpCert> certList;
        if (auditType != null) {
            certList = certAuditMapper.getCertList(shId, auditType, type, keyword);
        } else {
            certList = getCertByShId(shId, type, keyword);
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        Map<Integer, List<XhyCertAudit>> auditMap = certAuditService.getByCertIds(shId, certIds);
        certList.forEach(e -> e.setAuditInfos(auditMap.get(e.getId())));
        return certList;
    }

    @Override
    public void updateCertDirectoryShow(Integer certId, Integer shId) {
        ZpCert cert = getCertById(certId, shId, false);
        AssertUtils.error(cert == null, "未找到证书模板！");
        // 证书已按主键 + 租户查回，更新直接走主键；只写变更字段，避免整行覆盖
        ZpCert update = new ZpCert();
        update.setId(certId);
        update.setDirectoryShow(!cert.getDirectoryShow());
        update.setUpdateTime(new Date());
        certMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public List<ZpCert> getDirectoryShowCert(Integer shId, Integer type) {
        ZPExample example = new ZPExample(ZpCert.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("directoryShow", true);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        example.setOrderByClause("create_time desc");
        return certMapper.selectByExample(example);
    }

    @Override
    public void updateCertSearchShow(Integer shId, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        // certId 来自请求：不属于当前协会时按"模板不存在"处理，避免跨协会改开关
        AssertUtils.error(cert == null || shId == null || !shId.equals(cert.getShId()), "未找到证书模板！");
        // 只翻转总闸，不动已配的查询字段：协会关闭后重新打开即可恢复原查询条件
        cert.setSearchShow(!Boolean.TRUE.equals(cert.getSearchShow()));
        cert.setUpdateTime(new Date());
        certMapper.updateByPrimaryKeySelective(cert);
    }

    @Override
    public List<ZpCert> getQueryableCertByClassification(Integer shId, Integer classificationId) {
        ZPExample example = new ZPExample(ZpCert.class);
        // shId 必须参与过滤：classificationId 来自请求参数，单靠它会查出其它协会的模板
        example.and().andEqualTo("shId", shId).andEqualTo("classificationId", classificationId).andEqualTo("deleted", false).andEqualTo("searchShow", true);
        example.setOrderByClause("id asc");
        return certMapper.selectByExample(example);
    }

    @Override
    public List<ZpCert> getQueryableCertByShId(Integer shId, Integer type, String keyword) {
        ZPExample example = new ZPExample(ZpCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("searchShow", true);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("certName", "%" + keyword + "%");
        }
        example.setOrderByClause("create_time desc");
        return certMapper.selectByExample(example);
    }

    @Override
    public void checkCertQueryable(Integer shId, Integer certId) {
        if (certId == null || shId == null) {
            throw new ValidateException("该证书暂不支持查询");
        }
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        // 模板不存在 / 不属于当前协会 / 协会关闭了「开启查询」：对外都不可查，文案统一（官网、小程序共用）
        if (cert == null || !shId.equals(cert.getShId()) || !Boolean.TRUE.equals(cert.getSearchShow())) {
            throw new ValidateException("该证书暂不支持查询");
        }
    }

    @Override
    public List<FormFieldBo> showCertFields(Integer shId, Integer certId, Integer location) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        return dynamicFieldShowService.getShowFields(shId, cert.getFormId(), location);
    }

    @Override
    public List<Long> getShowFieldIds(Integer shId, Integer certId, Integer location) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        return dynamicFieldShowService.getShowFieldIds(shId, cert.getFormId(), location);
    }

    @Override
    public List<SearchFieldVo> searchDirectoryFields(Integer shId, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        return dynamicFieldShowService.getShowFields2Search(shId, cert.getFormId(), 2);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(ZpCert.class);
        example.or().andIn("id", ids);
        List<ZpCert> certs = certMapper.selectByExample(example);
        return certs.stream().collect(Collectors.toMap(e -> e.getId().toString(), ZpCert::getCertName));
    }

    @Override
    public Integer getSelfPageIds(Integer shId, Integer certId, Long memberCertId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        if (memberCertId != null && cert.getMultiTemplate() && Integer.valueOf(1).equals(cert.getMultiType())) {
            ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertId);
            if (memberCert == null || memberCert.getMultPageIds() == null) {
                return null;
            }
            return memberCert.getMultPageIds();
        }
        if (cert.getDefaultPageId() != null) {
            return cert.getDefaultPageId();
        }
        List<ZpCertPage> certPages = findByCertId(shId, certId, false);
        return CommonUtil.collectionIsNotNull(certPages) ? certPages.get(0).getId() : null;
    }

    @Override
    public XhyFormField getLevelPermitField(Integer certId, Integer shId) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        return formService.getFieldByProperty(cert.getShId(), cert.getFormId(), CERT_LEVEL.getFieldProperty());
    }

    private List<ZpCertPage> getCertPages(List<Integer> certIds, Integer shId) {
        ZPExample example = new ZPExample(ZpCertPage.class);
        example.and().andIn("certId", certIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return certPageMapper.selectByExample(example);
    }

    private void removeOptionalFieldsFromNewCertTemplate(ZpCert cert, SubjectEnum subjectEnum) {
        Set<String> optionalFields = subjectEnum == SubjectEnum.CERT_COMPANY ? COMPANY_CERT_OPTIONAL_PACKAGE_FIELDS : PERSONAL_CERT_OPTIONAL_PACKAGE_FIELDS;
        List<XhyFormField> formFields = formService.getFields(cert.getShId(), cert.getFormId(), false);
        formFields.stream().filter(e -> {
            String prop = e.getFieldProperty();
            return StringUtils.isNotBlank(prop) && optionalFields.contains(prop);
        }).map(XhyFormField::getId).forEach(formService::deleteField);
    }

    private void addCertPageContent(ZpCertPage certPage) {
        List<Integer> dbContentIds = new ArrayList<>();
        List<ZpCertPageContent> pageContents = findContentByPageId(certPage.getShId(), certPage.getId());
        if (pageContents != null && !pageContents.isEmpty()) {
            dbContentIds = pageContents.stream().map(ZpCertPageContent::getId).collect(Collectors.toList());
        }
        if (!certPage.getCertPageContentList().isEmpty()) {
            List<Integer> pageContentIds = certPage.getCertPageContentList().stream().map(ZpCertPageContent::getId).filter(Objects::nonNull).collect(Collectors.toList());
            if (!pageContentIds.isEmpty()) {
                dbContentIds.removeAll(pageContentIds);
                if (!dbContentIds.isEmpty()) {
                    batchDeletePageContent(dbContentIds);
                }
            }
            for (ZpCertPageContent pageContent : certPage.getCertPageContentList()) {
                pageContent.setCertId(certPage.getCertId());
                pageContent.setShId(certPage.getShId());
                pageContent.setPageId(certPage.getId());
                if (pageContent.getId() == null) {
                    certPageContentMapper.insertSelective(pageContent);
                } else {
                    certPageContentMapper.updateByPrimaryKeySelective(pageContent);
                }
            }
        }
    }

    private void batchDeletePageContent(List<Integer> contentIds) {
        ZPExample example = new ZPExample(ZpCertPageContent.class);
        example.and().andIn("id", contentIds);
        ZpCertPageContent pageContent = new ZpCertPageContent();
        pageContent.setDeleted(true);
        certPageContentMapper.updateByExampleSelective(pageContent, example);
    }

    private void checkCertExistOnlyOne(ZpCert cert) {
        List<String> repeatKeys = memberCertMapper.getCertRepeatKeys(cert.getShId(), cert.getId(), cert.getType(), cert.getIsOnlyOne());
        if (!repeatKeys.isEmpty()) {
            throw new ValidateException("证书唯一性校验未通过，存在重复{}:{}", !cert.getIsOnlyOne() ? "证书编号" : cert.getType() == 1 ? "单位名称" : "身份证号", String.join(",", repeatKeys));
        }
    }

    private ZpMemberCert getMemberCertByCertId(Integer certId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("certId", certId).andEqualTo("deleted", 0);
        return memberCertMapper.selectByExampleLimitOne(example);
    }

    private List<XhyFormField> getClassificationFields(Integer shId, Integer classificationId) {
        // 按 shId + classificationId 取分类下模板：分类 id 来自请求，单靠它会跨租户
        ZPExample certExample = new ZPExample(ZpCert.class);
        certExample.and().andEqualTo("shId", shId).andEqualTo("classificationId", classificationId).andEqualTo("deleted", 0);
        List<ZpCert> certs = certMapper.selectByExample(certExample);
        AssertUtils.error(certs.isEmpty(), "该分类下没有证书,请先前往模板编辑中设置！");
        List<Long> formIds = certs.stream().map(ZpCert::getFormId).collect(Collectors.toList());
        return formService.getFieldsByFormIds(shId, formIds, true);
    }

    /**
     * 插入证书底板 及其内容 并且根据等级绑定的pageId 获取一个老的pageId 映射新的pageId
     *
     * @param copyCertId            复制的证书id
     * @param oldPages              老的证书底板
     * @param now                   时间
     */
    private void insertPageAndContent(Integer copyCertId, List<ZpCertPage> oldPages, Date now) {
        List<ZpCertPageContent> needCopyCertPageContents = new ArrayList<>();
        for (ZpCertPage eachPage : oldPages) {
            ZpCertPage copyPage = new ZpCertPage();
            BeanUtils.copyProperties(eachPage, copyPage);
            copyPage.setId(null);
            copyPage.setCertId(copyCertId);
            copyPage.setCreateTime(now);
            copyPage.setUpdateTime(now);
            certPageMapper.insertUseGeneratedKeys(copyPage);
            Integer pageId = copyPage.getId();
            List<ZpCertPageContent> pageContentList = eachPage.getCertPageContentList();
            if (pageContentList == null || pageContentList.isEmpty()) {
                continue;
            }
            for (ZpCertPageContent eachContent : pageContentList) {
                ZpCertPageContent copyPageContent = new ZpCertPageContent();
                BeanUtils.copyProperties(eachContent, copyPageContent);
                copyPageContent.setId(null);
                copyPageContent.setCertId(copyCertId);
                copyPageContent.setPageId(pageId);
                needCopyCertPageContents.add(copyPageContent);
            }
        }
        if (!needCopyCertPageContents.isEmpty()) {
            certPageContentMapper.insertList(needCopyCertPageContents);
        }
    }

    @Override
    public CertWithFields fillPermitFromMemberForm(Integer certId, MemberFormInfo memberFormInfo) {
        return fillPermitFromMemberForm(certId, null, memberFormInfo);
    }

    @Override
    public CertWithFields fillPermitFromMemberForm(Integer certId, Integer shId, MemberFormInfo memberFormInfo) {
        CertWithFields dto = getPermitList(certId, shId, false);
        List<FormFieldBo> formFieldBos = mappingResults4AutoGeneratedCert(memberFormInfo, certId);
        Map<String, List<FormAnswerItem>> ansMap = formFieldBos.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        dto.getFields().forEach(e -> e.setAnswerItems(ansMap.get(e.getAnswerMapKey())));
        return dto;
    }

    @Override
    public Date resolveAwardDate(List<FormFieldBo> certFields, Date subjectStartTime, Date now) {
        // ① 模板「发证日期」字段默认值优先：客户可用它把发证日期固定成指定日期
        String defaultValue = certFields == null ? null : certFields.stream().filter(f -> AWARD_TIME.getFieldProperty().equals(f.getFieldProperty())).map(FormFieldBo::getDefaultValue).filter(StringUtils::isNotBlank).findFirst().orElse(null);
        if (defaultValue != null) {
            try {
                Date defaultDate = DateUtil.parseDate(defaultValue);
                if (defaultDate != null) {
                    return defaultDate;
                }
            } catch (Exception e) {
                // 默认值不是合法日期时不能让发证日期落空（落空会让证书变未颁发），
                // 按注释语义继续走主体起始时间/发证当天，避免整批发证失败
                log.warn("证书模板发证日期默认值无法解析，按主体起始时间取值：defaultValue={}", defaultValue, e);
            }
        }
        // ② 主体起始时间（会员入会时间/任职开始时间）→ ③ 发证当天
        Date base = subjectStartTime != null ? subjectStartTime : (now != null ? now : new Date());
        return DateUtil.beginOfDay(base);
    }

    private List<FormFieldBo> mappingResults4AutoGeneratedCert(MemberFormInfo memberFormInfo, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        List<XhyFormField> fieldList = formService.getFields(cert.getShId(), cert.getFormId(), false);
        String chamberName = chamberReadSpi.getById(memberFormInfo.getShId()).getName();
        // 从业机构类型名称：仅单位会员预填时按 companyId 取该单位已审核从业机构类型名（英文逗号、去重）
        boolean companyMember = Objects.equals(memberFormInfo.getMemberType(), 2) && memberFormInfo.getCompanyId() != null;
        String practitionerTypeName = null;
        if (companyMember && fieldList.stream().anyMatch(e -> PRACTITIONER_TYPE_NAME_FIELD.equals(e.getFieldProperty()))) {
            practitionerTypeName = practitionerReadSpi.getCompanyApprovedPractitionerTypeNames(memberFormInfo.getShId(), Collections.singletonList(memberFormInfo.getCompanyId())).get(memberFormInfo.getCompanyId());
        }
        Map<String, List<FormAnswerItem>> ansMap = memberFormInfo.allAnsMap();
        // 发证日期取值与所有发证链路统一（模板默认值 → 入会时间 → 发证当天），循环外只算一次
        Date awardDate = resolveAwardDate(fieldList.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList()), memberFormInfo.getJoinTime(), new Date());
        List<FormFieldBo> certPermitBoList = new ArrayList<>();
        for (XhyFormField formField : fieldList) {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(formField, fieldBo);
            String fieldProperty = fieldBo.getFieldProperty();
            List<FormAnswerItem> answer = ansMap.get(fieldBo.getAnswerMapKey());
            if (answer == null && StringUtils.isNotBlank(fieldBo.getDefaultValue())) {
                answer = Collections.singletonList(new FormAnswerItem(fieldBo.getDefaultValue()));
            }
            if (AWARD_SOURCE.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(chamberName));
            } else if (AWARD_TIME.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(DateUtil.format(awardDate, "yyyy-MM-dd")));
            } else if (CERT_NO.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(memberFormInfo.getMemberNo()));
            } else if (EXPIRE_TIME.getFieldProperty().equals(fieldProperty)) {
                String expireTime = DateUtil.format(memberFormInfo.getPayedTo(), "yyyy-MM-dd");
                answer = Collections.singletonList(new FormAnswerItem(expireTime));
            } else if (PRACTITIONER_TYPE_NAME_FIELD.equals(fieldProperty) && StringUtils.isNotBlank(practitionerTypeName)) {
                // 从业机构类型名称：有值才回填，无关联从业机构类型时留空不挡发证
                answer = Collections.singletonList(new FormAnswerItem(practitionerTypeName));
            }
            fieldBo.setAnswerItems(answer);
            certPermitBoList.add(fieldBo);
        }
        return certPermitBoList;
    }
}
