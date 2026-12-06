package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.AESUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.FormService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局用户池表单读写（actor 域，依赖 xhy-biz-form）。
 */
@Component
public class UserPoolFormSupport {

    @Autowired
    private FormService formService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private XhyUserMapper userMapper;

    public void saveUserFormAnswer(Integer shId, XhyUser user) {
        UserFormDto userFormDto = new UserFormDto();
        Long userId = null;
        if (user != null) {
            BeanUtils.copyProperties(user, userFormDto);
            userId = user.getId();
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setRecordId(userId);
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setShId(shId);
        formAnswer.setAnswer(userFormDto.assembleAnswerMap());
        formService.saveUserFieldAnswer(formAnswer);
    }

    public void createUserPoolAnswerForMobile(Integer shId, Long userId, String mobile) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setRecordId(userId);
        formAnswer.setCreateTime(new Date());
        formAnswer.setId(SequenceUtils.getLongSequence());
        Map<String, List<FormAnswerItem>> ansMap = new HashMap<>();
        ansMap.put(StaticFieldPool.MOBILE.getId().toString(), Collections.singletonList(new FormAnswerItem(mobile)));
        formAnswer.setAnswer(ansMap);
        formService.batchInsertAnswer(Collections.singletonList(formAnswer));
    }

    public Map<Long, List<List<FormFieldBo>>> getUserFields(Integer shId, Long userId, boolean onlyShow) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getFieldsWithAnswer(shId, formConfig.getUserPool(), userId, onlyShow);
    }

    public void savePersonFormAnswer(Integer shId, Long userId, UserFormDto user) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setRecordId(userId);
        answer.setFormId(formConfig.getUserPool());
        answer.setShId(shId);
        if (CollUtil.isNotEmpty(user.getFormAnswers())) {
            answer.setAnswers(user.getFormAnswers());
            formService.saveAnswers(answer, false);
        } else {
            answer.setAnswer(user.assembleAnswerMap());
            formService.saveUserFieldAnswer(answer);
        }
    }

    public void batchUpsertUserFormAnswers(Integer shId, List<UserFormDto> users, List<XhyUser> persistedUsers) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long userPoolFormId = formConfig.getUserPool();
        List<XhyFormAnswer> mapOnlyAnswers = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            UserFormDto user = users.get(i);
            XhyUser persisted = persistedUsers.get(i);
            if (CollUtil.isNotEmpty(user.getFormAnswers())) {
                XhyFormAnswer answer = new XhyFormAnswer();
                answer.setRecordId(persisted.getId());
                answer.setFormId(userPoolFormId);
                answer.setShId(shId);
                answer.setAnswers(user.getFormAnswers());
                formService.saveAnswers(answer, false);
            } else {
                XhyFormAnswer answer = new XhyFormAnswer();
                answer.setRecordId(persisted.getId());
                answer.setFormId(userPoolFormId);
                answer.setShId(shId);
                answer.setAnswer(user.assembleAnswerMap());
                mapOnlyAnswers.add(answer);
            }
        }
        if (!mapOnlyAnswers.isEmpty()) {
            formService.batchUpsertAnswer(mapOnlyAnswers, false);
        }
    }

    public void batchInsertUserFormAnswers(Integer shId, List<UserFormDto> newUser) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = newUser.stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setRecordId(e.getUserId());
            formAnswer.setFormId(formConfig.getUserPool());
            formAnswer.setAnswer(e.assembleAnswerMap());
            return formAnswer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
    }

    public void batchUpdateUserFormAnswers(Integer shId, List<UserFormDto> updatedUser) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = updatedUser.stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setRecordId(e.getUserId());
            formAnswer.setFormId(formConfig.getUserPool());
            formAnswer.setAnswer(e.assembleAnswerMap());
            return formAnswer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
    }

    public Boolean needImprove(Integer shId, Long userId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getUserBasicInfoForm() == null) {
            return false;
        }
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getUserBasicInfoForm(), true);
        List<XhyFormField> requiredFields = fields.stream().filter(XhyFormField::getRequired).collect(Collectors.toList());
        if (requiredFields.isEmpty()) {
            return false;
        }
        List<XhyFormField> subFormFields = requiredFields.stream()
                .filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode()))
                .collect(Collectors.toList());
        for (XhyFormField subFormField : subFormFields) {
            XhyFormAnswer subFormAns = formService.getAnsByRecordIdLimitOne(shId, subFormField.getRefForm(), userId);
            if (subFormAns == null) {
                return true;
            }
            FormFieldBo emptyField = subFormAns.getFormAnswers().stream()
                    .filter(e -> e.getRequired() && StringUtils.isBlank(e.getAnswer()))
                    .findAny().orElse(null);
            if (emptyField != null) {
                return true;
            }
        }
        XhyFormAnswer userFormAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), userId);
        if (userFormAnswer == null || CollUtil.isEmpty(userFormAnswer.getAnswers())) {
            return true;
        }
        Set<String> answered = userFormAnswer.getAnswers().stream().filter(e -> StringUtils.isNotBlank(e.getAnswer()))
                .map(FormFieldBo::getAnswerMapKey)
                .collect(Collectors.toSet());
        return requiredFields.stream().anyMatch(e -> !answered.contains(e.getAnswerMapKey()));
    }

    public UserFormDto getUserDetailWithFormAnswer(Long userId) {
        XhyUser user = userQueryService.getById(userId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(user.getShId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(user.getShId(), formConfig.getUserPool(), userId);
        UserFormDto userFormDto = new UserFormDto();
        BeanUtils.copyProperties(user, userFormDto);
        userFormDto.setUserId(userId);
        userFormDto.setFormAnswers(formAnswer.getAnswers());
        return userFormDto;
    }

    public void saveUserFormAnswerFromDto(Integer shId, Long userId, UserFormDto userInfo) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setRecordId(userId);
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setShId(shId);
        formAnswer.setAnswer(userInfo.assembleAnswerMap());
        formService.saveUserFieldAnswer(formAnswer);
    }

    /**
     * 写用户池表单答案，**只补空**：库里已有非空答案的字段不参与写入（merge 后原值保留）。
     * <p>
     * 用于报名提交这类「顺带采集资料」的场景：顺手把缺的补齐，不能把会员已维护的资料冲掉。
     */
    public void saveUserFormAnswerFillMissing(Integer shId, Long userId, UserFormDto userInfo) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getUserPool() == null) {
            return;
        }
        Map<String, List<FormAnswerItem>> answerMap = userInfo.assembleAnswerMap();
        if (CollUtil.isEmpty(answerMap)) {
            return;
        }
        XhyFormAnswer exist = formService.getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), userId);
        if (exist != null && CollUtil.isNotEmpty(exist.getAnswer())) {
            Map<String, List<FormAnswerItem>> existAnswer = exist.getAnswer();
            // 已有非空答案的 key 直接不传：saveUserFieldAnswer 是 merge，没传的 key 原样保留在库里
            answerMap.entrySet().removeIf(entry -> hasAnswer(existAnswer.get(entry.getKey())));
        }
        if (answerMap.isEmpty()) {
            return;
        }
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setRecordId(userId);
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setShId(shId);
        formAnswer.setAnswer(answerMap);
        formService.saveUserFieldAnswer(formAnswer);
    }

    /** 答案项里有非空内容，才算「库里已有值」 */
    private boolean hasAnswer(List<FormAnswerItem> items) {
        return CollUtil.isNotEmpty(items) && items.stream()
                .anyMatch(item -> item != null && StringUtils.isNotBlank(item.getAnswer()));
    }

    /**
     * 批量写用户池表单答案，只补空；用于批量报名时避免逐用户查答案、逐用户写库。
     */
    public void saveUserFormAnswerFillMissingBatch(Integer shId, List<UserFormDto> userInfos) {
        if (CollUtil.isEmpty(userInfos)) {
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getUserPool() == null) {
            return;
        }
        List<Long> userIds = userInfos.stream()
                .map(UserFormDto::getUserId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        // 一次取出现有答案，后面按 recordId 判断哪些字段已有值
        Map<Long, XhyFormAnswer> existMap = formService.getAnsByRecordIds(shId, formConfig.getUserPool(), userIds)
                .stream()
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
        List<XhyFormAnswer> answerList = new ArrayList<>();
        for (UserFormDto userInfo : userInfos) {
            if (userInfo == null || userInfo.getUserId() == null || userInfo.getUserId() <= 0) {
                continue;
            }
            Map<String, List<FormAnswerItem>> answerMap = userInfo.assembleAnswerMap();
            if (CollUtil.isEmpty(answerMap)) {
                continue;
            }
            XhyFormAnswer exist = existMap.get(userInfo.getUserId());
            if (exist != null && CollUtil.isNotEmpty(exist.getAnswer())) {
                Map<String, List<FormAnswerItem>> existAnswer = exist.getAnswer();
                // 已有非空答案的 key 不传，批量 merge 时原值保留
                answerMap.entrySet().removeIf(entry -> hasAnswer(existAnswer.get(entry.getKey())));
            }
            if (answerMap.isEmpty()) {
                continue;
            }
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setRecordId(userInfo.getUserId());
            formAnswer.setFormId(formConfig.getUserPool());
            formAnswer.setShId(shId);
            formAnswer.setAnswer(answerMap);
            answerList.add(formAnswer);
        }
        if (!answerList.isEmpty()) {
            formService.batchUpsertAnswer(answerList, false);
        }
    }

    public Map<String, String> getUserPoolFieldAnswerByProperty(Integer shId, Long userId) {
        Map<String, String> result = new HashMap<>();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getUserPool() == null) {
            return result;
        }
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), userId);
        if (formAnswer == null || CollUtil.isEmpty(formAnswer.getAnswer())) {
            return result;
        }
        return formAnswer.getAnswers().stream()
                .collect(Collectors.toMap(
                        e -> StrUtil.isNotBlank(e.getFieldProperty()) ? e.getFieldProperty() : String.valueOf(e.getId()),
                        FormFieldBo::getAnswer, (a, b) -> a));
    }

    /**
     * 协会配置的个人初始密码（AES 密文）；未配置返回空串，口径与单位 getEncryptedDefaultCompanyPwd 一致。
     */
    public String getEncryptedDefaultUserPwd(Integer shId) {
        if (shId == null || shId <= 0) {
            return "";
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig != null && StringUtils.isNotBlank(globalConfig.getUserPwd())) {
            return AESUtil.aesEncrypt(globalConfig.getUserPwd());
        }
        return "";
    }

    /**
     * 建号后补个人初始密码：未配置初始密码时不动；已有密码的账号由调用方跳过，不覆盖。
     * 对应单位侧 initCompanyPassword。
     */
    public void initUserPassword(Integer shId, Long userId) {
        if (shId == null || shId <= 0 || userId == null || userId <= 0) {
            return;
        }
        String encrypt = getEncryptedDefaultUserPwd(shId);
        if (StringUtils.isBlank(encrypt)) {
            return;
        }
        XhyUser user = new XhyUser();
        user.setId(userId);
        user.setPassword(encrypt);
        user.setUpdateTime(new Date());
        userMapper.updateByPrimaryKeySelective(user);
    }

    /**
     * 批量建号前统一带初始密码（导入/补录走这里），口径对应单位 batchInsert。
     * 只填空密码，已有密码不覆盖；按协会缓存配置，避免逐条查库。
     */
    public void fillDefaultUserPassword(List<XhyUser> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        Map<Integer, String> pwdCache = new HashMap<>(4);
        for (XhyUser user : users) {
            if (user == null || user.getShId() == null || user.getShId() <= 0) {
                continue;
            }
            if (StringUtils.isNotBlank(user.getPassword())) {
                continue;
            }
            String encrypt = pwdCache.computeIfAbsent(user.getShId(), this::getEncryptedDefaultUserPwd);
            if (StringUtils.isNotBlank(encrypt)) {
                user.setPassword(encrypt);
            }
        }
    }

    /**
     * 设置个人初始密码：写协会配置（明文，与单位 company_pwd 一致），并把本协会空密码的个人回填为该密码。
     * 回填条件与单位 updateInitPwd 逐字同构：已有密码不重置。
     */
    public void updateInitPwd(Integer shId, String pwd) {
        String encrypt = AESUtil.aesEncrypt(pwd);
        XhyGlobalConfig config = new XhyGlobalConfig();
        config.setId(shId);
        config.setUserPwd(pwd);
        chamberConfigService.updateGlobalConfig(config);

        XhyUser updateItem = new XhyUser();
        updateItem.setPassword(encrypt);
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        // 已有个人密码的不重置
        Example.Criteria blankPwd = example.createCriteria().andIsNull("password").orEqualTo("password", "");
        example.and(blankPwd);
        userMapper.updateByExampleSelective(updateItem, example);
    }

}
