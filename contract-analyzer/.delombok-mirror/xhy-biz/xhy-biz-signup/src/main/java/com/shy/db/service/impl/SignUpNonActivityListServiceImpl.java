package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.export.excel.exp.SignUpUserExportBo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyListColumnConfig;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.ListColumnConfigService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.SignUpFeeService;
import com.shy.db.service.SignUpFormService;
import com.shy.db.service.SignUpNonActivityListService;
import com.shy.db.service.SignUpUserBasicService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 非活动类报名列表查询服务实现（signup 域）。
 * 逻辑自上提自装配层 ActivityUserServiceImpl（继续教育报名列表三方法 + 私有助手），
 * 依赖全部走 signup 域内子服务（Basic/Fee/Form）与 form/chamber/member 域直连，不依赖装配层。
 *
 * @author lxl
 */
@Service
public class SignUpNonActivityListServiceImpl implements SignUpNonActivityListService {

    @Resource
    private SignUpUserBasicService signUpUserBasicService;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Resource
    private SignUpFormService signUpFormService;
    @Resource
    private FormService formService;
    @Resource
    private ListColumnConfigService listColumnConfigService;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private MemberUserService memberUserService;

    @Override
    public Map<String, Object> getNonActivitySignUpList(SignUpSearchBo searchBo, boolean isCheckCoverMobile) {
        List<XhySignUpUser> list = selectList(searchBo, true);
        int total = CollUtil.isEmpty(list) ? 0 : (int) PageInfo.of(list).getTotal();
        if (CollUtil.isEmpty(list)) {
            Map<String, Object> empty = Maps.newHashMap();
            empty.put("list", Collections.emptyList());
            empty.put("total", total);
            return empty;
        }
        Integer shId = searchBo.getShId();
        Long formId = searchBo.getFormId();
        memberUserService.disposeJobName(shId, list);
        list.forEach(e -> e.setAdminNote(e.getAdminNote() == null ? "" : e.getAdminNote()));
        signUpFeeService.setFeeInfo(list);
        formService.setListColumnFormAnswers(shId, formId, list, false);
        checkListCover(shId, list, isCheckCoverMobile, formId);
        Map<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("total", total);
        return map;
    }

    @Override
    public List<XhySignUpUser> listNonActivitySignUpUsers(SignUpSearchBo searchBo) {
        List<XhySignUpUser> list = selectList(searchBo, false);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        Integer shId = searchBo.getShId();
        memberUserService.disposeJobName(shId, list);
        list.forEach(e -> e.setAdminNote(e.getAdminNote() == null ? "" : e.getAdminNote()));
        signUpFeeService.setFeeInfo(list);
        return list;
    }

