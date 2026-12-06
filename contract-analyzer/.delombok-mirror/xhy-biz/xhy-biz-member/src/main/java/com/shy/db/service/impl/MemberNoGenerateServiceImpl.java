package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.prop.MemberNoProperties;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.ZpRoleMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.MEMBER_NO;

@Service
public class MemberNoGenerateServiceImpl implements MemberNoGenerateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberNoGenerateServiceImpl.class);
    /**
     * 会员创建后补号的幂等锁前缀（按 memberId，粒度极小，只用于防止同一会员被补两次号）
     */
    private static final String MEMBER_NO_FILL_LOCK = "member:no:fill:";
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private JobService jobService;
    @Autowired
    private ZpRoleMapper roleMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private XhyNoService xhyNoService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MemberNoOccupancyChecker occupancyChecker;
    @Autowired
    private MemberNoProperties memberNoProperties;

    @Override
    public List<XhyMember> findWithOutMemberNo(Integer shId, List<Long> memberIds) {
        ZPExample example = new ZPExample(XhyMember.class);
        Example.Criteria c = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andCondition(" (member_no is null or member_no = \'\') ");
        if (CommonUtil.collectionIsNotNull(memberIds)) {
            c.andIn("id", memberIds);
        }
        return memberMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchGenMemberNo(Integer shId, List<Long> memberIds, String lockKey) {
        List<XhyMember> memberList = findWithOutMemberNo(shId, memberIds);
        try {
            batchGenMemberNoInternal(shId, memberList);
        } finally {
            redisUtil.del(lockKey);
        }
    }

    @Override
    public String genMemberNo(Integer shId, Integer memberType, List<Integer> jobIds, List<FormFieldBo> formAnswers, Long memberId) {
        AssertUtils.error(CommonUtil.collectionIsNull(jobIds), "请先设置职务再生成会员编号！");
        int noRuleType = chamberConfigService.getMemberNoGenType(shId, memberType);
        TKJob job = jobService.getMaxJob(jobIds);
        ZpRole role = getRoleByRoleCode(shId, job.getRoleCode());
        Integer jobLevelId = role == null ? null : role.getId();
        Long tagId = job.getTagId();
        if (formAnswers == null && memberId != null) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
            XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), memberId);
            formAnswers = formAnswer.getAnswers();
        }
        List<XhyNoRule> sortedNoRuleList = xhyNoService.getNoRuleList(shId, noRuleType, null);
        if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
            return null;
        }
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setJobLevelId(jobLevelId);
        noBo.setTagId(tagId);
        noBo.setUpdateIncr(false);
        noBo.setAllFragments(sortedNoRuleList);
        noBo.setThrowException(true);
        noBo.setFormAnswers(formAnswers);
        // 单号：走数据库原子分配取号（并发安全），撞号则再分配下一个
        return genMemberNoSkipOccupied(noBo, memberId, null);
    }

    /**
     * 会员创建**提交后**补齐会员编号（可重跑、幂等、不抛异常）。
     * <p>
     * 为什么放提交后：取号原先在审核事务内的 {@code getApplyAnswer} 里做，是长事务的贡献者之一；
     * 取号本身也不需要占着建会员事务的锁窗口，移到提交后能显著收窄事务。
     * <p>
     * 口径：① 已有编号直接返回（管理端手填的号已在创建事务内由 {@code judgeMemberNoWithMemberId} 校验）；
     * ② 无编号则原子取号并回写 {@code xhy_member.member_no} 与会员表单答案；③ 仅正式会员（isSettle≠1）补号，
     * 入驻企业不参与会员编号；④ 未配置编号规则（取不到号）只记日志；⑤ 任何失败只记日志，
     * **不阻断会员创建**（调用方事务已提交，会员主体必须保留）。
     *
     * @param shId          商会 id
     * @param memberId      会员 id
     * @param memberFormDto 会员表单 DTO，补号成功后回填 memberNo（供后续证书取号）
     * @return 最终编号；未生成时返回 null
     */
    @Override
    public String fillMemberNoAfterCreate(Integer shId, Long memberId, MemberFormDto memberFormDto) {
        if (memberFormDto == null || memberId == null) {
            return null;
        }
        if (CommonUtil.isNotBlank(memberFormDto.getMemberNo())) {
            return memberFormDto.getMemberNo();
        }
        // 幂等保护：同一会员只补一次；拿不到锁说明别的线程正在补，直接返回交由对方完成
        RLock noLock = redisUtil.getLock(MEMBER_NO_FILL_LOCK + memberId);
        boolean locked = false;
        try {
            locked = noLock.tryLock(3, TimeUnit.SECONDS);
            if (!locked) {
                log.info("会员编号补齐跳过：补号处理中, shId={}, memberId={}", shId, memberId);
                return null;
            }
            XhyMember dbMember = memberMapper.selectByPrimaryKey(memberId);
            if (dbMember == null || Boolean.TRUE.equals(dbMember.getIsSettle())) {
                return null;
            }
            // 再查一次库：并发/重跑场景下可能已被补上号
            if (CommonUtil.isNotBlank(dbMember.getMemberNo())) {
                memberFormDto.setMemberNo(dbMember.getMemberNo());
                fillMemberNoAnswer(memberFormDto, dbMember.getMemberNo());
                return dbMember.getMemberNo();
            }
            // formAnswers 传 null：实现内部会按 memberId 读刚提交的会员表单答案
            String memberNo = genMemberNo(shId, memberFormDto.getMemberType(), memberFormDto.getJobId(), null, memberId);
            if (CommonUtil.isBlank(memberNo)) {
                // 未配置编号规则等：保持空号，不算失败
                log.info("会员编号未生成（可能未配置编号规则）, shId={}, memberId={}", shId, memberId);
                return null;
            }
            // 只更新 member_no 一列，避免整行更新覆盖提交后其它步骤（排序号/证书）写入的字段
            XhyMember update = new XhyMember();
            update.setId(memberId);
            update.setMemberNo(memberNo);
            memberMapper.updateByPrimaryKeySelective(update);
            // 回写会员表单答案中的「会员编号」字段（与批量补号同一写法）
            formService.upsertSingleFieldAnswer(shId, MEMBER_NO, SubjectEnum.MEMBER_FIELD_FORM, memberId, new FormAnswerItem(memberNo));
            // 内存答案同步填上：后续证书生成要按会员编号取 certNo
            memberFormDto.setMemberNo(memberNo);
            fillMemberNoAnswer(memberFormDto, memberNo);
            log.info("会员编号补齐完成, shId={}, memberId={}, memberNo={}", shId, memberId, memberNo);
            return memberNo;
        } catch (Exception e) {
            log.error("会员编号补齐失败, shId={}, memberId={}", shId, memberId, e);
            return null;
        } finally {
            if (locked) {
                noLock.unlock();
            }
        }
    }

    /**
     * 把编号写进内存中的会员表单答案（「会员编号」字段），供同一提交后链路里的证书生成取值。
     */
    private void fillMemberNoAnswer(MemberFormDto memberFormDto, String memberNo) {
        if (CommonUtil.collectionIsNull(memberFormDto.getFormAnswers())) {
            return;
        }
        memberFormDto.getFormAnswers().forEach(e -> {
            if (Objects.equals(e.getFieldProperty(), MEMBER_NO.getFieldProperty())) {
                e.setAnswerItems(Collections.singletonList(new FormAnswerItem(memberNo)));
            }
        });
    }

    private void batchGenMemberNoInternal(Integer shId, List<XhyMember> memberList) {
        if (memberList.isEmpty()) {
            return;
        }
        int personalRule = chamberConfigService.getMemberNoGenType(shId, MemberTypeEnum.PERSONAL.getMemberType());
        int companyRule = chamberConfigService.getMemberNoGenType(shId, MemberTypeEnum.COMPANY.getMemberType());
        Map<Integer, TKJob> jobMap = new HashMap<>();
        List<ZpRole> roleList = getRolesByShId(shId);
        Map<Integer, ZpRole> roleMap = roleList.stream().collect(Collectors.toMap(ZpRole::getRoleCode, e -> e));
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        Map<Integer, List<XhyMember>> map = memberList.stream().collect(Collectors.groupingBy(XhyMember::getMemberType));
        List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
        Map<Long, List<FormFieldBo>> ansMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::getAnswers, (a, b) -> a));
        Set<String> batchAssignedNos = new HashSet<>();
        for (Map.Entry<Integer, List<XhyMember>> entry : map.entrySet()) {
            Integer memberType = entry.getKey();
            int noRuleType = memberType == 1 ? personalRule : companyRule;
            List<XhyNoRule> sortedNoRuleList = xhyNoService.getNoRuleList(shId, noRuleType, null);
            // 每个会员独立原子分配取号，无需组内累计 inc、也无需组末回写游标
            for (XhyMember member : entry.getValue()) {
                if (CommonUtil.collectionIsNull(sortedNoRuleList)) {
                    String typeMsg = noRuleType == 2 ? "" : noRuleType == 3 ? "个人会员" : "单位会员";
                    throw new ValidateException("未设置" + typeMsg + "编号生成规则！无法生成！");
                }
                TKJob job = jobMap.getOrDefault(member.getJobId(), jobService.findById(member.getJobId()));
                jobMap.put(member.getJobId(), job);
                ZpRole role = roleMap.get(job.getRoleCode());
                Integer jobLevelId = role == null ? null : role.getId();
                Long tagId = job.getTagId();
                noBo.setShId(shId);
                noBo.setJobLevelId(jobLevelId);
                noBo.setTagId(tagId);
                noBo.setThrowException(true);
                noBo.setAllFragments(sortedNoRuleList);
                noBo.setUpdateIncr(false);
                noBo.setFormAnswers(ansMap.get(member.getId()));
                // 批量补号同样走原子分配（每次分配 1 个，撞号自动再分配），游标由分配动作本身推进
                String genMemberNo = genMemberNoSkipOccupied(noBo, member.getId(), batchAssignedNos);
                member.setMemberNo(genMemberNo);
                batchAssignedNos.add(genMemberNo);
                formService.upsertSingleFieldAnswer(member.getShId(), MEMBER_NO, SubjectEnum.MEMBER_FIELD_FORM, member.getId(), new FormAnswerItem(genMemberNo));
            }
            // 游标已随取号时的原子分配推进并单独提交，此处只落库会员编号
            memberMapper.batchUpdateSelective(entry.getValue());
        }
    }

    /**
     * 生成可用会员编号：走**数据库原子分配**取号，撞号则再分配下一个（= 跳号），
     * 重试上限取自 Nacos {@code member.no.collisionRetryMax}。
     * <p>
     * 与旧实现的区别：旧实现是"读游标值 + 内存 inc 累加拼号，成功/耗尽时再一次性推进游标"，
     * 并发下两个事务会算出同一个号（{@code existsMemberNo} 走一致性读，看不到对方未提交的插入），
     * 只能靠 {@code member:create:lock} 串行兜着。改为原子分配后，每次尝试由数据库行锁保证分配到不同的值，
     * 因此不再需要那把 Redis 锁；撞号即消耗一个号（与原实现"跳过被占用号"的结果一致，仅消耗时机更早）。
     *
     * @param noBo        已组装的编号上下文
     * @param memberId    排除自身（可为 null）
     * @param reservedNos 额外视为占用的编号（如批内已分配），可为 null
     * @return 可用编号
     */
    private String genMemberNoSkipOccupied(XhyNoGenerateBo noBo, Long memberId, Set<String> reservedNos) {
        int retryMax = memberNoProperties.getEffectiveCollisionRetryMax();
        // 开启原子分配：genNo 拼号前会对递增片段执行「UPDATE current_value = current_value + inc」并读回
        noBo.setAtomicAllocate(true);
        String availableNo = null;
        for (int attempt = 1; attempt <= retryMax; attempt++) {
            // 每次尝试固定 inc=1，清掉上一次的分配结果：
            // inc 是"这次把游标往前推几个"，原子分配（通用递增/职级/分类）每尝试一次就已真实推进一格并读回新值，
            // 必然拿到与上次不同的候选号，所以不需要、也不能按 attempt 累加（那样第 k 次会 +k，累计 1+2+…+k 白白跳号）。
            noBo.setInc(1);
            noBo.getAllocatedValues().clear();
            String candidate = xhyNoService.genNo(noBo);
            if (CommonUtil.isBlank(candidate)) {
                break;
            }
            boolean occupied = (reservedNos != null && reservedNos.contains(candidate)) || occupancyChecker.exists(noBo.getShId(), null, candidate, memberId);
            if (!occupied) {
                availableNo = candidate;
                if (attempt > 1) {
                    log.info("会员编号撞号跳号成功, shId={}, memberId={}, attempts={}, memberNo={}", noBo.getShId(), memberId, attempt, availableNo);
                }
                break;
            }
            log.info("会员编号已占用，尝试跳号, shId={}, memberId={}, attempt={}/{}, candidate={}", noBo.getShId(), memberId, attempt, retryMax, candidate);
        }
        if (availableNo != null) {
            // 游标已在分配时推进（独立事务提交），此处无需再回写
            return availableNo;
        }
        log.warn("会员编号连续{}个均已被占用, shId={}, memberId={}", retryMax, noBo.getShId(), memberId);
        throw new ValidateException("连续{}个会员编号均已被占用，请检查编号规则或手动占用情况后重试！", retryMax);
    }

    private ZpRole getRoleByRoleCode(Integer shId, Integer roleCode) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("roleCode", roleCode).andEqualTo("deleted", false);
        return roleMapper.selectByExampleLimitOne(example);
    }

    private List<ZpRole> getRolesByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order ");
        return roleMapper.selectByExample(example);
    }
}
