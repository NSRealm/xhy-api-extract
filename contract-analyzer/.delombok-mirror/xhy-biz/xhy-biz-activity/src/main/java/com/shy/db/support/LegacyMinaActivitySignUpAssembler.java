package com.shy.db.support;

import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.SignUpInfoService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 老版 mina（&lt;5.5.0）专用组装器。
 * <p>
 * 将 {@link XhySignUpInfo} 的报名字段回填到 {@link XhyActivity} 的 {@code @Transient} 字段，
 * 保持老版本小程序对扁平 JSON 的兼容。
 * <p>
 * <b>禁止</b>在 Admin / MMS / PcWeb / 开放接口 / 新版 mina（≥5.5.0）路径中注入使用，
 * 上述端统一使用 {@link com.shy.db.vo.ActivityDetailVo} 双轨结构。
 * <p>
 * 待绝大多数客户小程序升级至 ≥5.5.0 后，连同老接口一并删除。
 */
@Component
public class LegacyMinaActivitySignUpAssembler {

    public void enrichActivity(XhyActivity activity, SignUpInfoService signUpInfoService) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(
                activity.getId().longValue(), SignUpTypeEnum.ACTIVITY.getType());
        mergeToActivity(activity, signUpInfo);
    }

    public void enrichActivities(List<XhyActivity> activityList, SignUpInfoService signUpInfoService) {
        if (activityList == null || activityList.isEmpty()) {
            return;
        }
        List<?> subjectIds = activityList.stream()
                .map(XhyActivity::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (subjectIds.isEmpty()) {
            return;
        }
        List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(subjectIds, SignUpTypeEnum.ACTIVITY.getType());
        Map<Long, XhySignUpInfo> infoMap = signUpInfos.stream()
                .collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e, (a, b) -> a));
        mergeToActivities(activityList, infoMap);
    }

    public void mergeToActivities(List<XhyActivity> activityList, Map<Long, XhySignUpInfo> infoMap) {
        if (activityList == null || activityList.isEmpty()) {
            return;
        }
        activityList.forEach(activity -> {
            XhySignUpInfo signUpInfo = infoMap.getOrDefault(activity.getId().longValue(), new XhySignUpInfo());
            mergeToActivity(activity, signUpInfo);
        });
    }

    public void mergeToActivity(XhyActivity activity, XhySignUpInfo signUpInfo) {
        if (signUpInfo == null || signUpInfo.getId() == null) {
            return;
        }
        activity.setSuId(signUpInfo.getId());
        activity.setRegistrationBeginsTime(signUpInfo.getStartTime());
        activity.setRegistrationEndTime(signUpInfo.getEndTime());
        activity.setLiveAudit(signUpInfo.getLiveAudit());
        activity.setNeedAudit(signUpInfo.getNeedAudit());
        activity.setCanCancel(signUpInfo.getCanCancel());
        activity.setFeeDesc(signUpInfo.getFeeDesc());
        activity.setFeeRemark(signUpInfo.getFeeRemark());
        activity.setCertId(signUpInfo.getCertId());
        activity.setDivideDelayDay(signUpInfo.getDivideDelayDay());
        activity.setCanMultiRegister(signUpInfo.getCanMultiRegister());
        activity.setCanSelfRegister(signUpInfo.getCanSelfRegister());
        activity.setCanCodeBuy(signUpInfo.getCanCodeBuy());
        activity.setRegistrationNum(signUpInfo.getRegistrationLimit());
        activity.setNeedSignCredit(signUpInfo.getNeedSignCredit());
        activity.setOpenDiscount(signUpInfo.getOpenDiscount());
        activity.setOpenOfferDiscount(signUpInfo.getOpenOfferDiscount());
        activity.setMultiRegisterLimit(signUpInfo.getMultiRegisterLimit());
        activity.setNeedCertId(signUpInfo.getNeedCertId());
    }

    /**
     * V3 双轨详情：报名配置只放在 {@link XhySignUpInfo}，清除 activity 上 legacy 报名 Transient，避免与 signUpInfo 重复。
     */
    public void clearSignUpTransientFields(XhyActivity activity) {
        if (activity == null) {
            return;
        }
        activity.setSuId(null);
        activity.setRegistrationBeginsTime(null);
        activity.setRegistrationEndTime(null);
        activity.setLiveAudit(null);
        activity.setNeedAudit(null);
        activity.setCanCancel(null);
        activity.setFeeDesc(null);
        activity.setFeeRemark(null);
        activity.setCertId(null);
        activity.setDivideDelayDay(null);
        activity.setCanMultiRegister(null);
        activity.setCanSelfRegister(null);
        activity.setCompanyAuditRequired(null);
        activity.setCanCodeBuy(null);
        activity.setRegistrationNum(null);
        activity.setNeedSignCredit(null);
        activity.setOpenDiscount(null);
        activity.setOpenOfferDiscount(null);
        activity.setMultiRegisterLimit(null);
        activity.setNeedCertId(null);
    }
}
