package com.declare.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.*;
import com.declare.entity.bo.*;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.*;
import com.declare.entity.po.*;
import com.declare.entity.vo.ExpertSignVotePageVo;
import com.declare.entity.vo.FinalCommentVoteRowVo;
import com.declare.entity.vo.ProcessNodeBoWithSubmission;
import com.declare.entity.vo.ProjectExpertGroupData;
import com.declare.mapper.XhyProjectDeclarationMapper;
import com.declare.service.*;
import com.declare.service.support.ProjectDeclareRecordQuerySupport;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormScoreBo;
import com.shy.common.bo.ListColumnBo;
import com.shy.common.bo.UserBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.FormClient;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.client.MessagePushClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.ProjectElectionClient;
import com.shy.common.client.UserClient;
import com.shy.common.client.VoteClient;
import com.shy.common.client.VoteRosterClient;
import com.shy.common.dto.*;
import com.shy.common.entity.FormExportResult;
import com.declare.entity.dto.ExpertSignVoteLaunchDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.enums.DeclarationSubjectEnum;
import com.shy.common.enums.ExpertReviewRoundStatus;
import com.shy.common.enums.ExpertReviewSubmitStatus;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.SystemMessageTypeEnum.PROJECT_DEC_DISPATCH_EXPERT_GROUP;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月22日 12:00:00
 */
