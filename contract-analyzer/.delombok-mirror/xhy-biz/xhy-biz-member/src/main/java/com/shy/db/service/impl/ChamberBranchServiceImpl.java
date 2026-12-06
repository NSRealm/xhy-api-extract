package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.BranchAddEvent;
import com.shy.common.event.BranchDeleteEvent;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.OfferApplyMemberTypeUtil;
import com.shy.common.util.RegionCache;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.vo.SearchResultVO;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.TkChamberBranchMapper;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dto.ChamberInfoCountDto;
import com.shy.db.dto.OfferApplyBranchConfigDto;
import com.shy.db.dto.OfferApplyBranchItemDto;
import com.shy.db.dto.UpdateOfferApplyBranchConfigDto;
import com.shy.db.entity.*;
import com.shy.db.enums.BranchTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class ChamberBranchServiceImpl implements ChamberBranchService, SortDragEnable {

    private static final String UPLINE_ONLINE_CONDITION = "(upline is null or upline = 1)";
    private static final String APPLY_BRANCH_MODE_MEMBER = "memberApply";
    private static final String APPLY_BRANCH_MODE_OFFER = "offerApply";
    /** 专委会主页码落点与 scene 前缀，需与 mina utils/committeeHomeScene.js 保持一致 */
    private static final String COMMITTEE_HOME_PAGE = "package-home/pages/branchShow/branchShow";
    private static final String COMMITTEE_HOME_SCENE_PREFIX = "bd_";

    @Autowired
    private TkChamberBranchMapper chamberBranchMapper;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private MemberQueryService memberQueryService;
    // 会员行批量更新走 mapper-only 写支撑（#4049 断环：不再注入 MemberWriteService）
    @Autowired
    private MemberRowWriteSupport memberRowWriteSupport;
    @Autowired
    private FormService formService;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private SupplyDemandTagService sdTagService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    @Override
    public Map<String, Object> getList(Integer shId, Integer branchType, Integer tagId, String branchName) {
        List<TkChamberBranch> list = getChamberBranches(shId, branchType, branchName, tagId);
        setTagName(shId, list);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", list.size());

        return map;
    }

    @Override
    public Map<String, Object> getBranchList(Integer shId, List<Integer> branchType, Integer tagId, String branchName) {
        ZPExample example = new ZPExample(TkChamberBranch.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        criteria.andCondition(UPLINE_ONLINE_CONDITION);
        if (branchType != null) {
            criteria.andIn("branchType", branchType);
        }
        if (branchName != null) {
            criteria.andLike("branchName", "%" + branchName + "%");
        }
        example.setOrderByClause("branch_type,sort_order");

        List<TkChamberBranch> chamberBranches = chamberBranchMapper.selectByExample(example);
        if (tagId != null) {
            chamberBranches = chamberBranches.stream().filter(e -> tagId.equals(e.getTagId())).collect(Collectors.toList());
        }
        setTagName(shId, chamberBranches);
        Map<String, Object> map = new HashMap<>();
        map.put("list", chamberBranches);
        map.put("count", chamberBranches.size());

        return map;
    }

    @Override
    public Map<String, Object> getListWithOutSettledChamber(Integer shId, Integer branchType, Integer tagId, String branchName, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkChamberBranch> list = getChamberBranches(shId, branchType, branchName, tagId);
        setTagName(shId, list);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getListWithOutSettledChamberOnline(Integer shId, Integer branchType, Integer tagId, String branchName, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkChamberBranch> list = getChamberBranchesOnline(shId, branchType, branchName, tagId);
        setTagName(shId, list);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    private List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId) {
        return queryChamberBranches(shId, branchType, branchName, tagId, false);
    }

    private List<TkChamberBranch> getChamberBranchesOnline(Integer shId, Integer branchType, String branchName, Integer tagId) {
        return queryChamberBranches(shId, branchType, branchName, tagId, true);
    }

    private List<TkChamberBranch> queryChamberBranches(Integer shId, Integer branchType, String branchName, Integer tagId, boolean onlineOnly) {
        ZPExample example = new ZPExample(TkChamberBranch.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andNotEqualTo("branchType", 3);
        if (onlineOnly) {
            criteria.andCondition(UPLINE_ONLINE_CONDITION);
        }
        if (branchType != null) {
            criteria.andEqualTo("branchType", branchType);
        }
        if (branchName != null) {
            criteria.andLike("branchName", "%" + branchName + "%");
        }
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        example.setOrderByClause("branch_type,sort_order");

        return chamberBranchMapper.selectByExample(example);
    }

    //set分支机构的分类标签
    private void setTagName(Integer shId, List<TkChamberBranch> list) {
        List<Integer> ids = list.stream().map(TkChamberBranch::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, String> tagNameIdMap = classificationService.getTagNameByIds(shId, ids);
        list.forEach(e -> {
            Integer tagId = e.getTagId();
            if (tagId == null) {
                e.setTagName("");
            } else {
                String tagName = tagNameIdMap.get(tagId);
                e.setTagName(tagName == null ? "" : tagName);
            }
        });
    }

    @Override
    public List<TkChamberBranch> getChamberBranches(Integer shId, Integer branchType, String branchName) {
        return getChamberBranches(shId, branchType, branchName, null);
    }

    @Override
    public List<TkChamberBranch> getChamberBranchesOnline(Integer shId, Integer branchType, String branchName) {
        return getChamberBranchesOnline(shId, branchType, branchName, null);
    }

    /**
     * 按登录租户校验分支机构归属，避免管理端按 id 操作其他协会的数据。
     */
    private TkChamberBranch requireBranch(Integer id, Integer shId) {
        AssertUtils.error(id == null || shId == null, "机构参数不正确！");
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(branch == null || Objects.equals(branch.getDeleted(), 1), "分支机构不存在");
        return branch;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setUpline(Integer id, Integer upline) {
        AssertUtils.error(id == null, "分支机构id不能为空");
        AssertUtils.error(upline == null || (upline != 0 && upline != 1), "upline参数错误");
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKey(id);
        AssertUtils.error(branch == null || Objects.equals(branch.getDeleted(), 1), "分支机构不存在");
        if (branch.getBranchType() != null && Integer.valueOf(3).equals(branch.getBranchType())) {
            throw new ValidateException("入驻商会不支持撤销！");
        }
        TkChamberBranch update = new TkChamberBranch();
        update.setId(id);
        update.setUpline(upline);
        update.setUpdateTime(new Date());
        chamberBranchMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setUpline(Integer id, Integer upline, Integer shId) {
        branchScopeGuard.assertHeadquarters();
        requireBranch(id, shId);
        setUpline(id, upline);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TkChamberBranch branch) {
        TkChamberBranch chamberBranch = getBranchByName(branch.getShId(), branch.getBranchName());
        if (chamberBranch != null && !chamberBranch.getId().equals(branch.getId())) {
            throw new ValidateException("分支机构已存在!");
        }
        TkChamberBranch old = getById(branch.getId());
        if (!old.getBranchName().equals(branch.getBranchName())) {
            List<XhyMember> memberList = memberQueryService.getByJobNameLikeBranch(old.getShId(), old.getBranchName());
            if (!memberList.isEmpty()) {
                memberList.forEach(e -> e.setJobName(e.getJobName().replaceAll(old.getBranchName(), branch.getBranchName())));
                memberRowWriteSupport.batchUpdateSelective(memberList);
                //修改表单数据
                List<Long> memberIds = memberList.stream().map(XhyMember::getId).collect(Collectors.toList());
                formService.upsertSingleFieldAnswerByRecordIds(old.getShId(), StaticFieldPool.BRANCH_ID, SubjectEnum.MEMBER_FIELD_FORM,
                        memberIds ,Collections.singletonList(new FormAnswerItem(branch.getBranchName(), branch.getId().toString())));
            }

        }
        //修改标签以及商会分类，目前只支持入驻商会
        updateTagByBranchId(branch);

        branch.setUpdateTime(new Date());
        branch.setSortOrder(null);
        chamberBranchMapper.updateByPrimaryKeySelective(branch);
        if (branch.getTagId() == null) {
            chamberBranchMapper.removeTagId(branch.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TkChamberBranch branch, Integer shId) {
        requireBranch(branch.getId(), shId);
        // 分会管理员只能改本机构资料，跨机构直接无访问权限
        branchScopeGuard.assertBranch(branch.getId());
        // 归属以登录租户为准，忽略请求体里的 shId
        branch.setShId(shId);
        update(branch);
    }

    @Override
    public TkChamberBranch getById(Integer id) {
        return chamberBranchMapper.selectByPrimaryKey(id);
    }

    @Override
    public TkChamberBranch detail(Integer id, Boolean needTag) {
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKey(id);
        if (Integer.valueOf(3).equals(branch.getBranchType()) && needTag) {
            List<ZpSupplyDemandTag> demandTagList = sdTagService.getBySupplyDemandId(branch.getShId(), id.longValue());
            String classificationIds = demandTagList.stream().map(e -> e.getSupplyTagId().toString()).collect(Collectors.joining(","));
            branch.setClassificationIds(classificationIds);
            //这里是将父标签id和子标签id分开返回给前端
            //获取该商会所有的父标签id（协会标签：迁移后存于 xhy_classification.type=CHAMBER_TAG）
            List<XhyClassification> tagList = classificationService.getListByType(branch.getShId(),
                    ClassificationTypeEnum.CHAMBER_TAG.getType(), 0, null, null, null);
            //获取该商会所有的标签id，这里是用逗号拼在一起的(包含父子标签，主要就是想将他们两个分开)
            String ids = branch.getClassificationIds();
            if (StringUtils.isNotEmpty(ids)) {
                if (tagList != null) {
                    //都转化为list集合方便处理
                    List<Integer> parentIdTags = tagList.stream().map(XhyClassification::getId).collect(Collectors.toList());
                    String[] arrIds = ids.split(",");
                    List<String> idsList = new ArrayList<>(arrIds.length);
                    Collections.addAll(idsList, arrIds);
                    for (String arrId : arrIds) {
                        //如果tagList包含的话说明该id是父标签id
                        if (parentIdTags.contains(Integer.parseInt(arrId))) {
                            branch.setParentId(arrId);
                            idsList.remove(arrId);
                            branch.setSonId(idsList.toString().replace("[", "")
                                    .replace("]", "")
                                    .replace(" ", ""));
                            break;
                        }
                    }
                }
            }

        } else {
            setTagName(branch.getShId(), Collections.singletonList(branch));
        }
        return branch;
    }

    @Override
    public TkChamberBranch detail(Integer id, Boolean needTag, Integer shId) {
        requireBranch(id, shId);
        return detail(id, needTag);
    }

    @Override
    public Map<Integer, String> getByIds(List<Integer> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.or().andIn("id", branchIds);
        return chamberBranchMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode) {
        return chamberBranchMapper.searchTitle(shId, keyword);
    }

    @Override
    public List<TkChamberBranch> getChamberBranchesWithoutSettle(Integer shId) {
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andNotEqualTo("branchType", 3)
                .andCondition(UPLINE_ONLINE_CONDITION);
        example.setOrderByClause("branch_type,sort_order");
        return chamberBranchMapper.selectByExample(example);
    }

    @Override
    public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
        List<TkChamberBranch> chamberBranches = getChamberBranches(shId, null, null);
        Map<Integer, String> map = chamberBranches
                .stream()
                .collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName));
        if (needChamberName) {
            TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
            String chamberName = StringUtils.isNotBlank(chamber.getShortName())
                    ? chamber.getShortName() : chamber.getName();
            map.put(0, chamberName);
        } else {
            map.put(0, "");
        }
        return map;
    }

    @Override
    public List<TkChamberBranch> getListByTagId(Integer shId, Integer tagId) {
        ZPExample example = new ZPExample(TkChamberBranch.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andNotEqualTo("branchType", 3)
                .andEqualTo("deleted", 0);
        criteria.andCondition(UPLINE_ONLINE_CONDITION);
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        example.setOrderByClause("sort_order");
        return chamberBranchMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getSettleList(Integer shId, String branchName, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkChamberBranch> chamberBranches = getChamberBranches(shId, 3, branchName);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", chamberBranches);
        map.put("total", ((int) PageInfo.of(chamberBranches).getTotal()));

        return map;
    }

    @Override
    public boolean getIsCommittee(Integer branchId) {
        if (branchId == null || branchId == 0) {
            return false;
        }
        TkChamberBranch chamberBranch = chamberBranchMapper.selectByPrimaryKey(branchId);
        return chamberBranch != null && Integer.valueOf(2).equals(chamberBranch.getBranchType());
    }

    @Override
    public String getCommitteeHomeCode(Integer shId, Integer branchId, Integer adminBranch) {
        AssertUtils.error(shId == null || shId <= 0 || branchId == null || branchId <= 0, "机构参数不正确！");
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKey(branchId);
        AssertUtils.error(branch == null || Objects.equals(branch.getDeleted(), 1), "机构不存在或已删除！");
        AssertUtils.error(!Objects.equals(branch.getShId(), shId), "机构不属于当前协会！");
        // 分会身份（adminBranch>0）只能给自己出码，总会不受限
        if (adminBranch != null && adminBranch > 0) {
            AssertUtils.error(!adminBranch.equals(branchId), "只能生成本机构的主页码！");
        }
        AssertUtils.error(!Objects.equals(branch.getBranchType(), BranchTypeEnum.SPECIAL_COMMITTEE.getType()),
                "只有专委会才能生成主页码！");
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        AssertUtils.error(chamber == null || Objects.equals(chamber.getDeleted(), 1), "协会不存在！");
        String code = wxQrCodeUtil.getWxaCodeUnLimitChecked(chamber.getAppid(), chamber.getSecret(),
                COMMITTEE_HOME_PAGE, shId, COMMITTEE_HOME_SCENE_PREFIX + branchId, false);
        AssertUtils.error(StringUtils.isBlank(code), "二维码生成失败，请稍后重试！");
        return code;
    }

    @Override
    public Integer getBranchType(Integer branchId) {
        if (branchId == null) {
            return 0;
        }
        if (branchId == 0) {
            return 1;
        }
        TkChamberBranch branch = getById(branchId);
        return branch.getBranchType();
    }

    @Override
    public Map<String, Integer> getBranchNameMap(Integer shId) {
        List<TkChamberBranch> chamberBranches = getChamberBranches(shId, null, null);
        Map<String, Integer> branchMap = chamberBranches.stream().collect(Collectors.toMap(TkChamberBranch::getBranchName, TkChamberBranch::getId));
        branchMap.put("总会", 0);
        return branchMap;
    }

    @Override
    public List<TkChamberBranch> getBranchWithMemberExist(Integer shId, Boolean isOffer) {
        List<Integer> ids = memberQueryService.getBranchIdsByShId(shId, isOffer);
        AssertUtils.error(ids.isEmpty(), "暂无数据！");
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.or().andIn("id", ids).andCondition(UPLINE_ONLINE_CONDITION);
        example.setOrderByClause("branch_type,sort_order,id");
        return chamberBranchMapper.selectByExample(example);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void insert(TkChamberBranch branch) {
        Integer shId = branch.getShId();
        TkChamberBranch chamberBranch = getBranchByName(shId, branch.getBranchName());
        if (chamberBranch != null) {
            throw new ValidateException("分会名已存在！");
        }
        branch.setSortOrder(getMaxSort(branch.getShId(), branch.getBranchType()));
        branch.setUpdateTime(new Date());
        if (branch.getCreateTime() == null) {
            branch.setCreateTime(new Date());
        }
        if (branch.getUpline() == null) {
            branch.setUpline(1);
        }
        chamberBranchMapper.insertSelective(branch);

        //添加标签以及商会分类
        if (Integer.valueOf(3).equals(branch.getBranchType())) {
            branch.setTags(branch.getClassificationTags());
            branch.setBranchClass(branch.getBranchClass());
            chamberBranchMapper.updateByPrimaryKeySelective(branch);
            //将入驻商会和标签表之间相关联
            sdTagService.addSdTags(branch.getClassificationIds(), branch.getId().longValue(), shId);
        }


        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (!Integer.valueOf(3).equals(branch.getBranchType())) {
            chamber.setHaveBranch(1);
            chamberMapper.updateByPrimaryKeySelective(chamber);
        }

        //初始化分会职务
        int branchType = branch.getBranchType();
        //入驻商会、 服务中心使用的也是分会的职务
        if (branchType == BranchTypeEnum.SETTLED_IN.getType() ||
                branchType == BranchTypeEnum.SERVICE_CENTRE.getType()) {
            branchType = BranchTypeEnum.BRANCH.getType();
            branch.setBranchType(branchType);
        }
        applicationContext.publishEvent(new BranchAddEvent(branch.toBo()));

        infoClient.initCategory(branch.getShId(), branch.getId(), branch.getBranchType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(TkChamberBranch branch, Integer shId) {
        // 机构骨架由总会维护：分会管理员不能新增分支机构
        branchScopeGuard.assertHeadquarters();
        // 新增时归属只认登录租户
        branch.setShId(shId);
        insert(branch);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int delete(Integer id) {
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKey(id);

        if (null == branch) {
            return 0;
        }
        XhyMember exist = memberQueryService.getExistByShIdAndBranchId(branch.getShId(), id);
        if (exist != null) {
            throw new ValidateException("分支机构中存有会员，无法删除！");
        }
        branch.setDeleted(1);
        int result = chamberBranchMapper.updateByPrimaryKeySelective(branch);
        if (1 > result) {
            return 0;
        }
        updateSortByDelete(branch.getShId(), branch.getSortOrder());

        List<TkChamberBranch> chamberBranches = getChamberBranches(branch.getShId(), null, null);
        if (chamberBranches.isEmpty()) {
            TkChamber chamber = new TkChamber();
            chamber.setId(branch.getShId());
            chamber.setHaveBranch(0);
            chamberMapper.updateByPrimaryKeySelective(chamber);
        }

        applicationContext.publishEvent(new BranchDeleteEvent(branch.getShId(), branch.getId()));

        //删除相关联的标签项
        if (Integer.valueOf(3).equals(branch.getBranchType())) {
            sdTagService.deleteAllTagById(branch.getId().longValue());
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Integer id, Integer shId) {
        branchScopeGuard.assertHeadquarters();
        requireBranch(id, shId);
        return delete(id);
    }

    private void updateSortByDelete(Integer shId, Integer sortOrder) {
        chamberBranchMapper.updateSortByDelete(shId, sortOrder);
    }


    /**
     * 批量查询分支机构数量 Map<shId, 分支机构数量>
     * @param shIds
     * @return
     */
    @Override
    public Map<Integer, Integer> batchSelectCount(List<Integer> shIds) {
        List<ChamberInfoCountDto> countDtoList = chamberBranchMapper.batchSelectCount(shIds);
        return countDtoList.stream()
                .collect(Collectors.toMap(ChamberInfoCountDto::getShId, ChamberInfoCountDto::getBranchCount));
    }

    @Override
    public TkChamberBranch findByBranchIdAndShId(int shId, Integer branchId) {
        if (branchId == null || branchId == 0) {
            return null;
        }
        return chamberBranchMapper.selectByPrimaryKey(branchId);
    }

    @Override
    public TkChamberBranch getBranchByName(Integer shId, String branchName) {
        TkChamberBranch record = new TkChamberBranch();
        record.setBranchName(branchName);
        record.setShId(shId);
        record.setDeleted(0);
        return chamberBranchMapper.selectLimitOne(record, null, null);
    }

    @Override
    public void move(Integer id, Integer sortOrder) {
        TkChamberBranch chamberBranch = chamberBranchMapper.selectByPrimaryKey(id);
        if (chamberBranch == null) {
            throw new ValidateException("未找到分支机构信息！");
        }
        if (Integer.valueOf(3).equals(chamberBranch.getBranchType())) {
            throw new ValidateException("入驻商会不支持排序！");
        }
        List<TkChamberBranch> list = getChamberBranches(chamberBranch.getShId(), chamberBranch.getBranchType(), null);
        arrangeSort(list, sortOrder, id);
        chamberBranchMapper.batchUpdateSelective(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        branchScopeGuard.assertHeadquarters();
        requireBranch(id, shId);
        move(id, sortOrder);
    }

    private Integer getMaxSort(Integer shId, Integer branchType) {
        return chamberBranchMapper.getMaxSort(shId, branchType) + 1;
    }

    @Override
    public void batchUpdate(List<TkChamberBranch> branches) {
        chamberBranchMapper.batchUpdateSelective(branches);
    }

    /**
     * 修改标签以及商会分类，目前只支持入驻商会
     *
     * @param branch
     */
    private void updateTagByBranchId(TkChamberBranch branch) {
        if (Integer.valueOf(3).equals(branch.getBranchType())) {
            sdTagService.processTagItems(branch.getBranchId().longValue(), branch.getShId(), branch.getClassificationIds());
            branch.setBranchClass(branch.getBranchClass());
            branch.setTags(branch.getClassificationTags());
        }
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event){
        if (!event.getType().equals(ClassificationTypeEnum.BRANCH.getType())) {
            return;
        }
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.or().andEqualTo("shId", event.getShId()).andEqualTo("tagId", event.getTagId())
                .andEqualTo("deleted", 0);
        List<TkChamberBranch> branches = chamberBranchMapper.selectByExample(example);
        if (!branches.isEmpty()) {
            branches.forEach(e -> e.setTagId(null));
            chamberBranchMapper.batchUpdate(branches);
        }
    }

    /**
     * 获取服务中心的服务区域行政代码（仅服务中心模式生效）
     * @param branchId 分支机构ID
     * @return 服务区域行政代码，非服务中心返回null
     */
    @Override
    public String getServiceRegionCodeIfServiceCentre(Integer branchId) {
        if (branchId == null || branchId == 0) {
            return null;
        }
        TkChamberBranch branch = chamberBranchMapper.selectByPrimaryKey(branchId);
        if (branch != null && Integer.valueOf(BranchTypeEnum.SERVICE_CENTRE.getType()).equals(branch.getBranchType())) {
            return RegionCache.getDistrictsByCodeLike(branch.getServiceRegionCode());
        }
        return null;
    }

    public List<TkChamberBranch> getOfferApplyBranchList(Integer shId, Integer memberType) {
        return getApplyBranchList(shId, memberType, APPLY_BRANCH_MODE_OFFER);
    }

    @Override
    public List<TkChamberBranch> getMemberApplyBranchList(Integer shId, Integer memberType) {
        return getApplyBranchList(shId, memberType, APPLY_BRANCH_MODE_MEMBER);
    }

    private List<TkChamberBranch> getApplyBranchList(Integer shId, Integer memberType, String mode) {
        AssertUtils.error(memberType == null || (memberType != 1 && memberType != 2), "memberType参数错误");
        List<Integer> allowedTypes = OfferApplyMemberTypeUtil.allowedTypesForMemberType(memberType);
        List<TkChamberBranch> branches = getChamberBranchesOnline(shId, null, null);
        List<TkChamberBranch> filtered = branches.stream()
                .filter(branch -> {
                    Integer type = resolveBranchApplyMemberType(branch, mode);
                    return allowedTypes.contains(type);
                })
                .collect(Collectors.toList());
        List<TkChamberBranch> result = new ArrayList<>(filtered);
        if (isChamberApplyAllowed(shId, memberType, mode)) {
            result.add(0, buildChamberBranchItem(shId));
        }
        return result;
    }

    @Override
    public boolean isOfferApplyBranchAllowed(Integer shId, Integer branchId, Integer memberType) {
        return isApplyBranchAllowed(shId, branchId, memberType, APPLY_BRANCH_MODE_OFFER);
    }

    @Override
    public boolean isMemberApplyBranchAllowed(Integer shId, Integer branchId, Integer memberType) {
        return isApplyBranchAllowed(shId, branchId, memberType, APPLY_BRANCH_MODE_MEMBER);
    }

    private boolean isApplyBranchAllowed(Integer shId, Integer branchId, Integer memberType, String mode) {
        if (branchId == null || branchId == 0) {
            return isChamberApplyAllowed(shId, memberType, mode);
        }
        TkChamberBranch branch = findByBranchIdAndShId(shId, branchId);
        if (branch == null || !Objects.equals(branch.getShId(), shId) || Objects.equals(branch.getDeleted(), 1)) {
            return false;
        }
        if (branch.getUpline() != null && branch.getUpline() == 0) {
            return false;
        }
        Integer type = resolveBranchApplyMemberType(branch, mode);
        return OfferApplyMemberTypeUtil.allowsMemberType(type, memberType);
    }

    @Override
    public OfferApplyBranchConfigDto getOfferApplyBranchConfig(Integer shId, String mode) {
        OfferApplyBranchConfigDto configDto = new OfferApplyBranchConfigDto();
        boolean memberMode = isMemberApplyMode(mode);
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        configDto.setChamberOfferApplyMemberType(resolveChamberApplyMemberType(globalConfig, APPLY_BRANCH_MODE_OFFER));
        configDto.setChamberMemberApplyMemberType(resolveChamberApplyMemberType(globalConfig, APPLY_BRANCH_MODE_MEMBER));
        if (memberMode) {
            configDto.setChamberOfferApplyMemberType(configDto.getChamberMemberApplyMemberType());
        }
        List<TkChamberBranch> branches = getChamberBranchesOnline(shId, null, null);
        List<OfferApplyBranchItemDto> items = branches.stream().map(branch -> {
            OfferApplyBranchItemDto item = new OfferApplyBranchItemDto();
            item.setId(branch.getId());
            item.setBranchName(branch.getBranchName());
            item.setBranchType(branch.getBranchType());
            item.setOfferApplyMemberType(resolveBranchApplyMemberType(branch, APPLY_BRANCH_MODE_OFFER));
            item.setMemberApplyMemberType(resolveBranchApplyMemberType(branch, APPLY_BRANCH_MODE_MEMBER));
            if (memberMode) {
                item.setOfferApplyMemberType(item.getMemberApplyMemberType());
            }
            return item;
        }).collect(Collectors.toList());
        configDto.setBranches(items);
        return configDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOfferApplyBranchConfig(UpdateOfferApplyBranchConfigDto dto) {
        Integer shId = dto.getShId();
        boolean memberMode = isMemberApplyMode(dto.getMode());
        Set<Integer> personalIds = toIdSet(dto.getPersonalBranchIds());
        Set<Integer> companyIds = toIdSet(dto.getCompanyBranchIds());
        int chamberType = OfferApplyMemberTypeUtil.mergeType(
                Boolean.TRUE.equals(dto.getChamberPersonalChecked()),
                Boolean.TRUE.equals(dto.getChamberCompanyChecked()));
        XhyGlobalConfig globalConfig = new XhyGlobalConfig();
        globalConfig.setId(shId);
        if (memberMode) {
            globalConfig.setMemberApplyChamberMemberType(chamberType);
        } else {
            globalConfig.setOfferApplyChamberMemberType(chamberType);
        }
        chamberConfigService.updateGlobalConfigSelective(globalConfig);

        List<TkChamberBranch> branches = getChamberBranchesOnline(shId, null, null);
        if (branches.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<TkChamberBranch> updates = branches.stream().map(branch -> {
            boolean personalChecked = personalIds.contains(branch.getId());
            boolean companyChecked = companyIds.contains(branch.getId());
            TkChamberBranch update = new TkChamberBranch();
            update.setId(branch.getId());
            int type = OfferApplyMemberTypeUtil.mergeType(personalChecked, companyChecked);
            if (memberMode) {
                update.setMemberApplyMemberType(type);
            } else {
                update.setOfferApplyMemberType(type);
            }
            update.setUpdateTime(now);
            return update;
        }).collect(Collectors.toList());
        batchUpdate(updates);
    }

    private boolean isChamberApplyAllowed(Integer shId, Integer memberType, String mode) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Integer chamberType = resolveChamberApplyMemberType(globalConfig, mode);
        return OfferApplyMemberTypeUtil.allowsMemberType(chamberType, memberType);
    }

    private Integer resolveBranchApplyMemberType(TkChamberBranch branch, String mode) {
        Integer type = isMemberApplyMode(mode) ? branch.getMemberApplyMemberType() : branch.getOfferApplyMemberType();
        return type == null ? OfferApplyMemberTypeUtil.BOTH : type;
    }

    private Integer resolveChamberApplyMemberType(XhyGlobalConfig globalConfig, String mode) {
        if (globalConfig == null) {
            return OfferApplyMemberTypeUtil.BOTH;
        }
        Integer type = isMemberApplyMode(mode)
                ? globalConfig.getMemberApplyChamberMemberType()
                : globalConfig.getOfferApplyChamberMemberType();
        return type == null ? OfferApplyMemberTypeUtil.BOTH : type;
    }

    private boolean isMemberApplyMode(String mode) {
        return APPLY_BRANCH_MODE_MEMBER.equals(mode);
    }

    private TkChamberBranch buildChamberBranchItem(Integer shId) {
        TkChamberBranch branch = new TkChamberBranch();
        branch.setId(0);
        branch.setShId(shId);
        branch.setBranchType(0);
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        String name = chamber != null && StringUtils.isNotBlank(chamber.getShortName())
                ? chamber.getShortName() : "本会";
        branch.setBranchName(name);
        return branch;
    }

    private Set<Integer> toIdSet(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        return ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());
    }

    @Override
    public void updateChangeoverStatus(Integer shId, Integer branchId, int changeoverStatus) {
        TkChamberBranch branch = findByBranchIdAndShId(shId, branchId);
        AssertUtils.error(branch == null, "分支机构不存在");
        TkChamberBranch update = new TkChamberBranch();
        update.setId(branch.getId());
        update.setChangeoverStatus(changeoverStatus);
        update.setUpdateTime(new Date());
        chamberBranchMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void updateCurrentSessionId(Integer shId, Integer branchId, Long sessionId) {
        TkChamberBranch branch = findByBranchIdAndShId(shId, branchId);
        AssertUtils.error(branch == null, "分支机构不存在");
        TkChamberBranch update = new TkChamberBranch();
        update.setId(branch.getId());
        update.setCurrentSessionId(sessionId);
        update.setUpdateTime(new Date());
        chamberBranchMapper.updateByPrimaryKeySelective(update);
    }

}
