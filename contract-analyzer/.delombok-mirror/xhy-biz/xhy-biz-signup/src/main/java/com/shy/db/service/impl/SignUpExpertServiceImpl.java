package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dao.XhySignUpExpertMapper;
import com.shy.db.dto.ActivityExpertFormSubmitDto;
import com.shy.db.dto.SignUpExpertSaveDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityExpertFormContextVo;
import com.shy.db.vo.ActivityExpertPreviewVo;
import com.shy.db.vo.SignUpExpertVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SignUpExpertServiceImpl implements SignUpExpertService {

    @Autowired
    private XhySignUpExpertMapper signUpExpertMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private ExpertService expertService;
    @Autowired
    private FormService formService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private ChamberService chamberService;

    private XhySignUpInfo assertSignUp(Integer shId, Long suId) {
        XhySignUpInfo info = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(info == null, "报名配置不存在");
        AssertUtils.error(!Objects.equals(info.getShId(), shId), "无权限操作该报名");
        return info;
    }

    @Override
    public ActivityExpertFormContextVo getActivityExpertFormContextBySuId(Integer shId, Long userId, Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "未找到报名配置");
        AssertUtils.error(!Objects.equals(signUpInfo.getShId(), shId), "无权限访问该报名");
        AssertUtils.error(signUpInfo.getExpertForm() == null, "未配置专家提交表单");

        ZpExpertInfo expert = expertService.getByUserIdAndShId(userId, shId);
        AssertUtils.error(expert == null, "无权限");

        XhySignUpExpert signUpExpert = getOneByExpertAndSuId(shId, suId, expert.getId());
        AssertUtils.error(signUpExpert == null, "无权限");

        ActivityExpertFormContextVo vo = new ActivityExpertFormContextVo();
        vo.setSuId(signUpInfo.getId());
        vo.setSubjectId(signUpInfo.getSubjectId());
        vo.setSignUpType(signUpInfo.getType());
        vo.setSignTitle(signUpInfo.getTitle());
        vo.setExpertForm(signUpInfo.getExpertForm());
        vo.setRecordId(signUpExpert.getId());
        vo.setSignStatus(signUpExpert.getSignStatus());
        vo.setExpertTask(signUpExpert.getExpertTask());
        vo.setLaborFeeItem(signUpExpert.getLaborFeeItem());
        vo.setLaborAmount(signUpExpert.getLaborAmount());
        vo.setExpertContractEnabled(Boolean.TRUE.equals(signUpInfo.getExpertContractEnabled()));
        vo.setExpertInvoiceEnabled(Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled()));
        XhyFormAnswer ans = formService.getAnsByRecordIdLimitOne(shId, signUpInfo.getExpertForm(), signUpExpert.getId());
        List<FormFieldBo> fields;
        if (ans == null) {
            Map<Long, List<FormAnswerItem>> fieldAnswers = expertService.bringFieldAnswers(shId, signUpInfo.getExpertForm(), userId);
            List<XhyFormField> fieldList = formService.getFields(shId, signUpInfo.getExpertForm(), true);
            fields = fieldList.stream().map(XhyFormField::trans2Bo).peek(e -> {
                e.setAnswerItems(fieldAnswers.get(e.getId()));
            }).collect(Collectors.toList());
        } else {
            fields = ans.getAnswers();
        }
        vo.setFields(fields);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitActivityExpertForm(Integer shId, Long userId, ActivityExpertFormSubmitDto dto) {
        List<FormFieldBo> answers = dto.getAnswers();
        AssertUtils.error(CollUtil.isEmpty(answers), "表单答案不能为空");
        XhySignUpExpert signUpExpert = signUpExpertMapper.selectByPrimaryKey(dto.getId());
        AssertUtils.error(signUpExpert == null, "未找到专家记录");
        ZpExpertInfo expert = expertService.getExpertById(signUpExpert.getExpertId());
        AssertUtils.error(expert == null || !Objects.equals(expert.getUserId(),userId), "专家信息有误！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpExpert.getSuId());

        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setFormId(signUpInfo.getExpertForm());
        formAnswer.setRecordId(dto.getId());
        formAnswer.setUserId(userId);
        formAnswer.setAnswers(answers);
        formService.saveAnswers(formAnswer, false);

        signUpExpert = new XhySignUpExpert();
        signUpExpert.setId(dto.getId());
        signUpExpert.setSignStatus(true);
        signUpExpertMapper.updateByPrimaryKeySelective(signUpExpert);

        expertService.updateExpertInfoByForm(expert, answers);
    }

    @Override
    public String refreshExpertCommitCode(Integer shId, Long suId) {
        TkChamber chamber = chamberService.findById(shId);
        String path = "package-activity/pages/expertSubmit/expertSubmit";
        String qrCode = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, shId, suId.toString(), false);
        XhySignUpInfo signUpInfo = new XhySignUpInfo();
        signUpInfo.setId(suId);
        signUpInfo.setExpertCode(qrCode);
        signUpInfoService.updateByIdSelective(signUpInfo, shId);
        return qrCode;
    }

    @Override
    public String exportSignUpExperts(Integer shId, Long suId, Integer page, Integer size, String keyword) {
        List<SignUpExpertVo> list = signUpExpertMapper.getSignUpExperts(shId, suId, keyword);
        list.removeIf(e -> !e.getSignStatus());
        if (list.isEmpty()) {
            throw new BizException("暂无提交数据！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        FormExportDto formExportDto = FormExportDto.builder()
                .formId(signUpInfo.getExpertForm())
                .recordIds(list.stream().map(SignUpExpertVo::getId).collect(Collectors.toList()))
                .needAttachments(false)
                .needCommitInfo(false)
                .shId(shId)
                .build();
        return formService.exportExcel(formExportDto);
    }

    @Override
    public Map<String, Object> pageSignUpExpertsBySuId(Integer shId, Long suId, Integer page, Integer size, String keyword) {
        PageHelper.startPage(page, size);
        List<SignUpExpertVo> list = signUpExpertMapper.getSignUpExperts(shId, suId, keyword);
        Map<String, Object> body = new HashMap<>(2);
        body.put("list", list);
        body.put("total", ((int) PageInfo.of(list).getTotal()));
        return body;
    }

    @Override
    public Map<String, Object> pageActivityExpertsPreview(Integer shId, Long suId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<SignUpExpertVo> source = signUpExpertMapper.getSignUpExperts(shId, suId, null);
        List<ActivityExpertPreviewVo> list = source.stream().map(item -> {
            ActivityExpertPreviewVo preview = new ActivityExpertPreviewVo();
            preview.setId(item.getId());
            preview.setExpertId(item.getExpertId());
            preview.setUsername(item.getUsername());
            preview.setCompanyName(item.getCompanyName());
            preview.setCompanyJob(item.getCompanyJob());
            preview.setIdPhoto(item.getIdPhoto());
            return preview;
        }).collect(Collectors.toList());
        Map<String, Object> body = new HashMap<>(2);
        body.put("list", list);
        body.put("total", ((int) PageInfo.of(source).getTotal()));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Integer shId, Long suId, SignUpExpertSaveDto dto) {
        XhySignUpInfo signUpInfo = assertSignUp(shId, suId);
        Long expertId = dto.getExpertId();
        AssertUtils.error(expertId == null, "专家不能为空");
        normalizeTaskInfo(dto, Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled()));
        XhySignUpExpert exist = getOneByExpertAndSuId(shId, suId, expertId);
        AssertUtils.error(exist != null, "该专家已添加");
        XhySignUpExpert row = new XhySignUpExpert();
        row.setShId(shId);
        row.setSuId(suId);
        row.setId(SequenceUtils.getLongSequence());
        row.setExpertId(expertId);
        row.setExpertTask(dto.getExpertTask());
        row.setLaborFeeItem(dto.getLaborFeeItem());
        row.setLaborAmount(dto.getLaborAmount());
        row.setActualAmount(dto.getActualAmount());
        signUpExpertMapper.insertSelective(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Integer shId, Long suId, Long id, SignUpExpertSaveDto dto) {
        XhySignUpInfo signUpInfo = assertSignUp(shId, suId);
        normalizeTaskInfo(dto, Boolean.TRUE.equals(signUpInfo.getExpertInvoiceEnabled()));
        XhySignUpExpert row = signUpExpertMapper.selectByPrimaryKey(id);
        AssertUtils.error(row == null || Boolean.TRUE.equals(row.getDeleted()), "记录不存在");
        AssertUtils.error(!Objects.equals(row.getShId(), shId) || !Objects.equals(row.getSuId(), suId), "无权限");

        XhySignUpExpert update = new XhySignUpExpert();
        update.setId(id);
        update.setShId(shId);
        update.setSuId(suId);
        update.setExpertTask(dto.getExpertTask());
        update.setLaborFeeItem(dto.getLaborFeeItem());
        update.setLaborAmount(dto.getLaborAmount());
        update.setActualAmount(dto.getActualAmount());
        update.setUpdateTime(new java.util.Date());
        AssertUtils.error(signUpExpertMapper.updateTaskInfo(update) != 1, "活动专家任务更新失败");
    }

    private void normalizeTaskInfo(SignUpExpertSaveDto dto, boolean expertInvoiceEnabled) {
        dto.setExpertTask(StringUtils.trim(dto.getExpertTask()));
        dto.setLaborFeeItem(StringUtils.trimToNull(dto.getLaborFeeItem()));
        AssertUtils.error(StringUtils.isBlank(dto.getExpertTask()), "专家任务不能为空");
        AssertUtils.error(expertInvoiceEnabled && StringUtils.isBlank(dto.getLaborFeeItem()), "劳务费用事项不能为空");
        AssertUtils.error(expertInvoiceEnabled && dto.getLaborAmount() == null, "发放劳务费不能为空");
        AssertUtils.error(dto.getLaborAmount() != null && dto.getLaborAmount().signum() <= 0, "发放劳务费必须大于0");
        AssertUtils.error(dto.getActualAmount() != null && dto.getActualAmount().signum() <= 0, "实发金额必须大于0");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFlowConfig(Integer shId, Long suId, Boolean expertContractEnabled, Boolean expertInvoiceEnabled) {
        assertSignUp(shId, suId);
        if (Boolean.TRUE.equals(expertInvoiceEnabled)) {
            ZPExample example = new ZPExample(XhySignUpExpert.class);
            example.selectProperties("id", "laborFeeItem", "laborAmount");
            example.createCriteria()
                    .andEqualTo("shId", shId)
                    .andEqualTo("suId", suId)
                    .andEqualTo("deleted", false);
            List<XhySignUpExpert> experts = signUpExpertMapper.selectByExample(example);
            boolean hasIncompleteInvoiceInfo = experts.stream().anyMatch(expert ->
                    StringUtils.isBlank(expert.getLaborFeeItem())
                            || expert.getLaborAmount() == null
                            || expert.getLaborAmount().signum() <= 0);
            AssertUtils.error(hasIncompleteInvoiceInfo, "开启劳务发票代开前，请先完善所有专家的劳务费用事项和发放劳务费");
        }
        XhySignUpInfo update = new XhySignUpInfo();
        update.setId(suId);
        update.setExpertContractEnabled(Boolean.TRUE.equals(expertContractEnabled));
        update.setExpertInvoiceEnabled(Boolean.TRUE.equals(expertInvoiceEnabled));
        signUpInfoService.updateByIdSelective(update, shId);
    }

    private XhySignUpExpert getOneByExpertAndSuId(Integer shId, Long suId, Long expertId) {
        ZPExample example = new ZPExample(XhySignUpExpert.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("suId", suId)
                .andEqualTo("expertId", expertId)
                .andEqualTo("deleted", false);
       return signUpExpertMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Integer shId, Long suId, Long id) {
        assertSignUp(shId, suId);
        AssertUtils.error(id == null, "记录不存在");
        XhySignUpExpert row = signUpExpertMapper.selectByPrimaryKey(id);
        AssertUtils.error(row == null || Boolean.TRUE.equals(row.getDeleted()), "记录不存在");
        AssertUtils.error(!Objects.equals(row.getShId(), shId) || !Objects.equals(row.getSuId(), suId), "无权限");
        signUpExpertMapper.logicDeleteById(id);
    }
}
