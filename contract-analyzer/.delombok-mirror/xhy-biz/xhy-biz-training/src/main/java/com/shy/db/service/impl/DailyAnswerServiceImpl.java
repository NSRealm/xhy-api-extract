package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RegionCache;
import com.shy.common.vo.DailyAnswerQuestionStatVo;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.DailyAnswerUserDataVo;
import com.shy.common.vo.DailyAnswerUserRankVo;
import com.shy.db.entity.TkActivityWxacode;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.entity.ZpExaminationSetting;
import com.shy.db.enums.ExaminationQuestionType;
import com.shy.db.service.ActivityWxacodeService;
import com.shy.db.service.DailyAnswerService;
import com.shy.db.service.ExaminationService;
import com.shy.db.vo.DailyAnswerQuestionStatExportVo;
import com.shy.db.vo.DailyAnswerRegionRankExportVo;
import com.shy.db.vo.DailyAnswerUserRankExportVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2024年07月16日 15:06:00
 */
@Service
public class DailyAnswerServiceImpl implements DailyAnswerService {

    @Resource
    private ExaminationService examinationService;

    @Resource
    private COSClientUtils cosClientUtils;

    @Resource
    private ActivityWxacodeService wxCodeService;

    @Override
    public void createExamination(ZpExamination examination) {
        examination.setType(3);
        examination.setBitSwitch(2);
        examinationService.createExamination(examination);
        wxCodeService.tryGenCode(examination.getShId(), WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey(), examination.getId());
    }

    @Override
    public void createExamination(ZpExamination examination, Integer shId) {
        // 创建入口的租户只认登录态，请求体里的 shId 不参与落库
        examination.setShId(shId);
        createExamination(examination);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getSignUpCode(Integer shId, Long examinationId) {
        ZpExamination examination = examinationService.getExaminationById(examinationId);
        AssertUtils.error(!Objects.equals(examination.getShId(), shId)
                || !Objects.equals(examination.getType(), 3)
                || Boolean.TRUE.equals(examination.getDeleted()), "未找到每日答题");
        TkActivityWxacode code = wxCodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey(), examinationId);
        AssertUtils.error(code == null || StringUtils.isBlank(code.getRegisterCode()), "二维码生成失败，请稍后重试");
        return code.getRegisterCode();
    }

    @Override
    public void deleteExamination(Long examinationId) {
        ZpExamination examination = examinationService.getExaminationById(examinationId);
        examinationService.deleteExamination(examinationId);
        if (examination != null) {
            wxCodeService.logicDeleteByTypeAndSubjectId(examination.getShId(),
                    WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey(), examinationId);
        }
    }

    @Override
    public void deleteExamination(Long examinationId, Integer shId) {
        // 删除前先按登录租户校验归属，避免只凭 id 删除其它协会的每日答题
        requireDailyAnswer(examinationId, shId);
        deleteExamination(examinationId);
    }

    @Override
    public void updateExamination(ZpExamination examination) {
        examination.setType(3);
        examination.setBitSwitch(2);
        examinationService.updateExamination(examination);
    }

    @Override
    public void updateExamination(ZpExamination examination, Integer shId) {
        // 先校验被编辑的考试属于当前租户，再强制用登录租户覆盖请求体
        requireDailyAnswer(examination.getId(), shId);
        examination.setShId(shId);
        updateExamination(examination);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size) {
        return examinationService.getDailyAnswerExaminationList(shId, page, size);
    }

    @Override
    public ZpExamination getDetail(Long examinationId) {
        ZpExamination detail = examinationService.getDetail(examinationId);
        detail.getFormalSettings().removeIf(e -> !ExaminationQuestionType.subjectiveQuestion().contains(e.getQuestionType()));
        return detail;
    }

    @Override
    public ZpExamination getDetail(Long examinationId, Integer shId) {
        ZpExamination detail = requireDailyAnswer(examinationId, shId);
        detail.getFormalSettings().removeIf(e -> !ExaminationQuestionType.subjectiveQuestion().contains(e.getQuestionType()));
        return detail;
    }

    @Override
    public void updatePublishStatus(Long examinationId, Boolean publishStatus) {
        examinationService.updatePublishStatus(examinationId, publishStatus);
    }

