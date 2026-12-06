package com.declare.util;

import cn.hutool.core.collection.CollUtil;
import com.declare.entity.bo.XhyExpertReviewSubmissionBo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 计算专家评审得分工具类
 * @createTime 2026年06月03日 12:12:00
 */
public class ExpertCommentScoreUtils {


    public static List<XhyExpertReviewSubmissionBo> trimMean(List<XhyExpertReviewSubmissionBo> list, Boolean isTrimMean) {
        //开启了去掉最高分最低分
        if (isTrimMean != null && isTrimMean && list.size() > 2) {
            BigDecimal max = list.stream().map(XhyExpertReviewSubmissionBo::finalScore).max(BigDecimal::compareTo).orElse(null);
            BigDecimal min = list.stream().map(XhyExpertReviewSubmissionBo::finalScore).min(BigDecimal::compareTo).orElse(null);
            list.stream().filter(e -> max.equals(e.finalScore())).findFirst().ifPresent(list::remove);
            list.stream().filter(e -> min.equals(e.finalScore())).findFirst().ifPresent(list::remove);
        }
        return list;
    }

    /**
     * 计算平均分
     */
    public static BigDecimal computeAvg(List<XhyExpertReviewSubmissionBo> processLogs, Boolean isTrimMean){
        if(CollUtil.isEmpty(processLogs)){
            return BigDecimal.ZERO;
        }
        // 校对员、作废提交、无有效分数（仅填写意见）不参与汇总
        processLogs.removeIf(e -> Boolean.TRUE.equals(e.getIsChecker())
                || Objects.equals(e.getSubmitStatus(), -1)
                || e.finalScore() == null);
        if(CollUtil.isEmpty(processLogs)){
            return BigDecimal.ZERO;
        }
        processLogs = trimMean(processLogs, isTrimMean);
        if(CollUtil.isEmpty(processLogs)){
            return BigDecimal.ZERO;
        }
        return processLogs.stream()
                .map(XhyExpertReviewSubmissionBo::finalScore)
                .reduce(BigDecimal::add).orElse(BigDecimal.ZERO)
                .divide(BigDecimal.valueOf(processLogs.size()), 2, RoundingMode.HALF_UP);
    }
}
