package com.shy.db.service.support;

import com.shy.db.dto.MultiFeeDto;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpExamination;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MMS 考试目录报名准入规则。
 *
 * <p>目录详情与报名提交共用同一判定，避免链接直达或旧页面提交绕过考试下架、截止等状态。
 * 规则只读入参，不依赖 Spring/Mapper，便于按 L4 做纯内存验证。
 */
public final class MmsExamRegistrationGuard {

    /** 独立考试类型；培训考试 4、继续教育考试 5 不能从 MMS 考试目录报名。 */
    private static final int INDEPENDENT_EXAM_TYPE = 1;

    /** 补考费用票种；常规首报不选它，补考仍只走小程序链路。 */
    private static final int RESIT_FEE_TYPE = -1;

    private MmsExamRegistrationGuard() {
    }

    /**
     * 考试是否仍对当前协会成员开放报名：同协会、独立考试、已上线、未删除且未截止。
     * type/publishStatus 为 null 的历史数据按不可报名处理，避免把配置缺失当成放行。
     */
    public static boolean isRegistrationOpen(ZpExamination exam, Integer shId, Date now) {
        return exam != null
                && shId != null
                && !Boolean.TRUE.equals(exam.getDeleted())
                && Objects.equals(exam.getShId(), shId)
                && Objects.equals(exam.getType(), INDEPENDENT_EXAM_TYPE)
                && Boolean.TRUE.equals(exam.getPublishStatus())
                && (exam.getEndTime() == null
                || (now != null && !now.after(exam.getEndTime())));
    }

    /**
     * 提交内容是否显式选择了补考票种。只认上线票种中的补考行，下线票种由既有费用校验按“已下线”拒绝。
     */
    public static boolean selectsResitFee(List<MultiFeeDto> groupFees, List<XhySignUpUser> users,
                                          List<XhySignUpFee> onlineFees) {
        if (onlineFees == null || onlineFees.isEmpty()) {
            return false;
        }
        Set<Long> resitFeeIds = onlineFees.stream()
                .filter(fee -> fee != null && Objects.equals(fee.getFeeType(), RESIT_FEE_TYPE)
                        && fee.getId() != null)
                .map(XhySignUpFee::getId)
                .collect(Collectors.toSet());
        if (resitFeeIds.isEmpty()) {
            return false;
        }
        if (groupFees != null && groupFees.stream()
                .anyMatch(fee -> fee != null && resitFeeIds.contains(fee.getFeeId()))) {
            return true;
        }
        return users != null && users.stream()
                .filter(Objects::nonNull)
                .flatMap(user -> user.getMultiFees().stream())
                .anyMatch(fee -> fee != null && resitFeeIds.contains(fee.getFeeId()));
    }
}
