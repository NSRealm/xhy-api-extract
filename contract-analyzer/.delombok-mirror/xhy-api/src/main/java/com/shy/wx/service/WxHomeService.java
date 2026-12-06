package com.shy.wx.service;

import com.shy.common.bo.ArticleBo;
import com.shy.common.bo.HomeSlideBo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.HomeIconEnum;
import com.shy.common.util.DateUtils;
import com.shy.common.util.TokenUtils;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.TkAlbumMapper;
import com.shy.db.dao.XhyHomeIconMapper;
import com.shy.db.dao.ZpSupplyDemandMapper;
import com.shy.db.entity.*;
import com.shy.db.service.AlbumService;
import com.shy.db.service.ActivityUserService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.LoginService;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.MemberEligibilityService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserQueryService;
import com.shy.db.service.MessageService;
import com.shy.db.util.ZPExample;
import com.shy.wx.entity.WxHome;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class WxHomeService {

    private static final String ACTIVITY_PERMISSION_REGISTERED = "registered";
    private static final String ACTIVITY_PERMISSION_CHECKED_IN = "checkedIn";
    private static final String ACTIVITY_PERMISSION_CHECKED_OUT = "checkedOut";

    @Resource
    private TkAlbumMapper albumMapper;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private XhyHomeIconMapper homeIconMapper;
    @Autowired
    private ZpSupplyDemandMapper supplyDemandMapper;
    @Resource
    private MessageService messageService;
    @Autowired
    private AlbumService albumService;
    @Resource
    private ActivityUserService activityUserService;
    @Resource
    private InfoClient infoClient;
    @Resource
    private MemberEligibilityService memberEligibilityService;
    @Resource
    private MemberUserQueryService memberUserQueryService;
    @Resource
    private CompanyQueryService companyQueryService;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private LoginService loginService;
    @Resource
    private MemberQueryService memberQueryService;
    @Resource
    private ExpertService expertService;

    public WxHome getHomeV6(Integer shId, Long userId, Long subjectId) {
        // 新相册提醒
        Integer albumIsNew = albumMapper.selectAlbumIsNewByType(shId, 1);
        WxHome wxHome = new WxHome();
        wxHome.setAlbumIsNew(albumIsNew);

        List<XhyHomeIcon> homeIconList = getHomeIcons(shId, userId, 1, subjectId);

        wxHome.setHomeIconList(homeIconList);
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        wxHome.setWelcomeImg(minaStyleConfig.getWelcomeImg());
        wxHome.setHomeVideo(getAlbum(minaStyleConfig));

        ArticleBo chamberGuide = infoClient.getForwardToMina(shId);
        wxHome.setChamberGuide(chamberGuide);
        List<HomeSlideBo> homeSlide = infoClient.getWxList(shId, minaStyleConfig.getHomeSlideNum());
        wxHome.setHomeSlide(homeSlide);

        return wxHome;
    }

    private TkAlbumPhoto getAlbum(XhyMinaStyleConfig minaStyleConfig) {
        String s = Arrays.stream(minaStyleConfig.getHomeModules().split(",")).filter("9"::equals).findAny().orElse(null);
        if (s != null) {
            TkAlbum album = albumService.getMinaHome(minaStyleConfig.getId());
            if (album != null) {
                return albumService.getVideoByAlbumId(album.getId());
            }
        }
        return null;
    }

    public List<XhyHomeIcon> getHomeIcons(Integer shId, Long userId, Integer location, Long subjectId) {
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("location", location)
                .andEqualTo("online", 1);
        if (subjectId != null) {
            example.and().andEqualTo("subjectId", subjectId);
        }
        example.setOrderByClause("sort_order");
        List<XhyHomeIcon> homeIcons = homeIconMapper.selectByExample(example);

        filterActivityIcons(homeIcons, shId, userId, location, subjectId);

        if (userId != null && userId > 0 && homeIcons.stream().anyMatch(icon ->
                HomeIconEnum.MEMBERSHIP.getTypeName().equals(icon.getTypeName()))) {
            XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
            XhyPrincipal principal = tokenUtils.getPrincipal();
            boolean userIdentity = false;
            if (user != null && !Boolean.TRUE.equals(user.getDeleted())
                    && Objects.equals(shId, user.getShId()) && user.getOffers().isEmpty()) {
                // 与 /wx/my/userInfo 使用同一登录选择；工具栏只判断展示，不回写登录身份。
                ZpLogin login = loginService.getByUserId(userId);
                if (login != null) {
                    final Long loginMemberId = login.getMemberId();
                    Long currentMemberId = loginMemberId;
                    // 仅悬空的正数选择沿用用户信息的修复结果，未选择会籍不能自动恢复。
                    if (principal.getPrincipalType() != 5 && loginMemberId != null && loginMemberId > 0
                            && user.getMemberInfos().stream().noneMatch(member -> loginMemberId.equals(member.getId()))) {
                        currentMemberId = user.getMemberId();
                    }
                    boolean hasCurrentMember = currentMemberId != null && currentMemberId > 0
                            && memberQueryService.getMemberById(currentMemberId) != null;
                    userIdentity = !hasCurrentMember
                            && (user.getCompanyId() == null || user.getCompanyId() == 0L
                            || memberQueryService.getByCompanyId(user.getCompanyId()) == null)
                            && expertService.getByUserId(userId) == null;
                }
            }
            // 当前绑定身份取自令牌，并核验关联；不能用装配时自动挑选的 user.memberId 代替。
            boolean boundMember = user != null && Objects.equals(userId, principal.getUserId())
                    && Objects.equals(shId, principal.getShId()) && principal.getMemberId() != null
                    && principal.getMemberId() > 0 && user.getMemberInfos().stream().anyMatch(member ->
                    Objects.equals(principal.getMemberId(), member.getId()) && Objects.equals(shId, member.getShId())
                            && Boolean.FALSE.equals(member.getDeleted()));
            boolean hasAuthorizedFeeIdentity = principal.getPrincipalType() == 5 || boundMember;
            // 用户身份固定隐藏，名下其他会籍或单位管理关系不恢复工具栏；缴费页资格保持原规则。
            if (userIdentity || (!memberEligibilityService.canShowMemberFeeEntry(shId, user, hasAuthorizedFeeIdentity)
                    && companyQueryService.getAdminExist(shId, userId) == null)) {
                homeIcons.removeIf(icon -> HomeIconEnum.MEMBERSHIP.getTypeName().equals(icon.getTypeName()));
            }
        }

        homeIcons.forEach(e -> {
            e.setIsNew(0);
            if (e.getTypeName().equals(HomeIconEnum.ALBUM_ICON.getTypeName())) {
                Integer albumIsNew = albumMapper.selectAlbumIsNewByType(shId, e.getOtherSet().getAlbumType());
                e.setIsNew(albumIsNew);
            }
            if (e.getTypeName().equals(HomeIconEnum.SUPPLY_DEMAND.getTypeName())) {
                Integer supplyIsNew = getLess7DayRecord(shId);
                e.setIsNew(supplyIsNew);
            }
            if (e.getTypeName().equals(HomeIconEnum.MY_MESSAGE.getTypeName())) {
                int unReadMessageCount = messageService.getUnReadMessageCountForWx(shId, userId);
                e.setIsNew(unReadMessageCount > 0 ? 1 : 0);
            }
        });
        return homeIcons;
    }

    private void filterActivityIcons(List<XhyHomeIcon> homeIcons, Integer shId, Long userId,
                                     Integer location, Long subjectId) {
        if (!Integer.valueOf(3).equals(location) || subjectId == null || homeIcons.stream()
                .noneMatch(this::hasActivityPermissionLimit)) {
            return;
        }

        XhySignUpUser activityUser = null;
        if (userId != null && userId > 0) {
            activityUser = activityUserService.getActivityUserByUserId(shId, subjectId.intValue(), userId);
        }
        boolean registered = activityUser != null
                && (Integer.valueOf(1).equals(activityUser.getRegistrationStatus())
                || Integer.valueOf(6).equals(activityUser.getRegistrationStatus()));
        boolean checkedOut = activityUser != null && Integer.valueOf(2).equals(activityUser.getCheckStatus());
        // 已签退代表曾经签到，“已签到”权限需要继续可见。
        boolean checkedIn = activityUser != null
                && (Integer.valueOf(1).equals(activityUser.getCheckStatus()) || checkedOut);

        homeIcons.removeIf(icon -> !canShowActivityIcon(icon, registered, checkedIn, checkedOut));
    }

    private boolean hasActivityPermissionLimit(XhyHomeIcon icon) {
        return icon.getOtherSet() != null
                && StringUtils.isNotBlank(icon.getOtherSet().getActivityPermission())
                && !"none".equals(icon.getOtherSet().getActivityPermission());
    }

    private boolean canShowActivityIcon(XhyHomeIcon icon, boolean registered, boolean checkedIn, boolean checkedOut) {
        if (icon.getOtherSet() == null || StringUtils.isBlank(icon.getOtherSet().getActivityPermission())
                || "none".equals(icon.getOtherSet().getActivityPermission())) {
            return true;
        }
        switch (icon.getOtherSet().getActivityPermission()) {
            case ACTIVITY_PERMISSION_REGISTERED:
                return registered;
            case ACTIVITY_PERMISSION_CHECKED_IN:
                return checkedIn;
            case ACTIVITY_PERMISSION_CHECKED_OUT:
                return checkedOut;
            default:
                return true;
        }
    }


    private Integer getLess7DayRecord(Integer shId) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.or().andEqualTo("shId", shId).andEqualTo("online", 1).andEqualTo("audit", 1)
                .andEqualTo("deleted", 0).andBetween("publishTime", DateUtils.addDay(new Date(), -7), new Date());
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByExampleLimitOne(example);
        return supplyDemand == null ? 0 : 1;
    }

}
