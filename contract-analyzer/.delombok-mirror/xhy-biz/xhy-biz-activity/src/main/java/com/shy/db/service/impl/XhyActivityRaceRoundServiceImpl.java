package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.ActivityMatchTableBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dao.XhyActivityRoundInfoMapper;
import com.shy.db.dao.XhyActivityRoundTableMapper;
import com.shy.db.dao.XhyActivityRoundTableUserMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.XhyActivityRaceRoundService;
import com.shy.db.service.support.ActivityRaceRoundQuerySupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityMatchUserVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class XhyActivityRaceRoundServiceImpl implements XhyActivityRaceRoundService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyActivityRaceRoundServiceImpl.class);
    private final XhyActivityRoundInfoMapper roundInfoMapper;
    private final XhyActivityRoundTableMapper roundTableMapper;
    private final XhyActivityRoundTableUserMapper roundTableUserMapper;
    // 轮次/排桌/对阵用户读查询下沉到 ActivityRaceRoundQuerySupport（只依赖 mapper）：
    // 供本类与 ActivityRaceRoundReadSpi 共用，避免读 SPI 委托胖服务后与报名域互注成环（#4049）
    private final ActivityRaceRoundQuerySupport activityRaceRoundQuerySupport;
    private final SignUpInfoService signUpInfoService;
    private final SignUpUserService signUpUserService;

    public XhyActivityRaceRoundServiceImpl(XhyActivityRoundInfoMapper roundInfoMapper, XhyActivityRoundTableMapper roundTableMapper, XhyActivityRoundTableUserMapper roundTableUserMapper, ActivityRaceRoundQuerySupport activityRaceRoundQuerySupport, SignUpInfoService signUpInfoService, SignUpUserService signUpUserService) {
        this.roundInfoMapper = roundInfoMapper;
        this.roundTableMapper = roundTableMapper;
        this.roundTableUserMapper = roundTableUserMapper;
        this.activityRaceRoundQuerySupport = activityRaceRoundQuerySupport;
        this.signUpInfoService = signUpInfoService;
        this.signUpUserService = signUpUserService;
    }

    @Override
    public List<XhyActivityRoundInfo> getActivityRoundInfoList(Integer shId, Integer activityId, Long groupId) {
        ZPExample example = new ZPExample(XhyActivityRoundInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("activityId", activityId).andEqualTo("groupId", groupId);
        return roundInfoMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getActivityMatchTableList(Integer shId, Integer activityId, Long groupId, Integer roundNum, Integer page, Integer size) {
        // 查询对应轮次信息
        XhyActivityRoundInfo roundInfo = getRoundInfo(shId, activityId, groupId, roundNum);
        if (roundInfo == null) {
            return new HashMap<>(0);
        }
        // 查询这一轮的table
        PageHelper.startPage(page, size);
        List<XhyActivityRoundTable> tableList = getTableListByRoundId(shId, Collections.singletonList(roundInfo.getId()));
        if (tableList == null || tableList.isEmpty()) {
            return new HashMap<>(0);
        }
        List<Long> tableIds = tableList.stream().map(XhyActivityRoundTable::getId).collect(Collectors.toList());
        // 根据tableIds查询这一轮的参赛选手
        List<XhyActivityRoundTableUser> tableUserList = getActivityRoundTableUserList(shId, tableIds);
        Map<Long, List<XhyActivityRoundTableUser>> tableIdMapTableUsers = tableUserList.stream().collect(Collectors.groupingBy(XhyActivityRoundTableUser::getTableId));
        // 构建返回值
        List<ActivityMatchUserVo> list = new ArrayList<>();
        for (XhyActivityRoundTable eachTable : tableList) {
            ActivityMatchUserVo matchUserVo = new ActivityMatchUserVo();
            matchUserVo.setId(eachTable.getId());
            matchUserVo.setTableNum(eachTable.getTableNum());
            matchUserVo.setResult(eachTable.getResult());
            // 取出这一桌的参赛选手
            List<XhyActivityRoundTableUser> theTableUsers = tableIdMapTableUsers.getOrDefault(eachTable.getId(), new ArrayList<>());
            XhyActivityRoundTableUser redSide = theTableUsers.stream().filter(XhyActivityRoundTableUser::getStartsFirst).findFirst().orElse(null);
            XhyActivityRoundTableUser blackSide = theTableUsers.stream().filter(e -> !e.getStartsFirst()).findFirst().orElse(null);
            // 没有找到参赛选手跳过
            if (redSide == null || blackSide == null) {
                continue;
            }
            matchUserVo.setRedSide(redSide);
            matchUserVo.setBlackSide(blackSide);
            list.add(matchUserVo);
        }
        HashMap<String, Object> map = new HashMap<>(4);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(tableList).getTotal()));
        return map;
    }

    /**
     * 查询某一轮的排桌记录
     *
     * @param shId     商会id
     * @param roundIds 轮次id列表
     * @return 某一轮的排桌记录
     */
    private List<XhyActivityRoundTable> getTableListByRoundId(Integer shId, List<Long> roundIds) {
        if (shId == null || roundIds == null || roundIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyActivityRoundTable.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("roundId", roundIds);
        return roundTableMapper.selectByExample(example);
    }

    /**
     * 查询轮次信息
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param groupId    分组id
     * @param roundNum   轮次
     * @return 轮次信息
     */
    private XhyActivityRoundInfo getRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum) {
        ZPExample example = new ZPExample(XhyActivityRoundInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("activityId", activityId).andEqualTo("groupId", groupId).andEqualTo("roundNum", roundNum);
        return roundInfoMapper.selectByExampleLimitOne(example);
    }

    /**
     * 根据桌子id查询对阵选手
     *
     * @param shId     商会id
     * @param tableIds 桌子id
     * @return 对阵选手列表
     */
    private List<XhyActivityRoundTableUser> getActivityRoundTableUserList(Integer shId, List<Long> tableIds) {
        if (shId == null || tableIds == null || tableIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyActivityRoundTableUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("tableId", tableIds);
        return roundTableUserMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> importMatchTable(Integer shId, Integer activityId, Long groupId, Integer roundNum, MultipartFile file) {
        // 结果集合
        Map<String, Object> map = new HashMap<>(2);
        // 查询该活动的报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(activityId.longValue(), SignUpTypeEnum.ACTIVITY.getType());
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
        // 过滤出该组的报名用户
        signUpUserList = signUpUserList.stream().filter(e -> Objects.equals(e.getGroupId(), groupId)).collect(Collectors.toList());
        if (signUpUserList.isEmpty()) {
            throw new ValidateException("该活动该组报名人数为空！");
        }
        // 制作报名用户的手机号映射用户id
        Map<String, Long> mobileMapUserId = signUpUserList.stream().collect(Collectors.toMap(XhySignUpUser::getMobile, XhySignUpUser::getUserId, (a, b) -> a));
        // 从excel解析的对阵表记录
        List<ActivityMatchTableBo> matchTableListFromExcel = new ArrayList<>();
        // 错误提示信息列表
        List<String> failList = new ArrayList<>();
        // 从excel中读取数据
        try {
            readMatchTableData(file, matchTableListFromExcel, new ArrayList<>(mobileMapUserId.keySet()), failList);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        // 没有有效数据
        if (matchTableListFromExcel.isEmpty()) {
            map.put("successList", new ArrayList<>());
            map.put("failList", failList);
            return map;
        }
        Date now = new Date();
        // 查询或创建轮次信息
        XhyActivityRoundInfo roundInfo = getOrCreateRaceRoundInfo(shId, activityId, groupId, roundNum, now);
        // 导入成功的对阵记录
        List<ActivityMatchTableBo> successList = new ArrayList<>();
        // 根据excel中读出的对阵记录制作插入的结果集
        List<XhyActivityRoundTableUser> insertRoundTableUserList = new ArrayList<>();
        // 根据excel中读出的对阵结果制作更新结果集
        List<XhyActivityRoundTable> insertRoundTableList = new ArrayList<>();
        setRoundTableAndMatchUserList(shId, roundInfo.getId(), matchTableListFromExcel, mobileMapUserId, insertRoundTableUserList, insertRoundTableList, successList, failList, now);
        // 插入对阵桌次
        if (!insertRoundTableList.isEmpty()) {
            roundTableMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableList);
        }
        // 插入对阵用户
        if (!insertRoundTableUserList.isEmpty()) {
            roundTableUserMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRoundTableUserList);
        }
        // 失败信息根据行数升序排列
        failList = failList.stream().sorted(Comparator.comparingInt(a -> Integer.parseInt(a.substring(1, 2)))).collect(Collectors.toList());
        map.put("successList", successList);
        map.put("failList", failList);
        return map;
    }

    /**
     * 给对阵表和对阵用户列表设置记录
     *
     * @param shId                     商会id
     * @param roundId                  轮次id
     * @param matchTableListFromExcel  从excel表中的读取的对阵记录
     * @param mobileMapUserId          报名用户手机号映射用户id
     * @param insertRoundTableUserList 要插入的对阵用户
     * @param insertRoundTableList     要插入的对阵排桌情况
     * @param successList              导入成功的记录
     * @param failList                 失败信息列表
     * @param now                      当前时间
     */
    private void setRoundTableAndMatchUserList(Integer shId, Long roundId, List<ActivityMatchTableBo> matchTableListFromExcel, Map<String, Long> mobileMapUserId, List<XhyActivityRoundTableUser> insertRoundTableUserList, List<XhyActivityRoundTable> insertRoundTableList, List<ActivityMatchTableBo> successList, List<String> failList, Date now) {
        // 查出该轮次所有的排桌情况
        List<XhyActivityRoundTable> existRoundTableList = getTableListByRoundId(shId, Collections.singletonList(roundId));
        // 过滤出excel数据的所有台号
        List<Integer> tableNumsFromExcel = matchTableListFromExcel.stream().map(ActivityMatchTableBo::getTableNum).collect(Collectors.toList());
        // 需要删除排桌记录的桌id
        List<Long> needRemoveTableIds = new ArrayList<>();
        // 制作桌号映射tableId
        Map<Integer, Long> tableNumMapTableId = existRoundTableList.stream().collect(Collectors.toMap(XhyActivityRoundTable::getTableNum, XhyActivityRoundTable::getId));
        // 获取已经分配原来桌次的用户id 这些用户不可再分配
        List<Long> matchedUserIds = getMatchedUserIds(shId, existRoundTableList, tableNumsFromExcel);
        for (ActivityMatchTableBo eachMatchTable : matchTableListFromExcel) {
            // 根据手机号获取userId
            String redSideMobile = eachMatchTable.getRedSideMobile();
            Long redSideUserId = mobileMapUserId.getOrDefault(redSideMobile, null);
            String blackSideMobile = eachMatchTable.getBlackSideMobile();
            Long blackSideUserId = mobileMapUserId.getOrDefault(blackSideMobile, null);
            // 判断先手方或后手方已经分配给其他桌了
            if (matchedUserIds.contains(redSideUserId) || matchedUserIds.contains(blackSideUserId)) {
                failList.add("第" + eachMatchTable.getRowIndex() + "行先手方或后手方已经分配给其他桌了！");
                continue;
            }
            // 新建一个排桌记录
            XhyActivityRoundTable newRoundTable = new XhyActivityRoundTable(SequenceUtils.getLongSequence(), shId, roundId, eachMatchTable.getTableNum(), eachMatchTable.getResult(), now, now, false);
            insertRoundTableList.add(newRoundTable);
            Long newTableId = newRoundTable.getId();
            // 新建对阵用户记录
            XhyActivityRoundTableUser redSide = new XhyActivityRoundTableUser(SequenceUtils.getLongSequence(), shId, newTableId, eachMatchTable.getRedSideUserNo(), redSideUserId, true, eachMatchTable.getRedSideName(), eachMatchTable.getRedSideTeam(), eachMatchTable.getRedSidePoint(), now, now, false);
            insertRoundTableUserList.add(redSide);
            XhyActivityRoundTableUser blackSide = new XhyActivityRoundTableUser(SequenceUtils.getLongSequence(), shId, newTableId, eachMatchTable.getBlackSideUserNo(), blackSideUserId, false, eachMatchTable.getBlackSideName(), eachMatchTable.getBlackSideTeam(), eachMatchTable.getBlackSidePoint(), now, now, false);
            // 插入新的对阵用户
            insertRoundTableUserList.add(blackSide);
            // 根据桌号获取该桌id
            Long tableId = tableNumMapTableId.getOrDefault(eachMatchTable.getTableNum(), null);
            if (tableId != null) {
                // 需要删除以前的用户排桌记录
                needRemoveTableIds.add(tableId);
            }
            // 添加导入成功的记录
            successList.add(eachMatchTable);
        }
        // 移除排桌记录
        removeRoundTableList(shId, needRemoveTableIds, now);
        // 移除这些桌次的排桌对阵用户
        removeRoundTableUsers(shId, needRemoveTableIds, now);
    }

    /**
     * 获取存在系统的对阵桌记录中已经分配的用户id
     *
     * @param shId           商会id
     * @param existTableList 已经存在系统中的对阵桌记录
     * @param tableNums      要重新分配的桌号
     * @return 存在系统的对阵桌记录中已经分配的用户id
     */
    private List<Long> getMatchedUserIds(Integer shId, List<XhyActivityRoundTable> existTableList, List<Integer> tableNums) {
        // 先过滤掉新桌号需要排的桌号
        List<XhyActivityRoundTable> mathchedRoundTableList = existTableList.stream().filter(e -> !tableNums.contains(e.getTableNum())).collect(Collectors.toList());
        if (mathchedRoundTableList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> matchedTableIds = mathchedRoundTableList.stream().map(XhyActivityRoundTable::getId).collect(Collectors.toList());
        // 根据以前的排桌情况 查询出
        List<XhyActivityRoundTableUser> matchedTableUserList = getActivityRoundTableUserList(shId, matchedTableIds);
        // 收集已经分配了的用户 即不能再分配了
        return matchedTableUserList.stream().map(XhyActivityRoundTableUser::getUserId).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public void removeRoundTableList(Integer shId, List<Long> tableIds, Date now) {
        if (tableIds == null || tableIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyActivityRoundTable.class);
        example.and().andIn("id", tableIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        XhyActivityRoundTable deletedRecord = new XhyActivityRoundTable();
        deletedRecord.setUpdateTime(now);
        deletedRecord.setDeleted(true);
        roundTableMapper.updateByExampleSelective(deletedRecord, example);
    }

    @Override
    public void removeRoundTableUsers(Integer shId, List<Long> tableIds, Date now) {
        if (shId == null || tableIds == null || tableIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyActivityRoundTableUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("tableId", tableIds);
        XhyActivityRoundTableUser deletedRecord = new XhyActivityRoundTableUser();
        deletedRecord.setUpdateTime(now);
        deletedRecord.setDeleted(true);
        roundTableUserMapper.updateByExampleSelective(deletedRecord, example);
    }

    @Override
    public List<XhyActivityRoundTableUser> getActivityMatchTableUserList(Integer shId, Integer activityId, Long groupId, List<Long> userIds) {
        // 实现已迁至 ActivityRaceRoundQuerySupport，此处保留对外方法做转发（#4049）
        return activityRaceRoundQuerySupport.getActivityMatchTableUserList(shId, activityId, groupId, userIds);
    }

    /**
     * 查询或者创建一个赛事轮次
     *
     * @param shId       商户id
     * @param activityId 活动id
     * @param groupId    分组id
     * @param roundNum   轮次
     * @param now        当前时间
     * @return 赛事轮次信息
     */
    private XhyActivityRoundInfo getOrCreateRaceRoundInfo(Integer shId, Integer activityId, Long groupId, Integer roundNum, Date now) {
        XhyActivityRoundInfo theRoundInfo = getRoundInfo(shId, activityId, groupId, roundNum);
        if (theRoundInfo != null) {
            return theRoundInfo;
        }
        // 新建一个赛事轮次信息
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
        return newRoundInfo;
    }

    /**
     * 从excel中读取合法的数据
     *
     * @param file       文件 对阵表excel
     * @param list       结果列表
     * @param mobileList 已报名的用户手机号
     * @param failList   失败信息列表
     */
    private void readMatchTableData(MultipartFile file, List<ActivityMatchTableBo> list, List<String> mobileList, List<String> failList) throws IOException {
        Set<String> headers = new HashSet<>();
        // 手机号去重
        Set<String> mobileSet = new HashSet<>();
        // 台号去重
        Set<Integer> tableNumSet = new HashSet<>();
        // 必要列
        List<String> mustColumns = Arrays.asList("台", "先手方手机号", "后手方手机号");
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), ActivityMatchTableBo.class, new AnalysisEventListener<ActivityMatchTableBo>() {
            @Override
            public void onException(Exception exception, AnalysisContext context) {
            }
            @Override
            public void invoke(ActivityMatchTableBo data, AnalysisContext context) {
                int rowIndex = context.readRowHolder().getRowIndex() + 1;
                Integer tableNo = data.getTableNum();
                String redSideMobile = data.getRedSideMobile();
                String blackSideMobile = data.getBlackSideMobile();
                // 给数据设置行号
                data.setRowIndex(rowIndex);
                if (tableNo == null) {
                    failList.add("第" + rowIndex + "行缺少台号！");
                    return;
                }
                if (StringUtils.isBlank(redSideMobile) && StringUtils.isBlank(blackSideMobile)) {
                    failList.add("第" + rowIndex + "行缺少先手方或后手方手机号！");
                    return;
                }
                if (mobileSet.contains(redSideMobile) || mobileSet.contains(blackSideMobile)) {
                    failList.add("第" + rowIndex + "行的先手方或后手方手机号重复，跳过！");
                    return;
                }
                if (StringUtils.isNotBlank(redSideMobile) && !mobileList.contains(redSideMobile)) {
                    failList.add("第" + rowIndex + "行的先手方用户未报名该活动或不是该组的参赛选手，跳过！");
                    return;
                }
                if (StringUtils.isNotBlank(blackSideMobile) && !mobileList.contains(blackSideMobile)) {
                    failList.add("第" + rowIndex + "行的后手方用户未报名该活动或不是该组的参赛选手，跳过！");
                    return;
                }
                // 台号去重
                if (tableNumSet.contains(tableNo)) {
                    failList.add("第" + rowIndex + "行的台号重复，跳过！");
                    return;
                }
                if (Objects.equals(redSideMobile, blackSideMobile)) {
                    failList.add("第" + rowIndex + "行的先手方手机号和后手方手机号重复，跳过！");
                    return;
                }
                // 可能有轮空的不填手机号
                if (StringUtils.isNotBlank(redSideMobile)) {
                    mobileSet.add(redSideMobile);
                }
                if (StringUtils.isNotBlank(blackSideMobile)) {
                    mobileSet.add(blackSideMobile);
                }
                tableNumSet.add(tableNo);
                list.add(data);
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
                // 检查必要列
                for (String eachMustColum : mustColumns) {
                    if (!headers.contains(eachMustColum)) {
                        throw new ValidateException("缺少必要列：{}！", eachMustColum);
                    }
                }
                super.invokeHeadMap(headMap, context);
            }
        });
        // 读取excel
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }
}
