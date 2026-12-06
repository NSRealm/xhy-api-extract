package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.declare.dao.XhyDeclareVoteRecordRefDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectNodeVoteDao;
import com.declare.entity.bo.*;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.FinalVoteLaunchDto;
import com.declare.entity.dto.FinalVotePageRequest;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.dto.VoteHistoryItemDto;
import com.declare.entity.po.XhyDeclareVoteRecordRef;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.entity.po.XhyProjectDeclarationResultType;
import com.declare.entity.vo.ExpertSignVotePageVo;
import com.declare.entity.vo.FinalCommentVoteRowVo;
import com.declare.event.ElectionArchiveEvent;
import com.declare.mapper.XhyProjectDeclarationMapper;
import com.declare.service.*;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.ProjectElectionClient;
import com.shy.common.client.VoteClient;
import com.shy.common.client.VoteRosterClient;
import com.shy.common.dto.*;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.SequenceUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FinalCommentVoteServiceImpl implements FinalCommentVoteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FinalCommentVoteServiceImpl.class);
    private static final int MAX_LAUNCH_ROWS = 500;
    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Resource
    private VoteClient voteClient;
    @Resource
    private VoteRosterClient voteRosterClient;
    @Resource
    private ProcessClient processClient;
    @Resource
    private ProjectResultTypeService resultTypeService;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;
    @Resource
    private CommentHistoryService commentHistoryService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private XhyDeclareVoteRecordRefDao declareVoteRecordRefDao;
    /**
     * 发布域内事件（提交后异步副作用交给 DeclareAsyncListener 处理）
     */
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;
    @Resource
    private ProjectElectionClient projectElectionClient;
    @Resource
    private XhyProjectDeclarationMapper projectDeclarationMapper;

    @Override
    public ExpertSignVotePageVo votePage(FinalVotePageRequest request) {
        Long voteGroupIdForInfo = request.getVoteGroupId();
        List<XhyDeclareVoteRecordRef> recordRefList = declareVoteRecordRefDao.findByGroupId(request.getShId(), voteGroupIdForInfo);
        if (recordRefList.isEmpty()) {
            return new ExpertSignVotePageVo();
        }
        Map<Long, XhyDeclareVoteRecordRef> recordRefMap = recordRefList.stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getRecordId, e -> e, (a, b) -> a));
        RecordSearchDto searchDto = mergeSearch(new RecordSearchDto(), request.getShId(), request.getDeclareId(), request.getNodeId());
        searchDto.setRecordIds(recordRefList.stream().map(XhyDeclareVoteRecordRef::getRecordId).collect(Collectors.toList()));
        searchDto.setPage(request.getPage());
        searchDto.setSize(request.getSize());
        searchDto.checkSortField();
        XhyPage<XhyProjectDeclareRecordBo> recordPage;
        searchDto.setFinalNodeId(request.getNodeId());
        recordPage = projectDeclarationService.getRecordPage(searchDto);
        FinalCommentVoteInfoDto info = voteClient.finalCommentInfoByGroupId(request.getShId(), voteGroupIdForInfo);
        // 未传入 voteGroupId 时不自动查找表决分组，返回仅含申报基本字段的记录
        FinalCommentVoteGroupDto group = info.getGroup();
        // 需求 #6061：一次拉取该表决分组的全部投票人明细并按表决事项分组，
        // 供综评投票列表直接展示每个投票人的表决结果
        List<FinalCommentVoteUserDto> allVoteUsers = voteClient.finalCommentVoteUsers(request.getShId(), voteGroupIdForInfo);
        Map<Long, List<FinalCommentVoteUserDto>> voteUserMap = allVoteUsers.stream().collect(Collectors.groupingBy(FinalCommentVoteUserDto::getVoteId));
        Map<Long, FinalCommentVoteItemDto> voteByRecord = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(info.getVotes())) {
            List<Long> voteIds = info.getVotes().stream().map(FinalCommentVoteItemDto::getId).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, Long> voteIdToRecordId = Collections.emptyMap();
            if (CollUtil.isNotEmpty(voteIds)) {
                voteIdToRecordId = recordRefList.stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getVoteId, XhyDeclareVoteRecordRef::getRecordId, (a, b) -> a));
            }
            for (FinalCommentVoteItemDto v : info.getVotes()) {
                Long recordId = voteIdToRecordId.get(v.getId());
                if (recordId != null) {
                    voteByRecord.put(recordId, v);
                }
            }
        }
        Map<Long, String> roundResultMap = loadRoundResultNames(request.getShId(), request.getNodeId(), recordPage.getList());
        List<FinalCommentVoteRowVo> list = new ArrayList<>();
        for (XhyProjectDeclareRecordBo recordBo : recordPage.getList()) {
            FinalCommentVoteRowVo row = toRowVo(recordBo);
            String roundResult = roundResultMap.get(recordBo.getId());
            if (StrUtil.isNotBlank(roundResult)) {
                row.setDeclareResult(roundResult);
            }
            applyResultSnapshot(row, recordRefMap.get(recordBo.getId()));
            FinalCommentVoteItemDto voteItemDto = voteByRecord.get(recordBo.getId());
            row.fillVoteData(voteItemDto);
            // 需求 #6061：填充该事项的投票人明细（无记录时为空列表，前端显示占位符）
            row.setVoteUsers(voteUserMap.getOrDefault(row.getVoteId(), Collections.emptyList()));
            list.add(row);
        }
        ExpertSignVotePageVo pageVo = new ExpertSignVotePageVo();
        pageVo.setList(list);
        pageVo.setTotal(recordPage.getTotal());
        pageVo.setGroup(group);
        // 本次投票名单：任务执行人（含未投），不再取发起时选的分组；补充/移出即时反映到列
        try {
            VoteRosterInfoDto roster = voteRosterClient.info(request.getShId(), "EQUAL", voteGroupIdForInfo);
            if (roster != null && CollUtil.isNotEmpty(roster.getVoters())) {
                pageVo.setVoters(roster.getVoters().stream().map(u -> {
                    ProcessGroupUserDto voter = new ProcessGroupUserDto();
                    voter.setUserId(u.getUserId());
                    voter.setUsername(u.getUsername());
                    return voter;
                }).collect(Collectors.toList()));
            }
        } catch (Exception e) {
            // 名单查询失败不阻断列表，前端退化为无专家列展示
            log.warn("查询终评投票名单失败, voteGroupId={}", voteGroupIdForInfo, e);
        }
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long launch(FinalVoteLaunchDto dto) {
        AssertUtils.error(dto.getOrgId() == null || dto.getOrgId() <= 0, "请选择投票人分组");
        AssertUtils.error(projectDeclarationMapper.lockById(dto.getShId(), dto.getDeclareId()) == null, "申报发布不存在");
        List<XhyProjectDeclareRecordBo> allRecords = loadAllMatchedRecords(dto);
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(dto.getDeclareId());
        AssertUtils.error(declaration == null, "申报发布不存在");
        List<XhyProjectNodeVoteBo> differenceElections = nodeVoteDao.listProjectElections(dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId(), 0L, null).stream().filter(item -> Boolean.TRUE.equals(item.getActive())).collect(Collectors.toList());
        FinalCommentVoteLaunchReq req = new FinalCommentVoteLaunchReq();
        req.setShId(dto.getShId());
        req.setOrgId(dto.getOrgId() > Integer.MAX_VALUE ? null : dto.getOrgId().intValue());
        req.setUserGroupId(dto.getOrgId());
        req.setStartTime(dto.getStartTime());
        req.setEndTime(dto.getEndTime());
        req.setNoAbstain(dto.getNoAbstain());
        req.setHandSigned(dto.getHandSigned());
        req.setNeedVoteNote(dto.getNeedVoteNote());
        // 赞成数区间仅等额表决使用：差额选举走 projectElection，不落在表决分组上
        req.setPassLimitMin(dto.getPassLimitMin());
        req.setPassLimitMax(dto.getPassLimitMax());
        req.setGroupName(StrUtil.isNotBlank(dto.getGroupName()) ? dto.getGroupName() : buildGroupName(declaration.getTitle(), dto.getProcessNodeId(), dto.getShId()));
        List<FinalCommentVoteRecordDto> records = new ArrayList<>();
        for (XhyProjectDeclareRecordBo bo : allRecords) {
            FinalCommentVoteRecordDto record = new FinalCommentVoteRecordDto();
            record.setRecordId(bo.getId());
            record.setTitle(buildVoteTitle(bo));
            record.setResultTypeIdSnapshot(bo.getResultTypeId());
            record.setResultTypeNameSnapshot(bo.getDeclareResult());
            records.add(record);
        }
        req.setRecords(records);
        FinalCommentVoteGroupDto result = voteClient.finalCommentLaunch(req);
        AssertUtils.error(result == null || result.getId() == null, "发起表决失败");
        try {
            // 保存申报→表决分组关联
            XhyProjectNodeVoteBo nodeVote = new XhyProjectNodeVoteBo();
            nodeVote.setShId(dto.getShId());
            nodeVote.setDeclareId(dto.getDeclareId());
            nodeVote.setNodeId(dto.getProcessNodeId());
            nodeVote.setVoteGroupId(result.getId());
            nodeVote.setExpertGroupId(dto.getOrgId());
            nodeVote.setHistoryId(0L);
            nodeVote.setVoteType(1);
            nodeVote.setActive(true);
            nodeVote.setId(SequenceUtils.getLongSequence());
            nodeVoteDao.deactivate(dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId(), null);
            nodeVoteDao.save(nodeVote);
            declareVoteRecordRefDao.batchInsertFromCreatedVotes(dto.getShId(), result.getId(), result.getCreatedVotes());
            // 归档旧差额选举不可回滚，改为发布事件：由 DeclareAsyncListener 在本地事务提交后异步归档，
            // 既避免"本次发起失败却已归档旧选举"，也不让请求线程等待远端调用
            eventPublisher.publishEvent(new ElectionArchiveEvent(dto.getShId(), differenceElections.stream().map(XhyProjectNodeVoteBo::getElectionId).collect(Collectors.toList()), Collections.emptyList()));
        } catch (RuntimeException ex) {
            try {
                voteClient.finalCommentDelete(dto.getShId(), result.getId());
            } catch (RuntimeException ignored) {
            }
            // 保留原异常，清理由后续补偿重试。
            throw ex;
        }
        return result.getId();
    }

    @Override
    public String voteExport(FinalVotePageRequest request) {
        AssertUtils.error(request.getVoteGroupId() == null, "请选择表决历史后再导出");
        // 导出需取全量记录：强制全量分页，避免前端不传 page/size 时 votePage 内部构造分页对象触发 NPE，
        // 也避免只导出当前页部分数据（与 getRecordList 的全量做法保持一致）
        request.setPage(1);
        request.setSize(Integer.MAX_VALUE);
        ExpertSignVotePageVo signVotePageVo = votePage(request);
        if (signVotePageVo == null || signVotePageVo.getGroup() == null) {
            throw new BizException("暂无表决信息");
        }
        List<List<Object>> rows = new ArrayList<>();
        for (FinalCommentVoteRowVo bo : signVotePageVo.getList()) {
            List<Object> row = new ArrayList<>();
            row.add(bo.getDeclarer());
            row.add(StrUtil.blankToDefault(bo.getDeclareResultAfterEdit(), bo.getDeclareResult()));
            // 投票结果
            row.add(bo.getPassCount());
            row.add(bo.getRejectCount());
            row.add(bo.getDropCount());
            row.add(bo.voteStatusShow());
            rows.add(row);
        }
        // 构建表头
        List<String> headers = new ArrayList<>();
        headers.add("待评对象");
        headers.add("评审结果");
        headers.add("赞成");
        headers.add("反对");
        headers.add("弃权");
        headers.add("投票结果");
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(request.getDeclareId());
        String title = declaration != null ? declaration.getTitle() : "申报";
        List<List<String>> excelHeaders = headers.stream().map(Collections::singletonList).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(rows, title, excelHeaders, null);
        return cosClientUtils.uploadFile(bytes, request.getShId(), "投票评审结果", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void deleteHistory(Integer shId, Long voteGroupId) {
        AssertUtils.error(voteGroupId == null, "表决分组ID不能为空");
        // 1. 级联删除表决模块数据（分组、事项、投票人记录）
        voteClient.finalCommentDelete(shId, voteGroupId);
        // 2. 删除申报侧关联表
        declareVoteRecordRefDao.deleteByGroupId(shId, voteGroupId);
        // 3. 删除申报-节点-表决关联（按 voteGroupId 逻辑删除）
        nodeVoteDao.deleteByVoteGroupId(shId, voteGroupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean finishFinalComment(Integer shId, Long declareId, Long nodeId, Long projectTypeId, Long resultTypeId, String keyword, Long optUserId, String eventName, String fileUrl) {
        //获取当前节点信息
        ProcessNodeBo node = processClient.getNodeByNodeId(nodeId);
        AssertUtils.error(node == null, "当前节点不存在！");
        AssertUtils.error(!ProcessNodeTypeEnum.FINAL_COMMENT.getCode().equals(node.getType()), "节点类型错误！");
        //获取所有申报记录
        RecordSearchDto searchDto = new RecordSearchDto();
        searchDto.setShId(shId);
        searchDto.setDeclarationId(declareId);
        searchDto.setProjectTypeId(projectTypeId);
        searchDto.setResultTypeId(resultTypeId);
        searchDto.setSearchNodeId(nodeId);
        searchDto.setKeyword(keyword);
        List<XhyProjectDeclareRecordBo> recordList = projectDeclarationService.getRecordList(searchDto);
        List<Long> processIds = recordList.stream().map(XhyProjectDeclareRecordBo::getProcessId).collect(Collectors.toList());
        //获取相关的所有流程id
        if (CollUtil.isEmpty(processIds)) {
            return true;
        }
        //终评节点 生成评审历史记录
        List<Long> recordIds = recordList.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        XhyCommentHistoryBo commentHistoryBo = new XhyCommentHistoryBo();
        commentHistoryBo.setShId(shId);
        commentHistoryBo.setDeclarationId(declareId);
        commentHistoryBo.setNodeId(nodeId);
        commentHistoryBo.setEventName(eventName);
        commentHistoryBo.setFileUrl(fileUrl);
        commentHistoryBo.setRecordIds(recordIds);
        commentHistoryService.save(commentHistoryBo);
        // 管理表决到历史
        List<XhyProjectNodeVoteBo> nodeVotes = nodeVoteDao.getLatestByDeclareIdAndNodeId(shId, declareId, nodeId, 0L);
        nodeVotes.forEach(e -> {
            e.setActive(false);
            e.setHistoryId(commentHistoryBo.getId());
        });
        nodeVoteDao.batchUpdate(nodeVotes);
        List<XhyProjectNodeVoteBo> electionVotes = nodeVoteDao.listProjectElections(shId, declareId, nodeId, 0L, null);
        for (XhyProjectNodeVoteBo electionVote : electionVotes) {
            if (Boolean.TRUE.equals(electionVote.getActive())) {
                projectElectionClient.archive(shId, electionVote.getElectionId());
            }
            electionVote.setActive(false);
            electionVote.setHistoryId(commentHistoryBo.getId());
        }
        nodeVoteDao.batchUpdate(electionVotes);
        //调用流程服务 将这批节点流转到下一个通过节点
        return processClient.batchAudit(shId, processIds, nodeId, optUserId, 1);
    }

    @Override
    public List<VoteHistoryItemDto> voteHistoryList(Integer shId, Long declareId, Long nodeId, Long historyId) {
        List<XhyProjectNodeVoteBo> nodeVotes = nodeVoteDao.listByDeclareIdAndNodeId(shId, declareId, nodeId, historyId);
        if (CollUtil.isEmpty(nodeVotes)) {
            return Collections.emptyList();
        }
        // 批量解析表决人分组名称
        List<Long> voterGroupIds = nodeVotes.stream().map(XhyProjectNodeVoteBo::getExpertGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> groupNameMap = CollUtil.isNotEmpty(voterGroupIds) ? resolveGroupNames(shId, voterGroupIds) : Collections.emptyMap();
        // 批量查询表决分组信息
        List<Long> voteGroupIds = nodeVotes.stream().map(XhyProjectNodeVoteBo::getVoteGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, FinalCommentVoteInfoDto> infoMap = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(voteGroupIds)) {
            try {
                List<FinalCommentVoteInfoDto> infos = voteClient.finalCommentGroupInfos(shId, voteGroupIds);
                if (CollUtil.isNotEmpty(infos)) {
                    for (FinalCommentVoteInfoDto info : infos) {
                        if (info != null && info.getGroup() != null) {
                            infoMap.put(info.getGroup().getId(), info);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("批量查询表决分组失败", e);
            }
        }
        List<VoteHistoryItemDto> result = new ArrayList<>();
        for (XhyProjectNodeVoteBo nv : nodeVotes) {
            if (nv.getVoteGroupId() == null) {
                continue;
            }
            FinalCommentVoteInfoDto info = infoMap.get(nv.getVoteGroupId());
            if (info == null || info.getGroup() == null) {
                continue;
            }
            FinalCommentVoteGroupDto g = info.getGroup();
            VoteHistoryItemDto item = new VoteHistoryItemDto();
            item.setVoteGroupId(g.getId());
            item.setGroupName(g.getGroupName());
            item.setCreateTime(g.getCreateTime());
            item.setStartTime(g.getStartTime());
            item.setEndTime(g.getEndTime());
            item.setVoteItemCount(info.getVotes() != null ? info.getVotes().size() : 0);
            item.setVoterGroupName(groupNameMap.getOrDefault(nv.getExpertGroupId(), ""));
            item.setStatusText(g.getEndTime() != null && g.getEndTime().after(new Date()) ? "进行中" : "已结束");
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> getVoteRecordDetailInfo(Integer shId, Long voteId, Long groupId) {
        XhyDeclareVoteRecordRef ref = declareVoteRecordRefDao.findByVoteIdAndGroupId(shId, voteId, groupId);
        AssertUtils.error(ref == null, "未找到对应的申报记录");
        Map<String, Object> data = new HashMap<>();
        data.put("recordId", ref.getRecordId());
        return data;
    }

    @Override
    public List<FinalCommentVoteRowVo> finalVotePageByGroup(Integer shId, Long groupId) {
        XhyProjectNodeVoteBo nodeVote = nodeVoteDao.getByVoteGroupId(shId, groupId);
        if (nodeVote == null) {
            return Collections.emptyList();
        }
        List<XhyDeclareVoteRecordRef> recordRefList = declareVoteRecordRefDao.findByGroupId(shId, groupId);
        if (recordRefList.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> recordIds = recordRefList.stream().map(XhyDeclareVoteRecordRef::getRecordId).collect(Collectors.toList());
        Map<Long, XhyDeclareVoteRecordRef> recordRefMap = recordRefList.stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getRecordId, e -> e, (a, b) -> a));
        Map<Long, Long> recordVoteMap = recordRefList.stream().collect(Collectors.toMap(XhyDeclareVoteRecordRef::getRecordId, XhyDeclareVoteRecordRef::getVoteId));
        ProcessNodeBo nodeBo = processClient.getNodeByNodeId(nodeVote.getNodeId());
        List<XhyProjectDeclarationResultTypeBo> resultTypeBoList = resultTypeService.getByDeclarationId(shId, nodeVote.getDeclareId(), nodeVote.getNodeId());
        Map<Long, String> resultMap = resultTypeBoList.stream().collect(Collectors.toMap(XhyProjectDeclarationResultType::getId, XhyProjectDeclarationResultType::getName));
        if (Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.FINAL_COMMENT.getCode())) {
            Map<Long, XhyProjectDeclarationResultTypeBo> resultTypeBoMap = resultTypeService.getRelResultType(recordIds, nodeVote.getNodeId());
            return recordIds.stream().map(e -> {
                FinalCommentVoteRowVo rowVo = new FinalCommentVoteRowVo();
                rowVo.setRecordId(e);
                rowVo.setVoteId(recordVoteMap.get(e));
                rowVo.setDeclareResult(resultTypeBoMap.getOrDefault(e, new XhyProjectDeclarationResultTypeBo()).getName());
                applyResultSnapshot(rowVo, recordRefMap.get(e));
                return rowVo;
            }).collect(Collectors.toList());
        } else {
            List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIds(shId, recordIds);
            return roundBoList.stream().map(e -> {
                FinalCommentVoteRowVo rowVo = new FinalCommentVoteRowVo();
                rowVo.setRecordId(e.getRecordId());
                rowVo.setVoteId(recordVoteMap.get(e.getRecordId()));
                rowVo.setDeclareResult(resultMap.get(e.getResultTypeId()));
                applyResultSnapshot(rowVo, recordRefMap.get(e.getRecordId()));
                return rowVo;
            }).collect(Collectors.toList());
        }
    }

    private List<XhyProjectDeclareRecordBo> loadAllMatchedRecords(FinalVoteLaunchDto dto) {
        RecordSearchDto raw = dto.getRecordQuery();
        RecordSearchDto q = mergeSearch(raw == null ? new RecordSearchDto() : raw, dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId());
        q.setPage(1);
        q.setSize(MAX_LAUNCH_ROWS);
        q.checkSortField();
        XhyPage<XhyProjectDeclareRecordBo> page = projectDeclarationService.getRecordPage(q);
        long totalRow = page.getTotal();
        AssertUtils.error(totalRow > MAX_LAUNCH_ROWS, "当前筛选下单次发起表决至多支持 " + MAX_LAUNCH_ROWS + " 条申报，请收窄筛选后再试");
        List<XhyProjectDeclareRecordBo> list = page.getList();
        AssertUtils.error(CollUtil.isEmpty(list), "当前筛选下无可用申报记录，无法发起表决");
        sortRecordsByResultTypeOrder(list, dto.getShId(), dto.getDeclareId(), dto.getProcessNodeId());
        return list;
    }

    private void sortRecordsByResultTypeOrder(List<XhyProjectDeclareRecordBo> records, Integer shId, Long declareId, Long nodeId) {
        List<XhyProjectDeclarationResultTypeBo> resultTypes = resultTypeService.getByDeclarationId(shId, declareId, nodeId);
        resultTypes.sort(Comparator.comparing(XhyProjectDeclarationResultTypeBo::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder())).thenComparing(XhyProjectDeclarationResultTypeBo::getId, Comparator.nullsLast(Comparator.naturalOrder())));
        Map<Long, Integer> resultTypeOrder = new HashMap<>();
        for (XhyProjectDeclarationResultTypeBo resultType : resultTypes) {
            resultTypeOrder.put(resultType.getId(), resultTypeOrder.size());
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        Map<Long, XhyProjectDeclarationResultTypeBo> recordResultTypes = resultTypeService.getRelResultType(recordIds, nodeId);
        for (XhyProjectDeclareRecordBo record : records) {
            XhyProjectDeclarationResultTypeBo resultType = recordResultTypes.get(record.getId());
            record.setResultTypeId(resultType == null ? null : resultType.getId());
            record.setDeclareResult(resultType == null ? null : resultType.getName());
        }
        // MMS 按表决事项 sort_order 展示，因此在发起时固化评审结果的配置顺序。
        records.sort(Comparator.comparingInt(record -> {
            XhyProjectDeclarationResultTypeBo resultType = recordResultTypes.get(record.getId());
            return resultType == null ? Integer.MAX_VALUE : resultTypeOrder.getOrDefault(resultType.getId(), Integer.MAX_VALUE);
        }));
    }

    private RecordSearchDto mergeSearch(RecordSearchDto src, Integer shId, Long declareId, Long nodeId) {
        RecordSearchDto searchDto = src == null ? new RecordSearchDto() : src;
        searchDto.setShId(shId);
        searchDto.setDeclarationId(declareId);
        searchDto.setFinalNodeId(nodeId);
        return searchDto;
    }

    private String buildGroupName(String declareTitle, Long processNodeId, Integer shId) {
        String titlePart = StrUtil.emptyToDefault(declareTitle, "申报");
        ProcessNodeBo node = processClient.getNodeByNodeId(processNodeId);
        AssertUtils.error(node == null, "流程节点不存在");
        if (node.getShId() != null && shId != null) {
            AssertUtils.error(!Objects.equals(node.getShId(), shId), "流程节点与申报不匹配");
        }
        String nodeName = StrUtil.blankToDefault(node.getName(), "议事表决");
        return truncate(titlePart + " - " + nodeName, 200);
    }

    private String buildVoteTitle(XhyProjectDeclareRecordBo recordBo) {
        return truncate(recordBo.resolveVoteTargetName(), 500);
    }

    /**
     * 批量解析表决人分组名称：通过 expertGroupId（专家组ID 或 用户组ID）查名称
     */
    private Map<Long, String> resolveGroupNames(Integer shId, List<Long> groupIds) {
        try {
            return processClient.getGroupNames(shId, groupIds);
        } catch (Exception e) {
            log.warn("批量解析表决人分组名称失败 groupIds={}", groupIds, e);
            return Collections.emptyMap();
        }
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) {
            return "";
        }
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }

    private FinalCommentVoteRowVo toRowVo(XhyProjectDeclareRecordBo recordBo) {
        FinalCommentVoteRowVo vo = new FinalCommentVoteRowVo();
        vo.setRecordId(recordBo.getId());
        vo.setProjectName(recordBo.getProjectName());
        vo.setDeclarer(recordBo.resolveVoteTargetName());
        vo.setDeclareResult(recordBo.getDeclareResult());
        return vo;
    }

    private void applyResultSnapshot(FinalCommentVoteRowVo row, XhyDeclareVoteRecordRef ref) {
        if (ref == null) {
            return;
        }
        row.applyResultSnapshot(ref.getResultTypeNameSnapshot(), ref.getResultModified());
    }

    private Map<Long, String> loadRoundResultNames(Integer shId, Long nodeId, List<XhyProjectDeclareRecordBo> records) {
        if (nodeId == null || CollUtil.isEmpty(records)) {
            return Collections.emptyMap();
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (recordIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyExpertReviewRoundBo> rounds = expertReviewRoundService.getByRecordIds(shId, recordIds).stream().filter(round -> Objects.equals(nodeId, round.getNodeId()) && !Boolean.TRUE.equals(round.getDeleted())).collect(Collectors.toList());
        if (rounds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> resultTypeIds = rounds.stream().map(XhyExpertReviewRound::getResultTypeId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> resultNames = resultTypeService.getByIds(resultTypeIds);
        return rounds.stream().filter(round -> round.getRecordId() != null && StrUtil.isNotBlank(resultNames.get(round.getResultTypeId()))).collect(Collectors.toMap(XhyExpertReviewRound::getRecordId, round -> resultNames.get(round.getResultTypeId()), (a, b) -> a));
    }
}
