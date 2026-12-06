package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.LoginBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.UserAttendBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.UserAttendSubjectTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dao.XhyUserAttendMapper;
import com.shy.db.bo.UserAttendExportSearchBo;
import com.shy.db.entity.XhyUserAttend;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.UserAttendService;
import com.shy.db.spi.attend.UserAttendTitleSpi;
import com.shy.db.spi.company.CompanyReadSpi;
import com.shy.db.spi.login.LoginReadSpi;
import com.shy.db.spi.member.MemberCardInfoBo;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.UserAttendListVo;
import com.shy.db.vo.UserAttendTypeCountVo;
import com.shy.db.vo.UserAttendYearReportVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 会员动态（我的参与）读侧服务实现 —— kernel 域。
 * 原装配层集中实现已去域化：主体标题按 code 经 {@link UserAttendTitleSpi} 自动分派（参照订单标题模式），
 * 会员/用户/单位/登录信息经 MemberReadSpi / MemberUserSpi / CompanyReadSpi / LoginReadSpi 获取，
 * 本类不依赖任何业务域 Service。
 *
 * @author lxl
 */
@Service
public class UserAttendServiceImpl implements UserAttendService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserAttendServiceImpl.class);
    /**
     * 跨页导出按会员分批查询，避免一次 size=10000000 超时/OOM，也避免 PageHelper 截断漏数
     */
    private static final int EXPORT_MEMBER_BATCH_SIZE = 500;
    /**
     * 姓名/标题反查上限，避免 LIKE 命中过多后拼超长 IN
     */
    private static final int KEYWORD_ID_LIMIT = 200;
    @Resource
    private XhyUserAttendMapper userAttendMapper;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private MemberReadSpi memberReadSpi;
    @Resource
    private MemberUserSpi memberUserSpi;
    @Resource
    private CompanyReadSpi companyReadSpi;
    @Resource
    private LoginReadSpi loginReadSpi;
    /**
     * 主体标题 Provider 全量注入，按 code 自动分派（各域实现注册自己的支持 code）。
     */
    @Resource
    private List<UserAttendTitleSpi> attendTitleServices;

    @Override
    public Map<String, Object> getList(Integer shId, Integer type, Integer status, Long userId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyUserAttend.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("type", type).andEqualTo("deleted", false);
        if (type == 1) {
            //我参与的
            switch (status) {
            case 1: 
                //待参与
                criteria.andIsNull("attendTime");
                example.setOrderByClause(" start_time desc ");
                break;
            case 2: 
                //进行中
                criteria.andLessThan("startTime", new Date()).andGreaterThan("endTime", new Date()).andIsNull("attendTime");
                example.setOrderByClause(" end_time desc ");
                break;
            case 3: 
                //已参与
                criteria.andIsNotNull("attendTime");
                example.setOrderByClause(" attend_time desc ");
                break;
            }
        } else {
            //我发布的
            example.setOrderByClause(" attend_time desc ");
        }
        PageHelper.startPage(page, size);
        List<XhyUserAttend> list = type == 2 ? userAttendMapper.getLatestPublishList(shId, userId) : userAttendMapper.selectByExample(example);
        if (CollUtil.isNotEmpty(list)) {
            Map<String, List<XhyUserAttend>> codeMap = list.stream().collect(Collectors.groupingBy(XhyUserAttend::getSubjectTypeCode));
            setTitle(codeMap);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    public void setTitle(Map<String, List<XhyUserAttend>> codeMap) {
        for (String code : codeMap.keySet()) {
            List<XhyUserAttend> list = codeMap.get(code);
            List<Long> subjectIds = list.stream().map(XhyUserAttend::getSubjectId).collect(Collectors.toList());
            Map<Long, String> titleMap = getTitleByCodeAndSubjectId(list.get(0).getShId(), code, subjectIds);
            if (titleMap != null) {
                for (XhyUserAttend attend : list) {
                    attend.setTitle(titleMap.getOrDefault(attend.getSubjectId(), ""));
                }
            }
        }
    }

    /**
     * 按主体类型 code 自动分派到各域标题 Provider（参照订单标题 OrderTitleService 模式），
     * 无匹配 Provider 时返回 null（与原集中 switch 默认分支一致）。
     */
    public Map<Long, String> getTitleByCodeAndSubjectId(Integer shId, String code, List<Long> subjectIds) {
        for (UserAttendTitleSpi titleService : attendTitleServices) {
            if (titleService.getSupportedCodes().contains(code)) {
                return titleService.getTitleMapByIds(code, subjectIds, shId);
            }
        }
        return null;
    }

    @Override
    public List<UserAttendListVo> getAttendList(Integer shId, Long memberId, Long userId, Integer page, Integer size, Integer subjectType, Date startTime, Date endTime) {
        return queryAttendList(shId, memberId, userId, page, size, subjectType, startTime, endTime, null);
    }

    /**
     * 获取动态列表：传 memberId 时按会员类型查（单位会员按 companyId，个人会员按 userId），或直接传 userId 查询。
     */
    private List<UserAttendListVo> queryAttendList(Integer shId, Long memberId, Long userId, Integer page, Integer size, Integer subjectType, Date startTime, Date endTime, String keyword) {
        AssertUtils.error((memberId == null || memberId == 0) && (userId == null || userId == 0), "参数错误");
        List<Long> nameUserIds = null;
        List<Long> titleSubjectIds = null;
        boolean keywordSearch = StrUtil.isNotBlank(keyword);
        if (keywordSearch) {
            String searchText = toLikeKeyword(keyword.trim());
            nameUserIds = limitKeywordIds(() -> memberUserSpi.getIdsByUsername(shId, searchText));
            if (subjectType != null) {
                titleSubjectIds = limitKeywordIds(() -> listSubjectIdsByTitle(shId, subjectType, searchText));
            }
            if (nameUserIds == null && titleSubjectIds == null) {
                return emptyAttendPage(page, size);
            }
        }
        List<XhyUserAttend> list;
        Long companyId = null;
        if (memberId != null && memberId > 0) {
            // 先查会员信息，再 startPage，避免 PageHelper 被会员查询消耗导致不分页
            MemberBo member = getMemberById(memberId);
            if (member == null) {
                return emptyAttendPage(page, size);
            }
            if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
                if (member.getCompanyId() == null || member.getCompanyId() <= 0) {
                    return emptyAttendPage(page, size);
                }
                companyId = member.getCompanyId();
                PageHelper.startPage(page, size);
                // 单位会员：同一参与主体(subjectType+subjectId)只展示最新一条
                list = userAttendMapper.getCompanyAttendList(shId, companyId, subjectType, startTime, endTime, nameUserIds, titleSubjectIds);
            } else {
                if (member.getUserId() == null || member.getUserId() <= 0) {
                    return emptyAttendPage(page, size);
                }
                PageHelper.startPage(page, size);
                list = userAttendMapper.getUserAttendList(shId, member.getUserId(), subjectType, startTime, endTime, nameUserIds, titleSubjectIds);
            }
        } else {
            PageHelper.startPage(page, size);
            list = userAttendMapper.getUserAttendList(shId, userId, subjectType, startTime, endTime, nameUserIds, titleSubjectIds);
        }
        if (CollUtil.isEmpty(list)) {
            return toAttendListVos(list);
        }
        Map<String, List<XhyUserAttend>> codeMap = list.stream().collect(Collectors.groupingBy(XhyUserAttend::getSubjectTypeCode));
        setTitle(codeMap);
        fillParticipantNames(shId, companyId, list);
        return toAttendListVos(list);
    }

    @Override
    public Long getSelfMemberId(Integer shId, Long userId, Long myMemberId) {
        AssertUtils.notNull(shId, "shId");
        AssertUtils.notNull(userId, "userId");
        LoginBo login = loginReadSpi.getByUserId(userId);
        Long loginMemberId = login != null ? login.getMemberId() : null;
        Long memberId = (myMemberId != null && myMemberId > 0) ? myMemberId : loginMemberId;
        AssertUtils.error(memberId == null || memberId <= 0, "请先登录会员");
        MemberBo member = getMemberById(memberId);
        AssertUtils.error(member == null || !Objects.equals(member.getShId(), shId), "会员信息不存在");
        if (Objects.equals(loginMemberId, memberId) || Objects.equals(member.getUserId(), userId)) {
            return memberId;
        }
        List<UserBo> users = memberUserSpi.getByMemberIdWithCompanyEmployee(shId, memberId);
        boolean belongs = CollUtil.isNotEmpty(users) && users.stream().anyMatch(user -> user != null && Objects.equals(user.getId(), userId));
        AssertUtils.error(!belongs, "无权查看该会员动态");
        return memberId;
    }

    @Override
    public UserAttendYearReportVo getAttendYearReport(Integer shId, Long memberId, Integer year) {
        AssertUtils.notNull(shId, "shId");
        AssertUtils.notNull(memberId, "memberId");
        AssertUtils.error(year == null || year < 2000 || year > 2100, "年份不正确");
        MemberBo member = getMemberById(memberId);
        AssertUtils.error(member == null || !Objects.equals(member.getShId(), shId), "会员信息不存在");
        Date[] yearRange = buildYearRange(year);
        Date startTime = yearRange[0];
        Date endTime = yearRange[1];
        List<UserAttendTypeCountVo> items;
        if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
            if (member.getCompanyId() == null || member.getCompanyId() <= 0) {
                items = Collections.emptyList();
            } else {
                items = userAttendMapper.countCompanyAttendByType(shId, member.getCompanyId(), null, startTime, endTime);
            }
        } else {
            if (member.getUserId() == null || member.getUserId() <= 0) {
                items = Collections.emptyList();
            } else {
                items = userAttendMapper.countUserAttendByType(shId, member.getUserId(), null, startTime, endTime);
            }
        }
        if (items == null) {
            items = new ArrayList<>();
        }
        items.removeIf(item -> item == null || item.getSubjectType() == null || item.getCount() == null || item.getCount() <= 0);
        items.sort(Comparator.comparing(UserAttendTypeCountVo::getSubjectType));
        for (UserAttendTypeCountVo item : items) {
            UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(item.getSubjectType());
            item.setTypeName(typeEnum != null ? typeEnum.getTypeName() : "");
        }
        UserAttendYearReportVo report = new UserAttendYearReportVo();
        report.setMemberId(memberId);
        report.setMemberType(member.getMemberType());
        report.setYear(year);
        report.setItems(items);
        fillYearReportMemberInfo(shId, memberId, report);
        return report;
    }

    private void fillYearReportMemberInfo(Integer shId, Long memberId, UserAttendYearReportVo report) {
        MemberCardInfoBo card = memberReadSpi.getMemberCardInfo(shId, memberId);
        if (card == null) {
            return;
        }
        report.setJobName(card.getJobName());
        report.setMemberType(card.getMemberType());
        report.setMemberName(card.getMemberName());
        report.setAvatar(card.getAvatar());
    }

    @Override
    public List<UserAttendListVo> getAttendListByYear(Integer shId, Long memberId, Integer year, Integer subjectType, Integer page, Integer size, String keyword) {
        Date startTime = null;
        Date endTime = null;
        if (year != null) {
            Date[] yearRange = buildYearRange(year);
            startTime = yearRange[0];
            endTime = yearRange[1];
        }
        return queryAttendList(shId, memberId, null, page, size, subjectType, startTime, endTime, keyword);
    }

    private List<Long> listSubjectIdsByTitle(Integer shId, Integer subjectType, String titleKeyword) {
        UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(subjectType);
        if (typeEnum == null || StrUtil.isBlank(typeEnum.getCode())) {
            return Collections.emptyList();
        }
        String code = typeEnum.getCode();
        for (UserAttendTitleSpi titleService : attendTitleServices) {
            if (titleService.getSupportedCodes().contains(code)) {
                List<Long> subjectIds = titleService.getSubjectIdsByTitle(code, shId, titleKeyword);
                return subjectIds == null ? Collections.emptyList() : subjectIds;
            }
        }
        return Collections.emptyList();
    }

    private List<Long> emptyToNull(List<Long> ids) {
        return CollUtil.isEmpty(ids) ? null : ids;
    }

    private List<Long> limitKeywordIds(Supplier<List<Long>> query) {
        PageHelper.startPage(1, KEYWORD_ID_LIMIT, false);
        try {
            return emptyToNull(query.get());
        } finally {
            PageHelper.clearPage();
        }
    }

    /**
     * LIKE 通配符转义，避免用户输入 %/_ 匹配全部。
     */
    private String toLikeKeyword(String keyword) {
        return keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private List<UserAttendListVo> emptyAttendPage(Integer page, Integer size) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<UserAttendListVo> empty = new Page<>(pageNum, pageSize);
        empty.setTotal(0);
        return empty;
    }

    private List<UserAttendListVo> toAttendListVos(List<XhyUserAttend> list) {
        if (list == null) {
            return Collections.emptyList();
        }
        List<UserAttendListVo> vos = new ArrayList<>(list.size());
        for (XhyUserAttend attend : list) {
            vos.add(toAttendListVo(attend));
        }
        if (list instanceof Page) {
            Page<?> src = (Page<?>) list;
            Page<UserAttendListVo> page = new Page<>(src.getPageNum(), src.getPageSize());
            page.setTotal(src.getTotal());
            page.addAll(vos);
            return page;
        }
        return vos;
    }

    private UserAttendListVo toAttendListVo(XhyUserAttend attend) {
        UserAttendListVo vo = new UserAttendListVo();
        if (attend == null) {
            return vo;
        }
        vo.setId(attend.getId());
        vo.setCompanyId(attend.getCompanyId());
        vo.setTitle(attend.getTitle());
        vo.setParticipantNames(attend.getParticipantNames());
        vo.setCreateTime(attend.getCreateTime());
        vo.setSubjectTypeShow(attend.getSubjectTypeShow());
        return vo;
    }

    private Date[] buildYearRange(Integer year) {
        AssertUtils.error(year == null || year < 2000 || year > 2100, "年份不正确");
        Date yearDate = DateUtil.parse(year + "-01-01");
        return new Date[] {DateUtil.beginOfYear(yearDate), DateUtil.endOfYear(yearDate)};
    }

    /**
     * 回填参与者姓名。单位会员按主体聚合全部参与者，个人会员为当前记录对应用户。
     */
    private void fillParticipantNames(Integer shId, Long companyId, List<XhyUserAttend> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        if (companyId != null && companyId > 0) {
            fillCompanyParticipantNames(shId, list);
            return;
        }
        List<Long> userIds = list.stream().map(XhyUserAttend::getUserId).filter(uid -> uid != null && uid > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        for (XhyUserAttend attend : list) {
            UserBo user = userMap.get(attend.getUserId());
            if (user != null && StrUtil.isNotBlank(user.getUsername())) {
                attend.setParticipantNames(user.getUsername());
            }
        }
    }

    private void fillCompanyParticipantNames(Integer shId, List<XhyUserAttend> list) {
        List<Long> companyIds = list.stream().map(XhyUserAttend::getCompanyId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<Long> subjectIds = list.stream().map(XhyUserAttend::getSubjectId).filter(sid -> sid != null && sid > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(companyIds) || CollUtil.isEmpty(subjectIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyUserAttend.class);
        example.and().andEqualTo("shId", shId).andIn("companyId", companyIds).andEqualTo("deleted", false).andIn("subjectId", subjectIds);
        example.setOrderByClause("create_time asc, id asc");
        List<XhyUserAttend> attends = userAttendMapper.selectByExample(example);
        if (CollUtil.isEmpty(attends)) {
            return;
        }
        Set<String> pageKeys = list.stream().map(this::buildCompanySubjectKey).collect(Collectors.toSet());
        Map<String, List<Long>> keyToUserIds = new LinkedHashMap<>();
        for (XhyUserAttend attend : attends) {
            String key = buildCompanySubjectKey(attend);
            if (!pageKeys.contains(key) || attend.getUserId() == null || attend.getUserId() <= 0) {
                continue;
            }
            List<Long> userIds = keyToUserIds.computeIfAbsent(key, k -> new ArrayList<>());
            if (!userIds.contains(attend.getUserId())) {
                userIds.add(attend.getUserId());
            }
        }
        List<Long> allUserIds = keyToUserIds.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(allUserIds)) {
            return;
        }
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(allUserIds);
        for (XhyUserAttend attend : list) {
            List<Long> userIds = keyToUserIds.get(buildCompanySubjectKey(attend));
            if (CollUtil.isEmpty(userIds)) {
                continue;
            }
            String names = userIds.stream().map(userMap::get).filter(Objects::nonNull).map(UserBo::getUsername).filter(StrUtil::isNotBlank).collect(Collectors.joining(", "));
            attend.setParticipantNames(names);
        }
    }

    private void fillExportParticipantNames(Integer shId, List<MemberBo> members, List<XhyUserAttend> list) {
        Set<Long> companyIds = members.stream().filter(m -> Objects.equals(m.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).map(MemberBo::getCompanyId).filter(id -> id != null && id > 0).collect(Collectors.toSet());
        List<XhyUserAttend> companyRows = new ArrayList<>();
        List<XhyUserAttend> personalRows = new ArrayList<>();
        for (XhyUserAttend attend : list) {
            if (attend.getCompanyId() != null && attend.getCompanyId() > 0 && companyIds.contains(attend.getCompanyId())) {
                companyRows.add(attend);
            } else {
                personalRows.add(attend);
            }
        }
        fillCompanyParticipantNames(shId, companyRows);
        fillParticipantNames(shId, null, personalRows);
    }

    private String buildCompanySubjectKey(XhyUserAttend attend) {
        return attend.getCompanyId() + "_" + attend.getSubjectType() + "_" + attend.getSubjectId();
    }

    private void deleteCompanySubjectAttends(Integer shId, Long companyId, Integer subjectType, Long subjectId) {
        AssertUtils.error(subjectType == null || subjectId == null, "参数错误");
        ZPExample example = new ZPExample(XhyUserAttend.class);
        example.and().andEqualTo("shId", shId).andEqualTo("companyId", companyId).andEqualTo("subjectType", subjectType).andEqualTo("subjectId", subjectId).andEqualTo("deleted", false);
        XhyUserAttend update = new XhyUserAttend();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        userAttendMapper.updateByExampleSelective(update, example);
    }

    private List<XhyUserAttend> listAttendsByMembers(Integer shId, List<MemberBo> members, Date startTime, Date endTime) {
        if (CollUtil.isEmpty(members)) {
            return Collections.emptyList();
        }
        List<Long> companyIds = members.stream().filter(m -> Objects.equals(m.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).map(MemberBo::getCompanyId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<Long> userIds = members.stream().filter(m -> !Objects.equals(m.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).map(MemberBo::getUserId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<XhyUserAttend> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(companyIds)) {
            list.addAll(userAttendMapper.listByCompanyIds(shId, companyIds, null, startTime, endTime));
        }
        if (CollUtil.isNotEmpty(userIds)) {
            list.addAll(userAttendMapper.listByUserIds(shId, userIds, null, startTime, endTime));
        }
        if (CollUtil.isEmpty(list)) {
            return list;
        }
        return distinctAndSortAttends(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Integer shId, Long id, Long memberId) {
        XhyUserAttend attend = userAttendMapper.selectByPrimaryKey(id);
        AssertUtils.error(attend == null || Boolean.TRUE.equals(attend.getDeleted()), "记录不存在");
        AssertUtils.error(!Objects.equals(attend.getShId(), shId), "无权操作");
        if (memberId != null && memberId > 0) {
            MemberBo member = getMemberById(memberId);
            AssertUtils.error(member == null, "会员不存在");
            AssertUtils.error(!Objects.equals(member.getShId(), shId), "无权操作");
            if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()) && member.getCompanyId() != null && member.getCompanyId() > 0) {
                AssertUtils.error(!Objects.equals(attend.getCompanyId(), member.getCompanyId()), "无权操作");
                deleteCompanySubjectAttends(shId, member.getCompanyId(), attend.getSubjectType(), attend.getSubjectId());
                return;
            }
        }
        userAttendMapper.logicDeleteById(id);
    }

    @Override
    public String export(Integer shId, List<Long> memberIds, Date startTime, Date endTime) {
        validateAttendExportTime(startTime, endTime);
        List<MemberBo> members = new ArrayList<>();
        List<XhyUserAttend> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(memberIds)) {
            for (List<Long> batchIds : CollUtil.split(memberIds, EXPORT_MEMBER_BATCH_SIZE)) {
                List<MemberBo> batchMembers = memberReadSpi.getByIds(batchIds);
                members.addAll(batchMembers);
                list.addAll(listAttendsByMembers(shId, batchMembers, startTime, endTime));
            }
        }
        if (CollUtil.isEmpty(list)) {
            throw new ValidateException("没有数据");
        }
        list = distinctAndSortAttends(list);
        Map<String, List<XhyUserAttend>> codeMap = list.stream().collect(Collectors.groupingBy(XhyUserAttend::getSubjectTypeCode));
        setTitle(codeMap);
        fillExportParticipantNames(shId, members, list);
        List<Long> companyIds = members.stream().filter(e -> e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()).map(MemberBo::getCompanyId).filter(id -> id != null && id > 0).collect(Collectors.toList());
        List<Long> userIds = list.stream().map(XhyUserAttend::getUserId).collect(Collectors.toList());
        Map<Long, CompanyBo> companyMap = !companyIds.isEmpty() ? companyReadSpi.getByIds(companyIds) : new HashMap<>();
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        List<UserAttendBo> userAttendBos = list.stream().map(e -> {
            UserAttendBo item = new UserAttendBo();
            item.setTitle(e.getTitle());
            item.setParticipantNames(e.getParticipantNames());
            MemberBo member = resolveMemberForAttend(e, members);
            if (member != null && member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
                CompanyBo company = companyMap.get(member.getCompanyId());
                item.setMemberName(company != null ? company.getCompanyName() : null);
            } else {
                UserBo user = userMap.get(e.getUserId());
                item.setMemberName(user != null ? user.getUsername() : null);
            }
            item.setType(e.getSubjectTypeShow());
            item.setAttendTime(e.getCreateTime());
            return item;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(userAttendBos, "会员动态", null, UserAttendBo.class);
        return cosClientUtils.uploadFile(bytes, shId, buildAttendExportTitle(startTime, endTime), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void validateAttendExportTime(Date startTime, Date endTime) {
        AssertUtils.error(startTime == null || endTime == null, "请选择开始时间和结束时间");
        Date startDay = DateUtil.beginOfDay(startTime);
        Date endDay = DateUtil.beginOfDay(endTime);
        AssertUtils.error(endDay.before(startDay), "结束时间不能早于开始时间");
        Date limit = DateUtil.offset(startDay, DateField.YEAR, 1);
        AssertUtils.error(endDay.after(limit), "时间间隔不能超过一年");
    }

    private String buildAttendExportTitle(Date startTime, Date endTime) {
        String start = startTime == null ? null : DateUtil.formatDate(startTime);
        String end = endTime == null ? null : DateUtil.formatDate(endTime);
        if (StrUtil.isNotBlank(start) && StrUtil.isNotBlank(end)) {
            return "会员动态" + start + "至" + end;
        }
        if (StrUtil.isNotBlank(start)) {
            return "会员动态" + start + "起";
        }
        if (StrUtil.isNotBlank(end)) {
            return "会员动态截至" + end;
        }
        return "会员动态";
    }

    @Override
    public String exportBySearch(UserAttendExportSearchBo params, Long userId) {
        AssertUtils.error(params == null || params.getShId() == null, "参数错误");
        validateAttendExportTime(params.getAttendStartTime(), params.getAttendEndTime());
        List<Long> memberIds = listExportMemberIdsBySearch(params, userId);
        AssertUtils.error(CollUtil.isEmpty(memberIds), "没有数据");
        return export(params.getShId(), memberIds, params.getAttendStartTime(), params.getAttendEndTime());
    }

    /**
     * 按筛选条件分页拉取会员 id，每批 500，避免一次 size=10000000 打挂异步任务或被 PageHelper 截断漏数。
     */
    private List<Long> listExportMemberIdsBySearch(UserAttendExportSearchBo params, Long userId) {
        LinkedHashSet<Long> memberIds = new LinkedHashSet<>();
        int page = 1;
        while (true) {
            params.setPage(page);
            params.setSize(EXPORT_MEMBER_BATCH_SIZE);
            Map<String, Object> result = memberReadSpi.searchMembers(params, userId);
            List<MemberListItem> memberList = result == null ? null : (List<MemberListItem>) result.get("list");
            if (CollUtil.isEmpty(memberList)) {
                break;
            }
            int beforeSize = memberIds.size();
            for (MemberListItem item : memberList) {
                if (item != null && item.getMemberId() != null && item.getMemberId() > 0) {
                    memberIds.add(item.getMemberId());
                }
            }
            if (memberIds.size() == beforeSize || memberList.size() < EXPORT_MEMBER_BATCH_SIZE) {
                break;
            }
            Object countObj = result.get("count");
            if (countObj instanceof Number && memberIds.size() >= ((Number) countObj).intValue()) {
                break;
            }
            page++;
        }
        return new ArrayList<>(memberIds);
    }

    /**
     * 分批查询合并后按动态 id 去重，再按创建时间倒序，避免单位/个人跨批次出现重复行。
     */
    private List<XhyUserAttend> distinctAndSortAttends(List<XhyUserAttend> list) {
        if (CollUtil.isEmpty(list)) {
            return list == null ? Collections.emptyList() : list;
        }
        Map<Long, XhyUserAttend> distinctMap = new LinkedHashMap<>();
        for (XhyUserAttend attend : list) {
            distinctMap.putIfAbsent(attend.getId(), attend);
        }
        return distinctMap.values().stream().sorted(Comparator.comparing(XhyUserAttend::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder()))).collect(Collectors.toList());
    }

    private MemberBo resolveMemberForAttend(XhyUserAttend attend, List<MemberBo> members) {
        if (attend.getCompanyId() != null && attend.getCompanyId() > 0) {
            for (MemberBo member : members) {
                if (Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()) && Objects.equals(member.getCompanyId(), attend.getCompanyId())) {
                    return member;
                }
            }
        }
        for (MemberBo member : members) {
            if (!Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()) && Objects.equals(member.getUserId(), attend.getUserId())) {
                return member;
            }
        }
        return members.isEmpty() ? null : members.get(0);
    }

    /**
     * 按 id 查单个会员：经 SPI 主键直查（不过滤 deleted，与原装配层 getMemberById 语义一致）。
     */
    private MemberBo getMemberById(Long memberId) {
        return memberReadSpi.getById(memberId);
    }
}
