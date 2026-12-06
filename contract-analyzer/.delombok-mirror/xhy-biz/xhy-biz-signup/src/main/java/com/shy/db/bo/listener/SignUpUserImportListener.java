package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.FormService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.vo.SignUpUserImportVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.stream.Collectors;

public class SignUpUserImportListener extends AnalysisEventListener<LinkedHashMap<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpUserImportListener.class);
    private final Integer shId;
    private final FormService formService;
    private final UserService userService;
    private final XhySignUpInfo signUpInfo;
    private final Map<String, XhyFormField> fieldMap = new HashMap<>();
    private final Map<Integer, XhyFormField> headMap = new HashMap<>();
    private final List<SignUpUserImportVo> importVoList;
    private final MemberUserService MemberUserService;
    private final boolean parseOnly;
    private final Integer maxDataRows;
    private final List<Integer> importRowNumbers = new ArrayList<>();

    public SignUpUserImportListener(List<SignUpUserImportVo> importVoList, Integer shId, XhySignUpInfo signUpInfo, FormService formService, UserService userService, MemberUserService memberUserService) {
        this(importVoList, shId, signUpInfo, formService, userService, memberUserService, false, null);
    }

    /**
     * 创建导入监听器；会员端只解析原始报名数据，因此通过开关跳过用户匹配及用户写入。
     */
    public SignUpUserImportListener(List<SignUpUserImportVo> importVoList, Integer shId, XhySignUpInfo signUpInfo, FormService formService, UserService userService, MemberUserService memberUserService, boolean parseOnly, Integer maxDataRows) {
        this.shId = shId;
        this.formService = formService;
        this.userService = userService;
        this.importVoList = importVoList;
        this.signUpInfo = signUpInfo;
        this.MemberUserService = memberUserService;
        this.parseOnly = parseOnly;
        this.maxDataRows = maxDataRows;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 1) {
            return;
        }
        if (headMap == null || headMap.isEmpty()) {
            if (parseOnly) {
                throw new ValidateException("第{}行解析错误，请确认表头是否在excel文件第一行！", rowIndex + 1);
            }
            throw new ValidateException("解析错误，请确认表头是否在excel文件第一行！");
        }
        List<XhyFormField> questions = formService.getFields(shId, signUpInfo.getFormId(), true);
        if (questions == null || questions.isEmpty()) {
            throw new ValidateException("未找到报名配置");
        }
        questions.removeIf(e -> FormFieldTypeEnum.needHyperlink(e.getParamType()));
        Map<String, XhyFormField> map = questions.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e));
        fieldMap.putAll(map);
        if (parseOnly) {
            // 会员端导入必须同时提供姓名和手机号，避免解析成功后在最终报名阶段才暴露身份信息缺失。
            validateRequiredIdentityHeaders(headMap, rowIndex);
        }
        questions.stream().filter(XhyFormField::getRequired).filter(e -> !headMap.containsValue(e.getFieldName())).findAny().ifPresent(e -> {
            String message = parseOnly ? "第{}行缺少必要表头：{}" : "缺少必要表头：{}";
            if (parseOnly) {
                throw new ValidateException(message, rowIndex + 1, e.getFieldName());
            }
            throw new ValidateException(message, e.getFieldName());
        });
        headMap.entrySet().stream().filter(e -> !fieldMap.containsKey(e.getValue())).findAny().ifPresent(e -> {
            String message = parseOnly ? "第{}行报名配置中不存在字段：{}" : "报名配置中不存在字段：{}";
            if (parseOnly) {
                throw new ValidateException(message, rowIndex + 1, e.getValue());
            }
            throw new ValidateException(message, e.getValue());
        });
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            Integer key = entry.getKey();
            String value = entry.getValue();
            XhyFormField formField = fieldMap.get(value);
            this.headMap.put(key, formField);
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (maxDataRows != null && importVoList.size() >= maxDataRows) {
            throw new ImportRowLimitException(rowIndex + 1, maxDataRows);
        }
        UserFormDto user = new UserFormDto();
        List<FormFieldBo> formAnswers = new ArrayList<>();
        SignUpUserImportVo signUpUserImportVo = new SignUpUserImportVo();
        Map<String, String> identityValues = parseOnly ? new HashMap<>() : Collections.emptyMap();
        for (Map.Entry<Integer, String> entry : data.entrySet()) {
            Integer key = entry.getKey();
            String value = entry.getValue();
            XhyFormField field = headMap.get(key);
            if (field == null) {
                String message = parseOnly ? "第{}行未找到表单字段：{}" : "<未找到表单字段：>{}";
                if (parseOnly) {
                    throw new ValidateException(message, rowIndex + 1, entry);
                }
                throw new ValidateException(message, entry);
            }
            if (parseOnly && isIdentityField(field)) {
                identityValues.put(field.getFieldProperty(), value);
            }
            Boolean must = field.getRequired();
            if (must && StringUtils.isBlank(value)) {
                throw new ValidateException("第{}行必填项{}为空，请填写后再进行导入", rowIndex + 1, field.getFieldName());
            }
            //额外字段
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, formFieldBo);
            formFieldBo.setAnswerItems(formFieldBo.dealAnswer(value, null, true));
            formAnswers.add(formFieldBo);
        }
        if (parseOnly) {
            // 表头存在不代表每行有身份数据，逐行拦截空姓名和空手机号。
            validateRequiredIdentityValues(identityValues, rowIndex);
        }
        //删除不需要的信息
        signUpUserImportVo.setUser(user);
        signUpUserImportVo.setConfigList(formAnswers);
        user.setFormAnswers(formAnswers);
        user.fillPropertyValues();
        importVoList.add(signUpUserImportVo);
        importRowNumbers.add(rowIndex + 1);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (parseOnly) {
            // 会员端只做文件内校验，必须在这里提前返回，防止沿用秘书处的用户查询和写入。
            validateParseOnlyDuplicates();
            return;
        }
        importVoList.stream().filter(e -> StringUtils.isNotBlank(e.getUser().getMobile())).collect(Collectors.groupingBy(e -> e.getUser().getMobile())).entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
            throw new ValidateException("excel中存在的重复手机号：{}", e.getKey());
        });
        importVoList.stream().filter(e -> StringUtils.isNotBlank(e.getUser().getIdCard())).collect(Collectors.groupingBy(e -> e.getUser().getIdCard())).entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
            throw new ValidateException("excel中存在的重复身份证号：{}", e.getKey());
        });
        List<String> mobiles = importVoList.stream().filter(e -> StringUtils.isNotBlank(e.getUser().getMobile())).map(e -> e.getUser().getMobile()).collect(Collectors.toList());
        List<String> idCards = importVoList.stream().filter(e -> StringUtils.isNotBlank(e.getUser().getIdCard())).map(e -> e.getUser().getIdCard()).collect(Collectors.toList());
        Map<String, XhyUser> userMobileMap = userService.getByMobiles(shId, mobiles);
        Map<String, XhyUser> userIdCardMap = userService.getByIdCards(shId, idCards);
        List<Long> userIds = userMobileMap.values().stream().map(XhyUser::getId).collect(Collectors.toList());
        List<Long> userIds2 = userIdCardMap.values().stream().map(XhyUser::getId).collect(Collectors.toList());
        userIds.addAll(userIds2);
        Map<Long, XhyUser> userMemberMap = MemberUserService.getByIdsWithMemberInfo(userIds);
        List<UserFormDto> addUsers = new ArrayList<>();
        importVoList.forEach(e -> {
            UserFormDto user = e.getUser();
            XhyUser existMobile = userMobileMap.get(user.getMobile());
            XhyUser existIdCard = userIdCardMap.get(user.getIdCard());
            if (existMobile != null && existIdCard != null && !existIdCard.getId().equals(existMobile.getId())) {
                throw new ValidateException("<手机号码身份证冲突：{}，{}>", user.getMobile(), user.getIdCard());
            }
            if (existMobile == null) {
                existMobile = existIdCard;
            }
            if (existMobile == null) {
                user.setUserId(SequenceUtils.getLongSequence());
                UserFormDto account = new UserFormDto();
                account.setUserId(user.getUserId());
                account.setUsername(user.getUsername());
                account.setMobile(user.getMobile());
                account.setIdCard(user.getIdCard());
                addUsers.add(account);
            } else {
                user.setUserId(existMobile.getId());
                e.setMemberId(userMemberMap.getOrDefault(user.getUserId(), new XhyUser()).getMemberId());
            }
        });
        userService.batchInsert(shId, addUsers);
    }

    /**
     * 判断表单字段是否为会员端导入要求的身份字段。
     */
    private boolean isIdentityField(XhyFormField field) {
        if (field == null) {
            return false;
        }
        return StaticFieldPool.USERNAME.getFieldProperty().equals(field.getFieldProperty()) || StaticFieldPool.MOBILE.getFieldProperty().equals(field.getFieldProperty());
    }

    /**
     * 校验会员端导入模板必须包含姓名、手机号两列。
     */
    private void validateRequiredIdentityHeaders(Map<Integer, String> excelHeadMap, Integer rowIndex) {
        validateRequiredIdentityHeader(excelHeadMap, StaticFieldPool.USERNAME.getFieldProperty(), "姓名", rowIndex);
        validateRequiredIdentityHeader(excelHeadMap, StaticFieldPool.MOBILE.getFieldProperty(), "手机号", rowIndex);
    }

    /**
     * 按固定字段属性查找表头，避免依赖不同报名表单配置中的显示名称。
     */
    private void validateRequiredIdentityHeader(Map<Integer, String> excelHeadMap, String fieldProperty, String fieldName, Integer rowIndex) {
        boolean exists = excelHeadMap.values().stream().map(fieldMap::get).filter(Objects::nonNull).anyMatch(field -> fieldProperty.equals(field.getFieldProperty()));
        if (!exists) {
            throw new ValidateException("第{}行缺少必要表头：{}", rowIndex + 1, fieldName);
        }
    }

    /**
     * 校验会员端导入每一行的姓名和手机号均有值，提前阻断后续无法认人的报名数据。
     */
    private void validateRequiredIdentityValues(Map<String, String> identityValues, Integer rowIndex) {
        validateRequiredIdentityValue(identityValues.get(StaticFieldPool.USERNAME.getFieldProperty()), "姓名", rowIndex);
        validateRequiredIdentityValue(identityValues.get(StaticFieldPool.MOBILE.getFieldProperty()), "手机号", rowIndex);
    }

    /**
     * 统一输出导入行号和字段名，保证会员端解析失败能直接定位 Excel 数据行。
     */
    private void validateRequiredIdentityValue(String value, String fieldName, Integer rowIndex) {
        if (StringUtils.isBlank(value)) {
            throw new ValidateException("第{}行必填项{}为空，请填写后再进行导入", rowIndex + 1, fieldName);
        }
    }

    private void validateParseOnlyDuplicates() {
        validateDuplicateRows("手机号", false);
        validateDuplicateRows("身份证号", true);
    }

    private void validateDuplicateRows(String fieldName, boolean idCard) {
        Map<String, List<Integer>> rowMap = new LinkedHashMap<>();
        // 先在内存中收集重复值对应的 Excel 行号，会员端不需要查询用户表也能给出可定位的错误。
        for (int i = 0; i < importVoList.size(); i++) {
            String value = idCard ? importVoList.get(i).getUser().getIdCard() : importVoList.get(i).getUser().getMobile();
            if (StringUtils.isBlank(value)) {
                continue;
            }
            rowMap.computeIfAbsent(value, key -> new ArrayList<>()).add(importRowNumbers.get(i));
        }
        rowMap.entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
            throw new ValidateException("excel中存在的重复{}：{}，行号：{}", fieldName, e.getKey(), e.getValue());
        });
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        log.error("读取excel出错！", rootCause);
        if (exception instanceof ImportRowLimitException) {
            // 超限提示已包含实际行号，直接沿用文案和接口的校验异常处理。
            throw new ValidateException(exception.getMessage());
        }
        int row = context.readRowHolder().getRowIndex() + 1;
        throw new ValidateException("excel解析失败，第{}行，异常原因：{}", row, exception.getMessage());
    }


    private static class ImportRowLimitException extends ValidateException {
        ImportRowLimitException(int row, int maxDataRows) {
            super("Excel 第 {} 行超出导入上限。请将报名数据调整为 {} 条以内后重新上传。超过 {} 人请分批报名。", row, maxDataRows, maxDataRows);
        }
    }
}
