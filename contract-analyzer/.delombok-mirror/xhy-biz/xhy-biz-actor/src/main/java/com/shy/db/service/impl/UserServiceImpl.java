package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.UserFullDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.*;
import com.shy.common.event.MemberModifyEvent;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.common.vo.FieldStatVo;
import com.shy.db.bo.listener.UserImportListener;
import com.shy.db.dao.XhyCompanyPoolMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.*;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户主体池服务实现，委托 {@link UserQueryService} / {@link UserWriteService}。
 */
@Service
public class UserServiceImpl implements UserService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private FormService formService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private XhyCompanyPoolMapper companyPoolMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private UserWriteService userWriteService;

    @Override
    public void updateById(XhyUser user) {
        userWriteService.updateById(user);
    }

    @Override
    public XhyUser getExistMobile(Integer shId, String mobile, Long userId) {
        return userQueryService.getExistMobile(shId, mobile, userId);
    }

    @Override
    public void insertUser(XhyUser user) {
        userWriteService.insertUser(user);
    }

    @Override
    public void insertUserWithFieldAnswer(Integer shId, XhyUser user) {
        userWriteService.insertUserWithFieldAnswer(shId, user);
    }

    @Override
    public void logicDeleteById(Long id) {
        userWriteService.logicDeleteById(id);
    }

    @Override
    public void batchInsert(List<XhyUser> addUsers) {
        userWriteService.batchInsert(addUsers);
    }

    @Override
    public void batchUpdate(List<XhyUser> updateList) {
        userWriteService.batchUpdate(updateList);
    }

    @Override
    public XhyUser getById(Long userId) {
        return userQueryService.getById(userId);
    }

    @Override
    public XhyUser getByIdAndShId(Long userId, Integer shId) {
        return userQueryService.getByIdAndShId(userId, shId);
    }

    @Override
    public Map<Long, XhyUser> getByIds(List<Long> userIds) {
        return userQueryService.getByIds(userIds);
    }

    @Override
    public List<XhyUser> getListByIds(List<Long> userIds) {
        return userQueryService.getListByIds(userIds);
    }

    @Override
    public Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles) {
        return userQueryService.getByMobiles(shId, mobiles);
    }

    @Override
    public Map<String, UserBo> getOrCreateByMobiles(Integer shId, List<String> mobiles) {
        if (mobiles == null || mobiles.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, XhyUser> existMap = getByMobiles(shId, mobiles);
        List<String> newMobiles = mobiles.stream().filter(m -> !existMap.containsKey(m)).collect(Collectors.toList());
        if (!newMobiles.isEmpty()) {
            List<UserFormDto> addList = newMobiles.stream().map(m -> {
                UserFormDto dto = new UserFormDto();
                dto.setMobile(m);
                dto.setShId(shId);
                return dto;
            }).collect(Collectors.toList());
            batchInsert(shId, addList);
        }
        return getByMobiles(shId, mobiles).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> toUserBo(e.getValue()), (a, b) -> a));
    }

    private UserBo toUserBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        org.springframework.beans.BeanUtils.copyProperties(user, bo);
        return bo;
    }

    @Override
    public List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles) {
        return userQueryService.getListByMobiles(shId, mobiles);
    }

    @Override
    public List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword) {
        return userQueryService.getIdsByUsernameOrCompanyName(shId, keyword);
    }

    @Override
    public List<Long> getIdsByUsername(Integer shId, String keyword) {
        return userQueryService.getIdsByUsername(shId, keyword);
    }

    @Override
    public String getPoliticalLandscape(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormField formField = formService.getFieldByProperty(shId, formConfig.getUserPool(), StaticFieldPool.POLITIC_GROUP.getFieldProperty());
        if (formField == null) {
            return null;
        }
        List<String> ans = formField.getOption().stream().map(FormOption::getT).collect(Collectors.toList());
        return JsonUtils.objectToJson(ans);
    }

    @Override
    public List<RegionInfo> getNativeCode(Integer shId) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.selectProperties("nativeCode");
        List<XhyUser> users = userMapper.selectByExample(example);
        List<String> nativeCodes = users.stream().map(XhyUser::getNativeCode).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (nativeCodes.isEmpty()) {
            return new ArrayList<>();
        }
        return regionService.getRegionListByCode(nativeCodes);
    }

    @Override
    public List<XhyUser> searchUser(Integer shId, Integer type, String searchText, Integer limit) {
        return userQueryService.searchUser(shId, type, searchText, limit);
    }

    @Override
    public void updateMobilePrivate(Integer shId, Long userId, Integer mobilePrivate) {
        userWriteService.updateMobilePrivate(shId, userId, mobilePrivate);
    }

    @Override
    public List<XhyUser> getCompanyUser(Integer shId, Long companyId, String keyword) {
        return userQueryService.getCompanyUser(shId, companyId, keyword);
    }

    @Override
    public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
        userWriteService.bindingCompany(shId, userId, companyName, authStatus);
    }

    @Override
    public String getAssociatedCompanyName(Integer shId, Long userId) {
        return userQueryService.getAssociatedCompanyName(shId, userId);
    }

    @Override
    public Long getAssociatedCompanyId(Integer shId, Long userId) {
        return userQueryService.getAssociatedCompanyId(shId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void associateUser(Integer shId, Long userId, String companyName) {
        userWriteService.associateUser(shId, userId, companyName);
    }

    @Override
    public List<XhyUser> getCompanyEmployeeList(Integer shId, Long companyId, Boolean authStatus) {
        return userQueryService.getCompanyEmployeeList(shId, companyId, authStatus);
    }

    @Override
    public void checkMobileWithId(Integer shId, String mobile, Long id) {
        userWriteService.checkMobileWithId(shId, mobile, id);
    }

    @Override
    public XhyUser getOneByIdCard(Integer shId, String theIdCardValue) {
        return userQueryService.getOneByIdCard(shId, theIdCardValue);
    }

    @Override
    public String encrypt(String password) {
        return AESUtil.aesEncrypt(password);
    }

    @Override
    public void updatePassword(XhyPrincipal principal, String password) {
        Long companyId = 0L;
        if (principal.getPrincipalType() == PrincipalType.COMPANY.getType()) {
            companyId = principal.getId();
        }
        if (companyId > 0) {
            XhyCompany updateItem = new XhyCompany();
            updateItem.setId(companyId);
            updateItem.setPassword(encrypt(password));
            companyPoolMapper.updateByPrimaryKeySelective(updateItem);
        } else if (principal.getPrincipalType() == PrincipalType.USER.getType()) {
            XhyUser user = new XhyUser();
            user.setId(principal.getUserId());
            user.setPassword(encrypt(password));
            userMapper.updateByPrimaryKeySelective(user);
        }
    }

    @Override
    public void updateInitPwd(Integer shId, String pwd) {
        userWriteService.updateInitPwd(shId, pwd);
    }

    @Override
    public void resetPwd(Long userId, String pwd) {
        userWriteService.resetPwd(userId, pwd);
    }

    @Override
    public String getUserExcelTemplate(Integer shId, SubjectEnum subjectType) {
        String sheetName = "用户导入模板" + System.currentTimeMillis();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long formId = subjectType == SubjectEnum.PERSON_FIELD_FORM ? formConfig.getUserForm() : formConfig.getCompanyForm();
        List<XhyFormField> fieldList = formService.getFields(shId, formId, true);
        fieldList.removeIf(e -> FormFieldTypeEnum.needHyperlink(e.getParamType()));
        Map<String, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
        List<List<String>> headers = fieldList.stream().map(e -> {
            if (!fieldMap.get(e.getFieldName()).equals(e)) {
                return Collections.singletonList(e.getFieldName() + "-从业");
            }
            return Collections.singletonList(e.getFieldName());
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), sheetName, headers, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                if (BooleanUtils.isTrue(context.getHead())) {
                    WriteCellData<?> cellData = context.getFirstCellData();
                    if (fieldMap.get(cellData.getStringValue()).getRequired()) {
                        WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
            }
        });
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException {
        Map<String, Object> map = Maps.newHashMap();
        List<UserFormDto> list = new ArrayList<>();
        List<Integer> rowIsIncorrect = new ArrayList<>();
        List<Integer> repeatRows = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), new UserImportListener(list, formService, shId));
        read.headRowNumber(1);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        if (list.size() > 1000) {
            throw new ValidateException("单次导入数据建议不超过1000条");
        }
        Map<String, Integer> mobileMap = new HashMap<>();
        Iterator<UserFormDto> iterator = list.iterator();
        int idx = 1;
        while (iterator.hasNext()) {
            UserFormDto user = iterator.next();
            if (StringUtils.isBlank(user.getMobile())) {
                rowIsIncorrect.add(idx);
                iterator.remove();
            } else {
                if (mobileMap.getOrDefault(user.getMobile(), 0) > 0) {
                    repeatRows.add(idx);
                    iterator.remove();
                }
                mobileMap.put(user.getMobile(), mobileMap.getOrDefault(user.getMobile(), 0) + 1);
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importUser(String impKey, Integer shId) {
        Object cache = redisUtil.get(impKey);
        List<UserFormDto> data;
        if (cache != null) {
            try {
                data = JSON.parseArray(cache.toString(), UserFormDto.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            throw new ValidateException("导入预检数据已失效，请重新点击上传！");
        }
        List<String> companyNames = data.stream().map(UserFormDto::getCompanyName).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, Long> companyNameMapCompanyId = getIdMapByCompanyNames(shId, companyNames);
        List<String> mobiles = data.stream().map(UserFormDto::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, XhyUser> existMobile = getByMobiles(shId, mobiles);
        List<UserFormDto> addList = data.stream().filter(e -> !existMobile.containsKey(e.getMobile())).peek(e -> {
            e.setUserId(SequenceUtils.getLongSequence());
            dealBirthdayByIdCard(e, null);
            Long companyId = companyNameMapCompanyId.get(e.getCompanyName());
            e.setCompanyId(companyId);
        }).collect(Collectors.toList());
        List<UserFormDto> updateList = data.stream().filter(e -> existMobile.containsKey(e.getMobile())).peek(e -> {
            XhyUser exist = existMobile.get(e.getMobile());
            dealBirthdayByIdCard(e, exist);
            e.setUserId(exist.getId());
            Long companyId = companyNameMapCompanyId.get(e.getCompanyName());
            e.setCompanyId(companyId);
            if (!Objects.equals(exist.getCompanyId(), e.getCompanyId())) {
                e.setAuthStatus(false);
            }
        }).collect(Collectors.toList());
        if (!addList.isEmpty()) {
            batchInsert(shId, addList);
        }
        if (!updateList.isEmpty()) {
            batchUpdate(shId, updateList);
            List<Long> userIds = updateList.stream().map(UserFormDto::getUserId).collect(Collectors.toList());
            SpringUtil.publishEvent(MemberModifyEvent.builder().shId(shId).userIds(userIds).build());
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("importCount", data.size());
        redisUtil.del(impKey);
        return resultMap;
    }

    private void dealBirthdayByIdCard(UserFormDto userFormDto, XhyUser exist) {
        if (StringUtils.isBlank(userFormDto.getIdCard())) {
            return;
        }
        if (userFormDto.getBirthday() != null) {
            return;
        }
        if (exist != null && exist.getBirthday() != null) {
            return;
        }
        FormFieldBo birthdayField = userFormDto.getFormAnswers().stream().filter(e -> e.getFieldProperty().equals(StaticFieldPool.BIRTHDAY.getFieldProperty())).findAny().orElse(null);
        if (birthdayField == null) {
            return;
        }
        DateTime birthDate = IdcardUtil.getBirthDate(userFormDto.getIdCard());
        birthdayField.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtil.format(birthDate, Constants.STANDARD_DATE_FORMAT))));
        userFormDto.setBirthday(birthDate.toLocalDateTime().toLocalDate());
    }

    @Override
    public void updateAvatar(Integer shId, Long userId, String avatarUrl) {
        userWriteService.updateAvatar(shId, userId, avatarUrl);
    }

    @Override
    public void updateIdPhoto(Integer shId, Long userId, String idPhoto) {
        userWriteService.updateIdPhoto(shId, userId, idPhoto);
    }

    @Override
    public void authCompanyEmployee(Integer shId, Long userId) {
        userWriteService.authCompanyEmployee(shId, userId);
    }

    @Override
    public void batchAuthCompanyEmployee(Integer shId, List<Long> userIds) {
        userWriteService.batchAuthCompanyEmployee(shId, userIds);
    }

    @Override
    public void deleteCompanyEmployee(Integer shId, Long userId) {
        userWriteService.deleteCompanyEmployee(shId, userId);
    }

    @Override
    public void updateDelegateBirthdayLunar(Integer shId, Long userId, Integer isLunarCalendar) {
        userWriteService.updateDelegateBirthdayLunar(shId, userId, isLunarCalendar);
    }

    @Override
    public XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile) {
        return userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
    }

    @Override
    public Integer statUserData(Integer shId, String startDate, String endDate) {
        return userQueryService.statUserData(shId, startDate, endDate);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getUserFields(Integer shId, Long userId, boolean onlyShow) {
        return userWriteService.getUserFields(shId, userId, onlyShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyUser updatePersonInfo(UserFormDto user, String op, boolean checkName, boolean authStatus) {
        return userWriteService.updatePersonInfo(user, op, checkName, authStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyUser> batchUpdatePersonInfo(Integer shId, List<UserFormDto> users, String op, boolean checkName, boolean authStatus) {
        return userWriteService.batchUpdatePersonInfo(shId, users, op, checkName, authStatus);
    }

    @Override
    public void updateWithFields(Integer shId, XhyUser user) {
        userWriteService.updateWithFields(shId, user);
    }

    @Override
    public UserFormDto getUserDetailWithFormAnswer(Long userId) {
        return userWriteService.getUserDetailWithFormAnswer(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(Integer shId, List<UserFormDto> newUser) {
        userWriteService.batchInsert(shId, newUser);
    }

    @Override
    public void batchUpdate(Integer shId, List<UserFormDto> updatedUser) {
        userWriteService.batchUpdate(shId, updatedUser);
    }

    @Override
    public Boolean needImprove(Integer shId, Long userId) {
        return userWriteService.needImprove(shId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyUser insertUser(Integer shId, UserFormDto userInfo) {
        return userWriteService.insertUser(shId, userInfo);
    }

    @Override
    public Map<String, XhyUser> getByIdCards(Integer shId, List<String> idCardList) {
        return userQueryService.getByIdCards(shId, idCardList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markReception(Integer shId, Long userId, Long companyId) {
        userWriteService.markReception(shId, userId, companyId);
    }

    @Override
    public List<FieldStatVo> ageStat(Integer shId, List<Long> userIds) {
        return userQueryService.ageStat(shId, userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePersonInfoWithExpert(UserFullDto user, String op, boolean checkName) {
        user.getUser().setShId(user.getShId());
        userWriteService.updatePersonInfo(user.getUser(), op, checkName, false);
    }

    @Override
    public XhyUser createUserByAuthMobile(Integer shId, String phoneNumber) {
        return userWriteService.createUserByAuthMobile(shId, phoneNumber);
    }

    @Override
    public List<XhyUser> findByEmail(Integer shId, String email) {
        return userQueryService.findByEmail(shId, email);
    }

    @Override
    public List<XhyUser> getByCompanyNameAndPoliticGroup(Integer shId, String companyName, String politicGroup) {
        return userQueryService.getByCompanyNameAndPoliticGroup(shId, companyName, politicGroup);
    }

    private Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNames) {
        if (CollUtil.isEmpty(companyNames)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("companyName", companyNames);
        return companyPoolMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyCompany::getCompanyName, XhyCompany::getId, (a, b) -> a));
    }

    /**
     * 校验用户填写的身份证、手机号是否和已存在信息冲突
     */
    @Override
    public void checkByUniqueFlag(Integer shId, UserFormDto user, Long id) {
        userWriteService.getByUniqueFlag(shId, user, id, null);
    }
}
