package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.prop.OfferNoProperties;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.service.FormService;
import com.shy.db.service.OfferNoGenerateService;
import com.shy.db.service.XhyNoService;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任职编号编排实现（照搬会员编号的取号与判重口径）。
 */
@Service
public class OfferNoGenerateServiceImpl implements OfferNoGenerateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OfferNoGenerateServiceImpl.class);
    /**
     * 任职表单维度：getMemberPageFields(shId, 4) 取的是 offer_form 的字段
     */
    private static final int MEMBER_TYPE_OFFER = 4;
    /**
     * 批量补号分片大小。取号已改成"事务外一次申请整段区间"，分片不再影响取号的持锁时间，
     * 保留分片是为了：① 落库事务体积可控（一片一个极短事务，不是一个几万行的大事务）；
     * ② 单条 SQL 的 IN 列表与批量 insert/update 参数可控；③ 失败时已提交的分片不回滚（部分进度保留），
     * 且跳号量最多一片（已申请的号不回收）。
     */
    private static final int BATCH_CHUNK_SIZE = 200;
    @Resource
    private XhyMemberOfferMapper memberOfferMapper;
    @Resource
    private MemberBranchScopeGuard branchScopeGuard;
    @Resource
    private XhyNoService xhyNoService;
    @Resource
    private FormService formService;
    @Resource
    private OfferNoProperties offerNoProperties;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    public String generateNo(Integer shId, XhyMemberOffer offer, List<FormFieldBo> providedAnswers) {
        AssertUtils.error(offer == null || shId == null, "任职信息有误！");
        // 已有编号：只判重，不重算（手工填写/导入带入的编号优先）
        if (CommonUtil.isBlank(offer.getMemberNo())) {
            offer.setMemberNo(extractNoFromAnswers(providedAnswers));
        }
        if (CommonUtil.isNotBlank(offer.getMemberNo())) {
            judgeOfferNo(shId, offer.getMemberNo(), offer.getId());
            return offer.getMemberNo();
        }
        List<XhyNoRule> rules = getOfferNoRules(shId);
        if (CommonUtil.collectionIsNull(rules)) {
            // 未配置任职编号规则：不生成、不报错
            return null;
        }
        XhyNoGenerateBo noBo = buildNoBo(shId, rules, offer, providedAnswers);
        String memberNo;
        try {
            memberNo = genSkipOccupied(noBo, offer.getId(), null);
        } catch (ValidateException e) {
            // 带上任职定位信息（任职 id / 机构 id / 职务 id），便于按提示直接定位脏数据
            throw new ValidateException(enrichErrorMessage(e.getMessage(), offer));
        }
        // 回写到任职对象：调用方随后的 insert / batchInsert 才会带上该列
        offer.setMemberNo(memberNo);
        return memberNo;
    }

    @Override
    public int batchGenOfferNo(Integer shId, List<Long> offerIds) {
        List<XhyMemberOffer> offers = findWithOutOfferNo(shId, offerIds);
        if (CommonUtil.collectionIsNull(offers)) {
            return 0;
        }
        // 分会管理员只能给本机构任职生成编号：显式传了别的机构任职直接拒绝，未指定任职则只处理本机构
        if (!branchScopeGuard.isHeadquarters()) {
            if (CommonUtil.collectionIsNotNull(offerIds)) {
                offers.forEach(item -> branchScopeGuard.assertBranch(item.getBranchId()));
            } else {
                int adminBranch = branchScopeGuard.currentAdminBranch();
                offers.removeIf(item -> !Objects.equals(item.getBranchId(), adminBranch));
                if (offers.isEmpty()) {
                    return 0;
                }
            }
        }
        List<XhyNoRule> rules = getOfferNoRules(shId);
        if (CommonUtil.collectionIsNull(rules)) {
            // 未配置规则：不生成、不报错
            return 0;
        }
        // 规则、任职表单字段、字段池配置只取一次（禁止循环内查库）
        List<FormFieldBo> formFields = loadOfferFormFields(shId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        int generated = 0;
        for (int from = 0; from < offers.size(); from += BATCH_CHUNK_SIZE) {
            List<XhyMemberOffer> chunk = offers.subList(from, Math.min(from + BATCH_CHUNK_SIZE, offers.size()));
            generated += genOfferNoChunk(shId, rules, formFields, formConfig, chunk);
        }
        return generated;
    }

    /**
     * 一个分片：**事务外**一次申请整段区间取号 → 撞号按轮重试 → 落库（任职编号列 + 字段池答案）用一个极短事务。
     * <p>
     * 为什么取号不放进事务：整片一个事务会把规则行的写锁持有到片尾（片内还有几百条字段池答案的读写），
     * 同协会其它取号（新增任职 / 导入 / 转正 / 换届）会被白白挡住。改为"一次申请一段区间"后，规则行写锁
     * 只存在那条 {@code UPDATE}（毫秒级）；代价是分片失败时已申请的号不回收（跳号），与会员编号批量取号口径一致。
     */
    private int genOfferNoChunk(Integer shId, List<XhyNoRule> rules, List<FormFieldBo> formFields, XhyGlobalFormConfig formConfig, List<XhyMemberOffer> chunk) {
        // 片内答案一次批量取（拼号要用；落库时会在事务内重读，避免覆盖并发编辑）
        List<Long> recordIds = chunk.stream().map(XhyMemberOffer::getId).collect(Collectors.toList());
        Map<Long, Map<String, List<FormAnswerItem>>> ansMap = loadAnswerRows(shId, formConfig, recordIds).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().answerKeyItemMap(), (a, b) -> a));
        // 1) 取号（无事务）：一次申请 chunk.size() 个号，片内第 i 条取区间里的第 i 个值
        Map<Long, String> noMap = allocateChunkNos(shId, rules, formFields, ansMap, chunk);
        // 2) 撞号（历史重复 / 手工改号占用）按轮重试：每轮只给还撞的那些重新申请一段新号
        retryOccupiedNos(shId, rules, formFields, ansMap, chunk, noMap);
        // 3) 落库：列与答案一起写，只用一个极短事务包住（取号已在事务外提交，不持规则行锁）
        transactionTemplate.executeWithoutResult(status -> {
            List<XhyMemberOffer> updateList = new ArrayList<>(chunk.size());
            Date now = new Date();
            chunk.forEach(offer -> {
                XhyMemberOffer update = new XhyMemberOffer();
                update.setId(offer.getId());
                update.setMemberNo(noMap.get(offer.getId()));
                update.setUpdateTime(now);
                updateList.add(update);
            });
            memberOfferMapper.batchUpdateSelective(updateList);
            // 事务内重读答案行再合并：拼号到落库之间若有人编辑过该任职表单，不会把改动覆盖掉
            batchSaveNoAnswers(shId, formConfig, loadAnswerRows(shId, formConfig, recordIds), noMap);
        });
        return chunk.size();
    }

    /**
     * 一次申请整段区间：普通「递增」片段整片申请一段；「递增-按分支机构」片段**按分支机构分组**各申请一段。
     * 片内各条按顺序在内存里取值 —— 不逐条查库、不逐条分配。
     */
    private Map<Long, String> allocateChunkNos(Integer shId, List<XhyNoRule> rules, List<FormFieldBo> formFields, Map<Long, Map<String, List<FormAnswerItem>>> ansMap, List<XhyMemberOffer> chunk) {
        Map<Long, Map<Integer, Integer>> valueMap = allocateChunkNoValues(shId, rules, chunk);
        Map<Long, String> noMap = new LinkedHashMap<>(chunk.size());
        for (XhyMemberOffer offer : chunk) {
            noMap.put(offer.getId(), genNoByValues(shId, rules, formFields, ansMap, offer, valueMap.get(offer.getId())));
        }
        return noMap;
    }

    /**
     * 撞号处理：一次 {@code IN} 校验当前候选号，命中的（历史脏号 / 手工改号）再申请一段新号重新拼，
     * 直到全部不冲突或达到轮次上限。新区间永远在游标之后，不会与本次已定号的重复。
     */
    private void retryOccupiedNos(Integer shId, List<XhyNoRule> rules, List<FormFieldBo> formFields, Map<Long, Map<String, List<FormAnswerItem>>> ansMap, List<XhyMemberOffer> chunk, Map<Long, String> noMap) {
        int retryMax = offerNoProperties.getEffectiveCollisionRetryMax();
        List<XhyMemberOffer> waiting = new ArrayList<>(chunk);
        int round = 0;
        while (CommonUtil.collectionIsNotNull(waiting) && round < retryMax) {
            round++;
            List<String> candidates = waiting.stream().map(e -> noMap.get(e.getId())).collect(Collectors.toList());
            Set<String> occupiedNos = new HashSet<>(memberOfferMapper.selectExistingMemberNos(shId, candidates));
            List<XhyMemberOffer> next = waiting.stream().filter(e -> occupiedNos.contains(noMap.get(e.getId()))).collect(Collectors.toList());
            if (CommonUtil.collectionIsNull(next)) {
                return;
            }
            log.info("任职编号已占用，重新申请下一段区间, shId={}, round={}/{}, count={}", shId, round, retryMax, next.size());
            waiting = next;
            // 只给还撞号的这些重新申请新号：分支维度的仍按分支分组各申请一段
            Map<Long, Map<Integer, Integer>> valueMap = allocateChunkNoValues(shId, rules, waiting);
            for (XhyMemberOffer offer : waiting) {
                noMap.put(offer.getId(), genNoByValues(shId, rules, formFields, ansMap, offer, valueMap.get(offer.getId())));
            }
        }
        if (CommonUtil.collectionIsNotNull(waiting)) {
            // 走完轮次仍有撞号：报错交给调用方处理，不静默留空
            log.warn("任职编号连续{}轮均被占用, shId={}, count={}", retryMax, shId, waiting.size());
            throw new ValidateException(enrichErrorMessage(String.format("连续%d轮申请的任职编号均已被占用，请检查编号规则或手工占用的编号后重试！", retryMax), waiting.get(0)));
        }
    }

    /**
     * 整批取号（事务外、独立短事务分配）：返回 任职id → (递增片段规则id → 分配值)。
     * <p>
     * ① 普通「递增」：一个规则一个游标，整批申请一段区间；
     * ② 「递增-按分支机构」：**按分支机构分组**，每个分支（含总会 0）各申请一段区间，互不影响；
     * ③ 其它片段（固定/变量等）不取值。
     */
    private Map<Long, Map<Integer, Integer>> allocateChunkNoValues(Integer shId, List<XhyNoRule> rules, List<XhyMemberOffer> offers) {
        Map<Long, Map<Integer, Integer>> valueMap = new HashMap<>(offers.size());
        offers.forEach(offer -> valueMap.put(offer.getId(), new HashMap<>(rules.size())));
        for (XhyNoRule rule : rules) {
            if (Objects.equals(XhyNoEnum.INCREASE.getType(), rule.getType())) {
                Integer upper = xhyNoService.allocateNo(rule.getId(), offers.size());
                // 规则行取不到（被删/并发删除）：直接报错让调用方处理，不能拿旧游标继续拼号
                AssertUtils.error(upper == null, "编号规则已变更，请刷新后重试！");
                fillIntervalValues(rule.getId(), upper - offers.size() + 1, offers, valueMap);
            } else if (Objects.equals(XhyNoEnum.INCREASE_BRANCH.getType(), rule.getType())) {
                // 分支维度：按分支机构分组，每组一段区间（总会 branchId=0 也是一组）
                Map<Integer, List<XhyMemberOffer>> groupMap = offers.stream().collect(Collectors.groupingBy(this::branchIdOf, LinkedHashMap::new, Collectors.toList()));
                groupMap.forEach((branchId, group) -> {
                    Integer upper = xhyNoService.allocateBranchNo(shId, rule.getId(), branchId, rule.getStartValue(), group.size());
                    AssertUtils.error(upper == null, "编号规则已变更，请刷新后重试！");
                    fillIntervalValues(rule.getId(), upper - group.size() + 1, group, valueMap);
                });
            }
        }
        return valueMap;
    }

    /**
     * 把区间 {@code [base, base + size - 1]} 按顺序分给这些任职（同一个片段的分配值）
     */
    private void fillIntervalValues(Integer ruleId, int base, List<XhyMemberOffer> offers, Map<Long, Map<Integer, Integer>> valueMap) {
        int index = 0;
        for (XhyMemberOffer offer : offers) {
            valueMap.get(offer.getId()).put(ruleId, base + index);
            index++;
        }
    }

    /**
     * 用取号得到的分配值拼号（{@code IncreaseRule}/{@code IncreaseBranchRule} 优先取 {@code allocatedValues}，不再叠加当前值）
     */
    private String genNoByValues(Integer shId, List<XhyNoRule> rules, List<FormFieldBo> formFields, Map<Long, Map<String, List<FormAnswerItem>>> ansMap, XhyMemberOffer offer, Map<Integer, Integer> values) {
        XhyNoGenerateBo noBo = buildNoBo(shId, rules, offer, null, formFields, ansMap.getOrDefault(offer.getId(), Collections.emptyMap()));
        noBo.getAllocatedValues().clear();
        if (values != null && !values.isEmpty()) {
            noBo.getAllocatedValues().putAll(values);
        }
        try {
            return xhyNoService.genNo(noBo);
        } catch (ValidateException e) {
            // 带上出问题的任职定位信息，便于按提示直接找到脏数据
            throw new ValidateException(enrichErrorMessage(e.getMessage(), offer));
        }
    }

    /**
     * 批量回写字段池答案（与 {@link #saveNoAnswer} 同一个 key 口径），片内一次写：
     * 已有答案行按 recordId 合并，没有答案行（极少）直接插入。
     */
    private void batchSaveNoAnswers(Integer shId, XhyGlobalFormConfig formConfig, Map<Long, XhyFormAnswer> answerRows, Map<Long, String> noMap) {
        if (formConfig == null || formConfig.getMemberPool() == null) {
            return;
        }
        String noKey = StaticFieldPool.MEMBER_NO.getId().toString();
        Date now = new Date();
        List<XhyFormAnswer> updateList = new ArrayList<>();
        List<XhyFormAnswer> insertList = new ArrayList<>();
        noMap.forEach((offerId, memberNo) -> {
            List<FormAnswerItem> items = Collections.singletonList(new FormAnswerItem(memberNo));
            XhyFormAnswer exist = answerRows.get(offerId);
            if (exist != null) {
                Map<String, List<FormAnswerItem>> answerMap = exist.getAnswer() == null ? new HashMap<>(2) : new HashMap<>(exist.getAnswer());
                answerMap.put(noKey, items);
                exist.setAnswer(answerMap);
                exist.setUpdateTime(now);
                updateList.add(exist);
                return;
            }
            XhyFormAnswer insert = new XhyFormAnswer();
            insert.setId(SequenceUtils.getLongSequence());
            insert.setShId(shId);
            insert.setFormId(formConfig.getMemberPool());
            insert.setRecordId(offerId);
            insert.setAnswer(new HashMap<>(Collections.singletonMap(noKey, items)));
            insert.setDeleted(false);
            insert.setCreateTime(now);
            insert.setUpdateTime(now);
            insertList.add(insert);
        });
        formService.batchInsertAnswer(insertList);
        formService.batchUpdateAnswer(updateList);
    }

    /**
     * 给编号生成的错误信息补上"出问题的任职定位"，便于按提示直接找到脏数据
     */
    private String enrichErrorMessage(String message, XhyMemberOffer offer) {
        if (offer == null) {
            return message;
        }
        return String.format("%s 出错的任职记录：id=%s", message, offer.getId());
    }

    @Override
    public String getCurrentOfferNo(Integer shId, Integer branchId, Integer jobId, Long excludeOfferId) {
        XhyMemberOffer offer = new XhyMemberOffer();
        offer.setShId(shId);
        offer.setBranchId(branchId);
        offer.setJobId(jobId);
        offer.setId(excludeOfferId);
        List<XhyNoRule> rules = getOfferNoRules(shId);
        if (CommonUtil.collectionIsNull(rules)) {
            return null;
        }
        XhyNoGenerateBo noBo = buildNoBo(shId, rules, offer, null);
        return genSkipOccupied(noBo, excludeOfferId, null);
    }

    @Override
    public void judgeOfferNo(Integer shId, String memberNo, Long excludeOfferId) {
        if (CommonUtil.isBlank(memberNo)) {
            return;
        }
        if (existsOfferNo(shId, memberNo, excludeOfferId)) {
            throw new ValidateException("任职编号:{}已存在！", memberNo);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOfferNo(Integer shId, Long offerId, String memberNo) {
        XhyMemberOffer offer = memberOfferMapper.selectByPrimaryKey(offerId);
        AssertUtils.error(offer == null || !Objects.equals(offer.getShId(), shId) || Boolean.TRUE.equals(offer.getDeleted()), "任职信息有误！");
        // 写编号也按任职归属机构收口，分会管理员不能改别的机构任职的编号
        branchScopeGuard.assertBranch(offer.getBranchId());
        // 空值不做修改：避免误清空历史编号
        if (CommonUtil.isBlank(memberNo)) {
            return;
        }
        judgeOfferNo(shId, memberNo, offerId);
        XhyMemberOffer update = new XhyMemberOffer();
        update.setId(offerId);
        update.setMemberNo(memberNo);
        update.setUpdateTime(new Date());
        memberOfferMapper.updateByPrimaryKeySelective(update);
        saveNoAnswer(shId, offerId, memberNo);
    }

    @Override
    public void saveNoAnswer(Integer shId, Long offerId, String memberNo) {
        if (offerId == null || CommonUtil.isBlank(memberNo)) {
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getMemberPool() == null) {
            return;
        }
        // 与会员编号共用字段池字段 memberNo，答案 key 用静态字段 id
        Map<String, List<FormAnswerItem>> answerMap = new HashMap<>(2);
        answerMap.put(StaticFieldPool.MEMBER_NO.getId().toString(), Collections.singletonList(new FormAnswerItem(memberNo)));
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setFormId(formConfig.getMemberPool());
        answer.setRecordId(offerId);
        answer.setAnswer(answerMap);
        // upsert：答案行不存在时插入，已存在时合并（不会冲掉机构/职务等其它答案）
        formService.saveUserFieldAnswer(answer);
    }

    /**
     * 从提交上来的任职表单答案里取"已填的任职编号"（字段池字段 memberNo，任职表单里可能已改名）
     */
    private String extractNoFromAnswers(List<FormFieldBo> providedAnswers) {
        if (CommonUtil.collectionIsNull(providedAnswers)) {
            return null;
        }
        return providedAnswers.stream().filter(e -> StaticFieldPool.MEMBER_NO.getFieldProperty().equals(e.getFieldProperty())).filter(e -> CommonUtil.collectionIsNotNull(e.getAnswerItems())).map(e -> e.getAnswerItems().get(0).getAnswer()).filter(CommonUtil::isNotBlank).findFirst().orElse(null);
    }

    /**
     * 取该协会的任职编号规则；无规则返回空列表
     */
    private List<XhyNoRule> getOfferNoRules(Integer shId) {
        return xhyNoService.getNoRuleList(shId, NoTypeEnum.OFFER_NO.getType(), null);
    }

    /**
     * 补号范围：编号为空、且**状态正常**（未离任）的任职
     */
    private List<XhyMemberOffer> findWithOutOfferNo(Integer shId, List<Long> offerIds) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        Example.Criteria criteria = 
        // 已离任(offer_status=0)的任职不再生成编号，只补状态正常的
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("offerStatus", 1).andCondition(" (member_no is null or member_no = \'\') ");
        if (CommonUtil.collectionIsNotNull(offerIds)) {
            criteria.andIn("id", offerIds);
        }
        return memberOfferMapper.selectByExample(example);
    }

    /**
     * 生成一个可用编号：走数据库原子分配（并发安全），撞号则再分配下一个（= 跳号）。
     * 与会员编号 {@code MemberNoGenerateServiceImpl#genMemberNoSkipOccupied} 口径一致。
     */
    private String genSkipOccupied(XhyNoGenerateBo noBo, Long excludeOfferId, Set<String> reservedNos) {
        int retryMax = offerNoProperties.getEffectiveCollisionRetryMax();
        // 开启原子分配：genNo 拼号前会对「递增」片段执行 UPDATE current_value = current_value + inc 并读回
        noBo.setAtomicAllocate(true);
        String availableNo = null;
        for (int attempt = 1; attempt <= retryMax; attempt++) {
            // 每次尝试固定 inc=1，清掉上一次的分配结果：
            // inc 是"这次把游标往前推几个"，原子分配（通用递增/按分支机构）每尝试一次就已真实推进一格并读回新值，
            // 必然拿到与上次不同的候选号，所以不需要、也不能按 attempt 累加（那样第 k 次会 +k，累计 1+2+…+k 白白跳号）。
            noBo.setInc(1);
            noBo.getAllocatedValues().clear();
            String candidate = xhyNoService.genNo(noBo);
            if (CommonUtil.isBlank(candidate)) {
                break;
            }
            boolean occupied = (reservedNos != null && reservedNos.contains(candidate)) || existsOfferNo(noBo.getShId(), candidate, excludeOfferId);
            if (!occupied) {
                availableNo = candidate;
                if (attempt > 1) {
                    log.info("任职编号撞号跳号成功, shId={}, offerId={}, attempts={}, memberNo={}", noBo.getShId(), excludeOfferId, attempt, availableNo);
                }
                break;
            }
            log.info("任职编号已占用，尝试跳号, shId={}, offerId={}, attempt={}/{}, candidate={}", noBo.getShId(), excludeOfferId, attempt, retryMax, candidate);
        }
        if (availableNo == null) {
            log.warn("任职编号连续{}个均已被占用, shId={}, offerId={}", retryMax, noBo.getShId(), excludeOfferId);
            throw new ValidateException("连续{}个任职编号均已被占用，请检查编号规则或手动占用情况后重试！", retryMax);
        }
        return availableNo;
    }

    /**
     * 同协会内该编号是否已被占用
     */
    private boolean existsOfferNo(Integer shId, String memberNo, Long excludeOfferId) {
        if (CommonUtil.isBlank(memberNo)) {
            return false;
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("memberNo", memberNo);
        if (excludeOfferId != null) {
            criteria.andNotEqualTo("id", excludeOfferId);
        }
        return memberOfferMapper.selectCountByExample(example) > 0;
    }

    private XhyNoGenerateBo buildNoBo(Integer shId, List<XhyNoRule> rules, XhyMemberOffer offer, List<FormFieldBo> providedAnswers) {
        return buildNoBo(shId, rules, offer, providedAnswers, loadOfferFormFields(shId), loadOfferAnswerMap(shId, offer.getId()));
    }

    private XhyNoGenerateBo buildNoBo(Integer shId, List<XhyNoRule> rules, XhyMemberOffer offer, List<FormFieldBo> providedAnswers, List<FormFieldBo> formFields, Map<String, List<FormAnswerItem>> answerMap) {
        List<FormFieldBo> formAnswers = assembleFormAnswers(formFields, providedAnswers, answerMap, offer);
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        // 分支机构：任职机构为空按总会（0）算，「递增-按分支机构」分段据此取各自的计数行
        noBo.setBranchId(branchIdOf(offer));
        noBo.setAllFragments(rules);
        noBo.setUpdateIncr(false);
        noBo.setThrowException(true);
        noBo.setFormAnswers(formAnswers);
        return noBo;
    }

    /**
     * 分支机构为空按总会（0）处理：总会也是一条独立的计数序列
     */
    private Integer branchIdOf(XhyMemberOffer offer) {
        return offer == null || offer.getBranchId() == null ? 0 : offer.getBranchId();
    }

    /**
     * 组装编号上下文里的表单答案：
     * 以任职表单字段为骨架（字段 id 与规则里的 variable 对应），依次用"提交上来的答案 → 库里的答案"填充，
     * 最后用任职记录本身的机构/职务覆盖（任职记录才是权威值）。
     */
    private List<FormFieldBo> assembleFormAnswers(List<FormFieldBo> formFields, List<FormFieldBo> providedAnswers, Map<String, List<FormAnswerItem>> answerMap, XhyMemberOffer offer) {
        Map<String, List<FormAnswerItem>> providedMap = new HashMap<>(0);
        if (CommonUtil.collectionIsNotNull(providedAnswers)) {
            providedAnswers.stream().filter(e -> e.getId() != null && CommonUtil.collectionIsNotNull(e.getAnswerItems())).forEach(e -> providedMap.put(e.getId().toString(), e.getAnswerItems()));
        }
        List<FormFieldBo> result = new ArrayList<>();
        for (FormFieldBo field : formFields) {
            FormFieldBo copy = new FormFieldBo();
            BeanUtils.copyProperties(field, copy);
            List<FormAnswerItem> items = providedMap.get(field.getId() == null ? "" : field.getId().toString());
            if (CommonUtil.collectionIsNull(items)) {
                items = answerMap.get(field.getAnswerMapKey());
            }
            copy.setAnswerItems(items);
            result.add(copy);
        }
        overwriteBranchAndJob(result, offer);
        return result;
    }

    /**
     * 机构/职务以任职记录为准：规则里的变量若绑的是这两个字段，取的一定是这条任职自己的值
     */
    private void overwriteBranchAndJob(List<FormFieldBo> fields, XhyMemberOffer offer) {
        overwriteAnswerByIdentity(fields, StaticFieldPool.BRANCH_ID.getFieldProperty(), offer.getBranchId());
        overwriteAnswerByIdentity(fields, StaticFieldPool.JOB_ID.getFieldProperty(), offer.getJobId());
    }

    private void overwriteAnswerByIdentity(List<FormFieldBo> fields, String fieldProperty, Integer identityId) {
        if (identityId == null) {
            return;
        }
        fields.stream().filter(e -> fieldProperty.equals(e.getFieldProperty())).forEach(e -> {
            // 保留答案里已有的显示名（来自提交的表单答案或库里的答案），只把 bizValue 校正为任职记录的值，
            // 这样编号生成失败时提示里能带上"北京分会/会长"这类可读名称
            String answer = e.getAnswer();
            if (CommonUtil.isBlank(answer) || Objects.equals(answer, identityId.toString())) {
                answer = identityId.toString();
            }
            e.setAnswerItems(Collections.singletonList(new FormAnswerItem(answer, identityId.toString())));
        });
    }

    /**
     * 任职表单字段（offer_form 的页面字段），字段 id 即规则里 variable 存的值
     */
    private List<FormFieldBo> loadOfferFormFields(Integer shId) {
        List<FormFieldBo> fields = new ArrayList<>();
        formService.getMemberPageFields(shId, MEMBER_TYPE_OFFER).forEach(page -> fields.addAll(page.getFields()));
        return fields;
    }

    private Map<String, List<FormAnswerItem>> loadOfferAnswerMap(Integer shId, Long offerId) {
        if (offerId == null) {
            return new HashMap<>(0);
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getMemberPool() == null) {
            return new HashMap<>(0);
        }
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), offerId);
        return answer == null ? new HashMap<>(0) : answer.answerKeyItemMap();
    }

    /**
     * 片内批量取答案行（拼号要用，落库回写也要用，只查一次）
     */
    private Map<Long, XhyFormAnswer> loadAnswerRows(Integer shId, XhyGlobalFormConfig formConfig, List<Long> offerIds) {
        if (formConfig == null || formConfig.getMemberPool() == null || CommonUtil.collectionIsNull(offerIds)) {
            return new HashMap<>(0);
        }
        return formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), offerIds).stream().filter(e -> e.getRecordId() != null).collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
    }
}
