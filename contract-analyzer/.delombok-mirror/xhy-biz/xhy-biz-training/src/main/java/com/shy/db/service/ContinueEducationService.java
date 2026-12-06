package com.shy.db.service;

import com.shy.db.dto.ContinueEducationSignUserSearchDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.entity.XhyContinueEducation;
import com.shy.db.entity.XhyTrainingPackage;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.spi.order.OrderTitleService;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 继续教育服务类
 * @createTime 2026年01月21日 09:56:00
 */
public interface ContinueEducationService extends OrderTitleService {

    /**
     * 获取继续教育列表（分页）
     *
     * @param shId       商会ID
     * @param page       页码
     * @param size       每页数量
     * @param title      标题（模糊查询）
     * @param eduYear    年度
     * @param needOnline
     * @return 分页结果
     */
    Map<String, Object> getList(Integer shId, Integer page, Integer size, String title, Integer eduYear, boolean needOnline);

    /**
     * 根据ID获取继续教育详情
     *
     * @param id     继续教育ID
     * @param shId   商会ID
     * @param userId 当前用户，用于填充 registerCount（可为空）
     * @return 继续教育详情
     */
    XhyContinueEducation getDetail(Long id, Integer shId, Long userId);

    /**
     * 新增继续教育
     * @param continueEducation 继续教育实体
     * @return 新增的ID
     */
    Long add(XhyContinueEducation continueEducation);

    /**
     * 更新继续教育
     * @param continueEducation 继续教育实体
     */
    void update(XhyContinueEducation continueEducation);

    /**
     * 删除继续教育（逻辑删除）
     *
     * @param shId
     * @param id   继续教育ID
     */
    void delete(Integer shId, Long id);

    /**
     * 上下线继续教育
     * @param id 继续教育ID
     * @param publishStatus 发布状态 true-上线 false-下线
     */
    void online(Long id, Boolean publishStatus);

    /**
     * 获取继续教育下的套餐列表
     * @param educationId 继续教育ID
     * @param shId 商会ID
     * @return 套餐列表
     */
    List<XhyTrainingPackage> getPackageList(Long educationId, Integer shId);

    /**
     * 新增套餐
     * @param packageEntity 套餐实体
     * @return 新增的套餐ID
     */
    Long addPackage(XhyTrainingPackage packageEntity);

    /**
     * 更新套餐
     * @param packageEntity 套餐实体
     */
    void updatePackage(XhyTrainingPackage packageEntity);

    /**
     * 删除套餐（逻辑删除）
     * @param packageId 套餐ID
     */
    void deletePackage(Long packageId);

    XhyTrainingPackage packageDetail(Long packageId, Integer shId);

    Map<String, Object> getCourseList(Integer shId, String title, Integer page, Integer size);

    List<ZpExamination> getExamList(Integer shId, String title);

    void createCourse(ZpTrainingCourse course, Long adminId);

    void updateCourse(ZpTrainingCourse course);

    void createExamination(ZpExamination examination);

    void updateExamination(ZpExamination examination);

    /**
     * 报名列表（表单列、综合/更多搜索），返回 {@link com.shy.db.entity.XhySignUpUser} 列表
     */
    Map<String, Object> signUserList(ContinueEducationSignUserSearchDto dto);

    /**
     * 导出继续教育报名列表（异步任务执行体）
     */
    String exportSignUserList(ContinueEducationSignUserSearchDto dto, Long taskId);

    Map<String, Object> getExamResultList(Integer shId, Long educationId, Boolean pass, Integer examType, String keyword, Integer page, Integer size, String sortField, String sortType, Integer correctStatus);

    ExaminationResultDto partakeExamination(Long educationId, Integer shId, Long userId, Integer examinationType);

    /** 模拟选卷，paperId 必须属于当前报名套餐的考试。 */
    ExaminationResultDto partakeExamination(Long educationId, Integer shId, Long userId, Integer examinationType, Long paperId);

    ZpTrainingCourse courseDetail(Integer shId, Long courseId);

    XhyTrainingPackage getSignPackage(Integer shId, Long educationId, Long userId);

    /**
     * 批量查询继续教育（用户动态标题等）
     */
    List<XhyContinueEducation> getByIds(List<Long> ids);
}
