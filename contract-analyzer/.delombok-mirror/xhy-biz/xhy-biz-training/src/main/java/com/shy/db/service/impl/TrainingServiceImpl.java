package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.*;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.*;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.dao.XhyTrainingSectionMapper;
import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.dto.SignUserFeeNameDto;
import com.shy.db.dto.TrainingSignUserSearchDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.CourseContentResolver;
import com.shy.db.service.support.TrainingCourseQuerySupport;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExaminationResultVo;
import com.shy.db.vo.PageRespVo;
import com.shy.db.vo.PcCourseHomeRowVo;
import com.shy.db.vo.TrainingUserVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/27
 */
@Service
public class TrainingServiceImpl implements TrainingService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TrainingServiceImpl.class);
    private static final int TRAINING_SIGN_LIST_SUB_TYPE = 21;
    @Autowired
    private ZpTrainingCourseMapper courseMapper;
    @Autowired
    private AdminService adminService;
    @Autowired
    private FormService formService;
    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;
    @Autowired
    private SignUpFeeService signUpFeeService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private TrainingSignUserService trainingSignUserService;
    @Autowired
    private TencentMeetingService tencentMeetingService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private CertService certService;
    @Autowired
    private OnlineClassroomService onlineClassroomService;
    // 课程/报名记录查询下沉后的支撑类：本类保留对外方法做转发，ExaminationServiceImpl 直接依赖它
    // （用于断开 ExaminationService ⇄ TrainingService 互注，见 #4049 环6）
    @Autowired
    private TrainingCourseQuerySupport trainingCourseQuerySupport;
    @Resource
    private CourseContentResolver courseContentResolver;
    @Resource
    private ExerciseService exerciseService;
    @Resource
    private UserPointService userPointService;
    @Autowired
    private XhyTrainingSectionMapper sectionMapper;
    @Autowired
    private ActivityWxacodeService wxacodeService;
    @Resource
    private ArticleInteractiveService articleInteractiveService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Resource
    private MemberClassHourService memberClassHourService;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private SignUpNonActivityListService signUpNonActivityListService;

    @Override
    public Map<String, Object> getCourseList(Integer shId, Integer publishStatus, String title, Integer page, Integer size, Integer tagId, Long userId) {
        //关键字
        if (StringUtils.isNotBlank(title)) {
            title = "%" + title + "%";
        }
        // 获取管理员类型与当前管理员id
        XhyAdmin user = adminService.getByUserId(userId);
        Integer isAdmin = user.getIsAdmin();
        PageHelper.startPage(page, size);
        List<ZpTrainingCourse> courses = courseMapper.getList(shId, publishStatus, title, tagId, isAdmin, userId);
        if (courses.isEmpty()) {
            return null;
        }
        setPayNum(shId, courses);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(courses).getTotal()));
        map.put("list", courses);
        return map;
    }

    private void setPayNum(Integer shId, List<ZpTrainingCourse> courses) {
        List<Long> courseIds = courses.stream().map(ZpTrainingCourse::getId).collect(Collectors.toList());
        List<TrainingExamRegisterCountBo> registerCountBos = trainingSignUserService.getUserCountBySubjectIds(courseIds, shId, 2);
        Map<Long, XhySignUpFee> feeMap = signUpInfoService.getFeeBySubjectIds(courseIds, 2);
        //浏览数
        Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 5, courseIds);
        Map<Long, Integer> map = registerCountBos.stream().collect(Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getRegisterCount));
        courses.forEach(e -> {
            e.setPayNum(map.getOrDefault(e.getId(), 0));
            XhySignUpFee signUpFee = feeMap.get(e.getId());
            if (signUpFee != null) {
                e.setNoMemberFee(signUpFee.getNoMemberFee());
                e.setFee(signUpFee.getMemberFee());
            }
            e.setViewCount(dataMap.getOrDefault(e.getId(), new ArticleInteractiveData()).getViews());
        });
    }

    /**
     * 小程序查询 需要过滤 截止时间
     */
    private List<ZpTrainingCourse> getTrainingCoursesByShId(Integer shId, Boolean publishStatus, String title, Boolean isWxApp, Integer tagId) {
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("isPackage", 0).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            if (publishStatus) {
                // 没到截止时间且 publishStatus 为上线
                example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
                example.and().andEqualTo("publishStatus", 1);
            } else {
                // 到了截止时间 或者 publishStatus 为下线
                example.and().andIsNotNull("endTime").andLessThanOrEqualTo("endTime", new Date()).orEqualTo("publishStatus", 0);
            }
        }
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (tagId != null && tagId == -1) {
            // 官网：仅无分类课程
            criteria.andCondition("(tag_id is null or tag_id = 0)");
        } else if (tagId != null && tagId > 0) {
            List<Integer> tagIds = resolveTagIdsForFilter(shId, tagId);
            String findInSet = tagIds.stream().map(id -> "FIND_IN_SET(" + id + ", tag_id)").collect(Collectors.joining(" or "));
            criteria.andCondition("(" + findInSet + ")");
        }
        if (isWxApp) {
            example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
        }
        example.setOrderByClause("sort_order");
        List<ZpTrainingCourse> courses = courseMapper.selectByExample(example);
        //列表置空富文本
        courses.forEach(e -> e.setDescription(null));
        return courses;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCourse(ZpTrainingCourse course, Long userId) {
        //设置创建者id
        course.setCreateUserId(userId);
        course.setTagId(CommonUtil.normalizeCsvIds(course.getTagId()));
        // 培训类型默认常规培训；学时年度在 validateTrainingTypeAndYear 里校验（继续教育必填、常规培训不带年度）
        if (course.getTrainingType() == null) {
            course.setTrainingType(TrainingTypeEnum.NORMAL.getType());
        }
        // 学时年度只有继续教育才有：常规培训在接口层也兜底清空，避免调用方绕过页面带年度入库
        if (TrainingTypeEnum.NORMAL.getType().equals(course.getTrainingType())) {
            course.setClassHourYear(null);
        }
        validateTrainingTypeAndYear(course.getTrainingType(), course.getClassHourYear());
        // 引用关系只能通过引用接口变更：新建课程一律按自有内容落库，防止绕过同协会/一级引用校验
        course.setContentSourceId(0L);
        int maxSort = getCourseMaxSort(course.getShId(), CommonUtil.firstCsvId(course.getTagId()));
        course.setSortOrder(maxSort + 1);
        course.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        course.setCreateTime(now);
        course.setUpdateTime(now);
        courseMapper.insertSelective(course);
        //章节
        if (CollUtil.isNotEmpty(course.getSections())) {
            course.getSections().forEach(e -> {
                e.setId(SequenceUtils.getLongSequence());
                e.setCourseId(course.getId());
                e.setShId(course.getShId());
            });
            sectionMapper.batchInsertSelectiveWithoutGeneratedKeys(course.getSections());
        }
        //打包课程不需要后续配置
        if (course.getIsPackage() != null && course.getIsPackage()) {
            return;
        }
        if (course.getSignUpInfo() == null) {
            throw new ValidateException("报名配置不能为空！");
        }
        addSignUpInfo(course);
        //积分规则
        userPointService.addPointRelation(course.getSignUpInfo().getPointRuleId(), course.getId(), UserPointEnum.ONLINE_CLASS_ROOM);
        //获取报名二维码
        wxacodeService.genCode(course.getShId(), WxCodeTypeEnum.WX_CODE_COURSE.getKey(), course.getId());
    }

    /**
     * 课程保存时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 training 实体）。
     */
    public void addSignUpInfo(ZpTrainingCourse course) {
        XhySignUpInfo signUpInfo = SignUpInfoAssembler.assemble(course.getSignUpInfo(), course.getShId(), course.getId(), course.getTitle(), course.getCertId());
        signUpInfo.setType(2);
        if (signUpInfo.getCertAwardCondition() == null) {
            signUpInfo.setCertAwardCondition(course.getExaminationId() != null && course.getExaminationId() > 0 ? 2 : 1);
        }
        validateCertAwardCondition(signUpInfo.getCertAwardCondition(), course.getExaminationId());
        Long formId = formService.initForm(course.getShId(), SubjectEnum.TRAINING_EXAM, 1);
        signUpInfo.setFormId(formId);
        signUpInfoMapper.insertSelective(signUpInfo);
        List<XhySignUpFee> feeList = course.getFeeList();
        signUpFeeService.addFeeList(feeList, signUpInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourse(ZpTrainingCourse course) {
        ZpTrainingCourse dbCourse = courseMapper.selectByPrimaryKey(course.getId());
        AssertUtils.error(dbCourse == null, "未找到课程！");
        // 归属按库校验：course.shId 由 controller 用登录态覆盖，课程不属于登录协会时一律按「未找到」拒绝
        AssertUtils.error(!Objects.equals(dbCourse.getShId(), course.getShId()), "未找到课程！");
        // 租户列不允许由保存接口改（校验通过即相等，置空后 selective 更新跳过该列）
        course.setShId(null);
        // 学时年度只有继续教育才有：常规培训保存时清空年度（请求未带类型时不动，兼容旧前端）
        if (TrainingTypeEnum.NORMAL.getType().equals(course.getTrainingType())) {
            course.setClassHourYear(null);
        }
        validateTrainingTypeAndYear(course.getTrainingType(), course.getClassHourYear());
        // 引用关系不能由课程保存直接改：置空后 selective 更新会跳过该列，保留库里已有引用
        course.setContentSourceId(null);
        // 软删标记只能由删除接口写：直接拒绝而非静默忽略——编辑接口写 deleted 会整段绕过 delete() 里的
        // 内容引用校验与报名、二维码、积分等清理，静默忽略又会让没升级的旧前端误以为「已删除」
        AssertUtils.error(Boolean.TRUE.equals(course.getDeleted()), "删除课程请使用删除接口");
        course.setDeleted(null);
        if (course.getTagId() != null) {
            course.setTagId(CommonUtil.normalizeCsvIds(course.getTagId()));
        }
        course.setUpdateTime(new Date());
        courseMapper.updateByPrimaryKeySelective(course);
        // 年度可清空：selective 会跳过 null，需显式 SET 才能把年度改回空（否则永远改不回通用学时）。
        // 只有请求带了培训类型（新版 console 必带）才写年度：旧客户端不传类型时不应把已配年度清空
        if (course.getTrainingType() != null) {
            courseMapper.updateClassHourYearById(dbCourse.getId(), dbCourse.getShId(), course.getClassHourYear());
        }
        //打包课程无需后续配置
        if (course.getIsPackage() != null && course.getIsPackage()) {
            return;
        }
        if (course.getEndTime() == null) {
            updateCourseEndTime(course);
        }
        Long effectiveExamId = course.getExaminationId() != null ? course.getExaminationId() : dbCourse.getExaminationId();
        boolean unbindingExam = (dbCourse.getExaminationId() != null && dbCourse.getExaminationId() > 0) && (effectiveExamId == null || effectiveExamId <= 0);
        if (course.getSignUpInfo() != null) {
            XhySignUpInfo signUpInfo = course.getSignUpInfo();
            List<XhySignUpInfo> currentSignUpInfos = signUpInfoService.getListBySubjectIds(Collections.singletonList(course.getId()), SignUpTypeEnum.TRAINING.getType()).stream().filter(e -> Objects.equals(e.getShId(), dbCourse.getShId())).collect(Collectors.toList());
            AssertUtils.error(currentSignUpInfos.size() != 1, "未找到课程报名配置");
            // 传入省略 certAwardCondition 时仍需按库中原配置（含迁移前 NULL 按原考试发证）联合校验，防止解绑考试后残留「考试通过发证(2)」。
            Integer effectiveCondition = signUpInfo.getCertAwardCondition() != null ? signUpInfo.getCertAwardCondition() : currentSignUpInfos.get(0).getCertAwardCondition();
            if (effectiveCondition == null && unbindingExam) {
                effectiveCondition = 2;
            }
            if (effectiveCondition != null) {
                validateCertAwardCondition(effectiveCondition, effectiveExamId);
            }
            // 报名主键必须取当前课程自己的配置，忽略请求中可被替换的 signUpInfo.id。
            signUpInfo.setId(currentSignUpInfos.get(0).getId());
            signUpInfo.setShId(dbCourse.getShId());
            signUpInfo.setSubjectId(course.getId());
            signUpInfo.setType(SignUpTypeEnum.TRAINING.getType());
            signUpInfo.setTitle(course.getTitle());
            signUpInfo.setCertId(course.getCertId());
            signUpInfoService.updateById(signUpInfo, dbCourse.getShId());
            signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
            //积分规则
            userPointService.addPointRelation(signUpInfo.getPointRuleId(), course.getId(), UserPointEnum.ONLINE_CLASS_ROOM);
        } else if (!Boolean.TRUE.equals(dbCourse.getIsPackage()) && course.getExaminationId() != null && course.getExaminationId() <= 0) {
            List<XhySignUpInfo> currentSignUpInfos = signUpInfoService.getListBySubjectIds(Collections.singletonList(course.getId()), SignUpTypeEnum.TRAINING.getType()).stream().filter(e -> Objects.equals(e.getShId(), dbCourse.getShId())).collect(Collectors.toList());
            if (!currentSignUpInfos.isEmpty()) {
                Integer currentCondition = currentSignUpInfos.get(0).getCertAwardCondition();
                if (Integer.valueOf(2).equals(currentCondition) || (currentCondition == null && unbindingExam)) {
                    validateCertAwardCondition(2, effectiveExamId);
                }
            }
        }
        if (course.getPublishTime() != null || course.getEndTime() != null) {
            if (!Objects.equals(course.getPublishTime(), dbCourse.getPublishTime()) || !Objects.equals(course.getEndTime(), dbCourse.getEndTime())) {
                userAttendWriteService.updateTime(dbCourse.getShId(), UserAttendSubjectTypeEnum.TRAINING.getType(), dbCourse.getId(), course.getPublishTime(), course.getEndTime());
            }
        }
        // 与活动对齐：保存时确保报名二维码已生成（已有则 genCode 内直接返回）
        wxacodeService.genCode(dbCourse.getShId(), WxCodeTypeEnum.WX_CODE_COURSE.getKey(), course.getId());
    }

    private void updateCourseEndTime(ZpTrainingCourse course) {
        courseMapper.updateCourseEndTimeById(course.getId(), course.getEndTime(), course.getExaminationId());
    }

    /**
     * 课程培训类型/学时年度校验：类型只能 1/2；继续教育必须选学时年度；年度非空需不小于 2000（不限制未来年度）。
     */
    private void validateTrainingTypeAndYear(Integer trainingType, Integer classHourYear) {
        AssertUtils.error(trainingType != null && !TrainingTypeEnum.isValid(trainingType), "培训类型不正确");
        // 继续教育必须有学时年度：年度决定学时归属和学时证书申请，未选不允许落库（页面侧已标必选，这里兜底）
        AssertUtils.error(trainingType != null && TrainingTypeEnum.CONTINUE_EDUCATION.getType().equals(trainingType) && classHourYear == null, "继续教育请选择学时年度");
        // 年度边界统一走 ClassHourYearUtils（空值=通用学时，合法），与学时/导入校验保持一致
        AssertUtils.error(!ClassHourYearUtils.isValid(classHourYear), "学时年度不正确");
    }

    private void validateCertAwardCondition(Integer certAwardCondition, Long examinationId) {
        AssertUtils.error(certAwardCondition == null || certAwardCondition < 0 || certAwardCondition > 2, "培训自动发证条件不正确");
        AssertUtils.error(certAwardCondition == 2 && (examinationId == null || examinationId <= 0), "未关联考试时不能选择考试通过后发证");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveCourse(Long courseId, Integer sortOrder, Integer shId) {
        ZpTrainingCourse course = courseMapper.selectByPrimaryKeyWithTenant(courseId, shId);
        AssertUtils.error(course == null, "未找到课程！");
        moveCourse(courseId, sortOrder);
    }

    private void moveCourse(Long courseId, Integer sortOrder) {
        ZpTrainingCourse trainingCourse = courseMapper.selectByPrimaryKey(courseId);
        AssertUtils.error(trainingCourse == null, "未找到课程！");
        List<ZpTrainingCourse> courseList = getTrainingCoursesByShId(trainingCourse.getShId(), null, null, false, null);
        courseList.forEach(e -> e.setDescription(null));
        arrangeSort(courseList, sortOrder, courseId);
        courseMapper.batchUpdateSelective(courseList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyCourse(Long courseId, Long optUserId, Integer shId) {
        ZpTrainingCourse course = courseMapper.selectByPrimaryKeyWithTenant(courseId, shId);
        AssertUtils.error(course == null, "未找到课程！");
        return copyCourse(courseId, optUserId);
    }

    private Long copyCourse(Long courseId, Long optUserId) {
        ZpTrainingCourse trainingCourse = courseMapper.selectByPrimaryKey(courseId);
        AssertUtils.error(trainingCourse == null, "未找到课程！");
        Date now = new Date();
        //复制课程
        Long newCourseId = SequenceUtils.getLongSequence();
        trainingCourse.setId(newCourseId);
        trainingCourse.setPublishTime(now);
        trainingCourse.setSortOrder(trainingCourse.getSortOrder() + 1);
        trainingCourse.setCreateTime(now);
        trainingCourse.setUpdateTime(now);
        trainingCourse.setCreateUserId(optUserId);
        trainingCourse.setTitle(trainingCourse.getTitle() + "-复制");
        trainingCourse.setPublishStatus(0);
        // 复制品必须清空内容来源：复制出的是一份自有内容，改它不影响原课程
        trainingCourse.setContentSourceId(0L);
        //复制章节
        Map<Long, Long> sectionMap = new HashMap<>();
        List<XhyTrainingSection> sections = getSectionsByCourseId(trainingCourse.getShId(), courseId);
        List<XhyTrainingSection> newSections = sections.stream().peek(sec -> {
            long newId = SequenceUtils.getLongSequence();
            sectionMap.put(sec.getId(), newId);
            sec.setId(newId);
            sec.setCourseId(newCourseId);
            sec.setCreateTime(now);
            sec.setUpdateTime(now);
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(newSections)) {
            sectionMapper.batchInsertSelectiveWithoutGeneratedKeys(newSections);
        }
        //复制课程内容
        List<ZpOnlineClassroom> onlineClassrooms = onlineClassroomService.getOnlineClassrooms(trainingCourse.getShId(), null, null, null, null, courseId, null, null, null);
        List<ZpOnlineClassroom> newOnlineClassroom = onlineClassrooms.stream().peek(clazz -> {
            clazz.setId(SequenceUtils.getLongSequence());
            clazz.setCourseId(newCourseId);
            clazz.setSectionId(clazz.getSectionId() == null ? null : sectionMap.get(clazz.getSectionId()));
            clazz.setPublishTime(now);
            clazz.setViewCount(0);
            clazz.setCreateTime(now);
            clazz.setUpdateTime(now);
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(newOnlineClassroom)) {
            onlineClassroomService.batchInsert(newOnlineClassroom);
        }
        //复制报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(trainingCourse.getShId(), courseId);
        if (signUpInfo != null) {
            signUpInfoService.copySignUpInfo(signUpInfo.getId(), newCourseId);
            //积分规则
            userPointService.addPointRelation(signUpInfo.getPointRuleId(), newCourseId, UserPointEnum.ONLINE_CLASS_ROOM);
        }
        //复制考试
        if (trainingCourse.getExaminationId() != null) {
            ZpExamination examination = examinationService.getById(trainingCourse.getExaminationId());
            if (examination != null) {
                Long newExaminationId = examinationService.copyExamination(examination.getShId(), examination.getId(), examination.getTitle(), false);
                trainingCourse.setExaminationId(newExaminationId);
            }
        }
        //保存课程
        courseMapper.insertSelective(trainingCourse);
        //课程重新排序
        moveCourse(newCourseId, trainingCourse.getSortOrder());
        //获取报名二维码
        wxacodeService.genCode(trainingCourse.getShId(), WxCodeTypeEnum.WX_CODE_COURSE.getKey(), newCourseId);
        return newCourseId;
    }

    @Override
    public ZpTrainingCourse getById(Long id) {
        return getByIdWithFee(id, true);
    }

    @Override
    public ZpTrainingCourse getByIdWithFee(Long id, boolean withFee) {
        ZpTrainingCourse course = courseMapper.selectByPrimaryKey(id);
        if (withFee) {
            if (course == null) {
                throw new ValidateException("未找到课程信息！");
            }
            XhySignUpFee signUpFee = signUpInfoService.getSignUpFeeBySubjectIdAndType(id, 2);
            if (signUpFee != null) {
                course.setFee(signUpFee.getMemberFee());
                course.setNoMemberFee(signUpFee.getNoMemberFee());
            }
        }
        return course;
    }

    @Override
    public ZpTrainingCourse getCourseDetailByExaminationId(Long examinationId) {
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        example.or().andEqualTo("examinationId", examinationId).andEqualTo("deleted", 0);
        return courseMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<ZpTrainingCourse> getMyCourse(Long userId) {
        return courseMapper.getMyCourse(userId);
    }

    @Override
    public ZpTrainingCourse getCourseById(Long courseId, Integer shId, Boolean withCreateUser) {
        return trainingCourseQuerySupport.getCourseById(courseId, shId, withCreateUser);
    }

    @Override
    public Map<String, Object> getTrainingUsers(Long courseId, String keyword, Boolean certAward, Integer page, Integer size, Integer registrationStatus, BigDecimal classHoursMin, BigDecimal classHoursMax) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        PageHelper.startPage(page, size);
        boolean filterByHours = classHoursMin != null || classHoursMax != null;
        Long courseIdForHours = filterByHours ? courseId : null;
        List<TrainingUserVo> users = trainingSignUserService.getTrainingUsers(signUpInfo.getShId(), signUpInfo.getId(), keyword, certAward, registrationStatus, courseIdForHours, classHoursMin, classHoursMax);
        //统计学时
        setPartakeHours(signUpInfo.getShId(), courseId, users);
        //考试得分
        examinationService.setExaminationScore(users);
        //填充费用信息
        if (CollUtil.isNotEmpty(users)) {
            List<Long> signUserIds = users.stream().map(TrainingUserVo::getId).collect(Collectors.toList());
            Map<Long, SignUserFeeNameDto> map = signUpUserService.getSignUserFeeDtoBySignUserIds(signUserIds);
            users.forEach(e -> {
                SignUserFeeNameDto dto = map.getOrDefault(e.getId(), new SignUserFeeNameDto());
                e.setFeeNames(dto.feeNamesWithCost(e.getCost()));
            });
        }
        //校验列表是否添加掩码
        checkListCover(signUpInfo.getShId(), users);
        Map<String, Object> map = new HashMap<>();
        map.put("list", users);
        map.put("total", ((int) PageInfo.of(users).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getTrainingUsers(TrainingSignUserSearchDto dto) {
        XhySignUpInfo signUpInfo = getTrainingSignUpInfo(dto);
        List<Long> candidateIds = getTrainingCandidateIds(dto, signUpInfo);
        if (candidateIds != null && candidateIds.isEmpty()) {
            return emptySignUserPage();
        }
        SignUpSearchBo searchBo = buildTrainingSignUpSearchBo(dto, signUpInfo, true, candidateIds);
        Map<String, Object> result = signUpNonActivityListService.getNonActivitySignUpList(searchBo, true);
        @SuppressWarnings("unchecked")
        List<XhySignUpUser> users = (List<XhySignUpUser>) result.get("list");
        fillTrainingSignUserFields(signUpInfo.getShId(), dto.getCourseId(), users);
        return result;
    }

    private XhySignUpInfo getTrainingSignUpInfo(TrainingSignUserSearchDto dto) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(dto.getCourseId(), SignUpTypeEnum.TRAINING.getType());
        AssertUtils.error(!Objects.equals(dto.getShId(), signUpInfo.getShId()), "未找到课程报名信息！");
        return signUpInfo;
    }

    private List<Long> getTrainingCandidateIds(TrainingSignUserSearchDto dto, XhySignUpInfo signUpInfo) {
        AssertUtils.error(dto.getClassHoursMin() != null && dto.getClassHoursMax() != null && dto.getClassHoursMin().compareTo(dto.getClassHoursMax()) > 0, "学时下限不能大于学时上限");
        boolean needPrefilter = dto.getCertAward() != null || dto.getClassHoursMin() != null || dto.getClassHoursMax() != null;
        if (!needPrefilter) {
            return null;
        }
        Long courseIdForHours = dto.getClassHoursMin() != null || dto.getClassHoursMax() != null ? dto.getCourseId() : null;
        return trainingSignUserService.getTrainingUserIds(signUpInfo.getShId(), signUpInfo.getId(), dto.getCertAward(), courseIdForHours, dto.getClassHoursMin(), dto.getClassHoursMax());
    }

    private SignUpSearchBo buildTrainingSignUpSearchBo(TrainingSignUserSearchDto dto, XhySignUpInfo signUpInfo, boolean withPage, List<Long> candidateIds) {
        SignUpSearchBo searchBo = new SignUpSearchBo();
        searchBo.setShId(dto.getShId());
        searchBo.setSuId(signUpInfo.getId());
        searchBo.setFormId(signUpInfo.getFormId());
        searchBo.setKeyword(dto.getKeyword());
        searchBo.setSearchCondition(dto.getSearchCondition());
        searchBo.setActUserIds(candidateIds);
        searchBo.setNonActivitySortType(1);
        searchBo.setExactRegistrationStatus(dto.getRegistrationStatus());
        if (withPage) {
            searchBo.setPage(dto.getPage() == null ? 1 : dto.getPage());
            searchBo.setSize(dto.getSize() == null ? 10 : dto.getSize());
        }
        String sortField = StringUtils.isBlank(dto.getSortField()) ? "createTime" : dto.getSortField();
        AssertUtils.error(!"createTime".equals(sortField), "排序条件不合法！");
        searchBo.setSortField(sortField);
        searchBo.setSortType(resolveSignUserSortType(dto.getSortType()));
        return searchBo;
    }

    private String resolveSignUserSortType(String sortType) {
        if ("asc".equalsIgnoreCase(sortType)) {
            return "asc";
        }
        return "desc";
    }

    private Map<String, Object> emptySignUserPage() {
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", Collections.emptyList());
        result.put("total", 0);
        return result;
    }

    private void fillTrainingSignUserFields(Integer shId, Long courseId, List<XhySignUpUser> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        List<Long> userIds = users.stream().map(XhySignUpUser::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Float> classHoursMap = userIds.isEmpty() ? Collections.emptyMap() : courseMapper.getPartakeHours(shId, courseId, userIds).stream().filter(e -> e.getUserId() != null).collect(Collectors.toMap(TrainingUserVo::getUserId, TrainingUserVo::getClassHours, (a, b) -> a));
        long now = System.currentTimeMillis();
        for (XhySignUpUser user : users) {
            Float classHours = classHoursMap.get(user.getUserId());
            user.setClassHours(classHours == null ? BigDecimal.ZERO : new BigDecimal(classHours.toString()));
            user.setValidDays(getRemainingValidDays(user.getExpireTime(), now));
        }
        examinationService.setExaminationScoreForSignUpUsers(users);
    }

    private Object getRemainingValidDays(Date expireTime, long now) {
        if (expireTime == null) {
            return "";
        }
        long remainingTime = expireTime.getTime() - now;
        if (remainingTime < 0) {
            return "已过期";
        }
        return (long) Math.ceil(remainingTime / (double) (24 * 60 * 60 * 1000));
    }

    /**
     * 校验列表是否添加掩码
     */
    private void checkListCover(Integer shId, List<TrainingUserVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        // 根据 chamber 的 列表手机掩码 来决定是否添加掩码
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            for (TrainingUserVo record : list) {
                if (record != null && record.getMobile() != null) {
                    record.setMobile(DesensitizedUtil.mobilePhone(record.getMobile()));
                }
            }
        }
    }

    private void setPartakeHours(Integer shId, Long courseId, List<TrainingUserVo> users) {
        List<Long> userIds = users.stream().map(TrainingUserVo::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        List<TrainingUserVo> partakeHours = courseMapper.getPartakeHours(shId, courseId, userIds);
        Map<Long, Float> map = partakeHours.stream().collect(Collectors.toMap(TrainingUserVo::getUserId, TrainingUserVo::getClassHours));
        users.forEach(e -> e.setClassHours(map.get(e.getUserId())));
    }

    @Override
    public List<TrainingUserVo> getTrainingUsers(Long courseId, String keyword, Boolean certAward) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        return trainingSignUserService.getTrainingUsers(signUpInfo.getShId(), signUpInfo.getId(), keyword, certAward, null, null, null, null);
    }

    @Override
    public List<ZpTrainingCourse> getCourseByIds(List<Long> courseIds) {
        if (courseIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        example.or().andIn("id", courseIds).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return courseMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addClassHours(Long tuId, ZpOnlineClassroom onlineClassroom, Integer term) {
        // 旧 Mina/内部入口没有会话主体，保持既有行为；MMS 自助入口使用带 operatorUserId 的重载
        addClassHours(tuId, null, onlineClassroom, term);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addClassHours(Long tuId, Long operatorUserId, ZpOnlineClassroom onlineClassroom, Integer term) {
        XhySignUpUser trainingUser = signUpUserService.getById(tuId);
        if (trainingUser == null || Objects.equals(trainingUser.getDeleted(), 1)) {
            throw new ValidateException("未找到学员培训信息！");
        }
        // 学时/互动记录按报名学员落账，必须与当前登录人一致且处于正式报名或现场支付成功状态（1/6），防止未报名/已退费/他人 tuId 刷学时
        if (operatorUserId != null) {
            if (!Objects.equals(trainingUser.getUserId(), operatorUserId)) {
                throw new ValidateException("无权为其他学员上报学时！");
            }
            if (!Objects.equals(trainingUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus()) && !Objects.equals(trainingUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus())) {
                throw new ValidateException("当前报名状态不可累计学时！");
            }
        }
        if (onlineClassroom == null || Boolean.TRUE.equals(onlineClassroom.getDeleted()) || !Objects.equals(onlineClassroom.getShId(), trainingUser.getShId())) {
            throw new ValidateException("未找到有效课时信息！");
        }
        ZpLogin login = loginService.getByUserId(trainingUser.getUserId());
        if (term == 1 && login == null) {
            throw new AuthorityExpiredException();
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(trainingUser.getSuId());
        // 只有培训报名（type=2）的 subjectId 才是「报名课程 id」；继续教育(5)等非培训报名的事项 id 是业务主体 id，
        // 拿来当课程用会被课时归属校验判成「课程与课时不匹配」，整笔回滚导致学时发不出去（r42185 回归），
        // 这里对非培训报名退回改前口径：按课时自身所属课程归属，且不取课程的类型/年度。
        boolean trainingSignUp = signUpInfo != null && Objects.equals(SignUpTypeEnum.TRAINING.getType(), signUpInfo.getType());
        // 模型 2：进度与学时都按「学员报名课程」归属，同一课时在引用课程里要各记一次
        Long courseId = trainingSignUp ? signUpInfo.getSubjectId() : (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0 ? onlineClassroom.getCourseId() : null);
        // 学时类型/年度只取「报名课程」的配置快照，不取内容源课程；非培训报名保持常规培训/通用，不发继续教育学时
        ZpTrainingCourse course = trainingSignUp && courseId != null ? courseMapper.selectByPrimaryKey(courseId) : null;
        if (trainingSignUp && course != null) {
            Long contentCourseId = courseContentResolver.resolve(course);
            if (onlineClassroom.getCourseId() != null && onlineClassroom.getCourseId() > 0 && !Objects.equals(onlineClassroom.getCourseId(), contentCourseId)) {
                throw new ValidateException("课时不属于当前课程！");
            }
        }
        ZpArticleInteractive articleInteractive = new ZpArticleInteractive();
        articleInteractive.setUserId(trainingUser.getUserId());
        articleInteractive.setShId(trainingUser.getShId());
        articleInteractive.setArticleId(onlineClassroom.getId());
        articleInteractive.setType(7);
        articleInteractive.setCourseId(courseId);
        articleInteractive.setHoursAdd(true);
        articleInteractiveService.addInteractive(articleInteractive);
        Float videoHours = onlineClassroom.getClassHours();
        if (videoHours != null && videoHours > 0) {
            // 存量学时（course_id 为空）先归位到课时所属课程：只有「报名课程 == 课时所属课程」时才能归位，
            // 引用课程下这些空白行属于内容源课程，归位过去会把源课程学时错算到本课程
            if (courseId != null && courseId > 0 && Objects.equals(courseId, onlineClassroom.getCourseId())) {
                memberClassHourService.attachLegacyOnlineClassHours(trainingUser.getShId(), trainingUser.getUserId(), courseId, Collections.singletonList(onlineClassroom.getId()));
            }
            memberClassHourService.grantFromVideo(trainingUser.getShId(), trainingUser.getUserId(), trainingUser.getMemberId(), onlineClassroom.getId(), onlineClassroom.getTitle(), BigDecimal.valueOf(videoHours.doubleValue()), course == null ? null : course.getTrainingType(), course == null ? null : course.getClassHourYear(), courseId);
        }
        if (signUpInfo.getType() != 2) {
            return;
        }
        // 已获学时按报名课程汇总（引用课程只算自己课程下的流水）
        List<TrainingUserVo> partakeHours = courseMapper.getPartakeHours(signUpInfo.getShId(), signUpInfo.getSubjectId(), Collections.singletonList(trainingUser.getUserId()));
        Float classHours = partakeHours.stream().map(TrainingUserVo::getClassHours).filter(Objects::nonNull).reduce(Float::sum).orElse(0.0F);
        Float totalHours = onlineClassroomService.getTotalHoursByCourseId(signUpInfo.getShId(), signUpInfo.getSubjectId());
        if (classHours >= totalHours) {
            userPointAutoGrantService.addUserPoint(trainingUser.getShId(), trainingUser.getMemberId(), trainingUser.getUserId(), signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM, trainingUser.getCompanyMemberId());
        }
    }

    @Override
    public String exportUsers(TrainingSignUserSearchDto dto, Long taskId) {
        XhySignUpInfo signUpInfo = getTrainingSignUpInfo(dto);
        List<Long> candidateIds = getTrainingCandidateIds(dto, signUpInfo);
        AssertUtils.error(candidateIds != null && candidateIds.isEmpty(), "暂无报名人员，无法导出！");
        SignUpSearchBo searchBo = buildTrainingSignUpSearchBo(dto, signUpInfo, false, candidateIds);
        List<XhySignUpUser> users = signUpNonActivityListService.listNonActivitySignUpUsers(searchBo);
        AssertUtils.error(CollUtil.isEmpty(users), "暂无报名人员，无法导出！");
        fillTrainingSignUserFields(signUpInfo.getShId(), dto.getCourseId(), users);
        ZpTrainingCourse course = courseMapper.selectByPrimaryKey(dto.getCourseId());
        String exportTitle = StringUtils.isNotBlank(dto.getExportTitle()) ? dto.getExportTitle() : course.getTitle();
        return signUpNonActivityListService.nonActivitySignUserListForExport(searchBo, users, taskId, TRAINING_SIGN_LIST_SUB_TYPE, dto.getCourseId(), SignUpTypeEnum.TRAINING.getType(), dto.getColumnIds(), exportTitle, Boolean.TRUE.equals(dto.getNeedAttachments()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLessonInteractive(ZpArticleInteractive record) {
        AssertUtils.error(record == null || record.getArticleId() == null || record.getType() == null, "参数错误");
        // 非课时类互动（新闻/活动点赞浏览等）不参与课程维度隔离，原样写入
        if (!Objects.equals(7, record.getType())) {
            articleInteractiveService.addInteractive(record);
            return;
        }
        // 课时所属协会以课时为准，不用请求体里的 shId，避免伪造进度到其他协会
        ZpOnlineClassroom lesson = onlineClassroomService.getById(record.getArticleId());
        AssertUtils.error(lesson == null, "课程与课时不匹配");
        Long courseId = record.getCourseId();
        AssertUtils.error(courseId == null, "课程与课时不匹配");
        if (courseId == 0L) {
            // 在线课堂课时：没有课程可校验，统一落 0，否则小程序在线课堂进度会整体丢失
            AssertUtils.error(!Objects.equals(0L, lesson.getCourseId()), "课程与课时不匹配");
            record.setShId(lesson.getShId());
            record.setCourseId(0L);
            articleInteractiveService.addInteractive(record);
            return;
        }
        ZpTrainingCourse course = courseContentResolver.getCourse(lesson.getShId(), courseId);
        AssertUtils.error(course == null, "课程与课时不匹配");
        // 课程解析后的内容课程必须就是课时所属课程，否则是伪造「某课程已学」
        Long contentCourseId = courseContentResolver.resolve(course);
        AssertUtils.error(!Objects.equals(contentCourseId, lesson.getCourseId()), "课程与课时不匹配");
        // 必须对该课程有有效报名（状态 1/6），否则可绕过考试前置条件
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        AssertUtils.error(signUpInfo == null, "请先报名该课程");
        XhySignUpUser signUpUser = signUpUserService.getEffectiveUser(lesson.getShId(), signUpInfo.getId(), record.getUserId());
        AssertUtils.error(signUpUser == null || !Arrays.asList(1, 6).contains(signUpUser.getRegistrationStatus()), "请先报名该课程");
        record.setShId(lesson.getShId());
        record.setCourseId(courseId);
        articleInteractiveService.addInteractive(record);
    }

    @Override
    public String exportUsers(Long courseId) {
        List<TrainingUserVo> trainingUsers = getTrainingUsers(courseId, null, null);
        if (trainingUsers.isEmpty()) {
            throw new ValidateException("暂无报名人员，无法导出！");
        }
        ZpTrainingCourse course = courseMapper.selectByPrimaryKey(courseId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        setPartakeHours(signUpInfo.getShId(), courseId, trainingUsers);
        List<XhyFormField> questions = formService.getFields(course.getShId(), signUpInfo.getFormId(), true);
        if (questions == null || questions.isEmpty()) {
            throw new ValidateException("没有题目，无法导出！");
        }
        List<List<String>> headers = Lists.newArrayList(questions).stream().map(e -> Collections.singletonList(e.getFieldName())).collect(Collectors.toList());
        headers.add(Collections.singletonList("培训学时"));
        headers.add(Collections.singletonList("报名状态"));
        headers.add(Collections.singletonList("费用"));
        headers.add(Collections.singletonList("考试是否通过"));
        headers.add(Collections.singletonList("是否已颁发证书"));
        headers.add(Collections.singletonList("报名时间"));
        List<XhyFormAnswer> answers = formService.getAnsByFormId(course.getShId(), signUpInfo.getFormId());
        Map<Long, XhyFormAnswer> userAnswerMap = new HashMap<>();
        if (answers != null && !answers.isEmpty()) {
            userAnswerMap = Lists.newArrayList(answers).stream().collect(Collectors.toMap(XhyFormAnswer::getUserId, e -> e, (a, b) -> b));
        }
        //填充费用信息
        List<Long> signUserIds = trainingUsers.stream().map(TrainingUserVo::getId).collect(Collectors.toList());
        Map<Long, SignUserFeeNameDto> feeMap = signUpUserService.getSignUserFeeDtoBySignUserIds(signUserIds);
        List<List<String>> data = new ArrayList<>();
        for (TrainingUserVo vo : trainingUsers) {
            List<String> row = new ArrayList<>();
            XhyFormAnswer userAnswer = userAnswerMap.get(vo.getUserId());
            if (userAnswer != null) {
                Map<Long, String> answerMap = userAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswer, (a, b) -> a));
                for (XhyFormField question : questions) {
                    row.add(answerMap.get(question.getId()));
                }
            } else {
                for (XhyFormField question : questions) {
                    if (CommonUtil.isNotBlank(question.getFieldProperty())) {
                        row.add(getFieldValue(question.getFieldProperty(), vo));
                    } else {
                        row.add("");
                    }
                }
            }
            row.add(vo.getClassHours().toString());
            row.add(RegistrationStatusEnum.getDescByStatus(vo.getRegistrationStatus()));
            SignUserFeeNameDto dto = feeMap.getOrDefault(vo.getId(), new SignUserFeeNameDto());
            row.add(dto.feeNamesWithCost(vo.getCost()));
            row.add(vo.getExaminationPassed() != null && vo.getExaminationPassed() ? "已通过" : "未通过");
            row.add(vo.getMcId() > 0 ? "已颁发" : "未颁发");
            row.add(DateUtil.format(vo.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            data.add(row);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, course.getTitle() + "-报名信息表", headers, null);
        return cosClientUtils.uploadFile(bytes, course.getShId(), course.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String getFieldValue(String fieldName, TrainingUserVo trainingUser) {
        try {
            Field field = trainingUser.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (String) field.get(trainingUser);
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public Map<String, Object> getCourseListByUser(Integer shId, Long userId, Integer page, Integer size, Integer tagId, String title) {
        PageHelper.startPage(page, size);
        List<ZpTrainingCourse> courses = getTrainingCoursesByShId(shId, true, title, true, tagId);
        if (courses.isEmpty()) {
            return new HashMap<>(0);
        }
        if (userId != 0) {
            List<Long> courseIds = courses.stream().map(ZpTrainingCourse::getId).collect(Collectors.toList());
            Map<Long, XhySignUpUser> userMap = trainingSignUserService.getRecordsByUserIdAndSubjectIds(userId, courseIds, 2);
            courses.forEach(e -> {
                XhySignUpUser signUpUser = userMap.get(e.getId());
                e.setPayed(signUpUser != null);
                e.setExpireTime(signUpUser != null ? signUpUser.getExpireTime() : null);
            });
        }
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(courses).getTotal()));
        map.put("list", courses);
        return map;
    }

    @Override
    public void fillCourseFees(List<ZpTrainingCourse> courses) {
        if (CollUtil.isEmpty(courses)) {
            return;
        }
        List<Long> ids = courses.stream().map(ZpTrainingCourse::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, XhySignUpFee> feeMap = signUpInfoService.getFeeBySubjectIds(ids, 2);
        courses.forEach(course -> {
            XhySignUpFee fee = feeMap.get(course.getId());
            if (fee != null) {
                course.setFee(fee.getMemberFee());
                course.setNoMemberFee(fee.getNoMemberFee());
            }
        });
    }

    /**
     * 官网培训主页：一条窗口函数 SQL 查出各区块前 limit 条，再统一补价并组装 sections。
     * 单分类「查看更多」仍走 {@link #getCourseListByUser} 分页。
     */
    @Override
    public Map<String, Object> getPcCourseHome(Integer shId, Integer limitPerSection) {
        int limit = limitPerSection == null || limitPerSection <= 0 ? 10 : limitPerSection;
        List<PcCourseHomeRowVo> rows = courseMapper.listPcCourseHomeRows(shId, ClassificationTypeEnum.TRAINING.getType(), limit);
        Map<String, Object> result = new HashMap<>(2);
        if (CollUtil.isEmpty(rows)) {
            result.put("hasTag", false);
            result.put("sections", new ArrayList<>());
            return result;
        }
        List<ZpTrainingCourse> courses = rows.stream().map(this::toPcHomeCourse).collect(Collectors.toList());
        fillCourseFees(courses);
        Map<Long, ZpTrainingCourse> courseMap = courses.stream().collect(Collectors.toMap(ZpTrainingCourse::getId, c -> c, (a, b) -> a, LinkedHashMap::new));
        result.put("hasTag", rows.stream().anyMatch(r -> r.getSectionTagId() != null && r.getSectionTagId() > 0));
        result.put("sections", buildPcCourseHomeSections(rows, limit, courseMap));
        return result;
    }

    private List<Map<String, Object>> buildPcCourseHomeSections(List<PcCourseHomeRowVo> rows, int limit, Map<Long, ZpTrainingCourse> courseMap) {
        LinkedHashMap<Integer, List<PcCourseHomeRowVo>> grouped = new LinkedHashMap<>();
        for (PcCourseHomeRowVo row : rows) {
            grouped.computeIfAbsent(row.getSectionTagId(), k -> new ArrayList<>()).add(row);
        }
        List<Map<String, Object>> sections = new ArrayList<>();
        for (List<PcCourseHomeRowVo> sectionRows : grouped.values()) {
            PcCourseHomeRowVo head = sectionRows.get(0);
            int sectionCnt = head.getSectionCnt() == null ? sectionRows.size() : head.getSectionCnt();
            List<ZpTrainingCourse> list = sectionRows.stream().map(r -> courseMap.get(r.getId())).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollUtil.isEmpty(list)) {
                continue;
            }
            Map<String, Object> section = new HashMap<>(4);
            section.put("tagId", head.getSectionTagId());
            section.put("tagName", head.getSectionTagName() == null ? "" : head.getSectionTagName());
            section.put("total", sectionCnt > limit ? limit + 1 : list.size());
            section.put("list", list);
            sections.add(section);
        }
        return sections;
    }

    private ZpTrainingCourse toPcHomeCourse(PcCourseHomeRowVo row) {
        ZpTrainingCourse course = new ZpTrainingCourse();
        course.setId(row.getId());
        course.setShId(row.getShId());
        course.setTitle(row.getTitle());
        course.setThumbImg(row.getThumbImg());
        course.setTagId(row.getTagId());
        course.setSortOrder(row.getSortOrder());
        course.setDescription(null);
        return course;
    }

    /**
     * 官网培训详情：只读已有报名码/查看码，不补生成。
     */
    @Override
    public ZpTrainingCourse getPcCourseDetail(Integer shId, Long courseId) {
        ZpTrainingCourse course = courseMapper.selectByPrimaryKey(courseId);
        if (course == null || Boolean.TRUE.equals(course.getDeleted())) {
            return null;
        }
        if (!Objects.equals(course.getShId(), shId)) {
            return new ZpTrainingCourse();
        }
        TkActivityWxacode wxCode = wxacodeService.selectByTypeAndSubjectId(shId, WxCodeTypeEnum.WX_CODE_COURSE.getKey(), courseId);
        if (wxCode != null) {
            course.setSignUpCode(wxCode.getRegisterCode());
        }
        List<XhySignUpInfo> signUpInfos = signUpInfoService.getListBySubjectIds(Collections.singletonList(courseId), 2);
        if (CollUtil.isNotEmpty(signUpInfos)) {
            XhySignUpInfo signUpInfo = signUpInfos.get(0);
            course.setFeeDesc(signUpInfo.getFeeDesc());
            course.setFeeRemark(signUpInfo.getFeeRemark());
            if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) {
                ZpCert cert = certService.getCertById(signUpInfo.getCertId());
                if (cert != null) {
                    course.setCertName(cert.getCertName());
                }
            }
        }
        // 详情也补价格
        fillCourseFees(Collections.singletonList(course));
        course.setTotalHours(onlineClassroomService.getTotalHoursByCourseId(course.getShId(), courseId));
        return course;
    }

    /**
     * 生成在线培训的二维码
     *
     * @param course 课程实体类
     */
    @Override
    public void generateQrCode(ZpTrainingCourse course) {
        // 参数合法性检测
        if (course == null || course.getId() == null || course.getShId() == null) {
            return;
        }
        // 已有二维码 返回
        if (CommonUtil.isNotBlank(course.getQrCode())) {
            return;
        }
        // 二维码参数
        String path = "package-training/pages/content/content";
        TkChamber chamber = chamberService.findById(course.getShId());
        if (chamber == null) {
            return;
        }
        //生成供求信息小程序码
        String code = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(), course.getId().toString(), false);
        if (CommonUtil.isBlank(code)) {
            return;
        }
        course.setQrCode(code);
        course.setUpdateTime(new Date());
        // 只更新二维码
        ZpTrainingCourse newCourse = new ZpTrainingCourse();
        newCourse.setId(course.getId());
        newCourse.setQrCode(course.getQrCode());
        newCourse.setUpdateTime(course.getUpdateTime());
        courseMapper.updateByPrimaryKeySelective(newCourse);
    }

    @Override
    public List<XhyClassification> getTagListWithUsed(Integer shId) {
        List<String> usedTagCsv = courseMapper.getUsedTagId(shId);
        List<Integer> usedTagId = usedTagCsv == null ? new ArrayList<>(0) : usedTagCsv.stream().flatMap(csv -> CommonUtil.parseCsvIds(csv).stream()).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(usedTagId)) {
            return new ArrayList<>(0);
        }
        List<XhyClassification> usedTags = classificationService.getTagByIds(usedTagId);
        Set<Integer> allIds = new HashSet<>(usedTagId);
        for (XhyClassification tag : usedTags) {
            if (tag.getParentId() != null && tag.getParentId() > 0) {
                allIds.add(tag.getParentId());
            }
        }
        List<XhyClassification> allTags = classificationService.getTagByIds(new ArrayList<>(allIds));
        Comparator<XhyClassification> tagSort = Comparator.comparing(XhyClassification::getSortOrder, Comparator.nullsLast(Integer::compareTo)).thenComparing(XhyClassification::getId);
        Set<Integer> usedSet = new HashSet<>(usedTagId);
        List<XhyClassification> parents = allTags.stream().filter(e -> e.getParentId() != null && e.getParentId() == 0).sorted(tagSort).collect(Collectors.toList());
        for (XhyClassification parent : parents) {
            List<XhyClassification> children = allTags.stream().filter(e -> parent.getId().equals(e.getParentId()) && usedSet.contains(e.getId())).sorted(tagSort).collect(Collectors.toList());
            parent.setChildTags(children);
        }
        return parents.stream().filter(p -> usedSet.contains(p.getId()) || CollUtil.isNotEmpty(p.getChildTags())).collect(Collectors.toList());
    }

    /**
     * 小程序按分类筛选：一级分类含子级时匹配该级及其全部二级 tagId
     */
    private List<Integer> resolveTagIdsForFilter(Integer shId, Integer tagId) {
        List<XhyClassification> tags = classificationService.getTagByIds(Collections.singletonList(tagId));
        if (tags.isEmpty()) {
            return Collections.singletonList(tagId);
        }
        XhyClassification tag = tags.get(0);
        if (tag.getParentId() != null && tag.getParentId() == 0) {
            List<XhyClassification> all = classificationService.getListByType(shId, ClassificationTypeEnum.TRAINING.getType(), null, null, null, null);
            List<Integer> childIds = all.stream().filter(e -> tagId.equals(e.getParentId())).map(XhyClassification::getId).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(childIds)) {
                List<Integer> result = new ArrayList<>(childIds.size() + 1);
                result.add(tagId);
                result.addAll(childIds);
                return result;
            }
        }
        return Collections.singletonList(tagId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void referenceCourse(Integer shId, Long courseId, Long sourceCourseId) {
        AssertUtils.error(shId == null || courseId == null || sourceCourseId == null, "请选择课程");
        AssertUtils.error(courseId.equals(sourceCourseId), "不能引用自己");
        // shId 取登录主体：courseId/sourceCourseId 都必须属于该协会，禁止信任请求体里的租户字段
        ZpTrainingCourse target = courseContentResolver.getCourse(shId, courseId);
        AssertUtils.error(target == null, "未找到课程！");
        // 已经引用了别的课程时不能再改引用：只能先取消引用（内容回到空），避免同一课程被两条引用链指向
        AssertUtils.error(target.getContentSourceId() != null && target.getContentSourceId() > 0, "该课程已有内容引用，请先取消引用");
        // 已有自有内容的课程不能建立引用：引用后原章节/课时/会议不再展示（行仍在库），等于静默丢掉一门课的内容
        assertCourseContentEmpty(target);
        ZpTrainingCourse source = courseContentResolver.getCourse(shId, sourceCourseId);
        AssertUtils.error(source == null, "只能引用本协会的课程");
        // 只允许一级引用：源课程必须是自有内容，防止 A→B 同时 B→A 成环
        AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0, "被引用的课程不能再引用其他课程");
        // 条件更新（content_source_id = 0）兜底并发：同一课程不可能被并发改成两条引用链
        int updated = courseMapper.referenceContent(shId, courseId, sourceCourseId);
        AssertUtils.error(updated == 0, "该课程已有内容引用，请先取消引用");
    }

    /**
     * 建立内容引用前校验目标课程必须没有自有内容（章节、课时、腾讯会议）。
     * 引用后内容整体指向源课程，原内容会从各端消失且无法通过界面恢复，所以这里直接拒绝并说明具体有哪些内容。
     */
    private void assertCourseContentEmpty(ZpTrainingCourse course) {
        ZPExample sectionExample = new ZPExample(XhyTrainingSection.class);
        // ZPExample 必须带 sh_id + deleted：章节计数是全表条件，漏掉租户就变成跨协会计数
        sectionExample.or().andEqualTo("shId", course.getShId()).andEqualTo("courseId", course.getId()).andEqualTo("deleted", 0);
        int sectionCount = sectionMapper.selectCountByExample(sectionExample);
        // 课时按协会 + 课程直接计数：其他入口的「探测」会过滤下架与文件类型，校验不能跟着漏
        int lessonCount = onlineClassroomService.countByCourseId(course.getShId(), course.getId());
        // 腾讯会议课时的 subject_id 也是课程 id，不查会漏掉只有会议的课程
        boolean hasMeeting = tencentMeetingService.getExistBySubjectId(course.getId(), 1, null, null) != null;
        if (sectionCount <= 0 && lessonCount <= 0 && !hasMeeting) {
            return;
        }
        // 提示里写清已有什么内容，让秘书处知道要先清空哪些数据才能建立引用
        StringBuilder contentDesc = new StringBuilder();
        if (sectionCount > 0) {
            contentDesc.append("章节 ").append(sectionCount).append(" 个");
        }
        if (lessonCount > 0) {
            contentDesc.append(contentDesc.length() > 0 ? "、" : "").append("课时 ").append(lessonCount).append(" 个");
        }
        if (hasMeeting) {
            contentDesc.append(contentDesc.length() > 0 ? "、" : "").append("腾讯会议");
        }
        throw new ValidateException("该课程已有内容（" + contentDesc + "），建立引用后原内容将不可见，请先清空内容再引用");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unreferenceCourse(Integer shId, Long courseId) {
        AssertUtils.error(shId == null || courseId == null, "请选择课程");
        ZpTrainingCourse course = courseContentResolver.getCourse(shId, courseId);
        AssertUtils.error(course == null, "未找到课程！");
        // 已有报名学员时不能解除引用：解除后该课程内容会突然变空，学员无法继续学习
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        if (signUpInfo != null) {
            boolean hasSignUp = signUpUserService.getRegisteredUserExist(shId, signUpInfo.getId());
            AssertUtils.error(hasSignUp, "该课程已有报名学员，不能取消引用");
        }
        courseMapper.unreferenceContent(shId, courseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long courseId) {
        AssertUtils.error(shId == null || courseId == null, "请选择课程");
        ZpTrainingCourse old = courseMapper.selectByPrimaryKey(courseId);
        // 归属按库校验：不是本协会的课程一律按「未找到」拒绝，避免只知道 id 就能删掉别的协会的课程；
        // 已软删的课程同样按「未找到」处理，重复提交或双击不会二次执行清理逻辑
        AssertUtils.error(old == null || Boolean.TRUE.equals(old.getDeleted()) || !Objects.equals(old.getShId(), shId), "未找到课程！");
        // 被引用的内容源课程不能删：引用课程的内容行还在，删了会让引用方直接变空
        int refCount = courseContentResolver.countReferences(shId, old.getId());
        if (refCount > 0) {
            // 提示具体被哪几门课程引用，方便秘书处先去引用方取消引用；课程过多只列前 5 门，避免提示过长
            List<String> refTitles = courseContentResolver.listReferencingTitles(shId, old.getId());
            String names = refTitles.stream().filter(StringUtils::isNotBlank).limit(5).collect(Collectors.joining("、"));
            String refDesc = StringUtils.isBlank(names) ? refCount + " 门课程" : names + (refCount > 5 ? " 等 " + refCount + " 门课程" : "");
            throw new ValidateException("该课程正在被引用，无法删除：" + refDesc);
        }
        courseMapper.logicDeleteById(old.getId());
        // 关联数据清理的租户条件统一用登录态 shId（上面已与库内归属比对过），不采信请求体
        courseMapper.updateSortByDelete(shId, old.getSortOrder(), CommonUtil.firstCsvId(old.getTagId()));
        signUpUserService.deleteBySubjectIdAndType(shId, old.getId());
        signUpInfoService.deleteBySubjectId(old.getId(), shId);
        //积分规则
        userPointService.clearPointRelation(old.getId(), UserPointEnum.ONLINE_CLASS_ROOM);
        //报名二维码
        wxacodeService.logicDeleteByTypeAndSubjectId(shId, WxCodeTypeEnum.WX_CODE_COURSE.getKey(), old.getId());
    }

    @Override
    public void online(ZpTrainingCourse course) {
        ZpTrainingCourse dbCourse = courseMapper.selectByPrimaryKey(course.getId());
        // 归属按库校验：shId 由 controller 用登录态覆盖，课程不属于登录协会时按「未找到」拒绝，防改别人的上下线状态
        AssertUtils.error(dbCourse == null || !Objects.equals(dbCourse.getShId(), course.getShId()), "未找到课程！");
        // 上下线接口同样不允许改软删标记：与 updateCourse 同口径，堵住用编辑类接口绕过删除校验的口子
        AssertUtils.error(Boolean.TRUE.equals(course.getDeleted()), "删除课程请使用删除接口");
        // 软删标记与租户列都不落库（selective 跳过 null）
        course.setDeleted(null);
        course.setShId(null);
        course.setUpdateTime(new Date());
        courseMapper.updateByPrimaryKeySelective(course);
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword) {
        return courseMapper.searchTitle(shId, keyword);
    }

    @Override
    public XhySignUpUser getSignUpRecord(Long examinationId, Long userId, Long preferredSignUserId) {
        // 实现已下沉到 TrainingCourseQuerySupport（内部改为直查考试结果 mapper，不再回调 ExaminationService）
        return trainingCourseQuerySupport.getSignUpRecord(examinationId, userId, preferredSignUserId);
    }

    @Override
    public ZpTrainingCourse courseDetail(Long courseId, Long userId, String openId) {
        ZpTrainingCourse course = getById(courseId);
        AssertUtils.error(course == null, "课程不存在!");
        AssertUtils.error(course.getPublishStatus() == null || course.getPublishStatus() == 0, "课程已下线!");
        // 内容引用信息：详情页展示「本课程内容引用自：X」，编辑内容前按被引用数提示
        courseContentResolver.fillContentReferenceInfo(course);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(course.getShId(), courseId);
        if (signUpInfo.getCertId() != null && signUpInfo.getCertId() > 0) {
            ZpCert cert = certService.getCertById(signUpInfo.getCertId());
            course.setCertName(cert.getCertName());
        }
        XhySignUpUser trainingUser = signUpUserService.getRegisterBySuIdAndUserId(userId, signUpInfo.getId());
        if (course.getExaminationId() > 0 && trainingUser != null) {
            course.setExaminationPassed(trainingUser.getPassed() != null && trainingUser.getPassed() == 1);
            //查找通过的考试结果id
            ZpExaminationResult result = examinationService.getLastExamResult(course.getExaminationId(), trainingUser.getId(), trainingUser.getUserId(), 1);
            course.setExamResultId(result == null ? null : result.getId());
            ZpExamination examination = examinationService.getExaminationById(course.getExaminationId());
            course.setResitEnable(examination.getResitEnable());
        }
        int registerCount = signUpRequestService.getSignUpRegisterCount(userId, signUpInfo.getId());
        course.setRegisterCount(registerCount);
        course.setSuId(signUpInfo.getId());
        course.setFeeDesc(signUpInfo.getFeeDesc());
        course.setFeeRemark(signUpInfo.getFeeRemark());
        course.setPayed(trainingUser != null);
        course.setTuId(trainingUser == null ? null : trainingUser.getId());
        course.setClassHours(trainingUser == null ? null : onlineClassroomService.getPartakeHours(course.getShId(), userId, courseId));
        course.setTotalHours(onlineClassroomService.getTotalHoursByCourseId(course.getShId(), courseId));
        //后端返回“0”值导致前端判断错误，临时处理返回null，小程序3.0.9以后可以去除
        if (course.getExaminationId() == null || course.getExaminationId() == 0) {
            course.setExaminationId(null);
        }
        if (userId > 0) {
            articleInteractiveService.addOrUpdateInteractive(course.getShId(), courseId, userId, 5);
        }
        return course;
    }

    @Override
    public List<XhyTrainingSection> getSectionsByCourseId(Long courseId) {
        // 拿不到登录协会的入口（小程序公开接口只传课程 id）退化为只按 id 解析，保持原行为
        return getSectionsByCourseId(null, courseId);
    }

    @Override
    public List<XhyTrainingSection> getSectionsByCourseId(Integer shId, Long courseId) {
        // 引用课程按「内容源课程」取章节，入参仍是原课程 id；带 shId 时同时校验课程归属，避免按 id 越权读
        Long contentCourseId = courseContentResolver.resolveByCourseId(shId, courseId);
        ZPExample example = new ZPExample(XhyTrainingSection.class);
        example.or().andEqualTo("courseId", contentCourseId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return sectionMapper.selectByExample(example);
    }

    @Override
    public void addSection(Integer shId, XhyTrainingSection section) {
        // 引用方新增章节也要落到内容源课程，否则引用课程会多出只有自己可见的章节；
        // 协会取登录主体：课程不属于该协会直接报错，禁止用别的协会 courseId 往对方库里写章节
        ZpTrainingCourse contentCourse = courseContentResolver.getContentCourse(shId, section.getCourseId());
        section.setCourseId(contentCourse.getId());
        section.setShId(contentCourse.getShId());
        section.setId(SequenceUtils.getLongSequence());
        sectionMapper.insertSelective(section);
    }

    @Override
    public void updateSection(Integer shId, XhyTrainingSection section) {
        AssertUtils.error(section == null || section.getId() == null, "参数错误");
        XhyTrainingSection exist = sectionMapper.selectByPrimaryKey(section.getId());
        // 章节归属按库校验：不是本协会的章节一律按「未找到」拒绝，避免靠 id 改别人的数据
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "未找到章节！");
        if (section.getCourseId() != null && !Objects.equals(section.getCourseId(), exist.getCourseId())) {
            // 带课程 id 的保存同样落到内容源课程，且目标课程必须在登录协会内
            ZpTrainingCourse contentCourse = courseContentResolver.getContentCourse(shId, section.getCourseId());
            section.setCourseId(contentCourse.getId());
        } else {
            // 课程未变：置空后 selective 会跳过，避免把章节改挂到请求体里的课程
            section.setCourseId(null);
        }
        // shId 一律不允许由请求体改（selective 跳过 null）
        section.setShId(null);
        sectionMapper.updateByPrimaryKeySelective(section);
    }

    @Override
    public void deleteSection(Integer shId, Long sectionId) {
        AssertUtils.error(shId == null || sectionId == null, "参数错误");
        XhyTrainingSection exist = sectionMapper.selectByPrimaryKey(sectionId);
        // 归属按库校验（与 add/updateSection 同一口径）：不是本协会的章节一律按「未找到」拒绝。
        // logicDeleteById 只按主键删（where id = ?，没有 sh_id 条件），不先拦住就等于任意协会可按 id 删别人的章节
        AssertUtils.error(exist == null || !Objects.equals(exist.getShId(), shId), "未找到章节！");
        sectionMapper.logicDeleteById(sectionId);
    }

    @Override
    public List<ZpTrainingCourse> getPackageCourses(Integer shId, String title) {
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("isPackage", 1);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        example.setOrderByClause("create_time desc");
        return courseMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getExaminationResultList(Integer shId, Long courseId, Boolean pass, Integer examType, Integer page, Integer size, String keyword, String sortField, String sortType, Long userId, Integer correctStatus) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(courseId, 2);
        // 先核对报名事项租户，再按其报名表单查成绩，防止仅凭 courseId 跨协会读取结果。
        AssertUtils.error(signUpInfo == null || !Objects.equals(shId, signUpInfo.getShId()), "未找到报名事项");
        PageHelper.startPage(page, size);
        // 学员详情从课程维度查看答卷，必须带当前用户，避免同一考试挂多门课时串到其他报名。
        List<ExaminationResultVo> resultVoList = examinationService.getExamResultList(signUpInfo.getShId(), signUpInfo.getId(), signUpInfo.getFormId(), pass, keyword, examType, sortField, sortType, userId, correctStatus);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(resultVoList).getTotal()));
        map.put("list", resultVoList);
        map.put("needCorrectCount", examinationService.countNeedCorrect(signUpInfo.getShId(), signUpInfo.getId(), examType, userId));
        map.put("showSignColumn", examinationService.hasSignConfirmResult(shId, signUpInfo.getId(), examType, userId));
        return map;
    }

    @Override
    public void createExamination(ZpExamination examination, Integer shId) {
        examination.setShId(shId);
        createExamination(examination);
    }

    private void createExamination(ZpExamination examination) {
        examination.setType(4);
        examinationService.createExamination(examination);
    }

    @Override
    public void updateExamination(ZpExamination examination, Integer shId) {
        ZpExamination exist = examinationService.getDetail(examination.getId(), shId);
        AssertUtils.error(exist == null, "未找到考试！");
        examination.setShId(shId);
        updateExamination(examination);
    }

    private void updateExamination(ZpExamination examination) {
        examinationService.updateExamination(examination);
    }

    @EventListener(TagDeleteEvent.class)
    @Transactional(rollbackFor = Exception.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.TRAINING.getType())) {
            return;
        }
        List<ZpTrainingCourse> courses = courseMapper.getByTagId(event.getShId(), event.getTagId());
        if (CollUtil.isEmpty(courses)) {
            return;
        }
        List<ZpTrainingCourse> updates = new ArrayList<>(courses.size());
        for (ZpTrainingCourse course : courses) {
            ZpTrainingCourse update = new ZpTrainingCourse();
            update.setId(course.getId());
            update.setTagId(CommonUtil.removeIdFromCsv(course.getTagId(), event.getTagId()));
            updates.add(update);
        }
        courseMapper.batchUpdateSelective(updates);
    }

    private int getCourseMaxSort(Integer shId, String tagId) {
        tagId = tagId == null ? "0" : tagId;
        return courseMapper.getMaxSort(shId, tagId);
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        example.or().andIn("id", ids);
        return courseMapper.selectByExample(example).stream().collect(Collectors.toMap(e -> e.getId().toString(), ZpTrainingCourse::getTitle));
    }

    /**
     * 更换报名人员
     * @param signUpUser
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeSignUser(XhySignUpUser signUpUser, Integer shId) {
        XhySignUpUser beforeUser = signUpUserService.getByIdAndShId(signUpUser.getId(), shId);
        AssertUtils.error(beforeUser == null, "培训报名记录不存在");
        signUpUser.setShId(shId);
        changeSignUser(signUpUser);
    }

    private void changeSignUser(XhySignUpUser signUpUser) {
        XhySignUpUser beforeUser = signUpUserService.getById(signUpUser.getId());
        AssertUtils.error(beforeUser == null, "培训报名记录不存在");
        // 后续迁移范围使用数据库报名记录的协会归属，不直接信任换人请求里的 shId。
        Integer shId = beforeUser.getShId();
        // 先按报名手机号/身份证完成账号重新关联，避免使用请求中可能过期的 userId。
        signUpUserService.changeSignUser(signUpUser);
        //获取报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(beforeUser.getSuId());
        AssertUtils.error(signUpInfo == null, "未找到培训报名信息");
        //获取所有的课程内容id
        List<Long> classroomIds = onlineClassroomService.getOnlineClassrooms(shId, null, null, null, null, signUpInfo.getSubjectId(), null, null, null).stream().map(ZpOnlineClassroom::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(classroomIds)) {
            //更换课程学习记录所属人（模型 2：只迁移本课程下的观看记录，别把其它课程的进度一起改）
            List<ZpArticleInteractive> articleInteractiveList = articleInteractiveService.getInteractiveByArticleIds(shId, classroomIds, beforeUser.getUserId(), 7, signUpInfo.getSubjectId());
            if (CollUtil.isNotEmpty(articleInteractiveList)) {
                for (ZpArticleInteractive articleInteractive : articleInteractiveList) {
                    articleInteractive.setUserId(signUpUser.getUserId());
                }
                articleInteractiveService.batchUpdate(articleInteractiveList);
            }
            // 同一事务内处理在线课堂学时去重和转移，避免观看记录与学时流水分属两人。
            // 模型 2：同一课时可在多门课下各有一条流水，迁移必须限定本次报名课程
            // 存量学时（course_id 为空）先归位：报名课程就是内容课程时这些空白行属于本课程，
            // 不归位则既不参与去重也不会被迁移；引用课程不能归位（空白行属于内容源课程）
            // 这里只为决定「要不要归位」，课程被软删/引用数据异常时按非自有内容跳过即可，
            // 不能用 resolveByCourseId 的抛错版本，否则历史脏数据会让整个换人流程失败
            ZpTrainingCourse signUpCourse = courseContentResolver.getCourse(shId, signUpInfo.getSubjectId());
            boolean ownContent = signUpCourse != null && (signUpCourse.getContentSourceId() == null || signUpCourse.getContentSourceId() <= 0);
            if (ownContent) {
                memberClassHourService.attachLegacyOnlineClassHours(shId, beforeUser.getUserId(), signUpInfo.getSubjectId(), classroomIds);
            }
            memberClassHourService.updateTrainingClassHoursOwner(shId, beforeUser.getUserId(), signUpUser.getUserId(), signUpInfo.getSubjectId(), classroomIds);
        }
        if (!Objects.equals(beforeUser.getUserId(), signUpUser.getUserId()) && Arrays.asList(1, 6).contains(beforeUser.getRegistrationStatus())) {
            // 提交后按最终流水重算新旧用户；旧学员行永久保留，最新学习时间允许下降或清空。
            eventPublisher.publishEvent(TrainingStudentChangedEvent.redundancyRecalculate(shId, Arrays.asList(beforeUser.getUserId(), signUpUser.getUserId())));
        }
    }

    @Override
    public PageRespVo<ZpTencentMeeting> getTencentMeetings(Integer shId, Long courseId, Long sectionId, Integer page, Integer size, Long userId) {
        // 引用课程按内容源课程查会议的逻辑下沉在 TencentMeetingService（type=1 时解析）；报名/签名校验仍用报名课程 id
        PageRespVo<ZpTencentMeeting> respVo = tencentMeetingService.getList(shId, courseId, 1, true, sectionId, page, size);
        //报名没成功不允许看到会议号
        if (userId != null) {
            XhySignUpUser signUpUser = null;
            if (userId > 0) {
                XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, courseId);
                if (signUpInfo != null) {
                    signUpUser = signUpUserService.getEffectiveUser(shId, signUpInfo.getId(), userId);
                }
            }
            if (signUpUser == null || signUpUser.getRegistrationStatus() != 1) {
                respVo.getList().forEach(e -> e.setMeetingNo(null));
            }
        }
        return respVo;
    }

    @Override
    public void createOnlineClassroom(ZpOnlineClassroom onlineClassroom) {
        exerciseService.dealExercise(onlineClassroom);
        onlineClassroomService.insert(onlineClassroom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOnlineClassroom(ZpOnlineClassroom onlineClassroom, Integer loginShId) {
        // 随堂练习映射照旧处理，课时归属校验交给 content 域（按登录协会核对库里课时的协会）；
        // 加事务是因为 dealExercise 可能先建练习，随后归属校验失败时必须一起回滚
        exerciseService.dealExercise(onlineClassroom);
        onlineClassroomService.update(onlineClassroom, loginShId);
    }

    @Override
    public ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId) {
        return getOnlineClassroomDetail(id, userId, null);
    }

    @Override
    public ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId, Long courseId, Integer shId) {
        ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, userId, courseId, shId);
        exerciseService.setExerciseInfo(detail);
        return detail;
    }

    @Override
    public ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId, Long courseId) {
        ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, userId, courseId);
        exerciseService.setExerciseInfo(detail);
        return detail;
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(OrderTypeEnum.TRAINING_FEE.getOrderType());
    }
}
