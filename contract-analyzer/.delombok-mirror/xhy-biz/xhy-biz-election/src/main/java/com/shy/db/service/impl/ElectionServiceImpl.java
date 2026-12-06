package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.dto.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.dao.*;
import com.shy.db.dto.ElectionCommitDto;
import com.shy.db.dto.ElectionDto;
import com.shy.db.dto.ElectionUserDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ElectionService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.TaskService;
import com.shy.db.service.support.VoteNoticeSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ElectionResultVo;
import com.shy.db.vo.ElectionVo;
import com.shy.db.vo.IdNameVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ElectionServiceImpl implements ElectionService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyElectionMapper electionMapper;
    @Resource
    private XhyElectionUserMapper electionUserMapper;
    @Resource
    private XhyElectionSubjectMapper electionSubjectMapper;
    @Resource
    private XhyElectionOptionsMapper electionOptionsMapper;
    @Resource
    private XhyElectionAnswerMapper electionAnswerMapper;
    @Resource
    private XhyElectionCommitRecordMapper electionCommitRecordMapper;
    @Resource
    private ChamberService chamberService;
    @Resource
    private WxQrCodeUtil wxQrCodeUtil;
    @Resource
    private SubscribeTemplateService subscribeTemplateService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private TaskService taskService;
    @Resource
    private VoteNoticeSupport voteNoticeSupport;
    /**
     * 编程式事务：create/copy 里"微信生成小程序码"是外部调用，必须在事务之外；
     * 本地写用本模板显式开短事务（见 docs/design/2026-09-28-回执消息发送事务边界治理.md §13）
     */
    @Resource
    private TransactionTemplate transactionTemplate;


    @Override
    public void create(ElectionDto electionDto) {
        Integer shId = electionDto.getShId();
        XhyElection election = electionDto.getElection();
        Long electionId = SequenceUtils.getLongSequence();
        election.setId(electionId);
        election.setShId(shId);

        // 事务外：先生成小程序码（微信接口是外部调用，放在事务里会把保存事务拖住 —— 2026-09-24 线上现场）
        // 失败只留空码、不影响创建（2026-09-28 与需求方确认：码失败继续、不回滚）
        election.setQrCode(genQrCodeQuietly(shId, electionId));

        // 短事务：只包本地写（评审人 / 选项 / 评审对象 / 选举本身），不含任何外部调用
        transactionTemplate.executeWithoutResult(status -> {
            //保存评审人
            if(CollUtil.isNotEmpty(electionDto.getUserIds())){
                List<XhyElectionUser> electionUsers = electionDto.getUserIds().stream().map(e -> {
                    XhyElectionUser electionUser = new XhyElectionUser();
                    electionUser.setId(SequenceUtils.getLongSequence());
                    electionUser.setElectionId(electionId);
                    electionUser.setUserId(e);
                    electionUser.setShId(shId);
                    return electionUser;
                }).collect(Collectors.toList());
                electionUserMapper.batchInsertSelectiveWithoutGeneratedKeys(electionUsers);
            }

            //保存选项
            if(CollUtil.isNotEmpty(electionDto.getOptions())){
                AtomicInteger sort = new AtomicInteger();
                electionDto.getOptions().forEach(e -> {
                    sort.getAndIncrement();
                    e.setShId(shId);
                    e.setElectionId(electionId);
                    e.setSortOrder(sort.get());
                    e.setId(SequenceUtils.getLongSequence());
                });
                electionOptionsMapper.batchInsertSelectiveWithoutGeneratedKeys(electionDto.getOptions());
            }

            //保存评审对象
            if(CollUtil.isNotEmpty(electionDto.getSubjects())){
                List<XhyElectionSubject> electionSubjects = electionDto.getSubjects().stream().map(e -> {
                    XhyElectionSubject electionSubject = new XhyElectionSubject();
                    electionSubject.setId(SequenceUtils.getLongSequence());
                    electionSubject.setElectionId(electionId);
                    electionSubject.setSubjectName(e.getSubjectName());
                    electionSubject.setSubjectDesc(e.getSubjectDesc());
                    electionSubject.setShId(shId);
                    return electionSubject;
                }).collect(Collectors.toList());
                electionSubjectMapper.batchInsertSelectiveWithoutGeneratedKeys(electionSubjects);
            }

            electionMapper.insertSelective(election);
        });
    }

    /**
     * 事务外生成选举小程序码：微信接口是外部调用，慢/失败都不该占着数据库事务；
     * 失败只记日志并返回空串，由用户后续编辑选举时补生成（2026-09-28 口径：码失败不回滚业务）。
     */
    private String genQrCodeQuietly(Integer shId, Long electionId) {
        try {
            TkChamber chamber = chamberService.findById(shId);
            if (chamber == null) {
                logger.error("生成选举小程序码跳过：未找到协会信息，shId={}", shId);
                return "";
            }
            String path = SystemMessageTypeEnum.ELECTION_NOTICE.getPagePath().substring(1) + electionId;
            return wxQrCodeUtil.getWxaCode(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), false);
        } catch (Exception e) {
            logger.error("生成选举小程序码失败，shId={}，electionId={}", shId, electionId, e);
            return "";
        }
    }

    public XhyElectionUser findByUserId(Integer shId, Long electionId, Long userId){
        ZPExample example = new ZPExample(XhyElectionUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
                .andEqualTo("userId", userId).andEqualTo("deleted", false);
        return electionUserMapper.selectByExampleLimitOne(example);
    }

    public List<XhyElectionUser> findByUserIds(Integer shId, Long electionId, List<Long> userIds){
        ZPExample example = new ZPExample(XhyElectionUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
                .andIn("userId", userIds).andEqualTo("deleted", false);
        return electionUserMapper.selectByExample(example);
    }

    public XhyElectionCommitRecord findRecordByUserId(Integer shId, Long electionId, Long userId){
        ZPExample example = new ZPExample(XhyElectionCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
                .andEqualTo("userId", userId).andEqualTo("deleted", false);
        return electionCommitRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyElection getElectionByIdAndShId(Long electionId, Integer shId) {
        if (electionId == null || shId == null) {
            return null;
        }
        XhyElection election = electionMapper.selectByPrimaryKeyWithTenant(electionId, shId);
        // 已逻辑删除的选举不再允许详情/复制/删除/审核等操作
        if (election == null || Boolean.TRUE.equals(election.getDeleted())) {
            return null;
        }
        return election;
    }

    private void assertElection(Integer shId, Long electionId) {
        AssertUtils.error(getElectionByIdAndShId(electionId, shId) == null, "选举不存在！");
    }

    @Override
    public XhyElectionUser saveElectionUser(XhyElectionUser electionUser) {
        assertElection(electionUser.getShId(), electionUser.getElectionId());
        XhyElectionUser user = findByUserId(electionUser.getShId(), electionUser.getElectionId(), electionUser.getUserId());
        AssertUtils.error(user != null , "用户已存在");
        electionUser.setId(SequenceUtils.getLongSequence());
        electionUserMapper.insertSelective(electionUser);
        return electionUser;
    }

    public XhyElectionOptions findLast(Integer shId, Long electionId){
        ZPExample example = new ZPExample(XhyElectionOptions.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order desc ");
        return electionOptionsMapper.selectByExampleLimitOne(example);
    }

    public List<XhyElectionOptions> findOptions(Integer shId, Long electionId){
        ZPExample example = new ZPExample(XhyElectionOptions.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order asc ");
        return electionOptionsMapper.selectByExample(example);
    }

    public List<XhyElectionAnswer> findAnswers(Integer shId, Long electionId){
        ZPExample example = new ZPExample(XhyElectionAnswer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
        return electionAnswerMapper.selectByExample(example);
    }

    public List<XhyElectionSubject> findSubjects(Integer shId, Long electionId){
        ZPExample example = new ZPExample(XhyElectionSubject.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
        return electionSubjectMapper.selectByExample(example);
    }

    public List<XhyElectionUser> findUsers(Integer shId, Long electionId){
        return electionUserMapper.findUsers(shId, electionId);
    }

    @Override
    public XhyElectionOptions saveElectionOptions(XhyElectionOptions electionOptions) {
        assertElection(electionOptions.getShId(), electionOptions.getElectionId());
        if(electionOptions.getId() == null){
            AssertUtils.error(electionOptions.getName() == null , "name不能为空");

            electionOptions.setId(SequenceUtils.getLongSequence());
            XhyElectionOptions options = findLast(electionOptions.getShId(), electionOptions.getElectionId());
            electionOptions.setSortOrder(options == null ? 1 : options.getSortOrder() + 1);
            electionOptionsMapper.insertSelective(electionOptions);
        }else{
            AssertUtils.error(electionOptionsMapper.selectByPrimaryKeyWithTenant(electionOptions.getId(), electionOptions.getShId()) == null,
                    "选票类型不存在！");
            electionOptionsMapper.updateByPrimaryKeySelective(electionOptions);
        }
        return electionOptions;
    }

    @Override
    public XhyElectionSubject saveElectionSubject(XhyElectionSubject electionSubject) {
        assertElection(electionSubject.getShId(), electionSubject.getElectionId());
        if(electionSubject.getId() == null){
            electionSubject.setId(SequenceUtils.getLongSequence());
            electionSubjectMapper.insertSelective(electionSubject);
        }else{
            AssertUtils.error(electionSubjectMapper.selectByPrimaryKeyWithTenant(electionSubject.getId(), electionSubject.getShId()) == null,
                    "候选对象不存在！");
            electionSubjectMapper.updateByPrimaryKeySelective(electionSubject);
        }
        return electionSubject;
    }

    @Override
    public void deleteElectionUser(Long id, Integer shId) {
        AssertUtils.error(electionUserMapper.selectByPrimaryKeyWithTenant(id, shId) == null, "选举用户不存在！");
        electionUserMapper.logicDeleteById(id);
    }

    @Override
    public void deleteElectionOptions(Long id, Integer shId) {
        AssertUtils.error(electionOptionsMapper.selectByPrimaryKeyWithTenant(id, shId) == null, "选票类型不存在！");
        electionOptionsMapper.logicDeleteById(id);
    }

    @Override
    public void deleteElectionSubject(Long id, Integer shId) {
        AssertUtils.error(electionSubjectMapper.selectByPrimaryKeyWithTenant(id, shId) == null, "候选对象不存在！");
        electionSubjectMapper.logicDeleteById(id);
    }

    @Override
    public ElectionVo getDetail(Long electionId, Long recordId) {
        return buildDetail(electionMapper.selectByPrimaryKey(electionId), recordId);
    }

    @Override
    public ElectionVo getDetail(Long electionId, Long recordId, Integer shId) {
        XhyElection election = getElectionByIdAndShId(electionId, shId);
        AssertUtils.error(election == null, "选举不存在！");
        return buildDetail(election, recordId);
    }

    private ElectionVo buildDetail(XhyElection election, Long recordId) {
        AssertUtils.error(election == null, "选举不存在！");
        Long electionId = election.getId();
        List<XhyElectionOptions> options =  findOptions(election.getShId(), electionId);
        List<XhyElectionSubject> subjects = findSubjects(election.getShId(), electionId);
        List<XhyElectionUser> users = findUsers(election.getShId(), electionId);

        if(recordId != null){
            //查询提交答案
            List<XhyElectionAnswer> answers = findByRecordId(election.getShId(), electionId, recordId);
            Map<Long, Long> answerMap = answers.stream().collect(Collectors.toMap(XhyElectionAnswer::getSubjectId, XhyElectionAnswer::getOptionId, (a,b) -> a));
            if(CollUtil.isNotEmpty(answers)){
                subjects.forEach(e -> e.setAnswerId(answerMap.get(e.getId())));
            }
        }

        ElectionVo vo = new ElectionVo();
        vo.setElection(election);
        vo.setElectionOptions(options);
        vo.setElectionSubjects(subjects);
        vo.setUserIds(users.stream().map(XhyElectionUser::getUserId).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void commit(ElectionCommitDto commitDto) {
        AssertUtils.error(CollUtil.isEmpty(commitDto.getAnswerList()), "参数错误");

        //校验提交时间
        XhyElection election = electionMapper.selectByPrimaryKey(commitDto.getElectionId());
        AssertUtils.error(election.getStartTime() != null && election.getStartTime().after(new Date()), "选举还未开始");
        AssertUtils.error(election.getEndTime() != null && election.getEndTime().before(new Date()), "选举已结束");
        AssertUtils.error(election.getHandSigned() && CommonUtil.isBlank(commitDto.getHandSignUrl()), "请提交签名图片");

        //校验提交人是否有效
        XhyElectionUser electionUser = findByUserId(commitDto.getShId(), commitDto.getElectionId(), commitDto.getUserId());
        if(electionUser == null){
            //是否为不限制人员的投票
            if(election.getIsLimitUser()){
                throw new ValidateException("没有提交权限!");
            }else{
                //不限制人员则添加该人员入库
                electionUser = new XhyElectionUser();
                electionUser.setId(SequenceUtils.getLongSequence());
                electionUser.setUserId(commitDto.getUserId());
                electionUser.setShId(commitDto.getShId());
                electionUser.setElectionId(commitDto.getElectionId());
                electionUserMapper.insertSelective(electionUser);
            }
        }

        //校验提交人是否已经投票
        XhyElectionCommitRecord electionCommitRecord = findRecordByUserId(commitDto.getShId(), commitDto.getElectionId(), commitDto.getUserId());
        AssertUtils.error(electionCommitRecord != null , "您已经提交，请勿重复提交");

        List<XhyElectionOptions> options =  findOptions(commitDto.getShId(), commitDto.getElectionId());

        //校验选票信息
        if(CollUtil.isNotEmpty(options)){
            for(XhyElectionOptions optionItem : options){
                if(optionItem.getElectionNum() != null){
                    long count = commitDto.getAnswerList().stream().filter(e -> Objects.equals(e.getOptionId(), optionItem.getId())).count();
                    AssertUtils.error(optionItem.getElectionNum() != count, String.format("%s只能选择%s个", optionItem.getName(), optionItem.getElectionNum()));
                }
            }
        }

        //保存提交信息
        XhyElectionCommitRecord record = new XhyElectionCommitRecord();
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(commitDto.getShId());
        record.setElectionId(commitDto.getElectionId());
        record.setUserId(commitDto.getUserId());
        record.setHandSignUrl(commitDto.getHandSignUrl());
        electionCommitRecordMapper.insertSelective(record);

        commitDto.getAnswerList().forEach(e -> {
            e.setRecordId(record.getId());
            e.setElectionId(commitDto.getElectionId());
            e.setShId(commitDto.getShId());
            e.setUserId(commitDto.getUserId());
            e.setId(SequenceUtils.getLongSequence());
        });
        electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(commitDto.getAnswerList());

    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyElection.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.orderBy("createTime").desc();

        PageHelper.startPage(page, size);
        List<XhyElection> list = electionMapper.selectByExample(example);

        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public void copy(Long electionId, Integer shId) {
        XhyElection election = getElectionByIdAndShId(electionId, shId);
        AssertUtils.error(election == null, "选举不存在！");
        Long newElectionId = SequenceUtils.getLongSequence();
        Date now = new Date();
        election.setId(newElectionId);

        // 事务外：先生成小程序码（同 create：微信接口是外部调用，不进事务；失败只留空码）
        election.setQrCode(genQrCodeQuietly(election.getShId(), newElectionId));
        election.setCreateTime(now);
        election.setUpdateTime(now);

        // 短事务：只包本地写（选举本身 + 选项/评审对象/评审人复制）
        transactionTemplate.executeWithoutResult(status -> {
            electionMapper.insertSelective(election);

            List<XhyElectionOptions> options =  findOptions(election.getShId(), electionId);
            options.forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setElectionId(newElectionId);
                e.setCreateTime(now);
                e.setUpdateTime(now);
            });
            if(CollUtil.isNotEmpty(options)){
                electionOptionsMapper.batchInsertSelectiveWithoutGeneratedKeys(options);
            }

            List<XhyElectionSubject> subjects = findSubjects(election.getShId(), electionId);
            subjects.forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setElectionId(newElectionId);
                e.setCreateTime(now);
                e.setUpdateTime(now);
            });
            if(CollUtil.isNotEmpty(subjects)){
                electionSubjectMapper.batchInsertSelectiveWithoutGeneratedKeys(subjects);
            }

            List<XhyElectionUser> users = findUsers(election.getShId(), electionId);
            users.forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setElectionId(newElectionId);
                e.setCreateTime(now);
                e.setUpdateTime(now);
            });
            if(CollUtil.isNotEmpty(users)){
                electionUserMapper.batchInsertSelectiveWithoutGeneratedKeys(users);
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long electionId, Integer shId) {
        XhyElection election = getElectionByIdAndShId(electionId, shId);
        AssertUtils.error(election == null, "选举不存在！");
        electionMapper.logicDeleteById(electionId);
        electionOptionsMapper.deleteByElectionId(electionId);
        electionUserMapper.deleteByElectionId(electionId);
        electionSubjectMapper.deleteByElectionId(electionId);
    }

    @Override
    public ElectionResultVo result(Integer shId, Long id) {
        assertElection(shId, id);
        List<XhyElectionOptions> options =  findOptions(shId, id);
        List<XhyElectionSubject> subjects = findSubjects(shId, id);
        List<XhyElectionUser> users = findUsers(shId, id);
        List<XhyElectionAnswer> answers = findAnswers(shId, id);
        Map<Long, XhyElectionOptions> optionsMap = options.stream().collect(Collectors.toMap(XhyElectionOptions::getId, e -> e));

        ElectionResultVo resultVo = new ElectionResultVo();
        List<IdNameVo> optionVos = options.stream().map(e -> {
            IdNameVo idNameVo = new IdNameVo();
            idNameVo.setId(e.getId().toString());
            idNameVo.setName(e.getName());
            return idNameVo;
        }).collect(Collectors.toList());

        List<IdNameVo> subjectVos = subjects.stream().map(e -> {
            IdNameVo idNameVo = new IdNameVo();
            idNameVo.setId(e.getId().toString());
            idNameVo.setName(e.getSubjectName());
            return idNameVo;
        }).collect(Collectors.toList());
        resultVo.setElectionSubjects(subjectVos);

        List<IdNameVo> userVos = users.stream().map(e -> {
            IdNameVo idNameVo = new IdNameVo();
            idNameVo.setId(e.getUserId().toString());
            idNameVo.setName(e.getUsername());
            return idNameVo;
        }).collect(Collectors.toList());
        resultVo.setElectionUsers(userVos);

        Map<String, IdNameVo> userSubjectMap = answers.stream().collect(Collectors.toMap(XhyElectionAnswer::getSubjectUser
                , e -> new IdNameVo(e.getOptionId().toString(), optionsMap.getOrDefault(e.getOptionId(), new XhyElectionOptions()).getName())));
        resultVo.setUserSubjectMap(userSubjectMap);

        Map<String, List<XhyElectionAnswer>> optionSubjectGroup = answers.stream().collect(Collectors.groupingBy(XhyElectionAnswer::getSubjectOption));
        Map<String, Integer> optionSubjectMap = new HashMap<>();
        for(String key : optionSubjectGroup.keySet()){
            optionSubjectMap.put(key, optionSubjectGroup.get(key).size());
        }

        //处理类似二等奖以上的数据
        List<Long> optionIds = new ArrayList<>();
        for(int i = 0 ; i < options.size() ; i++){
            optionIds.add(options.get(i).getId());
            if(i > 0){
                IdNameVo idNameVo = new IdNameVo();
                idNameVo.setName(options.get(i).getName() + "以上");
                idNameVo.setId(options.get(i).getId() + "+");
                optionVos.add(idNameVo);

                for(XhyElectionSubject subject : subjects){
                    long count = answers.stream().filter(e -> Objects.equals(e.getSubjectId(), subject.getId()) && optionIds.contains(e.getOptionId())).count();
                    optionSubjectMap.put(subject.getId() + "_" + idNameVo.getId(), (int) count);
                }
            }
        }
        resultVo.setOptionSubjectMap(optionSubjectMap);

        resultVo.setElectionOptions(optionVos);

        return resultVo;
    }

    @Override
    public void saveElectionUsers(ElectionUserDto electionUserDto) {
        Integer shId = electionUserDto.getShId();
        Long electionId = electionUserDto.getElectionId();
        assertElection(shId, electionId);
        List<Long> userIds = electionUserDto.getUserIds().stream().distinct().collect(Collectors.toList());
        List<XhyElectionUser> electionUsers = findByUserIds(shId, electionId, userIds);
        List<Long> existUserIds = electionUsers.stream().map(XhyElectionUser::getUserId).collect(Collectors.toList());

        //找出删除的userId
        List<XhyElectionUser> deleteUsers = electionUsers.stream().filter(e -> !userIds.contains(e.getUserId())).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(deleteUsers)){
            electionUserMapper.batchUpdateSelective(deleteUsers);
        }

        List<XhyElectionUser> addUsers = userIds.stream().filter(e -> !existUserIds.contains(e)).map(e -> {
            XhyElectionUser electionUser = new XhyElectionUser();
            electionUser.setId(SequenceUtils.getLongSequence());
            electionUser.setShId(shId);
            electionUser.setUserId(e);
            electionUser.setElectionId(electionId);
            return electionUser;
        }).collect(Collectors.toList());

        if(CollUtil.isNotEmpty(addUsers)){
            electionUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addUsers);
        }
    }

    @Override
    public void saveElection(XhyElection election) {
        if(election.getId() == null){
            AssertUtils.error(election.getShId() == null, "shId不能为空");
            election.setId(SequenceUtils.getLongSequence());
            electionMapper.insertSelective(election);
        }else{
            AssertUtils.error(getElectionByIdAndShId(election.getId(), election.getShId()) == null, "选举不存在！");
            electionMapper.updateByPrimaryKeySelective(election);
        }
    }

    @Override
    public Map<String, Object> recordList(Integer shId, Long electionId, Long userId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyElectionCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("userId", userId)
                .andEqualTo("deleted", false);

        PageHelper.startPage(page, size);
        List<XhyElectionCommitRecord> list = electionCommitRecordMapper.selectByExample(example);

        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public void sendMessage(Integer shId, Long electionId) {
        assertElection(shId, electionId);
        List<XhyElectionUser> users = findUsers(shId, electionId);
        AssertUtils.error(CollUtil.isEmpty(users), "请设置投票人");

        SystemMessageTypeEnum messageType = SystemMessageTypeEnum.ELECTION_NOTICE;
        // 逐人 push 每调用一次就往异步池投一个任务（投票人上千时就是上千个任务，默认池队列只有 500，尾部会被拒绝）；
        // 改为组装消息后分批交给 batchPush：任务数降为「人数 / 每批」，批内由同一个任务串行发送。
        for (List<XhyElectionUser> batch : CollUtil.split(users, Constants.NOTICE_BATCH_SIZE)) {
            List<XhyUserMessage> messageList = batch.stream().map(user -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(shId);
                message.setUserId(user.getUserId());
                message.setType(messageType.getType());
                message.setTitle(messageType.getTitle());
                message.setLinkId(electionId);
                return message;
            }).collect(Collectors.toList());
            subscribeTemplateService.batchPush(shId, messageType.getType(), messageList,
                    ReceiptSendTypeEnum.ALL.getId(), null, null, SmsSendSourceEnum.MANUAL);
        }
    }

    @Override
    public String export(Integer shId, Long id) {
        assertElection(shId, id);
        ElectionResultVo resultVo = result(shId, id);

        List<List<String>> headers = new ArrayList<>();
        headers.add(Collections.singletonList("候选对象"));
        for(IdNameVo item : resultVo.getElectionUsers()){
            headers.add(Collections.singletonList(item.getName()));
        }
        for(IdNameVo item : resultVo.getElectionOptions()){
            headers.add(Collections.singletonList(item.getName()));
        }

        List<List<Object>> data = new ArrayList<>();
        for(IdNameVo item : resultVo.getElectionSubjects()){
            List<Object> columns = new ArrayList<>();
            columns.add(item.getName());
            for(IdNameVo user : resultVo.getElectionUsers()){
                columns.add(resultVo.getUserSubjectMap().getOrDefault(item.getId() + "_" + user.getId(), new IdNameVo(null, "-")).getName());
            }
            for(IdNameVo option : resultVo.getElectionOptions()){
                columns.add(resultVo.getOptionSubjectMap().getOrDefault(item.getId() + "_" + option.getId(), 0));
            }
            data.add(columns);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "选举结果", headers, null);
        return cosClientUtils.uploadFile(bytes, shId, "选举结果", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    public List<XhyElectionAnswer> findByRecordId(Integer shId, Long electionId, Long recordId){
        ZPExample example = new ZPExample(XhyElectionAnswer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId)
                .andEqualTo("recordId", recordId).andEqualTo("deleted", false);
        return electionAnswerMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectElectionCreateResult createProjectElection(ProjectElectionCreateRequest request) {
        validateProjectElectionRequest(request);
        XhyElection existing = findProjectElection(request.getShId(), request.getSourceBizType(), request.getSourceBizId());
        if (existing != null) {
            return buildProjectCreateResult(request, existing);
        }

        Long electionId = SequenceUtils.getLongSequence();
        XhyElection election = new XhyElection();
        election.setId(electionId);
        election.setShId(request.getShId());
        election.setTitle(request.getTitle());
        election.setStartTime(request.getStartTime());
        election.setEndTime(request.getEndTime());
        election.setHandSigned(Boolean.TRUE.equals(request.getHandSigned()));
        election.setIsLimitUser(true);
        election.setSourceBizType(request.getSourceBizType());
        election.setSourceBizId(request.getSourceBizId());
        election.setDeleted(false);
        electionMapper.insertSelective(election);

        AtomicInteger optionSort = new AtomicInteger();
        List<XhyElectionOptions> options = request.getOptions().stream().map(item -> {
            XhyElectionOptions option = new XhyElectionOptions();
            option.setId(SequenceUtils.getLongSequence());
            option.setShId(request.getShId());
            option.setElectionId(electionId);
            option.setName(item.getName());
            option.setElectionNum(item.getElectionNum());
            option.setSortOrder(optionSort.incrementAndGet());
            option.setDeleted(false);
            return option;
        }).collect(Collectors.toList());
        electionOptionsMapper.batchInsertSelectiveWithoutGeneratedKeys(options);

        List<XhyElectionSubject> subjects = request.getSubjects().stream().map(item -> {
            XhyElectionSubject subject = new XhyElectionSubject();
            subject.setId(item.getSubjectId());
            subject.setShId(request.getShId());
            subject.setElectionId(electionId);
            subject.setSubjectName(item.getName());
            subject.setSubjectDesc(item.getDescription());
            subject.setDeleted(false);
            return subject;
        }).collect(Collectors.toList());
        electionSubjectMapper.batchInsertSelectiveWithoutGeneratedKeys(subjects);

        List<Long> voterUserIds = request.getVoterUserIds().stream().filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        List<XhyElectionUser> users = voterUserIds.stream().map(userId -> {
            XhyElectionUser user = new XhyElectionUser();
            user.setId(SequenceUtils.getLongSequence());
            user.setShId(request.getShId());
            user.setElectionId(electionId);
            user.setUserId(userId);
            user.setDeleted(false);
            return user;
        }).collect(Collectors.toList());
        electionUserMapper.batchInsertSelectiveWithoutGeneratedKeys(users);

        XhyTask task = new XhyTask();
        task.setShId(request.getShId());
        task.setLinkType(SystemMessageTypeEnum.ELECTION_NOTICE.getType());
        task.setLinkId(electionId);
        task.setSourceBizType(TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
        task.setTitle(request.getTitle());
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getEndTime());
        task.setExecuteType(0);
        task.setTargetId(request.getTargetId());
        taskService.createUserTask(task, voterUserIds);
        // 项目申报差额发起：事务提交后自动通知全部投票人（站内+微信，不发短信）
        voteNoticeSupport.notifyAfterCommit(request.getShId(), task.getId(), voterUserIds);
        return buildProjectCreateResult(request, election);
    }

    @Override
    public ProjectElectionDetailDto getProjectElectionDetail(Integer shId, Long executorId, Long userId) {
        XhyTaskExecutor executor = taskService.getExecutorById(executorId);
        AssertUtils.error(executor == null || !Objects.equals(executor.getShId(), shId)
                || !Objects.equals(executor.getSubjectId(), userId) || !Objects.equals(executor.getSubjectType(), 3),
                "任务不存在或无权查看");
        XhyTask task = taskService.taskDetail(executor.getTaskId());
        AssertUtils.error(!isProjectElectionTask(task, shId), "任务不是项目差额选举");
        XhyElection election = getProjectElection(shId, task.getLinkId());
        List<XhyElectionOptions> options = findOptions(shId, election.getId());
        XhyElectionCommitRecord record = findRecordByUserId(shId, election.getId(), userId);
        List<ProjectElectionAnswerDto> answers = record == null ? Collections.emptyList()
                : findByRecordId(shId, election.getId(), record.getId()).stream()
                .map(this::toProjectElectionAnswerDto).collect(Collectors.toList());

        ProjectElectionDetailDto dto = new ProjectElectionDetailDto();
        dto.setElectionId(election.getId());
        dto.setTaskId(task.getId());
        dto.setTitle(election.getTitle());
        dto.setStartTime(election.getStartTime());
        dto.setEndTime(election.getEndTime());
        dto.setHandSigned(Boolean.TRUE.equals(election.getHandSigned()));
        dto.setSubmitted(record != null);
        dto.setExecuteStatus(executor.getExecuteStatus());
        Date now = new Date();
        dto.setCanSubmit(record == null && Objects.equals(executor.getExecuteStatus(), 0)
                && (election.getStartTime() == null || !election.getStartTime().after(now))
                && (election.getEndTime() == null || !election.getEndTime().before(now)));
        dto.setOptions(options.stream().map(this::toProjectElectionOptionDto).collect(Collectors.toList()));
        dto.setAnswers(answers);
        dto.setCandidates(findSubjects(shId, election.getId()).stream().map(subject -> {
            ProjectElectionDetailDto.Subject item = new ProjectElectionDetailDto.Subject();
            item.setSubjectId(subject.getId());
            item.setName(subject.getSubjectName());
            item.setDescription(subject.getSubjectDesc());
            return item;
        }).collect(Collectors.toList()));
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commitProjectElection(ProjectElectionCommitRequest request) {
        AssertUtils.error(request == null || request.getShId() == null || request.getExecutorId() == null
                || request.getUserId() == null, "参数错误");
        XhyTaskExecutor executor = taskService.getExecutorById(request.getExecutorId());
        AssertUtils.error(executor == null || !Objects.equals(executor.getShId(), request.getShId())
                || !Objects.equals(executor.getSubjectId(), request.getUserId())
                || !Objects.equals(executor.getSubjectType(), 3), "任务不存在或无提交权限");
        XhyTask task = taskService.taskDetail(executor.getTaskId());
        AssertUtils.error(!isProjectElectionTask(task, request.getShId()), "任务不是项目差额选举");
        XhyElection election = getProjectElection(request.getShId(), task.getLinkId());
        Date now = new Date();
        AssertUtils.error(election.getStartTime() != null && election.getStartTime().after(now), "选举还未开始");
        AssertUtils.error(election.getEndTime() != null && election.getEndTime().before(now), "选举已结束");
        AssertUtils.error(Boolean.TRUE.equals(election.getHandSigned()) && CommonUtil.isBlank(request.getHandSignUrl()),
                "请提交签名图片");
        AssertUtils.error(findByUserId(request.getShId(), election.getId(), request.getUserId()) == null,
                "没有提交权限");
        AssertUtils.error(findRecordByUserId(request.getShId(), election.getId(), request.getUserId()) != null,
                "您已经提交，请勿重复提交");

        List<ProjectElectionAnswerDto> requestedAnswers = request.getAnswers() == null
                ? Collections.emptyList() : request.getAnswers();
        AssertUtils.error(requestedAnswers.isEmpty() || requestedAnswers.stream().anyMatch(Objects::isNull),
                "请选择候选项目");
        AssertUtils.error(requestedAnswers.stream().anyMatch(item -> item.getSubjectId() == null
                || item.getOptionId() == null), "候选项目和选票分类不能为空");
        long subjectCount = requestedAnswers.stream().map(ProjectElectionAnswerDto::getSubjectId).distinct().count();
        AssertUtils.error(subjectCount != requestedAnswers.size(), "同一候选项目只能选择一个选票分类");
        List<XhyElectionOptions> options = findOptions(request.getShId(), election.getId());
        Set<Long> validOptionIds = options.stream().map(XhyElectionOptions::getId).collect(Collectors.toSet());
        AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validOptionIds.contains(item.getOptionId())),
                "选票分类不属于当前选举");
        Set<Long> validSubjectIds = findSubjects(request.getShId(), election.getId()).stream()
                .map(XhyElectionSubject::getId).collect(Collectors.toSet());
        AssertUtils.error(requestedAnswers.stream().anyMatch(item -> !validSubjectIds.contains(item.getSubjectId())),
                "候选项目不属于当前选举");
        Map<Long, Long> answerCountByOptionId = requestedAnswers.stream().collect(Collectors.groupingBy(
                ProjectElectionAnswerDto::getOptionId, Collectors.counting()));
        for (XhyElectionOptions option : options) {
            AssertUtils.error(!Objects.equals(option.getElectionNum().longValue(),
                            answerCountByOptionId.getOrDefault(option.getId(), 0L)),
                    String.format("%s必须选择%s个", option.getName(), option.getElectionNum()));
        }

        XhyElectionCommitRecord record = new XhyElectionCommitRecord();
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(request.getShId());
        record.setElectionId(election.getId());
        record.setUserId(request.getUserId());
        record.setHandSignUrl(request.getHandSignUrl());
        record.setDeleted(false);
        electionCommitRecordMapper.insertSelective(record);

        List<XhyElectionAnswer> answers = requestedAnswers.stream().map(item -> {
            XhyElectionAnswer answer = new XhyElectionAnswer();
            answer.setId(SequenceUtils.getLongSequence());
            answer.setShId(request.getShId());
            answer.setElectionId(election.getId());
            answer.setRecordId(record.getId());
            answer.setUserId(request.getUserId());
            answer.setSubjectId(item.getSubjectId());
            answer.setOptionId(item.getOptionId());
            answer.setDeleted(false);
            return answer;
        }).collect(Collectors.toList());
        electionAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answers);
        taskService.completeUserExecutor(request.getShId(), task.getId(), request.getExecutorId(), request.getUserId());
    }

    @Override
    public ProjectElectionResultDto getProjectElectionResult(Integer shId, Long electionId) {
        XhyElection election = getProjectElection(shId, electionId);
        List<XhyElectionSubject> subjects = findSubjects(shId, electionId);
        List<XhyElectionOptions> options = findOptions(shId, electionId);
        ZPExample recordExample = new ZPExample(XhyElectionCommitRecord.class);
        recordExample.and().andEqualTo("shId", shId).andEqualTo("electionId", electionId).andEqualTo("deleted", false);
        List<XhyElectionCommitRecord> validRecords = electionCommitRecordMapper.selectByExample(recordExample);
        Set<Long> validRecordIds = validRecords.stream().map(XhyElectionCommitRecord::getId).collect(Collectors.toSet());
        Set<Long> validOptionIds = options.stream().map(XhyElectionOptions::getId).collect(Collectors.toSet());
        Map<Long, Map<Long, Set<Long>>> optionRecordsBySubjectId = new LinkedHashMap<>();
        Map<Long, Set<Long>> totalRecordsBySubjectId = new LinkedHashMap<>();
        Map<Long, Map<Long, Long>> optionIdByUserAndSubjectId = new LinkedHashMap<>();
        for (XhyElectionSubject subject : subjects) {
            Map<Long, Set<Long>> recordsByOptionId = new LinkedHashMap<>();
            for (XhyElectionOptions option : options) {
                recordsByOptionId.put(option.getId(), new HashSet<>());
            }
            optionRecordsBySubjectId.put(subject.getId(), recordsByOptionId);
            totalRecordsBySubjectId.put(subject.getId(), new HashSet<>());
        }
        for (XhyElectionAnswer answer : findAnswers(shId, electionId)) {
            if (validRecordIds.contains(answer.getRecordId()) && validOptionIds.contains(answer.getOptionId())
                    && optionRecordsBySubjectId.containsKey(answer.getSubjectId())) {
                optionRecordsBySubjectId.get(answer.getSubjectId()).get(answer.getOptionId()).add(answer.getRecordId());
                totalRecordsBySubjectId.get(answer.getSubjectId()).add(answer.getRecordId());
                optionIdByUserAndSubjectId.computeIfAbsent(answer.getUserId(), key -> new LinkedHashMap<>())
                        .put(answer.getSubjectId(), answer.getOptionId());
            }
        }
        Map<Long, Map<Long, Integer>> optionCounts = new LinkedHashMap<>();
        for (Map.Entry<Long, Map<Long, Set<Long>>> subjectEntry : optionRecordsBySubjectId.entrySet()) {
            Map<Long, Integer> subjectOptionCounts = new LinkedHashMap<>();
            for (Map.Entry<Long, Set<Long>> optionEntry : subjectEntry.getValue().entrySet()) {
                subjectOptionCounts.put(optionEntry.getKey(), optionEntry.getValue().size());
            }
            optionCounts.put(subjectEntry.getKey(), subjectOptionCounts);
        }
        Map<Long, Integer> totalCounts = new LinkedHashMap<>();
        totalRecordsBySubjectId.forEach((subjectId, recordIds) -> totalCounts.put(subjectId, recordIds.size()));
        ProjectElectionResultDto dto = new ProjectElectionResultDto();
        dto.setElectionId(electionId);
        dto.setTitle(election.getTitle());
        dto.setStartTime(election.getStartTime());
        dto.setEndTime(election.getEndTime());
        dto.setHandSigned(Boolean.TRUE.equals(election.getHandSigned()));
        dto.setOptions(options.stream().map(this::toProjectElectionOptionDto).collect(Collectors.toList()));
        dto.setSubmittedCount(validRecords.size());
        dto.setTotalVoterCount(findUsers(shId, electionId).size());
        dto.setOptionCountBySubjectId(optionCounts);
        dto.setTotalVoteCountBySubjectId(totalCounts);
        dto.setOptionIdByUserAndSubjectId(optionIdByUserAndSubjectId);
        return dto;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PageResult<TaskExecutorVo> getProjectElectionVoters(Integer shId, Long electionId, Integer page,
                                                                Integer size, Boolean executeStatus) {
        getProjectElection(shId, electionId);
        XhyTask task = taskService.findTaskByLink(shId, SystemMessageTypeEnum.ELECTION_NOTICE.getType(), electionId,
                TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
        AssertUtils.error(task == null, "选举任务不存在");
        Map<String, Object> data = taskService.executorList(shId, task.getId(), null, executeStatus, page, size);
        PageResult<TaskExecutorVo> result = new PageResult<>();
        result.setList((List<TaskExecutorVo>) data.get("list"));
        result.setTotal(((Number) data.get("total")).intValue());
        return result;
    }

    @Override
    public ProjectElectionVoterDetailDto getProjectElectionVoterDetail(Integer shId, Long electionId, Long userId) {
        getProjectElection(shId, electionId);
        AssertUtils.error(findByUserId(shId, electionId, userId) == null, "投票人不存在");
        XhyElectionCommitRecord record = findRecordByUserId(shId, electionId, userId);
        ProjectElectionVoterDetailDto dto = new ProjectElectionVoterDetailDto();
        dto.setUserId(userId);
        if (record == null) {
            dto.setAnswers(Collections.emptyList());
        } else {
            // 选票明细要展示名称：待评对象/选票分类由 election 域一次查出，前端不用再拉候选列表
            Map<Long, String> subjectNameMap = findSubjects(shId, electionId).stream()
                    .filter(item -> item.getId() != null && item.getSubjectName() != null)
                    .collect(Collectors.toMap(XhyElectionSubject::getId, XhyElectionSubject::getSubjectName, (a, b) -> a));
            Map<Long, String> optionNameMap = findOptions(shId, electionId).stream()
                    .filter(item -> item.getId() != null && item.getName() != null)
                    .collect(Collectors.toMap(XhyElectionOptions::getId, XhyElectionOptions::getName, (a, b) -> a));
            dto.setAnswers(findByRecordId(shId, electionId, record.getId()).stream()
                    .map(answer -> {
                        ProjectElectionAnswerDto answerDto = toProjectElectionAnswerDto(answer);
                        answerDto.setSubjectName(subjectNameMap.get(answer.getSubjectId()));
                        answerDto.setOptionName(optionNameMap.get(answer.getOptionId()));
                        return answerDto;
                    })
                    .collect(Collectors.toList()));
        }
        dto.setSubmitTime(record == null ? null : record.getCreateTime());
        dto.setHandSignUrl(record == null ? null : record.getHandSignUrl());
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean invalidateProjectElection(Integer shId, String sourceBizType, Long sourceBizId) {
        XhyElection election = findProjectElection(shId, sourceBizType, sourceBizId);
        if (election == null) {
            return false;
        }
        ZPExample recordExample = new ZPExample(XhyElectionCommitRecord.class);
        recordExample.and().andEqualTo("shId", shId).andEqualTo("electionId", election.getId()).andEqualTo("deleted", false);
        AssertUtils.error(electionCommitRecordMapper.selectCountByExample(recordExample) > 0, "已有投票记录，不能重新发起");
        XhyTask task = taskService.findTaskByLink(shId, SystemMessageTypeEnum.ELECTION_NOTICE.getType(), election.getId(),
                TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
        delete(election.getId(), shId);
        if (task != null) {
            taskService.deleteTask(Collections.singletonList(task.getId()), shId);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean archiveProjectElection(Integer shId, Long electionId) {
        getProjectElection(shId, electionId);
        XhyTask task = taskService.findTaskByLink(shId, SystemMessageTypeEnum.ELECTION_NOTICE.getType(), electionId,
                TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
        if (task == null) {
            return false;
        }
        taskService.invalidateProjectTask(shId, task.getId());
        return true;
    }

    private void validateProjectElectionRequest(ProjectElectionCreateRequest request) {
        AssertUtils.error(request == null || request.getShId() == null || CommonUtil.isBlank(request.getSourceBizType())
                || request.getSourceBizId() == null || CommonUtil.isBlank(request.getTitle()) || request.getEndTime() == null,
                "选举参数不完整");
        AssertUtils.error(!Objects.equals(request.getSourceBizType(),
                TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION), "不支持的项目选举来源");
        AssertUtils.error(CollUtil.isEmpty(request.getVoterUserIds()), "投票人不能为空");
        AssertUtils.error(request.getVoterUserIds().stream().noneMatch(Objects::nonNull), "投票人不能为空");
        AssertUtils.error(CollUtil.isEmpty(request.getSubjects()), "候选项目不能为空");
        long subjectIdCount = request.getSubjects().stream().map(ProjectElectionCreateRequest.Subject::getSubjectId)
                .filter(Objects::nonNull).distinct().count();
        AssertUtils.error(subjectIdCount != request.getSubjects().size(), "候选项目ID不能为空且不能重复");
        AssertUtils.error(CollUtil.isEmpty(request.getOptions()), "选票分类不能为空");
        Set<String> optionNames = new HashSet<>();
        long totalElectionNum = 0L;
        for (ProjectElectionOptionDto option : request.getOptions()) {
            AssertUtils.error(option == null || CommonUtil.isBlank(option.getName()), "选票分类名称不能为空");
            String optionName = option.getName().trim();
            AssertUtils.error(!optionNames.add(optionName), "选票分类名称不能重复");
            AssertUtils.error(option.getElectionNum() == null || option.getElectionNum() <= 0,
                    "选票分类数量必须为正整数");
            option.setName(optionName);
            totalElectionNum += option.getElectionNum();
        }
        AssertUtils.error(totalElectionNum >= request.getSubjects().size(), "选票分类总名额必须小于候选项目数量");
    }

    private XhyElection findProjectElection(Integer shId, String sourceBizType, Long sourceBizId) {
        ZPExample example = new ZPExample(XhyElection.class);
        example.and().andEqualTo("shId", shId).andEqualTo("sourceBizType", sourceBizType)
                .andEqualTo("sourceBizId", sourceBizId).andEqualTo("deleted", false);
        return electionMapper.selectByExampleLimitOne(example);
    }

    private XhyElection getProjectElection(Integer shId, Long electionId) {
        XhyElection election = electionMapper.selectByPrimaryKey(electionId);
        AssertUtils.error(election == null || !Objects.equals(election.getShId(), shId)
                || Boolean.TRUE.equals(election.getDeleted())
                || !Objects.equals(election.getSourceBizType(), TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION),
                "项目选举不存在");
        return election;
    }

    private ProjectElectionCreateResult buildProjectCreateResult(ProjectElectionCreateRequest request,
                                                                   XhyElection election) {
        XhyTask task = taskService.findTaskByLink(request.getShId(), SystemMessageTypeEnum.ELECTION_NOTICE.getType(),
                election.getId(), TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
        List<XhyElectionOptions> options = findOptions(request.getShId(), election.getId());
        ProjectElectionCreateResult result = new ProjectElectionCreateResult();
        result.setElectionId(election.getId());
        result.setTaskId(task == null ? null : task.getId());
        result.setOptionIds(options.stream().map(XhyElectionOptions::getId).collect(Collectors.toList()));
        result.setCandidateCount(request.getSubjects().size());
        result.setVoterCount((int) request.getVoterUserIds().stream().filter(Objects::nonNull).distinct().count());
        result.setSubjectIdByBizId(request.getSubjects().stream().filter(e -> e.getBizId() != null)
                .collect(Collectors.toMap(ProjectElectionCreateRequest.Subject::getBizId,
                        ProjectElectionCreateRequest.Subject::getSubjectId, (a, b) -> a)));
        return result;
    }

    private ProjectElectionOptionDto toProjectElectionOptionDto(XhyElectionOptions option) {
        ProjectElectionOptionDto dto = new ProjectElectionOptionDto();
        dto.setId(option.getId());
        dto.setName(option.getName());
        dto.setElectionNum(option.getElectionNum());
        dto.setSortOrder(option.getSortOrder());
        return dto;
    }

    private ProjectElectionAnswerDto toProjectElectionAnswerDto(XhyElectionAnswer answer) {
        ProjectElectionAnswerDto dto = new ProjectElectionAnswerDto();
        dto.setSubjectId(answer.getSubjectId());
        dto.setOptionId(answer.getOptionId());
        return dto;
    }

    private boolean isProjectElectionTask(XhyTask task, Integer shId) {
        return task != null && Objects.equals(task.getShId(), shId)
                && Objects.equals(task.getLinkType(), SystemMessageTypeEnum.ELECTION_NOTICE.getType())
                && Objects.equals(task.getSourceBizType(), TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION)
                && !Boolean.TRUE.equals(task.getDeleted());
    }
}