    @Override
    public String nonActivitySignUserListForExport(SignUpSearchBo searchBo, List<XhySignUpUser> userList, Long taskId,
                                                   int subType, Long subjectId, Integer signUpType, List<Long> columnIds,
                                                   String exportTitle, boolean needAttachments) {
        if (CollUtil.isEmpty(userList)) {
            throw new ValidateException("暂无数据！");
        }
        Integer shId = searchBo.getShId();
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(shId, subType,
                ListColumnTypeEnum.SIGNUP.getType(), subjectId, signUpType);
        if (CollUtil.isNotEmpty(columnIds)) {
            Map<Long, XhyListColumnConfig> colMap = columnConfigs.stream()
                    .collect(Collectors.toMap(XhyListColumnConfig::getFieldId, e -> e, (a, b) -> a));
            columnConfigs = columnIds.stream().map(colMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        }
        if (CollUtil.isEmpty(columnConfigs)) {
            throw new ValidateException("导出表头不能为空！");
        }
        List<FormFieldBo> showColumns = columnConfigs.stream()
                .filter(config -> config != null && Boolean.TRUE.equals(config.getShow()))
                .filter(e -> !Objects.equals("checkButton", e.getProp()))
                .filter(e -> !Objects.equals("registrationId", e.getProp()))
                .map(XhyListColumnConfig::trans2Field)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(showColumns)) {
            throw new ValidateException("导出表头不能为空！");
        }
        // bug 8014：列表与导出统一读报名快照列，不再做"表单缺列就用用户资料兜底"的补充
        Set<String> userProfileFallbackProps = Collections.emptySet();
        // 附件文件名用报名表单姓名/证件号
        signUpFormService.fillPersonalInfoFromSignForm(shId, searchBo.getFormId(), userList);
        List<Long> signUserIds = userList.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<SignUpUserExportBo> exportBos = new ArrayList<>();
        for (XhySignUpUser signUpUser : userList) {
            SignUpUserExportBo exportBo = new SignUpUserExportBo();
            BeanUtils.copyProperties(signUpUser, exportBo);
            if (signUpUser.getRegistrationTime() != null) {
                exportBo.setRegistrationTime(DateUtil.format(signUpUser.getRegistrationTime(), DatePattern.NORM_DATETIME_PATTERN));
            }
            if (signUpUser.getCreateTime() != null) {
                exportBo.setCreateTime(DateUtil.format(signUpUser.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
            }
            if (signUpUser.getExpireTime() != null) {
                exportBo.setExpireTime(DateUtil.format(signUpUser.getExpireTime(), DatePattern.NORM_DATETIME_PATTERN));
            }
            if (signUpUser.getValidDays() != null) {
                exportBo.setValidDays(String.valueOf(signUpUser.getValidDays()));
            }
            if (signUpUser.getRegistrationStatus() != null) {
                exportBo.setRegistrationStatus(RegistrationStatusEnum.getDescByStatus(signUpUser.getRegistrationStatus()));
            }
            if (signUpUser.getGender() != null) {
                exportBo.setGender(GenderEnum.getByGender(signUpUser.getGender()));
            }
            exportBo.setRequestId(signUpUser.getRequestId() == null ? "" : String.valueOf(signUpUser.getRequestId()));
            exportBo.setUserProfileFallbackProps(userProfileFallbackProps);
            exportBos.add(exportBo);
        }
        FormExportDto formExportDto = FormExportDto.builder()
                .shId(shId)
                .columnConfigs(showColumns)
                .formId(searchBo.getFormId())
                .recordIds(signUserIds)
                .exportTitle(exportTitle)
                .needCommitInfo(false)
                .isUpdateAttachmentSize(true)
                .taskId(taskId)
                .bizProps(exportBos)
                .needAttachments(needAttachments)
                .build();
        return formService.exportByColumn(formExportDto);
    }


    /**
     * 非活动报名列表查询：更多搜索条件与关键词先经表单答案搜索反查 recordId，再走报名用户列表查询。
     */
    private List<XhySignUpUser> selectList(SignUpSearchBo searchBo, Boolean needPage) {
        searchBo.checkSortField();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            List<Long> recordIds;
            try {
                recordIds = formService.searchRecord(searchBo.getShId(), searchBo.getFormId(), searchBo.getSearchCondition(), true);
            } catch (Exception e) {
                return new ArrayList<>(0);
            }
            recordIds = searchBo.getActUserIds() == null ? recordIds : new ArrayList<>(CollUtil.intersection(recordIds, searchBo.getActUserIds()));
            if (recordIds.isEmpty()) {
                return new ArrayList<>(0);
            }
            searchBo.setActUserIds(recordIds);
        }
        // bug 8014：综合搜索改为由 SQL 按报名时快照列（姓名/手机号/单位名称/姓名首字母）匹配，
        // 不再反查报名表单答案，因此关键字原样保留给 SQL
        if (needPage) {
            PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        }

        return signUpUserBasicService.getActivityUserList(searchBo);
    }



    /**
     * 根据配置判断是否添加掩码
     *
     * @param shId               协会id
     * @param list               报名信息列表
     * @param isCheckCoverMobile 是否检查手机号掩码
     * @param formId
     */
    private void checkListCover(Integer shId, List<XhySignUpUser> list, Boolean isCheckCoverMobile, Long formId) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //判断手机号是否需要掩码
        boolean isCoverMobile;
        if (isCheckCoverMobile == null || !isCheckCoverMobile) {
            isCoverMobile = false;
        } else {
            //如需要检查 则获取配置
            XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
            if (chamberSetting != null && chamberSetting.getListCoverMobile() != null) {
                isCoverMobile = chamberSetting.getListCoverMobile();
            } else {
                isCoverMobile = true;
            }
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        Long mobileField = fields.stream().filter(e -> StaticFieldPool.MOBILE.getFieldProperty().equals(e.getFieldProperty()))
                .map(XhyFormField::getId)
                .findAny().orElse(null);
        Long idCardField = fields.stream().filter(e -> StaticFieldPool.ID_CARD.getFieldProperty().equals(e.getFieldProperty()))
                .map(XhyFormField::getId)
                .findAny().orElse(null);
        //遍历添加掩码
        for (XhySignUpUser item : list) {
            //手机号添加掩码
            if (isCoverMobile && StrUtil.isNotBlank(item.getMobile())) {
                item.setMobile(DesensitizedUtil.mobilePhone(item.getMobile()));
            }
            //身份证添加掩码
            if (isCoverMobile && StrUtil.isNotBlank(item.getIdCard())) {
                item.setIdCard(DesensitizedUtil.idCardNum(item.getIdCard(), 3, 4));
            }
            item.getFieldAnswers().forEach((key, value) -> {
                if (isCoverMobile && Objects.equals(mobileField, key)) {
                    value.forEach(f -> f.setAnswer(DesensitizedUtil.mobilePhone(f.getAnswer())));
                }
                if (isCoverMobile && Objects.equals(idCardField, key)) {
                    value.forEach(f -> f.setAnswer(DesensitizedUtil.idCardNum(f.getAnswer(), 3, 4)));
                }
            });
        }
    }
}
