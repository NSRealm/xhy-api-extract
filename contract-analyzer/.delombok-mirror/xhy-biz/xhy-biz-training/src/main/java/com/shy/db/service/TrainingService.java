package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.dto.TrainingSignUserSearchDto;
import com.shy.db.entity.*;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.PageRespVo;
import com.shy.db.vo.TrainingUserVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/27
 */
public interface TrainingService extends OrderTitleService {

    Map<String, Object> getCourseList(Integer shId, Integer publishStatus, String title, Integer page, Integer size, Integer tagId, Long userId);

    void createCourse(ZpTrainingCourse course, Long userId);

    void updateCourse(ZpTrainingCourse course);

    /**
     * 按当前登录租户调整课程排序，避免按 id 操作到其它协会课程。
     */
    void moveCourse(Long courseId, Integer sortOrder, Integer shId);

    /**
     * 按当前登录租户复制课程，源课程必须属于该租户。
     */
    Long copyCourse(Long courseId, Long optUserId, Integer shId);

    /**
     * 建立内容引用：引用课程的内容指向同协会的源课程（只允许一级引用，不能引用自己）。
     */
    void referenceCourse(Integer shId, Long courseId, Long sourceCourseId);

    /**
     * 取消内容引用：有报名记录时拒绝（否则学员内容会突然变空）；解除后该课程内容为空。
     */
    void unreferenceCourse(Integer shId, Long courseId);

    ZpTrainingCourse getById(Long id);

    ZpTrainingCourse getByIdWithFee(Long id, boolean withFee);

    ZpTrainingCourse getCourseDetailByExaminationId(Long examinationId);

    List<ZpTrainingCourse> getMyCourse(Long userId);

    /**
     * 按登录租户查课程；shId 非空时课程必须属于该租户。
     */
    ZpTrainingCourse getCourseById(Long courseId, Integer shId, Boolean withCreateUser);

    Map<String, Object> getTrainingUsers(Long courseId, String keyword, Boolean certAward, Integer page, Integer size, Integer registrationStatus, BigDecimal classHoursMin, BigDecimal classHoursMax);

    /**
     * 查询在线课程报名列表，包含动态表单答案与课程展示字段。
     */
    Map<String, Object> getTrainingUsers(TrainingSignUserSearchDto dto);

    List<TrainingUserVo> getTrainingUsers(Long courseId, String keyword, Boolean certAward);

    List<ZpTrainingCourse> getCourseByIds(List<Long> courseIds);

    void addClassHours(Long tuId, ZpOnlineClassroom classHours, Integer term);

    /**
     * 会员自助上报学时：operatorUserId 必须是报名学员本人；管理端/教师代操作走独立授权入口。
     */
    void addClassHours(Long tuId, Long operatorUserId, ZpOnlineClassroom classHours, Integer term);

    /**
     * 上报观看/互动记录：type=7 课时观看必须带课程 id，并校验「课程包含该课时 + 用户已报名」；
     * 在线课堂课时（course_id = 0）允许 courseId = 0 并跳过课程/报名校验。
     */
    void addLessonInteractive(ZpArticleInteractive record);

    String exportUsers(Long courseId);

    /**
     * 按指定列异步导出在线课程报名列表。
     */
    String exportUsers(TrainingSignUserSearchDto dto, Long taskId);

    Map<String, Object> getCourseListByUser(Integer shId, Long userId, Integer page, Integer size, Integer tagId, String title);

    /**
     * 官网培训主页：SQL 窗口函数取各分类前 limit 条，Java 补价格并组装 sections；
     * 单分类更多列表请用 getCourseListByUser 分页。
     */
    Map<String, Object> getPcCourseHome(Integer shId, Integer limitPerSection);

    /**
     * 批量填充报名费 fee / noMemberFee
     */
    void fillCourseFees(List<ZpTrainingCourse> courses);

