package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FieldValueMasker;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dto.FeeRecordRowDto;
import com.shy.db.dto.MemberAnalysisBaseRowDto;
import com.shy.db.entity.ZpStatMemberFee;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberDataService;
import com.shy.db.service.MemberFormService;
import com.shy.db.service.StatMemberFeeService;
import com.shy.db.vo.DataVersionVo;
import com.shy.db.vo.FeeDataPageVo;
import com.shy.db.vo.MemberDataPageVo;
import com.shy.db.vo.MemberYearStatRowVo;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员/会费数据接口实现（open/ai/stat/**）：**只返回数据，不做任何统计聚合**。
 * <p>
 * 关键复用（避免重复造轮子）：
 * ① 会员表单答案的**批量组装 + 脱敏**复用 `MemberFormService#fillMemberListFieldAnswers`（按 member/user/company 三个池各一次批量查询，
 *    不循环查库；手机号/证件号脱敏走系统既有口径），出参结构复用 `SimpleFormAnswer`（页 → 字段 → 答案项，与控制台表单展示同构）；
 * ② 会费数据只取 `effective=1` 的缴费记录原始行，不做"应缴/未缴"判断；
 * ③ 年度快照数据历史读 `zp_stat_member_fee`、当年度/缺失年份用既有 `statYear` 实时算（**只读不落库**）。
 * <p>
 * 客户端缓存：三个数据接口的出参都带 `dataVersion`（见 {@link #dataVersion}），agent 先比对版本、一致即用本地缓存。
 */
