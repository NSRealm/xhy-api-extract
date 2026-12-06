package com.shy.db.service;

import com.shy.common.enums.UserPointEnum;
import com.shy.db.dto.ScoreRuleDto;
import com.shy.db.entity.*;
import com.shy.db.vo.PointVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
public interface UserPointService {

    void addPoint(XhyPoint point, boolean ignore);

    /**
     * 使用已读取的全局积分配置新增积分，供批量导入复用配置避免循环查库。
     *
     * @param point       待新增积分
     * @param ignore      是否忽略新增异常
     * @param scoreConfig 已读取的全局积分配置
     */
    void addPointWithScoreConfig(XhyPoint point, boolean ignore, XhyGlobalScoreConfig scoreConfig);

    /**
     * 查询用户/会员积分明细（含过期记录，供管理端使用）。
     */
    Map<String, Object> getPointListByUId(Integer shId, Long uId, Integer page, Integer rows, Integer year, Integer pointType, String keyword);

    /**
     * 查询用户/会员积分明细。
     *
     * @param onlyValid true 时排除已过期积分（用户端小程序/MMS/官网）
     */
    Map<String, Object> getPointListByUId(Integer shId, Long uId, Integer page, Integer rows, Integer year, Integer pointType,
                                          String keyword, boolean onlyValid);

    void updatePoint(XhyPoint point);

    void deletePoint(List<PointVo> pointVoList, Integer shId);

    Map<String, Object> excelImport(Integer shId, MultipartFile file, Integer type) throws IOException;

    XhyGlobalScoreConfig getScoreConfig(Integer shId);

    void updateScoreConfigWithOutSelective(XhyGlobalScoreConfig scoreConfig);

    String excelExport(Integer shId, Integer type, Integer year);

    void batchInsertActive(List<XhyPoint> activeList);

    /**
     * 使用已读取的全局积分配置批量新增积分。
     *
     * @param activeList  待新增积分
     * @param scoreConfig 已读取的全局积分配置
     */
    void batchInsertActiveWithScoreConfig(List<XhyPoint> activeList, XhyGlobalScoreConfig scoreConfig);

    Float sumPointByYear(Integer shId, Long uId, Integer year, Integer pointType);

    Float sumPointByYear(Integer shId, Long uId, Integer year, Integer pointType, Integer ruleId);

    Float sumPointByUniqueKey(Integer shId, Long uId, Long uniqueKey, Integer pointType, Integer ruleId);

    Float sumPointByContent(Integer shId, Long uId, String content, Integer pointType, Integer id);

    /**
     * 查询商会下的积分汇总列表。
     *
     * @param expertStatus    专家状态 0-正常 1-离库，null 表示全部；仅 pointType=3 且 includeZeroPoint=true 时生效
     * @param includeZeroPoint true 时把无积分记录的用户/专家也查出来（控制台列表，便于手动加分）；false 时只查有积分记录的人
     */
    Map<String, Object> getPointListByShId(Integer shId, Integer pointType, Integer page, Integer limit, String username,
                                           Integer year, Integer searchType, Integer branchId,
                                           Integer expertStatus, Boolean includeZeroPoint);

    Map<String, Object> getWxChamberDegreeList(Integer shId, Integer pointType, Long memberId, Long userId, Integer page, Integer size, String companyName, Integer year);

    Map<String, Object> getRuleList(Integer shId, String title, Integer pointType, Integer page, Integer size);

    void addRule(XhyPointRule rule);

    void updateRule(XhyPointRule rule);

    List<XhyPointRule> getRuleList(Integer shId, Integer pointType, String title);

    List<XhyPoint> getPointListByUId(Integer shId, Long memberId, Integer year, Integer pointType, String keyword,
                                     Integer autoType);

    List<XhyPoint> getPointListByUId(Integer shId, Long memberId, Integer year, Integer pointType, String keyword,
                                     Integer autoType, boolean onlyValid);

    Map<Integer, XhyPointRule> getRuleByIds(List<Integer> ruleIds);

    XhyPointRule getRuleDetail(Integer id);

    /**
     * 管理端按登录租户查询积分规则详情。
     */
    XhyPointRule getRuleDetail(Integer id, Integer shId);

    void deleteRule(Integer id, Integer shId);

    Float calPoint(ScoreRuleDto scoreRuleDto, Integer shId);

    XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType);

    Map<Long, Integer> findBySubjectIds(List<? extends Number> subjectIds, Integer subjectType);

    void clearPointRelation(Long subjectId, UserPointEnum userPointEnum);

    void addPointRelation(Integer pointRuleId, Long subjectId, UserPointEnum userPointEnum);

    XhyPoint findPointByUniqueKey(Integer shId, Long uId, Long subjectId, Integer pointType, Integer ruleId);

    void updatePointContent(Long id, String content, Integer shId);

    /**
     * 批量修改积分有效期。
     *
     * @param shId       已校验的商会ID
     * @param pointIds   积分记录ID集合
     * @param expireTime 有效期至，空表示永久有效
     */
    void updatePointExpire(Integer shId, List<Long> pointIds, Date expireTime);

    void commitPointApply(XhyPointApply pointApply);

    void audit(Long subjectId, int auditStatus, String remark);

    Map<String,Object> getApplyRecords(Integer shId, Integer pointType, Long userId, Integer page, Integer size);

    Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    XhyPointApply getApplyInfo(Long applyId);

    /**
     * 管理端按登录租户查询积分申请详情。
     */
    XhyPointApply getApplyInfo(Long applyId, Integer shId);

    Map<String, Float> getMemberPointInfo(Integer shId, Long userId, Long memberId);
}
