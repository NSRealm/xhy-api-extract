package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUser;
import com.shy.common.enums.DataImportNecessaryColumn;
import com.shy.db.service.ExhibitionService;
import com.shy.db.service.FormService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.UserService;
import com.shy.db.vo.ExhibitionUserVo;
import com.shy.db.vo.SignUpByAdminVo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/23
 */
public class ExhibitionUserImportListener extends AnalysisEventListener<Map<Integer, String>> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ExhibitionService exhibitionService;

    private final XhySignUpInfo signUpInfo;

    private final SignUpUserService signUpUserService;

    private final Map<String, XhyFormField> fieldMap;

    private final UserService userService;

    private final List<UserFormDto> list;

    private final Map<Integer, String> headers = new HashMap<>();

    public ExhibitionUserImportListener(ExhibitionService exhibitionService, XhySignUpInfo signUpInfo,
                                        UserService userService, FormService formService, SignUpUserService signUpUserService) {
        this.exhibitionService = exhibitionService;
        this.signUpInfo = signUpInfo;
        this.signUpUserService = signUpUserService;
        this.userService = userService;
        this.list = new ArrayList<>();
        // 导入答案属于展会报名表单，不能使用用户字段池的字段ID写入报名答案。
        List<XhyFormField> fields = formService.getFields(signUpInfo.getShId(), signUpInfo.getFormId(), true);
        fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getFieldName, Function.identity()));
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 0) {
            return;
        }

        List<String> columns = new ArrayList<>(headMap.values());
        logger.info("=======解析excel表头：{}", columns);
        headers.clear();
        headers.putAll(headMap);
        if (!columns.contains(DataImportNecessaryColumn.USERNAME.getColumnName()) ||
                !columns.contains(DataImportNecessaryColumn.MOBILE.getColumnName())) {
            throw new ValidateException("excel解析失败，缺少必要列姓名和手机号！");
        }
        columns.stream().filter(e -> !fieldMap.containsKey(e)).findAny().ifPresent(e -> {
            throw new ValidateException("excel解析失败，表头列：" + e + "不存在系统！");
        });

        super.invokeHeadMap(headMap, context);
    }

    @Override
    public void invoke(Map<Integer, String> guestImportData, AnalysisContext analysisContext) {
        UserFormDto userFormDto = new UserFormDto();
        List<FormFieldBo> fieldBoList = guestImportData.entrySet().stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            String key = headers.get(e.getKey());
            XhyFormField formField = fieldMap.get(key);
            BeanUtils.copyProperties(formField, formFieldBo);
            formFieldBo.setAnswerItems(formFieldBo.dealAnswer(e.getValue(), null, true));
            return formFieldBo;
        }).collect(Collectors.toList());
        userFormDto.setFormAnswers(fieldBoList);
        userFormDto.fillPropertyValues();
        userFormDto.setMobile(StringUtils.trimToNull(userFormDto.getMobile()));
        list.add(userFormDto);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        if (list.isEmpty()) {
            return;
        }
        UserFormDto nullMobile = list.stream().filter(e -> StringUtils.isBlank(e.getMobile())).findAny().orElse(null);
        if (nullMobile != null) {
            int rowIndex = analysisContext.readRowHolder().getRowIndex() + 1;
            throw new ValidateException("第" + rowIndex + "行，手机号码为空！");
        }
        List<String> repeatMobiles = list.stream().map(UserFormDto::getMobile).collect(Collectors.groupingBy(e -> e, Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (!repeatMobiles.isEmpty()) {
            throw new ValidateException("手机号码重复，请去重后重新导入。重复的手机号:" + String.join(",", repeatMobiles));
        }
        List<String> mobiles = list.stream().map(UserFormDto::getMobile).collect(Collectors.toList());
        Map<String, XhyUser> userMap = userService.getByMobiles(signUpInfo.getShId(), mobiles);
        //查询已经报名的UserId
        List<ExhibitionUserVo> exhibitionUsers = exhibitionService.getExhibitionUsers(signUpInfo.getSubjectId());
        Set<Long> existUserIds = exhibitionUsers.stream().map(ExhibitionUserVo::getUserId).collect(Collectors.toSet());

        List<XhySignUpUser> exhibitionUserList = list.stream().map(e -> {
            XhyUser user = userMap.get(e.getMobile());
            //已经报名的过滤掉
            if (user != null && existUserIds.contains(user.getId())) {
                return null;
            }
            XhySignUpUser exhibitionUser = new XhySignUpUser();
            BeanUtils.copyProperties(e, exhibitionUser);
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setAnswers(e.getFormAnswers());
            exhibitionUser.setFormAnswers(answer);
            return exhibitionUser;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (!exhibitionUserList.isEmpty()) {
            SignUpByAdminVo request = new SignUpByAdminVo();
            request.setShId(signUpInfo.getShId());
            request.setSuId(signUpInfo.getId());
            request.setSignUpUserList(exhibitionUserList);
            request.setRecoverExist(false);
            request.setNotifyAttendees(false);
            request.setAdminNote("excel导入");
            signUpUserService.batchSignUpByAdmin(request);
        }
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex() + 1;
        throw new ValidateException("excel解析出错，第" + rowIndex + "行：" + exception.getMessage());
    }
}
