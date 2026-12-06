package com.shy.db.service;

import com.shy.common.dto.export.KnowledgeRaceExportDto;
import com.shy.db.bo.AnswerItemBo;
import com.shy.db.entity.XhyKnowledgeRace;
import com.shy.db.entity.XhyUserKnowledgeRaceResult;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.vo.KnowledgeRaceResultVo;

import java.util.List;
import java.util.Map;

public interface KnowledgeRaceService {

    /**
     * 获取知识竞赛列表
     *
     * @param shId          商会id
     * @param publishStatus 发布状态 0 下线 1 上线
     * @param page          页码
     * @param size          页面大小
     */
    Map<String, Object> pageSearchKnowledgeRaces(Integer shId, Integer publishStatus, Integer page, Integer size);

    /**
     * 新建知识竞赛
     *
     * @param knowledgeRace 知识竞赛实体
     */
    void createKnowledgeRace(XhyKnowledgeRace knowledgeRace);

    void createKnowledgeRace(XhyKnowledgeRace knowledgeRace, Integer shId);

    /**
     * 删除知识竞赛
     *
     * @param raceId 知识竞赛id
     */
    void deleteKnowledgeRace(Long raceId);

    void deleteKnowledgeRace(Long raceId, Integer shId);

    /**
     * 修改知识竞赛
     *
     * @param knowledgeRace 知识竞赛实体
     */
    void updateKnowledgeRace(XhyKnowledgeRace knowledgeRace);

    void updateKnowledgeRace(XhyKnowledgeRace knowledgeRace, Integer shId);

    /**
     * 修改知识竞赛的上下线
     *
     * @param raceId        知识竞赛id
     * @param publishStatus 发布状态 0 下线 1 上线
     */
    void updateRacePublishStatus(Long raceId, Integer publishStatus);

    void updateRacePublishStatus(Long raceId, Integer publishStatus, Integer shId);

    /**
     * 查询知识竞赛细节
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     */
    XhyKnowledgeRace getKnowledgeRaceDetail(Integer shId, Long raceId);

    /**
     * 查询知识竞赛的轮次考试列表
     *
     * @param shId      商会id
     * @param raceId    知识竞赛id
     * @param page      页码
     * @param size      页面大小
     * @param isConsole
     */
    Map<String, Object> pageSearchRaceExamList(Integer shId, Long raceId, Integer page, Integer size, boolean isConsole);

    /**
     * 获取知识竞赛的考试轮次列表
     *
     * @param shId          商会id
     * @param raceId        知识竞赛id
     * @param examinationId
     * @param page          页码
     * @param size          页面大小
     */
    Map<String, Object> getKnowledgeRaceRankList(Integer shId, Long raceId, Long examinationId, Integer page, Integer size, String keyword);

    /**
     * 创建知识竞赛轮次考试
     *
     * @param raceExamination 知识竞赛轮次考试实体
     */
    void createRaceExamination(ZpExamination raceExamination);

    void createRaceExamination(ZpExamination raceExamination, Integer shId);

    /**
     * 删除知识竞赛轮次考试
     *
     * @param examinationId 知识竞赛轮次考试id
     */
    void deleteRaceExamination(Long examinationId);

    void deleteRaceExamination(Long examinationId, Integer shId);


    /**
     * 更新知识竞赛轮次考试
     *
     * @param raceExamination 知识竞赛轮次考试实体
     */
    void updateRaceExamination(ZpExamination raceExamination);

    void updateRaceExamination(ZpExamination raceExamination, Integer shId);


    /**
     * 获取用户竞赛结果
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     * @param userId 用户id
     * @param openId 微信openid
     */
    XhyUserKnowledgeRaceResult getUserRaceResult(Integer shId, Long raceId, Long userId, String openId);

    /**
     * 提交 知识竞赛考试答题记录
     *
     * @param list          答题记录列表
     * @param raceId        知识竞赛id
     * @param examinationId 考试id
     * @param openId        微信openId
     * @return
     */
    ZpExaminationResult submitExaminationAnswers(List<AnswerItemBo> list, Long raceId, Long examinationId, String openId);

    String exportRankList(KnowledgeRaceExportDto knowledgeRaceExportDto);

    KnowledgeRaceResultVo getUserRaceOrExaminationResult(Integer shId, Long raceId, Long examinationId, Long userId, String openId);

    void deleteRaceResult(Long id);

    void deleteRaceResult(Long id, Integer shId);

    ZpExaminationResult finishExamination(Integer shId, Long raceId, Long resultId);

    /**
     * 获取知识竞赛二维码，不存在则生成
     */
    String getSignUpCode(Integer shId, Long raceId);
}
