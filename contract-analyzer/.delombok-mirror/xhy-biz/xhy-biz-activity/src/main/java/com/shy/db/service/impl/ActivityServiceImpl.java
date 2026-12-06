package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.ButtonStatusBo;
import com.shy.common.bo.GuideBo;
import com.shy.common.client.InfoClient;
import com.shy.common.dto.MemberSignUpStatDto;
import com.shy.common.enums.*;
import com.shy.common.event.AlbumDeleteEvent;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.event.WxCodeGenEvent;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.common.vo.HomeModuleItem;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.bo.ActivityAgentListBo;
import com.shy.db.bo.ActivityExportBo;
import com.shy.db.bo.UserSignStateBo;
import com.shy.db.bo.listener.RaceResultsImportListener;
import com.shy.db.dao.*;
import com.shy.db.dto.ActivityBatchManageDto;
import com.shy.db.dto.ActivityStatisticsDto;
import com.shy.db.dto.RaceResultsImportDto;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.pay.util.InvoiceNameUtils;
import com.shy.db.service.*;
import com.shy.db.support.ActivitySettingDefaults;
import com.shy.db.support.LegacyMinaActivitySignUpAssembler;
import com.shy.db.support.PcActivityStatusSupport;
import com.shy.db.util.RegPayTimeUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@Service
public class ActivityServiceImpl implements ActivityService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityServiceImpl.class);
    @Autowired
    private XhyActivityMapper activityMapper;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private XhySignUpFeeMapper feeMapper;
    @Autowired
    private ZpActivityLiveMapper activityLiveMapper;
    @Autowired
    private ZpActivityJumpMapper activityJumpMapper;
    @Autowired
    private TencentMeetingService tencentMeetingService;
    @Autowired
    private ActivityResourceService activityResourceService;
    @Autowired
    private ActivityOrganizersConfigService organizersConfigService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private SignUpRequestPreService signUpRequestPreService;
    @Autowired
    private LegacyMinaActivitySignUpAssembler legacyMinaAssembler;
    @Autowired
    private XhySignUpGroupMapper groupMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ChamberBranchService branchService;
    @Autowired
    private XhyAuditRecordService auditRecordService;
    @Autowired
    private UserService userService;
    @Resource
    private XhyActivityPrinterSettingMapper printerSettingMapper;
    @Autowired
    private TokenUtils tokenUtils;
    @Resource
    private XhyActivityInfoMapper activityInfoMapper;
    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private ActivityWxacodeService wxCodeService;
    /**
     * 发布"提交后生成小程序码"事件：微信/COS 是外部调用，不能留在保存事务里（见 WxCodeGenEvent 注释）
     */
    @Autowired
    private ApplicationEventPublisher applicationContext;
    @Autowired
    private VoteService voteService;
    @Resource
    private UserPointService userPointService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private SignUpMaterialService signUpMaterialService;
    @Resource
    private ArticleInteractiveService articleInteractiveService;
    @Resource
    private InfoClient infoClient;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private PayInvoiceSettingExtService payInvoiceSettingExtService;
    @Autowired
    private ActivitySettingTemplateService activitySettingTemplateService;
    @Autowired
    private HomeIconService homeIconService;
    @Autowired
    private ListColumnConfigService listColumnConfigService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CertService certService;
    @Autowired
    private CertAuditService certAuditService;
    @Autowired
    private AlbumService albumService;

    @Override
    public Map<String, Object> getList(int shId, Integer branchId, Boolean allowDonate, String title, Integer publishStatus, int page, int rows, Integer classificationId, Integer type, String year, Integer status, XhyPrincipal principal, Boolean myActivity) {
        if (principal.getAdminBranch() != 0) {
            branchId = principal.getAdminBranch();
        }
        TkChamberBranch chamberBranch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
        // 关键字
        if (StringUtils.isNotBlank(title)) {
            title = "%" + title + "%";
        }
        if (principal.getIsAdmin() <= 0) {
            throw new BizException("无访问权限");
        }
        //初始化时间参数
        Date startTime = null;
        Date endTime = null;
        boolean isStartTimeNull = false;
        if (StringUtils.isNotBlank(year)) {
            if (Constants.ACTIVITY_YEAR_SPECIAL.equals(year)) {
                isStartTimeNull = true;
            } else {
                startTime = DateUtil.parse(year, "yyyy");
                endTime = DateUtil.endOfYear(startTime);
            }
        }
        //查询活动
        PageHelper.startPage(page, rows);
        List<XhyActivity> activityList = activityMapper.getList(shId, branchId, allowDonate, title, type, publishStatus, classificationId, principal.getIsAdmin(), principal.getUserId(), startTime, endTime, isStartTimeNull, status, myActivity);
        if (null == activityList || activityList.isEmpty()) {
            return null;
        }
        //写入报名配置
        //signUpInfoService.setSignUpInfo(activityList);
        //写入报名人数
        setActivityRegisterSuccessCount(activityList, shId);
        List<Long> ids = activityList.stream().map(e -> e.getId().longValue()).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 3, ids);
        activityList.forEach(e -> {
            if (chamberBranch != null) {
                e.setBranchName(chamberBranch.getBranchName());
            }
            e.setTypeName(ActivityTypeEnum.getTypeName(e.getActivityType()).getTypeName());
            ArticleInteractiveData data = dataMap.get(e.getId().longValue());
            if (data != null) {
                e.setViewCount(data.getViews());
                e.setViewDisplay(data.getViewsDisplay());
            }
        });
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", activityList);
        map.put("total", ((int) PageInfo.of(activityList).getTotal()));
        return map;
    }

    private void setActivityRegisterSuccessCount(List<XhyActivity> activityList, int shId) {
        List<Long> suIds = activityList.stream().map(XhyActivity::getSuId).collect(Collectors.toList());
        Map<Long, Integer> registerAlreadyNum = signUpUserService.getActivityRegisterSuccessCount(shId, suIds);
        activityList.forEach(e -> e.setRegisterCount(registerAlreadyNum.get(e.getSuId())));
    }

    @EventListener(TagDeleteEvent.class)
    @Transactional(rollbackFor = Exception.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.ACTIVITY.getType())) {
            return;
        }
        List<XhyActivity> activities = activityMapper.getByClassificationId(event.getShId(), event.getTagId());
        if (CollUtil.isEmpty(activities)) {
            return;
        }
        List<XhyActivity> updates = new ArrayList<>(activities.size());
        for (XhyActivity activity : activities) {
            XhyActivity update = new XhyActivity();
            update.setId(activity.getId());
            update.setClassificationId(CommonUtil.removeIdFromCsv(activity.getClassificationId(), event.getTagId()));
            updates.add(update);
        }
        activityMapper.batchUpdateSelective(updates);
    }

    @EventListener(AlbumDeleteEvent.class)
    public void cleanAlbumId(AlbumDeleteEvent event) {
        activityMapper.cleanAlbumId(event.getShId(), event.getAlbumId());
    }

    @Override
    public XhyActivity getDetail(Integer id, Integer shId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(id);
        if (null == activity) {
            log.info("未找到活动详情：{},shId：{}", id, shId);
            throw new ValidateException("未找到活动详情！");
        }
        legacyMinaAssembler.enrichActivity(activity, signUpInfoService);
        enrichActivityDetailPresentation(activity, id, shId, activity.getSuId());
        return activity;
    }

    @Override
    public ActivityDetailVo getDetailVo(Integer id, Integer shId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(id);
        if (activity == null) {
            log.info("未找到活动详情：{},shId：{}", id, shId);
            throw new ValidateException("未找到活动详情！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(activity.getId().longValue(), SignUpTypeEnum.ACTIVITY.getType());
        Long signUpInfoId = signUpInfo == null ? null : signUpInfo.getId();
        enrichActivityDetailPresentation(activity, id, shId, signUpInfoId);
        legacyMinaAssembler.clearSignUpTransientFields(activity);
        ActivityDetailVo vo = new ActivityDetailVo();
        vo.setActivity(activity);
        vo.setSignUpInfo(signUpInfo);
        return vo;
    }

    @Override
    public ActivitySimpleDetailVo getWxActivitySimpleDetailVo(Integer id, Integer shId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(id);
        if (activity == null || activity.getPublishStatus() == 0 || activity.getDeleted() == 1) {
            throw new BizException(456, "活动已下线！");
        }
        XhyActivityInfo activityInfo = findByActivityId(shId, id);
        String disclaimer = activityInfo == null ? null : activityInfo.getDisclaimer();
        String cancelNotice = activityInfo == null ? null : activityInfo.getCancelNotice();
        return ActivitySimpleDetailVo.of(id, disclaimer, cancelNotice);
    }

    @Override
    public ActivityDetailVo getWxActivityDetailVo(Integer id, Integer shId, Long userId, String minaVersion) {
        ActivityDetailVo vo = getDetailVo(id, shId);
        XhyActivity activity = vo.getActivity();
        if (activity.getPublishStatus() == 0 || activity.getDeleted() == 1) {
            throw new BizException(456, "活动已下线！");
        }
        enrichWxActivityDetailForMina(vo, shId, userId, minaVersion);
        return vo;
    }

    /**
     * 小程序详情：支付设置、展示价、报名统计、证书与相册等用户态字段（写入 activity，报名配置仍在 signUpInfo）。
     */
    private void enrichWxActivityDetailForMina(ActivityDetailVo vo, Integer shId, Long userId, String minaVersion) {
        XhyActivity activity = vo.getActivity();
        XhySignUpInfo signUpInfo = vo.getSignUpInfo();
        payInvoiceSettingExtService.setActivitySetting(activity);
        // C 端详情只展示上线票种；全下线时 cost 为 0，与空列表一致按免费
        List<XhySignUpFee> feeList = activity.getFeeList();
        if (feeList == null) {
            feeList = new ArrayList<>();
            activity.setFeeList(feeList);
        } else {
            feeList.removeIf(fee -> Boolean.FALSE.equals(fee.getOnline()));
        }
        BigDecimal noMemberFee = minRegistrationTicketFee(feeList, false);
        BigDecimal memberFee = minRegistrationTicketFee(feeList, true);
        if (userId == null || userId == 0L) {
            activity.setCost(noMemberFee);
            normalizeActivityAlbumId(activity);
            return;
        }
        Long suId = signUpInfo == null ? null : signUpInfo.getId();
        if (suId != null) {
            activity.setRegisterCount(signUpRequestService.getSignUpRegisterCount(userId, suId) + signUpRequestPreService.countVisibleCompanyPreByUser(signUpInfo, userId, minaVersion));
            Map<Long, Integer> registerAlreadyNumMap = signUpUserService.getRegisterAlreadyNum(shId, Collections.singletonList(suId));
            activity.setRegistrationAlready(registerAlreadyNumMap.get(suId));
        } else {
            activity.setRegisterCount(0);
        }
        Integer certId = signUpInfo == null ? null : signUpInfo.getCertId();
        fillWxCertDisplayFields(activity, shId, userId, certId);
        boolean isMember = memberService.getIsMember(userId, true);
        activity.setCost(isMember ? memberFee : noMemberFee);
        normalizeActivityAlbumId(activity);
    }

    private BigDecimal minRegistrationTicketFee(List<XhySignUpFee> feeList, boolean memberPrice) {
        if (feeList == null || feeList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return feeList.stream().filter(e -> e.getFeeType() != null && e.getFeeType() == 0).map(e -> memberPrice ? e.getMemberFee() : e.getNoMemberFee()).filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
    }

    private void fillWxCertDisplayFields(XhyActivity activity, Integer shId, Long userId, Integer certId) {
        if (certId == null || certId <= 0) {
            return;
        }
        String certLevel = certService.getCertLevelByUserIdAndCertId(userId, certId);
        ZpCert cert = certService.getCertById(certId);
        activity.setCertLevel(certLevel == null ? "无等级" : certLevel);
        activity.setCertName(cert.getCertName());
        activity.setNeedUploadCert(certAuditService.getByCertId(shId, certId, 1) != null && certLevel == null);
    }

    private void normalizeActivityAlbumId(XhyActivity activity) {
        if (activity.getAlbumId() == null || activity.getAlbumId() == 0) {
            activity.setAlbumId(null);
            return;
        }
        TkAlbum album = albumService.findById(activity.getAlbumId());
        if (album == null || album.getPublishStatus() != 1) {
            activity.setAlbumId(null);
        }
    }

    @Override
    public List<ActivityListItemVo> buildActivityListItemVos(List<XhyActivity> activities) {
        if (activities == null || activities.isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> subjectIds = activities.stream().map(XhyActivity::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, XhySignUpInfo> signUpInfoMap = loadSignUpInfoMapByActivityIds(subjectIds);
        return activities.stream().map(activity -> {
            legacyMinaAssembler.clearSignUpTransientFields(activity);
            ActivityListItemVo vo = new ActivityListItemVo();
            vo.setActivity(activity);
            vo.setSignUpInfo(signUpInfoMap.get(activity.getId().longValue()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getListByCategorySnV3(Integer shId, Integer categorySn, Integer roleCode, Integer page, Integer limit, Integer branchId) {
        return wrapMapListWithActivityListItemVos(getListByCategorySn(shId, categorySn, roleCode, page, limit, branchId));
    }

    @Override
    public List<ActivityListItemVo> hotListV3(Integer shId) {
        return buildActivityListItemVos(hotList(shId));
    }

    @Override
    public Map<String, Object> getTopLatestActivityV3(Integer shId, Integer page, Integer limit) {
        return wrapMapListWithActivityListItemVos(getTopLatestActivity(shId, page, limit));
    }

    @Override
    public List<ActivityListItemVo> partyActivityV3(Integer shId, Integer page, Integer size) {
        return buildActivityListItemVos(partyActivity(shId, page, size));
    }

    private Map<String, Object> wrapMapListWithActivityListItemVos(Map<String, Object> source) {
        if (source == null) {
            return null;
        }
        Object listObj = source.get("list");
        if (!(listObj instanceof List)) {
            return source;
        }
        @SuppressWarnings("unchecked")
        List<XhyActivity> list = (List<XhyActivity>) listObj;
        Map<String, Object> resp = new HashMap<>(source);
        resp.put("list", buildActivityListItemVos(list));
        return resp;
    }

    private Map<Long, XhySignUpInfo> loadSignUpInfoMapByActivityIds(List<Integer> activityIds) {
        if (activityIds == null || activityIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(activityIds, SignUpTypeEnum.ACTIVITY.getType());
        if (signUpInfos == null || signUpInfos.isEmpty()) {
            return Collections.emptyMap();
        }
        return signUpInfos.stream().collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e, (a, b) -> a));
    }

    /**
     * Console/Admin 等活动详情展示用附加数据（与 legacy {@link #getDetail} 一致，但不回填报名 Transient 到 activity）。
     * 报名配置真源在 {@link XhySignUpInfo}，由 detailV3 的 signUpInfo 返回。
     */
    private void enrichActivityDetailPresentation(XhyActivity activity, Integer id, Integer shId, Long signUpInfoId) {
        // 旧版小程序详情直接切分配图字符串，空配图统一返回空串以兼容未升级客户端。
        activity.setThumbImg(StringUtils.defaultString(activity.getThumbImg()));
        activity.setTypeName(ActivityTypeEnum.getTypeName(activity.getActivityType()).getTypeName());
        if (activity.getBranchId() != null && activity.getBranchId() > 0) {
            TkChamberBranch branch = chamberBranchService.getById(activity.getBranchId());
            activity.setBranchName(branch.getBranchName());
        }
        if (activity.getHostUserId() != null) {
            XhyUser user = userService.getById(activity.getHostUserId());
            Optional.ofNullable(user).ifPresent(e -> activity.setHostUsername(e.getUsername()));
        }
        activity.setFeeList(getFeeList(id, shId));
        activity.setActivityLive(getLiveByActivityId(id));
        activity.setTencentMeeting(tencentMeetingService.getExistBySubjectId(activity.getId().longValue(), 2, 1, null));
        activity.setOrganizersConfigs(organizersConfigService.getAllByActivityId(shId, id));
        List<ZpActivityOrganizersConfig> organizersConfigs = activity.getOrganizersConfigs();
        if (organizersConfigs != null && !organizersConfigs.isEmpty()) {
            List<ZpActivityOrganizersConfig> filtered = organizersConfigs.stream().filter(e -> e.getOrganizersName() != null || e.getAnswer() != null).collect(Collectors.toList());
            activity.setOrganizersConfigs(filtered);
        }
        if (Arrays.asList(ActivityTypeEnum.LEVEL_EXAMINATION.getType(), ActivityTypeEnum.CHESS_MATCH.getType()).contains(activity.getActivityType())) {
            activity.setActivityJump(getExistJumpSetting(shId, activity.getId()));
        }
        if (activity.getAlbumId() == null || activity.getAlbumId() == 0) {
            activity.setAlbumId(null);
        }
        setActivityInfo(activity);
        if (activity.getCreateUserId() != null && activity.getCreateUserId() != 0L) {
            XhyUser user = userService.getById(activity.getCreateUserId());
            activity.setCreateUsername(user == null ? null : user.getUsername());
        }
        XhyPointRelation pointRelation = userPointService.findBySubjectId(activity.getId().longValue(), UserPointEnum.ACTIVITY_ACTIVE.getAutoType());
        if (pointRelation != null) {
            activity.setPointRuleId(pointRelation.getPointRuleId());
        }
        if (signUpInfoId != null) {
            int count = signUpMaterialService.countMaterials(shId, signUpInfoId);
            activity.setIsExistMaterial(count > 0);
        }
    }

    @Override
    public ZpActivityLive getLiveByActivityId(Integer id) {
        ZPExample example = new ZPExample(ZpActivityLive.class);
        example.or().andEqualTo("activityId", id).andEqualTo("deleted", 0);
        return activityLiveMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhySignUpGroup> getGroupList(Long suId) {
        return getGroupList(suId, null);
    }

    @Override
    public List<XhySignUpGroup> getGroupList(Long suId, Integer shId) {
        ZPExample example = new ZPExample(XhySignUpGroup.class);
        ZPExample.Criteria criteria = example.or();
        criteria.andEqualTo("suId", suId).andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return groupMapper.selectByExample(example);
    }

    @Override
    public void createGroup(XhySignUpGroup group) {
        assertGroupSignUpInfo(group.getShId(), group.getSuId());
        group.setId(SequenceUtils.getLongSequence());
        group.setCreateTime(new Date());
        group.setUpdateTime(new Date());
        groupMapper.insertSelective(group);
    }

    @Override
    public void updateGroup(XhySignUpGroup group) {
        // 编辑分组前按租户确认归属，避免用其他协会的分组 id 修改
        if (group.getShId() == null || groupMapper.selectByPrimaryKeyWithTenant(group.getId(), group.getShId()) == null) {
            throw new ValidateException("分组不存在！");
        }
        // suId 也必须属于当前租户，避免把分组挂到其他协会的报名配置下
        assertGroupSignUpInfo(group.getShId(), group.getSuId());
        group.setUpdateTime(new Date());
        groupMapper.updateByIdWithNull(group);
    }

    /**
     * 校验分组关联的报名配置属于当前租户，防止跨租户引用。
     */
    private void assertGroupSignUpInfo(Integer shId, Long suId) {
        if (shId == null || suId == null || signUpInfoService.getSignUpInfoByIdAndShId(suId, shId) == null) {
            throw new ValidateException("报名信息不存在！");
        }
    }

    @Override
    public void deleteGroup(Long groupId, Integer shId) {
        if (shId == null || groupMapper.selectByPrimaryKeyWithTenant(groupId, shId) == null) {
            throw new ValidateException("分组不存在！");
        }
        groupMapper.logicDeleteById(groupId);
    }

    @Override
    public List<Long> getGroupByIdCard(String idCard, Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo.getType() != 1) {
            return Collections.singletonList(0L);
        }
        XhyActivity activity = activityMapper.selectByPrimaryKey(signUpInfo.getSubjectId());
        if (!ActivityTypeEnum.hasGroups().contains(activity.getActivityType())) {
            return Collections.singletonList(0L);
        }
        boolean validCard = IdcardUtil.isValidCard(idCard);
        if (!validCard) {
            throw new ValidateException("身份证号码不合法！");
        }
        Date birthDate = IdcardUtil.getBirthDate(idCard);
        int gender = IdcardUtil.getGenderByIdCard(idCard);
        ZPExample example = new ZPExample(XhySignUpGroup.class);
        example.or().andEqualTo("suId", suId).andIn("gender", Arrays.asList(gender == 1 ? 1 : 2, 0)).andLessThanOrEqualTo("startBirthday", birthDate).andGreaterThanOrEqualTo("endBirthday", birthDate).andEqualTo("deleted", 0);
        List<XhySignUpGroup> group = groupMapper.selectByExample(example);
        if (group == null) {
            throw new ValidateException("未找到对应的组别！");
        }
        return group.stream().map(XhySignUpGroup::getId).collect(Collectors.toList());
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return new ArrayList<>(0);
        }
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        if (chamberSetting == null) {
            throw new ValidateException("参数错误！");
        }
        return selectWxListByCategorySn(shId, null, keyword, null, chamberSetting.getShowOverActivity()).stream().map(e -> {
            SearchResultVO resultVO = new SearchResultVO();
            BeanUtils.copyProperties(e, resultVO);
            resultVO.setResultType(2);
            resultVO.setId(e.getId());
            return resultVO;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> importRaceResults(Integer activityId, Integer shId, MultipartFile file, Boolean cover) throws IOException {
        if (getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(activityId.longValue(), 1);
        Long suId = signUpInfo.getId();
        Map<String, Object> agendaUsers = signUpUserService.getAgendaUsers(suId, null, null, 1, 0, null);
        List<AgendaUserVo> agendaUserVoList = Convert.convert(new TypeReference<List<AgendaUserVo>>() {
        }, agendaUsers.get("list"), new ArrayList<>());
        List<String> scanCodeList = agendaUserVoList.stream().map(AgendaUserVo::getScanCode).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        List<String> agendaNameList = agendaUserVoList.stream().map(AgendaUserVo::getAgendaName).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        Map<String, List<AgendaUserVo>> agendaMap = agendaUserVoList.stream().filter(e -> StringUtils.isNotBlank(e.getScanCode())).collect(Collectors.groupingBy(AgendaUserVo::getScanCode));
        Map<String, Object> errorMap = new HashMap<>();
        List<ZpActivityAgendaUser> importData = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), RaceResultsImportDto.class, new RaceResultsImportListener(cover, signUpUserService, scanCodeList, suId, agendaMap, agendaNameList, errorMap, importData));
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
        String importDataKey = "race_result_import_key:" + shId + ":" + activityId + ":" + UUIDGen.getUUID();
        redisUtil.set(importDataKey, importData, 30);
        errorMap.put("importDataKey", importDataKey);
        errorMap.put("importDataNum", importData.size());
        return errorMap;
    }

    @Override
    public int importRaceResultsData(String importKey, Integer shId) {
        // 导入数据 key 带租户前缀，禁止用其他协会生成的 key 落数据
        if (importKey == null || shId == null || !importKey.startsWith("race_result_import_key:" + shId + ":")) {
            throw new ValidateException("导入数据已失效，请重新导入");
        }
        Object o = redisUtil.get(importKey);
        if (!redisUtil.hasKey(importKey)) {
            throw new ValidateException("长时间未操作，请重新导入");
        }
        List<ZpActivityAgendaUser> importData = Convert.convert(new TypeReference<List<ZpActivityAgendaUser>>() {
        }, o);
        if (!importData.isEmpty()) {
            activityAgendaService.batchUpdateAgendaUser(importData);
            redisUtil.del(importKey);
            return importData.size();
        }
        return 0;
    }

    @Override
    public Map<String, Object> getListByCategorySnToPc(Integer mappingShId, String categorySn, String title, Integer branchId, Integer page, Integer size) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(mappingShId);
        if (chamberSetting == null) {
            throw new ValidateException("参数错误！");
        }
        PageHelper.startPage(page, size);
        // 关键词统一 trim：接口入参可能带首尾空格；空串等价于不过滤（SQL 里已有 title like 条件）
        String keyword = StringUtils.isBlank(title) ? null : title.trim();
        List<XhyActivity> activities = selectPcListByCategorySn(mappingShId, categorySn, keyword, branchId, chamberSetting.getShowOverActivity());
        // 状态角标要判「报名已满」，先批量补已报名人数（只查报名期内且有限额的活动，见方法注释）
        fillPcActivityRegisterCount(mappingShId, activities);
        List<HomeModuleItem> list = 
        // 官网卡片状态角标：与小程序活动列表同一口径，前端只按状态码渲染文案
        activities.stream().map(e -> {
            HomeModuleItem item = HomeModuleItemSupport2.fromActivity(e, CategoryEnum.ACTIVITY.getCategorySn());
            item.setStatusCode(PcActivityStatusSupport.resolve(e));
            return item;
        }).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(activities).getTotal()));
        map.put("list", list);
        return map;
    }

    /**
     * 官网活动列表补「已报名人数」，只用于状态角标的「报名已满」判断。
     *
     * <p>只有「报名期内 + 设置了名额上限」的活动才可能命中 204，其余活动一律不查：
     * 该接口被官网首页活动模块共用，避免给公开页白加查询。计数失败按未满处理（不阻断列表）。</p>
     *
     * <p>不复用 setAlreadyRegisterCount：它内部走 legacyMinaAssembler，该类注明禁止在 PcWeb 路径使用。
     * 本方法保持 private：数据源路由只切 public 方法，一旦公开且不是 get 前缀会被判成写库。</p>
     */
    private void fillPcActivityRegisterCount(Integer shId, List<XhyActivity> activities) {
        if (activities == null || activities.isEmpty()) {
            return;
        }
        Date now = new Date();
        // 列表 SQL 已 INNER JOIN 报名配置行，suId 一定带出来；只有可能满员的活动才取数
        List<Long> suIds = activities.stream().filter(activity -> isSignUpWindowWithLimit(activity, now)).map(XhyActivity::getSuId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (suIds.isEmpty()) {
            return;
        }
        try {
            Map<Long, Integer> registerCountMap = signUpUserBasicService.getRegisterAlreadyNum(shId, suIds);
            activities.forEach(activity -> activity.setRegistrationAlready(registerCountMap.get(activity.getSuId())));
        } catch (Exception e) {
            // 人数只影响「报名已满」角标：查失败按未满展示，不能让整个公开列表 500
            log.warn("官网活动列表补报名人数失败，按未满处理, shId={}, suIds={}", shId, suIds, e);
        }
    }

    /**
     * 是否处于报名期内且设置了名额上限：只有这种活动才可能命中「报名已满(204)」。
     */
    private boolean isSignUpWindowWithLimit(XhyActivity activity, Date now) {
        Integer limit = activity.getRegistrationNum();
        Date signUpStart = activity.getRegistrationBeginsTime();
        Date signUpEnd = activity.getRegistrationEndTime();
        if (limit == null || limit <= 0 || signUpEnd == null || !now.before(signUpEnd)) {
            return false;
        }
        // 报名开始时间缺失时按已开始处理，与状态计算里「结束时间没到就算报名中」的口径保持一致
        return signUpStart == null || !now.before(signUpStart);
    }

    @Override
    public Map<String, Object> getAuditList(Integer shId, Integer auditStatus, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>(2);
        PageHelper.startPage(page, size);
        List<XhyAuditRecord> activityAuditRecords = auditRecordService.getAuditRecords(shId, AuditSubjectOperateEnum.ACTIVITY_AUDIT.getSubjectType(), auditStatus);
        if (activityAuditRecords == null || activityAuditRecords.isEmpty()) {
            return result;
        }
        // 查询 分会映射
        Map<Integer, String> branchMap = branchService.getBranchMap(shId, true);
        // 查询栏目
        Map<Integer, String> tagIdNameMap = classificationService.getTagIdNameMap(shId, ClassificationTypeEnum.ACTIVITY.getType());
        // 收集提交人和审核人id
        List<Long> userIds = activityAuditRecords.stream().flatMap(article -> Stream.of(article.getCommitUser(), article.getAuditUser())).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> idMapUser = MemberUserService.getByIds(userIds);
        // 从活动上提取字段
        List<Integer> activityIds = activityAuditRecords.stream().map(e -> e.getSubjectId().intValue()).collect(Collectors.toList());
        List<XhyActivity> activityList = getByIds(activityIds);
        Map<Integer, XhyActivity> idMapActivity = activityList.stream().collect(Collectors.toMap(XhyActivity::getId, e -> e));
        // 根据审核记录 制作返回结果实体
        List<ActivityAuditVo> auditVoList = 
        // 总会和分会审核集中处理
        // 设置 提交人 和 审核人信息
        activityAuditRecords.stream().map(e -> {
            ActivityAuditVo vo = new ActivityAuditVo();
            BeanUtils.copyProperties(e, vo);
            XhyActivity activity = idMapActivity.getOrDefault(e.getSubjectId().intValue(), new XhyActivity());
            vo.setActivityType(activity.getActivityType());
            vo.setThumbImg(activity.getThumbImg());
            vo.setActivityAddress(activity.getActivityAddress());
            vo.setActivityStartTime(activity.getActivityStartTime());
            vo.setOrganizersIntroduction(activity.getOrganizersIntroduction());
            vo.setArticle(activity.getArticle());
            vo.setAuditId(e.getId());
            vo.setActivityId(e.getSubjectId().intValue());
            vo.setBranchName(branchMap.get(e.getBranchId()));
            vo.setCategoryName(CommonUtil.joinNamesByCsvIds(activity.getClassificationId(), tagIdNameMap, "、"));
            vo.setSubmitUserName(idMapUser.getOrDefault(e.getCommitUser(), new XhyUser()).getUsername());
            vo.setAuditUserName(idMapUser.getOrDefault(e.getAuditUser(), new XhyUser()).getUsername());
            return vo;
        }).collect(Collectors.toList());
        result.put("total", ((int) PageInfo.of(activityAuditRecords).getTotal()));
        result.put("list", auditVoList);
        return result;
    }

    @Override
    public void auditActivity(int activityId, Integer shId, Integer auditStatus, String rejectReason) {
        // 审核前先按租户确认活动归属，避免用其他协会的活动 id 审核
        if (getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        XhyActivity activity = new XhyActivity();
        activity.setId(activityId);
        activity.setAuditStatus(auditStatus);
//        activity.setPublishStatus(auditStatus == 1 ? 1 : 0);
        Date time = new Date();
        activity.setPublishTime(time);
        activity.setRejectReason(rejectReason);
        activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public List<XhyActivity> getByStartTime(Integer shId, DateTime startTime, DateTime endTime) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andBetween("activityStartTime", startTime, endTime);
        List<XhyActivity> activities = activityMapper.selectByExample(example);
        legacyMinaAssembler.enrichActivities(activities, signUpInfoService);
        return activities;
    }

    @Override
    public void cleanAlbumId(int shId, int albumId) {
        activityMapper.cleanAlbumId(shId, albumId);
    }

    @Override
    public XhyActivityPrinterSetting getPrinterSetting(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(XhyActivityPrinterSetting.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId);
        return printerSettingMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void savePrinterSetting(XhyActivityPrinterSetting printerSetting) {
        XhyActivityPrinterSetting exist = getPrinterSetting(printerSetting.getShId(), printerSetting.getActivityId());
        if (exist == null) {
            printerSetting.setCreateTime(new Date());
            printerSetting.setUpdateTime(new Date());
            printerSettingMapper.insertSelective(printerSetting);
        } else {
            printerSetting.setId(exist.getId());
            printerSetting.setUpdateTime(new Date());
            printerSettingMapper.updateByPrimaryKeySelective(printerSetting);
        }
    }

    @Override
    public XhyActivity getById(Integer activityId) {
        return activityMapper.selectByPrimaryKey(activityId);
    }

    @Override
    public XhyActivity getByIdAndShId(Integer activityId, Integer shId) {
        if (activityId == null || shId == null) {
            return null;
        }
        return activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
    }

    @Override
    public String getThirdAuthToken(HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        if (principal == null || principal.getId() == null) {
            throw new ValidateException("非法请求！");
        }
        // 查出对应三方的secret 返回给前端的token需要对称加密
        ZpOpenAccount openAccount = openAccountService.getOpenAccount();
        if (openAccount == null || StringUtils.isBlank(openAccount.getAppSecret())) {
            throw new ValidateException("未找到开放的三方账户信息！");
        }
        // 生成对应 随机token
        String tokenValue = RandomUtil.randomString(RandomUtil.BASE_CHAR_NUMBER + RandomUtil.BASE_CHAR.toUpperCase(), 27);
        redisUtil.set(Constants.THIRD_AUTH_TOKEN + tokenValue, principal.getUserId(), 2 * 60);
        // 根据查询出来的三方账户的secret对tokenValue加密再返回
        SymmetricCrypto aes = new SymmetricCrypto(SymmetricAlgorithm.AES, openAccount.getAppSecret().getBytes());
        return aes.encryptHex(tokenValue);
    }

    @Override
    public XhyActivity getSimpleActivityDetail(Integer activityId, Integer shId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        if (activity == null || activity.getPublishStatus() == 0 || activity.getDeleted() == 1) {
            throw new BizException(456, "活动已下线！");
        }
        legacyMinaAssembler.enrichActivity(activity, signUpInfoService);
        // 设置免责声明等信息
        setActivityInfo(activity);
        return activity;
    }

    @Override
    public Map<String, Object> getCollectPayInfo(Integer shId, Integer activityId) {
        Map<String, Object> info = new LinkedHashMap<>();
        XhyActivity activity = getByIdAndShId(activityId, shId);
        // 收款码永久有效，活动删除后仍可能被扫：不可付时返回原因而不是抛异常，页面据此展示提示
        if (activity == null || (activity.getDeleted() != null && activity.getDeleted() != 0)) {
            info.put("activityId", activityId);
            info.put("canPay", false);
            info.put("reason", "活动不存在或已删除");
            return info;
        }
        info.put("activityId", activity.getId());
        info.put("title", activity.getTitle());
        info.put("activityStartTime", activity.getActivityStartTime());
        info.put("activityEndTime", activity.getActivityEndTime());
        info.put("canPay", true);
        info.put("reason", "");
        return info;
    }

    @Override
    public Map<String, Object> getMmsListByCategorySn(Integer shId, Long userId, Integer categorySn, Integer roleCode, Integer page, Integer limit, Integer branchId) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        if (chamberSetting == null) {
            throw new ValidateException("参数错误！");
        }
        PageHelper.startPage(page, limit);
        List<XhyActivity> list = selectWxListByCategorySn(shId, categorySn, null, branchId, chamberSetting.getShowOverActivity());
        if (list != null && !list.isEmpty()) {
            List<Integer> subjectIds = list.stream().map(XhyActivity::getId).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, XhySignUpInfo> signUpInfoMap = loadSignUpInfoMapByActivityIds(subjectIds);
            List<Long> suIds = signUpInfoMap.values().stream().map(XhySignUpInfo::getId).filter(Objects::nonNull).collect(Collectors.toList());
            List<XhySignUpUser> signUpUsers = signUpUserService.findByUserIdAndSuIds(shId, userId, suIds);
            List<Long> hasSignUpIds = new ArrayList<>();
            if (signUpUsers != null && !signUpUsers.isEmpty()) {
                hasSignUpIds = signUpUsers.stream().map(XhySignUpUser::getSuId).collect(Collectors.toList());
            }
            for (XhyActivity item : list) {
                if (item == null) {
                    continue;
                }
                if (StringUtils.isNotEmpty(item.getThumbImg())) {
                    item.setThumbImg((item.getThumbImg().split(","))[0]);
                }
                XhySignUpInfo signUpInfo = signUpInfoMap.get(item.getId().longValue());
                Long suId = signUpInfo == null ? null : signUpInfo.getId();
                item.setHandSigned(suId != null && hasSignUpIds.contains(suId) ? ActivitySignTypeEnum.HAND.getKey() : ActivitySignTypeEnum.CLOSE.getKey());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return wrapMapListWithActivityListItemVos(map);
    }

    @Override
    public ActivityDetailVo getMmsActivityDetailVo(Integer shId, Integer id) {
        ActivityDetailVo vo = getDetailVo(id, shId);
        TkActivityWxacode activityCode = wxCodeService.selectByActivityId(shId, id);
        vo.setWxacode(activityCode == null ? null : activityCode.getRegisterCode());
        XhySignUpInfo signUpInfo = vo.getSignUpInfo();
        if (signUpInfo != null && signUpInfo.getId() != null) {
            Map<Long, Integer> registrationAlready = signUpUserService.getRegisterAlreadyNum(shId, Collections.singletonList(signUpInfo.getId()));
            vo.getActivity().setRegistrationAlready(registrationAlready.get(signUpInfo.getId()));
        }
        return vo;
    }

    @Override
    public ActivityDetailVo getPcWebActivityDetailVo(Integer mappingShId, Integer id) {
        ActivityDetailVo vo = getDetailVo(id, mappingShId);
        XhyActivity activity = vo.getActivity();
        if (activity == null || !activity.getPublicStatus() || activity.getDeleted() == 1 || activity.getPublishStatus() == 0 || !activity.getShId().equals(mappingShId)) {
            return null;
        }
        TkActivityWxacode activityCode = wxCodeService.selectByActivityId(mappingShId, id);
        vo.setWxacode(activityCode == null ? null : activityCode.getRegisterCode());
        return vo;
    }

    @Override
    public Boolean canHandSign(Integer shId, Integer activityId, Long userId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        if (activity == null || activity.getDeleted() == 1 || activity.getHandSigned() != null && !ActivitySignTypeEnum.CLOSE.getKey().equals(activity.getHandSigned())) {
            return false;
        }
        if (activity.getActivityStartTime() != null && activity.getActivityStartTime().after(new Date())) {
            return false;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            return false;
        }
        XhySignUpUser effectiveUser = signUpUserService.getUserLastSignUp(shId, signUpInfo.getId(), userId);
        if (effectiveUser == null) {
            return false;
        }
        // 已报名
        return effectiveUser.getRegistrationStatus() == 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVoteGroup(Integer shId, Integer activityId, Long groupId) {
        //校验表决分组是否能绑定
        checkVoteGroup(shId, groupId, activityId);
        //更新活动信息
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        Long oldVoteGroup = activity.getVoteClassification();
        activity.setVoteClassification(groupId);
        activityMapper.updateByPrimaryKeySelective(activity);
        //关联单次表决 需要将表决项置为待表决
        if (groupId > 0) {
            XhyVoteGroup voteGroup = voteService.groupDetail(shId, groupId);
            AssertUtils.error(voteGroup == null, "表决信息不存在！");
            if (voteGroup.getVoteStyle() == 1) {
                voteService.batchUpdateVoteStatus(groupId, VoteStatusEnum.NOT_STARTED.getKey());
            }
        } else {
            //解除绑定，将表决状态改成进行中，不然小程序不显示未开始的表决事项
            voteService.batchUpdateVoteStatus(oldVoteGroup, VoteStatusEnum.PROCESSING.getKey());
        }
    }

    @Override
    public List<ZpVote> getVoteInfo(Integer shId, Integer activityId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        AssertUtils.error(activity == null, "未找到对应的活动信息！");
        if (activity.getVoteClassification() == 0) {
            return null;
        }
        return voteService.getVoteList(shId, null, activity.getVoteClassification(), null);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getVoteCode(Integer shId, Integer activityId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        AssertUtils.error(activity == null, "未找到对应的活动信息！");
        if (activity.getVoteClassification() == 0) {
            return null;
        }
        return voteService.freshVoteCode(shId, activity.getVoteClassification());
    }

    @Override
    public void updateSignUpCardConfig(Integer activityId, Integer shId, String signUpCardConfig) {
        if (getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        activityMapper.updateSignUpCardConfig(activityId, signUpCardConfig);
    }

    private void checkVoteGroup(Integer shId, Long groupId, Integer activityId) {
        if (groupId == 0) {
            return;
        }
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andEqualTo("voteClassification", groupId).andEqualTo("deleted", 0).andNotEqualTo("id", activityId);
        XhyActivity exist = activityMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("表决分组已绑定到活动：{}！", exist.getTitle());
        }
    }

    /**
     * 设置活动信息
     *
     * @param activity 活动设置
     */
    private void setActivityInfo(XhyActivity activity) {
        if (activity == null || activity.getId() == null || activity.getShId() == null) {
            return;
        }
        XhyActivityInfo activityInfo = findByActivityId(activity.getShId(), activity.getId());
        if (activityInfo == null) {
            return;
        }
        activity.setDisclaimer(activityInfo.getDisclaimer());
        activity.setRegistrationNotice(activityInfo.getRegistrationNotice());
        activity.setCancelNotice(activityInfo.getCancelNotice());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Integer id, Integer shId) {
        infoClient.deleteByArticleId(id, 14);
        infoClient.deleteByLinkId(id.toString(), 5, shId);
        XhyActivity activity = new XhyActivity();
        activity.setDeleted(1);
        activity.setOnHot(false);
        activity.setId(id);
        int result = activityMapper.updateByPrimaryKeySelective(activity);
        userPointService.clearPointRelation(id.longValue(), UserPointEnum.ACTIVITY_ACTIVE);
        signUpUserService.deleteBySubjectIdAndType(shId, id.longValue());
        commentService.deleteBySubjectIdAndType(id, 1);
        organizersConfigService.logicDeleteByActivityId(shId, activity.getId());
        signUpInfoService.deleteBySubjectId(id.longValue(), shId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publish(Integer id, Integer shId) {
        infoClient.updatePublishStatusByLinkId(shId, id, 5, 1);
        infoClient.updatePublishStatusByArticleId(id, 14, 1);
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setPublishTime(new Date());
        activity.setPublishStatus(1);
        return activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int notPublish(Integer id, Integer shId) {
        infoClient.updatePublishStatusByLinkId(shId, id, 5, 0);
        infoClient.updatePublishStatusByArticleId(id, 14, 0);
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setPublishStatus(0);
        return activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public int cancel(Integer id, Integer shId) {
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setPublishStatus(-1);
        activity.setOnHot(false);
        return activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public int notCancel(Integer id, Integer shId) {
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setPublishStatus(1);
        return activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int addActivityWithAgenda(XhyActivity activity, Integer oldId) {
        Date now = new Date();
        activity.setThumbImg(StringUtils.defaultString(activity.getThumbImg()));
        activity.setPointActive(activity.getPointContribution());
        if (activity.getPublishStatus() == 1 && activity.getPublishTime() == null) {
            activity.setPublishTime(now);
        }
        if (activity.getShowRegisters() == null) {
            activity.setShowRegisters(false);
        }
        if (activity.getShowRegistersType() == null) {
            activity.setShowRegistersType(false);
        }
        //将活动信息保存到数据库
        activity.setClassificationId(CommonUtil.normalizeCsvIds(activity.getClassificationId()));
        activityMapper.insertSelective(activity);
        //保存报名信息
        addSignUpInfo(activity, oldId);
        int id = activity.getId();
        //活动组织者自定义配置信息
        if (activity.getOrganizersConfigs() != null && !activity.getOrganizersConfigs().isEmpty()) {
            List<ZpActivityOrganizersConfig> organizersConfigs = activity.getOrganizersConfigs();
            organizersConfigs.forEach(e -> e.setActivityId(id));
            organizersConfigService.batchInsert(organizersConfigs);
        }
        //保存或者编辑免责声明
        saveOrUpdateDisclaimer(activity);
        //给活动增加议程
        addAgendaIfNecessary(activity);
        //给活动增加live现场
        addLiveIfNecessary(activity, now);
        //计算活动费用
        addActivityFeeIfNecessary(activity, now, oldId != null);
        //腾讯会议
        addTencentMeetingIfNecessary(activity);
        //活动跳转配置
        addOrUpdateJumpIfNecessary(activity, oldId != null);
        //活动分组
        addGroupIfNecessary(activity);
        //初始化活动资源分配
        activityResourceService.initActivityResource(activity.getShId(), activity.getId());
        //积分规则
        userPointService.addPointRelation(activity.getPointRuleId(), activity.getId().longValue(), UserPointEnum.ACTIVITY_ACTIVE);
        activityMapper.updateByPrimaryKeySelective(activity);
        // 生成活动微信二维码：发布事件，由监听器在**事务提交后**异步生成
        // （微信生成码 + 上传 COS 是外部调用，放在保存事务里会把事务拖住；2026-09-24 线上 DAS「事务未提交」现场）
        applicationContext.publishEvent(new WxCodeGenEvent(activity.getShId(), WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(), (long) id));
        return id;
    }

    /**
     * 新增/复制活动时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 activity 实体）。
     */
    public void addSignUpInfo(XhyActivity activity, Integer oldId) {
        if (oldId != null) {
            addSignUpInfoWhenCopyActivity(oldId, activity);
            return;
        }
        XhySignUpInfo signUpInfo = new XhySignUpInfo();
        signUpInfo.setId(SequenceUtils.getLongSequence());
        signUpInfo.setCreateTime(new Date());
        // 先套模板/平台默认（按登录身份），再按添加页已填字段覆盖
        activitySettingTemplateService.saveNewActivitySettings(activity, resolveAdminPrincipalQuietly());
        initSignUpInfoFromAddPage(activity, signUpInfo);
        // 报名缴费时段：添加页与模板预填都可能带值，落库前统一严格校验（成对 / HH:mm / 开始早于结束）。
        // 不校验的话脏值会静默入库：运行时按"不限制"放行（配置看着生效实际没生效），
        // 事后管理员在报名设置页保存又会被 updateById 的校验挡住，整页报名设置都改不了。
        RegPayTimeUtils.assertValidConfig(signUpInfo);
        Long formId = dealForm(activity, null);
        signUpInfo.setFormId(formId);
        Long expertForm = formService.createForm(activity.getShId(), 1, activity.getTitle());
        signUpInfo.setExpertForm(expertForm);
        signUpInfoMapper.insertSelective(signUpInfo);
        activity.setSuId(signUpInfo.getId());
        savePayForNewActivity(activity);
    }

    /**
     * 复制活动：从原报名配置行复制（不含票种，票种由 ActivityService 写入）；新建专家表单。
     */
    private void addSignUpInfoWhenCopyActivity(Integer oldActivityId, XhyActivity activity) {
        XhySignUpInfo oldSignUp = signUpInfoService.getSignUpInfoBySubjectIdAndType(oldActivityId.longValue(), SignUpTypeEnum.ACTIVITY.getType());
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(oldSignUp.getId());
        AssertUtils.error(signUpInfo == null, "报名信息不存在！");
        if (signUpInfo.getFormId() != null) {
            XhyForm form = formService.getForm(signUpInfo.getFormId());
            if (form != null) {
                // 与创建活动套用模板同一路径：事务内 copyForm，不把来源表单直接挂到新报名行
                signUpInfo.setFormId(formService.copyForm(form.getId(), activity.getTitle()));
            }
        }
        long newSuId = SequenceUtils.getLongSequence();
        Date now = new Date();
        signUpInfo.setId(newSuId);
        signUpInfo.setCreateTime(now);
        signUpInfo.setUpdateTime(now);
        signUpInfo.setSubjectId(activity.getId().longValue());
        signUpInfo.setTitle(activity.getTitle());
        signUpInfo.setExpertForm(formService.createForm(activity.getShId(), 1, activity.getTitle()));
        signUpInfoMapper.insertSelective(signUpInfo);
        activity.setSuId(newSuId);
    }

    private Long dealForm(XhyActivity activity, Integer oldId) {
        if (oldId != null) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(oldId.longValue(), 1);
            AssertUtils.error(signUpInfo == null, "未找到原活动报名配置！");
            return formService.copyForm(signUpInfo.getFormId(), activity.getTitle());
        }
        SubjectEnum subjectType = ActivityTypeEnum.getTypeName(activity.getActivityType()).getSubjectForm();
        Long sourceFormId = activity.getPendingFormId();
        if (sourceFormId != null) {
            XhyForm form = formService.getForm(sourceFormId);
            AssertUtils.error(form == null || !activity.getShId().equals(form.getShId()), "报名表单无效");
            // 与复制活动 addSignUpInfoWhenCopyActivity 一致：事务内 copyForm，不把模板母本直接挂到报名行
            return formService.copyForm(sourceFormId, activity.getTitle());
        }
        // 不再从协会默认表单复制，未选模板时用系统字段
        return formService.initForm(activity.getShId(), subjectType, 1);
    }

    /**
     * 添加活动：字段来自 activityAdd 请求体（添加页可见项）。
     * 完整报名规则在编辑页通过 /signUp/updateSignInfo 配置。
     */
    private void initSignUpInfoFromAddPage(XhyActivity activity, XhySignUpInfo signUpInfo) {
        Date now = new Date();
        signUpInfo.setUpdateTime(now);
        signUpInfo.setTitle(activity.getTitle());
        signUpInfo.setShId(activity.getShId());
        signUpInfo.setType(SignUpTypeEnum.ACTIVITY.getType());
        if (activity.getId() != null) {
            signUpInfo.setSubjectId(activity.getId().longValue());
        }
        signUpInfo.setStartTime(activity.getRegistrationBeginsTime());
        signUpInfo.setEndTime(activity.getRegistrationEndTime());
        signUpInfo.setRegistrationLimit(activity.getRegistrationNum());
        if (activity.getCertId() != null && activity.getCertId() > 0) {
            signUpInfo.setCertId(activity.getCertId());
        }
        signUpInfo.setOpenDiscount(activity.getOpenDiscount());
        signUpInfo.setOpenOfferDiscount(activity.getOpenOfferDiscount());
        //多人报名人数限制
        signUpInfo.setMultiRegisterLimit(activity.getMultiRegisterLimit());
        //报名时必须具有的证书id
        signUpInfo.setNeedCertId(activity.getNeedCertId());
        // 平台默认或模板已灌到 activity，缺省再兜底，保证报名行带上审核/多人报名
        JSONObject defaults = ActivitySettingDefaults.buildSettings();
        signUpInfo.setNeedAudit(activity.getNeedAudit() != null ? activity.getNeedAudit() : defaults.getInteger("needAudit"));
        signUpInfo.setCanMultiRegister(activity.getCanMultiRegister() != null ? activity.getCanMultiRegister() : defaults.getBoolean("canMultiRegister"));
        signUpInfo.setCanImportRegister(activity.getCanImportRegister() != null ? activity.getCanImportRegister() : defaults.getBoolean("canImportRegister"));
        signUpInfo.setCanCancel(activity.getCanCancel() != null ? activity.getCanCancel() : defaults.getBoolean("canCancel"));
        signUpInfo.setCanSelfRegister(activity.getCanSelfRegister() != null ? activity.getCanSelfRegister() : defaults.getBoolean("canSelfRegister"));
        signUpInfo.setCanCompanyRegister(activity.getCanCompanyRegister() != null ? activity.getCanCompanyRegister() : defaults.getBoolean("canCompanyRegister"));
        signUpInfo.setCompanyAuditRequired(activity.getCompanyAuditRequired() != null ? activity.getCompanyAuditRequired() : defaults.getBoolean("companyAuditRequired"));
        signUpInfo.setCanCodeBuy(activity.getCanCodeBuy() != null ? activity.getCanCodeBuy() : defaults.getBoolean("canCodeBuy"));
        signUpInfo.setLiveAudit(activity.getLiveAudit() != null ? activity.getLiveAudit() : defaults.getBoolean("liveAudit"));
        signUpInfo.setOpenDiscount(activity.getOpenDiscount() != null ? activity.getOpenDiscount() : defaults.getBoolean("openDiscount"));
        // 任职折扣缺省取平台默认（关闭），保证存量模板/添加页未传时不会自动开启
        signUpInfo.setOpenOfferDiscount(activity.getOpenOfferDiscount() != null ? activity.getOpenOfferDiscount() : defaults.getBoolean("offerDiscount"));
        signUpInfo.setPayAfterAudit(activity.getPayAfterAudit() != null ? activity.getPayAfterAudit() : defaults.getBoolean("payAfterAudit"));
        signUpInfo.setGroupDiscountEnable(activity.getGroupDiscountEnable() != null ? activity.getGroupDiscountEnable() : defaults.getBoolean("groupDiscountEnable"));
        signUpInfo.setGroupDiscountNum(activity.getGroupDiscountNum() != null ? activity.getGroupDiscountNum() : defaults.getInteger("groupDiscountNum"));
        signUpInfo.setGroupDiscount(activity.getGroupDiscount() != null ? activity.getGroupDiscount() : defaults.getBigDecimal("groupDiscount"));
        signUpInfo.setGroupPreferType(activity.getGroupPreferType() != null ? activity.getGroupPreferType() : defaults.getInteger("groupPreferType"));
        signUpInfo.setExpertShow(activity.getExpertShow() != null ? activity.getExpertShow() : defaults.getBoolean("expertShow"));
        signUpInfo.setBlacklistTag(activity.getBlacklistTag());
        signUpInfo.setFeeRemark(activity.getFeeRemark());
        Integer certAwardCondition = activity.getCertAwardCondition();
        if (certAwardCondition == null) {
            boolean needSignCredit = activity.getNeedSignCredit() != null ? activity.getNeedSignCredit() : defaults.getBoolean("needSignCredit");
            certAwardCondition = needSignCredit ? 3 : 1;
        }
        AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3, "活动自动发证条件不正确");
        if (certAwardCondition == 3 && !Integer.valueOf(1).equals(activity.getNeedSign())) {
            certAwardCondition = 1;
        }
        signUpInfo.setCertAwardCondition(certAwardCondition);
        signUpInfo.setNeedSignCredit(certAwardCondition == 3);
        // 报名缴费时段（每天 HH:mm）：来自添加页填写或模板快照预填，空表示不限制
        signUpInfo.setRegPayStartTime(activity.getRegPayStartTime());
        signUpInfo.setRegPayEndTime(activity.getRegPayEndTime());
        activity.setSuId(signUpInfo.getId());
    }

    /**
     * 创建活动时写入支付开票；默认开微信支付时有商户则绑定，无账户保持 -1 不阻断
     */
    private void savePayForNewActivity(XhyActivity activity) {
        JSONObject payJson = activity.getPaySet();
        if (payJson == null) {
            payJson = ActivitySettingDefaults.buildPaySet();
        }
        ZpPayInvoiceSetting pay = payJson.toJavaObject(ZpPayInvoiceSetting.class);
        pay.setId(null);
        pay.setShId(activity.getShId());
        pay.setSubjectId(activity.getId().longValue());
        pay.setType(OrderTypeEnum.ACTIVITY_FEE.getOrderType());
        pay.setDeleted(false);
        // toJavaObject 遇到数组/非字符串时会丢掉 invoiceName，再按快照补一次
        pay.setInvoiceName(InvoiceNameUtils.normalizeInvoiceName(payJson.get("invoiceName")));
        if (pay.getCanInvoice() == null) {
            pay.setCanInvoice(ActivitySettingDefaults.CAN_INVOICE_ALL);
        }
        if (pay.getPayAccountId() == null) {
            pay.setPayAccountId(-1);
        }
        // 协会已开通微信商户则绑默认账户，否则保持 -1
        bindDefaultWxPayAccountIfNeeded(activity.getShId(), pay, payJson);
        payInvoiceSettingService.saveSetting(pay);
    }

    /**
     * 快照/平台默认开启微信支付时绑定商户。优先独立商户 type=1。
     * 已绑账户失效时当成未绑，再按 wxPay 决定是否改绑默认户。
     */
    private void bindDefaultWxPayAccountIfNeeded(Integer shId, ZpPayInvoiceSetting pay, JSONObject payJson) {
        if (!Boolean.TRUE.equals(payJson.getBoolean("wxPay"))) {
            // 明确关闭：活动行用 -1 表示未开；模板快照里的账号不做要求
            pay.setPayAccountId(-1);
            return;
        }
        if (isUsableWxPayMch(shId, pay.getPayAccountId())) {
            return;
        }
        TkPayMch mch = pickDefaultWxPayMch(shId);
        pay.setPayAccountId(mch == null ? -1 : mch.getId());
    }

    private boolean isUsableWxPayMch(Integer shId, Integer accountId) {
        if (accountId == null || accountId == -1) {
            return false;
        }
        TkPayMch mch = payMchService.getById(accountId);
        if (mch == null || !shId.equals(mch.getShId()) || Integer.valueOf(1).equals(mch.getDeleted())) {
            return false;
        }
        // 分账子账户不作为活动微信支付账户
        return !Integer.valueOf(4).equals(mch.getType());
    }

    private TkPayMch pickDefaultWxPayMch(Integer shId) {
        List<TkPayMch> list = payMchService.getByShId(shId);
        if (list == null || list.isEmpty()) {
            return null;
        }
        for (TkPayMch mch : list) {
            if (Integer.valueOf(1).equals(mch.getType())) {
                return mch;
            }
        }
        return list.get(0);
    }

    /**
     * 管理端登录态取身份；OpenAPI 等无登录则按总会所属套用
     */
    private XhyPrincipal resolveAdminPrincipalQuietly() {
        try {
            return tokenUtils.getPrincipal();
        } catch (NeedLoginException | AuthorityExpiredException e) {
            return null;
        }
    }

    private void saveOrUpdateDisclaimer(XhyActivity activity) {
        XhyActivityInfo activityInfo = findByActivityId(activity.getShId(), activity.getId());
        if (activityInfo == null) {
            if (CommonUtil.isNotBlank(activity.getDisclaimer()) || CommonUtil.isNotBlank(activity.getRegistrationNotice()) || CommonUtil.isNotBlank(activity.getCancelNotice())) {
                activityInfo = new XhyActivityInfo();
                activityInfo.setShId(activity.getShId());
                activityInfo.setActivityId(activity.getId());
                activityInfo.setDisclaimer(activity.getDisclaimer());
                activityInfo.setRegistrationNotice(activity.getRegistrationNotice());
                activityInfo.setCancelNotice(activity.getCancelNotice());
                activityInfo.setCreateTime(new Date());
                activityInfo.setUpdateTime(new Date());
                activityInfo.setDeleted(false);
                activityInfoMapper.insertSelective(activityInfo);
            }
        } else {
            Date now = new Date();
            activityInfoMapper.updateDisclaimerAndNotice(activityInfo.getId(), activity.getDisclaimer(), activity.getRegistrationNotice(), activity.getCancelNotice(), now);
        }
    }

    public XhyActivityInfo findByActivityId(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(XhyActivityInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", false);
        return activityInfoMapper.selectByExampleLimitOne(example);
    }

    private void addGroupIfNecessary(XhyActivity activity) {
        if (!ActivityTypeEnum.hasGroups().contains(activity.getActivityType())) {
            return;
        }
        List<XhySignUpGroup> groupList = activity.getGroupList();
        if (groupList == null || groupList.isEmpty()) {
            if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) {
                throw new ValidateException("未添加赛事分组，活动无法发布上线！");
            }
        }
        if (groupList != null && !groupList.isEmpty()) {
            Date now = new Date();
            groupList.forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setShId(activity.getShId());
                e.setSuId(activity.getSuId());
                e.setCreateTime(now);
                e.setUpdateTime(now);
            });
            groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groupList);
        }
    }

    private void addOrUpdateJumpIfNecessary(XhyActivity activity, boolean isCopy) {
        // 考级和棋类赛事需要处理跳转配置
        if (!Arrays.asList(ActivityTypeEnum.LEVEL_EXAMINATION.getType(), ActivityTypeEnum.CHESS_MATCH.getType()).contains(activity.getActivityType()) || isCopy) {
            return;
        }
        ZpActivityJump activityJump = activity.getActivityJump();
        if (activityJump == null) {
            // 考级必须配置跳转内容，棋类赛事可选
            if (Objects.equals(activity.getActivityType(), ActivityTypeEnum.LEVEL_EXAMINATION.getType())) {
                throw new ValidateException("请配置跳转内容！");
            }
            return;
        }
        activityJump.setActivityId(activity.getId());
        activityJump.setShId(activity.getShId());
        addOrUpdateJump(activityJump);
    }

    private void addOrUpdateJump(ZpActivityJump activityJump) {
        ZpActivityJump existJumpSetting = getExistJumpSetting(activityJump.getShId(), activityJump.getActivityId());
        Date now = new Date();
        if (existJumpSetting == null) {
            activityJump.setCreateTime(now);
            activityJump.setUpdateTime(now);
            activityJumpMapper.insertSelective(activityJump);
        } else {
            activityJump.setId(existJumpSetting.getId());
            activityJump.setUpdateTime(now);
            activityJumpMapper.updateByPrimaryKeySelective(activityJump);
        }
    }

    public ZpActivityJump getExistJumpSetting(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityJump.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        return activityJumpMapper.selectByExampleLimitOne(example);
    }

    private void addTencentMeetingIfNecessary(XhyActivity activity) {
        ZpTencentMeeting tencentMeeting = activity.getTencentMeeting();
        if (tencentMeeting != null) {
            tencentMeeting.setSubjectId(activity.getId().longValue());
            tencentMeeting.setType(2);
            tencentMeetingService.create(tencentMeeting);
        }
    }

    private void addLiveIfNecessary(XhyActivity activity, Date now) {
        if (activity.getActivityLive() != null) {
            ZpActivityLive activityLive = activity.getActivityLive();
            activityLive.setActivityId(activity.getId());
            activityLive.setShId(activity.getShId());
            activityLive.setCreateTime(now);
            activityLive.setUpdateTime(now);
            activityLiveMapper.insertSelective(activityLive);
        }
    }

    private void addAgendaIfNecessary(XhyActivity activity) {
        List<TkActivityAgenda> agendaList = activity.getAgendaList();
        if (Objects.equals(activity.getActivityType(), ActivityTypeEnum.MATCH.getType())) {
            if (agendaList == null || agendaList.isEmpty()) {
                if (activity.getPublishStatus() != null && activity.getPublishStatus() == 1) {
                    throw new ValidateException("未添加赛事项目，活动无法发布上线！");
                }
            }
        }
        if (agendaList != null && !agendaList.isEmpty()) {
            for (TkActivityAgenda activityAgenda : agendaList) {
                activityAgenda.setShId(activity.getShId());
                activityAgenda.setDeleted(0);
                activityAgenda.setActivityId(activity.getId());
                Long id = SequenceUtils.getLongSequence();
                activityAgenda.setId(id);
            }
            activityAgendaService.batchInsert(agendaList);
        }
    }

    private void addActivityFeeIfNecessary(XhyActivity activity, Date now, boolean isCopy) {
        if (activity.getFeeList() != null && !activity.getFeeList().isEmpty()) {
            activity.getFeeList().forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setSuId(activity.getSuId());
                if (e.getOnline() == null) {
                    e.setOnline(true);
                }
                if (!isCopy) {
                    e.setCreateTime(now);
                    e.setUpdateTime(now);
                }
            });
            feeMapper.batchInsertSelectiveWithoutGeneratedKeys(activity.getFeeList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> update(XhyActivity activity) {
        Date date = new Date();
        XhyActivity dbActivity = getByIdAndShId(activity.getId(), activity.getShId());
        if (dbActivity == null) {
            return null;
        }
        if (activity.getPublishStatus() == (short) 1) {
            if (activity.getPublishTime() == null) {
                activity.setPublishTime(date);
            }
        } else {
            activity.setPublishTime(null);
        }
        //校验考级活动证书
//        validActivityCert(activity);
        //校验赛事活动分组
        validActivityGroup(activity);
        activity.setPointActive(activity.getPointContribution());
        if (activity.getClassificationId() != null) {
            activity.setClassificationId(CommonUtil.normalizeCsvIds(activity.getClassificationId()));
        }
        signUpInfoService.syncActivitySignUpTitle(activity.getId(), activity.getShId(), activity.getTitle());
        // 贡献度和活跃度同步修改
        if (null != activity.getPointContribution()) {
            activity.setPointActive(activity.getPointContribution());
        }
        //有必要的话，清空活动时间/报名时间
        if (activity.getActivityStartTime() == null || activity.getActivityEndTime() == null) {
            activityMapper.cleanTime(activity.getId(), activity.getActivityStartTime(), activity.getActivityEndTime());
        }
        int result = activityMapper.updateByPrimaryKeySelective(activity);
        if (result < 1) {
            return null;
        }
        // 关闭活动签到时收敛原「签到后自动发证(3)」配置，避免后续编辑报名配置前主表与报名配置跨请求失步。
        if (activity.getNeedSign() != null && !Integer.valueOf(1).equals(activity.getNeedSign())) {
            Integer shId = dbActivity.getShId();
            if (shId != null) {
                XhySignUpInfo signUpInfo = signUpInfoService.getActivitySignUpInfo(shId, activity.getId().longValue());
                if (signUpInfo != null && (Integer.valueOf(3).equals(signUpInfo.getCertAwardCondition()) || Boolean.TRUE.equals(signUpInfo.getNeedSignCredit()))) {
                    XhySignUpInfo updateSignUp = new XhySignUpInfo();
                    updateSignUp.setId(signUpInfo.getId());
                    updateSignUp.setCertAwardCondition(1);
                    updateSignUp.setNeedSignCredit(false);
                    signUpInfoService.updateByIdSelective(updateSignUp, shId);
                }
            }
        }
        // 仅显式空串触发清空，旧客户端缺字段/null 仍由 selective 保留原配图。
        if ("".equals(activity.getThumbImg())) {
            activityMapper.cleanThumbImg(activity.getId(), activity.getShId());
        }
        // 前端清空关联服务窗口时显式置空（updateByPrimaryKeySelective 不会更新 null 字段）
        if (activity.getMemberServiceId() == null) {
            activityMapper.cleanMemberServiceId(activity.getId());
        }
        // 前端清空按钮自定义文字时显式置空
        if (activity.getMemberServiceBtnText() == null) {
            activityMapper.cleanMemberServiceBtnText(activity.getId());
        }
        // 前端清空活动介绍时显式置空
        if (CommonUtil.isBlank(activity.getArticle())) {
            activityMapper.cleanArticle(activity.getId());
        }
        // 前端清空报名须知时显式置空（updateByPrimaryKeySelective 不会更新空字符串）
        if (CommonUtil.isBlank(activity.getNote())) {
            activityMapper.cleanNote(activity.getId());
        }
        // 前端清空参与对象时显式置空（updateByPrimaryKeySelective 不会更新空字符串/null）
        if (CommonUtil.isBlank(activity.getParticipants())) {
            activityMapper.cleanParticipants(activity.getId());
        }
        // 前端清空主持人时显式置空（updateByPrimaryKeySelective 不会更新 null 字段）
        if (activity.getHostUserId() == null) {
            activityMapper.cleanHostUserId(activity.getId());
        }
        // 前端清空关联问卷/考试时显式置空（updateByPrimaryKeySelective 不会更新 null 字段）
        if (activity.getRelateId() == null) {
            activityMapper.cleanRelateId(activity.getId());
        }
        // 前端清空活动管理人时显式置空（空数组会被 selective 跳过）
        if (activity.getAdminUserList() == null || activity.getAdminUserList().isEmpty()) {
            activityMapper.cleanAdminUserList(activity.getId());
        }
        //更新免责声明
        saveOrUpdateDisclaimer(activity);
        //更新或插入活动直播配置
        if (activity.getActivityLive() != null) {
            ZpActivityLive activityLive = activity.getActivityLive();
            if (activityLive.getId() != null) {
                activityLive.setUpdateTime(new Date());
                activityLiveMapper.updateByPrimaryKeySelective(activityLive);
            } else {
                activityLive.setActivityId(activity.getId());
                activityLive.setShId(activity.getShId());
                activityLive.setCreateTime(new Date());
                activityLive.setUpdateTime(new Date());
                activityLiveMapper.insertSelective(activityLive);
            }
        }
        //编辑腾讯会议
        ZpTencentMeeting tencentMeeting = activity.getTencentMeeting();
        if (tencentMeeting != null) {
            if (tencentMeeting.getId() != null) {
                tencentMeetingService.update(tencentMeeting, activity.getShId());
            } else {
                tencentMeeting.setSubjectId(activity.getId().longValue());
                tencentMeeting.setType(2);
                tencentMeetingService.create(tencentMeeting);
            }
        }
        //编辑活动跳转配置
        addOrUpdateJumpIfNecessary(activity, false);
        //修改积分规则
        userPointService.addPointRelation(activity.getPointRuleId(), activity.getId().longValue(), UserPointEnum.ACTIVITY_ACTIVE);
//        homeSlideService.updateSlideImg(activity.getId(), activity.getShId(), activity.getThumbImg().split(",")[0], 14);
        //编辑活动组织者
        List<ZpActivityOrganizersConfig> organizersConfigs = activity.getOrganizersConfigs();
        if (organizersConfigs != null && !organizersConfigs.isEmpty()) {
            organizersConfigService.batchUpdate(activity.getShId(), activity.getId(), organizersConfigs);
        } else {
            //全部删除
            organizersConfigService.removeByActivityId(activity.getShId(), activity.getId());
        }
        if (!Objects.equals(activity.getActivityStartTime(), dbActivity.getActivityStartTime()) || !Objects.equals(activity.getActivityEndTime(), dbActivity.getActivityEndTime())) {
            // 活动时间变更：按报名写入同源的映射更新参与起止时间（修复原 getByType(activityType) 对线下培训的错配）
            UserAttendSubjectTypeEnum attendType = ActivityTypeEnum.getAttendEnumByType(dbActivity.getActivityType());
            userAttendWriteService.updateTime(dbActivity.getShId(), attendType == null ? null : attendType.getType(), dbActivity.getId().longValue(), activity.getActivityStartTime(), activity.getActivityEndTime());
        }
        // 生成/补生成活动微信二维码：同上，发布事件在事务提交后异步生成（码已存在时监听器内部会直接返回）
        applicationContext.publishEvent(new WxCodeGenEvent(activity.getShId(), WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(), Long.valueOf(activity.getId())));
        Map<String, Object> map = new HashMap<>();
        map.put("id", activity.getId());
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateManage(ActivityBatchManageDto dto) {
        if (Boolean.TRUE.equals(dto.getIndependentManage()) && (dto.getAdminUserList() == null || dto.getAdminUserList().isEmpty())) {
            throw new ValidateException("开启活动独立管理时，活动管理人不能为空");
        }
        ZPExample example = new ZPExample(XhyActivity.class);
        example.createCriteria().andEqualTo("shId", dto.getShId()).andEqualTo("deleted", false).andIn("id", dto.getIds());
        List<XhyActivity> activities = activityMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(activities) || activities.size() != dto.getIds().size()) {
            throw new ValidateException("存在不存在或已删除的活动，无法批量设置管理员");
        }
        XhyActivity activity = new XhyActivity();
        activity.setIndependentManage(dto.getIndependentManage());
        if (Boolean.TRUE.equals(dto.getIndependentManage())) {
            JSONArray adminUserList = new JSONArray();
            adminUserList.addAll(dto.getAdminUserList());
            activity.setAdminUserList(adminUserList);
        }
        activity.setUpdateTime(new Date());
        activityMapper.updateByExampleSelective(activity, example);
    }

    /**
     * 未设置赛事分组和赛事项目的活动无法上线
     */
    private void validActivityGroup(XhyActivity activity) {
        if (activity.getActivityType().equals(ActivityTypeEnum.MATCH.getType()) && activity.getPublishStatus() == 1) {
            List<XhySignUpGroup> groupList = getGroupList(activity.getSuId());
            if (groupList.isEmpty()) {
                throw new ValidateException("未添加赛事分组，活动无法发布上线！");
            }
            List<TkActivityAgenda> needChosenAgenda = activityAgendaService.getNeedChosenAgenda(activity.getId());
            if (needChosenAgenda.isEmpty()) {
                throw new ValidateException("未添加赛事项目，活动无法发布上线！");
            }
        }
    }

    @Override
    public List<XhyClassification> getClassification(Integer shId, Integer branchId) {
        return classificationService.getListByType(shId, ClassificationTypeEnum.ACTIVITY.getType(), true);
    }

    @Override
    public List<PcActivityTagVo> getPcActivityTags(Integer shId) {
        // 复用活动分类查询（启用中的分类，一级 + 二级），转成精简 VO，不把实体的 shId/deleted 等内部字段带给官网
        List<XhyClassification> classifications = getClassification(shId, null);
        if (classifications == null || classifications.isEmpty()) {
            return new ArrayList<>();
        }
        return classifications.stream().map(tag -> {
            PcActivityTagVo vo = new PcActivityTagVo();
            vo.setId(tag.getId());
            vo.setTagName(tag.getTagName());
            vo.setParentId(tag.getParentId());
            vo.setSortOrder(tag.getSortOrder());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public XhyActivity findById(Integer activityId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        if (activity == null) {
            log.error("未找到活动信息,id:{}", activityId);
            throw new ValidateException("未找到活动信息！");
        }
        legacyMinaAssembler.enrichActivity(activity, signUpInfoService);
        return activity;
    }

    @Override
    public void updateLiveImg(Integer activityId, Integer shId, String liveImg) {
        if (getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        XhyActivity activity = new XhyActivity();
        activity.setId(activityId);
        activity.setLiveImg(liveImg);
        activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public List<GuideBo> getByCategorySnForHomeSlide(Integer shId, Integer categorySn) {
        // 不限分类（Constants.ACTIVITY_CATEGORY_ALL）统一转成 null，由 SQL 的 null 分支取全部活动；
        // 分类 id 均为正数，-1 不会与真实分类冲突
        Integer queryCategorySn = (categorySn != null && categorySn == Constants.ACTIVITY_CATEGORY_ALL) ? null : categorySn;
        PageHelper.startPage(1, 50);
        List<XhyActivity> activities = activityMapper.selectHomeSlideByCategorySn(shId, queryCategorySn);
        return activities.stream().map(activity -> {
            GuideBo guideBo = new GuideBo();
            BeanUtils.copyProperties(activity, guideBo);
            return guideBo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getListByCategorySn(Integer shId, Integer categorySn, Integer roleCode, Integer page, Integer limit, Integer branchId) {
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        if (minaStyleConfig == null) {
            throw new ValidateException("参数错误！");
        }
        PageHelper.startPage(page, limit);
        List<XhyActivity> list = selectWxListByCategorySn(shId, categorySn, null, branchId, minaStyleConfig.getShowOverActivity());
        setAlreadyRegisterCount(shId, list);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    private List<XhyActivity> selectWxListByCategorySn(Integer shId, Integer categorySn, String title, Integer branchId, Boolean showOverActivity) {
        return this.selectPcListByCategorySn(shId, categorySn == null ? null : categorySn.toString(), title, branchId, showOverActivity);
    }

    private List<XhyActivity> selectPcListByCategorySn(Integer shId, String categorySn, String title, Integer branchId, Boolean showOverActivity) {
        List<String> categorySns = CommonUtil.isNotBlank(categorySn) && !"14".equals(categorySn) ? Arrays.asList(categorySn.split(",")) : null;
        if (showOverActivity != null && !showOverActivity) {
            return activityMapper.getNotOverActivity(shId, categorySns, title, branchId);
        }
        return activityMapper.selectWxListByCategorySn(shId, categorySns, branchId, title);
    }

    /**
     * 小程序首页, 获取置顶或最新活动
     */
    @Override
    public Map<String, Object> getTopLatestActivity(Integer shId, Integer page, Integer limit) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        PageHelper.startPage(page, limit);
        List<XhyActivity> activityList = selectWxListByCategorySn(shId, null, null, null, chamberSetting.getShowOverActivity());
        setAlreadyRegisterCount(shId, activityList);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", activityList);
        map.put("total", ((int) PageInfo.of(activityList).getTotal()));
        return map;
    }

    private void setAlreadyRegisterCount(Integer shId, List<XhyActivity> activityList) {
        if (null == activityList || activityList.isEmpty()) {
            return;
        }
        //获取活动的报名信息
        List<Integer> subjectIds = activityList.stream().map(XhyActivity::getId).filter(Objects::nonNull).collect(Collectors.toList());
        List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(subjectIds, 1);
        Map<Long, XhySignUpInfo> signUpInfoMap = signUpInfos.stream().collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e));
        //报名信息添加到活动对象
        legacyMinaAssembler.mergeToActivities(activityList, signUpInfoMap);
        //获取已报名人数
        List<Long> suIds = signUpInfos.stream().map(XhySignUpInfo::getId).collect(Collectors.toList());
        Map<Long, Integer> registrationNumMap = signUpUserService.getRegisterAlreadyNum(shId, suIds);
        for (XhyActivity item : activityList) {
            if (null == item) {
                continue;
            }
            if (StringUtils.isNotEmpty(item.getThumbImg())) {
                item.setThumbImg((item.getThumbImg().split(","))[0]);
            }
            Integer registrationAlreadyNum = registrationNumMap.get(item.getSuId());
            item.setRegistrationAlready(registrationAlreadyNum);
        }
    }

    @Override
    public ZpActivityJump getJumpInfo(XhySignUpUser activityUser) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(activityUser.getSuId());
        ZpActivityJump existJumpSetting = getExistJumpSetting(activityUser.getShId(), signUpInfo.getSubjectId().intValue());
        if (existJumpSetting == null) {
            throw new ValidateException("未找到跳转信息！");
        }
        String thirdId = "";
        if (StringUtils.isNotBlank(existJumpSetting.getPath())) {
            //解析thirdId，前端已废除thirdId的配置，此处兼容第三方
            if (existJumpSetting.getPath().contains("?")) {
                thirdId = existJumpSetting.getPath().split("\\?")[1];
            }
            String path = existJumpSetting.getPath() + "?thirdId=" + thirdId + "&ticketID=" + activityUser.getScanCode();
            // 根据报名信息绑定的活动类型设置额外的参数
            String extraPathParam = getExtraPathParam(signUpInfo.getSubjectId(), signUpInfo.getType(), activityUser.getGroupId());
            if (StringUtils.isNotBlank(extraPathParam)) {
                path += extraPathParam;
            }
            existJumpSetting.setPath(path);
        }
        if (existJumpSetting.getJumpType() == 1) {
            //另外一种跳转小程序的传参方式
            JSONObject extData = new JSONObject();
            extData.put("thirdId", thirdId);
            extData.put("ticketID", activityUser.getScanCode());
            existJumpSetting.setExtraData(extData.toJSONString());
        }
        existJumpSetting.setThirdId(thirdId);
        return existJumpSetting;
    }

    /**
     * 根据主体id 和主体类型 获取跳转的额外参数
     *
     * @param subjectId 主体id
     * @param type      报名主体类型
     * @param groupId   分组id
     * @return 额外的跳转参数
     */
    private String getExtraPathParam(Long subjectId, Integer type, Long groupId) {
        if (type != 1) {
            return "";
        }
        XhyActivity theActivity = activityMapper.selectByPrimaryKey(subjectId);
        if (theActivity == null || !theActivity.getActivityType().equals(ActivityTypeEnum.CHESS_MATCH.getType())) {
            return "";
        }
        // 追加 userId activityId 和 groupId
        return "&activityId=" + theActivity.getId() + "&groupId=" + groupId;
    }

    @Override
    public List<XhyActivity> getTitles(Integer shId) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1);
        example.setOrderByClause("activity_start_time desc");
        example.selectProperties("id", "title");
        return activityMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Integer activityId, Integer shId, Integer publishStatus) {
        XhyActivity activity = getByIdAndShId(activityId, shId);
        if (activity == null) {
            throw new ValidateException("活动不存在！");
        }
        legacyMinaAssembler.enrichActivity(activity, signUpInfoService);
        activity.setPublishStatus(publishStatus);
        validActivityGroup(activity);
        activity.setPublishTime(new Date());
        if (publishStatus < 1) {
            activity.setOnHot(false);
        }
        activityMapper.updateByPrimaryKeySelective(activity);
        infoClient.updatePublishStatusByLinkId(activity.getShId(), activityId, 5, publishStatus);
        infoClient.updatePublishStatusByArticleId(activityId, 14, publishStatus);
    }

    @Override
    public void updatePhotoTime(Integer activityId, Integer shId, Date photoStartTime, Date photoEndTime, String liveImg) {
        if (getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
        XhyActivity activity = new XhyActivity();
        activity.setPhotoStartTime(photoStartTime);
        activity.setPhotoEndTime(photoEndTime);
        activity.setId(activityId);
        activity.setLiveImg(liveImg);
        activityMapper.updateByPrimaryKeySelective(activity);
        if (photoEndTime == null || photoStartTime == null) {
            activityMapper.cleanPhotoTime(activityId, photoStartTime, photoEndTime);
        }
    }

    @Override
    public List<XhyActivity> partyActivity(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("tag", "%党建%").andEqualTo("publishStatus", 1);
        example.setOrderByClause("publish_time desc");
        return activityMapper.selectByExample(example);
    }

    @Override
    public int getNotOverActivityCount(Integer shId, Integer roleCode) {
        return activityMapper.getNotOverActivityCount(shId);
    }

    @Override
    public List<Integer> getNoAccessActivity(List<Integer> activityIds) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andIn("id", activityIds).andEqualTo("publicStatus", 0).andEqualTo("deleted", 0);
        example.selectProperties("id");
        return activityMapper.selectByExample(example).stream().map(XhyActivity::getId).collect(Collectors.toList());
    }

    @Override
    public List<XhySignUpFee> getFeeList(Integer activityId, Integer shId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        ZPExample example = new ZPExample(XhySignUpFee.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", signUpInfo.getId()).andEqualTo("deleted", 0);
        return feeMapper.selectByExample(example);
    }

    @Override
    public List<XhyActivity> getByIds(List<Integer> activityIds) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andIn("id", activityIds);
        return activityMapper.selectByExample(example);
    }

    @Override
    public void onTop(Integer id, Integer shId, Boolean onTop) {
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setOnTop(onTop);
        activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public XhyActivity getHomeActivity(Integer shId) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("onTop", true).andEqualTo("publishStatus", 1);
        XhyActivity activity = activityMapper.selectByExampleLimitOne(example);
        if (activity != null) {
            return activity;
        }
        example.clear();
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1);
        example.setOrderByClause("activity_start_time desc");
        return activityMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyActivity> hotList(Integer shId) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("onHot", true).andEqualTo("publicStatus", 1).andEqualTo("auditStatus", 1).andEqualTo("publishStatus", 1);
        List<XhyActivity> activities = activityMapper.selectByExample(example);
        legacyMinaAssembler.enrichActivities(activities, signUpInfoService);
        setAlreadyRegisterCount(shId, activities);
        return activities;
    }

    @Override
    public void onHot(Integer id, Integer shId, Boolean onHot) {
        if (onHot) {
            List<XhyActivity> hots = this.hotList(shId);
            if (hots != null && hots.size() >= 2) {
                throw new ValidateException("最多只能两个热门活动，已经达到上限！");
            }
        }
        XhyActivity activity = new XhyActivity();
        activity.setId(id);
        activity.setOnHot(onHot);
        activityMapper.updateByPrimaryKeySelective(activity);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andIn("id", ids);
        example.selectProperties("id", "title");
        return activityMapper.selectByExample(example).stream().collect(Collectors.toMap(e -> e.getId().toString(), XhyActivity::getTitle));
    }

    /**
     * 活动统计
     * @param shId 协会id
     * @param tagName 标签名称
     */
    @Override
    public PageRespVo<ActivityStatisticsDto> activityStatistics(Integer shId, String tagName, Integer pageNum, Integer pageSize) {
        //开启分页
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityStatisticsDto> list = queryStatistics(shId, tagName);
        return new PageRespVo<>(list);
    }

    /**
     * 活动统计导出
     * @param shId 协会id
     * @param tagName 标签名称
     * @return cosUrl
     */
    public String activityStatExport(@RequestParam Integer shId, @RequestParam(required = false) String tagName) {
        //查询
        List<ActivityStatisticsDto> list = queryStatistics(shId, tagName);
        //处理特殊字段
        for (ActivityStatisticsDto dto : list) {
            //活动类型
            dto.setActivityTypeStr(ActivityTypeEnum.getTypeName(dto.getActivityType()).getTypeName());
            //签到状态
            dto.setCheckStatusStr(ActivityCheckStatusEnum.getValue(dto.getCheckStatus()));
        }
        //生成excel
        byte[] bytes = ExcelUtils.writeExcel(list, "活动统计导出", null, ActivityStatisticsDto.class);
        //上传cos
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.TMP, FileSuffixEnum.XLSX);
    }

    @Override
    public ButtonStatusBo buttonStatus(Integer shId, Long suId, Long userId, Boolean checkCode, String minaVersion) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "未找到报名信息！");
        ButtonStatusBo buttonStatusBo = new ButtonStatusBo();
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        XhyActivity activity = getById(signUpInfo.getSubjectId().intValue());
        BeanUtils.copyProperties(activity, buttonStatusBo);
        buttonStatusBo.setStartTime(signUpInfo.getStartTime());
        buttonStatusBo.setEndTime(signUpInfo.getEndTime());
        buttonStatusBo.setRegistrationLimit(signUpInfo.getRegistrationLimit());
        buttonStatusBo.setCheckCode(checkCode);
        Boolean payAfterAudit = signUpInfo.getPayAfterAudit();
        buttonStatusBo.setPayAfterAudit(payAfterAudit);
        buttonStatusBo.setCanCompanyRegister(signUpInfo.getCanCompanyRegister());
        buttonStatusBo.setCompanyAuditRequired(signUpInfo.getCompanyAuditRequired());
        //先根据时间判断按钮状态
        buttonStatusBo.dealButtonNameByDate(minaStyleConfig.themeColor());
        //如果活动结束，无需判断报名状态
        if (buttonStatusBo.getEnd()) {
            markCompanyPreAdminEntry(buttonStatusBo, userId, minaVersion);
            return buttonStatusBo;
        }
        UserSignStateBo signState = signUpRequestPreService.resolveUserSignState(signUpInfo, userId, minaVersion);
        ButtonStatusBo result;
        switch (signState.getDisplayMode()) {
        case FORMAL: 
            result = fillFormalButtonStatus(buttonStatusBo, signState.getFormalUser(), signUpInfo, shId, suId, minaStyleConfig);
            break;
        case COMPANY_PRE_PENDING: 
            result = fillCompanyPreButtonStatus(buttonStatusBo, signState, minaStyleConfig, false);
            break;
        case COMPANY_PRE_REJECTED: 
            result = fillNoRegistrationButtonStatus(buttonStatusBo, signUpInfo, shId, suId, minaStyleConfig);
            break;
        case NONE: 
        default: 
            result = fillNoRegistrationButtonStatus(buttonStatusBo, signUpInfo, shId, suId, minaStyleConfig);
            break;
        }
        markCompanyPreAdminEntry(result, userId, minaVersion);
        return result;
    }

    private ButtonStatusBo fillFormalButtonStatus(ButtonStatusBo buttonStatusBo, XhySignUpUser detail, XhySignUpInfo signUpInfo, Integer shId, Long suId, XhyMinaStyleConfig minaStyleConfig) {
        TkPayNotify payNotify = signUpRequestService.getPayNotifyByRequestId(detail.getRequestId());
        if (payNotify != null) {
            buttonStatusBo.setPayStatus(payNotify.getPayStatus());
            buttonStatusBo.setPayType(payNotify.getPayType());
        }
        if (detail.getRegistrationStatus() == 0 || detail.getRegistrationStatus() == -2) {
            return fillNoRegistrationButtonStatus(buttonStatusBo, signUpInfo, shId, suId, minaStyleConfig);
        }
        buttonStatusBo.setRecordType(RegistrationItem.RECORD_TYPE_FORMAL);
        buttonStatusBo.setRegistrationStatus(detail.getRegistrationStatus());
        buttonStatusBo.setCheckStatus(detail.getCheckStatus());
        buttonStatusBo.setUserId(detail.getUserId());
        buttonStatusBo.setRegistrationId(detail.getRegistrationId());
        buttonStatusBo.dealButtonNameByRegistrationStatus(minaStyleConfig.themeColor());
        return buttonStatusBo;
    }

    private ButtonStatusBo fillCompanyPreButtonStatus(ButtonStatusBo buttonStatusBo, UserSignStateBo signState, XhyMinaStyleConfig minaStyleConfig, boolean allowRegister) {
        buttonStatusBo.setRecordType(RegistrationItem.RECORD_TYPE_COMPANY_PRE);
        buttonStatusBo.setCompanyPreId(signState.getCompanyPre().getId());
        buttonStatusBo.setCompanyPreStatus(signState.getCompanyPre().getStatus());
        buttonStatusBo.setCompanyPreRejectReason(signState.getCompanyPre().getRejectReason());
        if (signState.getCompanyPreUser() != null) {
            XhySignUpUser preUser = signState.getCompanyPreUser();
            buttonStatusBo.setRegistrationStatus(preUser.getRegistrationStatus());
            buttonStatusBo.setCheckStatus(preUser.getCheckStatus() != null ? preUser.getCheckStatus() : 0);
            buttonStatusBo.setUserId(preUser.getUserId());
            buttonStatusBo.setRegistrationId(preUser.getRegistrationId());
        } else {
            buttonStatusBo.setCheckStatus(0);
        }
        buttonStatusBo.setCanRegistration(allowRegister);
        buttonStatusBo.dealButtonNameByRegistrationStatus(minaStyleConfig.themeColor());
        return buttonStatusBo;
    }

    /**
     * 活动开启单位报名且当前用户为单位管理员时，返回独立管理入口标识（不覆盖主按钮本人状态）。
     * 管理员含：单位会员代表人/联络人，以及 xhy_company.admin_id（含非会员单位）。
     */
    private void markCompanyPreAdminEntry(ButtonStatusBo buttonStatusBo, Long userId, String minaVersion) {
        boolean companyAuditRequired = Boolean.TRUE.equals(buttonStatusBo.getCompanyAuditRequired()) || StrUtil.isBlank(minaVersion) || StrUtil.compareVersion(minaVersion, "5.9.0") < 0;
        if (!Boolean.TRUE.equals(buttonStatusBo.getCanCompanyRegister()) || !companyAuditRequired || userId == null || userId <= 0) {
            return;
        }
        if (MemberUserService.checkIsCompanyAdmin(userId) != null) {
            buttonStatusBo.setCanCompanyPreAdmin(true);
        }
    }

    private ButtonStatusBo fillNoRegistrationButtonStatus(ButtonStatusBo buttonStatusBo, XhySignUpInfo signUpInfo, Integer shId, Long suId, XhyMinaStyleConfig minaStyleConfig) {
        if (buttonStatusBo.getCanRegistration()) {
            if (buttonStatusBo.getRegistrationLimit() != null && buttonStatusBo.getRegistrationLimit() > 0) {
                Map<Long, Integer> registerAlreadyNumMap = signUpUserService.getRegisterAlreadyNum(shId, Collections.singletonList(suId));
                Integer alreadyRegNum = registerAlreadyNumMap.getOrDefault(signUpInfo.getId(), 0);
                if (alreadyRegNum >= buttonStatusBo.getRegistrationLimit()) {
                    buttonStatusBo.setCanRegistration(false);
                    buttonStatusBo.setRegisterFull(true);
                    buttonStatusBo.setButtonColor(minaStyleConfig.themeColor());
                    buttonStatusBo.setButtonName(ButtonStatusBo.ButtonName.REG_FULL.getName());
                    return buttonStatusBo;
                }
            }
            buttonStatusBo.setButtonName(ButtonStatusBo.ButtonName.TO_REG.getName());
            buttonStatusBo.setCanRegistration(true);
        }
        return buttonStatusBo;
    }

    /**
     * 查询统计数据
     * @return
     */
    private List<ActivityStatisticsDto> queryStatistics(Integer shId, String tagName) {
        //拼装正则表达式参数
        String tagRegexp = StrUtil.isNotBlank(tagName) ? StrUtil.format("(^|,){}($|,)", tagName) : null;
        //查询
        return activityMapper.selectActivityAndSignUp(shId, tagRegexp);
    }

    /**
     * 根据shId获取标签
     * @param shId
     * @return
     */
    @Override
    public List<String> getTagsByShId(Integer shId) {
        return activityMapper.getTagsByShId(shId);
    }

    /**
     * 查询关联到指定表决分组的活动
     * @param shId 商会ID
     * @param voteGroup 表决分组ID（voteClassification）
     * @return 关联到该表决分组的活动对象，若无则返回null
     */
    @Override
    public XhyActivity getByVoteGroup(Integer shId, Long voteGroup) {
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andEqualTo("voteClassification", voteGroup).andEqualTo("deleted", 0);
        return activityMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyActivity> getByVoteGroups(Integer shId, Collection<Long> voteGroupIds) {
        if (shId == null || voteGroupIds == null || voteGroupIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 批量判断"哪些分组已被 Live 现场表决使用"，避免调用方按分组循环查库
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId).andIn("voteClassification", voteGroupIds).andEqualTo("deleted", 0);
        return activityMapper.selectByExample(example);
    }

    /**
     * 获取是否必选附加费用配置
     *
     * @param shId
     * @param activityId 活动id
     * @return 是否必选附加费用
     */
    @Override
    public Boolean getAddFeeRequiredConfig(Integer shId, Long activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId);
        return signUpInfo == null ? null : signUpInfo.getAddFeeRequired();
    }

    /**
     * 会员参与活动次数统计导出
     * @param shId 协会id
     * @param year 年份
     * @return
     */
    @Override
    public String memberActivityStatExport(Integer shId, Integer year) {
        //获取统计数据
        List<MemberSignUpStatDto> statDtos = signUpUserService.memberSignUpStat(shId, SignUpTypeEnum.ACTIVITY.getType(), DateUtil.parse(String.valueOf(year), "yyyy"), DateUtil.parse(String.valueOf(year + 1), "yyyy"));
        //生成excel
        String title = year + "年会员参与活动次数统计";
        byte[] bytes = ExcelUtils.writeExcel(statDtos, title, null, MemberSignUpStatDto.class, true);
        //上传cos
        return cosClientUtils.uploadFile(bytes, shId, title, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 查询活动列表
     * @return
     */
    @Override
    public List<XhyActivity> getActivityList(Integer shId, Date startTime, Date endTime) {
        ZPExample example = new ZPExample(XhyActivity.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("activityStartTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("activityEndTime", endTime);
        }
        example.setOrderByClause("on_top desc,on_hot desc,activity_start_time desc");
        return activityMapper.selectByExample(example);
    }

    /**
     * AI 活动候选条数：候选量在 DB 层控制（应用层不截断），取最近/置顶的前 N 条交给模型筛选
     */
    private static final int AGENT_ACTIVITY_LIMIT = 20;

    /**
     * 查询活动列表（AI 开放接口专用）
     *
     * @param title     活动名称关键词（可选）
     * @param startTime 活动时间范围起（可选）
     * @param endTime   活动时间范围止（可选）
     * @return list=候选（DB 层已限量）+ total=命中总数（供智能体如实说明还有多少）
     */
    @Override
    public ActivityAgentListBo getActivityListForAgent(Integer shId, String title, Date startTime, Date endTime) {
        ZPExample example = buildAgentActivityExample(shId, title, startTime, endTime);
        // 先取命中总数：count 语句只拼 where（不含 order by，也不引用 ZPExample 的自定义 limit 字段），
        // 因此这里是"符合条件的全部条数"——候选被 limit 截断后，只有它能让智能体如实说明还有多少
        int total = activityMapper.selectCountByExample(example);
        // 候选量在 DB 层截取：置顶/热门优先 + 活动时间倒序，只取前 N 条作为模型候选（顺序即卡片展示顺序）
        example.setOrderByClause("on_top desc,on_hot desc,activity_start_time desc");
        example.setLimit(AGENT_ACTIVITY_LIMIT);
        List<XhyActivity> list = activityMapper.selectByExampleWithLimit(example);
        // 回填报名起止时间：这两个字段在 XhyActivity 上是 @Transient（活动主表没有该列），
        // 真实值在 xhy_sign_up_info.start_time/end_time（subject_id=活动id 且 type=1）；
        // 不回填的话智能体判「报名中」用的 registrationEndTime 恒为 null，未来活动会一律落到「即将开始」（卡片状态是错的）
        fillRegistrationTime(list);
        return new ActivityAgentListBo(list, total);
    }

    /**
     * 批量回填报名起止时间（供智能体活动列表用）。
     * <p>
     * 只回填这两个字段，**不复用 LegacyMinaActivitySignUpAssembler**——该组装器的类注释明确禁止用于开放接口路径。
     * 按 subjectId 一次批量查（不在循环内查库），查不到报名信息的活动保持原样（字段为 null）。
     */
    private void fillRegistrationTime(List<XhyActivity> activities) {
        if (CollUtil.isEmpty(activities)) {
            return;
        }
        List<Integer> activityIds = activities.stream().map(XhyActivity::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (activityIds.isEmpty()) {
            return;
        }
        // type=1（活动）报名信息：同一活动正常只有一条，重复时保留先出现的一条（与既有组装器同口径，避免 toMap 抛重复键）
        Map<Long, XhySignUpInfo> signUpInfoMap = signUpInfoService.getListBySubjectIds(activityIds, SignUpTypeEnum.ACTIVITY.getType()).stream().collect(Collectors.toMap(XhySignUpInfo::getSubjectId, e -> e, (exist, ignore) -> exist));
        for (XhyActivity activity : activities) {
            XhySignUpInfo signUpInfo = signUpInfoMap.get(activity.getId().longValue());
            if (signUpInfo == null) {
                continue;
            }
            activity.setRegistrationBeginsTime(signUpInfo.getStartTime());
            activity.setRegistrationEndTime(signUpInfo.getEndTime());
        }
    }

    /**
     * AI 活动查询条件：list 与 count 共用同一份条件，避免两处条件漂移导致总数与候选对不上
     */
    private ZPExample buildAgentActivityExample(Integer shId, String title, Date startTime, Date endTime) {
        ZPExample example = new ZPExample(XhyActivity.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("publicStatus", 1).andEqualTo("auditStatus", 1).andEqualTo("publishStatus", 1).andEqualTo("deleted", 0);
        if (startTime != null) {
            criteria.andGreaterThanOrEqualTo("activityStartTime", startTime);
        }
        if (endTime != null) {
            criteria.andLessThanOrEqualTo("activityEndTime", endTime);
        }
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        return example;
    }

    /**
     * 批量导出数据 不带压缩包 直接将数据导出到目标路径
     */
    @Override
    public void activityExportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey) {
        //获取所有待导出的数据
        List<XhyActivity> activityList = getActivityList(shId, startTime, endTime);
        if (CollectionUtils.isEmpty(activityList)) {
            return;
        }
        //获取分会名称映射
        Map<Integer, String> branchNameMap = branchService.getBranchMap(shId, true);
        //导出活动列表excel
        List<ActivityExportBo> list = 
        //分会名称
        //活动类型
        //是否签到
        activityList.stream().map(e -> {
            ActivityExportBo exportBo = new ActivityExportBo();
            BeanUtil.copyProperties(e, exportBo);
            if (e.getBranchId() != null) {
                exportBo.setBranchName(branchNameMap.get(e.getBranchId()));
            } else {
                exportBo.setBranchName(branchNameMap.get(0));
            }
            if (e.getActivityType() != null) {
                exportBo.setActivityType(ActivityTypeEnum.getTypeName(e.getActivityType()).getTypeName());
            }
            if (e.getHandSigned() != null) {
                ActivitySignTypeEnum signTypeEnum = ActivitySignTypeEnum.getByKey(e.getHandSigned());
                exportBo.setHandSigned(signTypeEnum == null ? "" : signTypeEnum.getDesc());
            }
            return exportBo;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(list, "活动列表", null, ActivityExportBo.class);
        cosClientUtils.uploadFile(bytes, saveKey + "活动列表.xlsx");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyActivity(Integer activityId, Integer shId) {
        XhyActivity activity = getByIdAndShId(activityId, shId);
        if (activity == null) {
            throw new ValidateException("活动不存在！");
        }
        setActivityInfo(activity);
        activity.setTitle(activity.getTitle() + "-复制");
        //重置某些数据
        activity.setId(null);
        activity.setVoteClassification(null);
        activity.setOnTop(false);
        activity.setOnHot(false);
        //复制的活动，默认不发布
        activity.setPublishStatus(0);
        //默认将活动独立管理关闭
        activity.setIndependentManage(false);
        //活动组织者自定义配置信息
        List<ZpActivityOrganizersConfig> organizersConfigList = organizersConfigService.getAllByActivityId(shId, activityId);
        if (organizersConfigList != null && !organizersConfigList.isEmpty()) {
            organizersConfigList.forEach(e -> e.setId(null));
            activity.setOrganizersConfigs(organizersConfigList);
        }
        //复制-票种
        List<XhySignUpFee> feeList = getFeeList(activityId, shId);
        if (feeList != null && !feeList.isEmpty()) {
            feeList.forEach(e -> e.setId(null));
            activity.setFeeList(feeList);
        }
        //复制-直播类型
        ZpActivityLive activityLive = getLiveByActivityId(activityId);
        if (activityLive != null) {
            activityLive.setId(null);
            activity.setActivityLive(activityLive);
        }
        //复制-腾讯会议
        ZpTencentMeeting tencentMeeting = tencentMeetingService.getExistBySubjectId((long) activityId, 2, null, null);
        if (tencentMeeting != null) {
            tencentMeeting.setId(null);
            activity.setTencentMeeting(tencentMeeting);
        }
        //复制-活动-跳转
        if (Arrays.asList(ActivityTypeEnum.LEVEL_EXAMINATION.getType(), ActivityTypeEnum.CHESS_MATCH.getType()).contains(activity.getActivityType())) {
            ZpActivityJump activityJump = getExistJumpSetting(shId, activityId);
            if (activityJump != null) {
                activityJump.setId(null);
                activity.setActivityJump(activityJump);
            }
        }
        // 复制赛事活动的组别
        if (Objects.equals(activity.getActivityType(), ActivityTypeEnum.MATCH.getType())) {
            List<XhySignUpGroup> groupList = getGroupList(activity.getSuId());
            activity.setGroupList(groupList);
        }
        //创建活动(并增加议程等)
        int newId = addActivityWithAgenda(activity, activityId);
        //复制-活动工具栏：把源活动的工具栏(location=3)整批复制给新活动，
        // 复用模板工具栏那套复制逻辑（同 shId、重建行身份、保留顺序与上下线状态）
        homeIconService.addToolbarCopy(shId, HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType(), activityId.longValue(), HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType(), (long) newId);
        //复制-支付配置
        ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getDetail(shId, (long) activityId, 3);
        if (payInvoiceSetting != null) {
            payInvoiceSetting.setId(null);
            payInvoiceSetting.setSubjectId((long) newId);
            payInvoiceSettingService.saveSetting(payInvoiceSetting);
        }
        //复制-表头配置
        listColumnConfigService.copy(shId, activity.getActivityType(), ListColumnTypeEnum.SIGNUP.getType(), activityId.longValue(), (long) newId);
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Arrays.asList(OrderTypeEnum.ACTIVITY_FEE.getOrderType(), OrderTypeEnum.DONATE.getOrderType(), OrderTypeEnum.ACTIVITY_COLLECT.getOrderType());
    }
}
