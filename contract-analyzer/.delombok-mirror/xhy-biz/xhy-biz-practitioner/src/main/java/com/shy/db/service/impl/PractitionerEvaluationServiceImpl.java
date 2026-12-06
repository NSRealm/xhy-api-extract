package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyPractitionerEvaluationLevelMapper;
import com.shy.db.dao.XhyPractitionerEvaluationRecordMapper;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dto.EvaluationRecordDto;
import com.shy.db.entity.*;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormService;
import com.shy.db.service.PractitionerEvaluationService;
import com.shy.db.service.PractitionerQueryService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PractitionerEvaluationServiceImpl implements PractitionerEvaluationService {

    private final XhyPractitionerEvaluationRecordMapper evaluationRecordMapper;

    private final XhyPractitionerMapper practitionerMapper;

    private final CompanyService companyService;

    private final XhyPractitionerEvaluationLevelMapper evaluationLevelMapper;

    // 只读服务（只依赖 mapper）：避免评价服务反向依赖 PractitionerService 形成 Bean 环（#4049）
    private final PractitionerQueryService practitionerQueryService;

    private final FormService formService;

    public PractitionerEvaluationServiceImpl(XhyPractitionerEvaluationRecordMapper evaluationRecordMapper,
                                             XhyPractitionerMapper practitionerMapper,
                                             CompanyService companyService,
                                             XhyPractitionerEvaluationLevelMapper evaluationLevelMapper,
                                             FormService formService,
                                             PractitionerQueryService practitionerQueryService) {
        this.evaluationRecordMapper = evaluationRecordMapper;
        this.practitionerMapper = practitionerMapper;
        this.companyService = companyService;
        this.evaluationLevelMapper = evaluationLevelMapper;
        this.formService = formService;
        this.practitionerQueryService = practitionerQueryService;
    }

    @Override
    public Map<String, Object> getEvaluationRecordList(Integer shId, Long practitionerId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyPractitionerEvaluationRecord> evaluationRecordList = getEvaluationRecordList(shId, practitionerId);

        // 给评价记录列表设置上单位名称
        setCompanyName(evaluationRecordList);

        //设置评价等级
        setLevel(shId, evaluationRecordList);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", evaluationRecordList);
        result.put("total", ((int) PageInfo.of(evaluationRecordList).getTotal()));
        return result;
    }

    @Override
    public void setLevel(Integer shId, List<XhyPractitionerEvaluationRecord> evaluationRecordList){
        if(CommonUtil.collectionIsNotNull(evaluationRecordList)){
            List<XhyPractitionerEvaluationLevel> levelList = getLevelList(shId);
            if(CommonUtil.collectionIsNotNull(levelList)){
                evaluationRecordList.forEach(e -> e.setLevelShow(levelList));
            }
        }
    }

    @Override
    public List<XhyPractitionerEvaluationLevel> getLevelList(Integer shId) {
        ZPExample example = new ZPExample(XhyPractitionerEvaluationLevel.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause(" min_point asc ");
        return evaluationLevelMapper.selectByExample(example);
    }

    @Override
    public void saveEvaluationLevel(XhyPractitionerEvaluationLevel evaluationLevel) {
        AssertUtils.error(evaluationLevel.getMaxPoint() < evaluationLevel.getMinPoint(), "最小分值不能大于最大分值");
        Date now = new Date();
        if(evaluationLevel.getId() == null){
            evaluationLevel.setCreateTime(now);
            evaluationLevel.setUpdateTime(now);
            evaluationLevel.setDeleted(false);
            evaluationLevel.setId(SequenceUtils.getLongSequence());
            evaluationLevelMapper.insertSelective(evaluationLevel);
        }else{
            // 编辑时先按租户校验等级归属，避免凭 id 改写其他租户的等级
            XhyPractitionerEvaluationLevel exists = evaluationLevelMapper.selectByPrimaryKeyWithTenant(
                    evaluationLevel.getId(), evaluationLevel.getShId());
            AssertUtils.error(exists == null, "评价等级不存在！");
            evaluationLevel.setUpdateTime(now);
            evaluationLevelMapper.updateByPrimaryKeySelective(evaluationLevel);
        }
    }

    @Override
    public void deleteLevel(Long id) {
        deleteLevel(id, null);
    }

    @Override
    public void deleteLevel(Long id, Integer shId) {
        if (shId != null) {
            XhyPractitionerEvaluationLevel level = evaluationLevelMapper.selectByPrimaryKeyWithTenant(id, shId);
            AssertUtils.error(level == null, "评价等级不存在！");
        }
        evaluationLevelMapper.logicDeleteById(id);
    }

    /**
     * 给评价记录列表设置上单位名称
     *
     * @param evaluationRecordList 评价记录
     */
    @Override
    public void setCompanyName(List<XhyPractitionerEvaluationRecord> evaluationRecordList) {
        if (evaluationRecordList == null || evaluationRecordList.isEmpty()) {
            return;
        }

        // 收集评价记录的单位id
        List<Long> companyIds = evaluationRecordList.stream()
                .map(XhyPractitionerEvaluationRecord::getCompanyId)
                .filter(e -> Objects.nonNull(e) && e > 0L)
                .collect(Collectors.toList());

        if (companyIds.isEmpty()) {
            return;
        }
        Map<Long, XhyCompany> companyIdMapCompany = companyService.getByIds(companyIds);
        for (XhyPractitionerEvaluationRecord eachRecord : evaluationRecordList) {
            XhyCompany company = companyIdMapCompany.getOrDefault(eachRecord.getCompanyId(), null);
            if (company == null) {
                continue;
            }

            eachRecord.setCompanyName(company.getCompanyName());
        }
    }

    private List<XhyPractitionerEvaluationRecord> getEvaluationRecordList(Integer shId, Long practitionerId) {
        ZPExample example = new ZPExample(XhyPractitionerEvaluationRecord.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        if (practitionerId != null) {
            example.and().andEqualTo("practitionerId", practitionerId);
        }
        example.setOrderByClause("create_time desc");

        return evaluationRecordMapper.selectByExample(example);
    }

    @Override
    public XhyPractitionerEvaluationRecord getEvaluationRecordDetail(Long recordId) {
        return getEvaluationRecordDetail(recordId, null);
    }

    @Override
    public XhyPractitionerEvaluationRecord getEvaluationRecordDetail(Long recordId, Integer shId) {
        XhyPractitionerEvaluationRecord evaluationRecord = shId == null
                ? evaluationRecordMapper.selectByPrimaryKey(recordId)
                : evaluationRecordMapper.selectByPrimaryKeyWithTenant(recordId, shId);
        if (evaluationRecord == null || Objects.equals(evaluationRecord.getDeleted(), true)) {
            throw new ValidateException("数据错误！");
        }
        return evaluationRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEvaluationRecord(Long recordId) {
        removeEvaluationRecord(recordId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEvaluationRecord(Long recordId, Integer shId) {
        XhyPractitionerEvaluationRecord theEvaluationRecord = shId == null
                ? evaluationRecordMapper.selectByPrimaryKey(recordId)
                : evaluationRecordMapper.selectByPrimaryKeyWithTenant(recordId, shId);
        if (theEvaluationRecord == null || Objects.equals(theEvaluationRecord.getDeleted(), true)) {
            return;
        }
        // 删除记录
        evaluationRecordMapper.logicDeleteById(recordId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commitEvaluationRecord(EvaluationRecordDto evaluationRecordDto) {
        Integer shId = evaluationRecordDto.getShId();
        Long practitionerId = evaluationRecordDto.getPractitionerId();
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        if (practitioner == null || Objects.equals(practitioner.getDeleted(), true)) {
            throw new ValidateException("未查询到该从业人员！");
        }
        // 从业记录不再自带 type，类型归属改从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = practitionerQueryService.getActorTypeRef(practitionerId);
        Long practitionerTypeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
        ActorTypeVo practitionerType = practitionerQueryService.getTypeInfo(practitionerTypeId);
        Long recordId = SequenceUtils.getLongSequence();
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setRecordId(recordId);
        answer.setAnswers(evaluationRecordDto.getFormAnswers());
        answer.setFormId(practitionerType.getEvaluationFormId());
        formService.saveAnswers(answer, false);


        XhyPractitionerEvaluationRecord newEvaluationRecord = new XhyPractitionerEvaluationRecord();
        newEvaluationRecord.setId(recordId);
        newEvaluationRecord.setShId(shId);
        newEvaluationRecord.setPractitionerId(practitionerId);
        newEvaluationRecord.setPractitionerTypeId(practitionerTypeId);
        newEvaluationRecord.setPoint(practitionerType.getBasePoint() + CommonUtil.nullZero(answer.getScore()));
        newEvaluationRecord.setCompanyId(evaluationRecordDto.getCompanyId());
        newEvaluationRecord.setEvaluationDescription(evaluationRecordDto.getEvaluationDescription());
        Date now = new Date();
        newEvaluationRecord.setCreateTime(now);
        newEvaluationRecord.setUpdateTime(now);
        newEvaluationRecord.setDeleted(false);
        evaluationRecordMapper.insertSelective(newEvaluationRecord);

    }

}