@Service
public class ExpertGroupServiceImpl implements ExpertGroupService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertGroupServiceImpl.class);
    @Autowired
    private XhyProjectExpertGroupDao expertGroupDao;
    @Autowired
    private XhyProjectExpertGroupUserDao expertGroupUserDao;
    @Autowired
    private XhyProjectExpertGroupRecordDao groupRecordDao;
    @Autowired
    private XhyProjectDeclareRecordDao declareRecordDao;
    @Autowired
    private XhyProjectDeclarationDao declarationDao;
    @Autowired
    private UserClient userClient;
    @Autowired
    private ProcessClient processClient;
    // 申报记录查询改走支撑类（只依赖 DAO）：原直接注入 ProjectDeclarationService 会与
    // ProjectDeclarationServiceImpl 互注成环（xhy Bean 循环依赖治理 #4049 环7）
    @Autowired
    private ProjectDeclareRecordQuerySupport projectDeclareRecordQuerySupport;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private ApiClient apiClient;
    @Autowired
    private FormClient formClient;
    @Resource
    private MessagePushClient messagePushClient;
    @Autowired
    private ExpertReviewRoundService expertReviewRoundService;
    @Autowired
    private ExpertReviewSubmissionService expertReviewSubmissionService;
    @Resource
    private ProjectExpertScoreCategoryService scoreCategoryService;
    @Resource
    private ProjectResultTypeService projectResultTypeService;
    @Resource
    private VoteClient voteClient;
    @Resource
    private VoteRosterClient voteRosterClient;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;
    @Resource
    private ProjectElectionClient projectElectionClient;
    @Resource
    private XhyProjectDeclarationMapper projectDeclarationMapper;
    @Resource
    private XhyDeclareVoteRecordRefDao declareVoteRecordRefDao;
    @Resource
    private XhyProjectDeclareRecordUserDao projectDeclareRecordUserDao;
    @Resource
    private XhyProjectDeclareRecordCompanyDao projectDeclareRecordCompanyDao;
    @Resource
    private XhyExpertReviewRoundDao reviewRoundDao;

    @Override
    public List<XhyProjectExpertGroupBo> getExpertGroups(Integer shId, Long declareId, Long groupId, List<Long> recordIds) {
        List<XhyProjectExpertGroupBo> groupBoList = expertGroupDao.getByDeclareId(shId, declareId, groupId);
        if (groupBoList.isEmpty()) {
            return groupBoList;
        }
        List<Long> groupIds = groupBoList.stream().map(XhyProjectExpertGroupBo::getId).collect(Collectors.toList());
        List<XhyProjectExpertGroupUserBo> groupUsers = expertGroupUserDao.getByGroupIds(shId, groupIds);
        if (groupUsers.isEmpty()) {
            return groupBoList;
        }
        List<Long> userIds = groupUsers.stream().map(XhyProjectExpertGroupUserBo::getUserId).collect(Collectors.toList());
        Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
        //校验项目申报的评审专家 是否和申报记录属于同家单位
        checkIsSameExpertCompany(new ArrayList<>(userBoMap.values()), declareId, recordIds);
        //处理人员信息
        groupUsers.forEach(e -> {
            UserBo userBo = userBoMap.getOrDefault(e.getUserId(), new UserBo());
            e.setUsername(userBo.getUsername());
            e.setMobile(userBo.getMobile());
            e.setIsInDeclareCompany(userBo.getIsInDeclareCompany());
            e.setIsInDeclareUser(userBo.getIsInDeclareUser());
        });
        Map<Long, List<XhyProjectExpertGroupUserBo>> userMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProjectExpertGroupUserBo::getGroupId));
        groupBoList.forEach(e -> e.setUsers(userMap.get(e.getId())));
        return groupBoList;
    }

    /**
     * 校验项目申报的评审专家 是否和申报记录属于同家单位 规则如下
     * 1、项目类：检测专家单位、所有申报单位（包括申报人员单位）是否有相同
     * 2、集体类：检测专家单位、申报单位是否相同
     * 3、个人类：检测专家单位、申报人员单位是否相同
     * @return
     */
    private void checkIsSameExpertCompany(List<UserBo> expertUsers, Long declareId, List<Long> recordIds) {
        if (CollUtil.isEmpty(expertUsers) || declareId == null || CollUtil.isEmpty(recordIds)) {
            return;
        }
        //获取项目申报信息
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(declareId);
        if (declarationBo == null) {
            return;
        }
        //获取申报记录信息 以及所有关联的申报单位的名称、申报人员的手机号
        // 走支撑类查询（与 ProjectDeclarationService.batchGetRecordWithRelation 同一实现，逻辑等价）
        List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordQuerySupport.batchGetRecordWithRelation(declarationBo.getShId(), recordIds);
        List<String> refCompanyNames = recordBos.stream().map(XhyProjectDeclareRecordBo::getRefRecordCompanies).flatMap(Collection::stream).map(XhyProjectDeclareRecordCompanyBo::getCompanyName).filter(StrUtil::isNotBlank).collect(Collectors.toList());
        List<String> refUserMobiles = recordBos.stream().map(XhyProjectDeclareRecordBo::getRefRecordUsers).flatMap(Collection::stream).map(XhyProjectDeclareRecordUserBo::getMobile).filter(StrUtil::isNotBlank).collect(Collectors.toList());
        // 单位类和个人类的项目申报 关联信息不在关联表中 取申报记录的申报主体
        if (DeclarationSubjectEnum.COMPANY.getType().equals(declarationBo.getDeclarationSubject())) {
            refCompanyNames.addAll(recordBos.stream().map(XhyProjectDeclareRecordBo::getDeclarer).filter(StrUtil::isNotBlank).collect(Collectors.toList()));
        }
        if (DeclarationSubjectEnum.PERSON.getType().equals(declarationBo.getDeclarationSubject())) {
            refCompanyNames.addAll(recordBos.stream().map(XhyProjectDeclareRecordBo::getDeclarerMobile).filter(StrUtil::isNotBlank).collect(Collectors.toList()));
        }
        //获取申报人员的单位
        if (CollUtil.isNotEmpty(refUserMobiles)) {
            List<UserBo> userBoList = userClient.findByMobiles(declarationBo.getShId(), refUserMobiles);
            refCompanyNames.addAll(userBoList.stream().map(UserBo::getCompanyName).filter(StrUtil::isNotBlank).collect(Collectors.toList()));
        }
        //判断是否单位相同
        for (UserBo expertUser : expertUsers) {
            expertUser.setIsInDeclareUser(refUserMobiles.contains(expertUser.getMobile()));
            expertUser.setIsInDeclareCompany(refCompanyNames.contains(expertUser.getCompanyName()));
        }
    }

    @Override
    public void addGroup(Integer shId, Long declarationId, String groupName) {
        XhyProjectExpertGroupBo expertGroupBo = new XhyProjectExpertGroupBo();
        expertGroupBo.setId(SequenceUtils.getLongSequence());
        expertGroupBo.setShId(shId);
        expertGroupBo.setGroupName(groupName);
        expertGroupBo.setDeclareId(declarationId);
        expertGroupDao.save(expertGroupBo);
    }

    @Override
    public void addExpert(XhyProjectExpertGroupUserBo groupUserBo) {
        // 组内专家必须落在当前协会的评审小组下，防止用其他协会的 groupId 建关联
        XhyProjectExpertGroup group = expertGroupDao.getById(groupUserBo.getGroupId());
        AssertUtils.error(group == null || !Objects.equals(group.getShId(), groupUserBo.getShId()) || !Objects.equals(group.getDeclareId(), groupUserBo.getDeclareId()), "评审小组不存在或无操作权限");
        List<XhyProjectExpertGroupUserBo> exists = expertGroupUserDao.getList(groupUserBo.getShId(), groupUserBo.getGroupId(), groupUserBo.getDeclareId(), groupUserBo.getUserId());
        if (CollUtil.isNotEmpty(exists)) {
            throw new ValidateException("该专家已在当前工作组");
        }
        groupUserBo.setId(SequenceUtils.getLongSequence());
        expertGroupUserDao.save(groupUserBo);
    }

    @Override
    public void markLeader(Integer shId, Long id, Boolean isLeader) {
        XhyProjectExpertGroupUser groupUser = expertGroupUserDao.getById(id);
        if (groupUser == null) {
            throw new ValidateException("未找到组内专家！");
        }
        // 只允许操作当前登录协会的组内专家，防止按 id 跨协会设置组长
        if (!Objects.equals(groupUser.getShId(), shId)) {
            throw new ValidateException("无权操作其他协会的评审小组");
        }
        if (isLeader) {
            XhyProjectExpertGroupUserBo leader = expertGroupUserDao.getLeaderByGroupId(groupUser.getShId(), groupUser.getGroupId());
            if (leader != null && !leader.getId().equals(id)) {
                throw new ValidateException("组内只能设置一名组长！");
            }
        }
        groupUser.setIsLeader(isLeader);
        expertGroupUserDao.updateById(groupUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeExpert(Integer shId, Long id) {
        XhyProjectExpertGroupUserBo groupUserBo = expertGroupUserDao.findById(id);
        AssertUtils.error(groupUserBo == null, "未找到组内专家！");
        // 以库中记录的 shId 校验归属，不能只看请求参数
        AssertUtils.error(!Objects.equals(groupUserBo.getShId(), shId), "无权操作其他协会的评审小组");
        processClient.removeGroupUserByExpertGroup(groupUserBo.getShId(), groupUserBo.getGroupId(), groupUserBo.getUserId());
        expertGroupUserDao.removeById(id);
    }

    @Override
    public void updateGroupName(Integer shId, Long groupId, String groupName) {
        XhyProjectExpertGroup group = expertGroupDao.getById(groupId);
        AssertUtils.error(group == null, "未找到工作组！");
        // 组名修改必须先确认工作组属于当前登录协会
        AssertUtils.error(!Objects.equals(group.getShId(), shId), "无权操作其他协会的评审小组");
        XhyProjectExpertGroupBo groupBo = new XhyProjectExpertGroupBo();
        groupBo.setId(groupId);
        groupBo.setGroupName(groupName);
        expertGroupDao.updateById(groupBo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Integer shId, Long groupId) {
        XhyProjectExpertGroup group = expertGroupDao.getById(groupId);
        AssertUtils.error(group == null, "未找到工作组！");
        // 删除前先确认工作组属于当前登录协会
        AssertUtils.error(!Objects.equals(group.getShId(), shId), "无权操作其他协会的评审小组");
        XhyProjectExpertGroupRecordBo exist = groupRecordDao.getExistByGroupId(groupId);
        AssertUtils.error(exist != null, "无法删除，工作组已分配申报记录");
        expertGroupDao.removeById(groupId);
        expertGroupUserDao.deleteByGroupId(groupId);
    }

    @Override
    public void deleteGroupRecord(Long recordId) {
        LambdaQueryWrapper<XhyProjectExpertGroupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectExpertGroupRecord::getRecordId, recordId);
        groupRecordDao.remove(wrapper);
    }

    @Override
    public Boolean getIsLeader(Integer shId, Long userId) {
        return expertGroupUserDao.getIsLeader(shId, userId);
    }

    @Override
    public void assignRoundGroup(AssignExpertDto dto) {
        //校验分配的专家是否合法
        List<XhyProjectDeclareRecordBo> recordBoList = declareRecordDao.getByProcessIds(dto.getShId(), dto.getProcessIds());
        if (recordBoList.isEmpty()) {
            throw new BizException("请选择要分配的申报记录");
        }
        List<Long> recordIds = recordBoList.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        List<XhyProjectExpertGroupRecordBo> groupRecordBoList = groupRecordDao.getByRecordIds(dto.getShId(), recordIds);
        Map<Long, Long> recordGroupMap = groupRecordBoList.stream().collect(Collectors.toMap(XhyProjectExpertGroupRecord::getRecordId, XhyProjectExpertGroupRecord::getGroupId));
        recordBoList.forEach(e -> {
            if (!recordGroupMap.containsKey(e.getId())) {
                throw new BizException("{}未分配工作组，无法分配专家！", e.getDeclarer());
            }
            if (!Objects.equals(recordGroupMap.get(e.getId()), dto.getExpertGroupId())) {
                throw new BizException("项目：{}，所属工作组与当前工作组不一致，无法分配专家！", e.getDeclarer());
            }
        });
        //分配专家
        expertReviewRoundService.assignRoundGroup(dto, recordBoList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void assignExpertGroup(AssignExpertGroupDto dto, Boolean isSendMsg) {
        Integer shId = dto.getShId();
        Long groupId = dto.getGroupId();
        // 工作组必须属于当前协会
        XhyProjectExpertGroup group = expertGroupDao.getById(groupId);
        AssertUtils.error(group == null || !Objects.equals(group.getShId(), shId), "评审小组不存在或无操作权限");
        // 分配的申报记录必须全部属于当前协会，不能只信请求体里的 recordIds
        if (CollUtil.isNotEmpty(dto.getRecordIds())) {
            List<XhyProjectDeclareRecordBo> recordBos = declareRecordDao.findByRecordIds(shId, dto.getRecordIds());
            AssertUtils.error(recordBos.size() != new HashSet<>(dto.getRecordIds()).size(), "部分申报记录不存在或不属于当前协会");
        }
        XhyProjectExpertGroupUserBo leader = expertGroupUserDao.getLeader(shId, groupId);
        //获取申报记录已分配的工作组
        List<XhyProjectExpertGroupRecordBo> exists = groupRecordDao.getByRecordIds(shId, dto.getRecordIds());
        //筛选出所有需要更新工作组的申报记录
//        List<Long> modifyRecordIds = exists.stream()
//                .filter(e -> !e.getGroupId().equals(groupId))
//                .map(XhyProjectExpertGroupRecordBo::getRecordId).collect(Collectors.toList());
//        if (CollUtil.isNotEmpty(modifyRecordIds)) {
//            List<XhyProjectDeclareRecordBo> recordBos = declareRecordDao.findByRecordIds(shId, modifyRecordIds);
//            //获取申报记录的流程审批日志
//            List<Long> processIds = recordBos.stream().map(XhyProjectDeclareRecordBo::getProcessId).collect(Collectors.toList());
//            List<XhyExpertReviewRoundBo> reviewRoundBos = expertReviewRoundService.getRoundWithSubmissionByProcessIds(shId, processIds);
//            //申报记录已分配过工作组 且流程中已存在专家评审记录 则无法重新分配工作组
//            reviewRoundBos.stream().filter(e -> CollUtil.isNotEmpty(e.getSubmissions()))
//                    .findAny().ifPresent(e -> {
//                        throw new BizException("流程中已存在专家评审记录，无法重新分配工作组！");
//                    });
//            //清空原有的专家评审、专家会审的节点分配
//            expertReviewRoundService.deleteRound(reviewRoundBos);
//        }
        List<Long> recordIds = exists.stream().map(XhyProjectExpertGroupRecordBo::getRecordId).collect(Collectors.toList());
        List<XhyProjectExpertGroupRecordBo> recordBoList = dto.getRecordIds().stream().filter(e -> !recordIds.contains(e)).map(e -> {
            XhyProjectExpertGroupRecordBo recordBo = new XhyProjectExpertGroupRecordBo();
            recordBo.setId(SequenceUtils.getLongSequence());
            recordBo.setShId(shId);
            recordBo.setGroupId(groupId);
            recordBo.setRecordId(e);
            return recordBo;
        }).collect(Collectors.toList());
        groupRecordDao.batchInsert(recordBoList);
        exists.forEach(e -> e.setGroupId(groupId));
        groupRecordDao.batchUpdate(exists);
        //是否需要发送消息通知给组长
        if (isSendMsg && leader != null) {
            messagePushClient.pushSubscribeTemplate(shId, leader.getUserId(), dto.getGroupId(), PROJECT_DEC_DISPATCH_EXPERT_GROUP.getType(), null);
        }
    }

    @Override
    public void finishExpertComment(Integer shId, List<Long> processIds, Long nodeId, Long optUser) {
        processClient.batchAudit(shId, processIds, nodeId, optUser, 1);
    }

    @Override
    public void finishExpertSign(FinishExpertSignDto dto) {
        processClient.finishExpertSign(dto);
    }

    @Override
    public void batchFinishExpertSign(Integer shId, List<Long> processIds, Long nodeId, Long userId, Integer auditStatus) {
        processClient.batchAudit(shId, processIds, nodeId, userId, auditStatus);
    }

    @Override
    public ProjectExpertGroupData getAssignData(Integer shId, Long userId) {
        ProjectExpertGroupData data = new ProjectExpertGroupData();
        List<Long> groupIds = expertGroupUserDao.getLeaderGroupByUserId(shId, userId);
        if (groupIds.isEmpty()) {
            return data;
        }
        //获取管理组分配的申报记录
        List<Long> recordIds = groupRecordDao.getRecordByGroupIds(shId, groupIds);
        if (recordIds.isEmpty()) {
            return data;
        }
        List<XhyProjectDeclareRecordBo> records = declareRecordDao.findByRecordIds(shId, recordIds);
        if (CollUtil.isEmpty(records)) {
            return data;
        }
        //分配的评审事项
        List<Long> declareIds = records.stream().map(XhyProjectDeclareRecord::getDeclarationId).distinct().collect(Collectors.toList());
        List<XhyProjectDeclarationBo> declarationBoList = declarationDao.findByIds(declareIds);
        declarationBoList.sort(Comparator.comparing(XhyProjectDeclarationBo::getCreateTime).reversed());
        //已分配的专家评审
        recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIds(shId, recordIds);
        List<Long> assignedRecordIds = roundBoList.stream().map(XhyExpertReviewRoundBo::getRecordId).distinct().collect(Collectors.toList());
        Map<Long, List<XhyProjectDeclareRecordBo>> decRecordMap = records.stream().collect(Collectors.groupingBy(XhyProjectDeclareRecord::getDeclarationId));
        declarationBoList.forEach(e -> {
            List<XhyProjectDeclareRecordBo> decRecord = decRecordMap.getOrDefault(e.getId(), Collections.emptyList());
            long count = decRecord.stream().filter(r -> assignedRecordIds.contains(r.getId())).count();
            e.setAssignedCount(((int) count));
            e.setUnassignedCount(decRecord.size() - e.getAssignedCount());
        });
        data.setDeclarations(declarationBoList);
        data.setProjectCount(declarationBoList.size());
        data.setAssignedCount(assignedRecordIds.size());
        data.setUnassignedCount(records.size() - assignedRecordIds.size());
        return data;
    }

    /**
     * 获取专家组的申报记录信息 根据登录用户校验权限
     * @return
     */
    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsWithValid(Integer shId, Long userId, Long declareId, Long nodeId, Long groupId, Integer page, Integer size, String sortField, String sortType, Long projectTypeId, String keyword, Boolean isAssign, String expertName, Long resultTypeId) {
        XhyProjectExpertGroupUserBo groupUserBo = validIsLeader(shId, userId, declareId, groupId);
        return getDeclareRecords(shId, declareId, nodeId, groupUserBo.getGroupId(), page, size, sortField, sortType, projectTypeId, keyword, resultTypeId);
    }

    /**
     * 获取专家组的申报记录信息
     * @return
     */
    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecords(Integer shId, Long declareId, Long nodeId, Long groupId, Integer page, Integer size, String sortField, String sortType, Long projectTypeId, String keyword, Long resultTypeId) {
        return getDeclareRecords(shId, declareId, nodeId, groupId, page, size, sortField, sortType, projectTypeId, keyword, resultTypeId, false);
    }

    private XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecords(Integer shId, Long declareId, Long nodeId, Long groupId, Integer page, Integer size, String sortField, String sortType, Long projectTypeId, String keyword, Long resultTypeId, boolean excludeClosed) {
        boolean sortByScore = StringUtils.isNotBlank(sortField);
        boolean asc = "asc".equalsIgnoreCase(sortType);
        XhyPage<XhyProjectExpertGroupRecordBo> pageInfo = groupRecordDao.getRecordPageWithScore(shId, declareId, groupId, page, size, projectTypeId, keyword, nodeId, sortByScore, asc, resultTypeId, excludeClosed);
        if (CollUtil.isEmpty(pageInfo.getRecords())) {
            return pageInfo;
        }
        setProcessAndRoundInfo(shId, pageInfo.getRecords(), nodeId);
        //设置流程节点打分信息
        buildScoreInfo(shId, declareId, nodeId, pageInfo.getRecords(), projectTypeId);
        fillExpertScoreColumns(shId, declareId, pageInfo.getRecords());
        return pageInfo;
    }

    /**
     * 设置流程节点打分信息
     */
    private void buildScoreInfo(Integer shId, Long declareId, Long nodeId, List<XhyProjectExpertGroupRecordBo> records, Long projectTypeId) {
        //设置打分信息
        List<Long> roundIds = records.stream().map(XhyProjectExpertGroupRecordBo::getRoundInfo).filter(Objects::nonNull).map(XhyExpertReviewRound::getId).collect(Collectors.toList());
        List<XhyProjectDeclarationResultTypeBo> resultTypeBoList = projectResultTypeService.getByDeclarationId(shId, declareId, nodeId);
        Map<Long, String> resultTypeMap = resultTypeBoList.stream().collect(Collectors.toMap(XhyProjectDeclarationResultType::getId, XhyProjectDeclarationResultType::getName));
        List<XhyExpertReviewSubmissionBo> reviewSubmissionBoList = expertReviewSubmissionService.getByRoundIds(shId, roundIds);
        Map<Long, List<XhyExpertReviewSubmissionBo>> submissionMap = reviewSubmissionBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewSubmission::getRoundId));
        records.forEach(e -> {
            if (e.getRoundInfo() != null) {
                e.setSubmissions(submissionMap.get(e.getRoundInfo().getId()));
                e.getRoundInfo().setResultLabel(resultTypeMap.get(e.getRoundInfo().getResultTypeId()));
            }
        });
        //设置打分分类信息
        buildCategoryScore(shId, declareId, records, nodeId, projectTypeId);
    }

    /**
     * 设置打分分类信息
     */
    private void buildCategoryScore(Integer shId, Long declareId, List<XhyProjectExpertGroupRecordBo> recordBoList, Long nodeId, Long projectTypeId) {
        //获取分类打分的节点，评审节点取自身，会审节点取前一个评审节点
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(declareId);
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, declarationBo.getProcessTemplateId(), null);
        ProcessNodeBo lastCommentNode = ProcessNodeUtils.getLastCommentNode(nodes, nodeId);
        //没找到评审节点，无需处理
        if (lastCommentNode == null) {
            return;
        }
        //是否是会审节点
        boolean isSignNode = !Objects.equals(lastCommentNode.getId(), nodeId);
        List<Long> recordIds = recordBoList.stream().map(XhyProjectExpertGroupRecord::getRecordId).distinct().collect(Collectors.toList());
        //当前节点非专家评审节点,需要查找出记录对应的上一轮专家评审
        Map<Long, XhyExpertReviewRoundBo> commentRoundMap = new HashMap<>();
        if (isSignNode) {
            List<XhyExpertReviewRoundBo> commentsRound = expertReviewRoundService.getByNodeIdAndRecordIds(shId, recordIds, lastCommentNode.getId());
            commentRoundMap = commentsRound.stream().collect(Collectors.toMap(XhyExpertReviewRound::getRecordId, e -> e));
        }
        List<XhyProjectExpertCategoryScoreRecordBo> scoreRecordBos = scoreCategoryService.getCategoryScoreRecordByRecordIds(shId, recordIds);
        Map<Long, List<XhyProjectExpertCategoryScoreRecordBo>> scoreMap = scoreRecordBos.stream().collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecord::getRecordId));
        //获取当前申报的打分分类
        List<XhyProjectExpertScoreCategoryBo> scoreCategoryList = scoreCategoryService.list(shId, declareId, projectTypeId, nodeId);
        //设置打分信息
        for (XhyProjectExpertGroupRecordBo recordBo : recordBoList) {
            XhyExpertReviewRoundBo roundBo = recordBo.getRoundInfo();
            //设置评审结果
            if (roundBo != null) {
                recordBo.setExpertScore(roundBo.getSummaryScore());
            }
            List<XhyExpertReviewSubmissionBo> submissions = recordBo.getSubmissions();
            if (isSignNode) {
                XhyExpertReviewRoundBo commentRound = commentRoundMap.getOrDefault(recordBo.getRecordId(), new XhyExpertReviewRoundBo());
                submissions = commentRound.getSubmissions();
                recordBo.setExpertScore(commentRound.getSummaryScore());
            }
            //设置打分分类信息
            List<FormScoreBo> categoryScores = new ArrayList<>();
            Map<Long, List<XhyProjectExpertCategoryScoreRecordBo>> categoryScoreMap = scoreMap.getOrDefault(recordBo.getRecordId(), Collections.emptyList()).stream().collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecordBo::getCategoryId));
            for (XhyProjectExpertScoreCategoryBo categoryBo : scoreCategoryList) {
                //计算各分类的加权平均分
                List<XhyProjectExpertCategoryScoreRecordBo> scoreBoList = categoryScoreMap.get(categoryBo.getId());
                if (scoreBoList == null) {
                    continue;
                }
                //是否去掉最高分最低分
                List<Long> effectiveSubmissionIds = effectiveSubmissionIds(submissions, recordBo.safeTrimMean());
                scoreBoList = scoreBoList.stream().filter(bo -> effectiveSubmissionIds.contains(bo.getLogId())).collect(Collectors.toList());
                long count = scoreBoList.stream().map(XhyProjectExpertCategoryScoreRecordBo::getLogId).filter(Objects::nonNull).distinct().count();
                BigDecimal avg = BigDecimal.ZERO;
                if (count > 0) {
                    BigDecimal sum = scoreBoList.stream().map(XhyProjectExpertCategoryScoreRecord::getFinalScore).reduce(BigDecimal.ZERO, BigDecimal::add);
                    avg = sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
                    // 应用权重
                    BigDecimal weight = categoryBo.getScoreWeight() != null ? categoryBo.getScoreWeight() : BigDecimal.ONE;
                    avg = avg.multiply(weight).setScale(2, RoundingMode.HALF_UP);
                }
                FormScoreBo scoreBo = new FormScoreBo();
                scoreBo.setScore(avg);
                scoreBo.setScoreCategory(categoryBo.getId());
                scoreBo.setScoreCategoryName(categoryBo.getName());
                categoryScores.add(scoreBo);
            }
            recordBo.setCategoryScores(categoryScores);
        }
    }

    private List<Long> effectiveSubmissionIds(List<XhyExpertReviewSubmissionBo> submissions, Boolean isTrimMean) {
        if (CollUtil.isNotEmpty(submissions)) {
            List<XhyExpertReviewSubmissionBo> list = submissions.stream().filter(e -> !e.getIsChecker() && e.getSubmitStatus() != -1).collect(Collectors.toList());
            //开启了去掉最高分最低分
            if (isTrimMean && list.size() > 2) {
                BigDecimal max = list.stream().map(XhyExpertReviewSubmissionBo::getFinalScore).max(BigDecimal::compareTo).orElse(null);
                BigDecimal min = list.stream().map(XhyExpertReviewSubmissionBo::getFinalScore).min(BigDecimal::compareTo).orElse(null);
                list.stream().filter(e -> max.equals(e.getFinalScore())).findFirst().ifPresent(list::remove);
                list.stream().filter(e -> min.equals(e.getFinalScore())).findFirst().ifPresent(list::remove);
            }
            return list.stream().map(XhyExpertReviewSubmissionBo::getId).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public List<ProcessNodeBoWithSubmission> commentResult(Integer shId, Long recordId, Long nodeId) {
        XhyProjectDeclareRecord record = declareRecordDao.getById(recordId);
        XhyProjectDeclaration declaration = declarationDao.getById(record.getDeclarationId());
        //获取打分信息
        List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordId(shId, recordId);
        Map<Long, XhyExpertReviewRoundBo> nodeRoundMap = roundBoList.stream().collect(Collectors.toMap(XhyExpertReviewRound::getNodeId, e -> e));
        //获取流程节点信息
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, declaration.getProcessTemplateId(), null);
        List<ProcessNodeBo> expertNodes = nodes.stream().filter(e -> ProcessNodeTypeEnum.isExpertNode(e.getType())).collect(Collectors.toList());
        //筛选出当前需要查看的节点
        ProcessNodeBo curNode = ProcessNodeUtils.getLastCommentNode(expertNodes, nodeId);
        //获取当前申报的打分分类
        List<XhyProjectExpertScoreCategoryBo> scoreCategoryList = scoreCategoryService.list(shId, record.getDeclarationId(), record.getProjectTypeId(), nodeId);
        List<XhyProjectExpertCategoryScoreRecordBo> scoreRecordBos = scoreCategoryService.getCategoryScoreRecordByRecordIds(shId, Collections.singletonList(recordId));
        Map<Long, List<XhyProjectExpertCategoryScoreRecordBo>> logCategoryScoreMap = scoreRecordBos.stream().collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecord::getLogId));
        //设置打分信息
        List<ProcessNodeBoWithSubmission> nodeWithSubmissions = expertNodes.stream().map(e -> {
            ProcessNodeBoWithSubmission processNodeBoWithSubmission = new ProcessNodeBoWithSubmission();
            BeanUtil.copyProperties(e, processNodeBoWithSubmission);
            return processNodeBoWithSubmission;
        }).collect(Collectors.toList());
        nodeWithSubmissions.forEach(e -> {
            XhyExpertReviewRoundBo reviewRoundBo = nodeRoundMap.get(e.getId());
            if (reviewRoundBo != null) {
                List<XhyExpertReviewSubmissionBo> reviewSubmissionBos = reviewRoundBo.getSubmissions();
                //设置打分分类信息
                if (CollUtil.isNotEmpty(reviewSubmissionBos)) {
                    for (XhyExpertReviewSubmissionBo reviewSubmissionBo : reviewSubmissionBos) {
                        reviewSubmissionBo.setOperateUserName(reviewSubmissionBo.getOperateUserName());
                        reviewSubmissionBo.setFormId(reviewRoundBo.getFormId());
                        List<XhyProjectExpertCategoryScoreRecordBo> scoreRecordBoList = logCategoryScoreMap.getOrDefault(reviewSubmissionBo.getId(), Collections.emptyList());
                        Map<Long, BigDecimal> categoryScoreMap = scoreRecordBoList.stream().collect(Collectors.toMap(XhyProjectExpertCategoryScoreRecord::getCategoryId, XhyProjectExpertCategoryScoreRecord::getFinalScore));
                        List<FormScoreBo> categoryScores = new ArrayList<>();
                        for (XhyProjectExpertScoreCategoryBo categoryBo : scoreCategoryList) {
                            BigDecimal score = categoryScoreMap.getOrDefault(categoryBo.getId(), BigDecimal.ZERO);
                            FormScoreBo scoreBo = new FormScoreBo();
                            scoreBo.setScore(score);
                            scoreBo.setScoreCategory(categoryBo.getId());
                            scoreBo.setScoreCategoryName(categoryBo.getName());
                            categoryScores.add(scoreBo);
                        }
                        reviewSubmissionBo.setCategoryScores(categoryScores);
                    }
                    e.setSubmissions(reviewSubmissionBos);
                }
            }
        });
        nodeWithSubmissions.removeIf(e -> CollUtil.isEmpty(e.getSubmissions()));
        //如果指定了查看的节点，需要二次过滤
        if (curNode != null) {
            nodeWithSubmissions.removeIf(e -> !e.getId().equals(curNode.getId()));
        }
        return nodeWithSubmissions;
    }

    @Override
    public void allocateDefaultGroup(Integer shId, Long processId) {
        XhyProjectDeclareRecordBo declareRecordBo = declareRecordDao.getByProcessId(shId, processId);
        if (declareRecordBo == null) {
            return;
        }
        XhyProjectExpertGroupRecordBo groupRecordBo = groupRecordDao.getByRecordId(shId, declareRecordBo.getId());
        if (groupRecordBo != null) {
            return;
        }
        List<XhyProjectExpertGroupBo> groupBoList = expertGroupDao.getByDeclareId(shId, declareRecordBo.getDeclarationId(), null);
        if (groupBoList.isEmpty()) {
            return;
        }
        groupRecordBo = new XhyProjectExpertGroupRecordBo();
        groupRecordBo.setShId(shId);
        groupRecordBo.setRecordId(declareRecordBo.getId());
        groupRecordBo.setGroupId(groupBoList.get(0).getId());
        groupRecordBo.setId(SequenceUtils.getLongSequence());
        groupRecordDao.save(groupRecordBo);
    }

    @Override
    public XhyProjectExpertGroupBo getExpertGroupByProcessId(Integer shId, Long processId) {
        XhyProjectDeclareRecordBo declareRecordBo = declareRecordDao.getByProcessId(shId, processId);
        if (declareRecordBo == null) {
            return null;
        }
        XhyProjectExpertGroupRecordBo groupRecordBo = groupRecordDao.getByRecordId(shId, declareRecordBo.getId());
        if (groupRecordBo == null) {
            return null;
        }
        return expertGroupDao.findById(groupRecordBo.getGroupId());
    }

    @Override
    public Map<Long, XhyProjectExpertGroupBo> getExpertGroupByProcessIds(Integer shId, List<Long> processIds) {
        List<XhyProjectDeclareRecordBo> recordBoList = declareRecordDao.getByProcessIds(shId, processIds);
        if (recordBoList.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> recordIds = recordBoList.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        List<XhyProjectExpertGroupRecordBo> groupRecordBos = groupRecordDao.getByRecordIds(shId, recordIds);
        if (groupRecordBos.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> groupIds = groupRecordBos.stream().map(XhyProjectExpertGroupRecord::getGroupId).collect(Collectors.toList());
        List<XhyProjectExpertGroupBo> groupBoList = expertGroupDao.findByIds(groupIds);
        Map<Long, XhyProjectExpertGroupBo> groupMap = groupBoList.stream().collect(Collectors.toMap(XhyProjectExpertGroup::getId, e -> e));
        Map<Long, Long> recordProcessMap = recordBoList.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getId, XhyProjectDeclareRecord::getProcessId));
        return groupRecordBos.stream().filter(e -> recordProcessMap.containsKey(e.getRecordId())).collect(Collectors.toMap(e -> recordProcessMap.get(e.getRecordId()), e -> groupMap.getOrDefault(e.getGroupId(), new XhyProjectExpertGroupBo())));
    }

    @Override
    public Map<Long, XhyProjectExpertGroupRecordBo> getExpertGroupByRecordIds(Integer shId, List<Long> recordIds) {
        List<XhyProjectExpertGroupRecordBo> groupRecordBos = groupRecordDao.getByRecordIds(shId, recordIds);
        if (groupRecordBos.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> groupIds = groupRecordBos.stream().map(XhyProjectExpertGroupRecord::getGroupId).collect(Collectors.toList());
        List<XhyProjectExpertGroupBo> groupBoList = expertGroupDao.findByIds(groupIds);
        Map<Long, XhyProjectExpertGroupBo> groupMap = groupBoList.stream().collect(Collectors.toMap(XhyProjectExpertGroup::getId, e -> e));
        //补充工作组信息
        for (XhyProjectExpertGroupRecordBo groupRecordBo : groupRecordBos) {
            XhyProjectExpertGroupBo groupBo = groupMap.get(groupRecordBo.getGroupId());
            if (groupBo == null) {
                continue;
            }
            groupRecordBo.setGroupName(groupBo.getGroupName());
        }
        return groupRecordBos.stream().collect(Collectors.toMap(XhyProjectExpertGroupRecord::getRecordId, e -> e, (a, b) -> a));
    }

    /**
     * 专家评分列表按 listType=21 已勾选列补申报字段。静态列写在申报记录上，表单答案进 fieldAnswers。
     */
    private void fillExpertScoreColumns(Integer shId, Long declareId, List<XhyProjectExpertGroupRecordBo> rows) {
        List<XhyProjectDeclareRecordBo> records = rows.stream().map(XhyProjectExpertGroupRecordBo::getRecordBo).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        XhyProjectDeclarationBo declaration = declarationDao.findById(declareId);
        if (declaration == null) {
            return;
        }
        if (DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
            Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, recordIds);
            Map<Long, String> userNameMap = projectDeclareRecordUserDao.getNameMapByRecordIds(shId, recordIds);
            records.forEach(e -> {
                e.setFinishCompany(companyNameMap.getOrDefault(e.getId(), ""));
                e.setFinishUsers(userNameMap.getOrDefault(e.getId(), ""));
            });
        }
        List<Long> auditCompanyIds = records.stream().map(XhyProjectDeclareRecord::getAuditCompany).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(auditCompanyIds)) {
            Map<Long, CompanyBo> companyMap = apiClient.getCompanyByIds(shId, auditCompanyIds).stream().collect(Collectors.toMap(CompanyBo::getId, e -> e, (a, b) -> a));
            records.forEach(e -> e.setAuditCompanyShow(companyMap.getOrDefault(e.getAuditCompany(), new CompanyBo()).getCompanyName()));
        }
        List<Long> resultTypeIds = records.stream().map(XhyProjectDeclareRecord::getResultTypeId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> resultNameMap = projectResultTypeService.getByIds(resultTypeIds);
        Map<Long, XhyProjectExpertGroupRecordBo> groupMap = getExpertGroupByRecordIds(shId, recordIds);
        records.forEach(e -> {
            e.setDeclareResult(resultNameMap.get(e.getResultTypeId()));
            XhyProjectExpertGroupRecordBo group = groupMap.get(e.getId());
            if (group != null) {
                e.setGroupName(group.getGroupName());
            }
        });
        List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIdsWithDetail(shId, recordIds);
        Map<Long, List<XhyExpertReviewRoundBo>> roundMap = roundBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId));
        records.forEach(e -> e.setRoundInfos(roundMap.get(e.getProcessId())));
        if (declaration.getFormId() == null) {
            return;
        }
        List<ListColumnBo> columns;
        try {
            columns = formClient.getListColumns(shId, 0, ListColumnTypeEnum.EXPERT_SCORE.getType(), declareId);
        } catch (Exception e) {
            log.warn("专家评分列配置读取失败，列表仍返回原有列, declareId={}", declareId, e);
            return;
        }
        if (CollUtil.isEmpty(columns)) {
            return;
        }
        Set<String> staticProps = new HashSet<>(Arrays.asList("recordNo", "projectType", "projectName", "finishCompany", "finishUsers", "expertScore", "declareResult", "groupName", "auditCompanyShow"));
        Set<Long> showFieldIds = columns.stream().filter(e -> Boolean.TRUE.equals(e.getShow()) && e.getFieldId() != null && !staticProps.contains(e.getProp())).map(ListColumnBo::getFieldId).collect(Collectors.toSet());
        if (showFieldIds.isEmpty()) {
            return;
        }
        Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(shId, declaration.getFormId(), recordIds);
        records.forEach(record -> {
            Map<Long, List<FormAnswerItem>> answers = fieldAnswers.getOrDefault(record.getId(), Collections.emptyMap());
            Map<Long, List<FormAnswerItem>> kept = new HashMap<>();
            showFieldIds.forEach(fieldId -> {
                if (answers.containsKey(fieldId)) {
                    kept.put(fieldId, answers.get(fieldId));
                }
            });
            record.setFieldAnswers(kept);
        });
    }

    /**
     * 按指定工作组校验组长。没传组时：只领导一个组沿用该组；领导多个组要求先选组。
     */
    private XhyProjectExpertGroupUserBo validIsLeader(Integer shId, Long userId, Long declareId, Long groupId) {
        List<XhyProjectExpertGroupUserBo> leaders = expertGroupUserDao.getList(shId, null, declareId, userId).stream().filter(e -> Boolean.TRUE.equals(e.getIsLeader())).sorted(Comparator.comparing(XhyProjectExpertGroupUser::getGroupId, Comparator.nullsLast(Long::compareTo))).collect(Collectors.toList());
        if (groupId != null) {
            return leaders.stream().filter(e -> groupId.equals(e.getGroupId())).findFirst().orElseThrow(() -> new ValidateException("未找到工作组！"));
        }
        if (leaders.size() > 1) {
            throw new ValidateException("请选择工作组");
        }
        if (leaders.size() == 1) {
            return leaders.get(0);
        }
        throw new ValidateException("未找到工作组！");
    }

    @Override
    public List<XhyProjectExpertGroupBo> listMyGroups(Integer shId, Long userId, Long declareId) {
        XhyProjectDeclaration declaration = declarationDao.findById(declareId);
        if (declaration == null || !Objects.equals(declaration.getShId(), shId)) {
            throw new ValidateException("项目申报不存在或无权限");
        }
        return expertGroupUserDao.getList(shId, null, declareId, userId).stream().sorted(Comparator.comparing(XhyProjectExpertGroupUser::getGroupId, Comparator.nullsLast(Long::compareTo))).map(e -> {
            XhyProjectExpertGroupBo groupBo = new XhyProjectExpertGroupBo();
            groupBo.setId(e.getGroupId());
            groupBo.setGroupName(e.getGroupName());
            groupBo.setIsLeader(Boolean.TRUE.equals(e.getIsLeader()));
            return groupBo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<UserBo> getGroupExperts(Integer shId, Long userId, Long declareId, Long groupId, List<Long> recordIds) {
        XhyProjectExpertGroupUserBo groupUserBo = validIsLeader(shId, userId, declareId, groupId);
        List<XhyProjectExpertGroupUserBo> userBoList = expertGroupUserDao.getByGroupIds(shId, Collections.singletonList(groupUserBo.getGroupId()));
        if (userBoList.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = userBoList.stream().map(XhyProjectExpertGroupUser::getUserId).collect(Collectors.toList());
        Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
        List<UserBo> resList = new ArrayList<>(userBoMap.values());
        //校验项目申报的评审专家 是否和申报记录属于同家单位
        checkIsSameExpertCompany(resList, declareId, recordIds);
        return resList;
    }

    @Override
    public XhyPage<DeclareExpertStatDto> expertStat(Integer shId, Long declareId, Long groupId, Integer page, Integer size) {
        // 因为需要分页 先确定要统计哪些专家的信息
        XhyPage<Long> expertUserIdPage = expertGroupUserDao.getUserIdsByPage(shId, declareId, groupId, page, size);
        if (CollUtil.isEmpty(expertUserIdPage.getRecords())) {
            return new XhyPage<>();
        }
        List<DeclareExpertStatDto> resList = expertStat(shId, declareId, groupId, expertUserIdPage.getRecords());
        return new XhyPage(expertUserIdPage, resList);
    }

    private List<DeclareExpertStatDto> expertStat(Integer shId, Long declareId, Long groupId, List<Long> userIds) {
        // 获取专家用户信息
        Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
        List<ProcessGroupUserDto> processGroupUsers = processClient.getGroupByUserIds(shId, userIds);
        Map<Long, List<Long>> userGroupMap = processGroupUsers.stream().collect(Collectors.groupingBy(ProcessGroupUserDto::getUserId, Collectors.mapping(ProcessGroupUserDto::getGroupId, Collectors.toList())));
        List<Long> groupIds = userGroupMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        // 查询每个专家组被分配节点了多少个评审轮次
        List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByDeclareIdAndGroupIds(shId, declareId, groupIds);
        Map<Long, Long> groupRoundCount = roundBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewRound::getGroupId, Collectors.counting()));
        // 获取专家审批记录
        List<Long> roundIds = roundBoList.stream().map(XhyExpertReviewRound::getId).collect(Collectors.toList());
        List<XhyExpertReviewSubmissionBo> reviewSubmissionBoList = expertReviewSubmissionService.getByRoundIds(shId, roundIds);
        Map<Long, Long> expertSubmissionMap = reviewSubmissionBoList.stream().filter(e -> e.getSubmitStatus() == 1).collect(Collectors.groupingBy(XhyExpertReviewSubmission::getExpertUserId, Collectors.counting()));
        //查询专家所属工作组的名称
        List<XhyProjectExpertGroupUserBo> groupUserBoList = expertGroupUserDao.getList(shId, groupId, declareId, null);
        Map<Long, String> groupNameMap = groupUserBoList.stream().collect(Collectors.groupingBy(XhyProjectExpertGroupUserBo::getUserId, Collectors.mapping(XhyProjectExpertGroupUserBo::getGroupName, Collectors.joining(","))));
        //遍历每个专家 计算审批/待审批节点数量
        List<DeclareExpertStatDto> resList = new ArrayList<>();
        for (Long expertUserId : userIds) {
            groupIds = userGroupMap.getOrDefault(expertUserId, new ArrayList<>());
            //当前专家分配的总评审数
            Long totalCount = groupIds.stream().map(e -> groupRoundCount.getOrDefault(e, 0L)).reduce(Long::sum).orElse(0L);
            //创建统计对象
            DeclareExpertStatDto statDto = new DeclareExpertStatDto();
            statDto.setUserId(expertUserId);
            statDto.setGroupName(groupNameMap.get(expertUserId));
            UserBo userBo = userBoMap.get(expertUserId);
            statDto.setUserName(userBo.getUsername());
            statDto.setCompanyName(userBo.getCompanyName());
            statDto.setMobile(userBo.getMobile());
            //统计审批数据
            Long reviewedCount = expertSubmissionMap.getOrDefault(expertUserId, 0L);
            statDto.setReviewedCount(reviewedCount.intValue());
            statDto.setUnreviewedCount((int) (totalCount - reviewedCount));
            resList.add(statDto);
        }
        return resList;
    }

    @Override
    public DeclareExpertStatDetailDto expertStatDetail(Integer shId, Long declareId, Long userId) {
        DeclareExpertStatDetailDto statDetailDto = new DeclareExpertStatDetailDto();
        // 查询该专家关联的所有申报记录
        List<ProcessGroupUserDto> groupUsers = processClient.getGroupByUserIds(shId, Collections.singletonList(userId));
        if (CollUtil.isEmpty(groupUsers)) {
            return statDetailDto;
        }
        List<Long> groupIds = groupUsers.stream().map(ProcessGroupUserDto::getGroupId).distinct().collect(Collectors.toList());
        List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByDeclareIdAndGroupIds(shId, declareId, groupIds);
        if (CollUtil.isEmpty(roundBoList)) {
            return statDetailDto;
        }
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(declareId);
        List<ProcessNodeBo> nodeInfos = processClient.getNodesByTemplateId(shId, declarationBo.getProcessTemplateId(), null);
        Map<Long, String> nodeNameMap = nodeInfos.stream().collect(Collectors.toMap(ProcessNodeBo::getId, ProcessNodeBo::getName));
        List<Long> recordIds = roundBoList.stream().map(XhyExpertReviewRound::getRecordId).collect(Collectors.toList());
        List<XhyProjectDeclareRecordBo> recordBos = declareRecordDao.findByRecordIds(shId, recordIds);
        Map<Long, XhyProjectDeclareRecordBo> processIdRecordMap = recordBos.stream().collect(Collectors.toMap(XhyProjectDeclareRecordBo::getProcessId, e -> e, (a, b) -> a));
        List<Long> roundIds = roundBoList.stream().map(XhyExpertReviewRound::getId).collect(Collectors.toList());
        List<XhyExpertReviewSubmissionBo> reviewSubmissionBoList = expertReviewSubmissionService.getByRoundIds(shId, roundIds);
        Map<Long, XhyExpertReviewSubmissionBo> submissionBoMap = reviewSubmissionBoList.stream().filter(e -> Objects.equals(e.getExpertUserId(), userId)).filter(e -> e.getSubmitStatus() == 1).collect(Collectors.toMap(XhyExpertReviewSubmission::getRoundId, e -> e));
        //构造专家用户信息
        UserBo userBo = userClient.findById(userId);
        ExpertUserInfoDto userInfoDto = new ExpertUserInfoDto(userBo);
        statDetailDto.setUserInfo(userInfoDto);
        //移除被删掉的申报记录轮次
        roundBoList.removeIf(e -> !processIdRecordMap.containsKey(e.getProcessId()));
        //构造审批记录信息
        List<ExpertAuditStatDto> auditStatDtoList = new ArrayList<>();
        for (XhyExpertReviewRoundBo reviewRoundBo : roundBoList) {
            XhyExpertReviewSubmissionBo submissionBo = submissionBoMap.getOrDefault(reviewRoundBo.getId(), new XhyExpertReviewSubmissionBo());
            XhyProjectDeclareRecordBo recordBo = processIdRecordMap.get(reviewRoundBo.getProcessId());
            ExpertAuditStatDto auditStatDto = new ExpertAuditStatDto();
            auditStatDto.setDeclarer(recordBo.getDeclarer());
            auditStatDto.setAuditTime(submissionBo.getSubmittedAt());
            auditStatDto.setNodeName(nodeNameMap.get(reviewRoundBo.getNodeId()));
            auditStatDto.setScore(submissionBo.getFinalScore() == null ? submissionBo.getCorrectedScore() : submissionBo.getFinalScore());
            auditStatDto.setAuditResult(submissionBo.getAuditResultType());
            auditStatDto.setAuditRemark(submissionBo.getRemark());
            auditStatDto.setAuditStatus(submissionBo.getSubmitStatus());
            auditStatDto.setRecordId(recordBo.getId());
            auditStatDto.setProcessLogId(submissionBo.getId());
            auditStatDto.setFormId(reviewRoundBo.getFormId());
            auditStatDtoList.add(auditStatDto);
        }
        statDetailDto.setStatList(auditStatDtoList);
        return statDetailDto;
    }

    @Override
    public Boolean isAssignedGroup(Integer shId, Long declareId) {
        List<Long> recordIds = declareRecordDao.findByDeclarationId(shId, declareId, null).stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return false;
        }
        List<XhyProjectExpertGroupRecordBo> groupRecordBos = groupRecordDao.getByRecordIds(shId, recordIds);
        return CollUtil.isNotEmpty(groupRecordBos);
    }

    @Override
    public String expertStatExport(ExpertStatExportDto exportDto, Long taskId) {
        Integer shId = exportDto.getShId();
        Long declareId = exportDto.getDeclareId();
        Long groupId = exportDto.getGroupId();
        XhyProjectDeclaration declaration = declarationDao.getById(declareId);
        //获取专家userId
        List<Long> userIds = expertGroupUserDao.getList(shId, groupId, declareId, null).stream().map(XhyProjectExpertGroupUserBo::getUserId).collect(Collectors.toList());
        //获取专家审批统计数据
        List<DeclareExpertStatDto> resList = expertStat(shId, declareId, groupId, userIds);
        //生成excel
        byte[] bytes = ExcelUtils.writeExcel(resList, declaration.getTitle(), null, DeclareExpertStatDto.class);
        //生成导出信息
        FormExportResult exportDataDto = new FormExportResult();
        exportDataDto.setBytes(bytes);
        exportDataDto.setTitle(declaration.getTitle());
        //打包上传
        return cosClientUtils.uploadZipCos(shId, declaration.getTitle() + "-专家评审工作汇总导出", Collections.singletonList(exportDataDto), taskId);
    }

    @Override
    public String expertScoreExport(ExpertScoreExportDto exportDto, Long taskId) {
        Integer shId = exportDto.getShId();
        Long declareId = exportDto.getDeclareId();
        Long nodeId = exportDto.getNodeId();
        AssertUtils.error(shId == null || declareId == null || nodeId == null, "参数错误");
        XhyProjectDeclaration declaration = declarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "申报信息不存在");
        // 复用列表查询，保证导出与当前筛选项一致
        List<XhyProjectExpertGroupRecordBo> records = listDeclareRecordsForExport(exportDto);
        if (CollUtil.isEmpty(records)) {
            throw new ValidateException("暂无可导出数据");
        }
        fillExportGroupName(shId, records);
        // 项目类申报带出申报单位/申报人员（与申报记录列表字段一致，仅项目类有该数据）
        boolean isProjectSubject = DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject());
        if (isProjectSubject) {
            fillExportDeclareSubject(shId, records);
        }
        List<XhyProjectExpertScoreCategoryBo> categoryList = scoreCategoryService.list(shId, declareId, exportDto.getProjectTypeId(), nodeId);
        boolean isSignNode = isExportSignNode(records);
        boolean isAuditNode = isExportAuditNode(records);
        List<List<String>> headers = buildExpertScoreExportHeaders(categoryList, isSignNode, isProjectSubject);
        List<List<Object>> rows = buildExpertScoreExportRows(records, categoryList, isSignNode, isAuditNode, isProjectSubject);
        String title = StrUtil.blankToDefault(declaration.getTitle(), "专家评分");
        byte[] bytes = ExcelUtils.writeExcel(rows, title, headers, null);
        FormExportResult exportDataDto = new FormExportResult();
        exportDataDto.setBytes(bytes);
        exportDataDto.setTitle(title);
        return cosClientUtils.uploadFile(bytes, shId, title + "-专家评分导出", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 分页拉取全部列表数据，避免一次查询过大
     */
    private List<XhyProjectExpertGroupRecordBo> listDeclareRecordsForExport(ExpertScoreExportDto exportDto) {
        List<XhyProjectExpertGroupRecordBo> records = new ArrayList<>();
        int page = 1;
        int size = 500;
        while (true) {
            XhyPage<XhyProjectExpertGroupRecordBo> pageInfo = getDeclareRecords(exportDto.getShId(), exportDto.getDeclareId(), exportDto.getNodeId(), exportDto.getGroupId(), page, size, null, null, exportDto.getProjectTypeId(), exportDto.getKeyword(), exportDto.getResultTypeId());
            if (CollUtil.isEmpty(pageInfo.getRecords())) {
                break;
            }
            records.addAll(pageInfo.getRecords());
            if (records.size() >= pageInfo.getTotal() || pageInfo.getRecords().size() < size) {
                break;
            }
            page++;
        }
        return records;
    }

    /**
     * 导出额外列「专家工作组」：列表查询未带组名，按记录批量回填
     */
    private void fillExportGroupName(Integer shId, List<XhyProjectExpertGroupRecordBo> records) {
        List<Long> recordIds = records.stream().map(XhyProjectExpertGroupRecord::getRecordId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return;
        }
        Map<Long, String> groupNameMap = groupRecordDao.getGroupNameByRecordIds(shId, recordIds);
        records.forEach(record -> record.setGroupName(groupNameMap.getOrDefault(record.getRecordId(), "")));
    }

    /**
     * 导出额外列「申报单位/申报人员」：与申报记录列表字段一致，按记录批量回填
     */
    private void fillExportDeclareSubject(Integer shId, List<XhyProjectExpertGroupRecordBo> records) {
        List<Long> recordIds = records.stream().map(XhyProjectExpertGroupRecord::getRecordId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return;
        }
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, recordIds);
        Map<Long, String> userNameMap = projectDeclareRecordUserDao.getNameMapByRecordIds(shId, recordIds);
        records.forEach(record -> {
            XhyProjectDeclareRecordBo recordBo = record.getRecordBo();
            if (recordBo != null) {
                recordBo.setFinishCompany(companyNameMap.getOrDefault(record.getRecordId(), ""));
                recordBo.setFinishUsers(userNameMap.getOrDefault(record.getRecordId(), ""));
            }
        });
    }

    private boolean isExportSignNode(List<XhyProjectExpertGroupRecordBo> records) {
        return ProcessNodeTypeEnum.EXPERT_SIGN.getCode().equals(firstExportNodeType(records));
    }

    private boolean isExportAuditNode(List<XhyProjectExpertGroupRecordBo> records) {
        return ProcessNodeTypeEnum.EXPERT_AUDIT.getCode().equals(firstExportNodeType(records));
    }

    private String firstExportNodeType(List<XhyProjectExpertGroupRecordBo> records) {
        return records.stream().map(XhyProjectExpertGroupRecordBo::getRoundInfo).filter(Objects::nonNull).map(XhyExpertReviewRound::getNodeType).filter(StrUtil::isNotBlank).findFirst().orElse("");
    }

    private List<List<String>> buildExpertScoreExportHeaders(List<XhyProjectExpertScoreCategoryBo> categoryList, boolean isSignNode, boolean isProjectSubject) {
        List<String> headers = new ArrayList<>();
        headers.add("申报编号");
        headers.add("申报类型");
        headers.add("申报名称");
        if (isProjectSubject) {
            headers.add("申报单位");
            headers.add("申报人员");
        }
        headers.add("提交时间");
        headers.add("专家工作组");
        if (CollUtil.isNotEmpty(categoryList)) {
            for (XhyProjectExpertScoreCategoryBo category : categoryList) {
                headers.add(category.getName());
            }
        }
        headers.add("专家得分");
        if (isSignNode) {
            headers.add("最终得分");
            headers.add("评审结果");
        }
        headers.add("评审状态");
        if (!isSignNode) {
            headers.add("评审结果/意见");
        }
        headers.add("评审专家");
        return headers.stream().map(Collections::singletonList).collect(Collectors.toList());
    }

    private List<List<Object>> buildExpertScoreExportRows(List<XhyProjectExpertGroupRecordBo> records, List<XhyProjectExpertScoreCategoryBo> categoryList, boolean isSignNode, boolean isAuditNode, boolean isProjectSubject) {
        List<List<Object>> rows = new ArrayList<>(records.size());
        for (XhyProjectExpertGroupRecordBo record : records) {
            rows.add(buildExpertScoreExportRow(record, categoryList, isSignNode, isAuditNode, isProjectSubject));
        }
        return rows;
    }

    private List<Object> buildExpertScoreExportRow(XhyProjectExpertGroupRecordBo record, List<XhyProjectExpertScoreCategoryBo> categoryList, boolean isSignNode, boolean isAuditNode, boolean isProjectSubject) {
        XhyProjectDeclareRecordBo recordBo = record.getRecordBo();
        List<Object> row = new ArrayList<>();
        row.add(recordBo == null ? "" : StrUtil.blankToDefault(recordBo.getRecordNo(), ""));
        row.add(recordBo == null ? "" : StrUtil.blankToDefault(recordBo.getProjectType(), ""));
        row.add(recordBo == null ? "" : StrUtil.blankToDefault(recordBo.getDeclarer(), ""));
        if (isProjectSubject) {
            row.add(recordBo == null ? "" : StrUtil.blankToDefault(recordBo.getFinishCompany(), ""));
            row.add(recordBo == null ? "" : StrUtil.blankToDefault(recordBo.getFinishUsers(), ""));
        }
        row.add(formatExportTime(recordBo == null ? null : recordBo.getCreateTime()));
        row.add(StrUtil.blankToDefault(record.getGroupName(), ""));
        Map<Long, BigDecimal> categoryScoreMap = new HashMap<>();
        for (FormScoreBo item : CollUtil.emptyIfNull(record.getCategoryScores())) {
            if (item.getScoreCategory() != null && item.getScore() != null) {
                categoryScoreMap.put(item.getScoreCategory(), item.getScore());
            }
        }
        if (CollUtil.isNotEmpty(categoryList)) {
            for (XhyProjectExpertScoreCategoryBo category : categoryList) {
                BigDecimal score = categoryScoreMap.get(category.getId());
                row.add(score == null ? "" : score);
            }
        }
        row.add(record.getExpertScore() == null ? "" : record.getExpertScore());
        if (isSignNode) {
            row.add(record.getFinalScore() == null ? "" : record.getFinalScore());
            String resultLabel = record.getRoundInfo() == null ? "" : StrUtil.blankToDefault(record.getRoundInfo().getResultLabel(), "");
            row.add(resultLabel);
        }
        row.add(formatReviewedStatus(record, isAuditNode));
        if (!isSignNode) {
            row.add(formatReviewResultRemark(record));
        }
        row.add(formatReviewedExperts(record));
        return row;
    }

    private String formatExportTime(Date date) {
        return date == null ? "" : DateUtil.format(date, "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 评审状态文案与专家评分列表保持一致
     */
    private String formatReviewedStatus(XhyProjectExpertGroupRecordBo record, boolean isExpertAudit) {
        XhyExpertReviewRoundBo round = record.getRoundInfo();
        Integer roundStatus = round == null ? null : round.getStatus();
        List<XhyExpertReviewSubmissionBo> submissions = CollUtil.emptyIfNull(record.getSubmissions());
        List<ProcessGroupUserDto> groupUsers = round == null ? Collections.emptyList() : CollUtil.emptyIfNull(round.getGroupUsers());
        if (roundStatus != null && roundStatus == ExpertReviewRoundStatus.CLOSED) {
            return "已结束";
        }
        if (roundStatus == null || roundStatus <= ExpertReviewRoundStatus.ASSIGNED) {
            return "未开始";
        }
        if (isExpertAudit) {
            if (CollUtil.isEmpty(submissions)) {
                return "待评审";
            }
            Integer submitStatus = submissions.get(0).getSubmitStatus();
            if (Objects.equals(submitStatus, ExpertReviewSubmitStatus.CANCELLED)) {
                return "已驳回";
            }
            return "已评审";
        }
        int reviewed = submissions.size();
        int total = groupUsers.size();
        if (total == reviewed && reviewed > 0) {
            return "已评审(" + reviewed + "/" + total + ")";
        }
        return "待评审(" + reviewed + "/" + total + ")";
    }

    private String formatReviewResultRemark(XhyProjectExpertGroupRecordBo record) {
        List<XhyExpertReviewSubmissionBo> submissions = CollUtil.emptyIfNull(record.getSubmissions());
        if (CollUtil.isEmpty(submissions)) {
            return "";
        }
        Map<Long, String> nameMap = new HashMap<>();
        if (record.getRoundInfo() != null) {
            for (ProcessGroupUserDto user : CollUtil.emptyIfNull(record.getRoundInfo().getGroupUsers())) {
                if (user.getUserId() != null) {
                    nameMap.put(user.getUserId(), user.getUsername());
                }
            }
        }
        List<String> lines = new ArrayList<>();
        for (XhyExpertReviewSubmissionBo submission : submissions) {
            String userName = StrUtil.blankToDefault(submission.getOperateUserName(), nameMap.getOrDefault(submission.getExpertUserId(), ""));
            String result = StrUtil.blankToDefault(submission.getAuditResultType(), "—");
            String remark = StrUtil.nullToEmpty(submission.getRemark()).trim();
            String line = (userName + " " + result).trim();
            if (StrUtil.isNotBlank(remark)) {
                line = line + " " + remark;
            }
            lines.add(line);
        }
        return String.join("\n", lines);
    }

    private String formatReviewedExperts(XhyProjectExpertGroupRecordBo record) {
        if (record.getRoundInfo() == null || CollUtil.isEmpty(record.getRoundInfo().getGroupUsers())) {
            return "";
        }
        return record.getRoundInfo().getGroupUsers().stream().map(ProcessGroupUserDto::getUsername).filter(StrUtil::isNotBlank).collect(Collectors.joining(","));
    }

    @Override
    public List<ProcessGroupDto> existExpertTeams(Integer shId, Long expertGroupId) {
        return processClient.existExpertTeams(shId, expertGroupId);
    }

    @Override
    public void saveTeam(ProcessGroupDto processGroupDto) {
        // 评审小组必须属于当前协会，避免用其他协会的 groupId 覆盖小组人员
        XhyProjectExpertGroup group = expertGroupDao.getById(processGroupDto.getExpertGroupId());
        AssertUtils.error(group == null || !Objects.equals(group.getShId(), processGroupDto.getShId()), "评审小组不存在或无操作权限");
        List<XhyProjectExpertGroupUserBo> groupUsers = expertGroupUserDao.getByGroupIds(processGroupDto.getShId(), Collections.singletonList(processGroupDto.getExpertGroupId()));
        List<Long> userIds = groupUsers.stream().map(XhyProjectExpertGroupUser::getUserId).collect(Collectors.toList());
        processGroupDto.getUsers().stream().filter(e -> !userIds.contains(e.getUserId())).findAny().ifPresent(e -> {
            throw new BizException("提交失败，分配的专家不在工作组中！");
        });
        processClient.saveTeam(processGroupDto);
    }

    @Override
    public void delTeam(Integer shId, Long groupId, XhyPrincipal principal) {
        Integer isAdmin = principal.getIsAdmin();
        if (isAdmin == null || !AdminTypeEnum.isSuper(isAdmin)) {
            throw new BizException("仅超级管理员可删除评审小组");
        }
        if (principal.getShId() == null || principal.getShId() <= 0) {
            throw new BizException("登录信息异常，请重新登录！");
        }
        if (!Objects.equals(principal.getShId(), shId)) {
            throw new BizException("无权操作其他协会的评审小组");
        }
        long roundCount = reviewRoundDao.count(reviewRoundDao.getLambdaQueryWrapper().eq(XhyExpertReviewRound::getShId, shId).eq(XhyExpertReviewRound::getGroupId, groupId));
        long voteCount = nodeVoteDao.count(nodeVoteDao.getLambdaQueryWrapper().eq(XhyProjectNodeVote::getShId, shId).eq(XhyProjectNodeVote::getExpertGroupId, groupId));
        if (roundCount > 0 || voteCount > 0) {
            throw new BizException("该评审小组已被分配使用，不能删除");
        }
        // 实际删除在 process 服务（那边只做归属/类型校验，不再查节点分配表），本地无写入，不占用事务与主库连接
        Boolean deleted = processClient.delTeam(shId, groupId);
        if (!Boolean.TRUE.equals(deleted)) {
            throw new BizException("删除评审小组失败，请稍后再试");
        }
        log.info("删除评审小组成功 shId={}, groupId={}, adminId={}, adminType={}", shId, groupId, principal.getId(), isAdmin);
    }

    @Override
    public Map<String, Object> expertList(DeclareExpertSearchBo expertSearchBo, Long userId) {
        //调用api接口获取专家列表
        Map<String, Object> map = apiClient.expertList(expertSearchBo, userId);
        List<Map<String, Object>> list = (List<Map<String, Object>>) map.get("list");
        List<DeclareExpertSimpleInfo> expertInfoList = list.stream().map(e -> BeanUtil.toBean(e, DeclareExpertSimpleInfo.class)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(expertInfoList)) {
            //获取当前申报已分配的专家信息
            Long assignGroupId = expertSearchBo.getGroupId();
            List<Long> assignedUserIds = expertGroupUserDao.getList(expertSearchBo.getShId(), assignGroupId, expertSearchBo.getDeclareId(), null).stream().map(XhyProjectExpertGroupUserBo::getUserId).collect(Collectors.toList());
            //判断专家是否已分配
            for (DeclareExpertSimpleInfo expertSimpleInfo : expertInfoList) {
                expertSimpleInfo.setIsAssigned(assignedUserIds.contains(expertSimpleInfo.getUserId()));
            }
            map.put("list", expertInfoList);
        }
        return map;
    }

    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsForAssign(Integer shId, Long declareId, Long nodeId, Long groupId, Boolean isAssign, Integer page, Integer size, Long projectTypeId, String keyword, String expertName) {
        //过滤匹配专家姓名的记录
        //搜索评审小组
        List<Long> recordIds = null;
        if (StrUtil.isNotBlank(expertName)) {
            List<Long> groupIds = processClient.getGroupIdsByUsername(shId, expertName);
            if (CollUtil.isEmpty(groupIds)) {
                return new XhyPage<>();
            }
            recordIds = expertReviewRoundService.getRecordIdsByGroupIds(shId, groupIds);
            if (CollUtil.isEmpty(recordIds)) {
                return new XhyPage<>();
            }
        }
        XhyPage<XhyProjectExpertGroupRecordBo> pageInfo = groupRecordDao.getRecordListForAssign(shId, declareId, groupId, projectTypeId, isAssign, keyword, recordIds, nodeId, page, size);
        if (CollUtil.isEmpty(pageInfo.getRecords())) {
            return pageInfo;
        }
        //设置当前记录的流程信息和专家评审轮次信息
        setProcessAndRoundInfo(shId, pageInfo.getRecords(), nodeId);
        return pageInfo;
    }

    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsForAssignWithValid(Integer shId, Long declareId, Long userId, Long nodeId, Long groupId, Integer page, Integer size, Long projectTypeId, String keyword, String expertName, Boolean isAssign) {
        //获取当前登录人所属的工作组
        XhyProjectExpertGroupUserBo groupUserBo = validIsLeader(shId, userId, declareId, groupId);
        return getDeclareRecordsForAssign(shId, declareId, nodeId, groupUserBo.getGroupId(), isAssign, page, size, projectTypeId, keyword, expertName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertReviewOpenRoundResult openRound(ExpertReviewOpenRoundRequest request) {
        allocateDefaultGroup(request.getShId(), request.getProcessId());
        return expertReviewRoundService.openRound(request);
    }

    @Override
    public List<UserBo> randomAssignExperts(Integer shId, Long groupId, Long nodeId, Long declareId, Integer count, List<Long> excludeUserIds) {
        // 1. 获取工作组内所有专家
        List<XhyProjectExpertGroupUserBo> groupUsers = expertGroupUserDao.getByGroupIds(shId, Collections.singletonList(groupId));
        if (CollUtil.isEmpty(groupUsers)) {
            throw new BizException("工作组内无专家");
        }
        List<Long> groupUserIds = groupUsers.stream().map(XhyProjectExpertGroupUserBo::getUserId).collect(Collectors.toList());
        // 2. 排除指定用户
        if (CollUtil.isNotEmpty(excludeUserIds)) {
            groupUserIds.removeAll(excludeUserIds);
        }
        // 3. 排除与申报记录同单位的专家
        List<Long> recordIds = declareRecordDao.findByDeclarationId(shId, declareId, null).stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        List<UserBo> allUsers = new ArrayList<>(userClient.getByIds(shId, groupUserIds).values());
        checkIsSameExpertCompany(allUsers, declareId, recordIds);
        allUsers.removeIf(u -> Boolean.TRUE.equals(u.getIsInDeclareCompany()) || Boolean.TRUE.equals(u.getIsInDeclareUser()));
        if (CollUtil.isEmpty(allUsers)) {
            throw new BizException("工作组内无符合条件的专家可分配");
        }
        // 4. 随机选取
        if (allUsers.size() <= count) {
            throw new BizException("工作组内符合条件的专家不足{}人", count);
        }
        Collections.shuffle(allUsers);
        return allUsers.subList(0, count);
    }

    private void setProcessAndRoundInfo(Integer shId, List<XhyProjectExpertGroupRecordBo> records, Long nodeId) {
        List<Long> recordIds;
        recordIds = records.stream().map(XhyProjectExpertGroupRecord::getRecordId).collect(Collectors.toList());
        List<XhyProjectDeclareRecordBo> recordBos = declareRecordDao.findByRecordIds(shId, recordIds);
        Map<Long, XhyProjectDeclareRecordBo> recordBoMap = recordBos.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getId, e -> e));
        //查询记录的流程信息
        List<Long> processIds = recordBos.stream().map(XhyProjectDeclareRecord::getProcessId).collect(Collectors.toList());
        Map<Long, ProcessUserBo> processInfo = processClient.getCurOperateUserInfo(ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).processType(ProcessTypeEnum.PROJECT_APPLY.getType()).build());
        //获取流程分配的专家小组
        List<XhyExpertReviewRoundBo> reviewRoundBos = expertReviewRoundService.getRoundUserByProcessIds(shId, processIds);
        Map<Long, Map<Long, XhyExpertReviewRoundBo>> roundMap = reviewRoundBos.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId, Collectors.toMap(XhyExpertReviewRoundBo::getNodeId, e -> e, FunctionUtils.mapMerge())));
        records.forEach(e -> {
            e.setRecordBo(recordBoMap.get(e.getRecordId()));
            e.setRoundInfo(roundMap.getOrDefault(e.getRecordBo().getProcessId(), new HashMap<>()).get(nodeId));
            e.setProcessUserBo(processInfo.get(e.getRecordBo().getProcessId()));
        });
    }

    @Override
    public ExpertSignVotePageVo expertSignVotePage(Integer shId, Long declareId, Long nodeId, Long groupId, Integer page, Integer size) {
        ExpertSignVotePageVo result = new ExpertSignVotePageVo();
        // 1. 获取投票信息
        XhyProjectNodeVoteBo nodeVote = nodeVoteDao.getExistByNodeIdAndGroupId(shId, groupId, nodeId, declareId);
        if (nodeVote == null) {
            XhyPage<XhyProjectExpertGroupRecordBo> records = getDeclareRecords(shId, declareId, nodeId, groupId, page, size, null, null, null, null, null, true);
            List<FinalCommentVoteRowVo> rowVoList = records.getRecords().stream().map(e -> {
                FinalCommentVoteRowVo row = new FinalCommentVoteRowVo();
                row.fromRecord(e);
                return row;
            }).collect(Collectors.toList());
            result.setList(rowVoList);
            result.setTotal(records.getTotal());
            return result;
        }
        FinalCommentVoteInfoDto voteInfo = voteClient.finalCommentInfoByGroupId(shId, nodeVote.getVoteGroupId());
        FinalCommentVoteGroupDto group = voteInfo.getGroup();
        Map<Long, XhyDeclareVoteRecordRef> recordRefMap = declareVoteRecordRefDao.findByGroupId(shId, nodeVote.getVoteGroupId()).stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getRecordId, e -> e, (a, b) -> a));
        // 需求 #6061：一次拉取该表决分组的全部投票人明细并按表决事项分组，
        // 供列表行直接展示每个投票人的表决结果（不再需要点详情或导出才能看）
        List<FinalCommentVoteUserDto> allVoteUsers = voteClient.finalCommentVoteUsers(shId, nodeVote.getVoteGroupId());
        Map<Long, List<FinalCommentVoteUserDto>> voteUserMap = allVoteUsers.stream().collect(Collectors.groupingBy(FinalCommentVoteUserDto::getVoteId));
        // 2. 构建 recordId → voteItem 映射，同时按 passCount 降序排列投票项
        List<FinalCommentVoteItemDto> votes = CollUtil.isEmpty(voteInfo.getVotes()) ? new ArrayList<>() : new ArrayList<>(voteInfo.getVotes());
        Map<Long, Long> voteIdToRecordId = buildVoteIdToRecordIdMap(shId, votes);
        Set<Long> closedRecordIds = getClosedRecordIds(shId, nodeId, voteIdToRecordId.values());
        votes.removeIf(vote -> closedRecordIds.contains(voteIdToRecordId.get(vote.getId())));
        if (CollUtil.isNotEmpty(votes)) {
            votes.sort((a, b) -> {
                int pa = (a.getPassCount() != null) ? a.getPassCount() : 0;
                int pb = (b.getPassCount() != null) ? b.getPassCount() : 0;
                return Integer.compare(pb, pa); // 降序
            });
        }
        Map<Long, FinalCommentVoteItemDto> voteMap = new LinkedHashMap<>();
        for (FinalCommentVoteItemDto v : votes) {
            Long recordId = voteIdToRecordId.get(v.getId());
            if (recordId != null) {
                voteMap.put(recordId, v);
            }
        }
        // 5. 手动分页
        int total = votes.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<FinalCommentVoteItemDto> sortVotes = fromIndex < total ? votes.subList(fromIndex, toIndex) : new ArrayList<>();
        List<Long> recordIds = sortVotes.stream().map(v -> voteIdToRecordId.get(v.getId())).filter(Objects::nonNull).collect(Collectors.toList());
        List<XhyProjectExpertGroupRecordBo> recordBoList = Collections.emptyList();
        if (CollUtil.isNotEmpty(recordIds)) {
            recordBoList = groupRecordDao.getByRecordIds(shId, recordIds);
        }
        if (CollUtil.isNotEmpty(recordBoList)) {
            setProcessAndRoundInfo(shId, recordBoList, nodeId);
            buildScoreInfo(shId, declareId, nodeId, recordBoList, null);
        }
        // 6. 组装列表行
        List<FinalCommentVoteRowVo> list = new ArrayList<>();
        for (XhyProjectExpertGroupRecordBo bo : recordBoList) {
            FinalCommentVoteRowVo row = new FinalCommentVoteRowVo();
            row.fromRecord(bo);
            XhyDeclareVoteRecordRef recordRef = recordRefMap.get(bo.getRecordId());
            if (recordRef != null) {
                row.applyResultSnapshot(recordRef.getResultTypeNameSnapshot(), recordRef.getResultModified());
            }
            // 投票数据
            FinalCommentVoteItemDto voteItem = voteMap.get(bo.getRecordId());
            row.fillVoteData(voteItem);
            // 需求 #6061：填充该事项的投票人明细（未投票/无记录时为空列表，前端显示占位符）
            row.setVoteUsers(voteUserMap.getOrDefault(row.getVoteId(), Collections.emptyList()));
            list.add(row);
        }
        result.setList(list);
        result.setTotal(total);
        result.setGroup(group);
        // 本次投票名单：任务执行人（含未投），不再取工作组成员；移出/补充即时反映到列与导出
        List<VoteRosterUserDto> rosterVoters = getEqualRosterVoters(shId, nodeVote.getVoteGroupId());
        if (CollUtil.isNotEmpty(rosterVoters)) {
            result.setVoters(rosterVoters.stream().map(u -> {
                ProcessGroupUserDto voter = new ProcessGroupUserDto();
                voter.setUserId(u.getUserId());
                voter.setUsername(u.getUsername());
                return voter;
            }).collect(Collectors.toList()));
        }
        return result;
    }

    private List<VoteRosterUserDto> getEqualRosterVoters(Integer shId, Long voteGroupId) {
        if (voteGroupId == null) {
            return Collections.emptyList();
        }
        try {
            VoteRosterInfoDto info = voteRosterClient.info(shId, "EQUAL", voteGroupId);
            return info == null || info.getVoters() == null ? Collections.emptyList() : info.getVoters();
        } catch (Exception e) {
            log.warn("读取本次投票名单失败，shId={}，voteGroupId={}", shId, voteGroupId, e);
            return Collections.emptyList();
        }
    }

    private Set<Long> getClosedRecordIds(Integer shId, Long nodeId, Collection<Long> recordIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptySet();
        }
        return expertReviewRoundService.getByRecordIds(shId, new ArrayList<>(recordIds)).stream().filter(round -> Objects.equals(round.getNodeId(), nodeId)).collect(Collectors.groupingBy(XhyExpertReviewRound::getRecordId)).entrySet().stream().filter(entry -> entry.getValue().stream().allMatch(round -> Objects.equals(round.getStatus(), ExpertReviewRoundStatus.CLOSED))).map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    /**
     * 通过关联表构建 voteId → recordId 映射
     */
    private Map<Long, Long> buildVoteIdToRecordIdMap(Integer shId, List<FinalCommentVoteItemDto> votes) {
        if (CollUtil.isEmpty(votes)) {
            return Collections.emptyMap();
        }
        List<Long> voteIds = votes.stream().map(FinalCommentVoteItemDto::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(voteIds)) {
            return Collections.emptyMap();
        }
        List<XhyDeclareVoteRecordRef> refs = declareVoteRecordRefDao.findByVoteIds(shId, voteIds);
        return refs.stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getVoteId, XhyDeclareVoteRecordRef::getRecordId, (a, b) -> a));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void expertSignVoteLaunch(ExpertSignVoteLaunchDto dto) {
        AssertUtils.error(projectDeclarationMapper.lockById(dto.getShId(), dto.getDeclareId()) == null, "申报发布不存在");
        // 获取专家组全体专家用户ID
        List<XhyProjectExpertGroupUserBo> groupUsers = expertGroupUserDao.getByGroupIds(dto.getShId(), Collections.singletonList(dto.getGroupId()));
        AssertUtils.error(CollUtil.isEmpty(groupUsers), "工作组内无专家，无法发起表决");
        List<Long> expertUserIds = groupUsers.stream().map(XhyProjectExpertGroupUserBo::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(expertUserIds), "工作组内无有效专家，无法发起表决");
        XhyProjectNodeVoteBo differenceElection = nodeVoteDao.getActiveProjectElection(dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId(), dto.getGroupId());
        // 获取申报发布信息
        XhyProjectDeclarationBo declaration = declarationDao.findById(dto.getDeclareId());
        AssertUtils.error(declaration == null, "申报发布不存在");
        // 获取所有会审记录
        XhyPage<XhyProjectExpertGroupRecordBo> recordPage = getDeclareRecords(dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId(), dto.getGroupId(), 1, 1000, null, null, null, null, null, true);
        AssertUtils.error(CollUtil.isEmpty(recordPage.getRecords()), "当前无可用申报记录，无法发起表决");
        //查询当前工作组是否有表决记录
        XhyProjectNodeVoteBo existVoteGroup = nodeVoteDao.getExistByNodeIdAndGroupId(dto.getShId(), dto.getGroupId(), dto.getProcessNodeId(), dto.getDeclareId());
        // 构建投票名称
        String groupName = StrUtil.emptyToDefault(declaration.getTitle(), "申报");
        ProcessNodeBo node = processClient.getNodeByNodeId(dto.getProcessNodeId());
        String nodeName = node != null && StrUtil.isNotBlank(node.getName()) ? node.getName() : "专家会审";
        groupName = groupName + " - " + nodeName;
        if (groupName.length() > 200) {
            groupName = groupName.substring(0, 200);
        }
        // 构建发起请求
        FinalCommentVoteLaunchReq req = new FinalCommentVoteLaunchReq();
        req.setShId(dto.getShId());
        req.setVoteGroupId(existVoteGroup == null ? null : existVoteGroup.getVoteGroupId());
        req.setGroupName(groupName);
        req.setEndTime(dto.getEndTime());
        req.setHandSigned(dto.getHandSigned());
        req.setRelaunch(dto.isRelaunch());
        req.setNoAbstain(dto.getNoAbstain());
        req.setNeedVoteNote(dto.getNeedVoteNote());
        // 赞成数区间：重新发起时前端会回填当前分组配置再传回，null=不限制
        req.setPassLimitMin(dto.getPassLimitMin());
        req.setPassLimitMax(dto.getPassLimitMax());
        req.setVoterUserIds(expertUserIds);
        List<FinalCommentVoteRecordDto> records = new ArrayList<>();
        for (XhyProjectExpertGroupRecordBo bo : recordPage.getRecords()) {
            FinalCommentVoteRecordDto record = new FinalCommentVoteRecordDto();
            record.setRecordId(bo.getRecordId());
            XhyProjectDeclareRecordBo recordBo = bo.getRecordBo();
            record.setTitle(recordBo.resolveVoteTargetName());
            XhyExpertReviewRoundBo roundInfo = bo.getRoundInfo();
            record.setResultTypeIdSnapshot(roundInfo != null ? roundInfo.getResultTypeId() : null);
            record.setResultTypeNameSnapshot(roundInfo != null ? roundInfo.getResultLabel() : null);
            records.add(record);
        }
        req.setRecords(records);
        boolean newVoteGroup = existVoteGroup == null;
        FinalCommentVoteGroupDto finalCommentVoteGroupDto = voteClient.finalCommentLaunch(req);
        AssertUtils.error(finalCommentVoteGroupDto == null || finalCommentVoteGroupDto.getId() == null, "发起表决失败");
        try {
            // 保存申报记录-表决关联
            declareVoteRecordRefDao.batchInsertFromCreatedVotes(dto.getShId(), finalCommentVoteGroupDto.getId(), finalCommentVoteGroupDto.getCreatedVotes());
            if (newVoteGroup) {
                existVoteGroup = new XhyProjectNodeVoteBo();
                existVoteGroup.setExpertGroupId(dto.getGroupId());
                existVoteGroup.setShId(dto.getShId());
                existVoteGroup.setNodeId(dto.getProcessNodeId());
                existVoteGroup.setId(SequenceUtils.getLongSequence());
                existVoteGroup.setVoteGroupId(finalCommentVoteGroupDto.getId());
                existVoteGroup.setDeclareId(dto.getDeclareId());
                existVoteGroup.setHistoryId(0L);
                existVoteGroup.setVoteType(1);
                existVoteGroup.setActive(true);
                nodeVoteDao.save(existVoteGroup);
            } else {
                existVoteGroup.setVoteGroupId(finalCommentVoteGroupDto.getId());
                existVoteGroup.setVoteType(1);
                existVoteGroup.setActive(true);
                nodeVoteDao.updateById(existVoteGroup);
            }
            if (differenceElection != null) {
                differenceElection.setActive(false);
                nodeVoteDao.updateById(differenceElection);
                projectElectionClient.archive(dto.getShId(), differenceElection.getElectionId());
            }
        } catch (RuntimeException ex) {
            if (newVoteGroup) {
                try {
                    voteClient.finalCommentDelete(dto.getShId(), finalCommentVoteGroupDto.getId());
                } catch (RuntimeException ignored) {
                }
            }
            // 保留原异常，清理由后续补偿重试。
            throw ex;
        }
    }

    @Override
    public String expertSignVoteExport(Integer shId, Long declareId, Long nodeId, Long groupId) {
        XhyProjectDeclarationBo declaration = declarationDao.findById(declareId);
        // 获取记录列表（不分页，取全部）
        ExpertSignVotePageVo signVotePageVo = expertSignVotePage(shId, declareId, nodeId, groupId, 1, Integer.MAX_VALUE);
        // 获取投票用户明细（按表决项分组）
        FinalCommentVoteGroupDto voteGroup = signVotePageVo.getGroup();
        if (voteGroup == null) {
            throw new BizException("未发起投票表决，无法导出");
        }
        List<FinalCommentVoteUserDto> allVoteUsers = voteClient.finalCommentVoteUsers(shId, voteGroup.getId());
        // 按表决ID分组
        Map<Long, List<FinalCommentVoteUserDto>> voteUserMap = allVoteUsers.stream().collect(Collectors.groupingBy(FinalCommentVoteUserDto::getVoteId));
        // 收集所有专家名称作为表头
        FinalCommentVoteInfoDto voteInfo = voteClient.finalCommentInfoByGroupId(shId, voteGroup.getId());
        Map<Long, Long> exportVoteIdToRecordId = buildVoteIdToRecordIdMap(shId, voteInfo.getVotes());
        Map<Long, FinalCommentVoteItemDto> recordVoteMap = new LinkedHashMap<>();
        for (FinalCommentVoteItemDto v : voteInfo.getVotes()) {
            Long recordId = exportVoteIdToRecordId.get(v.getId());
            if (recordId != null) {
                recordVoteMap.put(recordId, v);
            }
        }
        // 表头与页面同源：本次投票名单（任务执行人），已被移出的人不出现
        List<ProcessGroupUserDto> users = signVotePageVo.getVoters() == null ? Collections.emptyList() : signVotePageVo.getVoters();
        // 构建导出数据
        List<List<Object>> rows = new ArrayList<>();
        for (FinalCommentVoteRowVo bo : signVotePageVo.getList()) {
            List<Object> row = new ArrayList<>();
            row.add(bo.getDeclarer());
            row.add(bo.getExpertScore() != null ? bo.getExpertScore() : "");
            row.add(bo.getFinalScore() != null ? bo.getFinalScore() : "");
            row.add(StrUtil.blankToDefault(bo.getDeclareResultAfterEdit(), bo.getDeclareResult()));
            FinalCommentVoteItemDto voteItem = recordVoteMap.getOrDefault(bo.getRecordId(), new FinalCommentVoteItemDto());
            // 投票结果
            String voteResult = voteItem.voteResult();
            List<FinalCommentVoteUserDto> voteUsers = voteUserMap.getOrDefault(voteItem.getId(), Collections.emptyList());
            Map<Long, Integer> userVoteMap = voteUsers.stream().collect(Collectors.toMap(FinalCommentVoteUserDto::getUserId, FinalCommentVoteUserDto::getVoteStatus));
            for (ProcessGroupUserDto userBo : users) {
                Integer voteStatus = userVoteMap.get(userBo.getUserId());
                String statusText = voteStatus == null ? "" : (voteStatus == 1 ? "赞成" : (voteStatus == 2 ? "反对" : (voteStatus == 3 ? "弃权" : "")));
                row.add(statusText);
            }
            row.add(voteResult);
            rows.add(row);
        }
        // 构建表头
        List<String> headers = new ArrayList<>();
        headers.add("待评对象");
        headers.add("专家得分");
        headers.add("最终得分");
        headers.add("评审结果");
        headers.addAll(users.stream().map(ProcessGroupUserDto::getUsername).collect(Collectors.toList()));
        headers.add("投票结果");
        String title = declaration != null ? declaration.getTitle() : "申报";
        List<List<String>> excelHeaders = headers.stream().map(Collections::singletonList).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(rows, title, excelHeaders, null);
        return cosClientUtils.uploadFile(bytes, shId, "会审投票评审结果", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void endReviewShelve(Integer shId, Long roundId, Long resultTypeId) {
        XhyExpertReviewRound reviewRound = expertReviewRoundService.getById(shId, roundId);
        if (reviewRound == null) {
            throw new ValidateException("未找到评审轮次");
        }
        XhyProjectDeclarationResultTypeBo resultTypeBo = projectResultTypeService.findById(resultTypeId);
        if (resultTypeBo == null || !Objects.equals(resultTypeBo.getNodeId(), reviewRound.getNodeId())) {
            throw new ValidateException("未找到评审结果");
        }
        reviewRound.setResultTypeId(resultTypeId);
        reviewRound.setResultLabel(resultTypeBo.getName());
        expertReviewRoundService.update(reviewRound);
    }
}
