package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.event.MemberModifyEvent;
import com.shy.common.util.*;
import com.shy.db.bo.listener.CompanyImportListener;
import com.shy.db.dao.XhyCompanyMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.company.CompanyReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.INDUSTRY_IDS;

/**
 * 全局单位池表单与导入（actor 域，依赖 form / chamber / tag）。
 */
@Component
public class CompanyPoolFormSupport {

    @Autowired
    private FormService formService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private XhyCompanyMapper companyMapper;
    @Autowired
    private CompanyReadSpi companyReadSpi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ClassificationService classificationService;

    public void enrichCompanyDetail(XhyCompany company) {
        if (company == null) {
            return;
        }
        List<ZpMemberIndustry> industryList = userIndustryService.getMapByShIdAndCompany(company.getShId(), company.getId());
        if (industryList != null && !industryList.isEmpty()) {
            List<Integer> industryIds = industryList.stream().map(ZpMemberIndustry::getIndustryId)
                    .filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
            company.setIndustryIds(industryIds);
        }
    }

    public Map<Long, List<List<FormFieldBo>>> getCompanyFields(Integer shId, Long companyId, boolean onlyShow) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getFieldsWithAnswer(shId, formConfig.getCompanyPool(), companyId, onlyShow);
    }

    public CompanyFormDto getCompanyWithFormAnswer(XhyCompany company) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(company.getShId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(company.getShId(), formConfig.getCompanyPool(), company.getId());
        CompanyFormDto companyFormDto = new CompanyFormDto();
        BeanUtils.copyProperties(company, companyFormDto);
        companyFormDto.setCompanyId(company.getId());
        companyFormDto.setFormAnswers(formAnswer.getAnswers());
        return companyFormDto;
    }

    public Map<Long, Object> buildAnswersFromCompanyPoolOnly(Integer shId, Long formId, XhyCompany company) {
        if (company == null) {
            return Maps.newHashMap();
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, true);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getCompanyPool(), company.getId());
        if (formAnswer == null || formAnswer.getAnswer() == null) {
            return null;
        }
        Map<String, String> ansMap = formAnswer.getAnswers().stream()
                .collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswer, (a, b) -> a));
        return fields.stream().filter(e -> ansMap.containsKey(e.getAnswerMapKey()))
                .collect(Collectors.toMap(XhyFormField::getId, e -> ansMap.get(e.getAnswerMapKey())));
    }

    public String getEncryptedDefaultCompanyPwd(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (StringUtils.isNotBlank(globalConfig.getCompanyPwd())) {
            return AESUtil.aesEncrypt(globalConfig.getCompanyPwd());
        }
        return "";
    }

    public void initCompanyPassword(Integer shId, Long companyId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (StringUtils.isBlank(globalConfig.getCompanyPwd())) {
            return;
        }
        XhyCompany company = new XhyCompany();
        company.setPassword(AESUtil.aesEncrypt(globalConfig.getCompanyPwd()));
        company.setId(companyId);
        companyMapper.updateByPrimaryKeySelective(company);
    }

    public void updateInitPwd(Integer shId, String pwd) {
        String encrypt = AESUtil.aesEncrypt(pwd);
        XhyGlobalConfig config = new XhyGlobalConfig();
        config.setId(shId);
        config.setCompanyPwd(pwd);
        chamberConfigService.updateGlobalConfig(config);
        XhyCompany company = new XhyCompany();
        company.setPassword(encrypt);
        com.shy.db.util.ZPExample example = new com.shy.db.util.ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        //已有单位密码的不重置
        Example.Criteria orCriteria = example.createCriteria().andIsNull("password").orEqualTo("password", "");
        example.and(orCriteria);
        companyMapper.updateByExampleSelective(company, example);
    }

    public void saveCompanyFormAnswer(Integer shId, CompanyFormDto companyFormDto) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer ans = new XhyFormAnswer();
        ans.setRecordId(companyFormDto.getCompanyId());
        ans.setShId(shId);
        ans.setFormId(formConfig.getCompanyPool());
        if (CollUtil.isNotEmpty(companyFormDto.getFormAnswers())) {
            ans.setAnswers(companyFormDto.getFormAnswers());
            formService.saveAnswers(ans, false);
        } else {
            ans.setAnswer(companyFormDto.assembleAnswerMap());
            formService.saveUserFieldAnswer(ans);
        }
    }

    public void batchUpsertFormAnswer(Integer shId, List<CompanyFormDto> companyDtos) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> companyFormAnswers = companyDtos.stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setFormId(formConfig.getCompanyPool());
            formAnswer.setRecordId(e.getCompanyId());
            formAnswer.setAnswer(e.assembleAnswerMap());
            return formAnswer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(companyFormAnswers, true);
        for (CompanyFormDto dto : companyDtos) {
            if (CollUtil.isEmpty(dto.getFormAnswers())) {
                continue;
            }
            FormFieldBo industryFieldBo = dto.getFormAnswers().stream()
                    .filter(f -> INDUSTRY_IDS.getFieldProperty().equals(f.getFieldProperty())).findAny().orElse(null);
            if (industryFieldBo == null || CollUtil.isEmpty(industryFieldBo.getAnswerItems())) {
                continue;
            }
            List<Integer> industryIds = industryFieldBo.getAnswerItems().stream()
                    .map(e -> Integer.parseInt(e.getBizValue())).collect(Collectors.toList());
            userIndustryService.updateOrInsertUserIndustry(industryFieldBo.getShId(), industryIds, dto.getCompanyId());
        }
    }

    public void syncOnCompanyNameChange(XhyCompany old, XhyCompany updated) {
        if (StringUtils.isBlank(updated.getCompanyName()) || old.getCompanyName().equals(updated.getCompanyName())) {
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(old.getShId());
        companyMapper.updateStaffCompanyName(old.getShId(), updated.getId(), old.getCompanyName(), formConfig.getUserPool(),
                StaticFieldPool.COMPANY_NAME.getId());
        companyMapper.updateRegistrationCompanyName(updated.getId(),
                JsonUtils.objectToJson(Collections.singletonList(new FormAnswerItem(updated.getCompanyName(), updated.getId().toString()))),
                StaticFieldPool.COMPANY_ID.getId());
    }

    public Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException {
        Map<String, Object> map = Maps.newHashMap();
        List<CompanyFormDto> list = new ArrayList<>();
        List<Integer> rowIsIncorrect = new ArrayList<>();
        List<Integer> repeatRows = new ArrayList<>();
        List<XhyClassification> classifications = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), false);
        Map<String, Integer> tagMap = classifications.stream().collect(Collectors.toMap(XhyClassification::getTagName, XhyClassification::getId));
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new CompanyImportListener(list, formService, shId, tagMap));
        read.headRowNumber(1);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        if (list.size() > 1000) {
            throw new ValidateException("单次导入数据建议不超过1000条");
        }
        Map<String, Integer> companyNameMap = new HashMap<>();
        Iterator<CompanyFormDto> iterator = list.iterator();
        int idx = 1;
        while (iterator.hasNext()) {
            CompanyFormDto companyFormDto = iterator.next();
            if (StringUtils.isBlank(companyFormDto.getCompanyName())) {
                rowIsIncorrect.add(idx);
                iterator.remove();
            } else {
                if (companyNameMap.getOrDefault(companyFormDto.getCompanyName(), 0) > 0) {
                    repeatRows.add(idx);
                    iterator.remove();
                }
                companyNameMap.put(companyFormDto.getCompanyName(), companyNameMap.getOrDefault(companyFormDto.getCompanyName(), 0) + 1);
            }
            idx++;
        }
        String impKey = UUIDGen.getUUID();
        // 只缓存导入落库需要的答案（见 ImportCacheJsonUtils）：整份字段元数据每行重复一份会让缓存涨到几十 MB
        redisUtil.set(impKey, ImportCacheJsonUtils.toJson(list), 600);
        map.put("allRowCount", list.size() + rowIsIncorrect.size() + repeatRows.size());
        map.put("rightRowCount", list.size());
        map.put("impKey", impKey);
        map.put("rowIsIncorrectList", rowIsIncorrect);
        map.put("repeatRows", repeatRows);
        return map;
    }

    public Map<String, Object> importCompany(String impKey, Integer shId, CompanyWriteService companyWriteService) {
        Object cache = redisUtil.get(impKey);
        List<CompanyFormDto> data;
        if (cache != null) {
            try {
                data = JSON.parseArray(cache.toString(), CompanyFormDto.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            throw new ValidateException("导入预检数据已失效，请重新点击上传！");
        }
        List<String> companyNames = data.stream().map(CompanyFormDto::getCompanyName)
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        // 复用既有只读 SPI：CompanyReadSpiImpl 只依赖 XhyCompanyMapper（不在环内），
        // 走 SPI 而非在调用方复制查询条件，避免同一口径在两处维护后漂移（#4049 环1）
        Map<String, Long> companyNameMapCompanyId = getIdMapByCompanyNames(shId, companyNames);
        List<CompanyFormDto> addList = data.stream().filter(e -> !companyNameMapCompanyId.containsKey(e.getCompanyName())).peek(e -> {
            e.setCompanyId(SequenceUtils.getLongSequence());
            e.setShId(shId);
        }).collect(Collectors.toList());
        List<CompanyFormDto> updateList = data.stream().filter(e -> companyNameMapCompanyId.containsKey(e.getCompanyName())).peek(e -> {
            e.setCompanyId(companyNameMapCompanyId.get(e.getCompanyName()));
            e.setShId(shId);
        }).collect(Collectors.toList());
        if (!addList.isEmpty()) {
            companyWriteService.batchInsert(shId, addList);
        }
        if (!updateList.isEmpty()) {
            companyWriteService.batchUpdate(shId, updateList);
            List<Long> companyIdS = updateList.stream().map(CompanyFormDto::getCompanyId).collect(Collectors.toList());
            SpringUtil.publishEvent(MemberModifyEvent.builder().shId(shId).companyIds(companyIdS).build());
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("importCount", data.size());
        redisUtil.del(impKey);
        return resultMap;
    }

    private Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNames) {
        if (companyNames == null || companyNames.isEmpty()) {
            return Collections.emptyMap();
        }
        Example example = new Example(XhyCompany.class);
        example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andIn("companyName", companyNames);
        List<XhyCompany> companies = companyMapper.selectByExample(example);
        if (companies == null || companies.isEmpty()) {
            return Collections.emptyMap();
        }
        return companies.stream()
                .collect(Collectors.toMap(XhyCompany::getCompanyName, XhyCompany::getId, (a, b) -> a, LinkedHashMap::new));
    }

}
