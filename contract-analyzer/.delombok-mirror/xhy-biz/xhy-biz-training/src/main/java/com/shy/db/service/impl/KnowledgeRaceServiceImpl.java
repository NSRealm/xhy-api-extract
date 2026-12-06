package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.export.KnowledgeRaceExportDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.db.bo.AnswerItemBo;
import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.dao.XhyKnowledgeRaceExaminationMapper;
import com.shy.db.dao.XhyKnowledgeRaceMapper;
import com.shy.db.dao.XhyUserKnowledgeRaceResultMapper;
import com.shy.db.dao.ZpExaminationResultMapper;
import com.shy.db.dto.ExaminationCommitDto;
import com.shy.db.entity.*;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.ActivityWxacodeService;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.KnowledgeRaceService;
import com.shy.db.service.LoginService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.bo.RaceResultVo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.KnowledgeRaceResultVo;
import com.shy.db.vo.RaceExaminationVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KnowledgeRaceServiceImpl implements KnowledgeRaceService {
    @Autowired
    private MemberUserService MemberUserService;



    private final XhyKnowledgeRaceMapper knowledgeRaceMapper;

    private final ExaminationService examinationService;

    private final XhyKnowledgeRaceExaminationMapper raceExaminationMapper;

    private final XhyUserKnowledgeRaceResultMapper raceResultMapper;

    private final LoginService loginService;

    private final COSClientUtils cosClientUtils;

    private final ZpExaminationResultMapper examinationResultMapper;

    private final ActivityWxacodeService wxCodeService;


    public KnowledgeRaceServiceImpl(XhyKnowledgeRaceMapper knowledgeRaceMapper,
                                    XhyKnowledgeRaceExaminationMapper raceExaminationMapper, XhyUserKnowledgeRaceResultMapper raceResultMapper,
                                    UserService userService, LoginService loginService, ExaminationService examinationService,
                                    COSClientUtils cosClientUtils, ZpExaminationResultMapper examinationResultMapper,
                                    ActivityWxacodeService wxCodeService) {
        this.knowledgeRaceMapper = knowledgeRaceMapper;
        this.examinationService = examinationService;
        this.raceExaminationMapper = raceExaminationMapper;
        this.raceResultMapper = raceResultMapper;
        this.loginService = loginService;
        this.cosClientUtils = cosClientUtils;
        this.examinationResultMapper = examinationResultMapper;
        this.wxCodeService = wxCodeService;
    }

    @Override
    public Map<String, Object> pageSearchKnowledgeRaces(Integer shId, Integer publishStatus, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>(2);

        PageHelper.startPage(page, size);
        List<XhyKnowledgeRace> list = getKnowledgeRaceList(shId, publishStatus);

        // 设置相关信息
        setExamRoundAndParticipantCount(shId, list);
        setSignUpCode(shId, list);

        int total = (int) PageInfo.of(list).getTotal();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    /**
     * 回填知识竞赛分享二维码
     */
    private void setSignUpCode(Integer shId, List<XhyKnowledgeRace> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> raceIds = list.stream().map(XhyKnowledgeRace::getId).collect(Collectors.toList());
        List<TkActivityWxacode> wxCodes = wxCodeService.selectByTypeAndSubjectIds(shId,
                WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey(), raceIds);
        Map<Long, String> codeMap = wxCodes.stream()
                .filter(e -> e.getSubjectId() != null && StringUtils.isNotBlank(e.getRegisterCode()))
                .collect(Collectors.toMap(TkActivityWxacode::getSubjectId, TkActivityWxacode::getRegisterCode, (a, b) -> a));
        for (XhyKnowledgeRace race : list) {
            race.setSignUpCode(codeMap.get(race.getId()));
        }
    }

    /**
     * 设置知识竞赛的考试轮次和参赛人数
     *
     * @param shId 商会id
     * @param list 知识竞赛列表
     */
    private void setExamRoundAndParticipantCount(Integer shId, List<XhyKnowledgeRace> list) {
        if (list == null || list.isEmpty()) {
            return;
        }

        List<Long> raceIds = list.stream().map(XhyKnowledgeRace::getId).collect(Collectors.toList());

        // 查询知识竞赛关联的轮次考试
        List<XhyKnowledgeRaceExamination> raceExaminationList = getExaminationsByRaceIds(shId, raceIds);
        Map<Long, List<XhyKnowledgeRaceExamination>> raceIdMapExamList = raceExaminationList.stream()
                .collect(Collectors.groupingBy(XhyKnowledgeRaceExamination::getRaceId));

        // 查询知识竞赛结果
        List<XhyUserKnowledgeRaceResult> raceResultList = getRaceResultsByRaceIds(shId, raceIds);
        Map<Long, List<XhyUserKnowledgeRaceResult>> raceIdMapResultList = raceResultList.stream()
                .collect(Collectors.groupingBy(XhyUserKnowledgeRaceResult::getRaceId));

        // 设置考试轮次和参赛人数
        for (XhyKnowledgeRace eachOne : list) {
            Long raceId = eachOne.getId();
            List<XhyKnowledgeRaceExamination> exams = raceIdMapExamList.getOrDefault(raceId, new ArrayList<>());
            List<XhyUserKnowledgeRaceResult> results = raceIdMapResultList.getOrDefault(raceId, new ArrayList<>());
            eachOne.setRoundCount(exams.size());
            eachOne.setParticipantCount(results.size());
        }
    }

    private List<XhyUserKnowledgeRaceResult> getRaceResultsByRaceIds(Integer shId, List<Long> raceIds) {
        if (shId == null || raceIds == null || raceIds.isEmpty()) {
            return new ArrayList<>();
        }

        ZPExample example = new ZPExample(XhyUserKnowledgeRaceResult.class);
        example.and()
                .andEqualTo("shId", shId)
                .andIn("raceId", raceIds)
                .andEqualTo("deleted", 0);
        return raceResultMapper.selectByExample(example);
    }

    /**
     * 根据商会id 和 知识竞赛id 查询知识竞赛的轮次考试
     *
     * @param shId    商会id
     * @param raceIds 知识竞赛id
     */
    private List<XhyKnowledgeRaceExamination> getExaminationsByRaceIds(Integer shId, List<Long> raceIds) {
        if (shId == null || raceIds == null || raceIds.isEmpty()) {
            return new ArrayList<>();
        }

        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        example.and()
                .andEqualTo("shId", shId)
                .andIn("raceId", raceIds)
                .andEqualTo("deleted", 0);
        return raceExaminationMapper.selectByExample(example);
    }

    private List<XhyKnowledgeRace> getKnowledgeRaceList(Integer shId, Integer publishStatus) {
        ZPExample example = new ZPExample(XhyKnowledgeRace.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("shId", shId);
        if (publishStatus != null) {
            example.and().andEqualTo("publishStatus", publishStatus);
        }
        return knowledgeRaceMapper.selectByExample(example);
    }

    @Override
    public void createKnowledgeRace(XhyKnowledgeRace knowledgeRace, Integer shId) {
        knowledgeRace.setShId(shId);
        createKnowledgeRace(knowledgeRace);
    }

    @Override
    public void createKnowledgeRace(XhyKnowledgeRace knowledgeRace) {
        Date now = new Date();
        knowledgeRace.setId(SequenceUtils.getLongSequence());
        knowledgeRace.setCreateTime(now);
        knowledgeRace.setUpdateTime(now);
        knowledgeRace.setDeleted(false);
        knowledgeRaceMapper.insertSelective(knowledgeRace);
        wxCodeService.tryGenCode(knowledgeRace.getShId(), WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey(), knowledgeRace.getId());
    }

    @Override
    public void deleteKnowledgeRace(Long raceId, Integer shId) {
        requireRace(raceId, shId);
        deleteKnowledgeRace(raceId);
    }

    @Override
    public void deleteKnowledgeRace(Long raceId) {
        XhyKnowledgeRace race = knowledgeRaceMapper.selectByPrimaryKey(raceId);
        XhyKnowledgeRace record = new XhyKnowledgeRace();
        record.setId(raceId);
        record.setUpdateTime(new Date());
        record.setDeleted(true);
        knowledgeRaceMapper.updateByPrimaryKeySelective(record);
        if (race != null) {
            wxCodeService.logicDeleteByTypeAndSubjectId(race.getShId(), WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey(), raceId);
        }
    }

    @Override
    public void updateKnowledgeRace(XhyKnowledgeRace knowledgeRace, Integer shId) {
        requireRace(knowledgeRace.getId(), shId);
        knowledgeRace.setShId(shId);
        updateKnowledgeRace(knowledgeRace);
    }

    @Override
    public void updateKnowledgeRace(XhyKnowledgeRace knowledgeRace) {
        if (knowledgeRace.getId() == null) {
            throw new ValidateException("id不能为空");
        }

        knowledgeRace.setUpdateTime(new Date());
        knowledgeRace.setCreateTime(null);
        knowledgeRace.setDeleted(null);
        knowledgeRaceMapper.updateByPrimaryKeySelective(knowledgeRace);
    }

    @Override
    public void updateRacePublishStatus(Long raceId, Integer publishStatus, Integer shId) {
        requireRace(raceId, shId);
        updateRacePublishStatus(raceId, publishStatus);
    }

    @Override
    public void updateRacePublishStatus(Long raceId, Integer publishStatus) {
        XhyKnowledgeRace record = new XhyKnowledgeRace();
        record.setId(raceId);
        record.setUpdateTime(new Date());
        record.setPublishStatus(publishStatus);
        knowledgeRaceMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getSignUpCode(Integer shId, Long raceId) {
        XhyKnowledgeRace race = getKnowledgeRaceDetail(shId, raceId);
        AssertUtils.error(race == null, "未找到知识竞赛");
        TkActivityWxacode code = wxCodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_KNOWLEDGE_RACE.getKey(), raceId);
        AssertUtils.error(code == null || StringUtils.isBlank(code.getRegisterCode()), "二维码生成失败，请稍后重试");
        return code.getRegisterCode();
    }

    @Override
    public XhyKnowledgeRace getKnowledgeRaceDetail(Integer shId, Long raceId) {
        ZPExample example = new ZPExample(XhyKnowledgeRace.class);
        example.and()
                .andEqualTo("id", raceId)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        return knowledgeRaceMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Object> pageSearchRaceExamList(Integer shId, Long raceId, Integer page, Integer size, boolean isConsole) {
        Map<String, Object> result = new HashMap<>(2);

        PageHelper.startPage(page, size);
        List<RaceExaminationVo> list = examinationService.getRaceExaminationList(shId, raceId);

        // 设置考试参与参数
        if (isConsole && !list.isEmpty()) {
            List<Long> examIds = list.stream().map(RaceExaminationVo::getExaminationId).collect(Collectors.toList());
            List<TrainingExamRegisterCountBo> partakes = examinationService.getPartakeNumGroupByExamIds(shId, examIds);
            List<TrainingExamRegisterCountBo> passes = examinationService.getPassNumGroupByExamIds(shId, examIds);
            Map<Long, Integer> partakeMap = partakes.stream().collect(
                    Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getPartakeNum));
            Map<Long, Integer> passMap = passes.stream().collect(
                    Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getPartakeNum));
            list.forEach(e -> {
                e.setPassNum(passMap.getOrDefault(e.getExaminationId(), 0));
                e.setPartakeNum(partakeMap.getOrDefault(e.getExaminationId(), 0));
            });
        }

        int total = (int) PageInfo.of(list).getTotal();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public Map<String, Object> getKnowledgeRaceRankList(Integer shId, Long raceId, Long examinationId, Integer page, Integer size, String keyword) {
        //获取竞赛信息
        XhyKnowledgeRace knowledgeRace = knowledgeRaceMapper.selectByPrimaryKey(raceId);
        AssertUtils.error(knowledgeRace==null, "知识竞赛信息不存在！");

        //查询考试结果
        Map<String, Object> result = new HashMap<>(2);
        PageHelper.startPage(page, size);
        List<KnowledgeRaceResultVo> resultVoList;
        int total;
        if (examinationId != null) {
            List<ZpExaminationResult> examResults = examinationService.getExaminationResultsWithRank(shId, examinationId, keyword, knowledgeRace.getRankRule());
            resultVoList = getKnowledgeRaceResultVoList(examResults);
            total = (int) PageInfo.of(examResults).getTotal();
        } else {
            List<XhyUserKnowledgeRaceResult> list = StringUtils.isBlank(keyword) ?
                    getRaceResults(shId, raceId, knowledgeRace.getRankRule()):
                    getRaceResults(shId, raceId, keyword, knowledgeRace.getRankRule());
            resultVoList = getKnowledgeRaceResultVoList(list);
            total = (int) PageInfo.of(list).getTotal();
        }

        // 设置排名
        for (int i = 0; i < resultVoList.size(); i++) {
            KnowledgeRaceResultVo eachResult = resultVoList.get(i);
            eachResult.setRankNum((page - 1) * size + i + 1);
        }

        result.put("list", resultVoList);
        result.put("total", total);
        return result;
    }

    private List<XhyUserKnowledgeRaceResult> getRaceResults(Integer shId, Long raceId, Integer rankRule) {
        ZPExample example = new ZPExample(XhyUserKnowledgeRaceResult.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("raceId", raceId);
        if(rankRule == null || rankRule == 0){
            example.setOrderByClause("sort_order desc, score desc, time_used");
        }else{
            example.setOrderByClause("sort_order desc, score desc, create_time");
        }
        return raceResultMapper.selectByExample(example);
    }

    private List<XhyUserKnowledgeRaceResult> getRaceResults(Integer shId, Long raceId, String keyword, Integer rankRule) {
        return raceResultMapper.getRaceResults(shId, raceId, keyword, rankRule);
    }

    /**
     * 制作知识竞赛结果集
     *
     * @param list 知识竞赛结果
     */
    private List<KnowledgeRaceResultVo> getKnowledgeRaceResultVoList(List<? extends RaceResultVo> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询用户信息
        List<Long> userIds = list.stream()
                .map(RaceResultVo::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIdsWithMemberInfo(userIds);

        // 查询考试记录
        List<Long> examinationIds = list.stream()
                .map(RaceResultVo::getRaceExaminationId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, ZpExamination> idMapExam = examinationService.getExaminationByIds(examinationIds);

        return list.stream().map(e -> {
            KnowledgeRaceResultVo result = new KnowledgeRaceResultVo();
            BeanUtils.copyProperties(e, result);

            // 设置用户信息
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            result.setUsername(user.getUsername());
            result.setCompanyJob(user.getCompanyJob());
            result.setCompanyName(user.getCompanyName());
            result.setMobile(user.getMobile());
            result.setMemberId(user.getMemberId());
            result.setJobName(user.getJobName());
            result.setOwnAvatar(user.getOwnAvatar());
            if (result.getJobName() == null) {
                result.setJobName(UserTypeEnum.getDescByUserType(user.getUserType()));
            }

            // 设置考试信息
            ZpExamination examination = idMapExam.getOrDefault(e.getRaceExaminationId(), new ZpExamination());
            result.setExaminationTitle(examination.getTitle());
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRaceExamination(ZpExamination raceExamination, Integer shId) {
        requireRace(raceExamination.getRaceId(), shId);
        raceExamination.setShId(shId);
        createRaceExamination(raceExamination);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRaceExamination(ZpExamination raceExamination) {
        Long raceId = raceExamination.getRaceId();
        if (raceId == null) {
            throw new ValidateException("知识竞赛id不能为空");
        }

        Date now = new Date();
        // 知识竞赛轮次考试类型
        raceExamination.setType(2);
        raceExamination.setBitSwitch(2);
        examinationService.createExamination(raceExamination);

        // 插入知识竞赛与考试映射
        Integer shId = raceExamination.getShId();
        XhyKnowledgeRaceExamination record = new XhyKnowledgeRaceExamination();
        int sortOrder = raceExaminationMapper.getMaxSortOrder(shId, raceId);
        record.setShId(shId);
        record.setRaceId(raceId);
        record.setExaminationId(raceExamination.getId());
        record.setSortOrder(sortOrder + 1);
        record.setCreateTime(now);
        record.setUpdateTime(now);
        record.setDeleted(false);
        raceExaminationMapper.insertUseGeneratedKeys(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRaceExamination(Long examinationId, Integer shId) {
        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("examinationId", examinationId)
                .andEqualTo("deleted", 0);
        if (raceExaminationMapper.selectByExampleLimitOne(example) == null) {
            throw new ValidateException("考试不存在！");
        }
        deleteRaceExamination(examinationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRaceExamination(Long examinationId) {
        // 删除考试
        examinationService.deleteExamination(examinationId);

        // 删除映射
        XhyKnowledgeRaceExamination deleted = new XhyKnowledgeRaceExamination();
        deleted.setDeleted(true);
        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("examinationId", examinationId);
        raceExaminationMapper.updateByExampleSelective(deleted, example);
    }

    @Override
    public void updateRaceExamination(ZpExamination raceExamination, Integer shId) {
        if (raceExamination.getId() == null || examinationService.getDetail(raceExamination.getId(), shId) == null) {
            throw new ValidateException("考试不存在！");
        }
        raceExamination.setShId(shId);
        updateRaceExamination(raceExamination);
    }

    @Override
    public void updateRaceExamination(ZpExamination raceExamination) {
        raceExamination.setType(2);
        raceExamination.setBitSwitch(2);
        examinationService.updateExamination(raceExamination);
    }

    @Override
    public XhyUserKnowledgeRaceResult getUserRaceResult(Integer shId, Long raceId, Long userId, String openId) {

        XhyUserKnowledgeRaceResult raceResult = selectUserRaceResult(shId, raceId, userId);

        Long firstExaminationId = getNextExamination(shId, raceId, 1);

        // 该用户没有这个竞赛的记录
        if (raceResult == null) {
            raceResult = new XhyUserKnowledgeRaceResult();
            // 第一轮考试
            raceResult.setFirstExaminationId(firstExaminationId);
            raceResult.setNextExaminationId(firstExaminationId);
            raceResult.setPartakeNum(0);
            return raceResult;
        }

        raceResult.setFirstExaminationId(firstExaminationId);
        // 用户通过了当前轮考试
        if (raceResult.getPass()) {
            // 设置下一轮考试id
            Long nextExaminationId = getNextExamination(shId, raceId, raceResult.getSortOrder() + 1);
            raceResult.setNextExaminationId(nextExaminationId);
        }

        // 设置当前排名信息
        Integer rank = raceResultMapper.getUserKnowledgeRaceRank(shId, raceId, userId);
        raceResult.setRankNum(rank);

        return raceResult;
    }

    /**
     * 根据商会id 知识竞赛id 用户id 微信openid 查询竞赛结果
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     * @param userId 用户id
     * @return 竞赛结果
     */
    private XhyUserKnowledgeRaceResult selectUserRaceResult(Integer shId, Long raceId, Long userId) {
        // 查询 用户竞赛结果
        ZPExample example = new ZPExample(XhyUserKnowledgeRaceResult.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("raceId", raceId)
                .andEqualTo("userId", userId)
                .andEqualTo("deleted", 0);
        return raceResultMapper.selectByExampleLimitOne(example);
    }

    /**
     * 查询知识竞赛的某一轮考试
     *
     * @param shId         商会id
     * @param raceId       知识竞赛id
     * @param curSortOrder 考试轮次
     * @return 某轮考试的id
     */
    private Long getNextExamination(Integer shId, Long raceId, Integer curSortOrder) {
        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("raceId", raceId)
                .andEqualTo("sortOrder", curSortOrder)
                .andEqualTo("deleted", 0);
        XhyKnowledgeRaceExamination raceExamination = raceExaminationMapper.selectByExampleLimitOne(example);
        if (raceExamination == null) {
            return null;
        }

        // 返回下一轮考试
        ZpExamination examination = examinationService.getExaminationById(raceExamination.getExaminationId());
        return examination == null ? null : examination.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpExaminationResult submitExaminationAnswers(List<AnswerItemBo> list, Long raceId, Long examinationId,
                                                        String openId) {
        if (null == list || list.isEmpty()) {
            throw new ValidateException("答题记录不能为空！");
        }
        Integer shId = list.get(0).getShId();
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getUserId() == 0) {
            throw new NeedLoginException();
        }

        XhyKnowledgeRace race = getKnowledgeRaceDetail(shId, raceId);
        AssertUtils.error(race == null, "未找到知识竞赛");

        // 查询知识竞赛考试映射
        XhyKnowledgeRaceExamination raceExamination = getRaceExamination(shId, raceId, examinationId);
        if (raceExamination == null) {
            throw new ValidateException("知识竞赛考试轮次异常！");
        }

        // 查询用户的竞赛结果
        Long userId = login.getUserId();
        XhyUserKnowledgeRaceResult userRaceResult = selectUserRaceResult(shId, raceId, userId);

        Long firstExam = getNextExamination(shId, raceId, 1);
        //如果当前是第一轮，参与次数+1
        if (Objects.equals(firstExam, examinationId) && userRaceResult != null && userRaceResult.getPartakeNum() >= race.getPartakeNum()) {
            throw new BizException("提交失败，已无参与次数！");
        }
        // 提交考试结果
        ExaminationCommitDto commitDto = ExaminationCommitDto.builder().examinationId(examinationId).list(list).examinationType(1)
                .userId(login.getUserId()).build();
        ZpExaminationResult curExaminationResult = examinationService.commit(commitDto);

        // 构建结果实体
        XhyUserKnowledgeRaceResult record = new XhyUserKnowledgeRaceResult();
        record.setRaceExaminationId(examinationId);
        record.setSortOrder(raceExamination.getSortOrder());
        record.setScore(curExaminationResult.getScore());
        record.setPass(curExaminationResult.getPass());

        if (userRaceResult == null) {
            // 没有竞赛记录 插入一条
            Date now = new Date();
            // 更新用户知识竞赛结果信息
            record.setId(SequenceUtils.getLongSequence());
            record.setShId(shId);
            record.setRaceId(raceId);
            record.setUserId(userId);
            record.setTimeUsed(curExaminationResult.getTimeUsed());
            record.setOpenId(openId);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setDeleted(false);
            raceResultMapper.insertSelective(record);
        } else {
            //取每轮最优成绩
            List<XhyKnowledgeRaceExamination> examinations = getRaceExaminations(shId, raceId);
            List<Long> examIds = examinations.stream().map(XhyKnowledgeRaceExamination::getExaminationId).collect(Collectors.toList());
            if (CommonUtil.collectionIsNotNull(examIds)) {
                ZpExaminationResult scoreResult = getScore(shId, examIds, userId);
                // 有竞赛记录 就更新竞赛结果
                record.setId(userRaceResult.getId());
                record.setUpdateTime(new Date());
                //如果当前是第一轮，参与次数+1
                if (Objects.equals(firstExam,examinationId)) {
                    record.setPartakeNum(userRaceResult.getPartakeNum() + 1);
                }
                record.setScore(scoreResult.getScore());
                record.setTimeUsed(scoreResult.getTimeUsed());
                raceResultMapper.updateByPrimaryKeySelective(record);
            }
        }

        // 通过了当前轮考试 设置下一轮考试id
        if (curExaminationResult.getPass()) {
            Long nextExaminationId = getNextExamination(shId, raceId, raceExamination.getSortOrder() + 1);
            curExaminationResult.setNextExaminationId(nextExaminationId);
        }

        // 设置当前排名信息
        Integer rank = raceResultMapper.getUserKnowledgeRaceRank(shId, raceId, userId);
        curExaminationResult.setRankNum(rank);

        return curExaminationResult;
    }

    public ZpExaminationResult getScore(Integer shId, List<Long> examIds, Long userId) {
        return examinationService.getScore(shId, examIds, userId);
    }

    @Override
    public String exportRankList(KnowledgeRaceExportDto knowledgeRaceExportDto) {
        //获取竞赛信息
        XhyKnowledgeRace knowledgeRace = knowledgeRaceMapper.selectByPrimaryKey(knowledgeRaceExportDto.getRaceId());
        AssertUtils.error(knowledgeRace==null, "知识竞赛信息不存在！");

        //查询考试结果
        Long examinationId = knowledgeRaceExportDto.getExaminationId();
        Integer shId = knowledgeRaceExportDto.getShId();
        Long raceId = knowledgeRaceExportDto.getRaceId();
        List<KnowledgeRaceResultVo> resultVoList;

        if (examinationId != null) {
            List<ZpExaminationResult> examResults = examinationService.getExaminationResultsWithRank(shId, examinationId, null, knowledgeRace.getRankRule());
            resultVoList = getKnowledgeRaceResultVoList(examResults);
        } else {
            List<XhyUserKnowledgeRaceResult> list = getRaceResults(shId, raceId, knowledgeRace.getRankRule());
            resultVoList = getKnowledgeRaceResultVoList(list);
        }

        // 设置排名
        for (int i = 0; i < resultVoList.size(); i++) {
            KnowledgeRaceResultVo eachResult = resultVoList.get(i);
            eachResult.setRankNum(i + 1);
        }

        byte[] bytes = ExcelUtils.writeExcel(resultVoList, "排名导出", null, KnowledgeRaceResultVo.class);
        return cosClientUtils.uploadFile(bytes, shId, knowledgeRace.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public KnowledgeRaceResultVo getUserRaceOrExaminationResult(Integer shId, Long raceId, Long examinationId, Long userId, String openId) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        KnowledgeRaceResultVo result = new KnowledgeRaceResultVo();
        if (examinationId == null) {
            XhyUserKnowledgeRaceResult raceResult = selectUserRaceResult(shId, raceId, userId);
            if (raceResult == null) {
                return new KnowledgeRaceResultVo();
            }
            List<KnowledgeRaceResultVo> knowledgeRaceResultVoList = getKnowledgeRaceResultVoList(Collections.singletonList(raceResult));
            BeanUtils.copyProperties(knowledgeRaceResultVoList.get(0), result);
            Integer rank = raceResultMapper.getUserKnowledgeRaceRank(shId, raceId, userId);
            result.setRankNum(rank);
            return result;
        }
        ZpExaminationResult examinationResult = examinationResultMapper.getBestResultByExaminationIdAndUserId(shId, examinationId, userId);
        if (examinationResult == null) {
            return new KnowledgeRaceResultVo();
        }
        List<KnowledgeRaceResultVo> examinationResultVoList = getKnowledgeRaceResultVoList(Collections.singletonList(examinationResult));
        BeanUtils.copyProperties(examinationResultVoList.get(0), result);
        Integer rank = examinationResultMapper.getUserExaminationRank(shId, examinationId, userId, openId);
        result.setRankNum(rank);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRaceResult(Long id, Integer shId) {
        if (raceResultMapper.selectByPrimaryKeyWithTenant(id, shId) == null) {
            throw new ValidateException("未找到竞赛记录！");
        }
        deleteRaceResult(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRaceResult(Long id) {
        XhyUserKnowledgeRaceResult raceResult = raceResultMapper.selectByPrimaryKey(id);
        AssertUtils.error(raceResult == null, "未找到竞赛记录！");
        List<XhyKnowledgeRaceExamination> examinationList = getRaceExaminations(raceResult.getShId(), raceResult.getRaceId());
        List<Long> examinationIds = examinationList.stream().map(XhyKnowledgeRaceExamination::getExaminationId).collect(Collectors.toList());
        examinationService.deleteExaminationResult(examinationIds, raceResult.getUserId());
        raceResultMapper.deleteByPrimaryKey(id);
    }

    private void requireRace(Long raceId, Integer shId) {
        XhyKnowledgeRace race = raceId == null ? null : getKnowledgeRaceDetail(shId, raceId);
        if (race == null) {
            throw new ValidateException("未找到知识竞赛！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpExaminationResult finishExamination(Integer shId, Long raceId, Long resultId) {
        XhyKnowledgeRace race = getKnowledgeRaceDetail(shId, raceId);
        AssertUtils.error(race == null, "未找到知识竞赛");
        // 提交考试结果
        ZpExaminationResult examinationResult = examinationService.finishExamination(resultId);
        // 查询知识竞赛考试映射
        XhyKnowledgeRaceExamination raceExamination = getRaceExamination(shId, raceId, examinationResult.getExaminationId());
        AssertUtils.error(raceExamination == null, "知识竞赛考试轮次异常");

        // 查询用户的竞赛结果
        Long userId = examinationResult.getUserId();
        XhyUserKnowledgeRaceResult userRaceResult = selectUserRaceResult(shId, raceId, userId);

        Long firstExam = getNextExamination(shId, raceId, 1);
        //如果当前是第一轮，参与次数+1
        if (Objects.equals(firstExam, examinationResult.getExaminationId()) && userRaceResult != null && userRaceResult.getPartakeNum() >= race.getPartakeNum()) {
            throw new BizException("提交失败，已无参与次数！");
        }

        // 构建结果实体
        XhyUserKnowledgeRaceResult record = new XhyUserKnowledgeRaceResult();
        record.setRaceExaminationId(examinationResult.getExaminationId());
        record.setSortOrder(raceExamination.getSortOrder());
        record.setScore(examinationResult.getScore());
        record.setPass(examinationResult.getPass());

        if (userRaceResult == null) {
            // 没有竞赛记录 插入一条
            Date now = new Date();
            // 更新用户知识竞赛结果信息
            record.setId(SequenceUtils.getLongSequence());
            record.setShId(shId);
            record.setRaceId(raceId);
            record.setUserId(userId);
            record.setTimeUsed(examinationResult.getTimeUsed());
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setDeleted(false);
            raceResultMapper.insertSelective(record);
        } else {
            //取每轮最优成绩
            List<XhyKnowledgeRaceExamination> examinations = getRaceExaminations(shId, raceId);
            List<Long> examIds = examinations.stream().map(XhyKnowledgeRaceExamination::getExaminationId).collect(Collectors.toList());
            if (CommonUtil.collectionIsNotNull(examIds)) {
                ZpExaminationResult scoreResult = getScore(shId, examIds, userId);
                scoreResult = scoreResult == null ? examinationResult : scoreResult;
                // 有竞赛记录 就更新竞赛结果
                record.setId(userRaceResult.getId());
                record.setUpdateTime(new Date());
                //如果当前是第一轮，参与次数+1
                if (Objects.equals(firstExam, examinationResult.getExaminationId())) {
                    record.setPartakeNum(userRaceResult.getPartakeNum() + 1);
                }
                record.setScore(scoreResult.getScore());
                record.setTimeUsed(scoreResult.getTimeUsed());
                raceResultMapper.updateByPrimaryKeySelective(record);
            }
        }

        // 通过了当前轮考试 设置下一轮考试id
        if (examinationResult.getPass()) {
            Long nextExaminationId = getNextExamination(shId, raceId, raceExamination.getSortOrder() + 1);
            examinationResult.setNextExaminationId(nextExaminationId);
        }

        // 设置当前排名信息
        Integer rank = raceResultMapper.getUserKnowledgeRaceRank(shId, raceId, userId);
        examinationResult.setRankNum(rank);

        return examinationResult;
    }

    /**
     * 根据 商会id 知识竞赛id 考试id 查询知识竞赛映射轮次考试近路
     *
     * @param shId          商会id
     * @param raceId        知识竞赛id
     * @param examinationId 考试id
     * @return 知识竞赛映射考试轮次记录实体
     */
    private XhyKnowledgeRaceExamination getRaceExamination(Integer shId, Long raceId, Long examinationId) {
        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("raceId", raceId)
                .andEqualTo("examinationId", examinationId)
                .andEqualTo("deleted", 0);
        return raceExaminationMapper.selectByExampleLimitOne(example);
    }

    private List<XhyKnowledgeRaceExamination> getRaceExaminations(Integer shId, Long raceId) {
        ZPExample example = new ZPExample(XhyKnowledgeRaceExamination.class);
        Example.Criteria criteria = example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("raceId", raceId)
                .andEqualTo("deleted", 0);
        return raceExaminationMapper.selectByExample(example);
    }
}
