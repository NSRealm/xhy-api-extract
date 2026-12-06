package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ActivityResourceVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.ActivityResourceUserBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dao.*;
import com.shy.db.dto.ActivityBanquetExportData;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityBanquetCustomer;
import com.shy.db.vo.ActivityResourceMsgVo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/26
 */
@Service
public class ActivityResourceServiceImpl implements ActivityResourceService, SortDragEnable {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ZpActivityResourceGroupMapper resourceGroupMapper;
    @Autowired
    private ZpActivityResourceUserMapper resourceUserMapper;
    @Autowired
    private XhySignUpUserMapper activityUserMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private XhyActivityMapper activityMapper;
    @Autowired
    private ZpActivityResourceMapper activityResourceMapper;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private ActivityTagService activityTagService;
    @Autowired
    private UserService userService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private FormService formService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Object getCustomerList(Integer activityId, Boolean seated, Integer shId, Integer page, Integer size,
                                  String username, Integer resourceId, Integer sortType, Integer sortFiled, Integer jobId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        ZpActivityResource resource = getResourceById(resourceId);

        // 宾客搜索改为按报名表单个人字段匹配（与参会者列表一致，不再按用户表姓名/单位兜底）
        PageHelper.startPage(page, size);
        List<ActivityBanquetCustomer> customers = activityUserMapper.getUserListForBanquet(signUpInfo.getId(), resourceId, shId,
                username, seated, resource.getAgendaId(), sortType, sortFiled, jobId);
        activityTagService.setTagInfo(customers);

        int count = ((int) PageInfo.of(customers).getTotal());
        // 待分配总人数：分栏下线后一律统计全部报名成功的人
        int total = activityUserMapper.getActNumBySuId(signUpInfo.getId());

        if (seated && !customers.isEmpty()) {
            List<Long> actUserIds = customers.stream().map(ActivityBanquetCustomer::getId).collect(Collectors.toList());
            List<ZpActivityResourceUser> userList = getTableUserByActUserIds(actUserIds, resourceId);
            Map<Long, Integer> userMap = userList.stream().collect(Collectors.toMap(ZpActivityResourceUser::getActUserId,
                    ZpActivityResourceUser::getGroupId, (a, b) -> a));

            List<Integer> groupIds = userList.stream().map(ZpActivityResourceUser::getGroupId).collect(Collectors.toList());
            List<ZpActivityResourceGroup> tables = getGroupByIds(groupIds);
            Map<Integer, ZpActivityResourceGroup> tableMap = tables.stream().collect(Collectors.toMap(ZpActivityResourceGroup::getId, e -> e));
            for (ActivityBanquetCustomer customer : customers) {
                customer.setGroupId(userMap.get(customer.getId()));
                customer.setTableOrder(tableMap.getOrDefault(customer.getGroupId(), new ZpActivityResourceGroup()).getSortOrder());
                customer.setTableName(tableMap.getOrDefault(customer.getGroupId(), new ZpActivityResourceGroup()).getTableName());
            }
        }

        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("list", customers);
        vo.put("total", total);
        vo.put("count", count);

        return vo;
    }

    private List<ZpActivityResourceGroup> getGroupByIds(List<Integer> tableIds) {
        ZPExample example = new ZPExample(ZpActivityResourceGroup.class);
        example.or().andIn("id", tableIds).andEqualTo("deleted", 0);
        return resourceGroupMapper.selectByExample(example);
    }

    private List<ZpActivityResourceUser> getTableUserByActUserIds(List<Long> actUserIds, Integer resourceId) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andIn("actUserId", actUserIds).andEqualTo("deleted", 0).andEqualTo("resourceId", resourceId);
        return resourceUserMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createGroup(ZpActivityResourceGroup group) {
        Date now = new Date();
        group.setCreateTime(now);
        group.setUpdateTime(now);
        group.setDeleted(false);
        if (group.getSortOrder() == null) {
            group.setSortOrder(getTableMaxSort(group.getActivityId(), group.getResourceId()) + 1);
        } else {
            updateTableOrder(group.getActivityId(), group.getSortOrder(), group.getResourceId());
            group.setSortOrder(group.getSortOrder() + 1);
        }

        resourceGroupMapper.insertSelective(group);
    }

    private void updateTableOrder(Integer activityId, Integer sortOrder, Integer resourceId) {
        resourceGroupMapper.updateTableOrder(activityId, sortOrder, resourceId);
    }

    @Override
    public Object getGroupList(Integer activityId, Integer page, Integer size, Integer resourceId) {
        PageHelper.startPage(page, size);
        List<ZpActivityResourceGroup> tables = getResourceGroups(activityId, resourceId);
        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("total", ((int) PageInfo.of(tables).getTotal()));
        vo.put("list", tables);
        vo.put("customerNum", getActNumByActivityId(activityId, resourceId));
        vo.put("seatNum", getSeatNumByActivityId(activityId, resourceId));
        return vo;
    }

    private int getSeatNumByActivityId(Integer activityId, Integer resourceId) {
        return resourceGroupMapper.getSeatNumByActivityId(activityId, resourceId);
    }

