package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.ButtonStatusBo;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.ActivityDetailVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("${minaCp.name}/wx/activity")
@Tag(name= "活动api")
public class WxActivityController {

    @Resource
    private ActivityService activityService;
    @Autowired
    private ActivityDonateService activityDonateService;
    @Autowired
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private PayInvoiceSettingExtService payInvoiceSettingExtService;
    @Autowired
    private CertService certService;
    @Autowired
    private CertAuditService certAuditService;
    @Autowired
    private ActivityTagService activityTagService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private AlbumService albumService;
    @Resource
    private ActivityPrizeUserService activityPrizeUserService;
    @Autowired
    private XhyActivityRaceRoundService activityRaceRoundService;
    /**
     * @deprecated 5.5.0 起请使用 list_by_categorySnV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除本接口及 {@link XhyActivity} 报名相关 Transient。
     */
    @ApiDeprecated(version = "5.5.0")
    @GetMapping("/list_by_categorySnV2")
    public Object getListV2(@RequestParam Integer shId, Integer categorySn, @RequestParam(defaultValue = "1") Integer page, Integer branchId,
                            @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "5") Integer roleCode) {
        Map<String, Object> map = activityService.getListByCategorySn(shId, categorySn, roleCode, page, limit, branchId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/list_by_categorySnV3")
    @Operation(summary="活动列表（双轨 VO）")
    public Object getListV3(@RequestParam Integer shId, Integer categorySn, @RequestParam(defaultValue = "1") Integer page, Integer branchId,
                            @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "5") Integer roleCode) {
        return ResponseUtil.ok(activityService.getListByCategorySnV3(shId, categorySn, roleCode, page, limit, branchId));
    }

    @GetMapping("/getLatestActivity")
    public Object getLatestActivity(Integer shId) {
        return ResponseUtil.levelUp();
    }

    /**
     * @deprecated 5.5.0 起请使用 getHotActivityV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除。
     */
    @ApiDeprecated(version = "5.5.0")
    @Operation(summary="热门活动")
    @GetMapping("/getHotActivity")
    public Object getHotActivity(Integer shId) {
        return ResponseUtil.ok(activityService.hotList(shId));
    }

    @GetMapping("/getHotActivityV3")
    @Operation(summary="热门活动（双轨 VO）")
    public Object getHotActivityV3(Integer shId) {
        return ResponseUtil.ok(activityService.hotListV3(shId));
    }

    /**
     * @deprecated 5.5.0 起请使用 getTopLatestActivityV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除。
     */
    @ApiDeprecated(version = "5.5.0")
    @Operation(summary="置顶 + 最新活动")
    @GetMapping("/getTopLatestActivity")
    public Object getTopLatestActivity(@RequestParam  Integer shId,
                                       @RequestParam(defaultValue = "1")  Integer page,
                                       @RequestParam(defaultValue = "10")  Integer limit) {
        return ResponseUtil.ok(activityService.getTopLatestActivity(shId, page, limit));
    }

    @GetMapping("/getTopLatestActivityV3")
    @Operation(summary="置顶 + 最新活动（双轨 VO）")
    public Object getTopLatestActivityV3(@RequestParam  Integer shId,
                                         @RequestParam(defaultValue = "1")  Integer page,
                                         @RequestParam(defaultValue = "10")  Integer limit) {
        return ResponseUtil.ok(activityService.getTopLatestActivityV3(shId, page, limit));
    }

    @GetMapping("buttonStatus")
    @Operation(summary="获取活动报名状态")
    public Object signStatus(@RequestParam Integer shId, @RequestParam Long userId, @RequestParam Long suId,
                             @RequestParam(defaultValue = "false") Boolean isLive, String minaVersion) {
        ButtonStatusBo detail = activityService.buttonStatus(shId, suId, userId, isLive, minaVersion);
        return ResponseUtil.ok(detail);
    }

    /**
     * @deprecated 5.5.0 起请使用 /{id}/detailV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除本接口及 {@link com.shy.db.entity.XhyActivity} 报名相关 Transient。
     */
    @ApiDeprecated(version = "5.5.0")
    @GetMapping("/{id}/detailV2")
    @Operation(summary="获取活动详情（老版 mina 兼容，5.5.0 起废弃）")
    public Object getDetailV2(@PathVariable(value = "id") Integer id, @RequestParam Integer shId, @RequestUser(false) Long userId) {
        XhyActivity activity = activityService.getDetail(id, shId);
        if (activity.getPublishStatus() == 0 || activity.getDeleted() == 1) {
            return ResponseUtil.fail(456, "活动已下线！");
        }
        payInvoiceSettingExtService.setActivitySetting(activity);

        // 老版小程序可能从详情 feeList 选票种，需过滤下线票种并写回，避免展示后提交失败
        List<XhySignUpFee> feeList = activity.getFeeList();
        if (feeList == null) {
            feeList = new ArrayList<>();
            activity.setFeeList(feeList);
        } else {
            feeList.removeIf(fee -> Boolean.FALSE.equals(fee.getOnline()));
        }
        BigDecimal noMemberFee = feeList.stream().filter(e -> e.getFeeType() == 0).map(XhySignUpFee::getNoMemberFee)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        BigDecimal memberFee = feeList.stream().filter(e -> e.getFeeType() == 0).map(XhySignUpFee::getMemberFee)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        if (userId == 0) {
            activity.setCost(noMemberFee);
            //将主办单位之类的信息全部自定义，为了兼容老版本小程序将原来的字段内容不返回
            clearOrgInfo(activity);
            return ResponseUtil.ok(activity);
        }
        //判断是否有提交过报名
        int registerCount = signUpRequestService.getSignUpRegisterCount(userId, activity.getSuId());
        activity.setRegisterCount(registerCount);
        //活动已报名数量
        Map<Long, Integer> registerAlreadyNumMap = signUpUserService.getRegisterAlreadyNum(shId, Collections.singletonList(activity.getSuId()));
        activity.setRegistrationAlready(registerAlreadyNumMap.get(activity.getSuId()));
        //4.4可删
        if (activity.getCertId() != null && activity.getCertId() > 0) {
            String certLevel = certService.getCertLevelByUserIdAndCertId(userId, activity.getCertId());
            ZpCert cert = certService.getCertById(activity.getCertId());
            activity.setCertLevel(certLevel == null ? "无等级" : certLevel);
            activity.setCertName(cert.getCertName());
            activity.setNeedUploadCert(certAuditService.getByCertId(shId, activity.getCertId(), 1) != null && certLevel == null);
        }
        boolean isMember = memberService.getIsMember(userId, true);

        if (!isMember) {
            activity.setCost(noMemberFee);
        } else {
            activity.setCost(memberFee);
        }

        //将主办单位之类的信息全部自定义，为了兼容老版本小程序将原来的字段内容不返回
        clearOrgInfo(activity);
        //活动相册
        if (activity.getAlbumId() == null || activity.getAlbumId() == 0) {
            activity.setAlbumId(null);
        } else {
            TkAlbum album = albumService.findById(activity.getAlbumId());
            //如果活动相册下线，将albumId置空
            if (album == null || album.getPublishStatus() != 1) {
                activity.setAlbumId(null);
            }
        }
        return ResponseUtil.ok(activity);
    }

    @GetMapping("/{id}/detailV3")
    @Operation(summary="获取活动详情（双轨 VO）")
    public Object getDetailV3(@PathVariable(value = "id") Integer id, @RequestParam Integer shId, @RequestUser(false) Long userId,
                              String minaVersion) {
        return ResponseUtil.ok(activityService.getWxActivityDetailVo(id, shId, userId, minaVersion));
    }

    @GetMapping("canHandSign")
    @Operation(summary="获取当前是否支持手签")
    public Object canHandSign(@RequestParam Integer shId,@RequestParam Integer activityId,@RequestUser(false) Long userId){
        return ResponseUtil.ok(activityService.canHandSign(shId,activityId,userId));
    }

    /**
     * 活动现场收款页信息：活动名、起止时间、是否可付。
     * 不强制登录：先让用户看到活动信息，真正的下单仍由 /wx/pay/preOrder_post 校验登录态。
     */
    @GetMapping("collect/info")
    @Operation(summary="活动现场收款信息")
    public Object getCollectPayInfo(@RequestParam Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.ok(activityService.getCollectPayInfo(shId, activityId));
    }

    /**
     * @deprecated 5.5.0 起请使用 getSimpleActivityDetailV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除。
     */
    @ApiDeprecated(version = "5.5.0")
    @GetMapping("/getSimpleActivityDetail")
    @Operation(summary="获取简易活动详情（老版 mina 兼容，5.5.0 起废弃）")
    public Object getSimpleActivityDetail( @RequestParam Integer id,
                                           @RequestParam Integer shId) {
        XhyActivity activity = activityService.getSimpleActivityDetail(id, shId);
        return ResponseUtil.ok(activity);
    }

    @GetMapping("/getSimpleActivityDetailV3")
    @Operation(summary="获取简易活动详情（轻量，仅免责声明等）")
    public Object getSimpleActivityDetailV3(@RequestParam Integer id, @RequestParam Integer shId) {
        return ResponseUtil.ok(activityService.getWxActivitySimpleDetailVo(id, shId));
    }

    private void clearOrgInfo(XhyActivity activity) {
        activity.setGuidanceUnit(null);
        activity.setOrganizersIntroduction(null);
        activity.setUndertakerIntroduction(null);
        activity.setCoOrganizersIntroduction(null);
        activity.setSponsor(null);
    }

    @Operation(summary="获奖信息")
    @GetMapping("/getPrizeUserInfo")
    @ApiDeprecated(version = "3.2.2")
    public Object getPrizeUserInfo(@RequestParam Integer shId, @RequestParam Long myUserId, @RequestParam Integer activityId) {
        TkActivityPrizeUser prizeUser = activityPrizeUserService.getPrizeUserInfo(shId, myUserId, activityId, true);
        return ResponseUtil.ok(prizeUser);
    }

    @Operation(summary="用户获奖信息--可中多个奖")
    @GetMapping("/getUserPrizeInfo")
    public Object getUserPrizeInfo(@RequestParam Integer shId, @RequestParam Integer prizeUserId) {
        TkActivityPrizeUser prizeUser = activityPrizeUserService.getUserPrizeInfo(shId, prizeUserId);
        return ResponseUtil.ok(prizeUser);
    }

    @Operation(summary="领取奖品")
    @GetMapping("prize/receive")
    public Object receivePrizeNew(@RequestParam Integer shId, @RequestParam Integer prizeUserId) {
        activityPrizeUserService.receivePrize(shId, prizeUserId);
        return ResponseUtil.ok();
    }

    @Operation(summary="领取奖品")
    @GetMapping("/receivePrize")
    @ApiDeprecated(version = "3.2.2")
    public Object receivePrize(@RequestParam Integer shId, @RequestParam Long myUserId, @RequestParam Integer activityId) {
        activityPrizeUserService.receivePrize(shId, myUserId, activityId);
        return ResponseUtil.ok();
    }


    //活动类别列表
    @GetMapping("/category_list")
    public Object getNewsCategoryList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(activityService.getClassification(shId, branchId));
    }


    @GetMapping("/donate_list")
    @DesensitizationData
    public Object getDonateList(@RequestParam Integer shId, @RequestParam Integer activityId,
                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = activityDonateService.getDonateList(shId, activityId, page, limit, 1);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/agenda_list")
    public Object getActivityAgendaList(@RequestParam Integer shId, @RequestParam Integer activityId) {
        Map<String, Object> map = activityAgendaService.getList(shId, activityId);
        return ResponseUtil.ok(map);
    }

    /**
     * @deprecated 5.5.0 起请使用 partyActivityV3（双轨 VO 形式）。
     *             待绝大多数客户小程序升级至 ≥5.5.0 后删除。
     */
    @ApiDeprecated(version = "5.5.0")
    @GetMapping("partyActivity")
    public Object partyActivity(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        List<XhyActivity> activity = activityService.partyActivity(shId, page, size);
        return ResponseUtil.ok(activity);
    }

    @GetMapping("partyActivityV3")
    @Operation(summary="党建活动列表（双轨 VO）")
    public Object partyActivityV3(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(activityService.partyActivityV3(shId, page, size));
    }

    @GetMapping("groupList")
    @Operation(summary = "赛事分组列表")
    public Object groupList(@RequestParam Long suId) {
        List<XhySignUpGroup> groupList = activityService.getGroupList(suId);
        return ResponseUtil.ok(groupList);
    }

    @GetMapping("tagList")
    @Operation(summary = "活动身份/赛事身份列表 type- 2活动身份 3赛事身份")
    public Object tagList(@RequestParam Integer shId, @RequestParam Integer type) {
        List<TkActivityTag> tagList = activityTagService.getList(shId, type);
        return ResponseUtil.ok(tagList);
    }

    @GetMapping("getGroupByIdCard")
    @Operation(summary = "根据身份证获取赛事组别")
    public Object getGroupByIdCard(@RequestParam String idCard, @RequestParam Long suId, String minaVersion) {
        List<Long> group = activityService.getGroupByIdCard(idCard, suId);
        return ResponseUtil.ok(group);
    }

    @GetMapping("getActivityRoundInfoList")
    @Operation(summary = "获取活动赛事某个分组的轮次信息")
    public Object getActivityRoundInfoList( @RequestParam Integer shId,
                                            @RequestParam Integer activityId,
                                            @RequestParam Long groupId) {
        List<XhyActivityRoundInfo> list = activityRaceRoundService.getActivityRoundInfoList(shId, activityId, groupId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("getActivityMatchTableList")
    @Operation(summary = "获取活动赛事对阵表列表")
    public Object getActivityMatchTableList( @RequestParam Integer shId,
                                             @RequestParam Integer activityId,
                                             @RequestParam Long groupId,
                                             @RequestParam Integer roundNum,
                                             @RequestParam Integer page,
                                             @RequestParam Integer size) {
        Map<String, Object> map = activityRaceRoundService.getActivityMatchTableList(shId, activityId, groupId, roundNum, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("agendaUsers")
    @Operation(summary = "赛事成绩列表")
    public Object agendaUsers(@RequestParam Long suId, Long agendaId,
                               @RequestParam(required = false) Long groupId,
                              @RequestParam Integer page, @RequestParam Integer size,
                               @RequestParam(defaultValue = "prize") String sortBy) {
        Map<String, Object> agendaUsers = signUpUserService.getAgendaUsers(suId, agendaId, groupId, page, size, sortBy);
        return ResponseUtil.ok(agendaUsers);
    }

    /**
     * 获取是否必选附加费用配置
     */
    @GetMapping("/getAddFeeRequiredConfig")
    public Object getAddFeeRequiredConfig(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long activityId) {
        Boolean isRequired = activityService.getAddFeeRequiredConfig(shId, activityId);
        return ResponseUtil.ok(isRequired);
    }

}
