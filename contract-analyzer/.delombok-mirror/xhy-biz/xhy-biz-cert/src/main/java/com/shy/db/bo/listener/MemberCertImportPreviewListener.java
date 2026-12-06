package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.ReflectUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dto.CertImportData;
import com.shy.db.dto.CertOwnImportData;
import com.shy.db.entity.*;
import com.shy.db.enums.CertMultiTypeEnum;
import com.shy.db.service.CertTemplateService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormService;
import com.shy.db.service.UserService;
import com.shy.db.entity.XhyUser;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.company.CompanyReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.*;

public class MemberCertImportPreviewListener extends AnalysisEventListener<LinkedHashMap<Integer, String>> {

    public static final String CERT_OWN = "certOwn";
    public static final String MULTI_PAGE_IDS = "multPageIds";

    private final CertTemplateService certTemplateService;
    private final ChamberConfigReadSpi chamberConfigReadSpi;
    private final FormService formService;
    private final UserService userService;
    private final CompanyService companyService;

    private final Integer shId;

    private final Map<String, List<List<FormFieldBo>>> readData;

    private final Map<Integer, XhyFormField> permitMap;

    private Map<String, Integer> pageMap;

    private List<XhyFormField> fieldList;

    private ZpCert cert;

    private final CertImportData certImportData;

    public MemberCertImportPreviewListener(CertTemplateService certTemplateService,
                                           ChamberConfigReadSpi chamberConfigReadSpi,
                                           Integer shId, ZpCert cert, CertImportData certImportData,
                                           FormService formService, UserService userService, CompanyService companyService) {
        super();
        this.certTemplateService = certTemplateService;
        this.chamberConfigReadSpi = chamberConfigReadSpi;
        this.formService = formService;
        this.userService = userService;
        this.companyService = companyService;
        this.certImportData = certImportData;
        this.shId = shId;
        // 证书模板由调用方（前端选择的 certId）确定，不再从 sheet 名反查
        this.cert = cert;
        this.readData = new HashMap<>();
        this.permitMap = new HashMap<>();
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 1) {
            return;
        }

        if (headMap == null || headMap.isEmpty()) {
            throw new BizException("解析错误，请确认表头是否在excel文件第一行！");
        }

        GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(shId);
        if (globalConfig != null) {
            if (Objects.equals(cert.getId(), globalConfig.getDefaultPersonalCert())
                    || Objects.equals(cert.getId(), globalConfig.getDefaultExpertCert())
                    || Objects.equals(cert.getId(), globalConfig.getDefaultCompanyCert())) {
                throw new BizException("默认证书不支持导入，请使用批量生成证书功能！");
            }
        }
        certImportData.setCertId(cert.getId());
        fieldList = formService.getFields(cert.getShId(), cert.getFormId(), false);
        Map<String, XhyFormField> map = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e));
        XhyFormField certOwn = new XhyFormField();
        certOwn.setFieldProperty(CERT_OWN);
        certOwn.setFieldName("证书所属");
        certOwn.setParamType(FormFieldTypeEnum.INPUT.getCode());
        map.put("证书所属", certOwn);

        if (cert.getMultiTemplate() && cert.getMultiType().equals(CertMultiTypeEnum.SELF.getType())) {
            XhyFormField multiPageName = new XhyFormField();
            multiPageName.setFieldProperty(MULTI_PAGE_IDS);
            multiPageName.setFieldName("模板页名称");
            multiPageName.setParamType(FormFieldTypeEnum.INPUT.getCode());
            map.put("模板页名称", multiPageName);

            List<ZpCertPage> pages = certTemplateService.findByCertId(shId, cert.getId(), false);
            if (CommonUtil.collectionIsNotNull(pages)) {
                pageMap = pages.stream().collect(Collectors.toMap(ZpCertPage::getPageName, ZpCertPage::getId));
            }
        }

        boolean hasCompanyName = false;
        XhyFormField companyNameField = fieldList.stream().filter(e -> COMPANY_NAME.getFieldProperty()
                .equals(e.getFieldProperty())).findAny().orElse(null);
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            XhyFormField certPermit = map.get(entry.getValue());
            if (certPermit == null) {
                throw new BizException("未找到表头：" + entry.getValue() + ",对应的证书配置项!");
            }
            permitMap.put(entry.getKey(), certPermit);
            if (COMPANY_NAME.getFieldProperty().equals(certPermit.getFieldProperty())) {
                hasCompanyName = true;
            }
        }
        if (cert.getType() == 1 && !hasCompanyName && companyNameField != null) {
            throw new BizException("缺少必要表头：" + companyNameField.getFieldName() + "！");
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext analysisContext) {
        List<String> values = data.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (values.isEmpty()) {
            return;
        }

        int rowNum = analysisContext.readRowHolder().getRowIndex() + 1;
        String certOwn = "";
        List<FormFieldBo> results = new ArrayList<>();
        for (Map.Entry<Integer, XhyFormField> entry : permitMap.entrySet()) {
            XhyFormField formField = entry.getValue();
            String answer = data.get(entry.getKey());

            FormFieldBo result = new FormFieldBo();
            BeanUtils.copyProperties(formField, result);

            if (ID_PHOTO.getFieldProperty().equals(formField.getFieldProperty())) {
                result.setAnswerItems(result.dealAnswer(answer, null, true));
                results.add(result);
                continue;
            }
            if (StringUtils.isBlank(answer)) {
                answer = formField.getDefaultValue();
            }

            if (BooleanUtil.isTrue(result.getRequired()) && StringUtils.isBlank(answer)) {
                throw new BizException("第" + rowNum + "行数据" + result.getFieldName() + "不合法，输入不能为空！");
            }
            if (StringUtils.isBlank(answer)) {
                continue;
            }
            if (USERNAME.getFieldProperty().equals(result.getFieldProperty()) && isAllChinese(answer)) {
                answer = answer.replace(" ", "");
            }
            answer = StrUtil.trim(answer);
            if (FormFieldTypeEnum.hasOption(result.getParamType())) {
                if (CollUtil.isEmpty(result.getOption())) {
                    throw new BizException("请先配置-" + result.getFieldName() + "字段的选项值！");
                }
                String finalAnswer = answer;
                FormOption level = result.getOption().stream().filter(e -> e.getT().equals(finalAnswer)).findAny().orElse(null);
                if (level == null) {
                    throw new BizException("第" + rowNum + "行数据" + result.getFieldName() + "不合法，可选输入为：" +
                            result.getOption().stream().map(FormOption::getT).collect(Collectors.joining(",")));
                }
            }
            if (CERT_OWN.equals(result.getFieldProperty())) {
                certOwn = answer;
            }
            if (MULTI_PAGE_IDS.equals(result.getFieldProperty())) {
                if (!pageMap.containsKey(answer)) {
                    throw new BizException("第" + rowNum + "行数据" + result.getFieldName() + "不存在！");
                }
                answer = pageMap.get(answer).toString();
            }
            result.setAnswerItems(result.dealAnswer(answer, null, true));
            results.add(result);
        }
        String key = CommonUtil.isBlank(certOwn) ? "" : certOwn;
        if (readData.containsKey(key)) {
            readData.get(key).add(results);
        } else {
            List<List<FormFieldBo>> list = new ArrayList<>();
            list.add(results);
            readData.put(key, list);
        }
    }

    private boolean isAllChinese(String ans) {
        for (int i = 0; i < ans.length(); i++) {
            if (!PinyinUtil.isChinese(ans.charAt(i)) && ans.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        Integer errorNum = 0;
        List<String> keys = readData.keySet().stream().distinct().collect(Collectors.toList());
        if (keys.isEmpty()) {
            throw new BizException("请先填写数据后再导入");
        }
        if (keys.size() > 5000) {
            throw new BizException("数据量过大，单次导入数据不超过5000条！");
        }

        CertOwnImportData ownData = getKeyIdMap(keys, shId);
        Map<String, Long> keyIdMap = ownData.getKeyIdMap();
        Map<String, String> idphotoMap = ownData.getKeyIdphotoMap();
        List<ZpMemberCert> addList = new ArrayList<>();
        List<UserFormDto> addUserList = new ArrayList<>();
        List<FormFieldBo> addResultList = new ArrayList<>();
        List<String> unknownList = new ArrayList<>();

        Date now = new Date();
        for (Map.Entry<String, List<List<FormFieldBo>>> entry : readData.entrySet()) {
            String key = entry.getKey();
            List<List<FormFieldBo>> resultList = entry.getValue();
            for (List<FormFieldBo> results : resultList) {
                ZpMemberCert memberCert = new ZpMemberCert();
                memberCert.setId(SequenceUtils.getLongSequence());
                memberCert.setShId(shId);
                memberCert.setCertId(cert.getId());
                memberCert.setCreateTime(now);
                memberCert.setUpdateTime(now);

                fieldMappingBatch(memberCert, results, idphotoMap.get(key));

                results.forEach(e -> e.setRecordId(memberCert.getId()));
                results.removeIf(e -> e.getId() == null);
                addResultList.addAll(results);
                Long id = keyIdMap.get(key);

                if (CommonUtil.isNotBlank(key)) {
                    if (StrUtil.isNumeric(key)) {
                        memberCert.setMobile(key);
                        if (id == null) {
                            id = addCertHolder(shId, addUserList, now, memberCert, keyIdMap);
                        }
                        memberCert.setUserId(id);
                    } else {
                        memberCert.setCompanyId(id);
                    }
                } else {
                    memberCert.setUserId(0L);
                    memberCert.setCompanyId(0L);
                }

                addList.add(memberCert);
            }
        }

        Map<String, List<ZpMemberCert>> certNoMapCerts = addList.stream().filter(e -> CommonUtil.isNotBlank(e.getCertNo()))
                .collect(Collectors.groupingBy(ZpMemberCert::getCertNo));
        certNoMapCerts.values().forEach(e -> {
            if (e.size() > 1) {
                throw new BizException("导入的数据中有重复的证书编号！" + e.get(0).getCertNo() + " 出现了多次！");
            }
        });

        Boolean isOnlyOne = cert.getIsOnlyOne();
        Integer type = cert.getType();
        if (isOnlyOne) {
            if (type == 1) {
                addList.stream().filter(c -> StringUtils.isBlank(c.getCompanyName())).findAny().ifPresent(e -> {
                    throw new BizException("导入的数据中单位名称缺失！");
                });
                Map<String, List<ZpMemberCert>> collect = addList.stream().collect(Collectors.groupingBy(ZpMemberCert::getCompanyName));
                collect.forEach((key, value) -> {
                    if (value.size() > 1) {
                        throw new BizException("该单位{}一次只能导入一张证书到系统", key);
                    }
                });
            } else {
                addList.stream().filter(c -> StringUtils.isBlank(c.getIdCard())).findAny().ifPresent(e -> {
                    throw new BizException("导入的数据中身份证号码缺失！");
                });
                Map<String, List<ZpMemberCert>> collect = addList.stream().collect(Collectors.groupingBy(ZpMemberCert::getIdCard));
                collect.forEach((key, value) -> {
                    if (value.size() > 1) {
                        throw new BizException("该身份证{}一次只能导入一张证书到系统", key);
                    }
                });
            }
        }
        certImportData.setAddList(addList);
        certImportData.setAddUserList(addUserList);
        certImportData.setAddResultList(addResultList);
        certImportData.setUnknownList(unknownList);
        certImportData.setShId(shId);
        certImportData.setErrorNum(errorNum);
    }

    private CertOwnImportData getKeyIdMap(List<String> keys, Integer shId) {
        CertOwnImportData ownImportData = new CertOwnImportData();
        Map<String, Long> keyIdMap = new HashMap<>();
        Map<String, String> keyIdphotoMap = new HashMap<>();

        List<String> nullKeys = new ArrayList<>();
        List<String> mobileKeys = new ArrayList<>();
        List<String> companyNameKeys = new ArrayList<>();

        keys.forEach(e -> {
            if (CommonUtil.isBlank(e)) {
                nullKeys.add(e);
            } else if (CommonUtil.isNumeric(e)) {
                mobileKeys.add(e);
            } else {
                companyNameKeys.add(e);
            }
        });

        if (!companyNameKeys.isEmpty()) {
            Map<String, Long> companyIdMap = companyService.getIdMapByCompanyNames(shId, companyNameKeys);
            companyNameKeys.forEach(e -> {
                if (!companyIdMap.containsKey(e)) {
                    throw new BizException("未查询到单位 " + e + " 的信息!");
                }
            });
            keyIdMap.putAll(companyIdMap);
        }

        nullKeys.forEach(e -> keyIdMap.put(e, null));

        if (!mobileKeys.isEmpty()) {
            List<UserBo> usersByMobiles = userService.getListByMobiles(shId, mobileKeys).stream()
                    .map(this::toUserBo)
                    .collect(Collectors.toList());
            Map<String, Long> mobileMap = usersByMobiles.stream().collect(Collectors.toMap(UserBo::getMobile, UserBo::getId, (a, b) -> {
                throw new BizException("用户列表存在重复手机号：{}", a);
            }));
            keyIdphotoMap = usersByMobiles.stream().filter(e -> StringUtils.isNotBlank(e.getIdPhoto()))
                    .collect(Collectors.toMap(UserBo::getMobile, UserBo::getIdPhoto));
            keyIdMap.putAll(mobileMap);
        }
        ownImportData.setKeyIdphotoMap(keyIdphotoMap);
        ownImportData.setKeyIdMap(keyIdMap);
        return ownImportData;
    }

    private void fieldMappingBatch(ZpMemberCert memberCert, List<FormFieldBo> results, String idPhoto) {
        Map<String, String> fieldMap = results.stream()
                .filter(e -> StringUtils.isNotBlank(e.getFieldProperty()) && StringUtils.isNotBlank(getFinalAnswer(e)))
                .collect(Collectors.toMap(FormFieldBo::getFieldProperty, this::getFinalAnswer, (a, b) -> a));

        ReflectUtils.setProps(fieldMap, memberCert);

        XhyFormField levelField = fieldList.stream().filter(e -> CERT_LEVEL.getFieldProperty().equals(e.getFieldProperty())).findFirst().orElse(null);

        if (levelField != null && levelField.getOption() != null) {
            levelField.getOption().stream().filter(e -> e.getT().equals(levelField.getAnswer()))
                    .findFirst().ifPresent(e -> memberCert.setCertLevel(e.getV().intValue()));
        }
        results.stream().filter(e -> ID_PHOTO.getFieldProperty().equals(e.getFieldProperty()) && StringUtils.isBlank(e.getAnswer())).findFirst()
                .ifPresent(idPhotoFieldBo -> idPhotoFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(idPhoto))));

        XhyFormField expireTimeField = fieldList.stream().filter(e -> EXPIRE_TIME.getFieldProperty().equals(e.getFieldProperty())).findFirst().orElse(null);
        if (cert.getValidPeriod() != null && memberCert.getExpireTime() == null && expireTimeField != null && memberCert.getAwardTime() != null) {
            DateTime expireTime = DateUtil.offset(DateUtil.beginOfDay(memberCert.getAwardTime()), DateField.DAY_OF_YEAR, cert.getValidPeriod());
            memberCert.setExpireTime(expireTime);
            if (expireTime != null) {
                expireTimeField.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtil.formatDate(expireTime))));
                results.add(expireTimeField.trans2Bo());
            }
        }
    }

    private String getFinalAnswer(FormFieldBo fieldBo) {
        return StringUtils.isNotBlank(fieldBo.getAnswer()) ? fieldBo.getAnswer() : fieldBo.getDefaultValue();
    }

    private Long addCertHolder(Integer shId, List<UserFormDto> addUserList, Date now, ZpMemberCert memberCert, Map<String, Long> keyIdMap) {
        if (keyIdMap.containsKey(memberCert.getMobile())) {
            return keyIdMap.get(memberCert.getMobile());
        }
        UserFormDto user = new UserFormDto();
        user.setUserId(SequenceUtils.getLongSequence());
        user.setMobile(memberCert.getMobile());
        user.setUsername(memberCert.getUsername());
        addUserList.add(user);
        memberCert.setUserId(user.getUserId());

        keyIdMap.put(memberCert.getMobile(), user.getUserId());

        return user.getUserId();
    }

    private UserBo toUserBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