    private List<ZpActivityResourceGroup> getResourceGroups(Integer activityId, Integer resourceId) {
        ZPExample example = new ZPExample(ZpActivityResourceGroup.class);
        example.or().andEqualTo("activityId", activityId).andEqualTo("resourceId", resourceId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<ZpActivityResourceGroup> groups = resourceGroupMapper.selectByExample(example);
        if (groups.isEmpty()) {
            return groups;
        }
        ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(resourceId);
        List<Integer> groupIds = groups.stream().map(ZpActivityResourceGroup::getId).collect(Collectors.toList());
        List<ZpActivityResourceUser> userList = resourceUserMapper.getBanquetUsersByGroupIds(groupIds);
        activityTagService.setTagInfo(userList);

        Map<Integer, List<ZpActivityResourceUser>> groupMap = userList.stream().collect(Collectors.groupingBy(ZpActivityResourceUser::getGroupId));

        for (ZpActivityResourceGroup group : groups) {
            List<ZpActivityResourceUser> users = groupMap.get(group.getId());
            if (users == null) {
                continue;
            }
            users = users.stream().peek(e -> {
                if (resource.getAutoGroupNo() && StringUtils.isBlank(e.getGroupNo())) {
                    e.setGroupNo(e.getSortOrder().toString());
                }
            }).sorted(Comparator.comparing(ZpActivityResourceUser::getSortOrder)).collect(Collectors.toList());
            group.setUsers(users);
        }
        return groups;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int seat(ZpActivityResourceUser user) {
        if (user.getSeated()) {
            int seated = getUserCountByGroupId(user.getGroupId());
            ZpActivityResourceGroup group = resourceGroupMapper.selectByPrimaryKey(user.getGroupId());
            if (seated + user.getActUserIds().size() > group.getSeatNum()) {
                throw new ValidateException("分配失败,当前组已排满!");
            }
        }

        Map<Long, ZpActivityResourceUser> resourceUserMap = getBanquetUserByActUserIds(user.getActUserIds(), user.getResourceId());
        if (user.getSeated()) {
            Date now = new Date();
            AtomicInteger maxSort = new AtomicInteger(getUserMaxSort(user.getGroupId()));
            List<ZpActivityResourceUser> resourceUserList = user.getActUserIds().stream().filter(e -> !resourceUserMap.containsKey(e))
                    .map(e -> {
                        ZpActivityResourceUser item = new ZpActivityResourceUser();
                        item.setCreateTime(now);
                        item.setUpdateTime(now);
                        item.setDeleted(false);
                        item.setActivityId(user.getActivityId());
                        item.setActUserId(e);
                        item.setResourceId(user.getResourceId());
                        item.setGroupId(user.getGroupId());
                        item.setShId(user.getShId());
                        item.setSortOrder(maxSort.incrementAndGet());
                        item.setId(SequenceUtils.getLongSequence());
                        return item;
                    }).collect(Collectors.toList());
            if (!resourceUserList.isEmpty()) {
                resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(resourceUserList);
            }
        } else {
            List<Long> ids = resourceUserMap.values().stream().map(ZpActivityResourceUser::getId).collect(Collectors.toList());
            if (!ids.isEmpty()) {
                deleteResourceUsers(ids);
                resortGroup(user.getGroupId());
            }
        }
        return 0;
    }

    private void resortGroup(Integer groupId) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<ZpActivityResourceUser> list = resourceUserMapper.selectByExample(example);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setSortOrder(i + 1);
        }
        if (!list.isEmpty()) {
            // 确保按主键排序，避免死锁
            list.sort(Comparator.comparing(ZpActivityResourceUser::getId));
            resourceUserMapper.batchUpdateSelective(list);
        }
    }

