package com.shy.wx.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.exception.BizException;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RegionCache;
import com.shy.common.util.TokenUtils;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.dao.TkUserArchivesMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.ZpRoleResourceMapper;
import com.shy.db.dto.ImproveUserInfoDto;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.enums.TagSubjectTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ZpMyActivityList;
import com.shy.db.vo.ZpMyJobMemShipList;
import com.shy.db.vo.ZpPhoneList;
import com.shy.login.service.SmsCodeScene;
import com.shy.login.service.LoginGuardService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class WxMyInfoService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxMyInfoService.class);
    @Resource
    private XhyActivityMapper activityMapper;
    @Resource
    private CompanyService companyService;
    @Resource
    private TkUserArchivesMapper userArchivesMapper;
    @Resource
    private ZpRoleResourceMapper roleResourceMapper;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private LoginWriteService loginWriteService;
    @Autowired
    private MemberWriteService memberWriteService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private LoginGuardService loginGuardService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberEligibilityService memberEligibilityService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private JobService jobService;
    @Resource
    private UserPointService userPointService;
    @Autowired
    private ExpertService expertService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;
    @Autowired
    private BizCardService bizCardService;
    @Autowired
    private FormService formService;
    @Autowired
    private TagService tagService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private TokenUtils tokenUtils;

    // 根据companyId获取公司信息
    public XhyCompany getCompany(Long companyId) {
        return companyService.findById(companyId, true);
    }

    private void setCompanyAndMemberUsers(Integer shId, List<ZpPhoneList> list) {
        List<Long> memberIds = list.stream().map(ZpPhoneList::getMemberId).collect(Collectors.toList());
        List<Long> companyIds = list.stream().map(ZpPhoneList::getCompanyId).collect(Collectors.toList());
        if (!memberIds.isEmpty()) {
            Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);
            List<XhyUser> userList = memberUserService.getByMemberIds(memberIds, 3);
            memberUserService.setContactTagName(shId, userList);
            Map<Long, List<XhyUser>> map = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
            list.forEach(e -> {
                XhyCompany company = companyMap.getOrDefault(e.getCompanyId(), new XhyCompany());
                List<XhyUser> users = map.getOrDefault(e.getMemberId(), new ArrayList<>());
                e.setMemberUsers(users);
                e.setCompanyLogo(company.getLogoPic());
                e.setCompanyId(company.getId());
                if (e.getMemberType() == 2) {
                    e.setCompanyName(company.getCompanyName());
                }
            });
        }
    }

    //获得我的活动列表
    public List<ZpMyActivityList> getMyActivityList(Integer shId, Long userId, Integer page, Integer rows) {
        PageHelper.startPage(page, rows);
        return activityMapper.getMyActivityList(shId, userId);
    }

    public void updateUserMobilePrivate(Long id, Integer mobilePrivate, Integer shId) {
        userService.updateMobilePrivate(shId, id, mobilePrivate);
    }

    // 获取个人的档案列表
    public Map<String, Object> getUserArchivesList(Integer shId, Long userId, int page, int rows) {
        PageHelper.startPage(page, rows);
        ZPExample example = new ZPExample(TkUserArchives.class);
        example.or().andEqualTo("memberId", userId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("event_time desc");
        List<TkUserArchives> list = userArchivesMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        return map;
    }

    private List<ZpRoleResource> getRoleResource(Integer shId, Integer roleCode) {
        ZPExample example = new ZPExample(ZpRoleResource.class);
        example.or().andEqualTo("shId", shId).andEqualTo("roleCode", roleCode).andEqualTo("deleted", 0);
        return roleResourceMapper.selectByExample(example);
    }

    public List<TkOrganization> getOrgJobs(Integer shId, Integer branchId) {
        return organizationService.getList(shId, branchId, 1, false);
    }

    public List<ZpPhoneList> getPhoneList(Integer shId, Integer branchId, Integer page, Integer sort, Integer size, String username, Integer jobId, Integer orgId, Integer regionCode, Integer nativeCode, Integer industryTagId, Integer companyRegion, Boolean isOffer) {
        if (StringUtils.isNotBlank(username)) {
            username = "%" + username + "%";
        }
        String userNatives = RegionCache.getDistrictsByCodeLike(nativeCode);
        String memberRegions = RegionCache.getDistrictsByCodeLike(regionCode);
        if (memberRegions != null && memberRegions.isEmpty()) {
            return new ArrayList<>(0);
        }
        String nativeRegionCode = null;
        if (nativeCode != null && nativeCode == 0) {
            nativeRegionCode = chamberService.getNativeRegionCode(shId);
        }
        List<Long> companyIds = null;
        if (industryTagId != null) {
            companyIds = userIndustryService.getCompanyIdsByIndustryId(industryTagId);
            if (companyIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }
        List<ZpPhoneList> list;
        if (!isOffer) {
            //通过jobName过滤出不展示的职务的jobId
            List<Integer> notShownJobIds = jobService.filterNotDisplayMember(shId, branchId);
            branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
            PageHelper.startPage(page, size);
            list = memberService.getPhoneListByOrg(shId, branchId, username, jobId, notShownJobIds, orgId, memberRegions, userNatives, nativeRegionCode, sort, companyIds, companyRegion);
            setCompanyAndMemberUsers(shId, list);
            //通讯录对外展示：已设对外显示名称的会员等级，用其对外名称替换 jobName（再走原"单位"后缀逻辑）
            jobService.dealExternalJobName(list);
            dealJobName(list);
            dealIndustryTag(shId, list);
            //处理自定义会员标签
            dealCustomMemberTag(shId, list);
        } else {
            PageHelper.startPage(page, size);
            list = memberOfferService.getPhoneListByOrg(shId, branchId, username, jobId);
        }
        return list;
    }

    /**
     * 处理自定义会员标签
     * @param list
     */
    private void dealCustomMemberTag(Integer shId, List<ZpPhoneList> list) {
        //获取所有会员标签
        List<Long> memberIds = list.stream().map(ZpPhoneList::getMemberId).collect(Collectors.toList());
        List<XhyTagSubject> tagList = tagService.getBySubjectIds(shId, memberIds, TagSubjectTypeEnum.MEMBER.getKey());
        //根据配置过滤显示的标签
        XhyPhoneListConfig phoneListConfig = chamberConfigService.getPhotoListConfig(shId);
        if (phoneListConfig != null && StrUtil.isNotBlank(phoneListConfig.getMallListCustomMemberTag())) {
            try {
                List<Integer> showTagIds = Arrays.stream(phoneListConfig.getMallListCustomMemberTag().split(",")).map(Integer::valueOf).collect(Collectors.toList());
                tagList = tagList.stream().filter(tag -> showTagIds.contains(tag.getTagId())).collect(Collectors.toList());
            } catch (Exception e) {
                log.error("通讯录处理自定义会员标签错误！检查协会{}通讯录自定义会员标签配置是否存在问题！mall_list_custom_member_tag:{}", shId, phoneListConfig.getMallListCustomMemberTag());
            }
        }
        //根据会员id构造成map
        Map<Long, List<String>> tagMap = tagList.stream().collect(Collectors.groupingBy(XhyTagSubject::getSubjectId, Collectors.mapping(XhyTagSubject::getTagName, Collectors.toList())));
        //设置标签
        for (ZpPhoneList zpPhone : list) {
            zpPhone.setCustomMemberTags(tagMap.get(zpPhone.getMemberId()));
        }
    }

    private void dealIndustryTag(Integer shId, List<ZpPhoneList> list) {
        List<Long> companyIds = list.stream().map(ZpPhoneList::getCompanyId).collect(Collectors.toList());
        if (companyIds.isEmpty()) {
            return;
        }
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
        if (tagList.isEmpty()) {
            return;
        }
        Map<Integer, String> indMap = tagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
        Map<Long, List<ZpMemberIndustry>> miMap = userIndustryService.getByCompanyIds(companyIds);
        list.forEach(e -> {
            List<ZpMemberIndustry> industryList = miMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
            String industryTags = industryList.stream().map(i -> indMap.getOrDefault(i.getIndustryId(), "")).collect(Collectors.joining(","));
            e.setIndustryTag(industryTags);
        });
    }

    private void dealJobName(List<ZpPhoneList> list) {
        //处理职务异常---个人会员的后面不带单位,单位会员的后面带单位
        list.forEach(e -> {
            String jobName = JobNameFormatUtil.reviseJobName(e.getJobName(), e.getShowType());
            e.setJobName(jobName);
            e.setRegionPlace(RegionCache.getFullRegionName(e.getRegionCode()));
            e.setNativePlace(RegionCache.getFullRegionName(e.getNativeCode()));
        });
    }

    public void improveUserInfo(ImproveUserInfoDto dto) {
        if (dto.getMyUserId() == null) {
            throw new ValidateException("当前账户未登录");
        }
        XhyUser exist = userService.getById(dto.getMyUserId());
        if (exist == null) {
            throw new ValidateException("当前账户不存在");
        }
        XhyUser user = new XhyUser();
        user.setShId(exist.getShId());
        user.setId(dto.getMyUserId());
        user.setCompanyName(dto.getCompanyName());
        user.setMobile(exist.getMobile());
        user.setUsername(dto.getUsername());
        user.setCompanyJob(dto.getCompanyJob());
        userService.updateWithFields(exist.getShId(), user);
    }

    /**
     * 根据openId获取登录人、会员相关信息
     */
    public Map<String, Object> getUserInfo(Integer shId, Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        // 身份取自登录记录，允许悬空自愈（healIdentity=true）
        return userInfo(shId, login.getUserId(), login.getMemberId(), true);
    }

    private Map<String, Object> userInfo(Integer shId, Long userId, Long memberId, boolean healIdentity) {
        Map<String, Object> map = new HashMap<>(16);
        XhyUser user = userService.getById(userId);
        //用户数据被删除，需重新登录
        if (user == null || user.getDeleted()) {
            throw new NeedLoginException();
        }
        //设置管理员信息
        XhyAdmin minaContextAdmin = adminService.getByUserId(userId);
        user.setIsAdmin(minaContextAdmin != null ? minaContextAdmin.getIsAdmin() : 0);
        map.put("canMinaConsole", minaContextAdmin != null && (minaContextAdmin.getCanMinaConsole() == null || minaContextAdmin.getCanMinaConsole()));
        //切换的职务信息
        memberUserService.setMemberInfos(user);
        MemberUserService.disposeJobNameForWxUserInfo(user);
        if (healIdentity) {
            // 登录身份悬空时自愈，并把修复后的身份带回主流程（后续 member/roleCode/roleResources 都按它组装）
            memberId = healInvalidLoginIdentity(shId, userId, memberId, user);
        } else {
            // 请求参数带入的身份（MMS 入口）不做回写修复，保持原有 556 校验口径
            validLoginIdentity(memberId, user);
        }
        XhyMember member = memberService.getMemberById(memberId);
        XhyMemberOffer offer = user.getOffers().isEmpty() ? null : user.getOffers().get(0);
        //获取本年度积分
        if (member != null) {
            int year = DateUtil.thisYear();
            Float activeDegree = userPointService.sumPointByYear(shId, userId, year, 1);
            member.setActiveDegree(activeDegree);
            Float contributionPoint = userPointService.sumPointByYear(shId, memberId, year, 2);
            member.setContribution(contributionPoint);
        }
        //非会员判断是否是单位会员员工
        boolean isStaff = false;
        XhyMember companyMember = null;
        if (member == null && offer == null && user.getCompanyId() != null && user.getCompanyId() != 0L) {
            companyMember = memberService.getByCompanyId(user.getCompanyId());
            if (companyMember != null) {
                map.put("companyMemberId", companyMember.getId());
                String companyMemberJobName = JobNameFormatUtil.reviseJobName(companyMember.getJobName(), companyMember.getShowType());
                map.put("companyMemberJobName", companyMemberJobName);
                isStaff = true;
            }
        }
        //是否是专家
        ZpExpertInfo expertInfo = expertService.getByUserId(user.getId());
        map.put("isExpert", expertInfo != null);
        map.put("expertId", expertInfo != null ? expertInfo.getId() : null);
        map.put("offer", offer);
        //合并所有的任职职务
        String allOfferName = user.getOffers().stream().map(XhyMemberOffer::getJobName).collect(Collectors.joining(","));
        map.put("offerName", allOfferName);
        // 登陆人身份： 任职 + 会员 + 专家 = 》 会员职务,专家
        // 登陆人身份： 会员 + 专家 = 》 会员职务,专家
        // 登陆人身份： 非会员 + 专家 = 》 专家
        // 登陆人身份： 非会员 + 单位员工  = 》 单位职务
        // 登陆人身份： 非会员 + 单位员工 + 专家 = 》 单位职务,专家
        // 登陆人身份： 非会员 + 非单位员工 + 非专家 = 》 用户
        //登录人身份，如果是会员展示协会职务，非会员时需要标识出单位员工
        String identity = "";
        if (member != null) {
            String jobName = member.getJobName();
            //查询是否是代表人
            //不是代表人需要再身份后面追加联络人标识
            identity += JobNameFormatUtil.reviseJobName(jobName, member.getShowType()) + (Objects.equals(member.getUserId(), userId) ? "" : "联络人");
            if (member.getCompanyId() > 0) {
                XhyCompany company = companyService.findById(member.getCompanyId(), false);
                identity += "(" + company.getCompanyName() + ")";
            }
            //如果有专家身份，需要在会员身份后面追加专家身份
            identity += expertInfo != null ? "," + UserTypeEnum.EXPERT.getDesc() : "";
        } else if (StringUtils.isBlank(identity) && offer == null) {
            if (expertInfo != null) {
                // 有专家就是专家
                identity = UserTypeEnum.EXPERT.getDesc();
            } else if (isStaff) {
                //单位员工
                identity = UserTypeEnum.STAFF.getDesc();
            } else {
                identity = UserTypeEnum.GUEST_OTHER.getDesc();
            }
        }
        map.put("identity", identity);
        //可访问资源 优先用任职判断角色权限
        Integer roleCode = memberRoleService.getRoleCode(shId, memberId, userId);
        map.put("roleCode", roleCode);
        boolean memberNotExpired = memberNotExpired(member);
        //用户管理的单位信息
        XhyCompany adminCompany = resolveManagedCompany(shId, user.getId());
        XhyPrincipal principal = tokenUtils.getPrincipal();
        map.put("showMemberFeeEntry", memberEligibilityService.canShowMemberFeeEntry(shId, user, adminCompany != null || principal.getPrincipalType() == 5 || (member != null && Objects.equals(shId, member.getShId()) && Boolean.FALSE.equals(member.getDeleted()))));
        boolean companyAuthorized = companyMember != null && ((principal.getPrincipalType() == 5 && Objects.equals(principal.getId(), companyMember.getCompanyId())) || (adminCompany != null && Objects.equals(adminCompany.getId(), companyMember.getCompanyId())));
        map.put("canPayCompanyMemberFee", companyMember == null || memberEligibilityService.canPayCompanyMemberFee(shId, user, companyMember, companyAuthorized));
        if (adminCompany != null && (member == null || !member.getCompanyId().equals(adminCompany.getId()))) {
            map.put("adminCompany", adminCompany);
        }
        if (member != null) {
            //是否是入驻商会秘书处
            Integer branchId = member.getIsSettle() ? member.getBranchId() : null;
            map.put("settleBranchId", branchId);
            //缴费信息
            ZpMyJobMemShipList jobMembership = memberService.getJobMembership(member.getId(), shId);
            map.put("needPay", jobMembership != null && jobMembership.getPayedTo() != null && jobMembership.getPayedTo().before(new Date()));
            ZpRole role = memberService.getRoleByMemberId(member.getId(), shId);
            //判断会员是否过期
            //如果会员无需缴费，则没有过期的说法
            if (jobMembership == null || jobMembership.getRealFee() == null || jobMembership.getRealFee().compareTo(BigDecimal.ZERO) == 0) {
                memberNotExpired = true;
            }
            map.put("expired", !memberNotExpired);
            //如果会员过期，判断是否要置空会员证
            if (!memberNotExpired && !chamberConfigService.oweFeeDisplay(shId)) {
                member.setMcId(0L);
            }
            //会员、登录人信息
            map.put("member", member);
            map.put("JobMemShip", jobMembership);
            map.put("memberModel", role.getMemberModel());
            if (member.getCompanyId() > 0) {
                XhyCompany company = companyService.findById(member.getCompanyId(), true);
                map.put("logoPic", company.getLogoPic());
                map.put("company", company);
            }
        }
        List<ZpRoleResource> roleResource = getRoleResource(shId, roleCode);
        // 添加名片资源 默认会员有
        ZpRoleResource memberCard = new ZpRoleResource();
        memberCard.setResourceId(EmployeeResourceEnum.BUSINESS_CARD_ACCESS.getResourceId());
        // 过期会员名片资源 为 false
        memberCard.setAccess(offer != null || memberNotExpired);
        roleResource.add(memberCard);
        map.put("roleResources", roleResource);
        ZpRoleResource resource = roleResource.stream().filter(e -> e.getResourceId().equals(1)).findFirst().orElse(new ZpRoleResource());
        map.put("readRange", resource.getReadRange());
        map.put("memberUser", user);
        // 如果是单位员工 =》 这个 roleResources 需要重新设值
        if (isStaff) {
            setCompanyEmployeeRoleResources(shId, map, user.getCompanyId(), user.getAuthStatus());
        }
        return map;
    }

    /**
     * 校验登录身份是否有变更
     * @param memberId
     * @param user
     */
    private void validLoginIdentity(Long memberId, XhyUser user) {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        int principalType = principal.getPrincipalType();
        //单位账号登录跳过校验
        if (principalType == 5) {
            return;
        }
        List<Long> allMemberIds = user.getMemberInfos().stream().map(XhyMember::getId).collect(Collectors.toList());
        //正常情况下任职与会员是联动的，但是如果用户既有会员等级，也有非会员任职，这个时候会员与任职的身份是分开登录的
        //当前用户登录了会员身份
        if (memberId > 0) {
            //判断会员身份是否合法
            if (!allMemberIds.contains(memberId)) {
                throw new NeedLoginException();
            }
        }
    }

    /**
     * 登录身份悬空自愈：zp_login.member_id 已不在该用户当前关联会员列表里时
     * （会员被删除/解绑/换绑等身份变更后未同步登录记录），不再抛 ReLoginException(556)，
     * 而是对齐为 setMemberInfos 算出的当前有效会员（无有效会员则 0），回写 zp_login、同步 token 身份快照，
     * 并返回本次组装用户信息实际使用的身份 id。
     * 之所以改成自愈：556 在小程序端只弹窗不重登，而 wxLogin 重登也不会重置 member_id，
     * 用户会永久卡在欢迎页且无法自行恢复。
     *
     * @return 本次使用的会员id（0 表示无会籍）
     */
    private Long healInvalidLoginIdentity(Integer shId, Long userId, Long memberId, XhyUser user) {
        //单位账号登录跳过校验（与 validLoginIdentity 口径一致）
        if (tokenUtils.getPrincipal().getPrincipalType() == 5) {
            return memberId;
        }
        // member_id 为空或 0 本身即「无会籍」口径，无需校验与修复
        if (memberId == null || memberId <= 0) {
            return memberId == null ? 0L : memberId;
        }
        List<XhyMember> memberInfos = user.getMemberInfos();
        boolean identityExists = memberInfos != null && memberInfos.stream().anyMatch(m -> memberId.equals(m.getId()));
        if (identityExists) {
            return memberId;
        }
        // 悬空身份：对齐到用户当前有效会员（setMemberInfos 已按「未过期会员，无则 0」口径算好）
        Long newMemberId = user.getMemberId();
        loginWriteService.updateMemberIdByUserId(userId, memberId, user.getMemberId());
        log.warn("登录身份已失效，已自愈为当前有效身份：shId={}, userId={}, 旧memberId={}, 新memberId={}", shId, userId, memberId, newMemberId);
        // token 里的身份快照是登录时从 zp_login 复制的，表修好后需一起对齐，否则同一 token 有效期内
        // 其它按 principal.memberId 取数的接口仍会按失效身份处理；
        // 该同步属尽力而为：失败只记日志，不能反过来阻断用户信息返回（否则又回到卡死状态）
        try {
            memberWriteService.updatePrincipal(shId, userId, newMemberId);
        } catch (Exception e) {
            log.warn("登录身份自愈后同步 token 身份失败：shId={}, userId={}, 新memberId={}", shId, userId, newMemberId, e);
        }
        return newMemberId;
    }

    // 判断会员是否过期
    private boolean memberNotExpired(XhyMember member) {
        return member != null && (member.getExpireTime() == null || member.getExpireTime().after(new Date()));
    }

    /**
     * 解析用户管理的单位：一个用户可能是多个单位的管理员，优先取 token 里绑定的单位，
     * 保证「单位名称」跟随当前登录单位而不是固定第一条。
     * token 里的单位：单位账号登录（principalType=5）时主体 id 即登录单位；
     * 其他登录取会籍绑定的单位（MmsUserController#bindingMember 写入）。
     * 该单位不在其管理列表中（token 残留/无单位）时，退回原有口径取第一条。
     *
     * @param shId   商会id
     * @param userId 登录人
     */
    private XhyCompany resolveManagedCompany(Integer shId, Long userId) {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        if (principal != null) {
            Long tokenCompanyId = principal.getPrincipalType() == 5 ? principal.getId() : principal.getCompanyId();
            if (tokenCompanyId != null && tokenCompanyId > 0) {
                XhyCompany tokenCompany = companyService.findByAdminId(shId, userId).stream().filter(company -> tokenCompanyId.equals(company.getId())).findFirst().orElse(null);
                if (tokenCompany != null) {
                    return tokenCompany;
                }
            }
        }
        return companyService.getAdminExist(shId, userId);
    }

    /**
     * 设置单位员工的角色资源数组
     *
     * @param shId       商会id
     * @param map        userInfo的结果集
     * @param companyId  单位id
     * @param authStatus 认证状态 0 待认证 1 已认证
     */
    private void setCompanyEmployeeRoleResources(Integer shId, Map<String, Object> map, Long companyId, Boolean authStatus) {
        if (shId == null || map == null || companyId == null || companyId == 0L || authStatus == null) {
            return;
        }
        XhyMember companyMember = memberService.getByCompanyId(companyId);
        // 过期单位会员直接返回
        if (!memberNotExpired(companyMember)) {
            return;
        }
        ZpRole companyRole = memberService.getRoleByMemberId(companyMember.getId(), shId);
        if (companyRole == null) {
            return;
        }
        Integer companyRoleCode = companyRole.getRoleCode();
        // 根据该会员单位的资源 有四个 通讯录 供应 需求 会员权益
        List<ZpRoleResource> roleResource = getRoleResource(shId, companyRoleCode);
        if (roleResource == null) {
            return;
        }
        // 然后根据认证状态查询 继承的会员单位员工权限
        XhyCompanyEmployeePermission permissionConfig = companyEmployeePermissionService.getPermissionConfig(shId, authStatus);
        if (permissionConfig == null) {
            return;
        }
        // 如果没有通讯录 移除通讯录资源
        if (!permissionConfig.getMemberPermission() && !permissionConfig.getAddressBookAccess()) {
            roleResource.removeIf(e -> e.getResourceId() == 1);
        }
        // 如果没有供应 移除供应资源
        if (!permissionConfig.getMemberPermission() && !permissionConfig.getSupplyAccess()) {
            roleResource.removeIf(e -> e.getResourceId() == 2);
        }
        // 如果没有需求 移除需求资源
        if (!permissionConfig.getMemberPermission() && !permissionConfig.getDemandAccess()) {
            roleResource.removeIf(e -> e.getResourceId() == 3);
        }
        // 增加名片资源
        ZpRoleResource memberCardResource = new ZpRoleResource();
        boolean businessCardAccess = permissionConfig.getBusinessCardAccess() || permissionConfig.getMemberPermission();
        memberCardResource.setResourceId(EmployeeResourceEnum.BUSINESS_CARD_ACCESS.getResourceId());
        // 继承了名片 且 单位会员未过期
        memberCardResource.setAccess(businessCardAccess && memberNotExpired(companyMember));
        roleResource.add(memberCardResource);
        // 会员权益 暂不继承
        roleResource.removeIf(e -> e.getResourceId() == 4);
        map.put("roleResources", roleResource);
        map.put("memberPermission", permissionConfig.getMemberPermission());
        // 设置继承的通讯录 可查看的手机号角色
        ZpRoleResource resource = roleResource.stream().filter(e -> e.getResourceId().equals(1)).findFirst().orElse(new ZpRoleResource());
        map.put("readRange", resource.getReadRange());
    }

    public Map<String, Object> getUserInfo(Integer shId, Long userId, Long memberId, Long offerId) {
        // memberId 由调用方（MMS）从请求参数带入，不是登录记录里的身份，不做自愈回写以免污染 zp_login
        Map<String, Object> map = userInfo(shId, userId, memberId, false);
        XhyMember member = (XhyMember) map.get("member");
        List<String> typeNames = Collections.emptyList();
        // MMS 资料展示只取当前会员单位的类型，不混入登录人的工作单位或可切换身份。
        if (member != null && member.getCompanyId() != null && member.getCompanyId() > 0) {
            typeNames = practitionerQueryService.getCompanyPractitionerType(member.getShId(), Collections.singletonList(member.getCompanyId())).getOrDefault(member.getCompanyId(), Collections.emptyList()).stream().map(PractitionerInfo::getTypeName).filter(StringUtils::isNotBlank).map(JobNameFormatUtil::revisePractitionerTypeName).distinct().collect(Collectors.toList());
        }
        map.put("companyPractitionerTypeNames", typeNames);
        return map;
    }

    /**
     * @param shId     shId
     * @param openId   登录人
     * @param targetId 被查看会员的userId
     * @return 被查看会员的手机号
     */
    public String getMobileWithAuth(Integer shId, String openId, Long targetId) {
        XhyUser user = MemberUserService.getByIdWithMemberInfo(targetId);
        if (user == null) {
            throw new ValidateException("参数不合法！");
        }
        //手机号公开，直接返回
        if (user.getMobilePrivate() == 1) {
            return user.getMobile();
        }
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getUserId() == 0) {
            throw new ValidateException("无查看权限！");
        }
        //如果有申请过交换名片并且双方同意，可查看手机号
        XhyBizCardHolder bizCardHolder = bizCardService.getCardHolderByUserIdAndTargetId(login.getUserId(), targetId);
        if (bizCardHolder != null) {
            return user.getMobile();
        }
        if (user.getMobilePrivate() == 3) {
            throw new ValidateException("无法查看手机号！");
        }
        // 获取当前登录人的 roleCode
        Integer selfRoleCode = memberRoleService.getRoleCode(user.getShId(), login.getMemberId(), login.getUserId());
        if (Objects.equals(selfRoleCode, RoleLevelEnum.GUEST.getRoleCode())) {
            // 有绑定的单位 根据资源获取角色
            selfRoleCode = companyEmployeePermissionService.getRoleCodeByResourceId(login.getUserId(), EmployeeResourceEnum.ADDRESS_BOOK_ACCESS.getResourceId());
        }
        if (selfRoleCode >= RoleLevelEnum.GUEST.getRoleCode()) {
            throw new ValidateException("无查看权限！");
        }
        // 被查看的人的角色
        Integer role = memberRoleService.getRoleCode(user.getShId(), null, targetId);
        //获取登录人的权限
        List<ZpRoleResource> roleResource = getRoleResource(shId, selfRoleCode);
        AtomicReference<String> mobile = new AtomicReference<>();
        //登录人是否有权限查看目标会员的手机号
        roleResource.stream().filter(e -> e.getResourceId().equals(1)).findAny().ifPresent(e -> {
            if (e.getReadRange().contains(role.toString())) {
                mobile.set(user.getMobile());
            } else {
                throw new ValidateException("无权限查看！");
            }
        });
        return mobile.get();
    }

    public String getCardShareKey(Integer shId, String openId) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getUserId() == 0) {
            throw new ValidateException("登录状态不合法！");
        }
        String key = RandomUtil.randomString(32);
        redisUtil.set(Constants.CARD_SHARE_KEY + key, login.getUserId(), 60 * 60 * 24 * 7);
        return key;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateBasicInfo(Integer shId, UserFormDto userFormDto) {
        AssertUtils.error(userFormDto.getUserId() == null, "userId不能为空！");
        AssertUtils.error(CollUtil.isEmpty(userFormDto.getFormAnswers()), "表单信息不能为空！");
        XhyUser user = userService.getById(userFormDto.getUserId());
        if (userFormDto.getMobile() != null && !Objects.equals(userFormDto.getMobile(), user.getMobile())) {
            XhyUser mobileOwner = userService.getExistMobile(shId, userFormDto.getMobile(), userFormDto.getUserId());
            if (mobileOwner != null) {
                throw new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}，请联系秘书处！", mobileOwner.getUsername(), mobileOwner.getCompanyName());
            }
        }
        BeanUtils.copyProperties(userFormDto, user);
        user.setId(userFormDto.getUserId());
        user.setShId(shId);
        user.setUpdateTime(new Date());
        userService.updateById(user);
        userService.bindingCompany(user.getShId(), user.getId(), user.getCompanyName(), false);
        Map<Long, List<FormAnswerItem>> ansMap = userFormDto.getFormAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getUserBasicInfoForm(), true);
        Map<String, List<FormAnswerItem>> ans = fields.stream().collect(Collectors.toMap(XhyFormField::getAnswerMapKey, e -> ansMap.get(e.getId())));
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setRecordId(userFormDto.getUserId());
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setAnswer(ans);
        formService.saveUserFieldAnswer(formAnswer);
    }

    /**
     * 新手机号对应账号存在会员等身份，无法自助更换
     */
    private static final int ERRNO_MOBILE_HAS_IDENTITY = 1400103;

    /**
     * 小程序当前登录用户更换手机号。
     * <ul>
     *   <li>新号不存在：验码后直接更换</li>
     *   <li>新号存在且为纯用户：验码后先软删占号账号，再更换</li>
     *   <li>新号存在且有会员/任职/员工/专家等身份：拒绝，提示联系秘书处</li>
     * </ul>
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateMobile(Integer shId, Long currentUserId, String mobile, String verificationCode) {
        AssertUtils.error(StringUtils.isBlank(verificationCode), "请输入验证码！");
        mobile = checkChangeMobile(shId, currentUserId, mobile);
        loginGuardService.verifySms(SmsCodeScene.MEMBER_CHANGE_MOBILE, mobile, verificationCode);
        // 验码通过后再处理占号账号，避免发码到提交期间状态变化
        XhyUser mobileOwner = userService.getExistMobile(shId, mobile, currentUserId);
        if (mobileOwner != null) {
            String blockingIdentity = resolveBlockingIdentity(mobileOwner);
            if (blockingIdentity != null) {
                throw new BizException(ERRNO_MOBILE_HAS_IDENTITY, StrUtil.format("该手机号账号存在{}身份，不能更换，请联系秘书处。", blockingIdentity));
            }
            // 纯用户占号：软删腾号后再绑定到当前用户
            softDeleteOccupiedUser(mobileOwner.getId());
        }
        XhyUser updateUser = new XhyUser();
        updateUser.setId(currentUserId);
        updateUser.setMobile(mobile);
        userService.updateById(updateUser);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        AssertUtils.error(formConfig == null || formConfig.getUserPool() == null, "未找到用户表单配置！");
        Map<String, List<FormAnswerItem>> answers = new HashMap<>(1);
        answers.put(StaticFieldPool.MOBILE.getId().toString(), Collections.singletonList(new FormAnswerItem(mobile)));
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setRecordId(currentUserId);
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setAnswer(answers);
        formService.saveUserFieldAnswer(formAnswer);
        loginGuardService.clearSms(SmsCodeScene.MEMBER_CHANGE_MOBILE, mobile);
    }

    /**
     * 校验当前登录用户发验证码前的基础条件。
     * 手机号处理与登录发验证码一致：去掉前缀「+」，不做格式强校验。
     * 不在此阶段披露新号是否已被占用及身份，避免用手机号探测他人身份；占号与身份校验放在验码通过后。
     *
     * @return 归一化后的手机号
     */
    public String checkChangeMobile(Integer shId, Long currentUserId, String mobile) {
        AssertUtils.error(currentUserId == null, "用户未登录！");
        AssertUtils.error(StringUtils.isBlank(mobile), "请输入手机号！");
        if (mobile.startsWith("+")) {
            mobile = mobile.substring(1);
        }
        XhyUser user = userService.getById(currentUserId);
        AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()), "用户不存在或已注销！");
        AssertUtils.error(!Objects.equals(user.getShId(), shId), "商会信息不匹配！");
        AssertUtils.error(Objects.equals(user.getMobile(), mobile), "新手机号与当前手机号一致！");
        return mobile;
    }

    /**
     * 解析占号账号的阻塞身份；纯用户（可自助注销）返回 null。
     */
    private String resolveBlockingIdentity(XhyUser owner) {
        if (owner == null) {
            return null;
        }
        memberUserService.setMemberInfos(owner);
        if (CollUtil.isNotEmpty(owner.getMemberInfos())) {
            XhyMember member = owner.getMemberInfos().get(0);
            Integer showType = member.getShowType() == null ? member.getMemberType() : member.getShowType();
            String jobName = JobNameFormatUtil.reviseJobName(member.getJobName(), showType);
            if (StringUtils.isNotBlank(jobName)) {
                return jobName;
            }
            return "会员";
        }
        if (CollUtil.isNotEmpty(owner.getOffers())) {
            String offerName = owner.getOffers().get(0).getJobName();
            return StringUtils.isNotBlank(offerName) ? offerName : "任职";
        }
        if (expertService.getByUserId(owner.getId()) != null) {
            return UserTypeEnum.EXPERT.getDesc();
        }
        if (owner.getCompanyId() != null && owner.getCompanyId() != 0L) {
            XhyMember companyMember = memberService.getByCompanyId(owner.getCompanyId());
            if (companyMember != null) {
                return UserTypeEnum.STAFF.getDesc();
            }
        }
        return null;
    }

    /**
     * 软删占号的纯用户账号并清其登录态（不影响当前更换手机号的登录用户）。
     */
    private void softDeleteOccupiedUser(Long userId) {
        userService.logicDeleteById(userId);
        loginService.logout(userId);
    }

    private static final String CANCEL_ACCOUNT_FORBIDDEN_MSG = "当前账号存在会员或其他身份，无法注销，请联系秘书处。";

    /**
     * 纯用户自助注销：软删用户并清除登录态。有会员/任职/单位员工/专家等身份时拒绝。
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelAccount(Integer shId, Long userId) {
        AssertUtils.error(userId == null, "用户未登录！");
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()), "用户不存在或已注销！");
        AssertUtils.error(!Objects.equals(user.getShId(), shId), "商会信息不匹配！");
        memberUserService.setMemberInfos(user);
        if (CollUtil.isNotEmpty(user.getMemberInfos())) {
            throw new ValidateException(CANCEL_ACCOUNT_FORBIDDEN_MSG);
        }
        if (CollUtil.isNotEmpty(user.getOffers())) {
            throw new ValidateException(CANCEL_ACCOUNT_FORBIDDEN_MSG);
        }
        if (user.getCompanyId() != null && user.getCompanyId() != 0L) {
            XhyMember companyMember = memberService.getByCompanyId(user.getCompanyId());
            if (companyMember != null) {
                throw new ValidateException(CANCEL_ACCOUNT_FORBIDDEN_MSG);
            }
        }
        if (expertService.getByUserId(userId) != null) {
            throw new ValidateException(CANCEL_ACCOUNT_FORBIDDEN_MSG);
        }
        userService.logicDeleteById(userId);
        loginService.logout(userId);
    }
}
