package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import com.shy.common.auth.AuthContext;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.event.UserDeletedEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.AESUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.MobileCoverUtil;
import com.shy.common.util.RegionCache;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyCompanyPoolMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.support.UserPoolFormSupport;
import com.shy.db.service.UserWriteService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserWriteServiceImpl implements UserWriteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserWriteServiceImpl.class);
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private UserPoolFormSupport userPoolFormSupport;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private XhyCompanyPoolMapper companyPoolMapper;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public void updateById(XhyUser user) {
        String gender = user.getGender();
        if (CommonUtil.isNotBlank(gender) && !NumberUtil.isNumber(gender)) {
            gender = GenderEnum.getByDesc(gender);
        }
        user.setGender(CommonUtil.isBlank(gender) ? null : gender);
        user.setUpdateTime(new Date());
        userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUser(XhyUser user) {
        user.setCreateTime(new Date());
        user.setGender(StringUtils.isBlank(user.getGender()) ? null : user.getGender());
        user.setUpdateTime(new Date());
        userMapper.insertSelective(user);
        if (StringUtils.isBlank(user.getPassword())) {
            userPoolFormSupport.initUserPassword(user.getShId(), user.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUserWithFieldAnswer(Integer shId, XhyUser user) {
        insertUser(user);
        userPoolFormSupport.saveUserFormAnswer(shId, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteById(Long userId) {
        if (userId == null) {
            return;
        }
        // 主键查询走当前写事务，避免刚写入的用户在从库上还查不到协会。
        XhyUser user = userMapper.selectByPrimaryKey(userId);
        userMapper.logicDeleteById(userId);
        if (user == null || user.getShId() == null) {
            return;
        }
        // 同步通知培训域软删学员。监听在本事务内执行，用户和学员一起提交或一起回滚。
        eventPublisher.publishEvent(new UserDeletedEvent(user.getShId(), userId));
    }

    @Override
    public void batchInsert(List<XhyUser> addUsers) {
        if (CollUtil.isEmpty(addUsers)) {
            return;
        }
        addUsers.forEach(e -> e.setCreateTime(new Date()));
        // 导入/批量补录等走这里：写入前统一带协会配置的个人初始密码（已有密码不覆盖）
        userPoolFormSupport.fillDefaultUserPassword(addUsers);
        userMapper.batchInsertSelectiveWithoutGeneratedKeys(addUsers);
    }

    @Override
    public void batchUpdate(List<XhyUser> updateUsers) {
        if (CollUtil.isEmpty(updateUsers)) {
            return;
        }
        updateUsers.forEach(e -> e.setUpdateTime(new Date()));
        userMapper.batchUpdateSelective(updateUsers);
    }

    @Override
    public void updateMobilePrivate(Integer shId, Long userId, Integer mobilePrivate) {
        // 租户条件下推 SQL：A 协会不能按 userId 改 B 协会用户的手机号展示开关
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andEqualTo("id", userId).andEqualTo("shId", shId);
        XhyUser record = new XhyUser();
        record.setMobilePrivate(mobilePrivate);
        userMapper.updateByExampleSelective(record, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInitPwd(Integer shId, String pwd) {
        userPoolFormSupport.updateInitPwd(shId, pwd);
    }

    @Override
    public void resetPwd(Long userId, String pwd) {
        XhyUser exist = userMapper.selectByPrimaryKey(userId);
        if (exist == null || !Objects.equals(exist.getShId(), AuthContext.current().requireShId())) {
            throw new NoAuthorityException();
        }
        XhyUser updateItem = new XhyUser();
        updateItem.setId(userId);
        updateItem.setPassword(AESUtil.aesEncrypt(pwd));
        updateItem.setUpdateTime(new Date());
        userMapper.updateByPrimaryKeySelective(updateItem);
    }

    @Override
    public void checkMobileWithId(Integer shId, String mobile, Long excludeUserId) {
        ZPExample example = new ZPExample(XhyUser.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("mobile", mobile).andEqualTo("deleted", 0);
        if (excludeUserId != null) {
            criteria.andNotEqualTo("id", excludeUserId);
        }
        XhyUser user = userMapper.selectByExampleLimitOne(example);
        if (user != null) {
            throw new ValidateException("提交失败，手机号码已被占用！姓名：{}，单位名称：{}", user.getUsername(), user.getCompanyName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWithFields(Integer shId, XhyUser user) {
        userPoolFormSupport.saveUserFormAnswer(shId, user);
        updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAvatar(Integer shId, Long userId, String avatarUrl) {
        XhyUser user = new XhyUser();
        user.setId(userId);
        user.setOwnAvatar(avatarUrl);
        user.setUpdateTime(new Date());
        updateWithFields(shId, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateIdPhoto(Integer shId, Long userId, String idPhoto) {
        XhyUser user = new XhyUser();
        user.setId(userId);
        user.setIdPhoto(idPhoto);
        updateWithFields(shId, user);
    }

    @Override
    public void authCompanyEmployee(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andEqualTo("id", userId).andEqualTo("shId", shId);
        XhyUser user = new XhyUser();
        user.setAuthStatus(true);
        user.setUpdateTime(new Date());
        userMapper.updateByExampleSelective(user, example);
    }

    @Override
    public void batchAuthCompanyEmployee(Integer shId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andIn("id", userIds).andEqualTo("shId", shId);
        XhyUser user = new XhyUser();
        user.setAuthStatus(true);
        user.setUpdateTime(new Date());
        userMapper.updateByExampleSelective(user, example);
    }

    @Override
    public void deleteCompanyEmployee(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andEqualTo("id", userId).andEqualTo("shId", shId);
        XhyUser user = new XhyUser();
        user.setCompanyId(0L);
        user.setAuthStatus(false);
        user.setUpdateTime(new Date());
        userMapper.updateByExampleSelective(user, example);
    }

    @Override
    public void updateDelegateBirthdayLunar(Integer shId, Long userId, Integer isLunarCalendar) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andEqualTo("id", userId).andEqualTo("shId", shId);
        XhyUser user = new XhyUser();
        user.setIsLunarCalendar(isLunarCalendar);
        user.setUpdateTime(new Date());
        userMapper.updateByExampleSelective(user, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyUser createUserByAuthMobile(Integer shId, String phoneNumber) {
        XhyUser user = new XhyUser();
        user.setId(SequenceUtils.getLongSequence());
        user.setShId(shId);
        user.setMobile(phoneNumber);
        user.setMemberId(0L);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        userMapper.insertSelective(user);
        // MMS 首次短信登录建的号同样带协会个人初始密码（未配置则不动）
        userPoolFormSupport.initUserPassword(shId, user.getId());
        userPoolFormSupport.createUserPoolAnswerForMobile(shId, user.getId(), phoneNumber);
        return user;
    }

    @Override
    public void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus) {
        XhyUser update = new XhyUser();
        update.setId(userId);
        update.setShId(shId);
        update.setCompanyName(companyName);
        XhyUser old = userQueryService.getById(userId);
        if (old != null) {
            update.setCompanyId(old.getCompanyId());
        }
        bindUserCompany(update, authStatus);
    }

    @Override
    public void bindingCompany(XhyUser user, boolean authStatus) {
        bindUserCompany(user, authStatus);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getUserFields(Integer shId, Long userId, boolean onlyShow) {
        return userPoolFormSupport.getUserFields(shId, userId, onlyShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyUser updatePersonInfo(UserFormDto user, String op, boolean checkName, boolean authStatus) {
        Long id = user.getUserId();
        String mobile = user.getMobile();
        String idCard = user.getIdCard();
        Integer shId = user.getShId();
        // 请求里显式带的单位（单位员工列表加人时由入口传入）：要在覆盖实体前取出来，
        // 作为"绑到这个单位"的依据；没带则按填报的单位名称判断是否换绑
        Long requestCompanyId = user.getCompanyId();
        transRegion(user);
        if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(mobile) && StringUtils.isBlank(idCard)) {
            throw new ValidateException("手机号/身份证不能为空");
        }
        XhyUser exist = getByUniqueFlag(shId, user, id, op);
        if (exist == null) {
            exist = new XhyUser();
            id = SequenceUtils.getLongSequence();
            BeanUtils.copyProperties(user, exist);
            exist.setId(id);
            exist.setShId(shId);
            insertUser(exist);
        } else {
            AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()), "提交失败，姓名与系统已存在用户不一致！");
            id = exist.getId();
            BeanUtil.copyProperties(user, exist, CopyOptions.create().setIgnoreNullValue(true));
            exist.setId(id);
            updateById(exist);
        }
        // 请求显式指定了单位就按单位 id 绑定；否则每次更新单位名称都要重新判断是否换绑 companyId
        exist.setShId(shId);
        bindUserCompany(exist, requestCompanyId, authStatus);
        user.setUserId(id);
        userPoolFormSupport.savePersonFormAnswer(shId, id, user);
        return exist;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyUser> batchUpdatePersonInfo(Integer shId, List<UserFormDto> users, String op, boolean checkName, boolean authStatus) {
        if (CollUtil.isEmpty(users)) {
            return Collections.emptyList();
        }
        Set<String> seenMobile = new HashSet<>();
        Set<String> seenIdCard = new HashSet<>();
        for (UserFormDto user : users) {
            user.setShId(shId);
            transRegion(user);
            if (!op.equals(OpEnum.SYSTEM_ADMIN.getCode()) && StringUtils.isBlank(user.getMobile()) && StringUtils.isBlank(user.getIdCard())) {
                throw new ValidateException("手机号/身份证不能为空");
            }
            if (StringUtils.isNotBlank(user.getMobile()) && !seenMobile.add(user.getMobile())) {
                throw new ValidateException("保存失败，数据中存在重复手机号：" + user.getMobile());
            }
            if (StringUtils.isNotBlank(user.getIdCard()) && !seenIdCard.add(user.getIdCard())) {
                throw new ValidateException("保存失败，数据中存在重复身份证：" + user.getIdCard());
            }
        }
        PersonUpdatePrefetch prefetch = buildPersonUpdatePrefetch(shId, users);
        List<XhyUser> results = new ArrayList<>(users.size());
        List<XhyUser> toInsert = new ArrayList<>();
        List<XhyUser> toUpdate = new ArrayList<>();
        Date now = new Date();
        List<String> companyNames = users.stream().map(UserFormDto::getCompanyName).distinct().collect(Collectors.toList());
        Map<String, Long> companyNameIdMap = getIdMapByCompanyNames(shId, companyNames);
        for (UserFormDto user : users) {
            XhyUser exist = resolveExistForBatchRow(shId, user, op, prefetch.canonicalByUserId, prefetch.byMobile, prefetch.byIdCard);
            if (exist == null) {
                Long id = SequenceUtils.getLongSequence();
                XhyUser nu = new XhyUser();
                BeanUtils.copyProperties(user, nu);
                nu.setId(id);
                nu.setShId(shId);
                nu.setCompanyId(companyNameIdMap.get(user.getCompanyName()));
                nu.setAuthStatus(authStatus);
                nu.setGender(StringUtils.isBlank(nu.getGender()) ? null : nu.getGender());
                nu.setCreateTime(now);
                nu.setUpdateTime(now);
                user.setUserId(id);
                toInsert.add(nu);
                results.add(nu);
            } else {
                AssertUtils.error(checkName && StringUtils.isNotBlank(exist.getUsername()) && !exist.getUsername().equals(user.getUsername()), "提交失败，姓名与系统已存在用户不一致！");
                Long id = exist.getId();
                BeanUtil.copyProperties(user, exist, CopyOptions.create().setIgnoreNullValue(true));
                exist.setId(id);
                user.setUserId(id);
                toUpdate.add(exist);
                results.add(exist);
                if (exist.getCompanyId() == null || exist.getCompanyId() == 0) {
                    Long companyId = companyNameIdMap.containsKey(exist.getCompanyName()) ? companyNameIdMap.get(exist.getCompanyName()) : resolveCompanyId(shId, exist.getCompanyName());
                    applyCompanyId(exist, companyId, authStatus);
                }
            }
        }
        if (!toInsert.isEmpty()) {
            batchInsert(toInsert);
        }
        if (!toUpdate.isEmpty()) {
            batchUpdate(toUpdate);
        }
        userPoolFormSupport.batchUpsertUserFormAnswers(shId, users, results);
        return results;
    }

    @Override
    public UserFormDto getUserDetailWithFormAnswer(Long userId) {
        return userPoolFormSupport.getUserDetailWithFormAnswer(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(Integer shId, List<UserFormDto> newUser) {
        if (CollUtil.isEmpty(newUser)) {
            return;
        }
        Date now = new Date();
        List<XhyUser> userList = newUser.stream().map(e -> {
            XhyUser user = new XhyUser();
            BeanUtils.copyProperties(e, user);
            user.setShId(shId);
            user.setId(e.getUserId() == null ? SequenceUtils.getLongSequence() : e.getUserId());
            e.setUserId(user.getId());
            user.setAuthStatus(true);
            user.setCreateTime(now);
            user.setUpdateTime(now);
            return user;
        }).collect(Collectors.toList());
        batchInsert(userList);
        userPoolFormSupport.batchInsertUserFormAnswers(shId, newUser);
    }

    @Override
    public void batchUpdate(Integer shId, List<UserFormDto> updatedUser) {
        if (updatedUser.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<XhyUser> userList = updatedUser.stream().map(e -> {
            XhyUser user = new XhyUser();
            e.fillPropertyValues();
            BeanUtils.copyProperties(e, user);
            user.setShId(shId);
            user.setAuthStatus(true);
            user.setUpdateTime(now);
            user.setId(e.getUserId());
            return user;
        }).collect(Collectors.toList());
        batchUpdate(userList);
        userPoolFormSupport.batchUpdateUserFormAnswers(shId, updatedUser);
    }

    @Override
    public Boolean needImprove(Integer shId, Long userId) {
        return userPoolFormSupport.needImprove(shId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyUser insertUser(Integer shId, UserFormDto userInfo) {
        XhyUser user = new XhyUser();
        BeanUtils.copyProperties(userInfo, user);
        user.setShId(shId);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        user.setId(SequenceUtils.getLongSequence());
        userMapper.insertSelective(user);
        if (StringUtils.isBlank(user.getPassword())) {
            userPoolFormSupport.initUserPassword(shId, user.getId());
        }
        userPoolFormSupport.saveUserFormAnswerFromDto(shId, user.getId(), userInfo);
        userInfo.setUserId(user.getId());
        bindUserCompany(user, false);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fillMissingUserInfo(Integer shId, Long userId, UserFormDto userInfo) {
        if (userId == null || userId <= 0 || userInfo == null) {
            return;
        }
        XhyUser exist = userQueryService.getById(userId);
        if (exist == null || !Objects.equals(exist.getShId(), shId)) {
            // 补空是报名的附带动作，取不到账号就跳过，不能反过来把报名主流程打断
            log.warn("补空个人信息时未取到用户，跳过：shId={}, userId={}", shId, userId);
            return;
        }
        XhyUser update = buildFillMissingUpdate(exist, userInfo);
        if (update != null) {
            update.setId(userId);
            update.setUpdateTime(new Date());
            userMapper.updateByPrimaryKeySelective(update);
        }
        // 用户池表单答案同样只补空：已有非空答案的字段不参与写入，merge 后原值保持不变
        userPoolFormSupport.saveUserFormAnswerFillMissing(shId, userId, userInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fillMissingUserInfoBatch(Integer shId, List<UserFormDto> userInfos) {
        if (CollUtil.isEmpty(userInfos)) {
            return;
        }
        // 同一个用户在一批里可能重复出现，按 userId 去重，后出现的以第一次为准
        Map<Long, UserFormDto> userInfoMap = new HashMap<>(userInfos.size());
        for (UserFormDto userInfo : userInfos) {
            if (userInfo == null || userInfo.getUserId() == null || userInfo.getUserId() <= 0) {
                continue;
            }
            userInfoMap.putIfAbsent(userInfo.getUserId(), userInfo);
        }
        if (userInfoMap.isEmpty()) {
            return;
        }
        List<XhyUser> users = userQueryService.getListByIds(new ArrayList<>(userInfoMap.keySet()));
        if (CollUtil.isEmpty(users)) {
            return;
        }
        Date now = new Date();
        List<XhyUser> updates = new ArrayList<>(users.size());
        List<UserFormDto> fillAnswers = new ArrayList<>(users.size());
        for (XhyUser exist : users) {
            if (exist == null || !Objects.equals(exist.getShId(), shId)) {
                continue;
            }
            UserFormDto userInfo = userInfoMap.get(exist.getId());
            if (userInfo == null) {
                continue;
            }
            XhyUser update = buildFillMissingUpdate(exist, userInfo);
            if (update != null) {
                update.setId(exist.getId());
                update.setUpdateTime(now);
                updates.add(update);
                fillAnswers.add(userInfo);
            }
        }
        if (!updates.isEmpty()) {
            userMapper.batchUpdateSelective(updates);
        }
        if (!fillAnswers.isEmpty()) {
            userPoolFormSupport.saveUserFormAnswerFillMissingBatch(shId, fillAnswers);
        }
    }

    /**
     * 构造「只补空」的用户更新对象；没有可补字段时返回 null。
     */
    private XhyUser buildFillMissingUpdate(XhyUser exist, UserFormDto userInfo) {
        Map<String, Object> existValues = BeanUtil.beanToMap(exist, false, true);
        // 换一个「只保留可补字段」的更新对象：库里已有值的字段在拷贝阶段就被丢掉，
        // 选择性更新会跳过 null，等于只写空字段
        boolean[] hasFill = {false};
        XhyUser update = new XhyUser();
        BeanUtil.copyProperties(userInfo, update, 
        // 这四个都是 xhy_user 的真实列，且不能被报名数据覆盖：
        // shId 是租户、companyId/authStatus 是单位归属（报名不该换绑），
        // mobile 是账号识别键（报名填写的可能与档案不一致，补进去会把档案改错）
        // 单个字段类型对不上就跳过该字段：补档案是附带动作，不能因为一个字段把报名主流程打挂
        CopyOptions.create().setIgnoreProperties("shId", "mobile", "companyId", "authStatus").setIgnoreNullValue(true).setIgnoreError(true).setFieldValueEditor((name, value) -> {
            // 只补空：库里该字段已有值，就不把本次提交的值带过去
            if (hasValue(existValues.get(name))) {
                return null;
            }
            hasFill[0] = true;
            return value;
        }));
        if (!hasFill[0]) {
            return null;
        }
        // 性别与「编辑用户资料」同口径：允许传中文描述，落库前统一转成字典值
        String gender = update.getGender();
        if (CommonUtil.isNotBlank(gender) && !NumberUtil.isNumber(gender)) {
            gender = GenderEnum.getByDesc(gender);
        }
        update.setGender(CommonUtil.isBlank(gender) ? null : gender);
        return update;
    }

    /**
     * 字符串空串按「没有值」处理：库里存的是 "" 时允许补
     */
    private boolean hasValue(Object value) {
        return value != null && !(value instanceof CharSequence && StringUtils.isBlank((CharSequence) value));
    }

    private void bindUserCompany(XhyUser user, Boolean authStatus) {
        applyCompanyId(user, resolveCompanyId(user.getShId(), user.getCompanyName()), authStatus);
        userMapper.updateByPrimaryKeySelective(user);
    }

    /**
     * 绑定单位：请求带了单位 id 时以 id 为准，否则按填报的单位名称匹配。
     * <p>
     * 从单位的员工列表「添加员工」进来时，单位由入口上下文给出，用户即使不填单位名称也要能加进去，
     * 并且直接成为该单位员工；常规编辑（没带单位 id）仍按名称判断是否换绑。
     *
     * @param requestCompanyId 请求里显式带的单位 id
     */
    private void bindUserCompany(XhyUser user, Long requestCompanyId, Boolean authStatus) {
        if (requestCompanyId != null && requestCompanyId > 0) {
            XhyCompany company = getExistById(user.getShId(), requestCompanyId);
            AssertUtils.error(company == null, "单位不存在或已删除，请刷新后重试！");
            // 单位与认证状态都由入口决定 —— 新增时 companyId 已随请求复制进实体，
            // 不能交给 applyCompanyId 的"值变了才更新"判断，否则同单位时认证状态不会被置上
            user.setCompanyId(company.getId());
            user.setAuthStatus(Boolean.TRUE.equals(authStatus));
        } else {
            applyCompanyId(user, resolveCompanyId(user.getShId(), user.getCompanyName()), authStatus);
        }
        userMapper.updateByPrimaryKeySelective(user);
    }

    /**
     * 按 id 取单位，校验租户与软删，避免脏 companyId 把用户绑到别的协会的单位上。
     */
    private XhyCompany getExistById(Integer shId, Long companyId) {
        if (shId == null || companyId == null || companyId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("id", companyId).andEqualTo("deleted", 0);
        return companyPoolMapper.selectByExampleLimitOne(example);
    }

    private Long resolveCompanyId(Integer shId, String companyName) {
        if (StringUtils.isBlank(companyName)) {
            return null;
        }
        XhyCompany company = getExistByCompanyName(shId, companyName);
        return company == null ? null : company.getId();
    }

    private void applyCompanyId(XhyUser user, Long companyId, boolean authStatus) {
        if (companyId == null) {
            user.setCompanyId(0L);
            user.setAuthStatus(false);
        } else if (!Objects.equals(user.getCompanyId(), companyId)) {
            user.setCompanyId(companyId);
            user.setAuthStatus(authStatus);
        }
    }

    @Override
    public XhyUser getByUniqueFlag(Integer shId, UserFormDto user, Long id, String op) {
        XhyUser exist = null;
        if (id != null) {
            exist = userQueryService.getById(id);
            if (exist == null || exist.getId() == null) {
                throw new ValidateException("参数错误，未找到用户信息！");
            }
        }
        FormFieldBo mobileField = null;
        if (user.getFormAnswers() != null) {
            mobileField = user.getFormAnswers().stream().filter(e -> Objects.equals(e.getFieldProperty(), StaticFieldPool.MOBILE.getFieldProperty())).findAny().orElse(null);
        }
        if (StringUtils.isNotBlank(user.getMobile())) {
            XhyUser existMobile = userQueryService.getOneByMobileWithoutMemberInfo(shId, user.getMobile());
            if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(), exist.getId())) {
                throw new ValidateException("保存失败，用户手机号已存在");
            }
            if (exist == null) {
                exist = existMobile;
            }
        }
        if (StringUtils.isNotBlank(user.getIdCard())) {
            XhyUser existIdCard = getOneByIdCardWithMemberInfo(shId, user.getIdCard());
            if (existIdCard == null) {
                return exist;
            }
            if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile())) {
                throw new ValidateException("请输入手机号码！");
            }
            String msg = String.format("提交失败！经检测系统已有信息：%s（手机号：%s， 身份证：%s），如为您本人信息，请使用%s重新登录，或联系秘书处更正信息！", existIdCard.getUsername(), MobileCoverUtil.coverMobile(existIdCard.getMobile()), MobileCoverUtil.coverIdCard(existIdCard.getIdCard()), MobileCoverUtil.coverMobile(existIdCard.getMobile()));
            if (OpEnum.SYSTEM_ADMIN.getCode().equals(op)) {
                msg = String.format("提交失败！经检测系统已有信息：%s（手机号：%s， 身份证：%s），请先前往修正数据！", existIdCard.getUsername(), existIdCard.getMobile(), existIdCard.getIdCard());
            } else if (OpEnum.COMPANY_ADMIN.getCode().equals(op)) {
                msg = String.format("提交失败！数据与系统已有信息冲突：%s（手机号：%s， 身份证：%s），请联系秘书处！", existIdCard.getUsername(), MobileCoverUtil.coverMobile(existIdCard.getMobile()), MobileCoverUtil.coverIdCard(existIdCard.getIdCard()));
            }
            if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !existIdCard.getMobile().equals(user.getMobile())) {
                throw new ValidateException(msg);
            }
            if (exist == null) {
                return existIdCard;
            }
            if (!Objects.equals(existIdCard.getId(), exist.getId())) {
                throw new ValidateException(msg);
            }
        }
        return exist;
    }

    private XhyUser getOneByIdCardWithMemberInfo(Integer shId, String idCard) {
        return userQueryService.getOneByIdCard(shId, idCard);
    }

    private XhyUser resolveExistForBatchRow(Integer shId, UserFormDto user, String op, Map<Long, XhyUser> canonicalByUserId, Map<String, XhyUser> byMobile, Map<String, XhyUser> byIdCard) {
        Long id = user.getUserId();
        XhyUser exist = null;
        if (id != null) {
            exist = canonicalByUserId.get(id);
            if (exist == null || exist.getId() == null) {
                throw new ValidateException("参数错误，未找到用户信息！");
            }
        }
        FormFieldBo mobileField = null;
        if (user.getFormAnswers() != null) {
            mobileField = user.getFormAnswers().stream().filter(e -> Objects.equals(e.getFieldProperty(), StaticFieldPool.MOBILE.getFieldProperty())).findAny().orElse(null);
        }
        if (StringUtils.isNotBlank(user.getMobile())) {
            XhyUser existMobile = byMobile.get(user.getMobile());
            if (existMobile != null && exist != null && !Objects.equals(existMobile.getId(), exist.getId())) {
                throw new ValidateException("保存失败，用户手机号已存在");
            }
            if (exist == null) {
                exist = existMobile;
            }
        }
        if (StringUtils.isNotBlank(user.getIdCard())) {
            XhyUser existIdCard = byIdCard.get(user.getIdCard());
            if (existIdCard == null) {
                return exist;
            }
            if (mobileField != null && StringUtils.isBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile())) {
                throw new ValidateException("请输入手机号码！");
            }
            String msg = String.format("提交失败！经检测系统已有信息：%s（手机号：%s， 身份证：%s），如为您本人信息，请使用%s重新登录，或联系秘书处更正信息！", existIdCard.getUsername(), MobileCoverUtil.coverMobile(existIdCard.getMobile()), MobileCoverUtil.coverIdCard(existIdCard.getIdCard()), MobileCoverUtil.coverMobile(existIdCard.getMobile()));
            if (OpEnum.SYSTEM_ADMIN.getCode().equals(op)) {
                msg = String.format("提交失败！经检测系统已有信息：%s（手机号：%s， 身份证：%s），请先前往修正数据！", existIdCard.getUsername(), existIdCard.getMobile(), existIdCard.getIdCard());
            } else if (OpEnum.COMPANY_ADMIN.getCode().equals(op)) {
                msg = String.format("提交失败！数据与系统已有信息冲突：%s（手机号：%s， 身份证：%s），请联系秘书处！", existIdCard.getUsername(), MobileCoverUtil.coverMobile(existIdCard.getMobile()), MobileCoverUtil.coverIdCard(existIdCard.getIdCard()));
            }
            if (StringUtils.isNotBlank(user.getMobile()) && StringUtils.isNotBlank(existIdCard.getMobile()) && !existIdCard.getMobile().equals(user.getMobile())) {
                throw new ValidateException(msg);
            }
            if (exist == null) {
                return existIdCard;
            }
            if (!Objects.equals(existIdCard.getId(), exist.getId())) {
                throw new ValidateException(msg);
            }
        }
        return exist;
    }

    private PersonUpdatePrefetch buildPersonUpdatePrefetch(Integer shId, List<UserFormDto> users) {
        List<Long> idList = users.stream().map(UserFormDto::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> mobileList = users.stream().map(UserFormDto::getMobile).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        List<String> idCardList = users.stream().map(UserFormDto::getIdCard).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> canonical = new HashMap<>();
        if (CollUtil.isNotEmpty(idList)) {
            List<XhyUser> userList = userQueryService.getListByIds(idList);
            for (XhyUser u : userList) {
                canonical.put(u.getId(), u);
            }
        }
        List<XhyUser> mobileRows = Collections.emptyList();
        if (CollUtil.isNotEmpty(mobileList)) {
            mobileRows = userQueryService.getListByMobiles(shId, mobileList);
            for (XhyUser u : mobileRows) {
                canonical.putIfAbsent(u.getId(), u);
            }
        }
        List<XhyUser> idCardRows = Collections.emptyList();
        if (CollUtil.isNotEmpty(idCardList)) {
            idCardRows = new ArrayList<>(userQueryService.getByIdCards(shId, idCardList).values());
            for (XhyUser u : idCardRows) {
                canonical.putIfAbsent(u.getId(), u);
            }
        }
        Map<String, XhyUser> byMobile = new HashMap<>();
        for (XhyUser row : mobileRows) {
            byMobile.put(row.getMobile(), canonical.get(row.getId()));
        }
        Map<String, XhyUser> byIdCard = new HashMap<>();
        for (XhyUser row : idCardRows) {
            byIdCard.put(row.getIdCard(), canonical.get(row.getId()));
        }
        return new PersonUpdatePrefetch(canonical, byMobile, byIdCard);
    }

    private void transRegion(UserFormDto userDto) {
        if (StringUtils.isNotBlank(userDto.getUserRegion()) && userDto.getUserRegion().contains(",")) {
            userDto.setUserRegion(RegionCache.getCodeByFullName(userDto.getUserRegion()));
        }
        if (StringUtils.isNotBlank(userDto.getNativeCode()) && userDto.getNativeCode().contains(",")) {
            userDto.setUserRegion(RegionCache.getCodeByFullName(userDto.getNativeCode()));
        }
    }

    private XhyCompany getExistByCompanyName(Integer shId, String companyName) {
        if (shId == null || StringUtils.isBlank(companyName)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("companyName", companyName).andEqualTo("deleted", 0);
        return companyPoolMapper.selectByExampleLimitOne(example);
    }

    private Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNames) {
        if (CollUtil.isEmpty(companyNames)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyCompany.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("companyName", companyNames);
        return companyPoolMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyCompany::getCompanyName, XhyCompany::getId, (a, b) -> a));
    }


    private static final class PersonUpdatePrefetch {
        private final Map<Long, XhyUser> canonicalByUserId;
        private final Map<String, XhyUser> byMobile;
        private final Map<String, XhyUser> byIdCard;

        private PersonUpdatePrefetch(Map<Long, XhyUser> canonicalByUserId, Map<String, XhyUser> byMobile, Map<String, XhyUser> byIdCard) {
            this.canonicalByUserId = canonicalByUserId;
            this.byMobile = byMobile;
            this.byIdCard = byIdCard;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void associateUser(Integer shId, Long userId, String companyName) {
        XhyUser theUser = userQueryService.getById(userId);
        if (theUser == null) {
            throw new ValidateException("用户信息异常！");
        }
        XhyCompany exist = getExistByCompanyName(shId, companyName);
        if (exist == null) {
            throw new ValidateException("关联单位不存在！");
        }
        XhyUser user = new XhyUser();
        user.setId(userId);
        user.setCompanyId(exist.getId());
        user.setAuthStatus(true);
        if (StringUtils.isBlank(theUser.getCompanyName())) {
            user.setCompanyName(companyName);
        }
        userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markReception(Integer shId, Long userId, Long companyId) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.createCriteria().andEqualTo("companyId", companyId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhyUser clearReception = new XhyUser();
        clearReception.setReception(false);
        userMapper.updateByExampleSelective(clearReception, example);
        if (userId != null) {
            userMapper.updateById(userId, "reception", true);
        }
    }
}
