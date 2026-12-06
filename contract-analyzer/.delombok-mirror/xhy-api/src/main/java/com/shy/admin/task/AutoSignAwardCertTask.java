package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.CertService;
import com.shy.db.service.SignUpCertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 自动发证
 * @createTime 2026年1月15日 16:26:00
 */
@Component
public class AutoSignAwardCertTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AutoSignAwardCertTask.class);
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CertService certService;
    @Autowired
    private SignUpCertService signUpCertService;
    private static final String SIGN_CERT_AWARD_RETRY_PREFIX = Constants.SIGN_CERT_AWARD + ":retry:";
    private static final int MAX_RETRY_COUNT = 5;
    private static final long RETRY_KEY_EXPIRE_SECONDS = 24 * 60 * 60L;

    /**
     * 自动发证
     */
    @Scheduled(fixedDelay = 30 * 1000)
    public void autoInvoiceTask() {
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        Set<Object> signUserIdObjs = redisUtil.sGet(Constants.SIGN_CERT_AWARD);
        if (CollUtil.isEmpty(signUserIdObjs)) {
            return;
        }
        List<Long> signUserIds = signUserIdObjs.stream().filter(Objects::nonNull).map(e -> Long.parseLong(e.toString())).collect(Collectors.toList());
        if (CollUtil.isEmpty(signUserIds)) {
            return;
        }
        // 走写库加载候选及配置，避免业务刚提交时从库延迟导致误判未找到或未达标而被永久移出队列。
        List<XhySignUpUser> signUpUserList = signUpCertService.loadSignUpUsersForCertAward(signUserIds);
        Map<Long, List<XhySignUpUser>> map = signUpUserList.stream().collect(Collectors.groupingBy(XhySignUpUser::getSuId));
        Map<Long, XhySignUpInfo> signInfoMap = signUpCertService.loadSignUpInfosForCertAward(new ArrayList<>(map.keySet()));
        Set<Long> processedIds = new HashSet<>();
        Set<Long> loadedIds = signUpUserList.stream().map(XhySignUpUser::getId).collect(Collectors.toSet());
        signUserIds.stream().filter(id -> !loadedIds.contains(id)).forEach(processedIds::add);
        for (Map.Entry<Long, List<XhySignUpUser>> entry : map.entrySet()) {
            XhySignUpInfo signUpInfo = signInfoMap.get(entry.getKey());
            List<Long> groupedIds = entry.getValue().stream().map(XhySignUpUser::getId).collect(Collectors.toList());
            if (signUpInfo == null || signUpInfo.getCertId() == null || signUpInfo.getCertId() == 0) {
                processedIds.addAll(groupedIds);
                continue;
            }
            // 新发证条件只用于活动和培训；独立考试、继续教育沿用考试通过入队后的原处理。
            List<XhySignUpUser> eligibleUsers = Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType()) || Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()) ? signUpCertService.filterAwardEligibleUsers(signUpInfo, entry.getValue()) : entry.getValue();
            Set<Long> eligibleIds = eligibleUsers.stream().map(XhySignUpUser::getId).collect(Collectors.toSet());
            groupedIds.stream().filter(id -> !eligibleIds.contains(id)).forEach(processedIds::add);
            if (eligibleUsers.isEmpty()) {
                continue;
            }
            awardCert(signUpInfo, eligibleUsers, processedIds);
        }
        if (!processedIds.isEmpty()) {
            redisUtil.setRemove(Constants.SIGN_CERT_AWARD, processedIds.toArray());
            clearRetryCounts(processedIds);
        }
    }

    private void awardCert(XhySignUpInfo signUpInfo, List<XhySignUpUser> eligibleUsers, Set<Long> processedIds) {
        List<XhySignUpUser> pendingUsers = new ArrayList<>(eligibleUsers.size());
        for (XhySignUpUser user : eligibleUsers) {
            if (user.getMcId() != null && user.getMcId() > 0) {
                processedIds.add(user.getId());
            } else {
                pendingUsers.add(user);
            }
        }
        if (pendingUsers.isEmpty()) {
            return;
        }
        Set<Long> failedIds = new LinkedHashSet<>();
        List<BatchCreateCertBo> certBoList;
        try {
            certBoList = signUpCertService.buildAutoAwardCertBos(signUpInfo, pendingUsers, failedIds);
        } catch (Exception e) {
            log.error("===报名自动发证读取组装报错,suId:{},{}", signUpInfo.getId(), e.getMessage(), e);
            Set<Long> retryIds = new LinkedHashSet<>(failedIds);
            pendingUsers.stream().map(XhySignUpUser::getId).forEach(retryIds::add);
            for (Long retryId : retryIds) {
                if (recordRetryAndCheckExceeded(signUpInfo.getId(), retryId)) {
                    processedIds.add(retryId);
                }
            }
            return;
        }
        // 单条数据缺失或组装异常走有限次重试，达到上限后才移出队列；不得随同组已成功人员直接清除。
        for (Long failedId : failedIds) {
            if (recordRetryAndCheckExceeded(signUpInfo.getId(), failedId)) {
                processedIds.add(failedId);
            }
        }
        if (CollUtil.isEmpty(certBoList)) {
            return;
        }
        try {
            List<ZpMemberCert> memberCerts = signUpCertService.createCertAndBindSignUsers(signUpInfo.getShId(), signUpInfo.getCertId(), certBoList);
            certBoList.stream().map(BatchCreateCertBo::getSignUserId).filter(Objects::nonNull).forEach(processedIds::add);
            try {
                certService.batchGenMcQrCode(signUpInfo.getShId(), memberCerts);
            } catch (Exception e) {
                // 证书及报名绑定已提交，二维码异步任务投递失败不能触发整组重复建证。
                log.error("===报名自动发证二维码异步生成失败,suId:{},certCount:{}", signUpInfo.getId(), memberCerts.size(), e);
            }
        } catch (Exception e) {
            // 业务提交成功但落库发证失败时保留已组装候选有限次重试，达到上限后移出队列防止死循环阻断任务。
            log.error("===报名自动发证报错,suId:{},{}", signUpInfo.getId(), e.getMessage(), e);
            for (BatchCreateCertBo bo : certBoList) {
                if (bo.getSignUserId() != null && recordRetryAndCheckExceeded(signUpInfo.getId(), bo.getSignUserId())) {
                    processedIds.add(bo.getSignUserId());
                }
            }
        }
    }

    private boolean recordRetryAndCheckExceeded(Long suId, Long signUserId) {
        String retryKey = SIGN_CERT_AWARD_RETRY_PREFIX + signUserId;
        try {
            Long count = redisUtil.incr(retryKey, 1);
            redisUtil.expire(retryKey, RETRY_KEY_EXPIRE_SECONDS);
            if (count != null && count >= MAX_RETRY_COUNT) {
                log.error("===报名自动发证达到最大重试次数({})，移出队列待人工补发,suId:{},signUserId:{}", MAX_RETRY_COUNT, suId, signUserId);
                return true;
            }
        } catch (Exception ex) {
            log.warn("===报名自动发证记录重试次数失败,suId:{},signUserId:{}", suId, signUserId, ex);
        }
        return false;
    }

    private void clearRetryCounts(Collection<Long> signUserIds) {
        if (CollUtil.isEmpty(signUserIds)) {
            return;
        }
        try {
            String[] retryKeys = signUserIds.stream().filter(Objects::nonNull).map(id -> SIGN_CERT_AWARD_RETRY_PREFIX + id).toArray(String[]::new);
            if (retryKeys.length > 0) {
                redisUtil.del(retryKeys);
            }
        } catch (Exception ex) {
            log.warn("===报名自动发证清理重试计数失败", ex);
        }
    }
}
