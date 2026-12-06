package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.ExpertCommentProcessLog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 计算专家评审得分工具类
 * @createTime 2026年06月03日 12:12:00
 */
public class ExpertCommentScoreUtils {


    public static List<ExpertCommentProcessLog> trimMean(List<ExpertCommentProcessLog> list, Boolean isTrimMean) {
        //开启了去掉最高分最低分
        if (isTrimMean != null && isTrimMean && list.size() > 2) {
            BigDecimal max = list.stream().map(ExpertCommentProcessLog::finalScore).max(BigDecimal::compareTo).orElse(null);
            BigDecimal min = list.stream().map(ExpertCommentProcessLog::finalScore).min(BigDecimal::compareTo).orElse(null);
            list.stream().filter(e -> max.equals(e.finalScore())).findFirst().ifPresent(list::remove);
            list.stream().filter(e -> min.equals(e.finalScore())).findFirst().ifPresent(list::remove);
        }
        return list;
    }

    /**
     * 计算平均分
     */
    public static BigDecimal computeAvg(List<ExpertCommentProcessLog> processLogs, Boolean isTrimMean){
        if(CollUtil.isEmpty(processLogs)){
            return BigDecimal.ZERO;
        }
        processLogs = trimMean(processLogs, isTrimMean);
        //移除无效数据，不占平均个数
        processLogs.removeIf(e -> e.getIsChecker() || e.getOperateStatus() == null || e.getOperateStatus() == -1);
        if(CollUtil.isEmpty(processLogs)){
            return BigDecimal.ZERO;
        }
        return processLogs.stream()
                .map(ExpertCommentProcessLog::finalScore)
                .reduce(BigDecimal::add).orElse(BigDecimal.ZERO)
                .divide(BigDecimal.valueOf(processLogs.size()), 2, RoundingMode.HALF_UP);
    }
}
