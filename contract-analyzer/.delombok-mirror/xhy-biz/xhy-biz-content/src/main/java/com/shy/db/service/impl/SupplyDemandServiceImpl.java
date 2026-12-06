package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.client.InfoClient;
import com.shy.common.enums.*;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.common.util.WxQrCodeUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.vo.HomeModuleItem;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.enums.CategoryEnum;
import com.shy.db.dao.ZpSupplyDemandMapper;
import com.shy.db.dto.AddSupplyDemandDTO;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.entity.ZpSupplyDemandTag;
import com.shy.db.entity.XhyClassification;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.SupplyDemandService;
import com.shy.db.service.SupplyDemandTagService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.spi.attend.UserAttendWriteSpi;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.member.ResourcePermissionSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class SupplyDemandServiceImpl implements SupplyDemandService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SupplyDemandServiceImpl.class);
    @Autowired
    private ZpSupplyDemandMapper supplyDemandMapper;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Resource
    private ObjectProvider<UserAttendWriteSpi> userAttendWriteSpiObjectProvider;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private SupplyDemandTagService sdTagService;
    @Autowired
    private ResourcePermissionSpi resourcePermissionSpi;
    @Autowired
    private ClassificationService classificationService;
    @Resource
    private InfoClient infoClient;
    @Autowired
    private ChamberReadSpi chamberReadSpi;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    @Override
    public Integer selectCountForHome(Integer shId, List<Integer> types) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("audit", 0).andIn("type", types);
        return supplyDemandMapper.selectCountByExample(example);
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public List<ZpSupplyDemand> findByShId(Integer shId, String keyWord, Integer audit, Integer online, Integer type, Boolean expireStatus, Integer tagId, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (null != audit) {
            criteria.andEqualTo("audit", audit);
        }
        if (null != online) {
            criteria.andEqualTo("online", online);
        }
        if (null != type) {
            criteria.andEqualTo("type", type);
        } else {
            criteria.andIn("type", Arrays.asList(0, 1));
        }
        if (null != expireStatus) {
            if (expireStatus) {
                criteria.andLessThanOrEqualTo("expireTime", new Date());
            } else {
                criteria.andGreaterThanOrEqualTo("expireTime", new Date());
            }
        }
        if (StringUtils.isNotBlank(keyWord)) {
            keyWord = "%" + keyWord + "%";
            criteria.andCondition("(title like \'" + keyWord + "\' or user_name like \'" + keyWord + "\')");
        }
        if (tagId != null) {
            List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getSdTagsByTagId(shId, tagId);
            List<Long> supplyDemandIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyDemandId).collect(Collectors.toList());
            if (supplyDemandIds.isEmpty()) {
                return new ArrayList<>(0);
            }
            criteria.andIn("id", supplyDemandIds);
        }
        example.setOrderByClause("on_top desc,update_time desc");
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> supplyDemands = supplyDemandMapper.selectByExample(example);
        List<ZpSupplyDemand> collect = supplyDemands.stream().filter(e -> e.getViewDisplay() == null).collect(Collectors.toList());
        if (!collect.isEmpty()) {
            collect.forEach(e -> e.setViewDisplay(e.getViewCount()));
            supplyDemands.forEach(e -> e.setViewDisplay(e.getViewDisplay() == null ? e.getViewCount() : e.getViewDisplay()));
            supplyDemandMapper.batchUpdateSelective(collect);
        }
        return supplyDemands;
    }

    @Override
    public ZpSupplyDemand getById(Long id) {
        return supplyDemandMapper.selectByPrimaryKey(id);
    }

    @Override
    public ZpSupplyDemand findById(Long id) {
        return findById(id, null);
    }

    @Override
    public ZpSupplyDemand findById(Long id, Integer shId) {
        // 管理端按登录租户查询，避免仅凭 id 读取其他协会的供求
        ZpSupplyDemand supplyDemand = shId == null ? supplyDemandMapper.selectByPrimaryKey(id) : requireSupplyDemand(id, shId);
        if (supplyDemand == null) {
            throw new ValidateException("未找到供求详情！");
        }
        return fillTagInfo(id, supplyDemand);
    }

    /**
     * 管理端按 id + sh_id 校验供求归属，删除态视为不存在。
     */
    private ZpSupplyDemand requireSupplyDemand(Long id, Integer shId) {
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (supplyDemand == null || Boolean.TRUE.equals(supplyDemand.getDeleted())) {
            throw new ValidateException("未找到供求详情！");
        }
        return supplyDemand;
    }

    @Override
    public ZpSupplyDemand read(Integer shId, Long id, Long userId) {
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKey(id);
        if (supplyDemand == null) {
            throw new ValidateException("未找到供求详情！");
        }
        // 这里还要查询 这个登录人是否是单位员工 根据单位员工的会员权限去判断
        Integer resourceId = supplyDemand.getType() == 1 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId() : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
        resourcePermissionSpi.checkAccess(supplyDemand.getShId(), userId, resourceId);
        return fillTagInfo(id, supplyDemand);
    }

    private ZpSupplyDemand fillTagInfo(Long id, ZpSupplyDemand supplyDemand) {
        List<ZpSupplyDemandTag> demandTagList = sdTagService.getBySupplyDemandId(supplyDemand.getShId(), id);
        supplyDemand.setSupplyTagIds(demandTagList.stream().map(e -> e.getSupplyTagId().toString()).collect(Collectors.joining(",")));
        supplyDemand.setTagNames(demandTagList.stream().map(ZpSupplyDemandTag::getTagName).collect(Collectors.joining(",")));
        return supplyDemand;
    }

    @Override
    public ZpSupplyDemand readForPc(Integer shId, Long id, Long userId) {
        ZpSupplyDemand supplyDemand = read(shId, id, userId);
        if (CommonUtil.isBlank(supplyDemand.getQrCode())) {
            try {
                generateQrCode(supplyDemand);
            } catch (Exception e) {
                // 二维码生成失败不影响官网详情主流程
                log.warn("generate supply qrcode fail, shId={}, id={}", shId, id, e);
            }
        }
        return supplyDemand;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void generateQrCode(ZpSupplyDemand supplyDemand) {
        if (supplyDemand == null || supplyDemand.getId() == null || supplyDemand.getShId() == null) {
            return;
        }
        if (CommonUtil.isNotBlank(supplyDemand.getQrCode())) {
            return;
        }
        String path = "package-supplydemand/pages/detail/detail";
        ChamberBo chamber = chamberReadSpi.getById(supplyDemand.getShId());
        String code = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), supplyDemand.getId().toString(), false);
        supplyDemand.setQrCode(code);
        supplyDemand.setUpdateTime(new Date());
        ZpSupplyDemand update = new ZpSupplyDemand();
        update.setId(supplyDemand.getId());
        update.setQrCode(code);
        update.setUpdateTime(supplyDemand.getUpdateTime());
        supplyDemandMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpSupplyDemand demand) {
        update(demand, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpSupplyDemand demand, Integer shId) {
        // 管理端先校验归属，再按主键更新；旧入口传 null 保持原行为
        ZpSupplyDemand exist = shId == null ? supplyDemandMapper.selectByPrimaryKey(demand.getId()) : requireSupplyDemand(demand.getId(), shId);
        if (exist == null) {
            throw new ValidateException("未找到供求详情！");
        }
        if (shId != null) {
            demand.setShId(shId);
        }
        if (demand.getUserId() != null && !exist.getUserId().equals(demand.getUserId())) {
            UserBo user = memberUserSpi.getByIdWithMemberInfo(demand.getUserId());
            demand.setJobName(user.getJobName());
            demand.setUsername(user.getUsername());
            //为null不更新数据，需置为空串
            if (demand.getCompanyName() == null) {
                demand.setCompanyName("");
            }
        }
        if (demand.getExpireTime() == null) {
            supplyDemandMapper.clearExpireTime(demand.getId());
        }
        supplyDemandMapper.updateByPrimaryKeySelective(demand);
        sdTagService.processTagItems(demand.getId(), demand.getShId(), demand.getSupplyTagIds());
    }

    @Override
    public void online(Long id, Boolean online) {
        online(id, online, null);
    }

    @Override
    public void online(Long id, Boolean online, Integer shId) {
        if (shId != null) {
            requireSupplyDemand(id, shId);
        }
        ZpSupplyDemand zpSupplyDemand = new ZpSupplyDemand();
        zpSupplyDemand.setId(id);
        zpSupplyDemand.setOnline(online);
        supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand);
        // 控制轮播图
        if (online != null && !online) {
            infoClient.onlineBySupplyDemand(id, 0);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Boolean audit) {
        audit(id, audit, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Boolean audit, Integer shId) {
        ZpSupplyDemand supplyDemand = shId == null ? supplyDemandMapper.selectByPrimaryKey(id) : requireSupplyDemand(id, shId);
        if (supplyDemand == null) {
            throw new ValidateException("未找到供求详情！");
        }
        supplyDemand.setAudit((byte) (audit ? 1 : -1));
        if (audit) {
            supplyDemand.setOnline(true);
            supplyDemand.setPublishTime(new Date());
        }
        supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
        SystemMessageTypeEnum messageTypeEnum;
        if (supplyDemand.getType() == 2) {
            messageTypeEnum = audit ? SystemMessageTypeEnum.COOPERATION_AUDIT_SUCCESS : SystemMessageTypeEnum.COOPERATION_AUDIT_FAIL;
        } else {
            messageTypeEnum = audit ? SystemMessageTypeEnum.SUPPLY_AUDIT_SUCCESS : SystemMessageTypeEnum.SUPPLY_AUDIT_FAIL;
        }
        VarReplaceBo replaceBo = VarReplaceBo.builder().auditResult(audit ? "已通过" : "未通过").build();
        subscribeTemplateService.push(supplyDemand.getShId(), supplyDemand.getUserId(), supplyDemand.getId(), messageTypeEnum, replaceBo, null);
        userPointAutoGrantService.addUserPoint(supplyDemand.getShId(), supplyDemand.getMemberId(), supplyDemand.getUserId(), supplyDemand.getId(), UserPointEnum.SUPPLY_DEMAND);
        if (audit) {
            UserAttendWriteSpi attendWriteSpi = userAttendWriteSpiObjectProvider.getIfAvailable();
            if (attendWriteSpi != null) {
                attendWriteSpi.addPublishedAttend(supplyDemand.getShId(), supplyDemand.getId(), supplyDemand.getType() == 2 ? UserAttendSubjectTypeEnum.COOPERATION.getType() : UserAttendSubjectTypeEnum.SUPPLY_DEMAND.getType(), supplyDemand.getUserId(), supplyDemand.getPublishTime());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        delete(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Integer shId) {
        if (shId != null) {
            requireSupplyDemand(id, shId);
        }
        ZpSupplyDemand zpSupplyDemand = new ZpSupplyDemand();
        zpSupplyDemand.setId(id);
        zpSupplyDemand.setDeleted(true);
        int result = supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand);
        if (1 > result) {
            return;
        }
        infoClient.deleteBySupplyDemand(id);
        sdTagService.deleteAllTagById(id);
    }

    @Override
    public int countByShIdAndType(Integer shId, Integer type) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("type", type);
        return supplyDemandMapper.selectCountByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(ZpSupplyDemand dto) {
        dto.setId(SequenceUtils.getLongSequence());
        dto.setCreateTime(new Date());
        dto.setUpdateTime(new Date());
        dto.setOnline(true);
        dto.setPublishTime(new Date());
        UserBo user = memberUserSpi.getByIdWithMemberInfo(dto.getUserId());
        dto.setJobName(user.getJobName());
        supplyDemandMapper.insertSelective(dto);
        sdTagService.addSdTags(dto.getSupplyTagIds(), dto.getId(), dto.getShId());
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode) {
        return supplyDemandMapper.searchTitle(shId, keyword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseSupplyOrDemand(AddSupplyDemandDTO demandDto) {
        Date now = new Date();
        ZpSupplyDemand supplyDemand = new ZpSupplyDemand();
        BeanUtils.copyProperties(demandDto, supplyDemand);
        supplyDemand.setId(SequenceUtils.getLongSequence());
        supplyDemand.setOnline(true);
        supplyDemand.setPublishTime(now);
        supplyDemand.setCreateTime(now);
        supplyDemand.setUpdateTime(now);
        supplyDemandMapper.insertSelective(supplyDemand);
        sdTagService.addSdTags(demandDto.getSupplyTagIds(), supplyDemand.getId(), demandDto.getShId());
    }

    @Override
    public void updateSupplyOrDemand(AddSupplyDemandDTO demandDto) {
        ZpSupplyDemand supplyDemand = new ZpSupplyDemand();
        BeanUtils.copyProperties(demandDto, supplyDemand);
        Date now = new Date();
        supplyDemand.setUpdateTime(now);
        supplyDemand.setAudit((byte) ChamberAuditEnum.NOT_AUDIT.getType().intValue());
        supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
        sdTagService.processTagItems(supplyDemand.getId(), demandDto.getShId(), demandDto.getSupplyTagIds());
    }

    @Override
    public Map<String, Object> getMySupplyDemandList(Integer shId, Long userId, String keyword, Integer type, Integer page, Integer size) {
        requireUserInChamber(shId, userId);
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        if (type != null) {
            criteria.andEqualTo("type", type);
        } else {
            criteria.andIn("type", Arrays.asList(0, 1));
        }
        if (StringUtils.isNotBlank(keyword)) {
            String likeKeyword = "%" + keyword.trim() + "%";
            Example.Criteria keywordCriteria = example.createCriteria().orLike("tags", likeKeyword).orLike("title", likeKeyword);
            example.and(keywordCriteria);
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> list = supplyDemandMapper.selectByExample(example);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("total", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    public ZpSupplyDemand getMySupplyDemandDetail(Integer shId, Long userId, Long id) {
        return fillTagInfo(id, getOwnedSupplyDemand(shId, userId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseMySupplyDemand(AddSupplyDemandDTO demandDto, Long userId) {
        UserBo user = requireUserInChamber(demandDto.getShId(), userId);
        validateMmsSupplyDemand(demandDto);
        assertMmsWritePermission(demandDto.getShId(), userId, demandDto.getType());
        demandDto.setUserId(userId);
        demandDto.setUserName(user.getUsername());
        releaseSupplyOrDemand(demandDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMySupplyDemand(AddSupplyDemandDTO demandDto, Long userId) {
        ZpSupplyDemand owned = getOwnedSupplyDemand(demandDto.getShId(), userId, demandDto.getId());
        validateMmsSupplyDemand(demandDto);
        if (!Objects.equals(demandDto.getType(), owned.getType())) {
            throw new ValidateException("供需类型不可修改！");
        }
        assertMmsWritePermission(owned.getShId(), userId, owned.getType());
        UserBo user = requireUserInChamber(demandDto.getShId(), userId);
        demandDto.setUserId(userId);
        demandDto.setUserName(user.getUsername());
        if (demandDto.getExpireTime() == null) {
            supplyDemandMapper.clearExpireTime(demandDto.getId());
        }
        updateSupplyOrDemand(demandDto);
    }

    private void assertMmsWritePermission(Integer shId, Long userId, Integer type) {
        Integer resourceId = type == 1 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId() : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
        resourcePermissionSpi.checkWriteAccess(shId, userId, resourceId);
    }

    private void validateMmsSupplyDemand(AddSupplyDemandDTO demandDto) {
        Integer type = demandDto.getType();
        if (type == null || (type != 0 && type != 1)) {
            throw new ValidateException("供需类型不正确！");
        }
        if (StringUtils.isBlank(demandDto.getSupplyTagIds())) {
            return;
        }
        List<Integer> tagIds;
        try {
            tagIds = CommonUtil.getIdList(demandDto.getSupplyTagIds(), ",");
        } catch (NumberFormatException e) {
            throw new ValidateException("供需分类不正确！");
        }
        if (tagIds.isEmpty()) {
            return;
        }
        List<XhyClassification> classifications = classificationService.getByIds(demandDto.getShId(), tagIds);
        Integer supplyDemandTagType = SupplyTypeMapper.toClassificationType(0);
        Set<Integer> requestedIds = new HashSet<>(tagIds);
        boolean valid = classifications != null && classifications.size() == requestedIds.size() && classifications.stream().allMatch(e -> Objects.equals(supplyDemandTagType, e.getType()));
        if (!valid) {
            throw new ValidateException("供需分类不正确！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMySupplyDemand(Integer shId, Long userId, Long id) {
        getOwnedSupplyDemand(shId, userId, id);
        delete(id);
    }

    private UserBo requireUserInChamber(Integer shId, Long userId) {
        UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
        if (user == null || !Objects.equals(shId, user.getShId())) {
            throw new NoAuthorityException();
        }
        return user;
    }

    private ZpSupplyDemand getOwnedSupplyDemand(Integer shId, Long userId, Long id) {
        requireUserInChamber(shId, userId);
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectOneByExample(example);
        if (supplyDemand == null) {
            throw new ValidateException("未找到供求详情！");
        }
        return supplyDemand;
    }

    @Override
    public Map<String, Object> getSupplyOrDemandListByBranchId(Integer branchId, String keyword, Integer type, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> list = supplyDemandMapper.getSupplyOrDemandList(branchId, type, keyword);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public Map<String, Object> getAllSupplyOrDemandList(Integer shId, String keyword, String tagName, Integer type, Boolean merge, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> list = supplyDemandMapper.getAllSupplyOrDemandList(shId, keyword, tagName, type, merge);
        List<ZpSupplyDemand> collect = list.stream().filter(e -> e.getViewDisplay() == null).collect(Collectors.toList());
        if ((!collect.isEmpty())) {
            //初始化供求的viewDisplay值
            collect.forEach(e -> e.setViewDisplay(e.getViewCount()));
            list.forEach(e -> e.setViewDisplay(e.getViewDisplay() == null ? e.getViewCount() : e.getViewDisplay()));
            //入库
            supplyDemandMapper.batchUpdateSelective(collect);
        }
        List<Long> userIds = list.stream().map(ZpSupplyDemand::getUserId).filter(Objects::nonNull).filter(e -> e > 0).collect(Collectors.toList());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        list.forEach(e -> {
            Long userId = e.getUserId();
            if (userId != null) {
                UserBo memberUser = userMap.get(userId);
                if (memberUser != null) {
                    e.setMemberType(memberUser.getMemberType());
                } else {
                    log.error("=======供求userId未找到对应的数据：{}", userId);
                }
            }
        });
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getListForPc(Integer shId, Integer tagId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> demandList = supplyDemandMapper.getListByTagId(shId, tagId);
        List<HomeModuleItem> list = demandList.stream().map(this::toHomeModuleItem).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(demandList).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public List<ZpSupplyDemand> getByIds(Integer shId, List<Long> supplyDemandIds) {
        if (supplyDemandIds == null || supplyDemandIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", supplyDemandIds);
        return supplyDemandMapper.selectByExample(example);
    }

    @Override
    public List<ZpSupplyDemand> getSupplyOrDemandList(Integer shId, String keyword) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(keyword)) {
            example.and().andLike("title", "%" + keyword + "%");
        }
        return supplyDemandMapper.selectByExample(example);
    }

    @Override
    public void onTop(Long id, Boolean onTop) {
        onTop(id, onTop, null);
    }

    @Override
    public void onTop(Long id, Boolean onTop, Integer shId) {
        if (shId != null) {
            requireSupplyDemand(id, shId);
        }
        ZpSupplyDemand supplyDemand = new ZpSupplyDemand();
        supplyDemand.setId(id);
        supplyDemand.setOnTop(onTop);
        supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
    }

    @Override
    public void updateViewDisplay(Long id, Integer viewDisplay, Integer shId) {
        requireSupplyDemand(id, shId);
        ZpSupplyDemand supplyDemand = new ZpSupplyDemand();
        supplyDemand.setId(id);
        supplyDemand.setViewDisplay(viewDisplay);
        supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
    }

    private HomeModuleItem toHomeModuleItem(ZpSupplyDemand demand) {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(demand.getId());
        item.setCategorySn(demand.getSupplyTagIds() == null ? null : Integer.parseInt(demand.getSupplyTagIds().split(",")[0]));
        item.setParentSn(CategoryEnum.SUPPLY_DEMAND_INFO.getCategorySn());
        item.setForeword(demand.getTags());
        item.setTitle(demand.getTitle());
        item.setTag(demand.getType() == 1 ? "供应" : "需求");
        item.setPublishTime(demand.getPublishTime());
        Date publishTime = item.getPublishTime();
        item.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
        item.setThumbImg(demand.getThumbImg());
        item.setDisplayedPublisher(demand.getDisplayedPublisher());
        if (demand.getTagNames() != null) {
            item.setTagNames(String.join(",", demand.getTagNames()));
        }
        return item;
    }
}