    private Map<Long, ZpActivityResourceUser> getBanquetUserByActUserIds(List<Long> actUserIds, Integer resourceId) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andIn("actUserId", actUserIds).andEqualTo("resourceId", resourceId)
                .andEqualTo("deleted", 0);
        return resourceUserMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpActivityResourceUser::getActUserId, e -> e));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveUser(Long id, Integer sortOrder) {
        ZpActivityResourceUser user = resourceUserMapper.selectByPrimaryKey(id);
        List<ZpActivityResourceUser> groupUsers = getGroupUsers(user.getShId(), user.getGroupId());
        arrangeSort(groupUsers, sortOrder, id);
        resourceUserMapper.batchUpdateSelective(groupUsers);
    }

    private List<ZpActivityResourceUser> getGroupUsers(Integer shId, Integer groupId) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andEqualTo("shId",shId).andEqualTo("groupId",groupId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return resourceUserMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveTable(Integer tableId, Integer sortOrder) {
        ZpActivityResourceGroup table = resourceGroupMapper.selectByPrimaryKey(tableId);
        if (table == null) {
            return;
        }
        List<ZpActivityResourceGroup> groupList = getGroupList(table.getShId(), table.getResourceId());
        arrangeSort(groupList, sortOrder, tableId);
        resourceGroupMapper.batchUpdateSelective(groupList);
    }

    private List<ZpActivityResourceGroup> getGroupList(Integer shId, Integer resourceId) {
        ZPExample example = new ZPExample(ZpActivityResourceGroup.class);
        example.or().andEqualTo("shId", shId).andEqualTo("resourceId", resourceId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return resourceGroupMapper.selectByExample(example);
    }

    @Override
    public String export(Integer activityId, Integer resourceId) {
        ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(resourceId);
        List<ZpActivityResourceGroup> groups = getResourceGroups(activityId, resourceId);
        if (groups.isEmpty()) {
            throw new ValidateException("当前资源尚未开始分配！");
        }
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        if (activity == null) {
            throw new ValidateException("未找到活动信息！");
        }

        Map<Integer, Integer> seatMap = new HashMap<>();
        for (ZpActivityResourceGroup table : groups) {
            seatMap.put(table.getSortOrder(), table.getSeatNum());
        }

        List<List<ActivityBanquetExportData>> exportTables = new ArrayList<>();
        for (ZpActivityResourceGroup table : groups) {
            List<ActivityBanquetExportData> exportTable = new ArrayList<>();
            if (table.getUsers() == null) {
                continue;
            }
            for (ZpActivityResourceUser user : table.getUsers()) {
                ActivityBanquetExportData data = new ActivityBanquetExportData();
                BeanUtils.copyProperties(user, data);
                data.setRegistrationTrue(user.getCheckStatus() ? user.getRegistrationTrue() : 0);
                data.setTableNo(table.getSortOrder());
                data.setTableName(table.getTableName());
                data.setGroupNo(user.getGroupNo());
                exportTable.add(data);
            }
            exportTables.add(exportTable);
        }

        ExcelWriter excelWriter = null;
        ByteArrayOutputStream bos = null;
        String url = null;
        try {
            bos = new ByteArrayOutputStream();
            excelWriter = EasyExcel
                    .write(bos, ActivityBanquetExportData.class)
                    .build();
            WriteSheet writeSheet = EasyExcel
                    .writerSheet(resource.getResourceName())
                    .needHead(false)
                    .build();

            int no = 0;
            for (List<ActivityBanquetExportData> exportTable : exportTables) {
                Integer tableNo = exportTable.get(0).getTableNo();
                String tableName = exportTable.get(0).getTableName();
                tableName = StringUtils.isNotBlank(tableName) ? tableName : resource.getUnallocatedSeat();
                Integer seatNum = seatMap.get(tableNo);
                Integer seated = exportTable.stream().map(e -> e.getRegistrationTrue() == 0 ? 1 : e.getRegistrationTrue()).reduce(0, Integer::sum);
                String desc = tableName + "  已分配：" + seated + '/' + seatNum;
                WriteTable table = EasyExcel.writerTable(no).needHead(true).head(head(desc))
                        .registerWriteHandler(new SimpleColumnWidthStyleStrategy(28))
                        .relativeHeadRowIndex(no == 0 ? 0 : 3)
                        .build();
                excelWriter.write(exportTable, writeSheet, table);
                no++;
            }
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }

            if (bos != null) {
                url = cosClientUtils.uploadFile(bos.toByteArray(), activity.getShId(), activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
                try {
                    bos.close();
                } catch (IOException e) {
                    logger.error("", e);
                }
            }
        }
        return url;
    }

    private List<List<String>> head(String desc) {
        String header = "组号,座位,姓名,活动标签,手机号,单位名称,单位职务,实到人数";
        return Arrays.stream(header.split(",")).map(e -> Arrays.asList(desc, e)).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroup(ZpActivityResourceGroup group) {
        if (group.getSeatNum() != null) {
            int seat = getUserCountByGroupId(group.getId());
            if (group.getSeatNum() < seat) {
                throw new ValidateException("已分配人数大于此次修改的容客数！");
            }
        }
        resourceGroupMapper.updateByPrimaryKeySelective(group);
        if (group.getDeleted() != null && group.getDeleted()) {
            List<ZpActivityResourceUser> userList = getUsersByGroupId(group.getId(), group.getResourceId());

            // 删除资源组 移除资源组中的用户
            if (userList != null && userList.size() > 0) {
                List<Long> deletedIds = userList.stream().map(ZpActivityResourceUser::getId).collect(Collectors.toList());
                deleteResourceUsers(deletedIds);
            }

            resourceGroupMapper.updateSortByActivityId(group.getActivityId(), group.getSortOrder(), group.getResourceId());
        }
    }

    /**
     * 删除分配资源的用户记录
     *
     * @param ids 要删除的资源用户的id
     */
    private void deleteResourceUsers(List<Long> ids) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.and().andIn("id", ids);
        resourceUserMapper.deleteByExample(example);
    }

    private int getUserCountByGroupId(Integer groupId) {
        ZpActivityResourceUser record = new ZpActivityResourceUser();
        record.setGroupId(groupId);
        record.setDeleted(false);
        return resourceUserMapper.selectCount(record);
    }

    @Override
    public Object groupUsers(Integer groupId, Integer activityId) {
        ZpActivityResourceGroup group = resourceGroupMapper.selectByPrimaryKey(groupId);
        List<ZpActivityResourceUser> userList = getUsersByGroupId(groupId, group.getResourceId());

        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("customerNum", getActNumByActivityId(activityId, group.getResourceId()));
        vo.put("seatNum", getSeatNumByActivityId(activityId, group.getResourceId()));
        vo.put("list", userList);
        return vo;
    }

    /**
     * 根据 资源id 或 分组 id 和关键字查询 用户分组
     *
     * @param shId       商会id
     * @param resourceId 资源id
     * @param tableId    分组id
     * @param keyword    关键字
     */
    @Override
    public List<ZpActivityResourceUser> getResourceGroupUsers(Integer shId, Integer resourceId, Integer tableId, String keyword) {
        // 资源 id 和 分组 id 不能同时为空
        if (resourceId == null && tableId == null) {
            throw new ValidateException("参数有误!");
        }

        List<ZpActivityResourceUser> resourceGroupUsers = resourceUserMapper.getResourceGroupUsers(shId, resourceId, tableId, keyword);
        activityTagService.setTagInfo(resourceGroupUsers);
        //如果自动生成座位号
        if (resourceId == null) {
            ZpActivityResourceGroup group = resourceGroupMapper.selectByPrimaryKey(tableId);
            ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(group.getResourceId());
            if (resource.getAutoGroupNo()) {
                resourceGroupUsers.forEach(e->{
                    if (StringUtils.isBlank(e.getGroupNo())) {
                        e.setGroupNo(e.getSortOrder().toString());
                    }
                });
            }
        }
        return resourceGroupUsers;
    }

    /**
     * 根据商会id 活动id 和资源id 查询 资源组
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param resourceId 资源组
     */
    @Override
    public List<ZpActivityResourceGroup> getResourceGroups(Integer shId, Integer activityId, Integer resourceId) {
        ZPExample example = new ZPExample(ZpActivityResourceGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("activityId", activityId).andEqualTo("resourceId", resourceId);
        example.setOrderByClause("sort_order");
        return resourceGroupMapper.selectByExample(example);
    }

    @Override
    public List<ZpActivityResourceUser> getTableUser(Integer tableId) {
        ZpActivityResourceGroup group = resourceGroupMapper.selectByPrimaryKey(tableId);
        return getUsersByGroupId(tableId, group.getResourceId());
    }

    /**
     * 该资源组内不可见的话 如果这些用户中有该用户 就移除其他人
     *
     * @param resourceUserList 资源用户列表
     * @param userId           用户id
     */
    @Override
    public List<ZpActivityResourceUser> removeGroupInsideVisUser(List<ZpActivityResourceUser> resourceUserList, Long userId) {
        if (resourceUserList == null || resourceUserList.isEmpty() || userId == null) {
            return resourceUserList;
        }

        // 取出第一个用来查询对应资源
        ZpActivityResourceUser firstResourceUser = resourceUserList.get(0);
        Integer theResourceId = firstResourceUser.getResourceId();
        if (theResourceId == null) {
            return resourceUserList;
        }
        ZpActivityResource theResource = getResourceById(theResourceId);
        // 查不到对应资源 或者没有组内可见为空 或者 组内可见 不操作
        if (theResource == null || theResource.getGroupInsideVisible() == null || theResource.getGroupInsideVisible()) {
            return resourceUserList;
        }
        // 查询该组是否有当前查看人
        ZpActivityResourceUser theUser = resourceUserList.stream()
                .filter(e -> Objects.equals(e.getUserId(), userId))
                .findAny().orElse(null);
        if (theUser == null) {
            return resourceUserList;
        }
        // 移除同组其他人
        resourceUserList.removeIf(e -> !Objects.equals(e.getUserId(), userId));
        return resourceUserList;
    }

    @Override
    public List<ZpActivityResourceGroup> getTableByActUserId(Long actUserId) {
        ZpActivityResourceUser record = new ZpActivityResourceUser();
        record.setActUserId(actUserId);
        record.setDeleted(false);
        List<ZpActivityResourceUser> banquetUser = resourceUserMapper.select(record);
        if (banquetUser.isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> tableIds = banquetUser.stream().map(ZpActivityResourceUser::getGroupId).collect(Collectors.toList());
        return getGroupByIds(tableIds);
    }

    @Override
    public void deleteByActUserId(Integer shId, Long id) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andEqualTo("actUserId", id).andEqualTo("shId", shId);
        resourceUserMapper.deleteByExample(example);
    }

    @Override
    public List<ZpActivityResource> getResourceList(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityResource.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId);
        return activityResourceMapper.selectByExample(example);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void initActivityResource(Integer shId, Integer activityId) {
        List<ZpActivityResource> resourceList = getResourceList(0, 0);
        resourceList.forEach(e -> {
            e.setActivityId(activityId);
            e.setShId(shId);
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
        });
        activityResourceMapper.batchInsertSelective(resourceList);
    }

    @Override
    public void updateResource(ZpActivityResource resource) {
        resource.setUpdateTime(new Date());
        activityResourceMapper.updateByPrimaryKeySelective(resource);
    }

    @Override
    public void createResource(ZpActivityResource resource) {
        resource.setCreateTime(new Date());
        resource.setUpdateTime(new Date());
        activityResourceMapper.insertSelective(resource);
    }

    @Override
    public void updateUnallocatedSeat(Integer resourceId, String unallocatedSeat) {
        ZpActivityResource resource = new ZpActivityResource();
        resource.setId(resourceId);
        resource.setUnallocatedSeat(unallocatedSeat);
        activityResourceMapper.updateByPrimaryKeySelective(resource);
    }

    @Override
    public ZpActivityResource getResourceById(Integer resourceId) {
        return activityResourceMapper.selectByPrimaryKey(resourceId);
    }

    @Override
    public ZpActivityResource getResourceById(Integer resourceId, Integer shId) {
        if (resourceId == null || shId == null) {
            return null;
        }
        // 按资源主键 + 租户查，避免仅凭 resourceId 读到其他协会的宴会资源
        return activityResourceMapper.selectByPrimaryKeyWithTenant(resourceId, shId);
    }

    @Override
    public ZpActivityResourceGroup getResourceGroupById(Integer groupId, Integer shId) {
        if (groupId == null || shId == null) {
            return null;
        }
        return resourceGroupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
    }

    @Override
    public ZpActivityResourceUser getResourceUserById(Long id, Integer shId) {
        if (id == null || shId == null) {
            return null;
        }
        return resourceUserMapper.selectByPrimaryKeyWithTenant(id, shId);
    }

    @Override
    public void sendNotice(Integer shId, Integer resourceId) {
        ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new ValidateException("未找到活动资源信息！");
        }
        if (!resource.getOnShow()) {
            throw new ValidateException("活动资源未展示在小程序，无法发送通知！");
        }
        List<ZpActivityResourceUser> userList = resourceUserMapper.getUsersByResourceId(shId, resourceId);
        if (userList.isEmpty()) {
            throw new ValidateException("暂无人员可通知！");
        }
        XhyActivity activity = activityMapper.selectByPrimaryKey(resource.getActivityId());
        SystemMessageTypeEnum messageType = SystemMessageTypeEnum.ACTIVITY_RESOURCE_ALLOCATE;
        VarReplaceBo varReplaceBo = VarReplaceBo.builder()
                .activityName(activity.getTitle())
                .content(SmsTemplateEnum.ACTIVITY_RESOURCE_ALLOCATE.getTemplateContent())
                .build();
        // 逐人 push 每人投一个异步任务（活动报名人可能上千，默认池队列只有 500）；改为组装消息后按批交给 batchPush
        for (List<ZpActivityResourceUser> batch : CollUtil.split(userList, Constants.NOTICE_BATCH_SIZE)) {
            List<XhyUserMessage> messageList = batch.stream().map(banquetUser -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(shId);
                message.setUserId(banquetUser.getUserId());
                message.setType(messageType.getType());
                message.setTitle(messageType.getTitle());
                message.setLinkId(resource.getActivityId().longValue());
                // 短信正文含 #{activityName}，批量路径不替每条消息拼变量，这里先渲染好再传
                message.setSmsContent(varReplaceBo.formatContent());
                return message;
            }).collect(Collectors.toList());
            subscribeTemplateService.batchPush(shId, messageType.getType(), messageList,
                    ReceiptSendTypeEnum.ALL.getId(), null);
        }
    }

    @Override
    public void deleteByActUserIds(Integer xhId, List<Long> actUserIds) {
        if (actUserIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.or().andIn("actUserId", actUserIds).andEqualTo("shId", xhId);
        resourceUserMapper.deleteByExample(example);
    }

    @Override
    public Map<String, Object> importResourceUser(Integer shId, Integer activityId, Integer resourceId, MultipartFile file) {
        // 结果集合
        Map<String, Object> map = new HashMap<>(2);

        // 查询该活动的报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            throw new ValidateException("活动信息异常！");
        }
        // 查询该活动的报名用户
        SignUpSearchBo searchBo = new SignUpSearchBo();
        searchBo.setShId(shId);
        searchBo.setSuId(signUpInfo.getId());
        searchBo.setRegistrationStatus(1);
        List<XhySignUpUser> signUpUserList = signUpUserService.getActivityUserList(searchBo);
        if (signUpUserList == null || signUpUserList.isEmpty()) {
            throw new ValidateException("该活动报名人数为空！");
        }

        // 查询该活动资源的分组
        List<ZpActivityResourceGroup> groupList = getResourceGroups(activityId, resourceId);
        if (groupList.isEmpty()) {
            throw new ValidateException("资源组为空！请先创建分组！");
        }

        // 获取参加该环节的用户
        ZpActivityResource resource = getResourceById(resourceId);
        List<ActivityBanquetCustomer> customers = activityUserMapper.getUserListForBanquet(signUpInfo.getId(), resourceId, shId,
                null, false, resource.getAgendaId(), 1, 1, null);
        if (customers == null || customers.isEmpty()) {
            throw new ValidateException("该资源待暂无待分配的人员！");
        }
        // 收集参与该环节的报名用户id
        List<Long> participatedSignUpUserIds = customers.stream().map(ActivityBanquetCustomer::getId).collect(Collectors.toList());

        // 读出的合法资源分配列表
        List<ActivityResourceUserBo> list = new ArrayList<>();
        // 分配失败列表
        List<String> failList = new ArrayList<>();
        // 最大的序号 超过该序号的进入失败列表
        Integer maxTableNo = getTableMaxSort(activityId, resourceId);

        // 从excel中读取数据
        try {
            readResourceExcelData(file, list, failList, maxTableNo);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
        // 没有合法数据直接返回
        if (list.isEmpty()) {
            map.put("failList", failList);
            return map;
        }

        // 要添加的资源分配
        List<ZpActivityResourceUser> addList = new ArrayList<>();
        // 成功导入的记录
        List<String> successList = new ArrayList<>();

        // 用户id映射报名用户的id
        Map<Long, Long> userIdMapSignUpUserId = signUpUserList.stream()
                .collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getId, (a, b) -> a));
        setImportResult(shId, activityId, resourceId, list, addList, successList, failList, userIdMapSignUpUserId,
                groupList, participatedSignUpUserIds);

        // 添加用户资源分配入组
        if (!addList.isEmpty()) {
            resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        }

        // 失败信息根据行数升序排列
        failList = failList.stream()
                .sorted(Comparator.comparingInt(a -> Integer.parseInt(a.substring(1, 2))))
                .collect(Collectors.toList());
        map.put("successList", successList);
        map.put("failList", failList);
        return map;
    }

    @Override
    public void updateGroupNo(Long resourceUserId, String groupNo) {
        ZpActivityResourceUser resourceUser = new ZpActivityResourceUser();
        resourceUser.setId(resourceUserId);
        resourceUser.setGroupNo(groupNo);
        resourceUser.setUpdateTime(new Date());
        resourceUserMapper.updateByPrimaryKeySelective(resourceUser);
    }

    /**
     * 获取某个个活动中特定用户参加的资源组
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param actUserId  报名用户id
     */
    private List<ZpActivityResourceUser> getResourceUsers(Integer shId, Integer activityId, Long actUserId) {
        ZPExample example = new ZPExample(ZpActivityResourceUser.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("activityId", activityId)
                .andEqualTo("actUserId", actUserId)
                .andEqualTo("deleted", 0);
        return resourceUserMapper.selectByExample(example);
    }

    @Override
    public List<ActivityResourceMsgVo> getMsgVarInfo(Integer shId, Integer resourceId) {
        return resourceUserMapper.getMsgVarInfo(shId, resourceId);
    }

    @Override
    public void autoSeat(Integer activityId, Integer resourceId) {
        ZpActivityResource resource = getResourceById(resourceId);
        AssertUtils.error(resource == null, "未找到资源信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(resource.getShId(), activityId.longValue());
        AssertUtils.error(signUpInfo == null, "未找到报名配置信息！");

        String lockKey = "AUTO_SEAT:" + resourceId;
        if (!redisUtil.tryLock(lockKey, 15 * 1000)) {
            throw new ValidateException("系统处理中，请稍后刷新查看！");
        }
        List<ActivityBanquetCustomer> customers = activityUserMapper.getUserListForBanquet(signUpInfo.getId(), resourceId, signUpInfo.getShId(),
                null, false, resource.getAgendaId(), 0, 1, null);
        AssertUtils.error(customers.isEmpty(), "暂无未分配的宾客数据！");

        CopyOnWriteArrayList<Long> signUserIds = customers.stream().map(ActivityBanquetCustomer::getId)
                .collect(Collectors.toCollection(CopyOnWriteArrayList::new));

        List<ZpActivityResourceGroup> groups = getResourceGroups(resource.getShId(), activityId, resourceId);
        AssertUtils.error(groups.isEmpty(), "请先添加资源组！");

        List<Integer> groupIds = groups.stream().map(ZpActivityResourceGroup::getId).collect(Collectors.toList());
        List<ZpActivityResourceUser> userList = resourceUserMapper.getBanquetUsersByGroupIds(groupIds);

        Map<Integer, List<ZpActivityResourceUser>> groupMap = userList.stream().collect(Collectors.groupingBy(ZpActivityResourceUser::getGroupId));
        List<ZpActivityResourceUser> addList = groups.stream().flatMap(e -> {
            List<ZpActivityResourceUser> users = groupMap.getOrDefault(e.getId(), new ArrayList<>());
            return getRandomCustomers(users, signUserIds, e).stream();
        }).collect(Collectors.toList());
        if (!addList.isEmpty()) {
            resourceUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        }
        redisUtil.del(lockKey);
    }

    @Override
    public List<ActivityResourceVo> getSignUserAllocateResource(Integer shId, Integer activityId, Long signUserId) {
        List<ZpActivityResourceGroup> groups = getTableByActUserId(signUserId);
        List<ZpActivityResource> resourceList = getResourceList(shId, activityId);
        Map<Integer, ZpActivityResourceGroup> groupMap = groups.stream()
                .collect(Collectors.toMap(ZpActivityResourceGroup::getResourceId, e -> e));

        // 获取该用户参加的该活动的资源 制作资源id 映射 groupNo
        List<ZpActivityResourceUser> resourceUsers = getResourceUsers(shId, activityId, signUserId);
        Map<Integer, String> resourceIdMapGroupNo = resourceUsers.stream()
                .collect(Collectors.toMap(ZpActivityResourceUser::getResourceId, ZpActivityResourceUser::getGroupNo, (a, b) -> a));

        return resourceList.stream().filter(e -> e.getOnShow() || e.getGroupVisible()).map(e -> {
            ZpActivityResourceGroup group = groupMap.getOrDefault(e.getId(), new ZpActivityResourceGroup());
            ActivityResourceVo activityResourceVo = new ActivityResourceVo();
            BeanUtils.copyProperties(e, activityResourceVo);
            activityResourceVo.setTableNo(group.getSortOrder());
            activityResourceVo.setTableId(group.getId());
            activityResourceVo.setTableName(group.getTableName());
            activityResourceVo.setGroupNo(resourceIdMapGroupNo.get(e.getId()));
            return activityResourceVo;
        }).collect(Collectors.toList());
    }

    private List<ZpActivityResourceUser> getRandomCustomers(List<ZpActivityResourceUser> users, List<Long> signUserIds,
                                                            ZpActivityResourceGroup group) {
        Set<Long> randomEleSet = RandomUtil.randomEleSet(signUserIds, Math.min(group.getSeatNum() - users.size(), signUserIds.size()));
        signUserIds.removeIf(randomEleSet::contains);
        Date now = new Date();
        AtomicInteger maxSort = new AtomicInteger(users.size());
        return randomEleSet.stream().map(e -> {
            ZpActivityResourceUser item = new ZpActivityResourceUser();
            item.setCreateTime(now);
            item.setUpdateTime(now);
            item.setActivityId(group.getActivityId());
            item.setActUserId(e);
            item.setResourceId(group.getResourceId());
            item.setGroupId(group.getId());
            item.setShId(group.getShId());
            item.setSortOrder(maxSort.incrementAndGet());
            item.setId(SequenceUtils.getLongSequence());
            return item;
        }).collect(Collectors.toList());
    }

    /**
     * 从excel读出来的list中获取导入结果
     *
     * @param shId                      商会id
     * @param activityId                活动id
     * @param resourceId                资源id
     * @param list                      从excel中读出的记录
     * @param addList                   要添加的资源分配记录
     * @param successList               成功分配的记录
     * @param failList                  分配失败的记录
     * @param userIdMapSignUpUserId     用户的id 映射报名用户的id
     * @param groupList                 该资源的资源组列表
     * @param participatedSignUpUserIds 参与该环节的报名用户的id
     */
    private void setImportResult(Integer shId, Integer activityId, Integer resourceId, List<ActivityResourceUserBo> list,
                                 List<ZpActivityResourceUser> addList, List<String> successList, List<String> failList,
                                 Map<Long, Long> userIdMapSignUpUserId, List<ZpActivityResourceGroup> groupList,
                                 List<Long> participatedSignUpUserIds) {
        // 制作序号映射 group 用于根据序号获取组id
        Map<String, ZpActivityResourceGroup> sortMapGroup = groupList.stream().collect(Collectors
                .toMap(e -> String.valueOf(e.getSortOrder()), e -> e, (a, b) -> a));
        // 制作 id 映射 sortOrder 用于获取已经分配人的序号
        Map<Integer, Integer> idMapSort = groupList.stream().collect(Collectors
                .toMap(ZpActivityResourceGroup::getId, ZpActivityResourceGroup::getSortOrder, (a, b) -> a));

        // 收集导入资源组的人的手机号
        List<String> mobiles = list.stream().map(ActivityResourceUserBo::getMobile).distinct().collect(Collectors.toList());
        Map<String, XhyUser> mobileMapUser = userService.getByMobiles(shId, mobiles);

        // 获取当前资源已经分配的用户
        List<ZpActivityResourceUser> seatedUsers = resourceUserMapper.getResourceGroupUsers(shId, resourceId,
                null, null);
        // 收集已经分组的报名用户id
        Map<Long, Integer> signUpUserIdMapGroupId = seatedUsers.stream().collect(Collectors
                .toMap(ZpActivityResourceUser::getActUserId, ZpActivityResourceUser::getGroupId, (a, b) -> a));
        // 根据组id 分组
        Map<Integer, List<ZpActivityResourceUser>> groupIdMapUsers = seatedUsers.stream()
                .collect(Collectors.groupingBy(ZpActivityResourceUser::getGroupId));

        Date now = new Date();
        // 当前组id映射当前分配的人数
        Map<Integer, Integer> groupIdMapCount = new HashMap<>();
        for (ActivityResourceUserBo eachOne : list) {
            String mobile = eachOne.getMobile();
            // 用户合法性检测
            XhyUser user = mobileMapUser.getOrDefault(mobile, null);
            if (user == null) {
                failList.add("第" + eachOne.getRowIndex() + "行的手机号不存在系统中！");
                continue;
            }

            // 报名用户合法性检测
            if (!userIdMapSignUpUserId.containsKey(user.getId())) {
                failList.add("第" + eachOne.getRowIndex() + "行的用户未报名该活动！");
                continue;
            }

            // 组号合法性检测
            ZpActivityResourceGroup group = sortMapGroup.getOrDefault(eachOne.getTableNo(), null);
            if (group == null) {
                failList.add("第" + eachOne.getRowIndex() + "行的组号未创建！");
                continue;
            }

            // 组号可分配性检测
            Integer groupId = group.getId();
            // 数据库的该桌数量 加上现在分配的人的数量
            Integer count = groupIdMapCount.getOrDefault(groupId, 0);
            int seated = groupIdMapUsers.getOrDefault(groupId, new ArrayList<>()).size() + count;
            if (seated >= group.getSeatNum()) {
                failList.add("第" + eachOne.getRowIndex() + "行分配失败，组号: " + eachOne.getTableNo() + " 已排满！");
                continue;
            }

            // 用户是否可分配性检测
            Long signUpUserId = userIdMapSignUpUserId.getOrDefault(user.getId(), null);
            if (signUpUserIdMapGroupId.containsKey(signUpUserId)) {
                failList.add("第" + eachOne.getRowIndex() + "行分配失败，该用户已经分配在: "
                        + idMapSort.get(signUpUserIdMapGroupId.get(signUpUserId)) + " 号桌了！");
                continue;
            }
            if (!participatedSignUpUserIds.contains(signUpUserId)) {
                failList.add("第" + eachOne.getRowIndex() + "行分配失败，该用户未参与该环节！");
                continue;
            }

            // 用户入组
            ZpActivityResourceUser resourceUser = new ZpActivityResourceUser();
            resourceUser.setId(SequenceUtils.getLongSequence());
            resourceUser.setShId(shId);
            resourceUser.setActivityId(activityId);
            resourceUser.setResourceId(resourceId);
            resourceUser.setActUserId(signUpUserId);
            resourceUser.setGroupNo(eachOne.getGroupNo());
            resourceUser.setGroupId(groupId);
            resourceUser.setSortOrder(seated + 1);
            resourceUser.setCreateTime(now);
            resourceUser.setUpdateTime(now);

            addList.add(resourceUser);
            // 该桌人数加1
            groupIdMapCount.put(groupId, count + 1);
            successList.add("第" + eachOne.getRowIndex() + "行分配成功！");
        }
    }

    /**
     * 从文件中读取资源分配资源用户
     *
     * @param file       文件
     * @param list       合法列
     * @param failList   不合法的列
     * @param maxTableNo 最大序号
     * @throws IOException 异常
     */
    private void readResourceExcelData(MultipartFile file, List<ActivityResourceUserBo> list, List<String> failList,
                                       Integer maxTableNo) throws IOException {
        Set<String> headers = new HashSet<>();
        // 手机号去重
        Set<String> mobileSet = new HashSet<>();

        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(),
                ActivityResourceUserBo.class, new AnalysisEventListener<ActivityResourceUserBo>() {
                    @Override
                    public void onException(Exception exception, AnalysisContext context) {
                    }

                    @Override
                    public void invoke(ActivityResourceUserBo data, AnalysisContext context) {
                        int rowIndex = context.readRowHolder().getRowIndex() + 1;
                        String mobile = data.getMobile();
                        String tableNo = data.getTableNo();
                        data.setRowIndex(rowIndex);
                        if (StringUtils.isBlank(mobile)) {
                            failList.add("第" + rowIndex + "行缺少手机号！");
                            return;
                        }

                        if (StringUtils.isBlank(tableNo)) {
                            failList.add("第" + rowIndex + "行缺少组号！");
                            return;
                        }

                        if (Integer.parseInt(tableNo) > maxTableNo) {
                            failList.add("第" + rowIndex + "行的组号: " + tableNo + " 未创建！");
                            return;
                        }

                        if (mobileSet.contains(mobile)) {
                            failList.add("第" + rowIndex + "行的手机号重复，跳过！");
                            return;
                        }

                        list.add(data);
                        mobileSet.add(mobile);
                    }

                    @Override
                    public void doAfterAllAnalysed(AnalysisContext context) {
                    }

                    @Override
                    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                        headers.clear();
                        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
                            if (StringUtils.isNotBlank(entry.getValue())) {
                                headers.add(entry.getValue());
                            }
                        }
                        if (!headers.contains("手机号码")) {
                            throw new ValidateException("缺少必要列：手机号码！");
                        }
                        if (!headers.contains("序号") && !headers.contains("组号")) {
                            throw new ValidateException("缺少必要列：组号！");
                        }
                        super.invokeHeadMap(headMap, context);
                    }
                });

        // 读取excel
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }

    private List<ZpActivityResourceUser> getUsersByGroupId(Integer groupId, Integer resourceId) {
        ZpActivityResource resource = activityResourceMapper.selectByPrimaryKey(resourceId);
        List<ZpActivityResourceUser> list = resourceUserMapper.getBanquetUsersByGroupId(groupId);
        //如果自动生成组号，将序号赋值给组号
        if (resource.getAutoGroupNo()) {
            list.forEach(e -> {
                if (StringUtils.isBlank(e.getGroupNo())) {
                    e.setGroupNo(e.getSortOrder().toString());
                }
            });
        }
        activityTagService.setTagInfo(list);
        return list;
    }

    private Integer getUserMaxSort(Integer groupId) {
        return resourceUserMapper.selectMaxSort(groupId);
    }

    private Integer getTableMaxSort(Integer activityId, Integer resourceId) {
        return resourceGroupMapper.getMaxSort(activityId, resourceId);
    }

    private Integer getActNumByActivityId(Integer activityId, Integer resourceId) {
        return resourceUserMapper.getActNumByActivityId(activityId, resourceId);
    }

}
