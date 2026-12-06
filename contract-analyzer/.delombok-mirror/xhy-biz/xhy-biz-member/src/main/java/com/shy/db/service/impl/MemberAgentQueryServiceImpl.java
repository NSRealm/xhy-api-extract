package com.shy.db.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyGlobalProcessConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.ApplyStatusEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.CertService;
import com.shy.db.service.LoginQueryService;
import com.shy.db.service.MemberAgentQueryService;
import com.shy.db.service.MemberBranchQueryService;
import com.shy.db.service.MemberCertService;
import com.shy.db.service.MemberCompanyQueryService;
import com.shy.db.service.MemberOfferQueryService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserApplyService;
import com.shy.db.service.UserService;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.vo.MemberAgentStatusVo;
import com.shy.db.vo.MemberAgentVo;
import com.shy.db.vo.MemberApplyAgentListVo;
import com.shy.db.vo.MemberApplyAgentVo;
import com.shy.db.vo.MemberCertAgentItemVo;
import com.shy.db.vo.MemberCertAgentVo;
import com.shy.db.vo.MemberCertListAgentVo;
import com.shy.db.vo.MemberChangeApplyConfigAgentVo;
import com.shy.db.vo.MemberOfferAgentVo;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;

/**
 * AI 智能体会员域只读查询实现。
 * <p>
 * 会籍判定链路：用户 → 名下 xhy_member 记录（只认个人/单位会员）→ 有效期；
 * 单位会籍链路：用户所属单位（company_id 优先，回退单位名）→ 该单位名下会员记录 → 有效期。
 */
