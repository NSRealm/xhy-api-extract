package com.shy.db.spi.attend;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 「我的参与」主体标题 SPI —— 参照 {@code OrderTitleService} 订单标题模式：
 * 各业务域实现按 {@link #getSupportedCodes()} 声明自己支持的主体类型 code
 * （UserAttendSubjectTypeEnum.getCode()），「我的参与」读侧（kernel）自动发现并按 code 分派，
 * 无需反向依赖任何业务域 Service。
 */
public interface UserAttendTitleSpi {

    /**
     * 按主体 ID 批量查标题。
     *
     * @param code       主体类型 code（activity/training/exam/questionnaire/supplyDemand/continueEducation）
     * @param subjectIds 主体 ID 列表
     * @param shId       商会 ID（供求等按租户过滤的主体需要）
     */
    Map<Long, String> getTitleMapByIds(String code, List<Long> subjectIds, Integer shId);

    /**
     * 按标题模糊反查主体 ID。未选类型时读侧不会调用。
     */
    default List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
        return Collections.emptyList();
    }

    /**
     * 返回本实现支持的主体类型 code 列表，用于自动分派。
     */
    default List<String> getSupportedCodes() {
        return Collections.emptyList();
    }
}
