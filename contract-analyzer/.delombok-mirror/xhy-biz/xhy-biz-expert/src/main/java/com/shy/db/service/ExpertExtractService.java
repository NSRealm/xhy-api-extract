package com.shy.db.service;

import com.shy.db.bo.ExpertExtractBo;
import com.shy.db.entity.XhyExpertExtract;
import com.shy.db.entity.XhyExpertExtractResult;

import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2024/4/3
 */
public interface ExpertExtractService {

    Map<String, Object> list(Integer shId, Integer page, Integer size);

    void pushMessage(Integer extractId);

    /**
     * 按登录租户通知专家，避免仅凭 extractId 操作他租户抽签事项。
     */
    void pushMessage(Integer extractId, Integer shId);

    int searchExtractedNum(Integer shId, Integer extractId);

    List<XhyExpertExtract> findByShId(Integer shId);

    void saveExpertExtract(XhyExpertExtract expertExtract);

    /**
     * 保存抽签事项，编辑时先校验事项归属。
     */
    void saveExpertExtract(XhyExpertExtract expertExtract, Integer shId);

    /**
     * 软删除抽签事项（列表中不再展示；关联的抽签结果记录保留不删）
     *
     * @param shId      商会 id，须与事项归属一致
     * @param extractId 抽签事项 id
     */
    void deleteExpertExtract(Integer shId, Integer extractId);

    void updateStatus(Integer extractId, Long userId, Integer status);

    void updateStatusById(Long id, Integer status);

    /**
     * 管理端修改抽签结果状态，按登录租户校验结果归属。
     */
    void updateStatusById(Long id, Integer status, Integer shId);

    void saveAndExtract(ExpertExtractBo expertExtract, Long userId);

    /**
     * 保存并抽签，按登录租户覆盖事项归属。
     */
    void saveAndExtract(ExpertExtractBo expertExtract, Long userId, Integer shId);

    Map<String, Object> resultList(Integer shId, Integer status, Integer extractId, Integer page, Integer size, String keyword);

    XhyExpertExtractResult findById(Integer extractId, Long userId);

    void createPoolExtract(ExpertExtractBo extractBo, Long userId);

    /**
     * 创建编号抽签并入池，按登录租户覆盖事项归属。
     */
    void createPoolExtract(ExpertExtractBo extractBo, Long userId, Integer shId);

    void markAvoided(Long resultId, boolean avoided, String avoidReason);

    /**
     * 管理端标记回避，按登录租户校验结果归属。
     */
    void markAvoided(Long resultId, boolean avoided, String avoidReason, Integer shId);

    void batchMarkAvoided(List<Long> resultIds, String avoidReason);

    /**
     * 管理端批量标记回避，逐条按登录租户校验结果归属。
     */
    void batchMarkAvoided(List<Long> resultIds, String avoidReason, Integer shId);

    void generateDrawCodes(Integer shId, Integer extractId);

    Map<String, Object> drawOneNumber(Integer shId, Integer extractId, Integer tagId);

    void saveDrawResult(Long resultId, Integer formalType, String drawParty);

    /**
     * 保存编号抽取结果，按登录租户校验结果归属。
     */
    void saveDrawResult(Long resultId, Integer formalType, String drawParty, Integer shId);

    void removeDrawResult(Long resultId);

    /**
     * 取消编号抽取，按登录租户校验结果归属。
     */
    void removeDrawResult(Long resultId, Integer shId);

    void clearAllDrawResults(Integer shId, Integer extractId);

    Map<String, Object> getDrawResults(Integer shId, Integer extractId);

    /**
     * 导出抽签结果（回避名单或编号对照表）
     * @param type avoid-回避名单 codes-编号对照表
     * @return 文件下载地址
     */
    String exportResult(Integer shId, Integer extractId, String type);
}
