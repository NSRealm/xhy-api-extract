package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyContinueEducationMapper;
import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.dao.XhyTrainingPackageCourseMapper;
import com.shy.db.dao.XhyTrainingPackageMapper;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dto.ContinueEducationSignUserSearchDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExaminationResultVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 继续教育服务类
 * @createTime 2026年01月21日 09:56:00
 */
@Service
public class ContinueEducationServiceImpl implements ContinueEducationService {

    /** 与 console 继续教育报名列表 CustomTableColumn sub-type 一致 */
    private static final int SIGN_LIST_SUB_TYPE = 20;

    @Resource
    private XhyContinueEducationMapper continueEducationMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private FormService formService;
    @Resource
    private XhySignUpInfoMapper signUpInfoMapper;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Resource
    private XhyTrainingPackageMapper trainingPackageMapper;
    @Resource
    private XhyTrainingPackageCourseMapper packageCourseMapper;
    @Resource
    private TrainingService trainingService;
    @Resource
    private ExaminationService examinationService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private TrainingSignUserService trainingSignUserService;
    @Resource
    private SignUpRequestService signUpRequestService;
    @Resource
    private SignUpNonActivityListService signUpNonActivityListService;

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size, String title, Integer eduYear, boolean needOnline) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyContinueEducation.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (eduYear != null) {
            criteria.andEqualTo("eduYear", eduYear);
        }
        if (needOnline) {
            criteria.andEqualTo("publishStatus", 1);
        }
        
        example.setOrderByClause("create_time desc");
        List<XhyContinueEducation> list = continueEducationMapper.selectByExample(example);
        
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public XhyContinueEducation getDetail(Long id, Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyContinueEducation.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhyContinueEducation education = continueEducationMapper.selectByExampleLimitOne(example);
        AssertUtils.error(education == null, "未找到详情信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(id, 5);

        education.setSignUpInfo(signUpInfo);
        if (userId != null && userId > 0) {
            int registerCount = signUpRequestService.getSignUpRegisterCount(userId, signUpInfo.getId());
            education.setRegisterCount(registerCount);
        }
        return education;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(XhyContinueEducation continueEducation) {
        continueEducation.setId(SequenceUtils.getLongSequence());
        continueEducationMapper.insertSelective(continueEducation);
        //保存报名配置
        addSignUpInfo(continueEducation);
        return continueEducation.getId();
    }

    /**
     * 继续教育保存时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用上游实体）。
     */
    public void addSignUpInfo(XhyContinueEducation continueEducation) {
        XhySignUpInfo signUpInfo = continueEducation.getSignUpInfo();
        signUpInfo.setSubjectId(continueEducation.getId());
        signUpInfo.setType(SignUpTypeEnum.CONTINUE_EDUCATION.getType());
        signUpInfo.setTitle(continueEducation.getTitle());
        signUpInfo.setId(SequenceUtils.getLongSequence());
        signUpInfo.setCreateTime(new Date());
        Long formId = formService.initForm(continueEducation.getShId(), SubjectEnum.TRAINING_EXAM, 1);
        signUpInfo.setFormId(formId);

        signUpInfoMapper.insertSelective(signUpInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(XhyContinueEducation continueEducation) {
        XhySignUpInfo signUpInfo = continueEducation.getSignUpInfo();
        signUpInfo.setTitle(continueEducation.getTitle());
        signUpInfoService.updateById(signUpInfo);
        signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
        continueEducationMapper.updateByPrimaryKeySelective(continueEducation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long id) {
        continueEducationMapper.logicDeleteById(id);
        signUpInfoService.deleteBySubjectId(id, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Long id, Boolean publishStatus) {
        XhyContinueEducation continueEducation = new XhyContinueEducation();
        continueEducation.setId(id);
        continueEducation.setPublishStatus(publishStatus);
        continueEducation.setUpdateTime(new Date());
        continueEducationMapper.updateByPrimaryKeySelective(continueEducation);
    }

    @Override
    public List<XhyTrainingPackage> getPackageList(Long educationId, Integer shId) {
        ZPExample example = new ZPExample(XhyTrainingPackage.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("educationId", educationId)
                .andEqualTo("deleted", false);
        example.setOrderByClause("sort_order, create_time");
        return trainingPackageMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addPackage(XhyTrainingPackage packageEntity) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(packageEntity.getShId(), packageEntity.getEducationId());
        XhySignUpFee signUpFee = new XhySignUpFee();
        signUpFee.setFeeType(0);
        signUpFee.setShId(packageEntity.getShId());
        signUpFee.setFeeName(packageEntity.getTitle());
        signUpFee.setSuId(signUpInfo.getId());
        signUpFee.setMemberFee(packageEntity.getMemberFee());
        signUpFee.setNoMemberFee(packageEntity.getNoMemberFee());
        signUpFeeService.createFee(signUpFee);

        packageEntity.setId(SequenceUtils.getLongSequence());
        packageEntity.setFeeId(signUpFee.getId());
        trainingPackageMapper.insertSelective(packageEntity);

        return packageEntity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePackage(XhyTrainingPackage packageEntity) {
        packageEntity.setUpdateTime(new Date());
        trainingPackageMapper.updateByPrimaryKeySelective(packageEntity);
        if (packageEntity.getFeeId() == null) {
            return;
        }
        XhySignUpFee signUpFee = new XhySignUpFee();
        signUpFee.setId(packageEntity.getFeeId());
        signUpFee.setFeeName(packageEntity.getTitle());
        signUpFee.setMemberFee(packageEntity.getMemberFee());
        signUpFee.setNoMemberFee(packageEntity.getNoMemberFee());
        signUpFeeService.updateFee(signUpFee);
        //处理套餐包含的培训
        List<Long> courseIds = getPackageCourseIds(packageEntity.getId(), packageEntity.getShId());
        List<Long> updateCourseIds = packageEntity.getCourseIds();
        List<Long> deleteCourseIds = courseIds.stream().filter(e -> !updateCourseIds.contains(e))
                .collect(Collectors.toList());
        AtomicInteger sort = new AtomicInteger(courseIds.size() - deleteCourseIds.size());
        List<XhyTrainingPackageCourse> addCourses = updateCourseIds.stream().filter(e -> !courseIds.contains(e))
                .map(e ->{
                    XhyTrainingPackageCourse  packageCourse = new XhyTrainingPackageCourse();
                    packageCourse.setId(SequenceUtils.getLongSequence());
                    packageCourse.setCourseId(e);
                    packageCourse.setShId(packageEntity.getShId());
                    packageCourse.setPackageId(packageEntity.getId());
                    packageCourse.setSortOrder(sort.incrementAndGet());
                    return packageCourse;
                }).collect(Collectors.toList());
        if (!addCourses.isEmpty()) {
            packageCourseMapper.batchInsertSelectiveWithoutGeneratedKeys(addCourses);
        }
        deletePackageCourse(packageEntity.getShId(), packageEntity.getId(), deleteCourseIds);
    }

    private void deletePackageCourse(Integer shId, Long packageId, List<Long> deleteCourseIds) {
        if (deleteCourseIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyTrainingPackageCourse.class);
        example.and().andEqualTo("shId", shId).andEqualTo("packageId", packageId)
                .andIn("courseId", deleteCourseIds);
        XhyTrainingPackageCourse record = new  XhyTrainingPackageCourse();
        record.setDeleted(true);
        packageCourseMapper.updateByExampleSelective(record, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePackage(Long packageId) {
        XhyTrainingPackage trainingPackage = trainingPackageMapper.selectByPrimaryKey(packageId);
        AssertUtils.error(trainingPackage == null, "未找到套餐信息");
        XhySignUpUser signUpUser = trainingSignUserService.getExistByFeeId(trainingPackage.getShId(), trainingPackage.getFeeId());
        AssertUtils.error(signUpUser != null, "套餐已有人购买，无法删除！");
        trainingPackageMapper.logicDeleteById(packageId);
    }

    @Override
    public XhyTrainingPackage packageDetail(Long packageId, Integer shId) {
        XhyTrainingPackage trainingPackage = trainingPackageMapper.selectByPrimaryKey(packageId);
        AssertUtils.error(trainingPackage == null, "未找到套餐信息！");
        XhySignUpFee signUpFee = signUpFeeService.getFeeById(trainingPackage.getFeeId());
        trainingPackage.setMemberFee(signUpFee.getMemberFee());
        trainingPackage.setNoMemberFee(signUpFee.getNoMemberFee());
        if (trainingPackage.getExaminationId() > 0) {
            ZpExamination examination = examinationService.getExaminationById(trainingPackage.getExaminationId());
            trainingPackage.setExaminationName(examination.getTitle());
        }
        List<ZpTrainingCourse> packageCourses = getPackageCourses(packageId, shId);
        trainingPackage.setCourseList(packageCourses);
        return trainingPackage;
    }

    private List<ZpTrainingCourse> getPackageCourses(Long packageId, Integer shId) {
        List<Long> courseIds = getPackageCourseIds(packageId, shId);
        List<ZpTrainingCourse> courses = trainingService.getCourseByIds(courseIds);
        Map<Long, ZpTrainingCourse> courseMap = courses.stream().collect(Collectors.toMap(ZpTrainingCourse::getId, e -> e));
        return courseIds.stream().map(courseMap::get).collect(Collectors.toList());
    }

    private List<Long> getPackageCourseIds(Long packageId, Integer shId) {
        ZPExample example = new ZPExample(XhyTrainingPackageCourse.class);
        example.or().andEqualTo("packageId", packageId).andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        example.setOrderByClause("sort_order, create_time desc");
        return packageCourseMapper.selectByExample(example).stream().map(XhyTrainingPackageCourse::getCourseId).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getCourseList(Integer shId, String title, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpTrainingCourse> packageCourses = trainingService.getPackageCourses(shId, title);
        Map<String, Object> map = new HashMap<>();
        map.put("list", packageCourses);
        map.put("total", ((int) PageInfo.of(packageCourses).getTotal()));
        return map;
    }

    @Override
    public List<ZpExamination> getExamList(Integer shId, String title) {
        return examinationService.getListByType(shId, title, 5);
    }

    @Override
    public void createCourse(ZpTrainingCourse course, Long userId) {
        course.setIsPackage(true);
        trainingService.createCourse(course,userId);
    }

    @Override
    public void updateCourse(ZpTrainingCourse course) {
        trainingService.updateCourse(course);
    }

    @Override
    public void createExamination(ZpExamination examination) {
        examination.setType(5);
        examinationService.createExamination(examination);
    }

    @Override
    public void updateExamination(ZpExamination examination) {
        // 继续教育考试也按 id + sh_id 校验，避免管理端按考试 id 修改其它协会配置。
        examinationService.getDetail(examination.getId(), examination.getShId());
        examinationService.updateExamination(examination);
    }

    @Override
    public Map<String, Object> signUserList(ContinueEducationSignUserSearchDto dto) {
        if (dto.getPage() == null) {
            dto.setPage(1);
        }
        if (dto.getSize() == null) {
            dto.setSize(10);
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(dto.getEducationId(), SignUpTypeEnum.CONTINUE_EDUCATION.getType());
        SignUpSearchBo bo = buildSignUpSearchBo(dto, signUpInfo, true);
        Map<String, Object> map = signUpNonActivityListService.getNonActivitySignUpList(bo, true);
        if (map == null) {
            map = new HashMap<>();
            map.put("list", Collections.emptyList());
            map.put("total", 0);
            return map;
        }
        @SuppressWarnings("unchecked")
        List<XhySignUpUser> users = (List<XhySignUpUser>) map.get("list");
        if (CollUtil.isNotEmpty(users)) {
            fillContinueEducationExamScores(dto.getShId(), users);
        }
        return map;
    }

    @Override
    public String exportSignUserList(ContinueEducationSignUserSearchDto dto, Long taskId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(dto.getEducationId(), SignUpTypeEnum.CONTINUE_EDUCATION.getType());
        SignUpSearchBo bo = buildSignUpSearchBo(dto, signUpInfo, false);
        List<XhySignUpUser> users = signUpNonActivityListService.listNonActivitySignUpUsers(bo);
        AssertUtils.error(CollUtil.isEmpty(users), "暂无数据！");
        fillContinueEducationExamScores(dto.getShId(), users);
        XhyContinueEducation education = getDetail(dto.getEducationId(), dto.getShId(), null);
        String exportTitle = StringUtils.isNotBlank(dto.getExportTitle()) ? dto.getExportTitle() : education.getTitle();
        return signUpNonActivityListService.nonActivitySignUserListForExport(bo, users, taskId, SIGN_LIST_SUB_TYPE,
                dto.getEducationId(), SignUpTypeEnum.CONTINUE_EDUCATION.getType(), dto.getColumnIds(),
                exportTitle, Boolean.TRUE.equals(dto.getNeedAttachments()));
    }

    private SignUpSearchBo buildSignUpSearchBo(ContinueEducationSignUserSearchDto dto, XhySignUpInfo signUpInfo, boolean withPage) {
        SignUpSearchBo bo = new SignUpSearchBo();
        bo.setShId(dto.getShId());
        if (withPage) {
            bo.setPage(dto.getPage());
            bo.setSize(dto.getSize());
        }
        bo.setKeyword(dto.getKeyword());
        bo.setSearchCondition(dto.getSearchCondition());
        bo.setSuId(signUpInfo.getId());
        bo.setFormId(signUpInfo.getFormId());
        bo.setRegistrationStatus(dto.getRegistrationStatus() != null ? dto.getRegistrationStatus() : 1);
        if (StringUtils.isBlank(dto.getSortField())) {
            bo.setSortField("registrationTime");
            bo.setSortType(StringUtils.isNotBlank(dto.getSortType()) ? dto.getSortType() : "desc");
        } else {
            bo.setSortField(dto.getSortField());
            bo.setSortType(StringUtils.isNotBlank(dto.getSortType()) ? dto.getSortType() : "desc");
        }
        return bo;
    }

    /**
     * 套餐 fee → 培训套餐上的 examinationId；该报名人本场正式考试多次记录取最高分（与培训列表规则一致，且限定为套餐对应考试）。
     */
    private void fillContinueEducationExamScores(Integer shId, List<XhySignUpUser> list) {
        List<Long> signUserIds = list.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<SignUserFeeDto> feeRows = signUpUserService.getFeeListBySignUserIds(shId, signUserIds);
        if (CollUtil.isEmpty(feeRows)) {
            return;
        }
        Map<Long, Long> signUserToFeeId = new HashMap<>();
        feeRows.stream()
                .filter(r -> r.getSignUserId() != null && r.getFeeId() != null)
                .sorted(Comparator.comparing(SignUserFeeDto::getSignUserId).thenComparing(SignUserFeeDto::getFeeId, Comparator.nullsFirst(Long::compareTo)))
                .forEach(r -> signUserToFeeId.putIfAbsent(r.getSignUserId(), r.getFeeId()));
        if (signUserToFeeId.isEmpty()) {
            return;
        }
        List<Long> feeIds = signUserToFeeId.values().stream().distinct().collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyTrainingPackage.class);
        example.and().andEqualTo("shId", shId).andIn("feeId", feeIds);
        List<XhyTrainingPackage> packages = trainingPackageMapper.selectByExample(example);
        Map<Long, Long> feeIdToExamId = new HashMap<>();
        for (XhyTrainingPackage p : packages) {
            if (p.getFeeId() != null && p.getExaminationId() != null) {
                feeIdToExamId.putIfAbsent(p.getFeeId(), p.getExaminationId());
            }
        }
        Map<Long, Long> signUserIdToExaminationId = new HashMap<>();
        signUserToFeeId.forEach((suId, feeId) -> {
            Long examId = feeIdToExamId.get(feeId);
            if (examId != null) {
                signUserIdToExaminationId.put(suId, examId);
            }
        });
        examinationService.setExaminationScoreForSignUsersByExamMap(list, signUserIdToExaminationId);
    }

    @Override
    public Map<String, Object> getExamResultList(Integer shId, Long educationId, Boolean pass, Integer examType, String keyword, Integer page, Integer size, String sortField, String sortType, Integer correctStatus) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, educationId);
        AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getType(), 5), "未找到报名事项");

        PageHelper.startPage(page, size);
        List<ExaminationResultVo> examinationResults = examinationService.getExamResultList(
                shId, signUpInfo.getId(), signUpInfo.getFormId(), pass, keyword,
                examType, sortField, sortType, null, correctStatus);

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(examinationResults).getTotal()));
        map.put("list", examinationResults);
        map.put("needCorrectCount", examinationService.countNeedCorrect(
                shId, signUpInfo.getId(), examType, null));

        map.put("showSignColumn", examinationService.hasSignConfirmResult(shId, signUpInfo.getId(), examType, null));

        return map;
    }

    private XhyTrainingPackage getTrainingPackage(Integer shId, Long userId, Long signUserId) {
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        AssertUtils.error(signUpUser == null || !Objects.equals(userId, signUpUser.getUserId()), "未找到报名信息！");
        List<SignUserFeeDto> feeDtoList = signUpUserService.getFeeListBySignUserId(shId, signUserId);
        AssertUtils.error(CollUtil.isEmpty(feeDtoList), "未找到报名费用！");
        Long feeId = feeDtoList.get(0).getFeeId();
        return getPackageByFee(shId, feeId);
    }

    @Override
    public ExaminationResultDto partakeExamination(Long educationId, Integer shId, Long userId, Integer examinationType) {
        return partakeExamination(educationId, shId, userId, examinationType, null);
    }

    @Override
    public ExaminationResultDto partakeExamination(Long educationId, Integer shId, Long userId, Integer examinationType, Long paperId) {
        XhyContinueEducation detail = getDetail(educationId, shId, null);
        XhySignUpUser lastSignUp = signUpUserService.getUserLastSignUp(shId, detail.getSignUpInfo().getId(), userId);
        if (lastSignUp == null || lastSignUp.getRegistrationStatus() != 1) {
            throw new BizException("您尚未报名成功，无法参与考试！");
        }
        XhyTrainingPackage trainingPackage = getTrainingPackage(shId, userId, lastSignUp.getId());
        return examinationService.partakeExamination(trainingPackage.getExaminationId(), shId, examinationType, userId, lastSignUp.getId(), paperId);
    }

    @Override
    public ZpTrainingCourse courseDetail(Integer shId, Long courseId) {
        return trainingService.getByIdWithFee(courseId, false);
    }

    @Override
    public XhyTrainingPackage getSignPackage(Integer shId, Long educationId, Long userId) {
        XhyContinueEducation detail = getDetail(educationId, shId, null);
        XhySignUpUser lastSignUp = signUpUserService.getUserLastSignUp(shId, detail.getSignUpInfo().getId(), userId);
        AssertUtils.error(lastSignUp == null, "未找到报名记录！");

        List<SignUserFeeDto> feeDtoList = signUpUserService.getFeeListBySignUserId(shId, lastSignUp.getId());
        AssertUtils.error(CollUtil.isEmpty(feeDtoList), "未找到报名费用！");
        Long feeId = feeDtoList.get(0).getFeeId();
        return getPackageByFee(shId, feeId);
    }

    private XhyTrainingPackage getPackageByFee(Integer shId, Long feeId) {
        ZPExample example = new ZPExample(XhyTrainingPackage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("feeId", feeId);
        return trainingPackageMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyContinueEducation> getByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyContinueEducation.class);
        example.and().andIn("id", ids).andEqualTo("deleted", false);
        return continueEducationMapper.selectByExample(example);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(XhyContinueEducation.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids);
        return continueEducationMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(e -> e.getId().toString(), XhyContinueEducation::getTitle));
    }
    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(13);
    }
}
