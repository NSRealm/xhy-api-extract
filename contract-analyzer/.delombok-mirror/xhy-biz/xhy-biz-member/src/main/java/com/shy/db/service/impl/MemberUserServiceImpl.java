package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ReflectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.CompanyRegisterDto;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.dto.export.CompanyExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.*;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.login.EmailCodeGuard;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.itfc.DisposeJobName;
import com.shy.common.util.*;
import com.shy.common.vo.UserVo;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.LoginByEmailDto;
import com.shy.db.dto.ReceiptNoticeMemberFilterDto;
import com.shy.db.dto.ReceiptUserListQueryDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.UserPoolFormSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.COMPANY_NAME;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class MemberUserServiceImpl implements MemberUserService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberUserServiceImpl.class);
    @Autowired
    private XhyMemberUserMapper memberUserMapper;
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    // 用户+会籍读查询已下沉到 MemberUserQueryService（只读服务）：环内调用方（LoginWriteService、MemberUserSpi）
    // 与写侧服务共用同一份装配实现，避免互注成环（xhy Bean 循环依赖治理 #4049 环1）
    @Autowired
    private MemberUserQueryService memberUserQueryService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private MemberBranchQueryService memberBranchQueryService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private UserPoolFormSupport userPoolFormSupport;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private UserWriteService userWriteService;
    // 删除用户前校验管理员身份：xhy_admin 与 xhy_user 解耦，管理端登录只认 xhy_admin
    @Autowired
    private AdminService adminService;
    @Autowired
    private CompanyWriteService companyWriteService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private EmailCodeGuard emailCodeGuard;
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    // 组织岗位查询走 OrganizationJobQueryService（只依赖 mapper，与 OrganizationService 共用一份实现）：
    // 原注入 OrganizationService 与该类互注成环（xhy Bean 循环依赖治理 #4049 环1）
    @Autowired
    private OrganizationJobQueryService organizationJobQueryService;
    @Autowired
    private MemberCommitteeService memberCommitteeService;
    @Autowired
    private LoginQueryService loginQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ExpertQueryService expertQueryService;
    @Autowired
    private LoginWriteService loginWriteService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Resource
    private ListColumnConfigService listColumnConfigService;

    @Override
    public XhyUser getByIdWithMemberInfo(Long userId) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        return memberUserQueryService.getByIdWithMemberInfo(userId);
    }

    @Override
    public Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        return memberUserQueryService.getByIdsWithMemberInfo(userIds);
    }

    @Override
    public Map<Long, XhyUser> getByIds(List<Long> userIds) {
        return userQueryService.getByIds(userIds);
    }

    @Override
    public Map<Long, XhyUser> getByIds(List<Long> userIds, Integer shId) {
        return userQueryService.getByIds(userIds, shId);
    }

    @Override
    public List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles, Boolean withMemberInfo) {
        if (Boolean.TRUE.equals(withMemberInfo)) {
            return getListByMobilesWithMemberInfo(shId, mobiles);
        }
        return userQueryService.getListByMobiles(shId, mobiles);
    }

    @Override
    public XhyUser getOneByMobile(Integer shId, String mobile) {
        XhyUser user = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
        if (user != null) {
            setMemberInfos(user);
        }
        return user;
    }

    @Override
    public List<XhyUser> getListByMobilesWithMemberInfo(Integer shId, List<String> mobiles) {
        List<XhyUser> users = userQueryService.getListByMobiles(shId, mobiles);
        if (!users.isEmpty()) {
            setMemberInfos(users);
        }
        return users;
    }

    @Override
    public XhyUser getOneByEmail(Integer shId, String email) {
        List<XhyUser> userList = userQueryService.findByEmail(shId, email);
        if (userList.isEmpty()) {
            return null;
        }
        if (userList.size() > 1) {
            throw new ValidateException("当前邮箱绑定了多个用户！");
        }
        XhyUser user = userList.get(0);
        setMemberInfos(user);
        return user;
    }

    @Override
    public List<XhyUser> getListByKeyword(Integer shId, String keyword) {
        List<XhyUser> userList = userQueryService.listUsersByKeyword(shId, keyword);
        if (userList == null || userList.isEmpty()) {
            return userList;
        }
        setMemberInfos(userList);
        return userList;
    }

    @Override
    public List<XhyUser> searchUserWithJobName(Integer shId, Integer type, String searchText, Integer limit) {
        List<XhyUser> users = userQueryService.searchUser(shId, type, searchText, limit);
        if (!users.isEmpty()) {
            setMemberInfos(users);
        }
        return users;
    }

    @Override
    public Map<String, XhyUser> getExistMobileMapWithMember(Integer shId, Integer branchId, List<String> mobiles) {
        if (CollUtil.isEmpty(mobiles)) {
            return Collections.emptyMap();
        }
        List<XhyUser> users = userMapper.getExistMobileMapWithMember(shId, branchId, mobiles);
        Map<String, XhyUser> result = users.stream().collect(Collectors.toMap(XhyUser::getMobile, e -> e, (a, b) -> a));
        setMemberInfos(new ArrayList<>(result.values()));
        return result;
    }

    @Override
    public List<ReceiptSendUserVO> getSendUserInfos(Integer shId, List<Long> userIds) {
        return userMapper.getSendUserInfos(shId, userIds);
    }

    @Override
    public List<UserManageVo> getCompanyListForSelect(Integer shId, String keyword) {
        String kw = StringUtils.isBlank(keyword) ? null : "%" + keyword + "%";
        return userMapper.getCompanyListForUserManage(shId, kw, null, null);
    }

    @Override
    public List<Map<String, Object>> statUserDataList(Integer shId, Date startDate, Date endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        String start = DateUtils.formatDate(startDate, "yyyy-MM-dd");
        String end = DateUtils.formatDate(endDate, "yyyy-MM-dd");
        List<Map<String, Object>> statUserList = userMapper.statUserDataList(shId, start, end);
        Map<String, Object> userMap = new HashMap<>();
        if (CommonUtil.collectionIsNotNull(statUserList)) {
            for (Map<String, Object> map : statUserList) {
                userMap.put(map.get("statDate").toString(), map.get("num"));
            }
        }
        List<Map<String, Object>> statCompanyList = companyQueryService.statCompanyDataList(shId, start, end);
        Map<String, Object> companyMap = new HashMap<>();
        if (CommonUtil.collectionIsNotNull(statCompanyList)) {
            for (Map<String, Object> map : statCompanyList) {
                companyMap.put(map.get("statDate").toString(), map.get("num"));
            }
        }
        for (int i = 0; i < 30; i++) {
            String statDate = DateUtils.formatDate(DateUtils.addDay(startDate, i));
            Map<String, Object> map = new HashMap<>();
            map.put("统计日期", statDate);
            map.put("个人", userMap.getOrDefault(statDate, 0));
            map.put("单位", companyMap.getOrDefault(statDate, 0));
            result.add(map);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void companyRegister(CompanyRegisterDto dto) {
        Object cached = redisUtil.get(Constants.VERIFY_CODE + dto.getMobile());
        if (cached == null || !cached.toString().equals(dto.getVerifyCode())) {
            throw new ValidateException("无效验证码！");
        }
        XhyCompany exist = companyQueryService.getExistByCompanyName(dto.getShId(), dto.getCompanyName());
        if (exist != null) {
            throw new ValidateException("单位已存在，请勿重复注册！");
        }
        UserFormDto userFormDto = new UserFormDto();
        BeanUtils.copyProperties(dto, userFormDto);
        userWriteService.updatePersonInfo(userFormDto, OpEnum.PERSON.getCode(), true, true);
        CompanyFormDto companyFormDto = new CompanyFormDto();
        companyFormDto.setAdminId(userFormDto.getUserId());
        companyFormDto.setPassword(dto.getPassword());
        BeanUtils.copyProperties(dto, companyFormDto);
        companyWriteService.upsertCompanyInfo(companyFormDto, OpEnum.PERSON.getCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeCompanyAdmin(Integer shId, Long companyId, Long userId) {
        userMapper.updateById(userId, "company_id", companyId);
        companyWriteService.changeCompanyAdmin(shId, companyId, userId);
    }

    @Override
    public Map<Long, Object> bringFieldAnswersByMobileOnly(Integer shId, Long formId, String mobile) {
        XhyUser user = userQueryService.getExistMobile(shId, mobile, null);
        if (user == null) {
            return Maps.newHashMap();
        }
        return buildFieldAnswersByUser(shId, formId, user);
    }

    private Map<Long, Object> buildFieldAnswersByUser(Integer shId, Long formId, XhyUser user) {
        List<XhyFormField> fields = formService.getFields(shId, formId, true);
        Map<Long, Object> result = new HashMap<>();
        Long memberId = getMemberIdForPersonalBring(user.getId());
        mergeUserAndMemberPoolAnswers(shId, fields, user.getId(), memberId, result);
        return result;
    }

    @Override
    public Map<Long, Object> bringFieldAnswersByMobile(Integer shId, Long userId, Long formId, String mobile, String signUpMode) {
        // 旧小程序及非报名表单不传 signUpMode，保持原有手机号带出逻辑。
        if (StringUtils.isBlank(signUpMode)) {
            return bringFieldAnswersByMobileOnly(shId, formId, mobile);
        }
        XhyUser targetUser = userQueryService.getExistMobile(shId, mobile, null);
        if (targetUser == null || userId == null || userId <= 0) {
            return Maps.newHashMap();
        }
        if ("self".equals(signUpMode)) {
            if (!Objects.equals(targetUser.getId(), userId)) {
                return Maps.newHashMap();
            }
        } else if ("multi".equals(signUpMode)) {
            ZpLogin login = loginQueryService.getByUserId(userId);
            if (!isSameMemberUser(shId, targetUser.getId(), login)) {
                return Maps.newHashMap();
            }
        } else {
            return Maps.newHashMap();
        }
        return buildFieldAnswersByUser(shId, formId, targetUser);
    }

    private boolean isSameMemberUser(Integer shId, Long targetUserId, ZpLogin login) {
        if (login == null || !Objects.equals(login.getShId(), shId) || login.getMemberId() == null || login.getMemberId() <= 0) {
            return false;
        }
        XhyMember member = memberQueryService.getMemberById(login.getMemberId());
        if (member == null || !Objects.equals(member.getShId(), shId) || !Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())) {
            return false;
        }
        List<XhyUser> memberUsers = getByMemberIdWithCompanyEmployee(shId, login.getMemberId(), null);
        return CollUtil.isNotEmpty(memberUsers) && memberUsers.stream().anyMatch(user -> Objects.equals(user.getId(), targetUserId));
    }

    @Override
    public Map<Long, Object> bringFieldAnswers(Integer shId, Long userId, Long formId, String mobile, Long companyId, Long memberId) {
        List<XhyFormField> fields = formService.getFields(shId, formId, true);
        XhyUser user = userQueryService.getExistMobile(shId, mobile, null);
        if (user == null) {
            return Maps.newHashMap();
        }
        XhyUser loginUser = userQueryService.getById(userId);
        // 带出的是登录人自己：不校验单位归属，否则个人会员（无单位）永远带不出会员证号码等字段
        boolean selfUser = loginUser != null && Objects.equals(loginUser.getId(), user.getId());
        // 代他人带出（如单位管理员给本单位员工填）：仍要求双方属于同一单位且与传入单位一致，避免跨单位带出
        if (!selfUser && (loginUser == null || loginUser.getCompanyId() == null || user.getCompanyId() == null || (companyId != null && !Objects.equals(loginUser.getCompanyId(), companyId)) || !Objects.equals(loginUser.getCompanyId(), user.getCompanyId()))) {
            return Maps.newHashMap();
        }
        Map<Long, Object> result = new HashMap<>();
        Long userMemberId = getMemberIdForPersonalBring(user.getId());
        mergeUserAndMemberPoolAnswers(shId, fields, user.getId(), userMemberId, result);
        return result;
    }

    @Override
    public UserCardInfoVo getUserCardInfo(Integer shId, Long userId) {
        XhyUser user = userQueryService.getById(userId);
        UserCardInfoVo userCardInfoVo = new UserCardInfoVo();
        BeanUtils.copyProperties(user, userCardInfoVo);
        if (CommonUtil.isNotBlank(userCardInfoVo.getNativeCode())) {
            userCardInfoVo.setNativeCodeShow(RegionCache.getFullRegionName(userCardInfoVo.getNativeCode()));
        }
        List<XhyMember> memberInfoVos = getMemberInfoByUserId(userId, null);
        if (CommonUtil.collectionIsNotNull(memberInfoVos)) {
            userCardInfoVo.setMemberId(memberInfoVos.get(0).getId());
            userCardInfoVo.setJobName(memberInfoVos.get(0).getJobName());
        }
        Map<String, String> userPoolTexts = userPoolFormSupport.getUserPoolFieldAnswerByProperty(shId, userId);
        userCardInfoVo.setBankCardNo(userPoolTexts.get("bankCardNo"));
        userCardInfoVo.setBank(userPoolTexts.get("bank"));
        return userCardInfoVo;
    }

    /**
     * 校验用户是否为单位管理员：单位会员（代表人/联络人），或 xhy_company.admin_id（含非会员单位）
     * @return 单位对象
     */
    @Override
    public XhyCompany checkIsCompanyAdmin(Long userId) {
        XhyUser user = userQueryService.getById(userId);
        if (user == null) {
            return null;
        }
        // 1. 单位会员（代表人/联络人）
        List<XhyMember> memberList = getMemberInfoByUserId(userId, 2);
        if (CollUtil.isNotEmpty(memberList)) {
            List<Long> companyIds = memberList.stream().map(XhyMember::getCompanyId).filter(Objects::nonNull).collect(Collectors.toList());
            if (!companyIds.isEmpty()) {
                Long companyId = companyIds.contains(user.getCompanyId()) ? user.getCompanyId() : companyIds.get(0);
                return companyQueryService.findById(companyId);
            }
        }
        // 2. xhy_company.admin_id（含非会员单位管理员）
        if (user.getShId() != null) {
            return companyQueryService.getAdminExist(user.getShId(), userId);
        }
        return null;
    }

    @Override
    public XhyCompany checkIsCompanyAdmin(Long userId, Integer shId, Long companyId) {
        XhyUser user = userQueryService.getById(userId);
        if (user == null) {
            return null;
        }
        XhyCompany company = companyQueryService.findById(companyId);
        if (company == null || !Objects.equals(company.getShId(), shId)) {
            return null;
        }
        if (Objects.equals(company.getAdminId(), userId)) {
            return company;
        }
        boolean isMemberAdmin = getMemberInfoByUserId(userId, 2).stream().anyMatch(member -> Objects.equals(member.getShId(), shId) && Objects.equals(member.getCompanyId(), companyId));
        return isMemberAdmin ? company : null;
    }

    @Override
    public List<Long> getCompanyContactUser(Integer shId, Long companyId) {
        XhyCompany company = companyQueryService.findById(companyId);
        if (company == null) {
            throw new ValidateException("未找到单位信息！");
        }
        List<XhyUser> companyUser = userQueryService.getCompanyUser(shId, companyId, null);
        List<Long> receptionIds = companyUser.stream().filter(XhyUser::getReception).map(XhyUser::getId).collect(Collectors.toList());
        if (!receptionIds.isEmpty()) {
            return receptionIds;
        }
        List<XhyMember> memberList = memberQueryService.getByCompanyId(shId, companyId);
        if (memberList.isEmpty()) {
            throw new ValidateException("未找到单位的会员信息！");
        }
        List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<XhyUser> memberUsers = getByMemberIds(memberIds);
        List<Long> contactIds = memberUsers.stream().filter(e -> e.getUserType() == 3).map(XhyUser::getId).collect(Collectors.toList());
        if (contactIds.isEmpty()) {
            contactIds = memberUsers.stream().map(XhyUser::getId).collect(Collectors.toList());
        }
        return contactIds;
    }

    @Override
    public XhyUser getOneByIdCardWithMemberInfo(Integer shId, String idCard) {
        XhyUser user = userQueryService.getOneByIdCard(shId, idCard);
        if (user != null) {
            setMemberInfos(user);
        }
        return user;
    }

    @Override
    public void buildCompanyIdentity(List<UserManageVo> companyList, Integer shId) {
        List<Long> companyIds = companyList.stream().map(UserManageVo::getCompanyId).filter(e -> e > 0).collect(Collectors.toList());
        Map<Long, List<XhyMember>> memberMap = memberQueryService.getByCompanyIds(shId, companyIds);
        List<Integer> branchIdList = companyList.stream().map(UserManageVo::getBranchId).distinct().collect(Collectors.toList());
        Map<Integer, String> branchNameMap = chamberBranchService.getByIds(branchIdList);
        Map<Long, List<PractitionerInfo>> practitionerMap = practitionerQueryService.getCompanyPractitionerType(shId, companyIds);
        Map<Long, XhyUser> receptionInfoMap = userQueryService.getReceptionInfoByCompanyIds(shId, companyIds);
        companyList.forEach(e -> {
            if (e.getMemberId() != null && e.getMemberId() > 0) {
                List<XhyMember> memberList = memberMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
                List<UserIdentityDto> dtoList = memberList.stream().sorted(Comparator.comparingInt(XhyMember::getBranchId)).map(m -> {
                    UserIdentityDto identityDto = new UserIdentityDto();
                    identityDto.setSubjectId(m.getId());
                    identityDto.setIdentityType(1);
                    identityDto.setIdentity(JobNameFormatUtil.reviseJobName(m.getJobName(), 2));
                    identityDto.setBranchId(m.getBranchId());
                    identityDto.setBranchName(branchNameMap.get(m.getBranchId()));
                    return identityDto;
                }).collect(Collectors.toList());
                List<PractitionerInfo> practitionerInfos = practitionerMap.getOrDefault(e.getCompanyId(), new ArrayList<>());
                List<UserIdentityDto> practitionerIdentityList = practitionerInfos.stream().map(p -> {
                    UserIdentityDto identityDto = new UserIdentityDto();
                    identityDto.setSubjectId(p.getId());
                    identityDto.setIdentityType(5);
                    identityDto.setIdentity(JobNameFormatUtil.revisePractitionerTypeName(p.getTypeName()));
                    return identityDto;
                }).collect(Collectors.toList());
                dtoList.addAll(practitionerIdentityList);
                e.setIdentityList(dtoList);
            } else {
                e.setIdentityList(new ArrayList<>());
            }
            XhyUser receptionUser = receptionInfoMap.get(e.getCompanyId());
            if (receptionUser != null) {
                e.setReceptionUserId(receptionUser.getId());
                e.setReceptionUserName(receptionUser.getUsername());
            }
        });
    }

    @Override
    public void mergeUserAndMemberPoolAnswers(Integer shId, List<XhyFormField> fields, Long userId, Long memberId, Map<Long, Object> result) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), userId);
        if (formAnswer != null && formAnswer.getAnswer() != null) {
            Map<String, String> ansMap = formAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswer, (a, b) -> a));
            fields.stream().filter(e -> ansMap.containsKey(e.getAnswerMapKey())).forEach(e -> result.put(e.getId(), ansMap.get(e.getAnswerMapKey())));
        }
        if (memberId > 0) {
            XhyFormAnswer memberAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), memberId);
            if (memberAnswer != null && memberAnswer.getAnswer() != null) {
                Map<String, String> memberAnsMap = memberAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswer, (a, b) -> a));
                fields.stream().filter(e -> memberAnsMap.containsKey(e.getAnswerMapKey()) && !result.containsKey(e.getId())).forEach(e -> result.put(e.getId(), memberAnsMap.get(e.getAnswerMapKey())));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePersonInfo(Long userId, Integer shId, String mobile) {
        // 租户归属校验下推 SQL（shId 取自登录主体 @RequestShId）：防止用其它协会的 userId 跨协会删人
        XhyUser user = userQueryService.getByIdAndShId(userId, shId);
        if (user == null) {
            // 用户不存在与不属于当前协会返回同一文案，不暴露其它协会是否存在该用户
            throw new ValidateException("未找到用户信息！");
        }
        // 会籍关联不在用户主表，需单独装配后再判断
        memberUserQueryService.setMemberInfos(user);
        if (CollUtil.isNotEmpty(user.getMemberInfos())) {
            throw new ValidateException("当前用户已关联会员，不能删除！");
        }
        ZPExample expertExample = new ZPExample(ZpExpertInfo.class);
        expertExample.createCriteria().andEqualTo("userId", userId).andEqualTo("deleted", false);
        ZpExpertInfo expertInfo = expertInfoMapper.selectByExampleLimitOne(expertExample);
        AssertUtils.error(expertInfo != null, "当前用户有专家身份，无法删除！");
        // 管理员身份与 xhy_user 解耦（管理端登录只查 xhy_admin），删用户摘不掉管理权限：
        // 必须先显式取消管理员，否则被删账号仍能登录 Console 与管理小程序
        AssertUtils.error(Boolean.TRUE.equals(adminService.getIsAdminByUserId(userId)), "当前用户是管理员，请先取消管理员身份后再删除！");
        // 有效任职按 user_id 关联：删用户会让任职变成查不到人的孤儿数据，
        // 且用户重新授权手机号会拿到新的 userId，任职无法自动找回，故要求先解除任职；
        // 上面的 setMemberInfos 已按同一条件（offerStatus=1 + deleted=0）装配到 user.offers，直接复用不再查库
        AssertUtils.error(CollUtil.isNotEmpty(user.getOffers()), "当前用户存在任职信息，请先在任职列表中解除任职后再删除！");
        userWriteService.logicDeleteById(userId);
        // 清登录记录沿用小程序自助注销（WxMyInfoService#cancelAccount）的做法：物理删 zp_login，
        // 下次 wxLogin 会重新插入一条游客态记录
        loginWriteService.logout(userId);
        // 作废 Redis 会话必须放到事务提交后：Redis 抖动不能把已完成的删除回滚（AGENTS 事务与死锁 ①⑥）；
        // 自助注销只把 token 身份降级为游客、不作废凭证，删除用户必须踢掉，否则残留 token 在过期前仍能通过鉴权
        runAfterCommit(() -> {
            try {
                loginWriteService.revokeMinaToken(userId);
            } catch (Exception e) {
                // 删除已提交，作废失败只能靠 token 有效期兜底：必须留 error 日志，便于排查残留会话
                log.error("删除用户后作废小程序登录凭证失败，userId：{}", userId, e);
            }
        });
    }

    /**
     * 事务提交后执行；没有事务同步（未被事务包裹）时立即执行。
     * 用于"本地写已提交才允许发生"的进程外副作用（Redis/HTTP 等），避免外部调用参与本地事务。
     */
    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    @Override
    public XhyMemberUser getMemberUserByUserIdAndMemberId(Long memberId, Long userId) {
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.or().andEqualTo("memberId", memberId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        return memberUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyMemberUser> getContactUsers(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        return memberUserMapper.selectByExample(example);
    }

    @Override
    public void batchInsertMemberUser(List<XhyMemberUser> memberUsers) {
        if (memberUsers.isEmpty()) {
            return;
        }
        memberUserMapper.batchInsertSelectiveWithoutGeneratedKeys(memberUsers);
    }

    @Override
    public void setMemberInfos(XhyUser user) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        memberUserQueryService.setMemberInfos(user);
    }

    @Override
    public void setMemberInfos(List<XhyUser> users) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        memberUserQueryService.setMemberInfos(users);
    }

    @Override
    public List<Long> getMemberIdsByKeyword(Integer shId, String keyword, String field, Integer userType, boolean searchCompany, Integer memberType) {
        if (userType == null) {
            List<Long> delegateMemberIds = memberUserMapper.getDelegateMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType);
            List<Long> contactMemberIds = memberUserMapper.getContactMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType);
            List<Long> staffMemberIds = queryStaffMemberIdsByKeyword(shId, keyword, field, searchCompany);
            delegateMemberIds.addAll(contactMemberIds);
            delegateMemberIds.addAll(staffMemberIds);
            return delegateMemberIds.stream().distinct().collect(Collectors.toList());
        }
        if (userType == 1) {
            return memberUserMapper.getDelegateMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType);
        }
        if (userType == 4) {
            return queryStaffMemberIdsByKeyword(shId, keyword, field, searchCompany);
        }
        return memberUserMapper.getContactMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType);
    }

    /**
     * 员工身份关键词搜索：反向两步查询，替代原来"按 xhy_user.company_id 扫大表"的单条 SQL。
     *
     * <p>原 SQL 语义（必须完全等价）：
     * 1）会员未删除、未结算，且 company_id 对应公司存在；
     * 2）该会员没有任何 xhy_member_user 记录（不限 user_type）；
     * 3）该公司下存在"其他用户"（xu.id != zm.user_id、未删除、同 sh_id）命中关键词。
     *
     * <p>第一步按关键词查用户（单表，走 sh_id 前缀索引），第二步用命中的 company_id 反查候选单位
     * （走 xhy_member.idx_company_id），第三步在应用层还原"命中用户不能是会员本人"的条件。</p>
     *
     * @param shId          商会 id
     * @param keyword       已拼 % 的关键词
     * @param field         搜索字段（username/mobile，白名单校验在 controller）
     * @param searchCompany true 表示按单位名称搜索
     * @return 命中的会员主体 id 列表
     */
    private List<Long> queryStaffMemberIdsByKeyword(Integer shId, String keyword, String field, boolean searchCompany) {
        // 按单位名称搜索：仍走公司名称匹配
        if (searchCompany) {
            return memberUserMapper.getStaffMemberIdsBySearchCompany(shId, keyword);
        }
        // 第一步：关键词命中的用户 -> Map<companyId, List<userId>>（Map 查找替代嵌套循环）
        List<KeywordUserCompanyVo> matchedUsers = memberUserMapper.selectKeywordUserCompanies(shId, field, keyword);
        if (CollUtil.isEmpty(matchedUsers)) {
            return new ArrayList<>();
        }
        Map<Long, List<Long>> companyUserIds = matchedUsers.stream().filter(e -> e.getCompanyId() != null).collect(Collectors.groupingBy(KeywordUserCompanyVo::getCompanyId, Collectors.mapping(KeywordUserCompanyVo::getUserId, Collectors.toList())));
        if (companyUserIds.isEmpty()) {
            return new ArrayList<>();
        }
        // 第二步：候选单位按 companyIds 分批查询（复用 BatchExecutor：自动去重 + 分批，默认批大小 1000）
        List<StaffMemberCandidateVo> candidates = BatchExecutor.batch(log, companyUserIds.keySet(), CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> memberUserMapper.selectStaffMemberCandidates(shId, batch));
        // 第三步：还原原 SQL 的 xu.id != zm.user_id —— 该公司命中的用户里必须存在"非本人"的用户
        return candidates.stream().filter(candidate -> {
            List<Long> userIds = companyUserIds.get(candidate.getCompanyId());
            return userIds != null && userIds.stream().anyMatch(uid -> !Objects.equals(uid, candidate.getUserId()));
        }).map(StaffMemberCandidateVo::getMemberId).distinct().collect(Collectors.toList());
    }

    private List<Integer> getSelectedNoticeUserTypes(ReceiptUserListQueryDto query) {
        if (CollUtil.isEmpty(query.getUserTypes())) {
            return new ArrayList<>();
        }
        return query.getUserTypes().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private Integer resolveNoticeMemberType(ReceiptUserListQueryDto query, List<Integer> selectedUserTypes) {
        if (CollUtil.isEmpty(selectedUserTypes)) {
            return query.getMemberType();
        }
        if (query.getMemberType() != null) {
            return query.getMemberType();
        }
        boolean hasPersonalMember = selectedUserTypes.contains(2);
        boolean hasCompanyMember = selectedUserTypes.stream().anyMatch(type -> type != null && type != 2);
        if (hasPersonalMember && hasCompanyMember) {
            return null;
        }
        if (hasPersonalMember) {
            return 1;
        }
        if (hasCompanyMember) {
            return 2;
        }
        return query.getMemberType();
    }

    private List<Long> getMemberIdsByKeywordForNotice(Integer shId, String keyword, String field, Integer userType, List<Integer> selectedUserTypes, boolean searchCompany, Integer memberType) {
        if (CollUtil.isEmpty(selectedUserTypes)) {
            return getMemberIdsByKeyword(shId, keyword, field, userType, searchCompany, memberType);
        }
        Set<Long> memberIds = new LinkedHashSet<>();
        if (selectedUserTypes.contains(1) || selectedUserTypes.contains(2)) {
            memberIds.addAll(memberUserMapper.getDelegateMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType));
        }
        if (selectedUserTypes.contains(3)) {
            memberIds.addAll(memberUserMapper.getContactMemberIdsByKeyword(shId, keyword, field, searchCompany, memberType));
        }
        if (selectedUserTypes.contains(4)) {
            memberIds.addAll(queryStaffMemberIdsByKeyword(shId, keyword, field, searchCompany));
        }
        return new ArrayList<>(memberIds);
    }

    @Override
    public List<Long> getMemberIdsByJobIds(Integer shId, List<Integer> jobIds, Integer memberType) {
        return memberUserMapper.getMemberIdsByJobIds(shId, jobIds, memberType);
    }

    public List<ReceiptSendUserVO> getUnLoginMembers(Integer shId, List<Long> loginMemberIds, List<Long> memberIds, Integer branchId, List<Integer> tagIds, Long adminId, Integer memberType, List<Integer> userTypes, List<Long> loginUserIds, Boolean registered, List<Long> registerUserIds, Integer contactTagId) {
        return memberUserMapper.getUnLoginMembers(shId, loginMemberIds, memberIds, branchId, tagIds, adminId, memberType, userTypes, loginUserIds, registered, registerUserIds, contactTagId);
    }

    public List<ReceiptSendUserVO> getMembersByExpired(Integer shId, Integer expired, List<Long> memberIds, Date expireTime, Integer memberType, Integer branchId, List<Integer> tagIds, Long adminId, List<Integer> userTypes, List<Long> loginUserIds, Boolean registered, List<Long> registerUserIds, Integer contactTagId) {
        return memberUserMapper.getMembersByExpired(shId, expired, memberIds, expireTime, memberType, branchId, tagIds, adminId, userTypes, loginUserIds, registered, registerUserIds, contactTagId);
    }

    public List<ReceiptSendUserVO> getActivityUserList(Integer shId, List<Long> memberIds, Boolean registered, Integer adminBranch, List<Integer> tagIds, Long adminId, Integer memberType, ArrayList<Long> registerMemberIds, List<Integer> userTypes, List<Long> loginUserIds, List<Long> registerUserIds, Integer contactTagId) {
        return memberUserMapper.getActivityUserList(shId, memberIds, registered, adminBranch, tagIds, adminId, memberType, registerMemberIds, userTypes, loginUserIds, registerUserIds, contactTagId);
    }

    @Override
    public Map<Long, List<XhyMember>> getMemberInfoByUserIds(List<Long> userIds) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        return memberUserQueryService.getMemberInfoByUserIds(userIds);
    }

    @Override
    public List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType) {
        if (userType == null) {
            List<XhyUser> contactUsers = memberUserMapper.getContactUsers(memberId);
            XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
            contactUsers.add(delegateUser);
            return contactUsers.stream().filter(Objects::nonNull).sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
        }
        if (userType == 1) {
            XhyUser delegateUser = memberUserMapper.getDelegateUser(memberId);
            return Collections.singletonList(delegateUser);
        }
        return memberUserMapper.getContactUsers(memberId);
    }

    @Override
    public List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType, Integer shId) {
        if (shId == null) {
            return getByMemberIdAndUserType(memberId, userType);
        }
        // 先按 id + sh_id 确认会员归属，再用全局唯一的 memberId 取联系人和代表人
        if (memberQueryService.getByIdAndShId(memberId, shId) == null) {
            return new ArrayList<>(0);
        }
        return getByMemberIdAndUserType(memberId, userType);
    }

    @Override
    public List<XhyUser> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId, Integer userType) {
        if (Objects.equals(userType, UserTypeEnum.STAFF.getUserType())) {
            return getAuthCompanyEmployees(shId, memberId);
        }
        List<XhyUser> userList = getByMemberIdAndUserType(memberId, userType);
        if (userList == null) {
            userList = new ArrayList<>();
        }
        // 仅全量列表追加单位员工，指定代表人/联络人时保持原过滤
        if (userType != null) {
            return userList;
        }
        List<XhyUser> companyEmployeeList = getAuthCompanyEmployees(shId, memberId);
        if (CollUtil.isEmpty(companyEmployeeList)) {
            return userList;
        }
        Set<Long> existIds = userList.stream().map(XhyUser::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        companyEmployeeList.removeIf(e -> existIds.contains(e.getId()));
        userList.addAll(companyEmployeeList);
        return userList;
    }

    /**
     * 查询会员所属单位下的单位员工（认证 + 非认证，authStatus 原样保留供前端区分），并标记 userType=4。
     */
    private List<XhyUser> getAuthCompanyEmployees(Integer shId, Long memberId) {
        XhyMember member = memberQueryService.getById(memberId);
        if (member == null || member.getCompanyId() == null || member.getCompanyId() <= 0) {
            return new ArrayList<>();
        }
        // null = 认证 + 非认证都取，避免「添加本单位人员」漏掉非认证员工。
        List<XhyUser> companyEmployeeList = userQueryService.getCompanyEmployeeList(shId, member.getCompanyId(), null);
        if (CollUtil.isEmpty(companyEmployeeList)) {
            return new ArrayList<>();
        }
        companyEmployeeList.forEach(e -> e.setUserType(UserTypeEnum.STAFF.getUserType()));
        return companyEmployeeList;
    }

    @Override
    public List<XhyUser> getByMemberIds(List<Long> memberIds, Integer userType) {
        if (memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (userType == null) {
            List<XhyUser> contactUsers = memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
            List<XhyUser> delegateUser = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
            contactUsers.addAll(delegateUser);
            return contactUsers.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).collect(Collectors.toList());
        }
        if (userType == 1) {
            return memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null);
        }
        return memberUserMapper.getContactUsersByMemberIds(memberIds, null, null, null, null);
    }

    @Override
    public List<XhyUser> getByMemberIds(List<Long> memberIds) {
        return getByMemberIds(memberIds, null);
    }

    @Override
    public void buildPersonalIdentity(List<UserManageVo> personList, Integer shId, boolean needOfferInfo) {
        List<Long> userIds = personList.stream().map(UserManageVo::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<Long> companyIds = personList.stream().map(UserManageVo::getCompanyId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        //查找个人会员信息
        Map<Long, List<XhyMemberUser>> memberUserMap = getMemberUserMapByUserIds(userIds);
        List<Long> memberIds = memberUserMap.values().stream().flatMap(e -> e.stream().map(XhyMemberUser::getMemberId)).distinct().collect(Collectors.toList());
        //会员信息
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
        Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
        //任职信息
        List<XhyMemberOffer> memberOffers = needOfferInfo ? memberOfferQueryService.getByUserIds(userIds) : new ArrayList<>();
        Map<Long, List<XhyMemberOffer>> offerMap = memberOffers.stream().collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
        //查找单位会员信息
        Map<Long, List<XhyMember>> companyMemberMap = memberQueryService.getByCompanyIds(shId, companyIds);
        memberList.addAll(companyMemberMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList()));
        List<Long> memberCompanyIds = memberList.stream().map(XhyMember::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        companyIds.addAll(memberCompanyIds);
        Map<Long, XhyCompany> companyMap = companyQueryService.getByIds(companyIds);
        //查找协会信息 Map<branchId, 分支名称>
        Map<Integer, String> branchNameMap = memberBranchQueryService.getBranchMap(shId, true);
        //构造用户身份信息
        for (UserManageVo userManageVo : personList) {
            Long id = userManageVo.getUserId();
            List<XhyMemberUser> userMembers = memberUserMap.getOrDefault(id, new ArrayList<>(0));
            List<XhyMemberOffer> offers = offerMap.getOrDefault(id, new ArrayList<>(0));
            //填充会员身份
            List<String> memberCompanyNames = new ArrayList<>();
            userMembers.forEach(e -> {
                XhyMember member = memberMap.get(e.getMemberId());
                if (member != null) {
                    //获取协会分支名称
                    String branchName = branchNameMap.get(member.getBranchId());
                    //会员身份
                    dealUserMemberData(userManageVo, companyMap, memberCompanyNames, e, member, branchName);
                }
            });
            //填充任职身份
            offers.forEach(e -> {
                //获取协会分支名称
                String branchName = branchNameMap.get(e.getBranchId());
                String jobName = e.getJobName();
                if (StringUtils.isBlank(jobName)) {
                    log.error("用户id:{}，会员id:{}，会员职位名称为空", userManageVo.getUserId(), e.getId());
                } else {
                    //构造身份dto
                    UserIdentityDto userIdentityDto = new UserIdentityDto();
                    userIdentityDto.setBranchName(branchName);
                    userIdentityDto.setBranchId(e.getBranchId());
                    userIdentityDto.setIdentityType(1);
                    userIdentityDto.setIdentity(branchName + jobName);
                    userIdentityDto.setIsOffer(true);
                    userIdentityDto.setSubjectId(e.getId());
                    userManageVo.getIdentityList().add(userIdentityDto);
                }
            });
            //填充非会员身份
            dealNoMemberData(companyMemberMap, userManageVo, companyMap, memberCompanyNames);
            // 如果一个身份都没有，加一个用户身份
            if (userManageVo.getIdentityList().isEmpty()) {
                addUserIdentity(userManageVo.getIdentityList(), null, 3, "用户");
            }
        }
    }

    @Override
    public Long getMemberIdByUserId(Long userId) {
        List<XhyMember> memberList = memberQueryService.getByUserId(userId);
        if (CollUtil.isNotEmpty(memberList)) {
            return memberList.get(0).getId();
        }
        List<XhyMember> members = memberUserMapper.getMemberInfoByUserId(userId);
        return CollUtil.isNotEmpty(members) ? members.get(0).getId() : 0L;
    }

    /**
     * 代入个人资料时优先个人会员。同一人同时是单位代表人或单位联络人时，避免把单位会员的资料带进个人表单。
     */
    private Long getMemberIdForPersonalBring(Long userId) {
        Long memberId = pickMemberIdPersonalFirst(memberQueryService.getByUserId(userId));
        if (memberId != null) {
            return memberId;
        }
        memberId = pickMemberIdPersonalFirst(memberUserMapper.getMemberInfoByUserId(userId));
        return memberId == null ? 0L : memberId;
    }

    private Long pickMemberIdPersonalFirst(List<XhyMember> members) {
        if (CollUtil.isEmpty(members)) {
            return null;
        }
        XhyMember picked = null;
        int pickedOrder = Integer.MAX_VALUE;
        for (XhyMember member : members) {
            if (member == null || member.getId() == null) {
                continue;
            }
            int order = personalBringMemberTypeOrder(member.getMemberType());
            if (order < pickedOrder) {
                picked = member;
                pickedOrder = order;
            }
        }
        return picked == null ? null : picked.getId();
    }

    private int personalBringMemberTypeOrder(Integer memberType) {
        if (Objects.equals(memberType, MemberTypeEnum.PERSONAL.getMemberType())) {
            return 0;
        }
        if (Objects.equals(memberType, MemberTypeEnum.COMPANY.getMemberType())) {
            return 1;
        }
        return 2;
    }

    @Override
    public List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType) {
        // 实现已迁至 MemberUserQueryService，此处保留对外方法做转发（#4049 环1）
        return memberUserQueryService.getMemberInfoByUserId(userId, memberType);
    }

    @Override
    public void setContactTagName(Integer shId, List<XhyUser> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        // 收集联系人分类id
        List<Integer> tagIds = users.stream().map(XhyUser::getContactTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> tagIdMapTagName = classificationService.getTagNameByIds(shId, tagIds);
        for (XhyUser eachMemberUser : users) {
            String tagName = tagIdMapTagName.getOrDefault(eachMemberUser.getContactTagId(), "联络人");
            eachMemberUser.setContactTagName(tagName);
        }
    }

    /**
     * 按到期日查询需接收会费类自动通知的用户。
     * userType 与消息配置 sendTo 一致：1 代表人、3 联络人；0 或 null 表示单位会员同时通知代表人与联络人。
     */
    @Override
    public List<UserSmsSendVO> getMemberShipNoticeUserIds(Integer shId, String formatDate, Integer userType) {
        Integer filterUserType = (userType != null && userType == 0) ? null : userType;
        // 同一会籍下兼任代表人和联络人只通知一次，不合并其他会籍的提醒。
        return memberUserMapper.getMemberShipNoticeContacts(shId, formatDate, filterUserType).stream().collect(Collectors.toMap(user -> user.getMemberId() + "_" + user.getUserId(), user -> user, (a, b) -> a, LinkedHashMap::new)).values().stream().collect(Collectors.toList());
    }

    @Override
    public List<Long> getAllMemberUserIds(Integer shId) {
        List<Long> userIds = memberUserMapper.getAllMemberUserIds(shId);
        return userIds.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public Map<Long, Long> getMemberRepresentativeMemberIdMap(Integer shId) {
        List<XhyMemberUser> pairs = memberUserMapper.listUserMemberPairsByShId(shId);
        if (CollUtil.isEmpty(pairs)) {
            return Collections.emptyMap();
        }
        Map<Long, Long> map = new HashMap<>(pairs.size());
        for (XhyMemberUser p : pairs) {
            Long uid = p.getUserId();
            Long mid = p.getMemberId();
            if (uid == null || mid == null) {
                continue;
            }
            // Mapper 已按“直连会籍优先、联络人会籍兜底、同层取最小 ID”收敛为每个用户一条记录。
            map.putIfAbsent(uid, mid);
        }
        return map;
    }

    @Override
    public void deleteByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberId", memberId);
        XhyMemberUser memberUser = new XhyMemberUser();
        memberUser.setDeleted(true);
        memberUserMapper.updateByExampleSelective(memberUser, example);
    }

    @Override
    public void recoverMemberUser(Long memberId, String userIds) {
        if (StringUtils.isBlank(userIds)) {
            throw new ValidateException("重新入会失败，未找到人员信息！");
        }
        List<Long> userIdList = Arrays.stream(userIds.split(",")).filter(NumberUtil::isLong).map(Long::parseLong).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.or().andEqualTo("memberId", memberId).andIn("userId", userIdList);
        List<XhyMemberUser> memberUsers = memberUserMapper.selectByExample(example);
        if (memberUsers.isEmpty()) {
            return;
        }
        memberUsers.forEach(e -> e.setDeleted(false));
        memberUserMapper.batchUpdateSelective(memberUsers);
    }

    @Override
    public List<UserVo> getConcatUsers(Integer shId, List<Long> memberIds) {
        if (CollUtil.isEmpty(memberIds)) {
            return new ArrayList<>(0);
        }
        // 会员 id 可能多达成千上万（导入/ES 同步），按批查询避免超长 IN 触发全表扫
        return BatchExecutor.batch(log, memberIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> memberUserMapper.getConcatUsers(shId, batch));
    }

    @Override
    public List<UserVo> getPrimaryUsers(Integer shId, List<Long> memberIds) {
        return memberUserMapper.getPrimaryUsers(shId, memberIds);
    }

    @Override
    public void batchDeleteUserMember(List<Long> memberIds) {
        if (memberIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.or().andIn("memberId", memberIds);
        XhyMemberUser record = new XhyMemberUser();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        memberUserMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void add(UserFormDto contact) {
        XhyMemberUser memberUser = new XhyMemberUser();
        memberUser.setShId(contact.getShId());
        memberUser.setUserId(contact.getUserId());
        memberUser.setMemberId(contact.getMemberId());
        memberUser.setTagId(contact.getContactTagId());
        memberUser.setId(SequenceUtils.getLongSequence());
        memberUser.setCreateTime(new Date());
        memberUser.setUpdateTime(new Date());
        memberUserMapper.insertSelective(memberUser);
    }

    @Override
    public void updateContactTag(Integer shId, Long memberId, Long userId, Integer tagId) {
        int rows = memberUserMapper.updateContactTag(shId, memberId, userId, tagId);
        if (rows == 0) {
            throw new ValidateException("未找到联络人信息！");
        }
    }

    @Override
    public void deleteByMemberIdAndUserId(List<Long> userIds, Long memberId) {
        memberUserMapper.deleteByMemberIdAndUserId(userIds, memberId);
    }

    @Override
    public void batchUpdateMemberUser(List<XhyMemberUser> updateContact) {
        memberUserMapper.batchUpdateSelective(updateContact);
    }

    @Override
    public List<Long> getUserIdsByAdminId(Integer shId, Long adminId) {
        List<Long> contactUserIds = memberUserMapper.getUserIdsByAdminId(shId, adminId);
        List<XhyMember> memberList = memberQueryService.getByAdminId(shId, adminId);
        List<Long> userIds = memberList.stream().map(XhyMember::getUserId).collect(Collectors.toList());
        contactUserIds.addAll(userIds);
        return contactUserIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private void dealUserMemberData(UserManageVo userManageVo, Map<Long, XhyCompany> companyMap, List<String> memberCompany, XhyMemberUser memberUser, XhyMember member, String branchName) {
        String jobName = member.getJobName();
        if (StringUtils.isBlank(jobName)) {
            log.error("用户id:{}，会员id:{}，会员职位名称为空", userManageVo.getUserId(), member.getId());
            return;
        }
        //构造身份dto
        UserIdentityDto userIdentityDto = new UserIdentityDto();
        userIdentityDto.setBranchName(branchName);
        userIdentityDto.setBranchId(member.getBranchId());
        //额外展示的单位会员的单位名称，当个人的单位名称与单位不一致时展示
        String companyName;
        if (member.getMemberType() == 2) {
            XhyCompany company = companyMap.get(member.getCompanyId());
            memberCompany.add(company.getCompanyName());
            companyName = company.getCompanyName().equals(userManageVo.getCompanyName()) ? "" : "(" + company.getCompanyName() + ")";
        } else {
            companyName = "";
        }
        int userType = memberUser.getUserType() == null ? 1 : memberUser.getUserType();
        if (userType == 1) {
            jobName = JobNameFormatUtil.reviseJobName(jobName + companyName, 1);
            userIdentityDto.setIdentity(jobName);
        }
        if (userType == 3) {
            jobName = JobNameFormatUtil.reviseJobName(jobName, 2);
            userIdentityDto.setIdentity(jobName + "联络人" + companyName);
        }
        userIdentityDto.setIdentityType(1);
        userIdentityDto.setIsOffer(false);
        userIdentityDto.setSubjectId(member.getId());
        userManageVo.getIdentityList().add(userIdentityDto);
    }

    private void addUserIdentity(List<UserIdentityDto> userIdentityDtoList, Long subjectId, Integer identityType, String identity) {
        UserIdentityDto userIdentityDto = new UserIdentityDto();
        userIdentityDto.setSubjectId(subjectId);
        userIdentityDto.setIdentityType(identityType);
        userIdentityDto.setIdentity(identity);
        userIdentityDtoList.add(userIdentityDto);
    }

    private void dealNoMemberData(Map<Long, List<XhyMember>> companyMemberMap, UserManageVo userManageVo, Map<Long, XhyCompany> companyMap, List<String> memberCompanyNames) {
        List<UserIdentityDto> userIdentityDtoList = new ArrayList<>();
        // 有专家加专家
        if (userManageVo.getExpertId() != null) {
            addUserIdentity(userIdentityDtoList, userManageVo.getExpertId(), 2, "专家");
        }
        // 用户有 companyId 属于已认证的单位员工 增加单位员工身份
        if (userManageVo.getCompanyId() != null && userManageVo.getCompanyId() != 0L && companyMemberMap.containsKey(userManageVo.getCompanyId())) {
            String companyName = companyMap.get(userManageVo.getCompanyId()).getCompanyName();
            if (!memberCompanyNames.contains(companyName)) {
                XhyMember member = companyMemberMap.get(userManageVo.getCompanyId()).get(0);
                String jobName = JobNameFormatUtil.reviseJobName(member.getJobName(), 2);
                addUserIdentity(userIdentityDtoList, member.getId(), 4, companyName.equals(userManageVo.getCompanyName()) ? jobName + "员工" : jobName + "员工（" + companyName + "）");
            }
        }
        userManageVo.getIdentityList().addAll(userIdentityDtoList);
    }

    //添加用户身份
    private Map<Long, List<XhyMemberUser>> getMemberUserMapByUserIds(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return new HashMap<>();
        }
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.or().andIn("userId", userIds).andEqualTo("deleted", 0);
        List<XhyMemberUser> memberUsers = memberUserMapper.selectByExample(example);
        List<XhyMember> members = memberQueryService.getByUserIds(userIds);
        List<XhyMemberUser> delegates = members.stream().map(e -> {
            XhyMemberUser memberUser = new XhyMemberUser();
            memberUser.setMemberId(e.getId());
            memberUser.setUserId(e.getUserId());
            return memberUser;
        }).collect(Collectors.toList());
        memberUsers.addAll(delegates);
        return memberUsers.stream().filter(e -> e.getUserId() != null && e.getUserId() > 0).collect(Collectors.groupingBy(XhyMemberUser::getUserId));
    }

    @Override
    public Map<String, Object> getUserListForNotice(ReceiptUserListQueryDto query) {
        ReceiptNoticeMemberFilterDto filter = resolveNoticeMemberFilter(query);
        if (filter == null) {
            return null;
        }
        List<Integer> selectedUserTypes = getSelectedNoticeUserTypes(query);
        Integer shId = query.getShId();
        String field = query.getField();
        Integer userType = query.getUserType();
        Integer memberType = resolveNoticeMemberType(query, selectedUserTypes);
        Boolean isMember = query.getIsMember();
        Integer page = query.getPage();
        Integer size = query.getSize();
        if (query.getIsOffer()) {
            return getOfferListForNotice(shId, query.getBranchId(), filter.getJobIds(), filter.getKeyword(), field, page, size);
        }
        if (!isMember) {
            return getGuestListForNotice(shId, null, query.getExpertTagId(), null, filter.getKeyword(), field, page, size, userType, query.getTagIds());
        }
        if (query.getLogin() != null) {
            List<Long> loginMemberIds = loginQueryService.getMembersByShId(shId);
            List<Long> loginUserIds = loginQueryService.getUserIdsByShId(shId);
            PageHelper.startPage(page, size);
            List<ReceiptSendUserVO> userVOList = getUnLoginMembers(shId, loginMemberIds, filter.getMemberIds(), query.getBranchId(), query.getTagIds(), query.getAdminId(), memberType, selectedUserTypes, loginUserIds, null, null, query.getContactTagId());
            return setMemberUser(shId, userVOList, userType, loginUserIds, null, query.getLogin(), field, filter.getKeyword(), filter.isOnlyMemberUser(), query.getContactTagId(), selectedUserTypes);
        }
        PageHelper.startPage(page, size);
        Date expireTime = (query.getExpired() != null && query.getExpired() == 2) ? DateUtil.offsetMonth(new Date(), 1) : new Date();
        List<ReceiptSendUserVO> userList = getMembersByExpired(shId, query.getExpired(), filter.getMemberIds(), expireTime, memberType, query.getBranchId(), query.getTagIds(), query.getAdminId(), selectedUserTypes, null, null, null, query.getContactTagId());
        return setMemberUser(shId, userList, userType, new ArrayList<>(), null, null, field, filter.getKeyword(), filter.isOnlyMemberUser(), query.getContactTagId(), selectedUserTypes);
    }

    @Override
    public ReceiptNoticeMemberFilterDto resolveNoticeMemberFilter(ReceiptUserListQueryDto query) {
        ReceiptNoticeMemberFilterDto filter = new ReceiptNoticeMemberFilterDto();
        List<Long> memberIds = query.getMemberIds() == null ? new ArrayList<>() : new ArrayList<>(query.getMemberIds());
        filter.setOnlyMemberUser(query.getMemberIds() != null);
        filter.setJobIds(query.getJobIds() == null ? new ArrayList<>() : new ArrayList<>(query.getJobIds()));
        filter.setKeyword(query.getKeyword());
        List<Integer> selectedUserTypes = getSelectedNoticeUserTypes(query);
        Integer memberType = resolveNoticeMemberType(query, selectedUserTypes);
        Integer shId = query.getShId();
        List<Long> searchMemberIds = null;
        if (StringUtils.isNotBlank(filter.getKeyword()) && query.getIsMember()) {
            filter.setKeyword("%" + filter.getKeyword() + "%");
            searchMemberIds = getMemberIdsByKeywordForNotice(shId, filter.getKeyword(), query.getField(), query.getUserType(), selectedUserTypes, COMPANY_NAME.getColumnName().equals(query.getField()), memberType);
            addCompanyMemberIds(shId, searchMemberIds, selectedUserTypes, query.getUserType(), query.getField(), filter.getKeyword());
            if (searchMemberIds.isEmpty()) {
                return null;
            }
        }
        if (query.getOrgId() != null) {
            // 组织岗位取 OrganizationJobQueryService.getOrgJobs（与 OrganizationService 同一实现，避免条件两处维护）
            filter.setJobIds(organizationJobQueryService.getOrgJobs(shId, query.getOrgId()));
            if (filter.getJobIds().isEmpty()) {
                return null;
            }
        }
        List<Long> jobMemberIds = null;
        if (CollUtil.isNotEmpty(filter.getJobIds()) && query.getIsMember()) {
            jobMemberIds = getMemberIdsByJobIds(shId, filter.getJobIds(), memberType);
        }
        List<Long> committeeMemberIds = null;
        if (query.getCommittees() != null && !query.getCommittees().isEmpty()) {
            committeeMemberIds = memberCommitteeService.getCommitteeMemberIds(shId, query.getCommittees());
        }
        List<Long> contactMemberIds = null;
        if (query.getContactTagId() != null) {
            contactMemberIds = getMemberIdsByContactTagId(shId, query.getContactTagId());
        }
        boolean flag = false;
        if (jobMemberIds != null) {
            flag = true;
            memberIds.addAll(jobMemberIds);
        }
        if (query.getContactTagId() != null) {
            flag = true;
            memberIds.addAll(contactMemberIds);
        }
        if (committeeMemberIds != null) {
            flag = true;
            memberIds.addAll(committeeMemberIds);
        }
        if (flag && memberIds.isEmpty()) {
            return null;
        }
        if (searchMemberIds != null) {
            if (memberIds.isEmpty()) {
                memberIds = searchMemberIds;
            } else {
                memberIds = new ArrayList<>(CollUtil.intersection(searchMemberIds, memberIds));
            }
            if (memberIds.isEmpty()) {
                return null;
            }
        }
        filter.setMemberIds(memberIds.stream().distinct().collect(Collectors.toList()));
        return filter;
    }

    private List<Long> getMemberIdsByContactTagId(Integer shId, Integer contactTagId) {
        ZPExample example = new ZPExample(XhyMemberUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("tagId", contactTagId).andEqualTo("deleted", 0);
        return memberUserMapper.selectByExample(example).stream().map(XhyMemberUser::getMemberId).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> buildActivityMemberNoticeList(ActivityMemberNoticeQueryDto query, ReceiptNoticeMemberFilterDto filter, Map<Long, Long> registeredUserMap) {
        List<Integer> selectedUserTypes = getSelectedNoticeUserTypes(query);
        Integer memberType = resolveNoticeMemberType(query, selectedUserTypes);
        Boolean registered = query.getRegistered();
        Boolean isMember = query.getIsMember();
        if (registeredUserMap.isEmpty() && registered != null && registered) {
            return null;
        }
        ArrayList<Long> registerUserIds = new ArrayList<>(registeredUserMap.keySet());
        ArrayList<Long> registerMemberIds = new ArrayList<>(registeredUserMap.values());
        List<Long> memberIds = new ArrayList<>(filter.getMemberIds());
        if (!isMember) {
            return getGuestListForNotice(query.getShId(), registerUserIds, query.getExpertTagId(), registered, filter.getKeyword(), query.getField(), query.getPage(), query.getSize(), query.getUserType(), query.getTagIds());
        }
        if (registered != null && registered) {
            if (memberIds.isEmpty()) {
                memberIds = registerMemberIds;
            } else {
                memberIds = new ArrayList<>(CollUtil.intersection(registeredUserMap.values(), memberIds));
            }
            if (memberIds.isEmpty()) {
                return null;
            }
        }
        PageHelper.startPage(query.getPage(), query.getSize());
        List<ReceiptSendUserVO> userList = getActivityUserList(query.getShId(), memberIds, registered, query.getBranchId(), query.getTagIds(), query.getAdminId(), memberType, registerMemberIds, selectedUserTypes, null, registerUserIds, query.getContactTagId());
        return setMemberUser(query.getShId(), userList, query.getUserType(), registerUserIds, registered, null, query.getField(), filter.getKeyword(), filter.isOnlyMemberUser(), query.getContactTagId(), selectedUserTypes);
    }

    @Override
    public void checkListCover(Integer shId, List<ReceiptSendUserVO> userList) {
        if (CollUtil.isEmpty(userList)) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            for (ReceiptSendUserVO userVO : userList) {
                List<UserBo> memberUsers = userVO.getMemberUsers();
                if (CollUtil.isEmpty(memberUsers)) {
                    continue;
                }
                for (UserBo user : memberUsers) {
                    if (user != null && user.getMobile() != null) {
                        user.setMobile(DesensitizedUtil.mobilePhone(user.getMobile()));
                    }
                }
            }
        }
    }

    @Override
    public boolean getIsMemberByMobileOrCompanyName(Integer shId, String mobile, String companyName) {
        XhyUser user = getOneByMobile(shId, mobile);
        if (StringUtils.isNotBlank(companyName)) {
            XhyCompany exist = companyQueryService.getExistByCompanyName(shId, companyName);
            return exist != null || (user != null && CollUtil.isNotEmpty(user.getMemberInfos()));
        }
        return user != null && CollUtil.isNotEmpty(user.getMemberInfos());
    }

    @Override
    public void disposeJobName(Integer shId, List<? extends DisposeJobName> list) {
        disposeJobName(shId, list, false);
    }

    @Override
    public void disposeJobName(Integer shId, List<? extends DisposeJobName> list, boolean preferDelegate) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream().map(DisposeJobName::getUserId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = getByIdsWithMemberInfo(userIds);
        List<Long> companyIds = userMap.values().stream().filter(e -> e.getMemberId() == 0).map(XhyUser::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, List<XhyMember>> companyMemberMap = memberQueryService.getByCompanyIds(shId, companyIds);
        List<Long> memberCompanyIds = userMap.values().stream().filter(e -> !e.getMemberInfos().isEmpty()).flatMap(e -> e.getMemberInfos().stream()).map(XhyMember::getCompanyId).collect(Collectors.toList());
        companyIds.addAll(memberCompanyIds);
        Map<Long, XhyCompany> companyMap = companyQueryService.getByIds(companyIds);
        Map<Long, ZpExpertInfo> expertInfoMap = expertQueryService.getExpertMapByUserIds(userIds);
        for (DisposeJobName item : list) {
            XhyUser user = userMap.get(item.getUserId());
            if (user == null) {
                continue;
            }
            item.setMobile(user.getMobile());
            item.setIdCard(user.getIdCard());
            if (cn.hutool.core.util.StrUtil.isNotBlank(user.getUsername())) {
                item.setUsername(user.getUsername());
            }
            if (StringUtils.isBlank(item.getCompanyName())) {
                item.setCompanyName(user.getCompanyName());
            }
            List<XhyMember> memberInfos = user.getMemberInfos();
            if (CollUtil.isEmpty(memberInfos)) {
                memberInfos = companyMemberMap.getOrDefault(user.getCompanyId(), new ArrayList<>());
            }
            XhyMember member = getDisplayMember(memberInfos, item, preferDelegate);
            if (member != null) {
                item.setMemberName(member.getMemberType() == 1 ? user.getUsername() : companyMap.getOrDefault(member.getCompanyId(), new XhyCompany()).getCompanyName());
            }
            // 任职优先：有任职则只展示任职（多个用英文逗号拼接），不再展示会员等级
            // offer.jobName 由 MemberOfferQueryService.fillJobName 填充：总会=职务，分支=分支名+职务
            String offerJobNames = buildOfferJobNames(user.getOffers());
            if (StringUtils.isNotBlank(offerJobNames)) {
                item.setJobName(offerJobNames);
                continue;
            }
            if (member == null) {
                ZpExpertInfo expertInfo = expertInfoMap.getOrDefault(item.getUserId(), null);
                if (expertInfo != null) {
                    item.setJobName(UserTypeEnum.EXPERT.getDesc());
                } else {
                    item.setJobName(UserTypeEnum.GUEST_OTHER.getDesc());
                }
            } else {
                int userType = member.getUserType() == null ? 4 : member.getUserType();
                int showType = userType == 1 ? 1 : 2;
                String jobName = JobNameFormatUtil.reviseJobName(member.getJobName(), showType);
                item.setJobName(jobName + (userType == 1 ? "" : UserTypeEnum.getDescByUserType(userType)) + dealCompanyNameSuf(member, item, companyMap));
            }
        }
    }

    /**
     * 构建任职展示文案：先总会再分支，同级按 sortOrder；多任职英文逗号拼接。
     * 单条文案沿用 fillJobName 结果（总会仅职务，分支为分支名+职务）。
     */
    private String buildOfferJobNames(List<XhyMemberOffer> offers) {
        if (CollUtil.isEmpty(offers)) {
            return "";
        }
        return offers.stream().filter(e -> StringUtils.isNotBlank(e.getJobName())).sorted(Comparator.comparingInt((XhyMemberOffer e) -> e.getBranchId() == null ? 0 : e.getBranchId()).thenComparingInt(e -> e.getSortOrder() == null ? 0 : e.getSortOrder())).map(XhyMemberOffer::getJobName).collect(Collectors.joining(","));
    }

    private Map<String, Object> getOfferListForNotice(Integer shId, Integer branchId, List<Integer> jobIds, String keyword, String field, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ReceiptSendUserVO> offers = userMapper.getOfferListForNotice(shId, jobIds, branchId, keyword, field);
        checkListCover(shId, offers);
        Map<String, Object> map = new HashMap<>();
        map.put("list", offers);
        map.put("total", ((int) PageInfo.of(offers).getTotal()));
        return map;
    }

    private void addCompanyMemberIds(Integer shId, List<Long> searchMemberIds, List<Integer> selectedUserTypes, Integer userType, String field, String keyword) {
        if (searchMemberIds == null) {
            return;
        }
        if (CollUtil.isNotEmpty(selectedUserTypes)) {
            if (!selectedUserTypes.contains(4)) {
                return;
            }
        } else if (userType != null && userType != 4) {
            return;
        }
        List<XhyUser> companyEmployees = userMapper.getCompanyEmployees(shId, null, field, keyword, "company_name".equals(field), null, null, null);
        List<Long> companyMemberIds = companyEmployees.stream().map(XhyUser::getMemberId).distinct().collect(Collectors.toList());
        searchMemberIds.addAll(companyMemberIds);
    }

    private Map<String, Object> setMemberUser(Integer shId, List<ReceiptSendUserVO> userList, Integer userType, List<Long> userIds, Boolean registered, Integer login, String field, String keyword, boolean onlyMemberUser, Integer contactTagId, List<Integer> selectedUserTypes) {
        List<Long> memberIds = userList.stream().map(ReceiptSendUserVO::getMemberId).collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return null;
        }
        int total = (int) PageInfo.of(userList).getTotal();
        List<Long> loginUserIds = login != null ? userIds : null;
        List<Long> registerUserIds = registered != null ? userIds : null;
        List<XhyUser> users = getNoticeUsersByMemberIds(memberIds, userType, selectedUserTypes, field, keyword, onlyMemberUser, loginUserIds, registered, registerUserIds, contactTagId);
        setContactTagName(shId, users);
        Map<Long, List<XhyUser>> userMap = users.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        userList.forEach(e -> {
            List<XhyUser> memberUsers = userMap.get(e.getMemberId());
            if (CollUtil.isNotEmpty(memberUsers)) {
                XhyUser memberUser = memberUsers.get(0);
                if (StringUtils.isBlank(e.getCompanyName())) {
                    e.setCompanyName(memberUser.getCompanyName());
                }
                e.setMemberUsers(memberUsers.stream().sorted(Comparator.comparingInt(XhyUser::getUserType)).map(XhyUser::toBo).collect(Collectors.toList()));
            }
        });
        checkListCover(shId, userList);
        Map<String, Object> map = new HashMap<>();
        map.put("list", userList);
        map.put("total", total);
        return map;
    }

    private List<XhyUser> getNoticeUsersByMemberIds(List<Long> memberIds, Integer userType, List<Integer> selectedUserTypes, String field, String keyword, boolean onlyMemberUser, List<Long> loginUserIds, Boolean registered, List<Long> registerUserIds, Integer contactTagId) {
        if (CollUtil.isEmpty(memberIds)) {
            return new ArrayList<>();
        }
        if (CollUtil.isEmpty(selectedUserTypes)) {
            List<XhyUser> users = getByMemberIds(memberIds, userType);
            if (!onlyMemberUser) {
                addCompanyEmployees(users, userType, selectedUserTypes, memberIds, field, keyword, loginUserIds, registered, registerUserIds);
            }
            return users;
        }
        List<XhyUser> users = new ArrayList<>();
        if (selectedUserTypes.contains(1)) {
            users.addAll(memberUserMapper.getDelegateUserByMemberIds(memberIds, 2, 1, loginUserIds, registered, registerUserIds));
        }
        if (selectedUserTypes.contains(2)) {
            users.addAll(memberUserMapper.getDelegateUserByMemberIds(memberIds, 1, 2, loginUserIds, registered, registerUserIds));
        }
        if (selectedUserTypes.contains(3)) {
            users.addAll(memberUserMapper.getContactUsersByMemberIds(memberIds, contactTagId, loginUserIds, registered, registerUserIds));
        }
        if (!onlyMemberUser) {
            addCompanyEmployees(users, userType, selectedUserTypes, memberIds, field, keyword, loginUserIds, registered, registerUserIds);
        }
        return users.stream().filter(Objects::nonNull).collect(Collectors.toMap(user -> user.getMemberId() + "_" + user.getId(), user -> user, (a, b) -> a, LinkedHashMap::new)).values().stream().collect(Collectors.toList());
    }

    private void addCompanyEmployees(List<XhyUser> users, Integer userType, List<Integer> selectedUserTypes, List<Long> memberIds, String field, String keyword, List<Long> loginUserIds, Boolean registered, List<Long> registerUserIds) {
        if (CollUtil.isNotEmpty(selectedUserTypes)) {
            if (!selectedUserTypes.contains(4)) {
                return;
            }
        } else if (userType != null && userType != 4) {
            return;
        }
        if (users == null || memberIds == null || memberIds.isEmpty()) {
            return;
        }
        List<XhyMember> members = memberQueryService.getByIds(memberIds);
        if (members == null || members.isEmpty()) {
            return;
        }
        List<Long> companyIds = members.stream().filter(e -> Objects.equals(e.getMemberType(), 2) && e.getCompanyId() != null && e.getCompanyId() != 0L).map(XhyMember::getCompanyId).distinct().collect(Collectors.toList());
        if (companyIds.isEmpty()) {
            return;
        }
        if ((CollUtil.isEmpty(selectedUserTypes) && userType == null) || (CollUtil.isNotEmpty(selectedUserTypes) && selectedUserTypes.size() > 1)) {
            field = null;
            keyword = null;
        }
        List<XhyUser> companyEmployees = userMapper.getCompanyEmployees(members.get(0).getShId(), companyIds, field, keyword, "company_name".equals(field), loginUserIds, registered, registerUserIds);
        users.addAll(companyEmployees);
    }

    private Map<String, Object> getGuestListForNotice(Integer shId, List<Long> userIds, Integer expertTagId, Boolean registered, String keyword, String field, Integer page, Integer size, Integer userType, List<Integer> tagIds) {
        PageHelper.startPage(page, size);
        List<XhyUser> guests = userMapper.getGuestListForNotice(shId, registered, userIds, expertTagId, keyword, field, userType, tagIds);
        List<ReceiptSendUserVO> userList = guests.stream().map(e -> {
            ReceiptSendUserVO vo = new ReceiptSendUserVO();
            vo.setCompanyName(e.getCompanyName());
            vo.setMemberId(0L);
            vo.setJobName(userType == null ? UserTypeEnum.GUEST_OTHER.getDesc() : UserTypeEnum.EXPERT.getDesc());
            if (userType != null && StringUtils.isNotBlank(e.getJobName())) {
                vo.setJobName(e.getJobName());
            }
            vo.setMemberUsers(Collections.singletonList(e.toBo()));
            return vo;
        }).collect(Collectors.toList());
        checkListCover(shId, userList);
        Map<String, Object> map = new HashMap<>();
        map.put("list", userList);
        map.put("total", ((int) PageInfo.of(guests).getTotal()));
        return map;
    }

    private XhyMember getDisplayMember(List<XhyMember> memberInfos, DisposeJobName item, boolean preferDelegate) {
        if (CollUtil.isEmpty(memberInfos)) {
            return null;
        }
        List<XhyMember> matchedMembers = memberInfos.stream().filter(e -> Objects.equals(e.getId(), item.getMemberId())).collect(Collectors.toList());
        if (preferDelegate) {
            XhyMember matchedDelegateMember = matchedMembers.stream().filter(e -> Objects.equals(e.getUserType(), UserTypeEnum.CHARGE_PERSON.getUserType())).findAny().orElse(null);
            if (matchedDelegateMember != null) {
                return matchedDelegateMember;
            }
            XhyMember delegateMember = memberInfos.stream().filter(e -> Objects.equals(e.getUserType(), UserTypeEnum.CHARGE_PERSON.getUserType())).findAny().orElse(null);
            if (delegateMember != null) {
                return delegateMember;
            }
        }
        if (matchedMembers.isEmpty()) {
            return memberInfos.get(0);
        }
        return matchedMembers.get(0);
    }

    private String dealCompanyNameSuf(XhyMember member, DisposeJobName item, Map<Long, XhyCompany> companyMap) {
        XhyCompany company = companyMap.get(member.getCompanyId());
        if (company == null || company.getCompanyName().equals(item.getCompanyName())) {
            return "";
        }
        return "(" + company.getCompanyName() + ")";
    }

    @Override
    public Map<String, Object> getPersonList(UserSearchBo userSearchBo) {
        Integer identityType = CommonUtil.isNotBlank(userSearchBo.getIdentity()) ? getIdentityType(userSearchBo.getIdentity()) : null;
        Integer shId = userSearchBo.getShId();
        if (CommonUtil.isNotBlank(userSearchBo.getKeyword())) {
            userSearchBo.setKeyword("%" + userSearchBo.getKeyword() + "%");
        }
        PageHelper.startPage(userSearchBo.getPage(), userSearchBo.getSize());
        List<UserManageVo> personList = userMapper.getPersonList(userSearchBo, identityType);
        if (personList == null || personList.isEmpty()) {
            return new HashMap<>();
        }
        buildPersonalIdentity(personList, shId, true);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.setListColumnFormAnswers(shId, formConfig.getUserForm(), personList, false);
        checkListCoverMobile(shId, personList, userSearchBo.getSize(), formConfig.getUserForm());
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", personList);
        map.put("total", (int) PageInfo.of(personList).getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getCompanyList(Integer shId, String keyword, Long companyId, Integer page, Integer size, String fieldValue) {
        PageHelper.startPage(page, size);
        keyword = StringUtils.isBlank(keyword) ? null : "%" + keyword + "%";
        List<UserManageVo> companyList = userMapper.getCompanyListForUserManage(shId, keyword, companyId, fieldValue);
        if (companyList == null || companyList.isEmpty()) {
            return new HashMap<>();
        }
        buildCompanyIdentity(companyList, shId);
        // 填充各单位未认证员工数量
        populateUncertifiedCount(companyList, shId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", companyList);
        map.put("total", (int) PageInfo.of(companyList).getTotal());
        return map;
    }

    /**
     * 填充各单位下未认证员工的数量
     */
    private void populateUncertifiedCount(List<UserManageVo> companyList, Integer shId) {
        List<Long> companyIds = companyList.stream().map(UserManageVo::getCompanyId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (companyIds.isEmpty()) {
            return;
        }
        List<Map<String, Object>> countList = userMapper.countUncertifiedUsersByCompanyIds(shId, companyIds);
        if (countList == null || countList.isEmpty()) {
            return;
        }
        Map<Long, Integer> countMap = new HashMap<>();
        for (Map<String, Object> row : countList) {
            Object companyIdObj = row.get("companyId");
            Object cntObj = row.get("cnt");
            if (companyIdObj != null && cntObj != null) {
                Long cid = Long.valueOf(companyIdObj.toString());
                Integer cnt = Integer.valueOf(cntObj.toString());
                countMap.put(cid, cnt);
            }
        }
        for (UserManageVo vo : companyList) {
            if (vo.getCompanyId() != null) {
                vo.setUncertifiedCount(countMap.getOrDefault(vo.getCompanyId(), 0));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompanyInfo(Long companyId, Integer shId) {
        Map<String, Object> map = getCompanyList(shId, null, companyId, 1, 0, null);
        List<UserManageVo> companyList = getListWithIdentity(map);
        if (companyList == null) {
            return;
        }
        for (UserManageVo userManage : companyList) {
            List<UserIdentityDto> identity = userManage.getIdentityList();
            if (identity != null && !identity.isEmpty()) {
                throw new ValidateException("当前单位已关联会员，不能删除");
            }
        }
        companyWriteService.logicDelete(companyId);
    }

    @Override
    public void disposeJobNameForWxUserInfo(XhyUser user) {
        List<XhyMember> memberInfos = user.getMemberInfos();
        List<Long> memberIds = memberInfos.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
        Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e));
        Map<Long, Long> memberCompanyMap = memberList.stream().filter(e -> e.getCompanyId() != null && e.getCompanyId() > 0).collect(Collectors.toMap(XhyMember::getId, XhyMember::getCompanyId));
        for (XhyMember memberInfo : memberInfos) {
            Long id = memberInfo.getId();
            XhyMember member = memberMap.get(id);
            Integer memberType = member.getMemberType();
            if (memberType != 2) {
                continue;
            }
            Long companyId = memberCompanyMap.get(id);
            XhyCompany company = companyQueryService.findById(companyId, false);
            if (company == null || StringUtils.isBlank(company.getCompanyName())) {
                continue;
            }
            memberInfo.setJobName(memberInfo.getJobName().concat("(").concat(company.getCompanyName()).concat(")"));
        }
    }

    @Override
    public String exportPersonList(UserSearchBo userSearchBo, Long taskId) {
        Integer shId = userSearchBo.getShId();
        Integer identityType = CommonUtil.isNotBlank(userSearchBo.getIdentity()) ? getIdentityType(userSearchBo.getIdentity()) : null;
        List<UserManageVo> userManageVoList = userMapper.getPersonList(userSearchBo, identityType);
        if (CollUtil.isEmpty(userManageVoList)) {
            throw new ValidateException("没有数据");
        }
        buildPersonalIdentity(userManageVoList, shId, true);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.setListColumnFormAnswers(shId, formConfig.getUserForm(), userManageVoList, false);
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getUserListColumns(shId);
        List<List<String>> headers = columnConfigs.stream().map(e -> Collections.singletonList(e.getLabel())).collect(Collectors.toList());
        Field[] fields = ReflectUtil.getFields(UserManageVo.class);
        Map<String, Field> fieldMap = Arrays.stream(fields).collect(Collectors.toMap(Field::getName, e -> e, (a, b) -> a));
        Map<String, String> attachments = new HashMap<>();
        List<List<Object>> data = new ArrayList<>();
        AtomicInteger rowIdx = new AtomicInteger(1);
        userManageVoList.forEach(e -> {
            rowIdx.getAndIncrement();
            int colIdx = 0;
            List<Object> columnData = new ArrayList<>();
            for (XhyListColumnConfig column : columnConfigs) {
                colIdx++;
                Object value = null;
                if (CommonUtil.isNotBlank(column.getProp()) && fieldMap.containsKey(column.getProp())) {
                    value = ReflectUtil.getFieldValue(e, fieldMap.get(column.getProp()));
                    if ("loginTime".equals(column.getProp())) {
                        value = e.getLoginTime() != null ? DateUtil.format(e.getLoginTime(), "yyyy-MM-dd HH:mm:ss") : "";
                    } else if ("identity".equals(column.getProp())) {
                        List<UserIdentityDto> identityList = e.getIdentityList();
                        if (!identityList.isEmpty()) {
                            value = identityList.stream().map(UserIdentityDto::getIdentity).filter(StringUtils::isNotBlank).collect(Collectors.joining(","));
                        }
                    }
                }
                if (value == null) {
                    // 表单日期列的「至今」约定值导出为展示文案，避免 Excel 出现 9998-12-31
                    value = FormDateUtils.displayAnswer(FormAnswerUtils.getAnswer(e.getFieldAnswers().get(column.getFieldId())), column.getFieldType(), null);
                }
                if (userSearchBo.getNeedAttachments() && FormFieldTypeEnum.needHyperlink(column.getFieldType()) && CommonUtil.isNotBlank(value.toString())) {
                    String attachment;
                    if (FormFieldTypeEnum.MULTI_UPLOAD.getCode().equals(column.getFieldType())) {
                        int finalRowIdx = rowIdx.get();
                        AtomicInteger finalColIdx = new AtomicInteger(colIdx);
                        String finalValue = value.toString();
                        attachment = Arrays.stream(finalValue.split(";")).filter(StringUtils::isNotBlank).map(o -> {
                            String fileName = e.getUsername() + "-" + finalRowIdx + "-" + finalColIdx.getAndIncrement() + cosClientUtils.getExtByUrl(finalValue);
                            attachments.put(Constants.ATTACHMENT_PATH + fileName, o);
                            return fileName;
                        }).collect(Collectors.joining(";"));
                    } else {
                        attachment = e.getUsername() + "-" + rowIdx + "-" + colIdx + cosClientUtils.getExtByUrl(value.toString());
                        attachments.put(Constants.ATTACHMENT_PATH + attachment, value.toString());
                    }
                    value = attachment;
                }
                columnData.add(value);
            }
            data.add(columnData);
        });
        byte[] bytes = ExcelUtils.writeExcel(data, "人员信息", headers, null);
        if (!userSearchBo.getNeedAttachments()) {
            return cosClientUtils.uploadFile(bytes, shId, "人员信息", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        }
        String fileName = "人员信息" + "_" + System.currentTimeMillis();
        List<FormExportResult> formExportResultList = new ArrayList<>();
        FormExportResult exportDataDto = new FormExportResult();
        formExportResultList.add(exportDataDto);
        exportDataDto.setBytes(bytes);
        exportDataDto.setTitle(fileName);
        exportDataDto.setAttachments(attachments);
        return cosClientUtils.uploadZipCos(shId, "人员信息", formExportResultList, taskId);
    }

    @Override
    public String exportCompanyList(CompanyExportDto companyExportDto) {
        Integer shId = companyExportDto.getShId();
        String fieldValue = companyExportDto.getFieldValue();
        Map<String, Object> companyList = getCompanyList(shId, companyExportDto.getKeyword(), null, 1, 0, fieldValue);
        Object list = companyList.get("list");
        if (list == null) {
            throw new ValidateException("没有数据");
        }
        List<UserManageVo> userManageVoList = Convert.convert(new TypeReference<List<UserManageVo>>() {
        }, list);
        userManageVoList.forEach(e -> {
            List<UserIdentityDto> identityList = e.getIdentityList();
            if (!identityList.isEmpty()) {
                String identity = identityList.stream().map(UserIdentityDto::getIdentity).filter(StringUtils::isNotBlank).collect(Collectors.joining(","));
                e.setIdentity(identity);
            } else {
                e.setIdentity("非会员单位");
            }
        });
        String sheetName = getCompanySheetName(fieldValue);
        byte[] bytes = ExcelUtils.writeExcel(userManageVoList, sheetName, null, UserManageVo.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public List<CertOwnerVo> getCertOwnerList(Integer shId, String keyword, Integer certType) {
        if (StringUtils.isBlank(keyword)) {
            return null;
        }
        if (certType == 1) {
            PageHelper.startPage(1, 20);
            List<XhyCompany> companies = companyQueryService.getByCompanyName(shId, keyword);
            return companies.stream().map(e -> {
                CertOwnerVo vo = new CertOwnerVo();
                vo.setUserId(e.getAdminId());
                vo.setCompanyId(e.getId());
                vo.setCompanyName(e.getCompanyName());
                return vo;
            }).collect(Collectors.toList());
        }
        List<XhyUser> userList = getListByKeyword(shId, keyword);
        if (userList == null) {
            return new ArrayList<>();
        }
        return userList.stream().map(e -> {
            CertOwnerVo vo = new CertOwnerVo();
            vo.setUserId(e.getId());
            vo.setCompanyId(0L);
            vo.setUsername(e.getUsername());
            vo.setMobile(e.getMobile());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> loginByEmailCode(LoginByEmailDto loginByEmailDto) {
        Integer shId = loginByEmailDto.getShId();
        String email = loginByEmailDto.getEmail();
        emailCodeGuard.verify(email, loginByEmailDto.getCode(), false);
        Map<String, Object> map = new HashMap<>();
        XhyUser user = getOneByEmail(shId, email);
        if (user == null) {
            map.put("next", "improveSelfInfo");
            return map;
        }
        disposeJobNameForWxUserInfo(user);
        map = userClaim(shId, loginByEmailDto.getWxOpenId(), user);
        emailCodeGuard.clear(email, false);
        map.put("id", user.getId());
        map.put("user", user);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitUserInfo(LoginByEmailDto loginByEmailDto) {
        Integer shId = loginByEmailDto.getShId();
        String email = loginByEmailDto.getEmail();
        emailCodeGuard.verify(email, loginByEmailDto.getCode(), false);
        XhyUser user = getOneByEmail(shId, email);
        if (user != null) {
            throw new ValidateException("邮箱已经被占用！请重新验证！");
        }
        String mobile = loginByEmailDto.getMobile();
        String username = loginByEmailDto.getUsername();
        String companyName = loginByEmailDto.getCompanyName();
        if (StringUtils.isBlank(mobile)) {
            throw new ValidateException("手机号不能为空！");
        }
        if (StringUtils.isBlank(username)) {
            throw new ValidateException("姓名不能为空！");
        }
        if (StringUtils.isBlank(companyName)) {
            throw new ValidateException("单位名称不能为空！");
        }
        String wxOpenId = loginByEmailDto.getWxOpenId();
        XhyUser exist = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
        if (exist != null) {
            throw new ValidateException("手机号码已被占用！");
        }
        user = userWriteService.createUserByAuthMobile(shId, mobile);
        XhyUser record = new XhyUser();
        BeanUtils.copyProperties(loginByEmailDto, record);
        record.setId(user.getId());
        record.setShId(shId);
        userWriteService.bindingCompany(record, false);
        disposeJobNameForWxUserInfo(user);
        Map<String, Object> map = userClaim(shId, wxOpenId, user);
        emailCodeGuard.clear(email, false);
        map.put("id", user.getId());
        map.put("user", user);
        return map;
    }

    @Override
    public Map<String, Object> userClaim(Integer shId, String wxOpenid, XhyUser user) {
        Long memberId = 0L;
        long linkId = 0L;
        if (!CollUtil.isEmpty(user.getMemberInfos())) {
            memberId = user.getMemberInfos().get(0).getId();
        }
        loginWriteService.bindingMember(shId, wxOpenid, memberId, user.getId());
        Map<String, Object> map = new HashMap<>();
        map.put("userId", user.getId());
        return map;
    }

    @Override
    public Map<String, Object> loginByEmail(Integer shId, String mobile, String email, String code, String openId) {
        emailCodeGuard.verify(email, code, false);
        XhyUser user = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
        if (user == null) {
            throw new ValidateException("未找到用户信息！");
        }
        if (!email.equals(user.getEmail())) {
            throw new ValidateException("邮箱与当前手机号绑定的用户的邮箱不一致！");
        }
        setMemberInfos(user);
        disposeJobNameForWxUserInfo(user);
        Map<String, Object> map = userClaim(shId, openId, user);
        emailCodeGuard.clear(email, false);
        map.put("user", user);
        map.put("id", user.getId());
        return map;
    }

    @Override
    public XhyCompany checkCompanyEmployeeOperateAuth(XhyPrincipal principal, Long targetUserId, boolean allowCreate) {
        XhyCompany company;
        if (principal.getPrincipalType() == PrincipalType.COMPANY.getType()) {
            company = companyQueryService.findById(principal.getId());
        } else if (!principal.isMember()) {
            company = companyQueryService.findById(principal.getCompanyId());
            if (company == null) {
                throw new BizException("登录信息错误，未找到单位信息");
            }
            if (targetUserId != null && Objects.equals(targetUserId, company.getAdminId())) {
                throw new BizException("非单位管理员，无操作权限");
            }
        } else {
            XhyMember member = memberQueryService.getById(principal.getMemberId());
            if (member == null) {
                throw new NeedLoginException();
            }
            company = companyQueryService.findById(member.getCompanyId());
        }
        if (company == null) {
            throw new BizException("未找到单位信息");
        }
        if (allowCreate) {
            return company;
        }
        XhyUser user = userQueryService.getById(targetUserId);
        if (user == null) {
            throw new BizException("未找到员工信息");
        }
        if (!Objects.equals(user.getCompanyId(), company.getId())) {
            throw new BizException("无删除权限");
        }
        return company;
    }

    private void checkListCoverMobile(Integer shId, List<UserManageVo> userList, Integer size, Long userForm) {
        if (size == 0) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            XhyFormField formField = formService.getFieldByProperty(shId, userForm, MOBILE.getFieldProperty());
            userList.forEach(e -> {
                e.setMobile(DesensitizedUtil.mobilePhone(e.getMobile()));
                if (formField != null) {
                    e.getFieldAnswers().forEach((k, v) -> {
                        if (Objects.equals(k, formField.getId())) {
                            v.forEach(a -> a.setAnswer(DesensitizedUtil.mobilePhone(a.getAnswer())));
                        }
                    });
                }
            });
        }
    }

    private Integer getIdentityType(String fieldValue) {
        switch (fieldValue) {
        case "person": 
            return 1;
        case "company": 
            return 2;
        case "expert": 
            return 3;
        case "user": 
            return 0;
        default: 
            return -1;
        }
    }

    private static List<UserManageVo> getListWithIdentity(Map<String, Object> map) {
        List<UserManageVo> personList = null;
        if (map != null) {
            Object list = map.get("list");
            try {
                personList = Convert.convert(new TypeReference<List<UserManageVo>>() {
                }, list);
                if (personList == null || personList.isEmpty()) {
                    return null;
                }
            } catch (Exception e) {
                return null;
            }
        }
        return personList;
    }

    private static String getCompanySheetName(String fieldValue) {
        String sheetName;
        switch (fieldValue) {
        case "member": 
            sheetName = "会员单位";
            break;
        case "user": 
            sheetName = "非会员单位";
            break;
        default: 
            sheetName = "单位信息";
        }
        return sheetName;
    }
}