@Service
public class MemberDataServiceImpl implements MemberDataService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberDataServiceImpl.class);
    /**
     * 单页上限：一次最多返回 1000 行（与 skill 文档一致）
     */
    private static final int MAX_PAGE_SIZE = 1000;
    /**
     * 默认单页行数
     */
    private static final int DEFAULT_PAGE_SIZE = 200;
    private static final int TYPE_PERSONAL = 1;
    private static final int TYPE_COMPANY = 2;
    /**
     * 图片类敏感字段：证件照不给 COS 链接（脱敏无意义，直接置为「已隐藏」）
     */
    private static final List<String> IMAGE_SENSITIVE_PROPERTIES = Collections.unmodifiableList(java.util.Arrays.asList(StaticFieldPool.ID_CARD_PIC_FRONT.getFieldProperty(), StaticFieldPool.ID_CARD_PIC_BACK.getFieldProperty(), StaticFieldPool.ID_PHOTO.getFieldProperty()));
    @Resource
    private XhyMemberMapper memberMapper;
    @Resource
    private FormService formService;
    @Resource
    private MemberFormService memberFormService;
    @Resource
    private StatMemberFeeService statMemberFeeService;

    @Override
    public MemberDataPageVo memberPage(Integer shId, Integer adminBranch, Integer memberType, Integer branchId, Integer page, Integer size) {
        assertMemberType(memberType);
        Integer branch = resolveBranch(adminBranch, branchId);
        int pageNo = normalizePage(page);
        int pageSize = normalizeSize(size);
        // 分页取会员（PageHelper 紧邻下一次 Mapper 查询）
        PageHelper.startPage(pageNo, pageSize);
        List<MemberAnalysisBaseRowDto> members = memberMapper.selectAnalysisBaseRows(shId, memberType, branch);
        MemberDataPageVo vo = new MemberDataPageVo();
        vo.setPage(pageNo);
        vo.setSize(pageSize);
        if (CollUtil.isEmpty(members)) {
            vo.setTotal(0);
            vo.setRows(Collections.emptyList());
            vo.setDataVersion(memberDataVersion(shId, memberType, branch));
            return vo;
        }
        vo.setTotal((int) PageInfo.of(members).getTotal());
        vo.setDataVersion(memberDataVersion(shId, memberType, branch));
        // 复用既有批量组装（按三个池各一次批量查询，不循环查库）；脱敏统一交给 SimpleFormAnswer 的敏感字段口径
        List<MemberListItem> items = members.stream().map(m -> {
            MemberListItem item = new MemberListItem();
            BeanUtil.copyProperties(m, item);
            return item;
        }).collect(Collectors.toList());
        memberFormService.fillMemberListFieldAnswers(shId, items, memberType, false);
        // 页骨架（页名/主体）用于把平铺的字段答案还原成"页 → 字段 → 答案项"，输出结构与控制台一致
        List<PageFieldBo> skeleton = formService.getMemberPageFields(shId, memberType);
        List<MemberDataPageVo.Row> rows = new ArrayList<>(items.size());
        for (MemberListItem item : items) {
            MemberDataPageVo.Row row = new MemberDataPageVo.Row();
            row.setMemberId(item.getMemberId());
            row.setUserId(item.getUserId());
            row.setCompanyId(item.getCompanyId());
            // 严格脱敏在 SimpleFormAnswer 内部执行（统一走 FieldValueMasker 的字段级策略）；
            // 同时按同一套策略收集被脱敏字段名，回给 agent 用于说明口径
            row.setMaskedFields(maskedFieldNames(item.getFormAnswers()));
            row.setFormAnswer(buildFormAnswer(skeleton, item.getFormAnswers()));
            rows.add(row);
        }
        vo.setRows(rows);
        return vo;
    }

    @Override
    public FeeDataPageVo feePage(Integer shId, Integer adminBranch, Integer memberType, Integer branchId, Integer page, Integer size) {
        if (memberType != null) {
            assertMemberType(memberType);
        }
        Integer branch = resolveBranch(adminBranch, branchId);
        int pageNo = normalizePage(page);
        int pageSize = normalizeSize(size);
        PageHelper.startPage(pageNo, pageSize);
        List<FeeRecordRowDto> records = memberMapper.selectFeePageRows(shId, memberType, branch);
        FeeDataPageVo vo = new FeeDataPageVo();
        vo.setPage(pageNo);
        vo.setSize(pageSize);
        vo.setDataVersion(feeDataVersion(shId, memberType, branch));
        if (CollUtil.isEmpty(records)) {
            vo.setTotal(0);
            vo.setRows(Collections.emptyList());
            return vo;
        }
        vo.setTotal((int) PageInfo.of(records).getTotal());
        vo.setRows(records.stream().map(r -> BeanUtil.copyProperties(r, FeeDataPageVo.Row.class)).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public DataVersionVo dataVersion(Integer shId, Integer adminBranch, String type, Integer memberType, Integer branchId) {
        Integer branch = resolveBranch(adminBranch, branchId);
        DataVersionVo vo = new DataVersionVo();
        if ("fee".equalsIgnoreCase(type)) {
            vo.setType("fee");
            vo.setDataVersion(feeDataVersion(shId, memberType, branch));
            vo.setTotal(totalFrom(feeVersionParts(shId, memberType, branch), 1));
            return vo;
        }
        if (memberType != null) {
            assertMemberType(memberType);
        }
        vo.setType("member");
        vo.setDataVersion(memberDataVersion(shId, memberType, branch));
        vo.setTotal(totalFrom(memberVersionParts(shId, memberType, branch), 1));
        return vo;
    }

    @Override
    public List<MemberYearStatRowVo> yearRows(Integer shId, Integer yearStart, Integer yearEnd, Integer[] jobIds) {
        if (yearStart == null || yearEnd == null || yearStart > yearEnd) {
            return Collections.emptyList();
        }
        int currentYear = DateUtil.year(new Date());
        // 历史年度读快照表；当年度或缺失年份用既有 statYear 实时算（**不落库**：读接口不写数据）
        Map<Integer, List<ZpStatMemberFee>> byYear = new LinkedHashMap<>();
        if (yearStart < currentYear) {
            List<ZpStatMemberFee> history = statMemberFeeService.findByYear(shId, yearStart, Math.min(yearEnd, currentYear - 1), jobIds);
            if (CollUtil.isNotEmpty(history)) {
                history.forEach(item -> byYear.computeIfAbsent(item.getStatYear(), k -> new ArrayList<>()).add(item));
            }
        }
        for (int year = yearStart; year <= yearEnd; year++) {
            if (year != currentYear && byYear.containsKey(year)) {
                continue;
            }
            List<ZpStatMemberFee> computed = statMemberFeeService.statYear(shId, year, jobIds);
            if (CollUtil.isNotEmpty(computed)) {
                byYear.put(year, computed);
            }
        }
        List<MemberYearStatRowVo> rows = new ArrayList<>();
        byYear.forEach((year, list) -> list.forEach(item -> {
            MemberYearStatRowVo row = new MemberYearStatRowVo();
            row.setStatYear(item.getStatYear() == null ? year : item.getStatYear());
            row.setJobId(item.getJobId());
            row.setJobName(item.getJobName());
            row.setMemberNum(item.getMemberNum() == null ? 0 : item.getMemberNum());
            rows.add(row);
        }));
        return rows;
    }

    // ==================== 组装与脱敏 ====================
    /**
     * 收集被脱敏/隐藏的字段名（与答案里实际处理过的字段一致）：按字段级策略判定，
     * 只用第一个非空答案值做内容兜底依据，与 `SimpleFormAnswer` 严格模式的判定完全同源。
     */
    private List<String> maskedFieldNames(List<FormFieldBo> fields) {
        if (CollUtil.isEmpty(fields)) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        for (FormFieldBo field : fields) {
            if (field == null || CollUtil.isEmpty(field.getAnswerItems())) {
                continue;
            }
            String firstAnswer = null;
            for (com.shy.common.bo.FormAnswerItem item : field.getAnswerItems()) {
                if (item != null && StrUtil.isNotBlank(item.getAnswer())) {
                    firstAnswer = item.getAnswer();
                    break;
                }
            }
            if (firstAnswer == null) {
                continue;
            }
            FieldValueMasker.Strategy strategy = FieldValueMasker.strategyOf(field.getFieldProperty(), field.getFieldName(), field.getParamType(), firstAnswer);
            if (FieldValueMasker.isMaskedStrategy(strategy)) {
                names.add(StrUtil.blankToDefault(field.getFieldName(), String.valueOf(field.getId())));
            }
        }
        return names;
    }

    /**
     * 把"平铺的字段答案"按会员页骨架还原成 `SimpleFormAnswer`（页 → 字段 → 答案项），
     * 无答案的页不返回；脱敏由 `SimpleFormAnswer.fromFormPageBos` 按敏感字段清单统一执行（复用既有口径）。
     */
    private SimpleFormAnswer buildFormAnswer(List<PageFieldBo> skeleton, List<FormFieldBo> fieldAnswers) {
        if (CollUtil.isEmpty(fieldAnswers)) {
            return SimpleFormAnswer.fromFormPageBos(Collections.emptyList());
        }
        // 按页分组（字段答案可能来自会员/个人/单位三个池，靠 pageId 归位）
        Map<Long, List<FormFieldBo>> byPageId = new LinkedHashMap<>();
        for (FormFieldBo field : fieldAnswers) {
            if (field == null || CollUtil.isEmpty(field.getAnswerItems())) {
                continue;
            }
            byPageId.computeIfAbsent(field.getPageId() == null ? 0L : field.getPageId(), k -> new ArrayList<>()).add(field);
        }
        if (byPageId.isEmpty()) {
            return SimpleFormAnswer.fromFormPageBos(Collections.emptyList());
        }
        List<FormPageBo> pages = new ArrayList<>();
        if (CollUtil.isNotEmpty(skeleton)) {
            for (PageFieldBo page : skeleton) {
                List<FormFieldBo> fields = byPageId.get(page.getId() == null ? 0L : page.getId());
                if (CollUtil.isEmpty(fields)) {
                    continue;
                }
                pages.add(buildPage(page.getPageName(), page.getFlag(), page.getId(), fields));
            }
        }
        // 骨架里没有的页（例如未纳入 getMemberPageFields 的池）兜底成单页，避免答案丢失
        int matched = pages.stream().mapToInt(p -> p.getPageFieldAnswers().get(0).getFields().size()).sum();
        if (matched < fieldAnswers.size()) {
            List<FormFieldBo> rest = fieldAnswers.stream().filter(f -> f != null && CollUtil.isNotEmpty(f.getAnswerItems()) && !withinSkeletonPages(f, skeleton)).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(rest)) {
                pages.add(buildPage("其他信息", null, 0L, rest));
            }
        }
        // strictMask=true：对外出口必须用严格脱敏（三层规则；生日转年龄段、图片/证照链接隐藏）
        return SimpleFormAnswer.fromFormPageBos(pages, true);
    }

    /**
     * 字段是否已被骨架页覆盖（用于兜底页判定）
     */
    private boolean withinSkeletonPages(FormFieldBo field, List<PageFieldBo> skeleton) {
        if (CollUtil.isEmpty(skeleton) || field.getPageId() == null) {
            return false;
        }
        return skeleton.stream().anyMatch(p -> Objects.equals(p.getId(), field.getPageId()));
    }

    private FormPageBo buildPage(String pageName, Integer flag, Long pageId, List<FormFieldBo> fields) {
        FormPageBo page = new FormPageBo();
        page.setId(pageId);
        page.setFlag(flag);
        page.setPageName(pageName);
        PageFieldBo pageField = new PageFieldBo();
        pageField.setId(pageId);
        pageField.setFlag(flag);
        pageField.setPageName(pageName);
        pageField.setFields(fields);
        page.setPageFieldAnswers(Collections.singletonList(pageField));
        return page;
    }

    /**
     * 图片类敏感字段（证件照/证件照片）置为「已隐藏」：这类字段的值是 COS 链接，
     * 掩码无意义，直接不给链接（其余脱敏交给 SimpleFormAnswer 的敏感字段口径）。
     */
    private List<FormFieldBo> hideImageSensitive(List<FormFieldBo> fields) {
        if (CollUtil.isEmpty(fields)) {
            return Collections.emptyList();
        }
        for (FormFieldBo field : fields) {
            if (field == null || CollUtil.isEmpty(field.getAnswerItems())) {
                continue;
            }
            if (StrUtil.isNotBlank(field.getFieldProperty()) && IMAGE_SENSITIVE_PROPERTIES.contains(field.getFieldProperty())) {
                field.getAnswerItems().forEach(item -> {
                    if (item != null) {
                        item.setAnswer("已隐藏");
                    }
                });
            }
        }
        return fields;
    }

    // ==================== 数据版本 ====================
    /**
     * 会员数据版本串 = 会员表（max id|行数|max update_time）+ 会员表单答案表 max(update_time)。
     * 两者都算，是因为"只改了资料字段"时会员表 update_time 不一定会变。
     */
    private String memberDataVersion(Integer shId, Integer memberType, Integer branchId) {
        String memberPart = CollUtil.isEmpty(memberVersionParts(shId, memberType, branchId)) ? "0" : memberVersionParts(shId, memberType, branchId).get(0);
        String answerPart = "0";
        List<Long> formIds = memberFormIds(shId, memberType);
        if (CollUtil.isNotEmpty(formIds)) {
            answerPart = memberMapper.selectMemberAnswerVersionParts(shId, formIds);
        }
        return "member:" + memberPart + "|" + StrUtil.blankToDefault(answerPart, "0");
    }

    private List<String> memberVersionParts(Integer shId, Integer memberType, Integer branchId) {
        return memberMapper.selectMemberDataVersionParts(shId, memberType, branchId);
    }

    private List<String> feeVersionParts(Integer shId, Integer memberType, Integer branchId) {
        return memberMapper.selectFeeDataVersionParts(shId, memberType, branchId);
    }

    private String feeDataVersion(Integer shId, Integer memberType, Integer branchId) {
        List<String> parts = feeVersionParts(shId, memberType, branchId);
        return "fee:" + (CollUtil.isEmpty(parts) ? "0" : parts.get(0));
    }

    /**
     * 从版本材料 `max id|行数|max update_time` 里取指定下标（1=行数）
     */
    private Integer totalFrom(List<String> parts, int index) {
        if (CollUtil.isEmpty(parts) || StrUtil.isBlank(parts.get(0))) {
            return 0;
        }
        String[] segments = parts.get(0).split("\\|");
        if (segments.length <= index || StrUtil.isBlank(segments[index])) {
            return 0;
        }
        try {
            return Integer.parseInt(segments[index]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 会员表单 id 集合（答案表更新时间并入版本用）
     */
    private List<Long> memberFormIds(Integer shId, Integer memberType) {
        List<PageFieldBo> pages = formService.getMemberPageFields(shId, memberType);
        if (CollUtil.isEmpty(pages)) {
            return Collections.emptyList();
        }
        return pages.stream().map(PageFieldBo::getFormId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    // ==================== 小工具 ====================
    private void assertMemberType(Integer memberType) {
        AssertUtils.error(memberType == null || (TYPE_PERSONAL != memberType && TYPE_COMPANY != memberType), "只支持分析个人会员与单位会员");
    }

    /**
     * 分支范围：appKey 为分支管理员时强制其分支，否则用入参
     */
    private Integer resolveBranch(Integer adminBranch, Integer branchId) {
        return adminBranch != null && adminBranch != 0 ? adminBranch : branchId;
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
