package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FixedSheetData;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.bo.listener.UserPointImportListener;
import com.shy.db.dao.*;
import com.shy.db.dto.ScoreRuleDto;
import com.shy.db.dto.UserPointExportDto;
import com.shy.db.dto.UserPointImportDto;
import com.shy.db.entity.*;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.scoreRuleStrategy.ScoreRuleFactory;
import com.shy.db.scoreRuleStrategy.ScoreRuleStrategy;
import com.shy.db.scoreRuleStrategy.ScoreRuleTypeEnum;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserPointService;
import com.shy.db.spi.point.PointImportLookupSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberPointVo;
import com.shy.db.vo.PointVo;
import com.shy.db.vo.UserPointVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@Service
public class UserPointServiceImpl implements UserPointService {

    @Resource
    private XhyPointMapper pointMapper;
    @Resource
    private XhyPointApplyMapper pointApplyMapper;
    @Autowired
    private PointImportLookupSpi pointImportLookupSpi;
    @Autowired
    private ProcessApplicationService processApplicationService;
    @Resource
    private XhyPointRuleMapper pointRuleMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Resource
    private ScoreRuleFactory scoreRuleFactory;
    @Resource
    private XhyPointRelationMapper pointRelationMapper;
    @Autowired
    private XhyGlobalScoreConfigMapper scoreConfigMapper;
    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoint(XhyPoint record, boolean ignoreException) {
        addPointWithScoreConfig(record, ignoreException, getScoreConfig(record.getShId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPointWithScoreConfig(XhyPoint record, boolean ignoreException, XhyGlobalScoreConfig scoreConfig) {
        try {
            record.setId(SequenceUtils.getLongSequence());
            initializePointMetadata(record, scoreConfig, new Date());
            Float score = calScore(record);

            if (score != 0) {
                record.setPoint(score);
                pointMapper.insertSelective(record);
            }
        } catch (Exception e) {
            if (!ignoreException) {
                throw new ValidateException("添加积分失败");
            }
        }
    }

    /**
     * 初始化积分流水元数据：创建/更新时间为服务端当前时间；
     * 有效期按积分事项时间 eventTime 起算（手工添加、导入可改该时间）。
     */
    private void initializePointMetadata(XhyPoint point, XhyGlobalScoreConfig scoreConfig, Date createTime) {
        point.setCreateTime(createTime);
        point.setUpdateTime(createTime);
        if (point.getEventTime() == null) {
            point.setEventTime(createTime);
        }
        point.setExpireTime(resolvePointExpireTime(point.getEventTime(), point.getPointType(), scoreConfig));
    }

    /**
     * 按积分事项时间与全局有效天数计算有效期至；空或0表示永久有效。
     *
     * @param eventTime 积分事项时间（非创建时间）
     */
    private Date resolvePointExpireTime(Date eventTime, Integer pointType, XhyGlobalScoreConfig scoreConfig) {
        if (scoreConfig == null || pointType == null || eventTime == null) {
            return null;
        }
        Integer validDays;
        switch (pointType) {
            case 1:
                validDays = scoreConfig.getUserPointValidDays();
                break;
            case 2:
                validDays = scoreConfig.getMemberPointValidDays();
                break;
            case 3:
                validDays = scoreConfig.getExpertPointValidDays();
                break;
            default:
                validDays = null;
                break;
        }
        return validDays != null && validDays > 0 ? DateUtil.offsetDay(eventTime, validDays) : null;
    }

    private Float calScore(XhyPoint record) {
        if (null == record.getEventTime()) {
            record.setEventTime(new Date());
        }

        Float score = record.getPoint();
        if (record.getRuleId() != null) {
            XhyPointRule rule = pointRuleMapper.selectByPrimaryKey(record.getRuleId());
            // 手工加分/导入传入的规则必须属于同一租户，避免跨租户读取规则配置
            AssertUtils.error(rule == null || !Objects.equals(rule.getShId(), record.getShId()), "规则不存在");
            ScoreRuleTypeEnum ruleTypeEnum = ScoreRuleTypeEnum.getByType(rule.getScoreRuleType());
            AssertUtils.error(ruleTypeEnum == null, "规则不存在");
            ScoreRuleStrategy ruleStrategy = scoreRuleFactory.getByType(ruleTypeEnum);

            ScoreRuleBo scoreRuleBo = record.getScoreRuleBo() != null ? record.getScoreRuleBo() : new ScoreRuleBo();
            scoreRuleBo.setXhyPointRule(rule);
            scoreRuleBo.setYear(DateUtil.year(record.getEventTime()));
            scoreRuleBo.setInputScore(record.getPoint());
            scoreRuleBo.setRuleDesc(record.getContent());
            scoreRuleBo.setMemberId(record.getMemberId());
            scoreRuleBo.setUserId(record.getUserId());
            scoreRuleBo.setShId(record.getShId());
            scoreRuleBo.setSubjectId(record.getUniqueKey());
            score = ruleStrategy.calScore(scoreRuleBo);
            record.setMemberId(scoreRuleBo.getMemberId());
        }
        return score;
    }

    @Override
    public Map<String, Object> getPointListByUId(Integer shId, Long uId, Integer page, Integer rows,
                                                 Integer year, Integer pointType, String keyword) {
        return getPointListByUId(shId, uId, page, rows, year, pointType, keyword, false);
    }

    @Override
    public Map<String, Object> getPointListByUId(Integer shId, Long uId, Integer page, Integer rows,
                                                 Integer year, Integer pointType, String keyword, boolean onlyValid) {
        PageHelper.startPage(page, rows);
        List<XhyPoint> list = getPointListByUId(shId, uId, year, pointType, keyword, null, onlyValid);

        Float pointSum = pointMapper.getValidPointSum(shId, uId, year, pointType);
        BigDecimal point = new BigDecimal(pointSum);
        float sum = point.setScale(2, RoundingMode.HALF_EVEN).floatValue();

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        map.put("pointSum", sum);

        return map;
    }

    @Override
    public List<XhyPoint> getPointListByUId(Integer shId, Long uId, Integer year, Integer pointType,
                                            String keyword, Integer autoType) {
        return getPointListByUId(shId, uId, year, pointType, keyword, autoType, false);
    }

    @Override
    public List<XhyPoint> getPointListByUId(Integer shId, Long uId, Integer year, Integer pointType,
                                            String keyword, Integer autoType, boolean onlyValid) {
        String startTime = null, endTime = null;
        if (year != null) {
            startTime = year + "-01-01";
            endTime = (year + 1) + "-01-01";
        }
        return pointMapper.getPointListByUId(shId, uId, pointType, keyword, startTime, endTime, autoType, onlyValid);
    }

    @Override
    public Map<Integer, XhyPointRule> getRuleByIds(List<Integer> ruleIds) {
        if (ruleIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyPointRule.class);
        example.or().andIn("id", ruleIds);
        return pointRuleMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyPointRule::getId, e -> e));
    }

    @Override
    public XhyPointRule getRuleDetail(Integer id) {
        return pointRuleMapper.selectByPrimaryKey(id);
    }

    @Override
    public XhyPointRule getRuleDetail(Integer id, Integer shId) {
        XhyPointRule pointRule = pointRuleMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (pointRule == null || Boolean.TRUE.equals(pointRule.getDeleted())) {
            throw new ValidateException("积分规则不存在！");
        }
        return pointRule;
    }

    public List<XhyPointRelation> findByRuleId(Integer shId, Integer ruleId) {
        ZPExample example = new ZPExample(XhyPointRelation.class);
        example.or().andEqualTo("shId", shId).andEqualTo("pointRuleId", ruleId).andEqualTo("deleted", false);
        return pointRelationMapper.selectByExample(example);
    }

    @Override
    public void deleteRule(Integer id, Integer shId) {
        XhyPointRule pointRule = getRuleDetail(id, shId);
        List<XhyPointRelation> relations = findByRuleId(pointRule.getShId(), id);
        if (CollUtil.isNotEmpty(relations)) {
            throw new ValidateException("当前规则正在被使用，不能删除");
        } else {
            XhyGlobalScoreConfig scoreConfig = scoreConfigMapper.selectByPrimaryKey(pointRule.getShId());
            if (id.equals(scoreConfig.getArticleLikes()) || id.equals(scoreConfig.getArticleView()) || id.equals(scoreConfig.getComment())
                    || id.equals(scoreConfig.getLogin()) || id.equals(scoreConfig.getMemberPay()) || id.equals(scoreConfig.getMemberCardConcat())
                    || id.equals(scoreConfig.getSupplyDemand()) || id.equals(scoreConfig.getDonate())) {
                throw new ValidateException("当前规则正在被使用，不能删除");
            }
        }
        pointRuleMapper.logicDeleteById(id);
    }

    @Override
    public Float calPoint(ScoreRuleDto scoreRuleDto, Integer shId) {
        XhyPointRule pointRule = getRuleDetail(scoreRuleDto.getRuleId(), shId);
        ScoreRuleBo scoreRuleBo = new ScoreRuleBo();
        BeanUtils.copyProperties(scoreRuleDto, scoreRuleBo);
        scoreRuleBo.setXhyPointRule(pointRule);
        scoreRuleBo.setShId(pointRule.getShId());
        ScoreRuleTypeEnum ruleTypeEnum = ScoreRuleTypeEnum.getByType(pointRule.getScoreRuleType());
        AssertUtils.error(ruleTypeEnum == null, "规则类型错误");
        ScoreRuleStrategy strategy = scoreRuleFactory.getByType(ruleTypeEnum);
        return strategy.calScore(scoreRuleBo);
    }

    @Override
    public void updatePoint(XhyPoint record) {
        Float score = calScore(record);
        if (score > 0) {
            record.setPoint(score);
            pointMapper.updateByPrimaryKeySelective(record);
        } else {
            throw new ValidateException("积分已达到设置的上限，保存失败！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePoint(List<PointVo> pointVoList, Integer shId) {
        AssertUtils.error(CollUtil.isEmpty(pointVoList), "积分记录不能为空");
        List<Long> ids = pointVoList.stream().map(PointVo::getId).distinct().collect(Collectors.toList());

        // 批量删除必须先确认所有积分记录都属于当前租户，避免借 id 跨租户删除
        ZPExample countExample = new ZPExample(XhyPoint.class);
        countExample.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", ids);
        AssertUtils.error(pointMapper.selectCountByExample(countExample) != ids.size(), "积分记录不存在或不属于当前协会");

        ZPExample example = new ZPExample(XhyPoint.class);
        example.or().andEqualTo("shId", shId).andIn("id", ids);
        XhyPoint point = new XhyPoint();
        point.setDeleted(true);
        pointMapper.updateByExampleSelective(point, example);
    }

    public List<XhyPointRule> findByType(Integer shId, Integer pointType) {
        ZPExample example = new ZPExample(XhyPointRule.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("pointType", pointType);
        return pointRuleMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> excelImport(Integer shId, MultipartFile file, Integer type) throws IOException {
        List<Integer> memberErrors = new ArrayList<>();
        List<Integer> otherErrors = new ArrayList<>();
        List<Integer> noDataList = new ArrayList<>();
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), UserPointImportDto.class, new UserPointImportListener(this,
                memberErrors, pointImportLookupSpi, shId, otherErrors, noDataList, type));
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.headRowNumber(2);
        read.sheet().doReadSync();
        List<Integer> memberErrorList = memberErrors.stream().distinct().collect(Collectors.toList());
        List<Integer> otherErrorList = otherErrors.stream().distinct().collect(Collectors.toList());
        List<Integer> noDataErrorList = noDataList.stream().distinct().collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("memberErrorList", memberErrorList);
        result.put("otherErrorList", otherErrorList);
        result.put("noDataErrorList", noDataErrorList);
        result.put("memberErrorNum", memberErrorList.size());
        result.put("otherErrorNum", otherErrorList.size());
        result.put("noDateErrorNum", noDataErrorList.size());
        result.put("totalErrorNum", memberErrorList.size() + otherErrorList.size() + noDataErrorList.size());
        return result;
    }

    @Override
    public XhyGlobalScoreConfig getScoreConfig(Integer shId) {
        return scoreConfigMapper.selectByPrimaryKey(shId);
    }

    /**
     * 特别注意：字段为空则会清空数据
     */
    @Override
    public void updateScoreConfigWithOutSelective(XhyGlobalScoreConfig scoreConfig) {
        scoreConfigMapper.updateByPrimaryKey(scoreConfig);
    }

    @EventListener(ChamberInitEvent.class)
    public void initConfig(ChamberInitEvent event) {
        XhyGlobalScoreConfig scoreConfig = new XhyGlobalScoreConfig();
        scoreConfig.setId(event.getChamberBo().getId());
        scoreConfigMapper.insertSelective(scoreConfig);
    }

    @Override
    public String excelExport(Integer shId, Integer type, Integer year) {
        List<UserPointExportDto> list = pointMapper.getPointExportListByShId(shId, year, type);
        if (list.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        Date now = new Date();
        list.forEach(item -> item.setStatus(getPointStatus(item.getExpireTime(), now)));

        List<MemberPointVo> pointList = null;
        if (type == PointTypeEnum.MEMBER_POINT.getType()) {
            pointList = pointMapper.getMemberPointListByShId(shId, null, year, type, 0, null);
        } else {
            pointList = pointMapper.getUserPointListByShId(shId, null, year, type, 0);
        }

        String sheetName = PointTypeEnum.getByType(type).getTypeName();

        //处理积分总和数据
        pointList.forEach(e -> {
            e.setTotalPoint(e.getScore());
        });
        List<MemberPointVo> sortTotalPointDto = pointList.stream()
                .sorted(Comparator.comparing(MemberPointVo::getScore).reversed()).collect(Collectors.toList());
        List<UserPointVo> userPointVos = sortTotalPointDto.stream().map(e -> {
            UserPointVo userPointVo = new UserPointVo();
            BeanUtils.copyProperties(e, userPointVo);
            return userPointVo;
        }).collect(Collectors.toList());
        List<FixedSheetData> dtoList = new ArrayList<>();
        FixedSheetData infoDto = new FixedSheetData();
        FixedSheetData totalPointDto = new FixedSheetData();
        infoDto.setData(list);
        infoDto.setSheetName(sheetName);
        infoDto.setClazz(UserPointExportDto.class);
        totalPointDto.setSheetName("积分排行榜");
        totalPointDto.setData(type != PointTypeEnum.MEMBER_POINT.getType() ? userPointVos : sortTotalPointDto);
        totalPointDto.setClazz(type != PointTypeEnum.MEMBER_POINT.getType() ? UserPointVo.class : MemberPointVo.class);
        dtoList.add(totalPointDto);
        dtoList.add(infoDto);

        byte[] bytes = ExcelUtils.writeExcel(dtoList);
        return cosClientUtils.uploadFile(bytes, shId, sheetName, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String getPointStatus(Date expireTime, Date now) {
        if (expireTime == null) {
            return "永久有效";
        }
        return expireTime.after(now) ? "有效" : "已过期";
    }

    @Override
    public void batchInsertActive(List<XhyPoint> pointList) {
        if (CollUtil.isEmpty(pointList)) {
            return;
        }
        batchInsertActiveWithScoreConfig(pointList, getScoreConfig(pointList.get(0).getShId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsertActiveWithScoreConfig(List<XhyPoint> pointList, XhyGlobalScoreConfig scoreConfig) {
        if (CollUtil.isEmpty(pointList)) {
            return;
        }
        Date now = new Date();
        for (XhyPoint point : pointList) {
            point.setId(SequenceUtils.getLongSequence());
            initializePointMetadata(point, scoreConfig, now);
        }
        pointMapper.batchInsertSelectiveWithoutGeneratedKeys(pointList);
    }

    @Override
    public Float sumPointByYear(Integer shId, Long uId, Integer year, Integer pointType) {
        return pointMapper.getValidPointSum(shId, uId, year, pointType);
    }

    @Override
    public Float sumPointByYear(Integer shId, Long uId, Integer year, Integer pointType, Integer ruleId) {
        return pointMapper.getPointSum(shId, uId, year, pointType, ruleId);
    }

    @Override
    public Float sumPointByUniqueKey(Integer shId, Long uId, Long uniqueKey, Integer pointType, Integer ruleId) {
        return pointMapper.sumPointByUniqueKey(shId, uId, uniqueKey, pointType, ruleId);
    }

    @Override
    public Float sumPointByContent(Integer shId, Long uId, String content, Integer pointType, Integer ruleId) {
        return pointMapper.sumPointByContent(shId, uId, content, pointType, ruleId);
    }


    @Override
    public Map<String, Object> getPointListByShId(Integer shId, Integer pointType, Integer page, Integer limit,
                                                  String keyword, Integer year, Integer searchType, Integer branchId,
                                                  Integer expertStatus, Boolean includeZeroPoint) {
        PageHelper.startPage(page, limit);
        List<MemberPointVo> list = null;
        if (pointType == PointTypeEnum.MEMBER_POINT.getType()) {
            // 后台台账要列全员（0 分也要能加分）；官网/PC 榜单只列有积分的会员，0 分不占名次
            if (Boolean.TRUE.equals(includeZeroPoint)) {
                list = pointMapper.getMemberPointListByShId(shId, keyword, year, pointType, searchType, branchId);
            } else {
                list = pointMapper.getMemberPointRankListByShId(shId, keyword, year, pointType, searchType);
            }
        } else if (Boolean.TRUE.equals(includeZeroPoint)) {
            // 后台积分列表：把无积分记录的人也查出来，便于手动加分（禅道 #4026）
            list = pointMapper.getUserPointListIncludeZeroByShId(shId, keyword, year, pointType, searchType, expertStatus);
        } else {
            // 官网积分查询、积分导出等场景：只查有积分记录的人，保持原行为
            list = pointMapper.getUserPointListByShId(shId, keyword, year, pointType, searchType);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));

        return map;
    }


    @Override
    public Map<String, Object> getWxChamberDegreeList(Integer shId, Integer pointType, Long memberId, Long userId, Integer page,
                                                      Integer size, String companyName, Integer year) {
        Map<String, Object> map = new HashMap<>();

        PageHelper.startPage(page, size);
        List<MemberPointVo> userList;
        MemberPointVo memberPointVo;
        if (pointType == PointTypeEnum.MEMBER_POINT.getType()) {
            // 对外榜单只列有积分的会员（0 分不占名次）；后台台账仍用 getMemberPointListByShId 的全员口径
            userList = pointMapper.getMemberPointRankListByShId(shId, companyName, year, pointType, 0);
            memberPointVo = pointMapper.getPointRankByMemberId(shId, memberId, year, pointType);
        } else {
            userList = pointMapper.getUserPointListByShId(shId, companyName, year, pointType, 0);
            memberPointVo = pointMapper.getPointRankByUserId(shId, userId, year, pointType);
        }

        //兼容老的小程序 20240904
        if (CollUtil.isNotEmpty(userList)) {
            userList.forEach(e -> {
                e.setCompanyName(e.getMemberName());
                e.setUsername(e.getMemberName());
            });
        }

        int total = ((int) PageInfo.of(userList).getTotal());
        map.put("list", userList);
        map.put("sort", memberPointVo == null ? total + 1 : memberPointVo.getSort());
        map.put("myDegree", memberPointVo == null ? 0 : memberPointVo.getTotalPoint());
        map.put("total", total);
        return map;
    }

    @Override
    public Map<String, Object> getRuleList(Integer shId, String title, Integer pointType, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyPointRule> ruleList = getRuleList(shId, pointType, title);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", ruleList);
        map.put("total", ((int) PageInfo.of(ruleList).getTotal()));
        return map;
    }

    public void checkTitleExist(Integer shId, String title, Integer ruleId) {
        ZPExample example = new ZPExample(XhyPointRule.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("title", title);
        if (ruleId != null) {
            criteria.andNotEqualTo("id", ruleId);
        }
        XhyPointRule pointRule = pointRuleMapper.selectByExampleLimitOne(example);
        AssertUtils.error(pointRule != null, "规则名称已存在");
    }

    @Override
    public void addRule(XhyPointRule rule) {

        checkTitleExist(rule.getShId(), rule.getTitle(), null);

        rule.setCreateTime(new Date());
        rule.setUpdateTime(new Date());
        pointRuleMapper.insertSelective(rule);
    }

    @Override
    public void updateRule(XhyPointRule rule) {
        // 先按登录租户确认规则归属，再用同一 shId 做重名校验
        getRuleDetail(rule.getId(), rule.getShId());
        checkTitleExist(rule.getShId(), rule.getTitle(), rule.getId());

        rule.setUpdateTime(new Date());
        pointRuleMapper.updateByPrimaryKeySelective(rule);
        if (rule.getScoreLimit() == null) {
            pointRuleMapper.cleanScoreLimit(rule.getId());
        }
    }

    @Override
    public List<XhyPointRule> getRuleList(Integer shId, Integer pointType, String title) {
        ZPExample example = new ZPExample(XhyPointRule.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (pointType != null) {
            criteria.andEqualTo("pointType", pointType);
        }
        if (CommonUtil.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        return pointRuleMapper.selectByExample(example);
    }

    @Override
    public XhyPointRelation findBySubjectId(Long subjectId, Integer subjectType) {
        ZPExample example = new ZPExample(XhyPointRelation.class);
        example.and().andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
        return pointRelationMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Long,Integer> findBySubjectIds(List<? extends Number> subjectIds, Integer subjectType) {
        ZPExample example = new ZPExample(XhyPointRelation.class);
        example.and().andIn("subjectId", subjectIds)
                .andEqualTo("subjectType", subjectType).andEqualTo("deleted", false);
        return pointRelationMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyPointRelation::getSubjectId, XhyPointRelation::getPointRuleId));
    }

    @Override
    public void clearPointRelation(Long subjectId, UserPointEnum userPointEnum) {
        if (userPointEnum != null) {
            pointRelationMapper.clearPointRelation(subjectId, userPointEnum.getAutoType());
        }
    }

    @Override
    public void addPointRelation(Integer pointRuleId, Long subjectId, UserPointEnum userPointEnum) {
        if (pointRuleId == null) {
            clearPointRelation(subjectId, userPointEnum);
        } else {
            XhyPointRelation relation = findBySubjectId(subjectId, userPointEnum.getAutoType());
            if (relation == null) {
                relation = new XhyPointRelation();
                relation.setPointRuleId(pointRuleId);
                relation.setSubjectId(subjectId);
                relation.setSubjectType(userPointEnum.getAutoType());
                pointRelationMapper.insertSelective(relation);
            } else if (!relation.getPointRuleId().equals(pointRuleId)) {
                relation.setPointRuleId(pointRuleId);
                pointRelationMapper.updateByPrimaryKeySelective(relation);
            }
        }
    }

    @DataSource(DataSourceType.WRITE)
    @Override
    public XhyPoint findPointByUniqueKey(Integer shId, Long uId, Long subjectId, Integer pointType, Integer ruleId) {
        ZPExample example = new ZPExample(XhyPoint.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("pointType", pointType)
                .andEqualTo("ruleId", ruleId).andEqualTo("deleted", false).andEqualTo("uniqueKey", subjectId);
        if (pointType == PointTypeEnum.MEMBER_POINT.getType()) {
            criteria.andEqualTo("memberId", uId);
        } else {
            criteria.andEqualTo("userId", uId);
        }
        return pointMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updatePointContent(Long id, String content, Integer shId) {
        XhyPoint exist = pointMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(exist == null || Boolean.TRUE.equals(exist.getDeleted()), "积分记录不存在！");

        XhyPoint point = new XhyPoint();
        point.setContent(content);
        point.setUpdateTime(new Date());
        // 更新条件继续带 sh_id，避免校验与更新之间被跨租户替换
        ZPExample example = new ZPExample(XhyPoint.class);
        example.createCriteria().andEqualTo("id", id).andEqualTo("shId", shId);
        pointMapper.updateByExampleSelective(point, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePointExpire(Integer shId, List<Long> pointIds, Date expireTime) {
        AssertUtils.error(shId == null || CollUtil.isEmpty(pointIds), "积分有效期参数不完整");
        AssertUtils.error(pointIds.stream().anyMatch(Objects::isNull), "积分记录不能为空");
        AssertUtils.error(new HashSet<>(pointIds).size() != pointIds.size(), "积分记录不能重复");

        ZPExample example = new ZPExample(XhyPoint.class);
        example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", pointIds);
        int count = pointMapper.selectCountByExample(example);
        AssertUtils.error(count != pointIds.size(), "积分记录不存在或不属于当前商会");

        // selective 更新会跳过 null，清空有效期须走显式 SQL
        int updatedCount = pointMapper.updateExpireTime(shId, pointIds, expireTime, new Date());
        AssertUtils.error(updatedCount != pointIds.size(), "积分有效期修改失败，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commitPointApply(XhyPointApply pointApply) {
        //首次提交
        if (pointApply.getId() == null) {
            submit(pointApply);
        } else {
            //驳回重填
            XhyPointApply exist = pointApplyMapper.selectByPrimaryKey(pointApply.getId());
            AssertUtils.error(exist == null, "申请记录不存在！");
            pointApplyMapper.updateByPrimaryKeySelective(pointApply);
            if (exist.getProcessId() == null) {
                return;
            }
            processApplicationService.audit(new ProcessAuditDto(exist.getProcessId(), pointApply.getApplyUser(), 1, ""));
        }
    }

    private void submit(XhyPointApply pointApply) {
        //获取积分类型 根据类型判断流程
        XhyPointRule pointRule = getRuleDetail(Math.toIntExact(pointApply.getRuleId()));
        if(pointRule == null) {
            throw new ValidateException("积分规则不存在！");
        }
        PointTypeEnum pointTypeEnum = PointTypeEnum.getByType(pointRule.getPointType());

        pointApply.setId(SequenceUtils.getLongSequence());
        pointApplyMapper.insertSelective(pointApply);
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(pointApply.getShId());
        Integer processTemplate = pointTypeEnum == PointTypeEnum.MEMBER_POINT
                ? processConfig.getMemberPointApply()
                : processConfig.getExpertPointApply();

        //如果存在流程则发起流程
        if(processTemplate != null && processTemplate != 0) {
            XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
                    .shId(pointApply.getShId()).subjectId(pointApply.getId())
                    .processType(ProcessTypeEnum.POINT_APPLY.getType())
                    .processTemplateId(processTemplate)
                    .applyUserId(pointApply.getApplyUser()).build());

            pointApply.setProcessId(process.getId());
            pointApplyMapper.updateByPrimaryKeySelective(pointApply);
        }else{
            //未配置流程则直接添加积分
            audit(pointApply.getId(), 1, "不审核直接加分");
        }
    }

    @Override
    public void audit(Long subjectId, int auditStatus, String remark) {
        XhyPointApply pointApply = pointApplyMapper.selectByPrimaryKey(subjectId);
        pointApply.setAuditStatus(auditStatus);
        pointApply.setRemark(remark);
        pointApplyMapper.updateByPrimaryKeySelective(pointApply);

        if (auditStatus == 1) {
            XhyPointRule pointRule = pointRuleMapper.selectByPrimaryKey(pointApply.getRuleId());
            XhyPoint point = new XhyPoint();
            point.setShId(pointRule.getShId());
            point.setPointType(pointRule.getPointType());
            point.setRuleId(pointRule.getId());
            point.setPoint(pointApply.getPoint());
            point.setContent(pointApply.getContent());
            point.setEventTime(pointApply.getEventTime());
            point.setUserId(pointApply.getApplyUser());
            point.setMemberId(pointApply.getApplyMemberId());
            addPoint(point, true);
        }
    }

    @Override
    public Map<String, Object> getApplyRecords(Integer shId, Integer pointType, Long userId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyPointApply.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("applyUser", userId)
                .andEqualTo("deleted", false);

        // 如果指定了pointType，需要根据xhy_point_rule_new表的pointType进行筛选
        if (pointType != null) {
            List<XhyPointRule> rules = findByType(shId, pointType);
            if (CollUtil.isEmpty(rules)) {
                // 如果没有符合条件的规则，返回空结果
                Map<String, Object> map = new HashMap<>(2);
                map.put("list", new ArrayList<>());
                map.put("total", 0);
                return map;
            }
            List<Long> ruleIdLongs = rules.stream().map(e -> Long.valueOf(e.getId())).collect(Collectors.toList());
            criteria.andIn("ruleId", ruleIdLongs);
        }

        example.setOrderByClause("create_time desc");
        List<XhyPointApply> pointApplies = pointApplyMapper.selectByExample(example);
        List<Long> processIds = pointApplies.stream().map(XhyPointApply::getProcessId)
                .filter(Objects::nonNull)
                .filter(e -> e > 0)
                .collect(Collectors.toList());
        Map<Long, ProcessUserBo> operateUserInfo = processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
        pointApplies.forEach(e -> e.setProcessUserBo(operateUserInfo.get(e.getProcessId())));

        Map<String,Object> map = new HashMap<>(2);
        map.put("list", pointApplies);
        map.put("total",((int) PageInfo.of(pointApplies).getTotal()));
        return map;
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds) {
        ZPExample example = new ZPExample(XhyPointApply.class);
        example.createCriteria().andEqualTo("shId", shId).andIn("id", applyIds)
                .andEqualTo("deleted", false);
        List<XhyPointApply> pointApplies = pointApplyMapper.selectByExample(example);

        return pointApplies.stream().collect(Collectors.toMap(XhyPointApply::getId, XhyPointApply::getContent));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return pointApplyMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    @Override
    public XhyPointApply getApplyInfo(Long applyId) {
        XhyPointApply pointApply = pointApplyMapper.selectByPrimaryKey(applyId);
        ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(pointApply.getShId(), pointApply.getProcessId());
        pointApply.setProcessUserBo(processUserBo);
        return pointApply;
    }

    @Override
    public XhyPointApply getApplyInfo(Long applyId, Integer shId) {
        XhyPointApply pointApply = pointApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        AssertUtils.error(pointApply == null, "积分申请不存在！");
        ProcessUserBo processUserBo = processApplicationService.getCurOperateUserInfo(pointApply.getShId(), pointApply.getProcessId());
        pointApply.setProcessUserBo(processUserBo);
        return pointApply;
    }

    @Override
    public Map<String, Float> getMemberPointInfo(Integer shId, Long userId, Long memberId) {
        int year = DateUtil.thisYear();
        Float activeDegree = sumPointByYear(shId, userId, year, 1);
        Float contributionPoint = sumPointByYear(shId, memberId, year, 2);
        Map<String, Float> map = new HashMap<>(2);
        map.put("activeDegree", activeDegree);
        map.put("contributionPoint", contributionPoint);
        return map;
    }

}