    @Override
    public void updatePublishStatus(Long examinationId, Boolean publishStatus, Integer shId) {
        // 上线/下线也属于写操作，必须先校验每日答题归属
        requireDailyAnswer(examinationId, shId);
        updatePublishStatus(examinationId, publishStatus);
    }

    @Override
    public Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireIds, Integer examinationType) {
        Map<Integer, ZpExaminationSetting> examinationSettingMap = examinationService.getExaminationSetting(examinationId, questionnaireIds, examinationType);
        examinationSettingMap.entrySet().removeIf(e -> !ExaminationQuestionType.subjectiveQuestion().contains(e.getKey()));
        return examinationSettingMap;
    }

    @Override
    public Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireIds,
                                                                     Integer examinationType, Integer shId) {
        // 编辑已有考试时校验归属；新建时 examinationId 为空，只按题库读取题型数量
        if (examinationId != null) {
            requireDailyAnswer(examinationId, shId);
        }
        return getExaminationSetting(examinationId, questionnaireIds, examinationType);
    }

    @Override
    public Map<String, Object> getUserRank(Long examinationId, Integer shId, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>(2);
        PageHelper.startPage(page, size);
        List<DailyAnswerUserRankVo> userRank = examinationService.getUserRank(shId, examinationId);
        if (userRank.isEmpty()) {
            return map;
        }
        List<Long> userIds = userRank.stream().map(DailyAnswerUserRankVo::getUserId).collect(Collectors.toList());
        List<DailyAnswerUserRankVo> userLastAnswerTime = examinationService.getUserLastAnswerTime(userIds, examinationId);
        Map<Long, Date> dateMap = userLastAnswerTime.stream().collect(Collectors.toMap(UserFormDto::getUserId, DailyAnswerUserRankVo::getLastAnswerTime));
        userRank.forEach(e -> {
            e.setLastAnswerTime(dateMap.get(e.getUserId()));
            e.setRegionName(RegionCache.getFullRegionName(e.getUserRegion()));
        });

        map.put("list", userRank);
        map.put("total", ((int) PageInfo.of(userRank).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> userAnswerRecord(Long userId, Integer shId, Long examinationId, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>(2);
        PageHelper.startPage(page, size);
        List<ZpExaminationResult> resultList = examinationService.getExaminationResultByUserIdAndExamId(shId, userId, examinationId);
        if (resultList.isEmpty()) {
            return map;
        }
        ZpExamination examination = examinationService.getExaminationById(examinationId);
        resultList.forEach(e -> e.setPrecision(BigDecimal.valueOf(e.getScore() * 100.0)
                .divide(BigDecimal.valueOf(examination.getFullCredit()), 1, RoundingMode.HALF_UP)));
        map.put("list", resultList);
        map.put("total", ((int) PageInfo.of(resultList).getTotal()));
        return map;
    }

    @Override
    public List<DailyAnswerRegionRankVo> regionRank(Integer shId, Long examinationId, Date startTime, Date endTime, boolean periodStat) {
        return examinationService.regionRank(shId, examinationId, startTime, endTime, periodStat);
    }

    @Override
    public String exportUserRank(Long examinationId, Integer shId) {
        List<DailyAnswerUserRankVo> userRank = examinationService.getUserRank(shId, examinationId);
        if (CollUtil.isEmpty(userRank)) {
            throw new ValidateException("暂无数据可导出！");
        }
        List<Long> userIds = userRank.stream().map(DailyAnswerUserRankVo::getUserId).collect(Collectors.toList());
        List<DailyAnswerUserRankVo> userLastAnswerTime = examinationService.getUserLastAnswerTime(userIds, examinationId);
        Map<Long, Date> dateMap = new HashMap<>();
        userLastAnswerTime.forEach(e -> dateMap.put(e.getUserId(), e.getLastAnswerTime()));
        userRank.forEach(e -> {
            e.setLastAnswerTime(dateMap.get(e.getUserId()));
            e.setRegionName(RegionCache.getFullRegionName(e.getUserRegion()));
        });

        List<DailyAnswerUserRankExportVo> exportList = userRank.stream().map(item -> {
            DailyAnswerUserRankExportVo vo = new DailyAnswerUserRankExportVo();
            vo.setRank(item.getRank());
            vo.setNickname(item.getNickname());
            vo.setUsername(item.getUsername());
            vo.setRegionName(item.getRegionName());
            vo.setCompanyName(item.getCompanyName());
            vo.setCompanyJob(item.getCompanyJob());
            vo.setMobile(item.getMobile());
            vo.setTotalScore(item.getTotalScore());
            vo.setLastAnswerTime(item.getLastAnswerTime() == null ? ""
                    : DateUtil.format(item.getLastAnswerTime(), DatePattern.NORM_DATETIME_PATTERN));
            return vo;
        }).collect(Collectors.toList());

        ZpExamination examination = examinationService.getExaminationById(examinationId);
        String title = examination != null && examination.getTitle() != null ? examination.getTitle() : "每日答题";
        byte[] bytes = ExcelUtils.writeExcel(exportList, "个人排行", null, DailyAnswerUserRankExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, title + "-个人排行", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String exportRegionRank(Integer shId, Long examinationId, Date startTime, Date endTime) {
        List<DailyAnswerRegionRankVo> regionRank = regionRank(shId, examinationId, startTime, endTime, true);
        if (CollUtil.isEmpty(regionRank)) {
            throw new ValidateException("暂无数据可导出！");
        }

        List<DailyAnswerRegionRankExportVo> exportList = regionRank.stream().map(item -> {
            DailyAnswerRegionRankExportVo vo = new DailyAnswerRegionRankExportVo();
            vo.setRegionName(item.getRegionName());
            vo.setAccountUser(item.getAccountUser() == null ? 0 : item.getAccountUser());
            vo.setIncreaseUser(item.getIncreaseUser() == null ? 0 : item.getIncreaseUser());
            vo.setPartakeNum(item.getPartakeNum() == null ? 0 : item.getPartakeNum());
            vo.setScore(item.getScore() == null ? 0D : item.getScore());
            vo.setPrecision(item.getPrecision() == null ? "0" : item.getPrecision().toPlainString());
            return vo;
        }).collect(Collectors.toList());

        ZpExamination examination = examinationService.getExaminationById(examinationId);
        String title = examination != null && examination.getTitle() != null ? examination.getTitle() : "每日答题";
        byte[] bytes = ExcelUtils.writeExcel(exportList, "地区排行", null, DailyAnswerRegionRankExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, title + "-地区排行", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public List<DailyAnswerQuestionStatVo> questionStat(Integer shId, Long examinationId, Date startTime, Date endTime) {
        return examinationService.questionStat(shId, examinationId, startTime, endTime);
    }

    @Override
    public String exportQuestionStat(Integer shId, Long examinationId, Date startTime, Date endTime) {
        List<DailyAnswerQuestionStatVo> list = questionStat(shId, examinationId, startTime, endTime);
        if (CollUtil.isEmpty(list)) {
            throw new ValidateException("暂无数据可导出！");
        }
        List<DailyAnswerQuestionStatExportVo> exportList = list.stream().map(item -> {
            DailyAnswerQuestionStatExportVo vo = new DailyAnswerQuestionStatExportVo();
            vo.setQuestionTitle(item.getQuestionTitle());
            vo.setQuestionTypeName(item.getQuestionTypeName());
            vo.setAnswerTimes(item.getAnswerTimes() == null ? 0 : item.getAnswerTimes());
            vo.setRightTimes(item.getRightTimes() == null ? 0 : item.getRightTimes());
            vo.setPrecision(item.getPrecision() == null ? "0" : item.getPrecision().toPlainString());
            return vo;
        }).collect(Collectors.toList());

        ZpExamination examination = examinationService.getExaminationById(examinationId);
        String title = examination != null && examination.getTitle() != null ? examination.getTitle() : "每日答题";
        byte[] bytes = ExcelUtils.writeExcel(exportList, "题目统计", null, DailyAnswerQuestionStatExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, title + "-题目统计", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public DailyAnswerUserDataVo userDetail(Integer shId, Long examinationId, Long userId) {
        return examinationService.dailyAnswerUserDetail(shId, examinationId, userId);
    }

    /**
     * 管理端每日答题统一归属校验：必须属于当前租户且类型为每日答题。
     */
    private ZpExamination requireDailyAnswer(Long examinationId, Integer shId) {
        ZpExamination examination = examinationService.getDetail(examinationId, shId);
        AssertUtils.error(!Objects.equals(examination.getType(), 3)
                || Boolean.TRUE.equals(examination.getDeleted()), "未找到每日答题");
        return examination;
    }

}