@Service
public class MemberAgentQueryServiceImpl implements MemberAgentQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberAgentQueryServiceImpl.class);
    /**
     * 会籍类型白名单：只认个人会员(1)与单位会员(2)。
     *  3=团体会员为预留未启用；4=会员任职属任职信息（xhy_member_offer 语义），都不属于会籍。
     */
    private static final List<Integer> MEMBER_TYPES = Arrays.asList(MemberTypeEnum.PERSONAL.getMemberType(), MemberTypeEnum.COMPANY.getMemberType());
    /**
     * 单位会员类型：会籍列表里该类型的记录需补单位 id/单位名
     */
    private static final Integer COMPANY_TYPE = MemberTypeEnum.COMPANY.getMemberType();
    /**
     * 单位定位来源：按用户所属单位id命中（最准，单位改名/简称不一致也能命中）
     */
    private static final String SOURCE_COMPANY_ID = "companyId";
    /**
     * 单位定位来源：按单位名命中
     */
    private static final String SOURCE_COMPANY_NAME = "companyName";
    /**
     * 单位定位来源：未定位到单位（用户没填单位 / 单位名对不上）
     */
    private static final String SOURCE_NONE = "none";
    /**
     * 单位定位来源（2026-09-17 新增，**优先级最高**）：命中用户**名下未过期的单位会籍记录**。
     * <p>
     * 用户作为单位的代表人/联络人时，该单位的会籍记录本就挂在他名下（`xhy_member.user_id = 本人`），
     * 比他个人资料里的单位字段更贴他的认知；只有名下没有有效单位会籍时才回落到资料定位。
     */
    private static final String SOURCE_MEMBER_RECORD = "memberRecord";
    /**
     * 申请类型：入会申请（11）
     */
    private static final int APPLY_TYPE_JOIN = 11;
    /**
     * 申请类型：任职申请（13）
     */
    private static final int APPLY_TYPE_OFFER = 13;
    /**
     * 智能体关注的申请类型：入会 + 任职（企业入驻 12 不在范围内）
     */
    private static final List<Integer> APPLY_TYPES = Arrays.asList(APPLY_TYPE_JOIN, APPLY_TYPE_OFFER);
    /**
     * 历史申请最多回多少条（没有进行中申请时才回历史）
     */
    private static final int RECENT_APPLY_LIMIT = 5;
    /**
     * 「我的证书」单类证书每页条数：与小程序列表一致（20 条/页）
     */
    private static final int CERT_PAGE_SIZE = 20;
    @Autowired
    private UserService userService;
    /**
     * 单位变更申请是否开通：读租户全局流程配置里的 member_change_apply 模板
     */
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberQueryService memberQueryService;
    /**
     * 会员业务 Service：证书可见性要用 checkOweFee（会费到期不展示证书，与小程序同源）
     */
    @Autowired
    private MemberService memberService;
    /**
     * 商会配置 SPI：读 certConfig.oweFeeDisplay（配置为"欠费也显示证书"时跳过欠费判断）
     */
    @Autowired
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Autowired
    private MemberCompanyQueryService memberCompanyQueryService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertService certService;
    @Autowired
    private LoginQueryService loginQueryService;
    /**
     * 在任任职：复用现成的「在任 + 未删除」口径（底层 MemberOfferQuerySupport 已带 offer_status=1），不重写查询条件
     */
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    /**
     * 任职机构名：branchId → 机构名（一次成 Map，不在循环里查）
     */
    @Autowired
    private MemberBranchQueryService memberBranchQueryService;
    /**
     * 申请单：进行中/历史/事项描述全部复用 C 端同源方法，避免与「我的申请」口径漂移
     */
    @Autowired
    private UserApplyService userApplyService;


    /**
     * 单位定位结果：company 为 null 表示未定位到单位
     */
    private static class CompanyInfo {
        private final XhyCompany company;
        private final String source;

        CompanyInfo(XhyCompany company, String source) {
            this.company = company;
            this.source = source;
        }
    }

    /**
     * 会籍状态 + 在任任职。
     * <p>
     * <b>单位支线按问法裁剪</b>：只有 {@code scope=company}（用户明确问「我的单位是不是会员」）才做单位会籍判定；
     * 其余一律按 {@code self} 处理——此时**不查单位、不回 companySource**。原因是泛问「我的会员信息」时若也跑
     * 单位定位，服务端会把单位痕迹回给模型、智能体还可能补一张「完善单位信息」引导卡（引导卡是单卡、产出即下发），
     * 个人会员就会看到与自己无关的单位信息。
     */
    @Override
    public MemberAgentStatusVo getMemberStatus(Long userId, String scope) {
        MemberAgentStatusVo vo = new MemberAgentStatusVo();
        XhyUser user = userService.getById(userId);
        if (user == null) {
            vo.setCompanySource(SOURCE_NONE);
            return vo;
        }
        // 1) 会籍列表：多条会籍全部返回（含已过期），由 AI 区分有效/过期后作答
        List<MemberAgentVo> personalVos = buildMemberVos(loadMemberships(userId));
        vo.setPersonal(personalVos);
        // 2) 在任任职：随会员信息一起下发（小程序「我的」页同样把会籍职务与任职职务合成"身份"）。
        //    任职与会籍互相独立——非会员也能有任职，故单独成视图，不塞进会籍里；离任记录不在本视图范围
        vo.setOffers(buildOfferVos(user.getShId(), memberOfferQueryService.getByUserId(user.getShId(), userId)));
        // 3) 单位会籍判定：**只在明确问单位时做**（见方法注释）。scope 传错/传空一律当作 self，不报错——
        //    模型幻觉出一个不存在的 scope 不该让整轮对话失败
        if (isCompanyScope(scope)) {
            // 优先用本人名下的单位会籍记录（他作为该单位代表人/联络人，这条记录本就挂在他名下），
            // 只有名下没有有效单位会籍时才回落到个人资料里的单位——避免"会籍里有单位、却提示资料里没填单位"的自相矛盾
            MemberAgentVo recordCompany = findValidCompanyMembership(personalVos);
            if (recordCompany != null) {
                vo.setCompanySource(SOURCE_MEMBER_RECORD);
                // 该单位有未过期会籍，即"是会员单位"；直接复用会籍列表里那条（memberId/mcId 与卡片一致，不再二次查询）
                recordCompany.setIsMember(true);
                vo.setCompany(recordCompany);
            } else {
                CompanyInfo companyInfo = resolveCompany(user);
                vo.setCompanySource(companyInfo.source);
                MemberAgentVo companyVo = buildCompanyMemberVo(companyInfo);
                // 单位不是会员时不下发单位会籍，避免 AI 把「单位未入会」误答成「单位是会员」
                vo.setCompany(companyVo != null && Boolean.TRUE.equals(companyVo.getIsMember()) ? companyVo : null);
            }
        }
        // 4) 当前登录身份（zp_login.member_id）：会费页按当前身份缴费，智能体据此决定哪张会籍卡能挂「缴纳会费」
        ZpLogin login = loginQueryService.getByUserId(user.getShId(), userId);
        Long currentMemberId = login == null ? null : login.getMemberId();
        // zp_login.member_id 为 0 表示当前身份不是会籍（如仅员工身份），此处统一归一为 null
        vo.setCurrentMemberId(currentMemberId == null || currentMemberId <= 0 ? null : currentMemberId);
        return vo;
    }

    /**
     * 是否"问单位"的查询范围：只认 company，其余（null/空/非法值）一律按本人处理
     */
    private boolean isCompanyScope(String scope) {
        return SCOPE_COMPANY.equalsIgnoreCase(StringUtils.trimToEmpty(scope));
    }

    /**
     * 我的入会/任职申请进度。
     * <p>
     * 进行中优先：入会申请、任职申请各取最新一条（同小程序「我的申请」的 `getUnfinishedRecord` 口径，含当前流程节点）；
     * **都没有时**才回最近已完成的（≤5 条），让"我申请过吗/通过了吗"也答得上来。两组互斥，不混在一起。
     */
    @Override
    public MemberApplyAgentListVo getMyApplies(Long userId) {
        MemberApplyAgentListVo vo = new MemberApplyAgentListVo();
        XhyUser user = userService.getById(userId);
        if (user == null) {
            return vo;
        }
        Integer shId = user.getShId();
        // 1) 进行中的申请
        List<XhyMemberApply> unfinished = new ArrayList<>(APPLY_TYPES.size());
        for (Integer applyType : APPLY_TYPES) {
            XhyMemberApply apply = userApplyService.getUnfinishedRecord(shId, userId, applyType);
            if (apply != null) {
                unfinished.add(apply);
            }
        }
        if (!unfinished.isEmpty()) {
            vo.setUnfinished(buildApplyVos(shId, unfinished));
            return vo;
        }
        // 2) 没有进行中的：给最近已完成的，按提交时间倒序截前 N 条
        vo.setRecent(buildApplyVos(shId, loadRecentCompletedApplies(shId, userId)));
        return vo;
    }

    /**
     * 单位变更申请是否已开通。
     * <p>
     * 与 {@code ChangeApplyServiceImpl.pushProcess} 的校验保持一致：模板 id 为空或 0 即视为未开通。
     * 同时返回「单位基本信息」是否可进入（是否有单位会员/单位管理员身份），供 AI 决定是否发卡。
     * 只读，不写库。
     */
    @Override
    public MemberChangeApplyConfigAgentVo getChangeApplyConfig(Long userId) {
        MemberChangeApplyConfigAgentVo vo = new MemberChangeApplyConfigAgentVo();
        XhyUser user = userService.getById(userId);
        if (user == null || user.getShId() == null) {
            vo.setMemberChangeApplyEnabled(false);
            vo.setContactEditable(false);
            vo.setHasCompany(false);
            return vo;
        }
        // 「单位基本信息」页允许单位会员（代表人/联络人）或单位管理员进入；
        // 普通个人会员没有关联单位时不能发卡，避免点进去只看到空态。
        vo.setHasCompany(memberUserService.checkIsCompanyAdmin(userId) != null);
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(user.getShId());
        Integer templateId = processConfig == null ? null : processConfig.getMemberChangeApply();
        vo.setMemberChangeApplyEnabled(templateId != null && templateId != 0);
        // 联系人是否允许直接编辑与审批流程是两个开关：能直接改就不引导用户再走审批
        GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(user.getShId());
        vo.setContactEditable(globalConfig != null && Boolean.TRUE.equals(globalConfig.getContactEditable()));
        return vo;
    }

    /**
     * 最近已完成的申请：入会与任职各取一页（**有界**查询，不整表拉取），合并后按库里的提交时间倒序截取。
     * <p>
     * 历史记录不做流程节点推导（没有进行中的流程实例），状态直接按 {@code apply_status} 判断是否已完成。
     */
    private List<XhyMemberApply> loadRecentCompletedApplies(Integer shId, Long userId) {
        List<XhyMemberApply> merged = new ArrayList<>();
        for (Integer applyType : APPLY_TYPES) {
            Map<String, Object> page = userApplyService.getApplyList(shId, userId, 1, RECENT_APPLY_LIMIT, applyType);
            Object list = page == null ? null : page.get("list");
            if (!(list instanceof List)) {
                continue;
            }
            for (Object item : (List<?>) list) {
                if (item instanceof XhyMemberApply) {
                    merged.add((XhyMemberApply) item);
                }
            }
        }
        return 
        // 已完成 = apply_status 99（历史记录 processUserBo 为空，getApplyStatus() 即库值）
        merged.stream().filter(apply -> Objects.equals(ApplyStatusEnum.COMPLETE.getStatus(), apply.getApplyStatus())).sorted(Comparator.comparing(XhyMemberApply::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder()))).limit(RECENT_APPLY_LIMIT).collect(Collectors.toList());
    }

    /**
     * 申请记录 → 视图。
     * <p>
     * 状态必须取 {@link XhyMemberApply#getApplyStatus()}（实体重写方法，会按当前流程节点推导，如缴费节点 → 待支付），
     * 直接读字段会与小程序显示不一致；申请事项描述走 {@code getApplySubject} **批量**反查（不在循环里查库）。
     */
    private List<MemberApplyAgentVo> buildApplyVos(Integer shId, List<XhyMemberApply> applies) {
        List<MemberApplyAgentVo> result = new ArrayList<>();
        if (CollUtil.isEmpty(applies)) {
            return result;
        }
        List<Long> applyIds = applies.stream().map(XhyMemberApply::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> subjectMap = applyIds.isEmpty() ? Collections.emptyMap() : userApplyService.getApplySubject(shId, applyIds);
        for (XhyMemberApply apply : applies) {
            MemberApplyAgentVo item = new MemberApplyAgentVo();
            item.setApplyId(apply.getId());
            item.setApplyType(apply.getApplyType());
            item.setApplyTypeText(applyTypeText(apply.getApplyType()));
            item.setMemberType(apply.getMemberType());
            item.setMemberTypeText(apply.getMemberType() == null ? null : MemberTypeEnum.getDescByType(apply.getMemberType()));
            item.setSubjectText(subjectMap.get(apply.getId()));
            Integer statusCode = apply.getApplyStatus();
            item.setStatusCode(statusCode);
            item.setStatusText(applyStatusText(statusCode));
            // 需要本人缴费的两档状态（等待支付/审核通过待支付）：卡片据此决定是否给「去缴费」按钮
            item.setNeedPay(statusCode != null && ApplyStatusEnum.needPay(statusCode));
            ProcessUserBo processUserBo = apply.getProcessUserBo();
            if (processUserBo != null) {
                item.setCurrentNodeName(StringUtils.trimToNull(processUserBo.getNodeName()));
            }
            // 驳回原因：审核拒绝理由优先，其次当前节点的驳回备注；两者都没有就不填（不编造）
            String rejectReason = StringUtils.trimToNull(apply.getReason());
            item.setRejectReason(rejectReason != null || processUserBo == null ? rejectReason : StringUtils.trimToNull(processUserBo.getRejectRemark()));
            item.setProcessId(apply.getProcessId());
            item.setCreateTime(formatDateTime(apply.getCreateTime()));
            result.add(item);
        }
        return result;
    }

    /**
     * 在任任职 → 视图：机构名一次成 Map 批量补（不含离任——上游 {@code getByUserId} 已限定 offer_status=1）。
     * <p>
     * 机构已下线或类型不在 Map 里时不填机构名（**不写「总会」兜底**，否则会把分会任职说成总会任职）；
     * branchId=0 表示总会，Map 里有总会名。
     */
    private List<MemberOfferAgentVo> buildOfferVos(Integer shId, List<XhyMemberOffer> offers) {
        List<MemberOfferAgentVo> result = new ArrayList<>();
        if (CollUtil.isEmpty(offers)) {
            return result;
        }
        Map<Integer, String> branchMap = memberBranchQueryService.getBranchMap(shId, true);
        for (XhyMemberOffer offer : offers) {
            MemberOfferAgentVo item = new MemberOfferAgentVo();
            item.setOfferId(offer.getId());
            item.setJobName(StringUtils.trimToNull(offer.getJobName()));
            item.setBranchId(offer.getBranchId());
            if (offer.getBranchId() != null) {
                item.setBranchName(StringUtils.trimToNull(branchMap.get(offer.getBranchId())));
            }
            item.setJoinTime(formatDate(offer.getJoinTime()));
            item.setMemberNo(StringUtils.trimToNull(offer.getMemberNo()));
            result.add(item);
        }
        return result;
    }

    /**
     * 申请状态码 → ApplyStatusEnum 文案；未知码返回 null（不编造）
     */
    private String applyStatusText(Integer statusCode) {
        if (statusCode == null) {
            return null;
        }
        for (ApplyStatusEnum value : ApplyStatusEnum.values()) {
            if (value.getStatus() == statusCode) {
                return value.getDesc();
            }
        }
        return null;
    }

    /**
     * 申请类型文案：11 入会申请、13 任职申请；其它类型（如企业入驻 12）不在智能体范围内，返回 null
     */
    private String applyTypeText(Integer applyType) {
        if (applyType == null) {
            return null;
        }
        if (applyType == APPLY_TYPE_JOIN) {
            return "入会申请";
        }
        if (applyType == APPLY_TYPE_OFFER) {
            return "任职申请";
        }
        return null;
    }

    /**
     * 会员证书：**只答当前登录身份那张会籍的证书**，可见性与小程序「我的证书」同口径。
     * <p>
     * 两处口径必须跟随小程序（禅道 bug 8085）：
     * <ol>
     *   <li><b>身份范围</b>：用 {@code zp_login.member_id}（当前登录身份）定位会籍，只取该会籍的
     *       {@code xhy_member.mc_id}。原实现把名下**所有**会籍的 mc_id 收集起来查，等于跨身份取证——
     *       当前身份的证书一旦不可见，就回落到别的身份的证书，用户看到"不是我的证书"。</li>
     *   <li><b>欠费隐藏</b>：商会未配置「欠费也显示证书」（{@code certConfig.oweFeeDisplay}）时，
     *       欠费（会费到期）用户看不到证书——与 {@code MemberCertQueryServiceImpl#getMemberCertByUserId}
     *       完全相同的判断，否则会出现"小程序看不到、AI 还能查到"。此时回 {@code blockedByOweFee=true}
     *       让智能体引导缴费，**不要**把"有证书但欠费"答成"您暂无会员证书"。</li>
     * </ol>
     */
    @Override
    public MemberCertAgentVo getMemberCert(Long userId) {
        MemberCertAgentVo vo = new MemberCertAgentVo();
        XhyUser user = userService.getById(userId);
        if (user == null) {
            return vo;
        }
        Integer shId = user.getShId();
        // 1) 当前登录身份（zp_login.member_id）：非会籍身份（如仅员工身份）没有"本人会员证书"可言
        ZpLogin login = loginQueryService.getByUserId(shId, userId);
        if (login == null || login.getMemberId() == null || login.getMemberId() <= 0) {
            return vo;
        }
        XhyMember member = memberQueryService.getById(login.getMemberId());
        if (member == null || member.getMcId() == null || member.getMcId() <= 0) {
            return vo;
        }
        // 2) 先确认**确实有这张证**：证书自身有效性过滤（awardStatus=1/invalid=0/online=1/auditStatus=1/deleted=0）
        //    在 getMemberCertsByIds 内。顺序很重要——"没证书"与"有证书但被欠费挡住"要分成两种状态回给智能体
        List<ZpMemberCert> certs = memberCertService.getMemberCertsByIds(shId, Collections.singletonList(member.getMcId()), null);
        if (CollUtil.isEmpty(certs)) {
            return vo;
        }
        // 3) 欠费判断：与「我的证书」同源（商会配置成"欠费也显示"时才跳过）。
        //    有证书 + 欠费未缴清 → 标记 blockedByOweFee，让智能体引导缴费（而不是答"您暂无会员证书"）
        if (!isCertDisplayWhenOweFee(shId) && memberService.checkOweFee(shId, userId, member.getCompanyId())) {
            vo.setBlockedByOweFee(true);
            return vo;
        }
        ZpMemberCert cert = certs.get(0);
        vo.setHasCert(true);
        // 会员证书id：供卡片跳「证书详情」页（certDetail 无 id 参数会直接 return 白屏）
        vo.setCertId(cert.getId());
        vo.setCertName(resolveCertName(cert));
        vo.setCertNo(cert.getCertNo());
        vo.setAwardTime(formatDate(cert.getAwardTime()));
        vo.setExpireTime(formatDate(cert.getExpireTime()));
        vo.setCertImg(cert.getCertImg());
        // 只答当前身份这一本证书，不回"还有 N 张"（其余身份的证书不属于本次回答，见禅道 bug 8085）
        return vo;
    }

    @Override
    public MemberCertListAgentVo getMyCerts(Long userId) {
        MemberCertListAgentVo vo = new MemberCertListAgentVo();
        XhyUser user = userService.getById(userId);
        if (user == null) {
            return vo;
        }
        Integer shId = user.getShId();
        // 当前登录会籍：企业资质按单位 companyId 查；会员证靠 mc_id 识别（不按证书名猜）
        ZpLogin login = loginQueryService.getByUserId(shId, userId);
        Long companyId = null;
        Long memberCertId = null;
        if (login != null && login.getMemberId() != null && login.getMemberId() > 0) {
            XhyMember member = memberQueryService.getById(login.getMemberId());
            if (member != null) {
                companyId = member.getCompanyId();
                memberCertId = member.getMcId();
            }
        }
        // 欠费拦截：与小程序「我的证书」同源——组织配置"欠费不展示证书"且用户欠费时，整列表都不返回证书
        if (!isCertDisplayWhenOweFee(shId) && memberService.checkOweFee(shId, userId, companyId)) {
            vo.setBlockedByOweFee(true);
            return vo;
        }
        // 两类证书分别查（人员证书按 userId；企业资质按单位 companyId），与小程序两个 tab 一一对应
        Map<String, Object> personal = certService.getMemberCertByUserId(userId, null, 2, 1, CERT_PAGE_SIZE, null, null, null, null, false);
        Map<String, Object> company = companyId != null && companyId > 0 ? certService.getMemberCertByUserId(userId, companyId, 1, 1, CERT_PAGE_SIZE, null, null, null, null, false) : Collections.emptyMap();
        vo.setPersonalCert(certTotal(personal) > 0);
        vo.setCompanyCert(certTotal(company) > 0);
        vo.setTotal(certTotal(personal) + certTotal(company));
        // 合并两类、按颁发时间倒序（与小程序排序一致），最多保留 20 条供智能体挑卡片
        Map<Long, ZpMemberCert> merged = new LinkedHashMap<>();
        certList(personal).forEach(cert -> merged.putIfAbsent(cert.getId(), cert));
        certList(company).forEach(cert -> merged.putIfAbsent(cert.getId(), cert));
        // 会员证 id 复制成 final：lambda 里引用（memberCertId 在分支里赋值，不是 effectively final）
        final Long memberCertFinal = memberCertId;
        vo.setList(merged.values().stream().sorted(Comparator.comparing(ZpMemberCert::getAwardTime, Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(ZpMemberCert::getId, Comparator.nullsLast(Comparator.reverseOrder()))).limit(CERT_PAGE_SIZE).map(cert -> toCertItem(cert, memberCertFinal)).collect(Collectors.toList()));
        return vo;
    }

    /**
     * 单类证书结果里的总数（无数据/被拦截时 map 为空，按 0 处理）
     */
    private int certTotal(Map<String, Object> page) {
        Object total = page == null ? null : page.get("total");
        return total instanceof Number ? ((Number) total).intValue() : 0;
    }

    /**
     * 单类证书结果里的列表（可见性过滤已在证书 Service 内完成，与小程序同源）
     */
    @SuppressWarnings("unchecked")
    private List<ZpMemberCert> certList(Map<String, Object> page) {
        Object list = page == null ? null : page.get("list");
        return list instanceof List ? (List<ZpMemberCert>) list : Collections.emptyList();
    }

    /**
     * 证书行 → 智能体列表项：状态判定与小程序一致（30 天内预警、过期标过期）
     */
    private MemberCertAgentItemVo toCertItem(ZpMemberCert cert, Long memberCertId) {
        MemberCertAgentItemVo item = new MemberCertAgentItemVo();
        item.setMemberCertId(cert.getId());
        item.setCertType(cert.getCertType());
        // 列表查询已批量回填模板名；为空才回查模板（避免逐条查库）
        item.setCertName(StringUtils.isNotBlank(cert.getCertName()) ? cert.getCertName() : resolveCertName(cert));
        item.setUsername(cert.getUsername());
        item.setCertNo(cert.getCertNo());
        item.setCertImg(firstCertImg(cert.getCertImg()));
        item.setAwardTime(formatDate(cert.getAwardTime()));
        item.setExpireTime(formatDate(cert.getExpireTime()));
        item.setState(certExpireState(cert.getExpireTime()));
        item.setAuditNode(certAuditNode(cert.getProcessUserBo()));
        // 审核状态透出给智能体：待审核/已退回的证书需要模型能说清进度，不能只靠流程节点文案
        item.setAuditStatus(cert.getAuditStatus());
        item.setMemberCert(memberCertId != null && memberCertId.equals(cert.getId()));
        return item;
    }

    /**
     * 证书图多张时取第一张（与小程序列表展示一致）
     */
    private String firstCertImg(String certImg) {
        if (StringUtils.isBlank(certImg)) {
            return null;
        }
        int comma = certImg.indexOf(',');
        return comma > 0 ? certImg.substring(0, comma) : certImg;
    }

    /**
     * 有效期状态：1=正常 2=30 天内到期 3=已过期；无有效期返回 null（与小程序 state 计算一致）
     */
    private Integer certExpireState(Date expireTime) {
        if (expireTime == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        long expire = expireTime.getTime();
        if (expire < now) {
            return 3;
        }
        return expire - now <= 30L * 24 * 60 * 60 * 1000 ? 2 : 1;
    }

    /**
     * 进行中流程文案：与小程序列表的"审核中/退回重填"标签一致
     */
    private String certAuditNode(ProcessUserBo process) {
        if (process == null || StringUtils.isBlank(process.getNodeType())) {
            return null;
        }
        if ("operation".equals(process.getNodeType())) {
            return StringUtils.isNotBlank(process.getNodeName()) ? process.getNodeName() : "审核中";
        }
        return "start".equals(process.getNodeType()) ? "退回重填" : null;
    }

    /**
     * 商会是否配置了「欠费也显示证书」（{@code certConfig.oweFeeDisplay}）。
     * 配置缺失/读取不到时返回 false —— 即"要控制"，与 {@code MemberCertQueryServiceImpl#oweFeeDisplay} 一致。
     */
    private boolean isCertDisplayWhenOweFee(Integer shId) {
        GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(shId);
        return config != null && config.getCertConfig() != null && config.getCertConfig().isOweFeeDisplay();
    }

    /**
     * 加载该用户名下的会籍记录（仅个人/单位会员）。
     * <p>
     * getMemberInfoByUserId 合并了两个数据源，可能混入会员任职(4)记录；同时会籍可能被逻辑删除，
     * 因此这里按 memberType 白名单 + deleted 过滤，并按 id 去重（同一会籍可能两个数据源各返回一次）。
     */
    private List<XhyMember> loadMemberships(Long userId) {
        List<XhyMember> members = memberUserService.getMemberInfoByUserId(userId, null);
        Map<Long, XhyMember> unique = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(members)) {
            for (XhyMember member : members) {
                if (member == null || member.getId() == null || member.getMemberType() == null) {
                    continue;
                }
                // 排除任职(4)与预留团体会员(3)，避免把任职信息答成会籍
                if (!MEMBER_TYPES.contains(member.getMemberType())) {
                    continue;
                }
                // 排除逻辑删除记录（其中一个数据源不带 deleted 条件，需在此兜底）
                if (Boolean.TRUE.equals(member.getDeleted())) {
                    continue;
                }
                unique.putIfAbsent(member.getId(), member);
            }
        }
        return new ArrayList<>(unique.values());
    }

    /**
     * 会籍记录 → 对外视图（含已过期记录，expired 标记区分）。
     * <p>
     * 单位会籍（memberType=2）需一并带上单位 id 与单位名：该记录挂在代表人名下（xhy_member.user_id = 代表人），
     * 会出现在「本人会籍列表」里，不补单位名的话卡片只能显示「单位会员」而看不出是哪家单位。
     * 单位名按 companyId **批量**取，不在循环内单查。
     */
    private List<MemberAgentVo> buildMemberVos(List<XhyMember> members) {
        Map<Long, XhyCompany> companyMap = loadCompaniesOfMembers(members);
        List<MemberAgentVo> list = new ArrayList<>();
        for (XhyMember member : members) {
            MemberAgentVo item = new MemberAgentVo();
            item.setMemberId(member.getId());
            // 会籍挂的会员证书id：卡片「查看会员证书」按它跳到证书详情页（页面无 id 会白屏）
            item.setMcId(member.getMcId() == null || member.getMcId() <= 0 ? null : member.getMcId());
            item.setMemberType(member.getMemberType());
            item.setMemberTypeText(MemberTypeEnum.getDescByType(member.getMemberType()));
            item.setMemberNo(member.getMemberNo());
            item.setJobName(member.getJobName());
            item.setExpireTime(formatDate(member.getExpireTime()));
            item.setExpired(!memberQueryService.isNotExpired(member));
            if (COMPANY_TYPE.equals(member.getMemberType()) && member.getCompanyId() != null) {
                item.setCompanyId(member.getCompanyId());
                XhyCompany company = companyMap.get(member.getCompanyId());
                item.setCompanyName(company == null ? null : company.getCompanyName());
            }
            list.add(item);
        }
        return list;
    }

    /**
     * 批量取单位会籍记录涉及的单位（去重后一次查询；无单位会籍时返回空 Map，不发起查询）
     */
    private Map<Long, XhyCompany> loadCompaniesOfMembers(List<XhyMember> members) {
        List<Long> companyIds = new ArrayList<>();
        for (XhyMember member : members) {
            if (COMPANY_TYPE.equals(member.getMemberType()) && member.getCompanyId() != null && member.getCompanyId() > 0 && !companyIds.contains(member.getCompanyId())) {
                companyIds.add(member.getCompanyId());
            }
        }
        if (companyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyCompany> companies = memberCompanyQueryService.findByIdsWithContent(companyIds);
        Map<Long, XhyCompany> companyMap = new HashMap<>();
        if (CollUtil.isNotEmpty(companies)) {
            for (XhyCompany company : companies) {
                companyMap.put(company.getId(), company);
            }
        }
        return companyMap;
    }

    /**
     * 从本人会籍列表里挑出**未过期的单位会籍**（作为"所属单位是会员单位"的判定依据，优先级高于个人资料里的单位）。
     * <p>
     * 口径：单位会籍记录挂在代表人/联络人名下（`xhy_member.user_id = 本人`），本人问"我的单位是不是会员"时，
     * 这条记录比资料里的单位字段更贴他的认知；多条时取第一条未过期的（与会籍列表展示顺序一致）。
     *
     * @param personalVos 本人会籍视图列表（含已过期）
     * @return 命中的单位会籍视图（与列表中是**同一个对象引用**，保证 memberId/mcId 与卡片一致）；无则 null
     */
    private MemberAgentVo findValidCompanyMembership(List<MemberAgentVo> personalVos) {
        if (CollUtil.isEmpty(personalVos)) {
            return null;
        }
        for (MemberAgentVo item : personalVos) {
            // 只看单位会籍（memberType=2）且未过期的那条；需要 isMember 语义时由调用方置 true
            if (COMPANY_TYPE.equals(item.getMemberType()) && !Boolean.TRUE.equals(item.getExpired())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 定位用户所属单位（**只认用户自己的资料**，不接受客户端口述的单位名）。
     * 优先级：用户所属单位id > 用户填写的单位名；都没有则返回 SOURCE_NONE，由调用方引导完善个人资料。
     */
    private CompanyInfo resolveCompany(XhyUser user) {
        Integer shId = user.getShId();
        // 1) 用户所属单位id：ID 维度不受单位改名/简称影响，作为首选
        if (user.getCompanyId() != null && user.getCompanyId() > 0) {
            XhyCompany company = memberCompanyQueryService.findById(user.getCompanyId());
            if (company != null) {
                return new CompanyInfo(company, SOURCE_COMPANY_ID);
            }
        }
        // 2) 回退用户填写的单位名（老数据可能没有 company_id）
        String userName = StringUtils.trimToNull(user.getCompanyName());
        if (userName == null) {
            return new CompanyInfo(null, SOURCE_NONE);
        }
        XhyCompany company = memberCompanyQueryService.getExistByCompanyName(shId, userName);
        return new CompanyInfo(company, company == null ? SOURCE_NONE : SOURCE_COMPANY_NAME);
    }

    /**
     * 单位会籍视图：单位存在即返回（isMember 表达是否有未过期会籍），单位查不到返回 null
     */
    private MemberAgentVo buildCompanyMemberVo(CompanyInfo companyInfo) {
        if (companyInfo.company == null) {
            return null;
        }
        // 单位名下可能有多条会员记录（多届/多分支），取第一条未过期的作为单位会籍
        List<XhyMember> members = memberQueryService.getByCompanyId(companyInfo.company.getShId(), companyInfo.company.getId());
        XhyMember member = memberQueryService.getNotExpiredMemberId(members);
        MemberAgentVo vo = new MemberAgentVo();
        vo.setCompanyId(companyInfo.company.getId());
        vo.setCompanyName(companyInfo.company.getCompanyName());
        vo.setIsMember(member != null);
        if (member != null) {
            // 单位会籍命中的记录，字段口径与个人会籍一致
            vo.setMemberId(member.getId());
            vo.setMcId(member.getMcId() == null || member.getMcId() <= 0 ? null : member.getMcId());
            vo.setMemberType(member.getMemberType());
            vo.setMemberTypeText(MemberTypeEnum.getDescByType(member.getMemberType()));
            vo.setMemberNo(member.getMemberNo());
            vo.setJobName(member.getJobName());
            vo.setExpireTime(formatDate(member.getExpireTime()));
            vo.setExpired(false);
        }
        return vo;
    }

    /**
     * 证书名称：zp_member_cert.cert_name 是 @Transient 字段（实体上不落库），
     * 需按 cert_id 取证书模板名；查询异常只影响名称，不影响证书编号/有效期等主体信息。
     */
    private String resolveCertName(ZpMemberCert cert) {
        try {
            ZpCert template = certService.getCertById(cert.getCertId());
            return template == null ? null : template.getCertName();
        } catch (Exception e) {
            log.warn("获取会员证书模板名失败 certId={}", cert.getCertId(), e);
            return null;
        }
    }

    /**
     * 日期格式化：对外统一 yyyy-MM-dd（Agent 侧不消费时间戳）
     */
    private String formatDate(Date date) {
        return date == null ? null : DateUtil.formatDate(date);
    }

    /**
     * 时间格式化：申请提交时间对外统一 yyyy-MM-dd HH:mm（秒对用户无意义，且卡片一行放不下）
     */
    private String formatDateTime(Date date) {
        return date == null ? null : DateUtil.format(date, "yyyy-MM-dd HH:mm");
    }
}
