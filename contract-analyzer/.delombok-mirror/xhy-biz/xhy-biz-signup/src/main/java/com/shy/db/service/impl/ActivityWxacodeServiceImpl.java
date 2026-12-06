package com.shy.db.service.impl;

import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dao.TkActivityWxacodeMapper;
import com.shy.db.entity.TkActivityWxacode;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.ActivityWxacodeService;
import com.shy.db.service.ChamberService;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/24
 */
@Service
public class ActivityWxacodeServiceImpl implements ActivityWxacodeService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityWxacodeServiceImpl.class);
    /**
     * 现场收款码的小程序落地页：扫码后进入输入金额页
     */
    private static final String COLLECT_PAGE_PATH = "package-activity/pages/collect/collect";
    @Autowired
    private TkActivityWxacodeMapper codeMapper;
    @Resource
    private ChamberService chamberService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;

    @Override
    public TkActivityWxacode selectByActivityId(Integer shId, Integer activityId) {
        return selectByTypeAndSubjectId(shId, WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(), Long.valueOf(activityId));
    }

    @Override
    public TkActivityWxacode selectByTypeAndSubjectId(Integer shId, Integer type, Long subjectId) {
        ZPExample example = new ZPExample(TkActivityWxacode.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("subjectId", subjectId).andEqualTo("deleted", 0);
        return codeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<TkActivityWxacode> selectByTypeAndSubjectIds(Integer shId, Integer type, List<Long> subjectIds) {
        if (shId == null || type == null || subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(TkActivityWxacode.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andIn("subjectId", subjectIds).andEqualTo("deleted", 0);
        return codeMapper.selectByExample(example);
    }

    @Override
    public int insert(TkActivityWxacode wxCode) {
        return codeMapper.insertSelective(wxCode);
    }

    @Override
    public void update(TkActivityWxacode wxCode) {
        codeMapper.updateByPrimaryKeySelective(wxCode);
    }

    /**
     * 根据业务类型生成对应的二维码
     * @param shId 协会id
     * @param type 业务类型
     * @param subjectId 业务id
     * @return
     */
    @DataSource(DataSourceType.WRITE)
    @Override
    public TkActivityWxacode genCode(Integer shId, Integer type, Long subjectId) {
        return genCode(shId, type, subjectId, false);
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public TkActivityWxacode genCode(Integer shId, Integer type, Long subjectId, boolean includeCheckInCode) {
        AssertUtils.error(shId == null || type == null || subjectId == null, "生成二维码参数不能为空");
        //判断有没有二维码
        TkActivityWxacode wxCode = selectByTypeAndSubjectId(shId, type, subjectId);
        // 活动开启打卡时打卡码才算必需；调用方显式要求补码（页面打开打卡开关、活动还没保存）时同样按必需处理
        boolean checkInRequired = includeCheckInCode || isActivityCheckInRequired(shId, type, subjectId);
        //如果所有的码都已经生成，直接返回
        if (wxCode != null && !wxCode.needGenCode(checkInRequired)) {
            return wxCode;
        }
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "未找到协会信息");
        //数据库没有对应的数据，准备写入一条新的记录
        if (wxCode == null) {
            wxCode = new TkActivityWxacode();
            wxCode.setShId(shId);
            wxCode.setUpdateTime(new Date());
            wxCode.setCreateTime(new Date());
            wxCode.setDeleted(0);
            wxCode.setSubjectId(subjectId);
        }
        //生成空的小程序码
        if (WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey() == type) {
            buildActivityCode(wxCode, chamber, subjectId, checkInRequired);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey());
        } else if (WxCodeTypeEnum.WX_CODE_COURSE.getKey() == type) {
            buildCourseCode(wxCode, chamber, subjectId);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_COURSE.getKey());
        } else if (WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey() == type) {
            buildExaminationCode(wxCode, chamber, subjectId);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey());
        } else if (WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey() == type) {
            buildKnowledgeRaceCode(wxCode, chamber, subjectId);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey());
        } else if (WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey() == type) {
            buildDailyAnswerCode(wxCode, chamber, subjectId);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey());
        }
        // 页面显式要求补打卡码却没拿到图片（小程序令牌 / 微信 / COS 失败）：直接报错。
        // 否则接口仍返回 200 但缺打卡码，前端只能笼统提示「生成失败」，排查时分不清是哪一类码没出
        if (includeCheckInCode && StringUtils.isBlank(wxCode.getCheckInCode())) {
            throw new BizException("打卡二维码生成失败，请稍后重试");
        }
        if (wxCode.getId() == null) {
            insert(wxCode);
        } else {
            wxCode.setUpdateTime(new Date());
            update(wxCode);
        }
        return wxCode;
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public void tryGenCode(Integer shId, Integer type, Long subjectId) {
        try {
            genCode(shId, type, subjectId);
        } catch (Exception e) {
            log.error("生成二维码失败, shId={}, type={}, subjectId={}", shId, type, subjectId, e);
        }
    }

    @Override
    public String getCollectCode(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return null;
        }
        TkActivityWxacode wxCode = selectByActivityId(shId, activityId);
        return wxCode == null ? null : wxCode.getCollectCode();
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public String genCollectCode(Integer shId, Integer activityId) {
        AssertUtils.error(shId == null || activityId == null, "生成收款码参数不能为空");
        TkActivityWxacode wxCode = selectByActivityId(shId, activityId);
        // 不受限码永久有效，已有码直接复用；重复生成只会白白多占一张图，且旧图无法回收
        if (wxCode != null && StringUtils.isNotBlank(wxCode.getCollectCode())) {
            return wxCode.getCollectCode();
        }
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "未找到协会信息");
        // 活动可能还没生成过任何码，先补一条记录，避免后续重复插入
        if (wxCode == null) {
            wxCode = new TkActivityWxacode();
            wxCode.setShId(shId);
            wxCode.setType(WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey());
            wxCode.setSubjectId(Long.valueOf(activityId));
            wxCode.setDeleted(0);
            wxCode.setCreateTime(new Date());
            wxCode.setUpdateTime(new Date());
            insert(wxCode);
        }
        String collectCode;
        try {
            // scene 只放活动 id（远小于 32 字符），落地页 package-activity/pages/collect/collect 自行解析
            collectCode = wxQrCodeUtil.getWxaCodeUnLimitChecked(chamber.getAppid(), chamber.getSecret(), COLLECT_PAGE_PATH, shId, String.valueOf(activityId), false);
        } catch (Exception e) {
            log.error("生成活动收款码失败, shId={}, activityId={}", shId, activityId, e);
            throw new BizException("收款码生成失败，请稍后重试");
        }
        AssertUtils.error(StringUtils.isBlank(collectCode), "收款码生成失败，请稍后重试");
        wxCode.setCollectCode(collectCode);
        wxCode.setUpdateTime(new Date());
        update(wxCode);
        return collectCode;
    }

    /**
     * 活动二维码生成
     * @param wxCode
     * @param chamber
     * @param activityId
     * @param checkInRequired 是否要求打卡码：活动库配置已开启打卡，或调用方显式要求补码
     */
    private void buildActivityCode(TkActivityWxacode wxCode, TkChamber chamber, Long activityId, boolean checkInRequired) {
        String path = "pages/activity/detail/activityDetail?id=" + activityId + "&isLive=1";
        String path2 = "pages/activity/detail/activityDetail?id=" + activityId;
        String checkOutCodePath = "pages/activity/detail/activityDetail?id=" + activityId + "&checkOut=1";
        // 打卡码：落地活动详情页后自动打卡（免签名、免提交，可重复）
        String checkInCodePath = "pages/activity/detail/activityDetail?id=" + activityId + "&checkIn=1";
        //生成活动小程序码（活动现场二维码）
        if (StringUtils.isBlank(wxCode.getActivityWxacode())) {
            String aCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
            wxCode.setActivityWxacode(aCodeRes);
        }
        //生成活动小程序码(活动二维码，非现场报名)
        if (StringUtils.isBlank(wxCode.getRegisterCode())) {
            String rCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path2, chamber.getId(), false);
            wxCode.setRegisterCode(rCodeRes);
        }
        //生成活动小程序码 签退码
        if (StringUtils.isBlank(wxCode.getCheckOutCode())) {
            String checkOutCode = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), checkOutCodePath, chamber.getId(), false);
            wxCode.setCheckOutCode(checkOutCode);
        }
        //生成活动小程序码 打卡码（活动未开启打卡时不生成，避免给存量活动凭空多出一张码）
        if (checkInRequired && StringUtils.isBlank(wxCode.getCheckInCode())) {
            String checkInCode = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), checkInCodePath, chamber.getId(), false);
            wxCode.setCheckInCode(checkInCode);
        }
    }

    /**
     * 活动是否开启了「签到打卡」：非活动类二维码（课程/考试等）恒为 false。
     * 经 SPI 只读活动最小字段，避免 signup 域直接依赖活动域。
     */
    private boolean isActivityCheckInRequired(Integer shId, Integer type, Long subjectId) {
        if (shId == null || type == null || subjectId == null || WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey() != type) {
            return false;
        }
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(shId, subjectId);
        return activity != null && Boolean.TRUE.equals(activity.getCheckIn());
    }

    /**
     * 生成课程二维码
     * @param wxCode
     * @param chamber
     * @param courseId
     */
    private void buildCourseCode(TkActivityWxacode wxCode, TkChamber chamber, Long courseId) {
        String path = "package-training/pages/content/content?id=" + courseId;
        //生成课程报名二维码
        if (StringUtils.isBlank(wxCode.getRegisterCode())) {
            String aCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
            wxCode.setRegisterCode(aCodeRes);
        }
    }

    /**
     * 生成考试二维码
     * @param wxCode
     * @param chamber
     * @param examinationId
     */
    private void buildExaminationCode(TkActivityWxacode wxCode, TkChamber chamber, Long examinationId) {
        String path = "package-training/pages/examDetail/examDetail?id=" + examinationId;
        //生成考试报名二维码
        if (StringUtils.isBlank(wxCode.getRegisterCode())) {
            String aCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
            wxCode.setRegisterCode(aCodeRes);
        }
    }

    /**
     * 生成知识竞赛二维码
     */
    private void buildKnowledgeRaceCode(TkActivityWxacode wxCode, TkChamber chamber, Long raceId) {
        String path = "package-race/pages/raceDetail/raceDetail?id=" + raceId;
        if (StringUtils.isBlank(wxCode.getRegisterCode())) {
            String aCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
            wxCode.setRegisterCode(aCodeRes);
        }
    }

    /**
     * 生成每日答题二维码
     */
    private void buildDailyAnswerCode(TkActivityWxacode wxCode, TkChamber chamber, Long examinationId) {
        String path = "package-daily/pages/dailyDetail/dailyDetail?id=" + examinationId;
        if (StringUtils.isBlank(wxCode.getRegisterCode())) {
            String aCodeRes = wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
            wxCode.setRegisterCode(aCodeRes);
        }
    }

    /**
     * 根据类型和业务id 逻辑删除
     * @param shId
     * @param type
     * @param subjectId
     * @return
     */
    @Override
    public boolean logicDeleteByTypeAndSubjectId(Integer shId, Integer type, Long subjectId) {
        ZPExample example = new ZPExample(TkActivityWxacode.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("subjectId", subjectId);
        TkActivityWxacode wxacode = new TkActivityWxacode();
        wxacode.setDeleted(1);
        return codeMapper.updateByExampleSelective(wxacode, example) > 0;
    }
}
