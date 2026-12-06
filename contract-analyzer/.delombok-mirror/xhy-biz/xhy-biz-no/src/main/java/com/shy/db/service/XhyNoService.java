package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.JudgDeclareNoDto;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface XhyNoService {

    void addOne(XhyNoRule xhyNoRule);

    void updateOne(XhyNoRule xhyNoRule);

    /**
     * 管理端修改编号规则：先按登录租户校验规则归属。
     */
    void updateOne(XhyNoRule xhyNoRule, Integer shId);

    void deleteOne(Integer id);

    /**
     * 管理端删除编号规则：先按登录租户校验规则归属。
     */
    void deleteOne(Integer id, Integer shId);

    /**
     * 上下移
     *
     * @param id       片段规则id
     */
    void move(Integer id, Integer sortOrder);

    /**
     * 管理端移动编号规则：先按登录租户校验规则归属。
     */
    void move(Integer id, Integer sortOrder, Integer shId);

    /**
     * 生成证书编号
     * 由于存在变量值，如果证书未生成的话，无法获取这些变量，所以需要先生成一张证书，再获取编号更新证书
     *
     * @param shId      shId
     * @param permits   证书记录id
     * @param subjectId 证书id
     * @return 证书编号
     */
    String genCertNo(Integer shId, List<FormFieldBo> permits, Long subjectId);

    /**
     * 按已组装的编号上下文生成会员编号（tagId、jobLevelId 由调用方解析）。
     */
    String genMemberNo(Integer shId, Integer noRuleType, Long tagId, Integer jobLevelId,
                       List<FormFieldBo> formAnswers, boolean updateIncr);

    String genExpertNo(Integer shId, List<FormFieldBo> formAnswers);

    @Transactional(rollbackFor = Exception.class)
    String genDeclareRecordNo(JudgDeclareNoDto declareNoDto, Boolean updateCurValue, Boolean throwException);

    String genNo(XhyNoGenerateBo noBo);

    /**
     * **独立短事务**原子分配一段取值（批量补号一次申请整段区间用；自身提交，调用方无需事务）。
     * <p>
     * 返回区间上界，区间 = {@code [上界-inc+1, 上界]}；区间一提交就**不随调用方回滚**（失败即跳号、不回收），
     * 换来的是规则行写锁只持有这一条 UPDATE（毫秒级），不会因外层批量事务把并发的取号挡住。
     */
    Integer allocateNo(Integer ruleId, int inc);

    /**
     * **按分支机构**的独立短事务原子分配（任职编号「递增-按分支机构」分段用；自身提交，调用方无需事务）。
     * <p>
     * 计数器是 {@code xhy_no_job_level_config} 里 (规则, 分支机构) 那一行，与 {@code xhy_no_rule} 游标无关；
     * 返回区间上界，区间 = {@code [上界-inc+1, 上界]}；区间一提交就不随调用方回滚（失败即跳号、不回收）。
     *
     * @param startValue 分支计数行不存在时的初始值（取规则里该片段的起始值）
     */
    Integer allocateBranchNo(Integer shId, Integer noId, Integer branchId, Integer startValue, int inc);

    /**
     * **按会员职级维度**的独立短事务原子分配（会员编号「递增-会员职级」分段用；自身提交，调用方无需事务）。
     * 计数器是 {@code xhy_no_job_level_config} 里 (规则, 职级) 那一行；超过该行配置的最大值时返回 null（不消耗号）。
     */
    Integer allocateJobLevelNo(Integer shId, Integer noId, Integer jobLevelId, int inc);

    /**
     * **按编号分类维度**的独立短事务原子分配（会员编号「递增-分类」分段用；自身提交，调用方无需事务）。
     * 计数器是 {@code xhy_no_job_level_config} 里 (规则, 编号分类) 那一行；超过该行配置的最大值时返回 null（不消耗号）。
     */
    Integer allocateTagNo(Integer shId, Integer noId, Long tagId, int inc);

    /**
     * 用「读到的当前值 + inc」把游标推进（**仅非原子分配的老路径需要**：证书批量号/专家号/申报号/从业者登记号等
     * "内存按 inc 累加拼 N 个号、末尾一次性推进游标"的批量语义）。原子分配的类型（会员编号/任职编号）游标已由
     * 分配动作推进，其 {@code updateIncr} 恒为 false，不会走到这里。
     */
    void updateNoRuleCurValue(XhyNoGenerateBo noBo);

    List<XhyNoRule> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId);

    /**
     * 根据编号规则类型查询规则列表
     *
     * @param shId       商会id
     * @param noRuleType 规则类型
     * @param subjectId     证书id
     * @param page       页码
     * @param size       页面大小
     */
    Map<String, Object> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId, Integer page, Integer size);

    List<XhyNoJobLevelConfig> getNoJobLevelRoleList(Integer shId);

    XhyNoRule noRuleDetail(Integer id);

    /**
     * 管理端规则详情：按登录租户校验规则归属。
     */
    XhyNoRule noRuleDetail(Integer id, Integer shId);

    List<FormFieldBo> varFields(Integer shId, Long subjectId, Integer noRuleType);
}
