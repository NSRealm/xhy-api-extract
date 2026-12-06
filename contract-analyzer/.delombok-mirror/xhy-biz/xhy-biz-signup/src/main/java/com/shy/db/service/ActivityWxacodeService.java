package com.shy.db.service;

import com.shy.db.entity.TkActivityWxacode;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/24
 */
public interface ActivityWxacodeService {

    TkActivityWxacode selectByActivityId(Integer shId, Integer activityId);

    TkActivityWxacode selectByTypeAndSubjectId(Integer shId, Integer type, Long subjectId);

    /**
     * 按业务类型与业务 id 列表批量查询小程序码
     */
    List<TkActivityWxacode> selectByTypeAndSubjectIds(Integer shId, Integer type, List<Long> subjectIds);

    int insert(TkActivityWxacode wxCode);

    void update(TkActivityWxacode wxCode);

    TkActivityWxacode genCode(Integer shId, Integer type, Long subjectId);

    /**
     * 生成二维码，并可按调用方要求补生成打卡码
     *
     * @param includeCheckInCode 是否把打卡码算作必需：管理员在页面打开「签到打卡」开关时活动可能还没保存
     *                           （库里 check_in 仍为 false），只有显式要求才能实时出码；
     *                           保存活动后的异步出码不传该标志，仍按库里活动配置判断，避免给存量活动凭空多一张码
     */
    TkActivityWxacode genCode(Integer shId, Integer type, Long subjectId, boolean includeCheckInCode);

    /**
     * 尝试生成二维码，失败只记日志不抛异常（创建主数据后补偿用）
     */
    void tryGenCode(Integer shId, Integer type, Long subjectId);

    /**
     * 查询活动现场收款码（只读，不触发生成）
     *
     * @return 该活动还没生成过收款码时返回 null
     */
    String getCollectCode(Integer shId, Integer activityId);

    /**
     * 生成活动现场收款码：已有码直接复用，没有才调微信生成
     */
    String genCollectCode(Integer shId, Integer activityId);

    /**
     * 根据类型和业务id 逻辑删除
     * @param shId
     * @param type
     * @param subjectId
     * @return
     */
    boolean logicDeleteByTypeAndSubjectId(Integer shId, Integer type, Long subjectId);
}
