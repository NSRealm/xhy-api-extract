package com.shy.open.thirdPlatform.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyActivityRoundInfoMapper;
import com.shy.db.dao.XhyActivityRoundTableMapper;
import com.shy.db.dao.XhyActivityRoundTableUserMapper;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.open.thirdPlatform.dto.*;
import com.shy.open.thirdPlatform.dto.activity.ActivityBaseInfo;
import com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto;
import com.shy.open.thirdPlatform.dto.activity.ParticipantInfo;
import com.shy.open.thirdPlatform.dto.activity.TableInfo;
import com.shy.open.thirdPlatform.service.OpenThirdService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OpenThirdServiceImpl implements OpenThirdService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenThirdServiceImpl.class);
    @Autowired
    private MemberUserService MemberUserService;
    private final OpenAccountService openAccountService;
    private final ActivityService activityService;
    private final SignUpUserService signUpUserService;
    private final SignUpInfoService signUpInfoService;
    private final UserService userService;
    private final XhyActivityRoundInfoMapper roundInfoMapper;
    private final XhyActivityRoundTableMapper roundTableMapper;
    private final XhyActivityRoundTableUserMapper roundTableUserMapper;
    private final ActivityAgendaService activityAgendaService;
    private final FormService formService;
    private final RedisUtil redisUtil;
    private final CertService certService;
    private final COSClientUtils cosClientUtils;
    private final XhyActivityRaceRoundService activityRaceRoundService;

    public OpenThirdServiceImpl(OpenAccountService openAccountService, ActivityService activityService, SignUpUserService signUpUserService, SignUpInfoService signUpInfoService, UserService userService, XhyActivityRoundInfoMapper roundInfoMapper, XhyActivityRoundTableMapper roundTableMapper, XhyActivityRoundTableUserMapper roundTableUserMapper, ActivityAgendaService activityAgendaService, FormService formService, RedisUtil redisUtil, CertService certService, COSClientUtils cosClientUtils, XhyActivityRaceRoundService activityRaceRoundService) {
        this.openAccountService = openAccountService;
        this.activityService = activityService;
        this.signUpUserService = signUpUserService;
        this.signUpInfoService = signUpInfoService;
        this.userService = userService;
        this.roundInfoMapper = roundInfoMapper;
        this.roundTableMapper = roundTableMapper;
        this.roundTableUserMapper = roundTableUserMapper;
        this.activityAgendaService = activityAgendaService;
        this.formService = formService;
        this.redisUtil = redisUtil;
        this.certService = certService;
        this.cosClientUtils = cosClientUtils;
        this.activityRaceRoundService = activityRaceRoundService;
    }

    @Override
    public Long certUpload(CertAwardDto certDto, String appId, String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        log.info("=======开放接口上传证书参数：{}", certDto);
        List<PermitResult> permitResultList = certDto.getCertInfos();
        AssertUtils.error(CollUtil.isEmpty(permitResultList), "证书字段信息不能为空!");
        // 查询该证书的字段
        Integer certId = certDto.getCertId();
        AssertUtils.error(certId == null, "证书id不能为空!");
        CertWithFields permitDto = certService.getPermitList(certId, false);
        AssertUtils.error(permitDto == null, "未找到证书字段!");
        AssertUtils.error(!shIds.contains(permitDto.getShId()), "无访问权限 -414");
        List<FormFieldBo> theCertPermitList = permitDto.getFields();
        // 取出shId
        Integer shId = permitDto.getShId();
        // 制作证书字段id映射字段
        Map<Long, FormFieldBo> permitFieldIdMapField = theCertPermitList.stream().collect(Collectors.toMap(FormFieldBo::getId, e -> e));
        // 身份证号码
        String theIdCardValue = "";
        String mobile = "";
        // 构建该证书的字段值列表
        List<FormFieldBo> resultList = new ArrayList<>();
        for (PermitResult eachResult : permitResultList) {
            // 取出对应字段
            FormFieldBo thePermit = permitFieldIdMapField.get(eachResult.getId());
            if (thePermit == null) {
                continue;
            }
            // 赋值身份证号码
            if ("身份证号".equals(thePermit.getFieldName()) && "idCard".equals(thePermit.getFieldProperty())) {
                theIdCardValue = eachResult.getValue();
            }
            // 赋值身份证号码
            if ("手机号码".equals(thePermit.getFieldName()) && "mobile".equals(thePermit.getFieldProperty())) {
                mobile = eachResult.getValue();
            }
            // 根据传入的result构建证书字段结果列表
            // 设置字段结果属性
            String answer = eachResult.getValue();
            // 判断是否是图片类型 如果是图片资源需要先将图片资源上传到cos上再赋值
            if (Objects.equals(thePermit.getParamType(), FormFieldTypeEnum.IMG_UPLOAD.getCode()) && StringUtils.isNotBlank(answer)) {
                byte[] bytes = Base64.decode(answer);
                answer = cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.CERT);
            }
            thePermit.setAnswerItems(Collections.singletonList(new FormAnswerItem(answer)));
            // 设置等级属性
            resultList.add(thePermit);
        }
        // 构建证书实体
        MemberCertDto memberCertDto = new MemberCertDto();
        memberCertDto.setCertId(certId);
        // 根据手机号码查询用户
        if (StringUtils.isNotBlank(mobile)) {
            XhyUser user = MemberUserService.getOneByMobile(shId, theIdCardValue);
            if (user != null) {
                memberCertDto.setUserId(user.getId());
                memberCertDto.setCompanyId(user.getCompanyId());
                memberCertDto.setUploadUser(user.getId());
            }
        }
        // 根据身份证号码查询用户
        if (memberCertDto.getUserId() == null && StringUtils.isNotBlank(theIdCardValue)) {
            XhyUser user = userService.getOneByIdCard(shId, theIdCardValue);
            if (user != null) {
                memberCertDto.setUserId(user.getId());
                memberCertDto.setCompanyId(user.getCompanyId());
                memberCertDto.setUploadUser(user.getId());
            }
        }
        memberCertDto.setShId(shId);
        memberCertDto.setApplyStatus(0);
        memberCertDto.setGenCertNo(false);
        memberCertDto.setAnswers(resultList);
        try {
            ZpMemberCert memberCert = certService.createMemberCert(memberCertDto, true);
            return memberCert.getId();
        } catch (IllegalAccessException e) {
            log.error(e.getMessage(), e);
            throw new ValidateException(456, "证书生成失败！");
        }
    }

    @Override
    public ActivityBaseInfo getActivityDetail(Integer activityId, String appId, String secret) {
        openAccountService.check(appId, secret);
        XhyActivity activity = activityService.getById(activityId);
        if (activity == null) {
            throw new ValidateException("未找到该活动信息！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(activity.getShId(), activityId.longValue());
        ActivityBaseInfo activityBaseInfo = new ActivityBaseInfo();
        activityBaseInfo.setActivityId(activityId);
        activityBaseInfo.setTitle(activity.getTitle());
        activityBaseInfo.setActivityStartTime(activity.getActivityStartTime());
        activityBaseInfo.setActivityEndTime(activity.getActivityEndTime());
        activityBaseInfo.setRegistrationStartTime(signUpInfo == null ? null : signUpInfo.getStartTime());
        activityBaseInfo.setRegistrationEndTime(signUpInfo == null ? null : signUpInfo.getEndTime());
        return activityBaseInfo;
    }

    @Override
    public Map<String, Object> getActivitySignUpUsers(Integer activityId, Long groupId, String appId, String secret) {
        openAccountService.check(appId, secret);
        XhyActivity activity = activityService.getById(activityId);
        if (activity == null) {
            throw new ValidateException("未找到该活动信息！");
        }
        Integer shId = activity.getShId();
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        Map<String, Object> resultMap = new HashMap<>(2);
        // 根据报名信息和分组id查询报名用户
        List<XhySignUpUser> signUpUserList = signUpUserService.getRegisteredList(shId, signUpInfo.getId(), groupId);
        if (signUpUserList == null || signUpUserList.isEmpty()) {
            return resultMap;
        }
        List<Long> userIds = signUpUserList.stream().map(XhySignUpUser::getUserId).distinct().collect(Collectors.toList());
        // 获取用户信息
        Map<Long, XhyUser> userIdMapUser = MemberUserService.getByIds(userIds);
        // 获取用户报名表单字段制作用户id映射团体名称
        Map<Long, String> userIdMapTeamName = getUserIdMapTeamName(shId, signUpInfo.getFormId());
        // 制作结果集
        List<UserInfo> resultList = new ArrayList<>();
        for (XhySignUpUser eachSignUpUser : signUpUserList) {
            XhyUser theUser = userIdMapUser.getOrDefault(eachSignUpUser.getUserId(), null);
            if (theUser == null) {
                continue;
            }
            UserInfo userBaseInfo = new UserInfo();
            BaseInfo baseInfo = new BaseInfo();
            baseInfo.setUserId(theUser.getId());
            baseInfo.setUsername(theUser.getUsername());
            userBaseInfo.setBaseInfo(baseInfo);
            RegisterInfo registerInfo = new RegisterInfo();
            registerInfo.setRegisterTime(eachSignUpUser.getRegistrationTime());
            // 设置团体名称
            registerInfo.setTeamName(userIdMapTeamName.getOrDefault(eachSignUpUser.getId(), ""));
            userBaseInfo.setRegisterInfo(registerInfo);
            resultList.add(userBaseInfo);
        }
        // 设置结果集
        resultMap.put("signUpUserInfoList", resultList);
        return resultMap;
    }

    private Map<Long, String> getUserIdMapTeamName(Integer shId, Long formId) {
        // 查询该活动所有的报名表单字段
        List<XhyFormAnswer> allSignUpUserAnswers = formService.getAnsByFormId(shId, formId);
        if (allSignUpUserAnswers == null || allSignUpUserAnswers.isEmpty()) {
            return new HashMap<>(0);
        }
        // 制作userId映射团体名称
        Map<Long, String> userIdMapTeamName = new HashMap<>();
        for (XhyFormAnswer eachFormAnswer : allSignUpUserAnswers) {
            List<FormFieldBo> answers = eachFormAnswer.getAnswers();
            if (answers == null || answers.isEmpty()) {
                continue;
            }
            FormFieldBo theAnswer = answers.stream().filter(e -> "团体名称".equals(e.getFieldName())).findFirst().orElse(null);
            if (theAnswer == null) {
                continue;
            }
            // 添加回答映射
            userIdMapTeamName.put(eachFormAnswer.getRecordId(), theAnswer.getAnswer());
        }
        return userIdMapTeamName;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveActivityRoundInfo(ActivityRoundInfoDto roundInfoDto, String appId, String secret) {
        openAccountService.check(appId, secret);
        List<TableInfo> tableList = roundInfoDto.getTableList();
        if (tableList == null || tableList.isEmpty()) {
            throw new ValidateException("排桌不能为空！");
        }
        Integer activityId = roundInfoDto.getActivityId();
        Long groupId = roundInfoDto.getGroupId();
        Integer roundNum = roundInfoDto.getRoundNum();
        // 校验活动合法性
        XhyActivity activity = activityService.getById(activityId);
        if (activity == null) {
            throw new ValidateException("未找到该活动信息！");
        }
        Integer shId = activity.getShId();
        Date now = new Date();
        // 移除该轮次以前的排桌信息
        removeBeforeRoundInfo(shId, activityId, groupId, roundNum, now);
        XhyActivityRoundInfo newRoundInfo = new XhyActivityRoundInfo();
        newRoundInfo.setId(SequenceUtils.getLongSequence());
        newRoundInfo.setShId(shId);
        newRoundInfo.setActivityId(activityId);
        newRoundInfo.setGroupId(groupId);
        newRoundInfo.setRoundNum(roundNum);
        newRoundInfo.setCreateTime(now);
        newRoundInfo.setUpdateTime(now);
        newRoundInfo.setDeleted(false);
        roundInfoMapper.insertSelective(newRoundInfo);
        ArrayList<XhyActivityRoundTable> insertTableList = new ArrayList<>();
        ArrayList<XhyActivityRoundTableUser> insertTableUserList = new ArrayList<>();
        Set<Integer> set = new HashSet<>();
        for (TableInfo eachTable : tableList) {
            if (eachTable.getTableNum() == null) {
                throw new ValidateException("桌号不能为空！");
            }
            // 往set中加入桌号 如果不能加入则为重复桌号 报错
            boolean notSame = set.add(eachTable.getTableNum());
            if (!notSame) {
                throw new ValidateException("桌号不能重复！");
            }
            XhyActivityRoundTable newTable = new XhyActivityRoundTable();
            newTable.setId(SequenceUtils.getLongSequence());
            newTable.setShId(shId);
            newTable.setRoundId(newRoundInfo.getId());
            newTable.setTableNum(eachTable.getTableNum());
            newTable.setCreateTime(now);
            newTable.setUpdateTime(now);
            newTable.setDeleted(false);
            insertTableList.add(newTable);
            // 处理每桌的参与者
            List<ParticipantInfo> participantList = eachTable.getParticipantInfoList();
            for (ParticipantInfo eachParticipant : participantList) {
                XhyActivityRoundTableUser newTableUser = new XhyActivityRoundTableUser();
                newTableUser.setId(SequenceUtils.getLongSequence());
                newTableUser.setShId(shId);
                newTableUser.setTableId(newTable.getId());
                newTableUser.setUserNo(eachParticipant.getUserNo());
                newTableUser.setUserId(eachParticipant.getUserId());
                newTableUser.setName(eachParticipant.getName());
                newTableUser.setTeam(eachParticipant.getTeam());
                newTableUser.setPoint(eachParticipant.getPoint());
                // 是否先手
                newTableUser.setStartsFirst(eachParticipant.getStartFirst());
                insertTableUserList.add(newTableUser);
            }
        }
        // 插入排桌信息
        if (!insertTableList.isEmpty()) {
            roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertTableList);
        }
        // 插入该桌对阵用户信息
        if (!insertTableUserList.isEmpty()) {
            roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertTableUserList);
        }
    }

    private void removeBeforeRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum, Date now) {
        // 查询该轮次是否已经存在排桌信息 有删除后再插入新的排桌
        List<XhyActivityRoundInfo> existRoundInfos = getRoundInfo(shId, activityId, groupId, roundNum);
        if (existRoundInfos == null || existRoundInfos.isEmpty()) {
            return;
        }
        existRoundInfos.forEach(e -> {
            e.setUpdateTime(now);
            e.setDeleted(true);
        });
        roundInfoMapper.batchUpdateSelective(existRoundInfos);
        List<Long> roundIds = existRoundInfos.stream().map(XhyActivityRoundInfo::getId).collect(Collectors.toList());
        List<XhyActivityRoundTable> existTables = getRoundTable(shId, roundIds);
        List<Long> tableIds = existTables.stream().map(XhyActivityRoundTable::getId).collect(Collectors.toList());
        // 移除排桌记录
        activityRaceRoundService.removeRoundTableList(shId, tableIds, now);
        // 移除对阵用户记录
        activityRaceRoundService.removeRoundTableUsers(shId, tableIds, now);
    }

    private List<XhyActivityRoundTable> getRoundTable(Integer shId, List<Long> roundIds) {
        ZPExample example = new ZPExample(XhyActivityRoundTable.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("roundId", roundIds);
        return roundTableMapper.selectByExample(example);
    }

    private List<XhyActivityRoundInfo> getRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum) {
        ZPExample example = new ZPExample(XhyActivityRoundInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("activityId", activityId).andEqualTo("groupId", groupId).andEqualTo("roundNum", roundNum);
        return roundInfoMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivityRoundResult(ActivityRoundInfoDto roundInfoDto, String appId, String secret) {
        openAccountService.check(appId, secret);
        List<TableInfo> tableList = roundInfoDto.getTableList();
        if (tableList == null || tableList.isEmpty()) {
            throw new ValidateException("比赛结果不能为空！");
        }
        Integer activityId = roundInfoDto.getActivityId();
        Long groupId = roundInfoDto.getGroupId();
        Integer roundNum = roundInfoDto.getRoundNum();
        // 校验活动合法性
        XhyActivity activity = activityService.getById(activityId);
        if (activity == null) {
            throw new ValidateException("未找到该活动信息！");
        }
        Integer shId = activity.getShId();
        // 先查询该轮次数据
        List<XhyActivityRoundInfo> roundInfoList = getRoundInfo(shId, activityId, groupId, roundNum);
        if (roundInfoList == null || roundInfoList.isEmpty()) {
            throw new ValidateException("未找到该轮次信息！");
        }
        if (roundInfoList.size() > 1) {
            throw new ValidateException("轮次信息异常！请重新传入正确的对阵表后再保存成绩！");
        }
        XhyActivityRoundInfo theRoundInfo = roundInfoList.get(0);
        // 查询该轮次已经存在的排桌信息
        List<XhyActivityRoundTable> existTableList = getRoundTable(shId, Collections.singletonList(theRoundInfo.getId()));
        if (existTableList == null || existTableList.isEmpty()) {
            throw new ValidateException("未找到该轮次对应的对阵排桌信息！");
        }
        // 这里如果查询出来的 映射出现了重复的tableNum
        Map<Integer, XhyActivityRoundTable> tableNumMapTable;
        try {
            tableNumMapTable = existTableList.stream().collect(Collectors.toMap(XhyActivityRoundTable::getTableNum, e -> e));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ValidateException("本活动的第" + roundNum + "轮排桌有重复的桌号！请重新传入正确的对阵表后再保存成绩！");
        }
        // 构造更新结果集
        ArrayList<XhyActivityRoundTable> updateTables = new ArrayList<>();
        // 用户id映射用户该轮比赛成绩
        Map<Long, ParticipantInfo> userIdMapUserGrade = new HashMap<>();
        Date now = new Date();
        for (TableInfo eachTable : tableList) {
            XhyActivityRoundTable updateTable = new XhyActivityRoundTable();
            Integer tableNum = eachTable.getTableNum();
            XhyActivityRoundTable existTable = tableNumMapTable.getOrDefault(tableNum, null);
            if (existTable == null) {
                continue;
            }
            updateTable.setId(existTable.getId());
            updateTable.setResult(eachTable.getResult());
            updateTable.setUpdateTime(now);
            updateTables.add(updateTable);
            // 更新参赛选手的最终状态（排名，最新的比赛成绩） 进入赛事成绩
            List<ParticipantInfo> participantList = eachTable.getParticipantInfoList();
            if (participantList.isEmpty()) {
                continue;
            }
            // 添加用户比赛成绩映射
            for (ParticipantInfo eachParticipant : participantList) {
                userIdMapUserGrade.put(eachParticipant.getUserId(), eachParticipant);
            }
        }
        // 更新结果
        if (!updateTables.isEmpty()) {
            roundTableMapper.batchUpdateSelective(updateTables);
        }
        // 更新参赛选手的最新成绩
        if (!userIdMapUserGrade.isEmpty()) {
            updateAgendaUserResult(shId, activityId, groupId, userIdMapUserGrade);
        }
    }

    private void updateAgendaUserResult(Integer shId, Integer activityId, Long groupId, Map<Long, ParticipantInfo> userIdMapUserGrade) {
        // 查询对应主体的报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            throw new ValidateException("未找到对应活动的报名信息！");
        }
        // 获取该活动报名用户
        List<XhySignUpUser> signUpUserList = signUpUserService.getRegisteredList(shId, signUpInfo.getId());
        // 取出要更新成绩的用户id
        Set<Long> userIds = userIdMapUserGrade.keySet();
        // 过滤出该组的需要更新赛事成绩的报名用户
        List<XhySignUpUser> needUpdateSignUpUsers = signUpUserList.stream().filter(e -> Objects.equals(e.getGroupId(), groupId) && userIds.contains(e.getUserId())).collect(Collectors.toList());
        if (needUpdateSignUpUsers.isEmpty()) {
            throw new ValidateException("未找到改活动组别下的报名用户信息！");
        }
        Map<Long, Long> actUserIdMapUserId = needUpdateSignUpUsers.stream().collect(Collectors.toMap(XhySignUpUser::getId, XhySignUpUser::getUserId));
        // 查询该赛事的比赛项目
        List<TkActivityAgenda> agendaList = activityAgendaService.getAgendaList(shId, activityId);
        if (agendaList == null || agendaList.isEmpty()) {
            return;
        }
        // 只更新默认的第一个项目 即当选手参与多个项目，这里赛事成绩也只更新第一个项目的成绩
        TkActivityAgenda theAgenda = agendaList.get(0);
        // 查询参与该活动项目的用户
        List<ZpActivityAgendaUser> agendaUsers = activityAgendaService.getAgendaUsersByAgendaId(shId, activityId, theAgenda.getId(), new ArrayList<>(actUserIdMapUserId.keySet()));
        if (agendaUsers == null || agendaUsers.isEmpty()) {
            return;
        }
        // 填入每个用户比赛成绩
        List<ZpActivityAgendaUser> updateAgendaUsers = new ArrayList<>();
        for (ZpActivityAgendaUser eachAgendaUser : agendaUsers) {
            Long actUserId = eachAgendaUser.getActUserId();
            Long userId = actUserIdMapUserId.getOrDefault(actUserId, null);
            if (userId == null) {
                continue;
            }
            ParticipantInfo userGrade = userIdMapUserGrade.getOrDefault(userId, null);
            if (userGrade == null) {
                continue;
            }
            ZpActivityAgendaUser updateAgendaUser = new ZpActivityAgendaUser();
            updateAgendaUser.setId(eachAgendaUser.getId());
            // 比赛成绩
            updateAgendaUser.setResult(userGrade.getPoint() == null ? "" : String.valueOf(userGrade.getPoint()));
            // 名称奖项
//            updateAgendaUser.setPrize(userGrade.getRankNum() == null ? "" : String.valueOf(userGrade.getRankNum()));
            // 排名
            updateAgendaUser.setRankNum(userGrade.getRankNum());
            // 赛事额外结果字段
            JSONArray extraResultFields = JSONArray.parseArray(JSON.toJSONString(userGrade.getExtraRaceResultFieldList()));
            updateAgendaUser.setExtraResultFields(extraResultFields);
            updateAgendaUsers.add(updateAgendaUser);
        }
        if (!updateAgendaUsers.isEmpty()) {
            activityAgendaService.batchUpdateAgendaUser(updateAgendaUsers);
        }
    }

    @Override
    public BaseInfo getUserDetailByToken(String token, String appId, String secret) {
        openAccountService.check(appId, secret);
        long userId;
        try {
            SymmetricCrypto aes = new SymmetricCrypto(SymmetricAlgorithm.AES, secret.getBytes());
            // 用 secret 对 token 解密
            String tokenKey = Constants.THIRD_AUTH_TOKEN + aes.decryptStr(token);
            Object userIdObj = redisUtil.get(tokenKey);
            userId = Long.parseLong(userIdObj.toString());
            // 使用一次即失效
            redisUtil.del(tokenKey);
        } catch (Exception e) {
            throw new ValidateException("token无效或已过期！");
        }
        BaseInfo baseInfo = new BaseInfo();
        // 根据userId查询用户信息
        XhyUser userDetail = userService.getById(userId);
        if (userDetail == null) {
            throw new ValidateException("非法token！");
        }
        baseInfo.setUserId(userDetail.getId());
        baseInfo.setUsername(userDetail.getUsername());
        return baseInfo;
    }

    @Override
    public void certDelete(Integer certId, String certNo, String appId, String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        ZpCert cert = certService.getCertById(certId);
        AssertUtils.error(cert == null, "证书模板不存在！");
        AssertUtils.error(!shIds.contains(cert.getShId()), "无访问权限 -413");
        certService.deleteMemberCertsByCertNo(certId, certNo);
    }
}