    /**
     * 官网培训详情（只读已有报名码，不补生成；含资费说明、学时、证书名）
     */
    ZpTrainingCourse getPcCourseDetail(Integer shId, Long courseId);

    void generateQrCode(ZpTrainingCourse course);

    List<XhyClassification> getTagListWithUsed(Integer shId);

    /**
     * 删除课程：被其他课程引用的内容源课程不允许删；同时清理报名、二维码、积分等关联数据。
     * 课程归属按「登录协会 + 课程 id」校验，不是本协会的课程一律按「未找到」拒绝。
     */
    void delete(Integer shId, Long courseId);

    void online(ZpTrainingCourse course);

    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    /**
     * 按考试反查用户有效报名。多培训绑定同一考试时，优先用 preferredSignUserId，
     * 否则取已有该场考试成绩的报名，再否则取最新有效报名。
     */
    XhySignUpUser getSignUpRecord(Long examinationId, Long userId, Long preferredSignUserId);

    ZpTrainingCourse courseDetail(Long courseId, Long userId, String openId);

    List<XhyTrainingSection> getSectionsByCourseId(Long courseId);

    /**
     * 按协会 + 课程 id 取章节：引用课程按内容源课程取，shId 用于校验课程归属（服务端取登录主体；
     * 小程序公开入口拿不到登录协会时走不带 shId 的重载）。
     */
    List<XhyTrainingSection> getSectionsByCourseId(Integer shId, Long courseId);

    /**
     * 新增章节：shId 取登录主体，章节落到该协会下的内容课程，禁止用别的协会 courseId 写入。
     */
    void addSection(Integer shId, XhyTrainingSection section);

    /**
     * 编辑章节：按登录协会校验原章节归属，带课程 id 时只允许改挂到同协会的内容课程。
     */
    void updateSection(Integer shId, XhyTrainingSection section);

    /**
     * 删除章节：shId 取登录主体，按库里章节归属校验，禁止按 id 删除别的协会的章节。
     */
    void deleteSection(Integer shId, Long sectionId);

    List<ZpTrainingCourse> getPackageCourses(Integer shId, String title);

    /**
     * 查询课程考试成绩，shId 必须来自当前登录主体并用于校验报名事项归属。
     */
    Map<String, Object> getExaminationResultList(Integer shId, Long courseId, Boolean pass, Integer examType, Integer page,
                                                 Integer size, String keyword, String sortField, String sortType,
                                                 Long userId, Integer correctStatus);

    /**
     * 管理端创建考试时按登录租户归属写入，避免前端指定 shId。
     */
    void createExamination(ZpExamination examination, Integer shId);

    /**
     * 管理端更新考试前先校验考试属于当前租户。
     */
    void updateExamination(ZpExamination examination, Integer shId);

    /**
     * 更换报名人员
     * @param signUpUser
     */
    /**
     * 管理端更换报名人员时先校验原报名记录属于当前租户。
     */
    void changeSignUser(XhySignUpUser signUpUser, Integer shId);

    PageRespVo<ZpTencentMeeting> getTencentMeetings(Integer shId, Long courseId, Long sectionId, Integer page, Integer size, Long userId);

    void createOnlineClassroom(ZpOnlineClassroom onlineClassroom);

    /**
     * 编辑课时（带登录协会）：随堂练习照旧处理，课时归属按登录协会校验，请求体 shId 不采信。
     */
    void updateOnlineClassroom(ZpOnlineClassroom onlineClassroom, Integer loginShId);

    ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId);

    /**
     * 课时详情（含「我的进度」）：courseId 为学员当前在学的报名课程，模型 2 下进度按课程 + 课时区分。
     */
    ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId, Long courseId);

    /**
     * 按登录租户查课时详情；shId 非空时课时必须属于该租户。
     */
    ZpOnlineClassroom getOnlineClassroomDetail(Long id, Long userId, Long courseId, Integer shId);
}
