package com.shy.open.thirdPlatform.controller;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.open.thirdPlatform.dto.*;
import com.shy.open.thirdPlatform.dto.activity.ActivityBaseInfo;
import com.shy.open.thirdPlatform.dto.activity.ActivityRoundInfoDto;
import com.shy.open.thirdPlatform.service.OpenThirdService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 */
@RestController
@RequestMapping("open/activity")
public class OpenActivityController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenActivityController.class);
    @Autowired
    private ActivityService activityService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private CertService certService;
    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private ActivityUserService signUpUserService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private OpenThirdService openThirdService;
    @Autowired
    private SignUpInfoService signUpInfoService;

    @GetMapping("getUserInfo")
    public Object getUserInfoByTicket(@RequestParam String activityNumber, @RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        XhySignUpUser signUpUser = signUpUserService.getByActivityNumber(activityNumber);
        AssertUtils.error(signUpUser == null, "未找到报名信息");
        AssertUtils.error(!shIds.contains(signUpUser.getShId()), "无访问权限 -412");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        XhyUser user = userService.getById(signUpUser.getUserId());
        XhyActivity activity = activityService.getById(signUpInfo.getSubjectId().intValue());
        ZpActivityJump jumpInfo = activityService.getJumpInfo(signUpUser);
        TkChamber chamber = chamberService.findById(user.getShId());
        UserInfo userInfo = new UserInfo();
        BaseInfo baseInfo = new BaseInfo();
        baseInfo.setUserId(user.getId());
        baseInfo.setUsername(user.getUsername());
        baseInfo.setAvatar(user.getIdPhoto());
        baseInfo.setIdCard(user.getIdCard());
        baseInfo.setRegion(user.getAddress());
        baseInfo.setCertId(signUpInfo.getCertId());
        baseInfo.setOrganizersIntroduction(chamber.getName());
        baseInfo.setGender(user.getGender());
        RegisterInfo registerInfo = new RegisterInfo();
        registerInfo.setRegisterTime(signUpUser.getRegistrationTime());
        registerInfo.setStartTime(activity.getActivityStartTime() == null ? signUpInfo.getStartTime() : activity.getActivityStartTime());
        registerInfo.setEndTime(activity.getActivityEndTime() == null ? signUpInfo.getEndTime() : activity.getActivityEndTime());
        registerInfo.setMatch(activity.getTitle());
        registerInfo.setLevel(certService.getLevelValueByName(activity.getShId(), signUpUser.getCertLevel(), signUpInfo.getCertId()));
        XhyFormAnswer answers = formService.getAnsByRecordIdLimitOne(signUpUser.getShId(), signUpInfo.getFormId(), signUpUser.getUserId());
        if (answers != null) {
            List<FormInfo> list = answers.getAnswers().stream().map(e -> {
                FormInfo formInfo = new FormInfo();
                formInfo.setTitle(e.getFieldName());
                formInfo.setAnswer(e.getAnswer());
                return formInfo;
            }).collect(Collectors.toList());
            registerInfo.setFormInfo(list);
        }
        userInfo.setBaseInfo(baseInfo);
        userInfo.setRegisterInfo(registerInfo);
        if (jumpInfo != null) {
            userInfo.setThirdId(jumpInfo.getThirdId());
        }
        return ResponseUtil.ok(userInfo);
    }

    @PostMapping("certAward")
    public Object certAward(@RequestBody @Validated CertAwardDto dto, @RequestParam String appId, @RequestParam String secret) {
        log.info("=======开放接口颁发证书参数：{}", dto);
        List<Integer> shIds = openAccountService.check(appId, secret);
        MemberCertDto memberCertDto = new MemberCertDto();
        if (StringUtils.isNotBlank(dto.getActivityNumber())) {
            XhySignUpUser signUpUser = signUpUserService.getByActivityNumber(dto.getActivityNumber());
            memberCertDto.setSignUserId(signUpUser.getId());
        }
        XhyUser user = MemberUserService.getByIdWithMemberInfo(dto.getUserId());
        AssertUtils.error(user == null, "未找到用户信息");
        AssertUtils.error(!shIds.contains(user.getShId()), "无访问权限 -412");
        CertWithFields permitDto = certService.getPermitList(dto.getCertId(), false);
        if (permitDto == null) {
            return ResponseUtil.fail(456, "未找到证书字段！");
        }
        Map<String, FormFieldBo> permitMap = permitDto.getFields().stream().collect(Collectors.toMap(FormFieldBo::getFieldName, e -> e));
        memberCertDto.setCertId(dto.getCertId());
        memberCertDto.setUserId(user.getId());
        memberCertDto.setCompanyId(user.getCompanyId());
        memberCertDto.setUploadUser(user.getId());
        memberCertDto.setShId(user.getShId());
        List<FormFieldBo> resultList = dto.getCertInfos().stream().map(e -> {
            FormFieldBo permit = permitMap.get(e.getTitle());
            if (permit == null) {
                return null;
            }
            if (FormFieldTypeEnum.hasOption(permit.getParamType())) {
                permit.getOption().stream().filter(o -> o.getT().equals(e.getValue())).findAny().ifPresent(o -> permit.setAnswerItems(Collections.singletonList(new FormAnswerItem(o.getT(), o.getId().toString()))));
            } else {
                permit.setAnswerItems(Collections.singletonList(new FormAnswerItem(e.getValue())));
            }
            return permit;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        memberCertDto.setGenCertNo(false);
        memberCertDto.setAnswers(resultList);
        memberCertDto.setApplyStatus(0);
        Map<String, String> map = new HashMap<>();
        try {
            ZpMemberCert memberCert = certService.createMemberCert(memberCertDto, true);
            if (Constants.isProd()) {
                map.put("h5", "https://www.shanghuiyi.com/article_v3/#/certTip?isShow=true&isNew=true&myUserId=-1&shId=" + user.getShId() + "&memberCertId=" + memberCert.getId());
            } else {
                map.put("h5", "https://www.zhipingtech.net/article_v3/#/certTip?isShow=true&isNew=true&myUserId=-1&shId=" + user.getShId() + "&memberCertId=" + memberCert.getId());
            }
        } catch (IllegalAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseUtil.fail(456, "证书生成失败！");
        }
        return ResponseUtil.ok(map);
    }

    @PostMapping("checkTicket")
    public Object checkTicket(@RequestParam String activityNumber, @RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        XhySignUpUser user = signUpUserService.getByActivityNumber(activityNumber);
        AssertUtils.error(user == null, "未找到报名信息");
        AssertUtils.error(!shIds.contains(user.getShId()), "无访问权限 -412");
        user.setCheckStatus(1);
        user.setCheckTime(new Date());
        signUpUserService.updateById(user);
        return ResponseUtil.ok();
    }

    @GetMapping("getActivityDetail")
    @Operation(summary = "根据活动id 获取活动详情")
    public Object getActivityDetail(@RequestParam Integer activityId, @RequestParam String appId, @RequestParam String secret) {
        ActivityBaseInfo detail = openThirdService.getActivityDetail(activityId, appId, secret);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("getActivitySignUpUsers")
    @Operation(summary = "根据活动id和组别id 获取该活动的报名人员信息")
    public Object getActivitySignUpUsers(@RequestParam Integer activityId, @RequestParam Long groupId, @RequestParam String appId, @RequestParam String secret) {
        Map<String, Object> map = openThirdService.getActivitySignUpUsers(activityId, groupId, appId, secret);
        return ResponseUtil.ok(map);
    }

    @PostMapping("saveActivityRoundInfo")
    @Operation(summary = "存储活动对阵表信息")
    public Object saveActivityRoundInfo(@Validated @RequestBody ActivityRoundInfoDto roundInfoDto, @RequestParam String appId, @RequestParam String secret) {
        openThirdService.saveActivityRoundInfo(roundInfoDto, appId, secret);
        return ResponseUtil.ok();
    }

    @PostMapping("updateActivityRoundResult")
    @Operation(summary = "回传每整轮的比赛结果")
    public Object updateActivityRoundResult(@Validated @RequestBody ActivityRoundInfoDto roundInfoDto, @RequestParam String appId, @RequestParam String secret) {
        openThirdService.updateActivityRoundResult(roundInfoDto, appId, secret);
        return ResponseUtil.ok();
    }
}
