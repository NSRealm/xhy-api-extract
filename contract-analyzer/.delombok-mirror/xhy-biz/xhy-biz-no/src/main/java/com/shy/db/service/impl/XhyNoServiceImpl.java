package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.JudgDeclareNoDto;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.dao.XhyCertNoMapper;
import com.shy.db.entity.*;
import com.shy.db.noRuleStrategy.NoRuleFactory;
import com.shy.db.noRuleStrategy.NoRuleStrategy;
import com.shy.db.service.*;
import com.shy.db.spi.no.NoRuleRoleReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class XhyNoServiceImpl implements XhyNoService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyNoServiceImpl.class);
    @Autowired
    private XhyCertNoMapper certNoMapper;
    @Autowired
    private XhyNoConfigService noConfigService;
    @Resource
    private NoRuleFactory noRuleFactory;
    @Resource
    private ClassificationService classificationService;
    @Resource
    private NoRuleRoleReadSpi noRuleRoleReadSpi;
    /**
     * 编号游标原子分配器（独立短事务）：并发取号时替代「读当前值 → 拼号 → 写回」
     */
    @Resource
    private XhyNoRuleAllocator noRuleAllocator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOne(XhyNoRule xhyNoRule) {
        verify(xhyNoRule);
        int count = getCount(xhyNoRule.getShId(), xhyNoRule.getNoRuleType(), xhyNoRule.getSubjectId()) + 1;
        AssertUtils.error(count > 10, "编号规则分段不能超过10个");
        disposeValue(xhyNoRule);
        xhyNoRule.setCreateTime(new Date());
        xhyNoRule.setUpdateTime(new Date());
        xhyNoRule.setSortOrder(count);
        xhyNoRule.setDeleted(false);
        certNoMapper.insertSelective(xhyNoRule);
        // 增加会员编号的职务规则列表
        updateMemberNoList(xhyNoRule);
    }

    private Integer getCount(Integer shId, Integer noRuleType, Long subjectId) {
        ZPExample example = new ZPExample(XhyNoRule.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("noRuleType", noRuleType);
        if (subjectId != null && subjectId > 0) {
            criteria.andEqualTo("subjectId", subjectId);
        }
        return certNoMapper.selectCountByExample(example);
    }

    /**
     * 增加会员编号的职务规则列表
     *
     * @param noRule 编号规则
     */
    private void updateMemberNoList(XhyNoRule noRule) {
        // 是证书的规则 或者没有携带会员编号规则 则返回
        if (noRule == null || noRule.getNoJobLevelConfigList() == null) {
            return;
        }
        // 取出职级配置
        List<XhyNoJobLevelConfig> allConfig = noRule.getNoJobLevelConfigList();
        // 过滤出有id的列表
        List<XhyNoJobLevelConfig> hasIdList = allConfig.stream().filter(e -> e.getId() != null).collect(Collectors.toList());
        List<XhyNoJobLevelConfig> notHasIdList = allConfig.stream().filter(e -> e.getId() == null).collect(Collectors.toList());
        Date now = new Date();
        if (CommonUtil.collectionIsNotNull(notHasIdList)) {
            // 没有id 新增
            notHasIdList.forEach(e -> {
                e.setCreateTime(now);
                e.setUpdateTime(now);
                e.setNoId(noRule.getId());
                // 有起始值 设置当前值
                if (e.getStartValue() != null) {
                    e.setCurrentValue(e.getStartValue() - 1);
                }
            });
            noConfigService.batchInsertSelective(notHasIdList);
        }
        if (CommonUtil.collectionIsNotNull(hasIdList)) {
            // 修改
            List<Integer> noJobLevelConfigIds = hasIdList.stream().map(XhyNoJobLevelConfig::getId).collect(Collectors.toList());
            List<XhyNoJobLevelConfig> existNoJobLevelConfigList = noConfigService.getNoJobLevelListByIds(noRule.getShId(), noJobLevelConfigIds);
            Map<Integer, XhyNoJobLevelConfig> hasIdMap = hasIdList.stream().collect(Collectors.toMap(XhyNoJobLevelConfig::getId, e -> e));
            // 比较数据库的和现有的 如果修改了起始值 则将当前值置为 起始值减一
            Map<Integer, Integer> newNoJobLevelConfigIdMapStartValue = hasIdList.stream().filter(e -> e.getStartValue() != null).collect(Collectors.toMap(XhyNoJobLevelConfig::getId, XhyNoJobLevelConfig::getStartValue));
            for (XhyNoJobLevelConfig oldNoJobLevelConfig : existNoJobLevelConfigList) {
                Integer newStartValue = newNoJobLevelConfigIdMapStartValue.get(oldNoJobLevelConfig.getId());
                // 新的的起始值不为空 且 设置的起始值和 原来的起始值不相同 则更新当前值
                if (newStartValue != null && !Objects.equals(oldNoJobLevelConfig.getStartValue(), newStartValue)) {
                    // 新的起始值 需要将当前值置起始值减一
                    oldNoJobLevelConfig.setCurrentValue(newStartValue - 1);
                }
                oldNoJobLevelConfig.setUpdateTime(now);
                oldNoJobLevelConfig.setStartValue(newStartValue);
                oldNoJobLevelConfig.setMaxValue(hasIdMap.getOrDefault(oldNoJobLevelConfig.getId(), new XhyNoJobLevelConfig()).getMaxValue());
                oldNoJobLevelConfig.setDefaultValue(hasIdMap.getOrDefault(oldNoJobLevelConfig.getId(), new XhyNoJobLevelConfig()).getDefaultValue());
            }
            // 更新规则关联的职级配置
            if (!existNoJobLevelConfigList.isEmpty()) {
                noConfigService.batchUpdateSelective(existNoJobLevelConfigList);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOne(XhyNoRule xhyNoRule) {
        // 请求体已由 TenantShIdBody 注入登录租户；内部调用无 shId 时保持旧行为
        updateOne(xhyNoRule, xhyNoRule.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOne(XhyNoRule xhyNoRule, Integer shId) {
        // 管理端先按登录租户确认规则归属，避免仅凭 id 修改其他协会的编号规则
        if (shId != null) {
            requireNoRule(xhyNoRule.getId(), shId);
            xhyNoRule.setShId(shId);
        }
        verify(xhyNoRule);
        // 增加会员编号的职务规则列表
        updateMemberNoList(xhyNoRule);
        xhyNoRule.setUpdateTime(new Date());
        Integer type = xhyNoRule.getType();
        Integer id = xhyNoRule.getId();
        XhyNoRule exist = certNoMapper.selectByPrimaryKey(id);
        //当修改了递增片段的初始值时，当前值也要跟着移动到初始值的位置
        if (type == 2) {
            if (!Objects.equals(exist.getStartValue(), xhyNoRule.getStartValue())) {
                xhyNoRule.setCurrentValue(xhyNoRule.getStartValue() - 1);
            }
        }
        certNoMapper.updateByPrimaryKeySelective(xhyNoRule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOne(Integer id) {
        deleteOne(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOne(Integer id, Integer shId) {
        XhyNoRule xhyNoRule = requireNoRule(id, shId);
        Integer sortOrder = xhyNoRule.getSortOrder();
        ZPExample example = new ZPExample(XhyNoRule.class);
        // 只更新那一个编号规则类型的排序号
        example.or().andEqualTo("shId", xhyNoRule.getShId()).andEqualTo("noRuleType", xhyNoRule.getNoRuleType()).andGreaterThan("sortOrder", sortOrder);
        // 如果更新的是证书编号的编号规则 还需要携带证书id
        if (Objects.equals(xhyNoRule.getNoRuleType(), 1)) {
            example.and().andEqualTo("subjectId", xhyNoRule.getSubjectId());
        }
        List<XhyNoRule> xhyNoRules = certNoMapper.selectByExample(example);
        if (!xhyNoRules.isEmpty()) {
            xhyNoRules.forEach(e -> e.setSortOrder(e.getSortOrder() - 1));
            certNoMapper.batchUpdateSelective(xhyNoRules);
        }
        certNoMapper.logicDeleteById(id);
        // 移除编号规则关联的职级配置
        if (Objects.equals(xhyNoRule.getType(), 4)) {
            noConfigService.deleteByNoId(xhyNoRule.getShId(), xhyNoRule.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder) {
        move(id, sortOrder, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        XhyNoRule xhyNoRule = requireNoRule(id, shId);
        List<XhyNoRule> noRuleList = getNoRuleList(xhyNoRule.getShId(), xhyNoRule.getNoRuleType(), xhyNoRule.getSubjectId());
        arrangeSort(noRuleList, sortOrder, id);
        certNoMapper.batchUpdateSelective(noRuleList);
    }

    /**
     * 管理端按 id + 登录租户查回编号规则；内部无租户调用保留主键查询。
     */
    private XhyNoRule requireNoRule(Integer id, Integer shId) {
        XhyNoRule xhyNoRule = shId == null ? certNoMapper.selectByPrimaryKey(id) : certNoMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (xhyNoRule == null || Boolean.TRUE.equals(xhyNoRule.getDeleted())) {
            throw new ValidateException("未找到配置信息");
        }
        return xhyNoRule;
    }

    @Override
    public String genCertNo(Integer shId, List<FormFieldBo> permits, Long subjectId) {
        List<XhyNoRule> list = getNoRuleList(shId, NoTypeEnum.CERT_NO.getType(), subjectId);
        if (CommonUtil.collectionIsNull(list)) {
            return null;
        }
        //组装数据
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setFormAnswers(permits);
        noBo.setAllFragments(list);
        noBo.setUpdateIncr(true);
        noBo.setThrowException(false);
        return genNo(noBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public String genMemberNo(Integer shId, Integer noRuleType, Long tagId, Integer jobLevelId, List<FormFieldBo> formAnswers, boolean updateIncr) {
        List<XhyNoRule> sortedNoRuleList = getNoRuleList(shId, noRuleType, null);
        if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
            return null;
        }
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setJobLevelId(jobLevelId);
        noBo.setTagId(tagId);
        noBo.setUpdateIncr(updateIncr);
        noBo.setAllFragments(sortedNoRuleList);
        noBo.setThrowException(true);
        noBo.setFormAnswers(formAnswers);
        return genNo(noBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String genExpertNo(Integer shId, List<FormFieldBo> formAnswers) {
        // 查询对应类型的会员编号规则
        List<XhyNoRule> sortedNoRuleList = getNoRuleList(shId, NoTypeEnum.EXPERT_NO.getType(), null);
        if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
            return null;
        }
        //组装数据
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setThrowException(true);
        noBo.setAllFragments(sortedNoRuleList);
        noBo.setUpdateIncr(true);
        noBo.setFormAnswers(formAnswers);
        // 开始根据编号规则构造会员编号
        return genNo(noBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String genDeclareRecordNo(JudgDeclareNoDto declareNoDto, Boolean updateCurValue, Boolean throwException) {
        Integer shId = declareNoDto.getShId();
        // 查询对应类型的会员编号规则
        List<XhyNoRule> sortedNoRuleList = getNoRuleList(shId, NoTypeEnum.PROJECT_DECLARE_NO.getType(), declareNoDto.getSubjectId());
        if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
            // 是否在没有规则时报错
            return AssertUtils.throwMsg(throwException, "未设置项目编号生成规则！无法生成！");
        }
        //组装数据
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setTagId(declareNoDto.getTagId());
        noBo.setAllFragments(sortedNoRuleList);
        noBo.setThrowException(throwException);
        noBo.setUpdateIncr(updateCurValue);
        // 提交后并发出号，递增段走原子分配，避免两个事务读到同一当前值
        noBo.setAtomicAllocate(true);
        // 开始根据编号规则构造会员编号
        return genNo(noBo);
    }

    @Override
    public String genNo(XhyNoGenerateBo noBo) {
        List<XhyNoRule> ruleList = noBo.getAllFragments();
        if (CommonUtil.collectionIsNull(ruleList)) {
            return null;
        }
        List<XhyNoRule> change = ruleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
        if (CommonUtil.collectionIsNull(change)) {
            throw new ValidateException("请先设置可递增的编号规则！");
        }
        //一但开始生成编号，则需要抛出异常
        noBo.setThrowException(true);
        // 并发安全取号：对「通用递增」片段先做数据库原子分配（独立短事务），策略只按分配到的值拼号；
        // 未开启该开关的调用方（证书批号、申报号等）保持旧行为：拼号用「读到的当前值 + inc」，游标由调用方推进
        if (noBo.isAtomicAllocate()) {
            allocateIncrFragments(noBo);
        }
        String no = ruleList.stream().map(e -> noRuleFactory.getByType(e.getType(), e.getNoRuleType()).genPartNo(noBo, e)).collect(Collectors.joining());
        // 计算递增的次数：**只有非原子分配的老路径**会进来（证书批量号/专家号/申报号/从业者登记号等
        // "内存按 inc 累加拼 N 个号、末尾一次性推进游标"的批量语义）；会员编号/任职编号走原子分配，
        // updateIncr 恒为 false，游标由分配动作本身推进，不会走到这里
        if (noBo.isUpdateIncr()) {
            // 更新当前值
            updateNoRuleCurValue(noBo);
        }
        return no;
    }

    @Override
    public Integer allocateNo(Integer ruleId, int inc) {
        return noRuleAllocator.allocate(ruleId, inc);
    }

    @Override
    public Integer allocateBranchNo(Integer shId, Integer noId, Integer branchId, Integer startValue, int inc) {
        return noRuleAllocator.allocateBranchNo(shId, noId, branchId, startValue, inc);
    }

    @Override
    public Integer allocateJobLevelNo(Integer shId, Integer noId, Integer jobLevelId, int inc) {
        return noRuleAllocator.allocateJobLevelNo(shId, noId, jobLevelId, inc);
    }

    @Override
    public Integer allocateTagNo(Integer shId, Integer noId, Long tagId, int inc) {
        return noRuleAllocator.allocateTagNo(shId, noId, tagId, inc);
    }

    /**
     * 对规则里的**递增类**片段做数据库原子分配，并把分配结果放进编号上下文（策略只负责拼号）。
     * <p>
     * 覆盖四类递增（都走「一次 UPDATE 自增 + 读回绝对值」的独立短事务）：
     * ① 通用递增 {@link XhyNoEnum#INCREASE}：游标 {@code xhy_no_rule.current_value}，分配值同时写回片段对象，
     * 供末尾 {@code batchUpdateSelective(noBo.getAllFragments())} 回写同一个值（不把已推进的游标覆盖回旧值）；
     * ② 会员职级 {@link XhyNoEnum#INCREASE_JOB_LEVEL}、③ 编号分类 {@link XhyNoEnum#INCREASE_TAG}：
     * 计数器在 {@code xhy_no_job_level_config} 的维度行上（配置规则时已建行），**不碰** {@code xhy_no_rule} 游标；
     * ④ 按分支机构 {@link XhyNoEnum#INCREASE_BRANCH}（任职编号用）：计数器是同表的 (规则, 分支机构) 行，运行期懒建。
     * <p>
     * 分配不到值（维度行缺失/超最大值/机构行读不回来）时**跳过、不塞 allocatedValues**：由各策略按自己的口径
     * 报错（如"没有设置对应职级的规则"、"该职级已无可用编号"），这样既不会静默出错号，也不会白消耗号。
     */
    private void allocateIncrFragments(XhyNoGenerateBo noBo) {
        if (CommonUtil.collectionIsNull(noBo.getAllFragments())) {
            return;
        }
        int inc = noBo.getInc() <= 0 ? 1 : noBo.getInc();
        for (XhyNoRule rule : noBo.getAllFragments()) {
            if (Objects.equals(XhyNoEnum.INCREASE.getType(), rule.getType())) {
                Integer allocated = noRuleAllocator.allocate(rule.getId(), inc);
                if (allocated == null) {
                    continue;
                }
                rule.setCurrentValue(allocated);
                noBo.getAllocatedValues().put(rule.getId(), allocated);
            } else if (Objects.equals(XhyNoEnum.INCREASE_JOB_LEVEL.getType(), rule.getType())) {
                Integer allocated = noRuleAllocator.allocateJobLevelNo(noBo.getShId(), rule.getId(), noBo.getJobLevelId(), inc);
                if (allocated == null) {
                    continue;
                }
                noBo.getAllocatedValues().put(rule.getId(), allocated);
            } else if (Objects.equals(XhyNoEnum.INCREASE_TAG.getType(), rule.getType())) {
                Integer allocated = noRuleAllocator.allocateTagNo(noBo.getShId(), rule.getId(), noBo.getTagId(), inc);
                if (allocated == null) {
                    continue;
                }
                noBo.getAllocatedValues().put(rule.getId(), allocated);
            } else if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(), rule.getType())) {
                Integer allocated = noRuleAllocator.allocateBranchNo(noBo.getShId(), rule.getId(), noBo.getBranchId(), rule.getStartValue(), inc);
                if (allocated == null) {
                    continue;
                }
                noBo.getAllocatedValues().put(rule.getId(), allocated);
            }
        }
    }

    /**
     * 更新规则的当前值
     */
    @Override
    public void updateNoRuleCurValue(XhyNoGenerateBo noBo) {
        for (XhyNoRule noRule : noBo.getAllFragments()) {
            XhyNoEnum noEnum = XhyNoEnum.getByType(noRule.getType());
            if (noEnum == null) {
                return;
            }
            NoTypeEnum noTypeEnum = NoTypeEnum.getByType(noRule.getNoRuleType());
            noRuleFactory.getByType(noEnum, noTypeEnum).updateCurrentValue(noBo, noRule);
        }
        if (!noBo.getAllFragments().isEmpty()) {
            certNoMapper.batchUpdateSelective(noBo.getAllFragments());
        }
    }

    /**
     * 根据商会id 编号规则类型 和证书id 查询编号规则列表
     *
     * @param shId       商会id
     * @param noRuleType 编号规则类型
     * @param subjectId  证书id
     * @return 编号规则列表
     */
    @Override
    public List<XhyNoRule> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId) {
        ZPExample example = new ZPExample(XhyNoRule.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("noRuleType", noRuleType);
        if (subjectId != null) {
            example.and().andEqualTo("subjectId", subjectId);
        }
        example.setOrderByClause("sort_order");
        return certNoMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getNoRuleList(Integer shId, Integer noRuleType, Long subjectId, Integer page, Integer size) {
        if (Arrays.asList(1, 7).contains(noRuleType) && subjectId == null) {
            throw new ValidateException("subjectId不能为空！");
        }
        Map<String, Object> map = new HashMap<>(2);
        PageHelper.startPage(page, size);
        List<XhyNoRule> list = getNoRuleList(shId, noRuleType, subjectId);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public List<XhyNoJobLevelConfig> getNoJobLevelRoleList(Integer shId) {
        List<NoRuleRoleReadSpi.NoRuleRoleItem> list = noRuleRoleReadSpi.listJobLevelsForNoConfig(shId);
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        List<XhyNoJobLevelConfig> result = new ArrayList<>();
        for (NoRuleRoleReadSpi.NoRuleRoleItem eachRole : list) {
            XhyNoJobLevelConfig noJobLevelConfig = new XhyNoJobLevelConfig();
            noJobLevelConfig.setShId(shId);
            noJobLevelConfig.setJobLevelId(eachRole.getId());
            noJobLevelConfig.setJobLevelName(eachRole.getRoleName());
            result.add(noJobLevelConfig);
        }
        return result;
    }

    @Override
    public XhyNoRule noRuleDetail(Integer id) {
        return noRuleDetail(id, null);
    }

    @Override
    public XhyNoRule noRuleDetail(Integer id, Integer shId) {
        XhyNoRule certNo = requireNoRule(id, shId);
        List<XhyNoJobLevelConfig> configs = noConfigService.findByNoId(certNo.getShId(), id);
        if (CommonUtil.collectionIsNotNull(configs)) {
            setTagName(configs);
            setJobLevelName(configs);
            certNo.setNoJobLevelConfigList(configs);
        }
        return certNo;
    }

    @Override
    public List<FormFieldBo> varFields(Integer shId, Long subjectId, Integer noRuleType) {
        NoTypeEnum noTypeEnum = NoTypeEnum.getByType(noRuleType);
        NoRuleStrategy noRuleStrategy = noRuleFactory.getByType(XhyNoEnum.VARIABLE, noTypeEnum);
        AssertUtils.error(noRuleStrategy == null, "编号类型错误！");
        return noRuleStrategy.varFields(shId, subjectId);
    }

    private void setTagName(List<XhyNoJobLevelConfig> configs) {
        List<Long> tagIds = configs.stream().map(XhyNoJobLevelConfig::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CommonUtil.collectionIsNotNull(tagIds)) {
            List<XhyClassification> tags = classificationService.getTagByIds(tagIds);
            Map<Long, String> tagMap = tags.stream().collect(Collectors.toMap(e -> e.getId().longValue(), XhyClassification::getTagName));
            configs.forEach(e -> {
                if (e.getTagId() != null) {
                    e.setTagName(tagMap.getOrDefault(e.getTagId(), ""));
                }
            });
        }
    }

    private void setJobLevelName(List<XhyNoJobLevelConfig> configs) {
        List<Integer> jobLevelIds = configs.stream().map(XhyNoJobLevelConfig::getJobLevelId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CommonUtil.collectionIsNotNull(jobLevelIds)) {
            Map<Integer, String> roleMap = noRuleRoleReadSpi.getRoleNamesByIds(jobLevelIds);
            configs.forEach(e -> {
                if (e.getJobLevelId() != null) {
                    e.setJobLevelName(roleMap.getOrDefault(e.getJobLevelId(), ""));
                }
            });
        }
    }

    /**
     * 填充前端未输入的值，添加时使用
     */
    private void disposeValue(XhyNoRule xhyNoRule) {
        Integer type = xhyNoRule.getType();
        Integer length = xhyNoRule.getLength();
        //填充长度，无法确认变量的长度，暂不对变量做长度限制
        if (length == null) {
            if (type == 1) {
                xhyNoRule.setLength(xhyNoRule.getDefaultValue().length());
            }
            if (type == 2) {
                xhyNoRule.setLength(String.valueOf(xhyNoRule.getStartValue()).length());
            }
        }
        //填充递增头指针
        if (type == 2) {
            xhyNoRule.setCurrentValue(xhyNoRule.getStartValue() - 1);
        }
        //填充排序号
        List<XhyNoRule> list = getNoRuleList(xhyNoRule.getShId(), xhyNoRule.getNoRuleType(), xhyNoRule.getSubjectId());
        if (list.isEmpty()) {
            xhyNoRule.setSortOrder(0);
        } else {
            xhyNoRule.setSortOrder(list.size());
        }
        //填充开关（开关为预留值）
        xhyNoRule.setOpen(true);
    }

    /**
     * 检验编号规则片段的合法性
     */
    private void verify(XhyNoRule xhyNoRule) {
        AssertUtils.error(xhyNoRule.getShId() == null, "shId不能为空");
        XhyNoEnum xhyNoEnum = XhyNoEnum.getByType(xhyNoRule.getType());
        AssertUtils.error(xhyNoEnum == null, "分段类型错误");
        AssertUtils.error(xhyNoRule.getLength() != null && xhyNoRule.getLength() > 10, "分段长度不能超过10");
        NoTypeEnum noTypeEnum = NoTypeEnum.getByType(xhyNoRule.getNoRuleType());
        NoRuleStrategy noRuleStrategy = noRuleFactory.getByType(xhyNoEnum, noTypeEnum);
        noRuleStrategy.checkRule(xhyNoRule);
    }
}
