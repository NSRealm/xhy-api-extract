package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.entity.ZpOnlineClassroom;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/10
 */
public interface OnlineClassroomService {

    Map<String, Object> getList(Integer shId, Integer categorySn, String title, Integer publishStatus,
                                Long courseId, Long userId, Integer page, Integer size, Integer type, Long sectionId);

    List<ZpOnlineClassroom> getOnlineClassrooms(Integer shId, Integer categorySn, Long sectionId, String title,
                                                Integer publishStatus, Long courseId, Integer type,
                                                Integer page, Integer size);

    void insert(ZpOnlineClassroom onlineClassroom);

    /**
     * 编辑课时（带登录协会）：loginShId 用于校验课时归属，请求体里的 shId 一律不采信；
     * 课程内容引用解析也按登录协会校验，避免把课时改挂到别的协会课程上。
     */
    void update(ZpOnlineClassroom onlineClassroom, Integer loginShId);

    ZpOnlineClassroom getDetail(Long id, Long userId);

    /**
     * 按主键取课时（不填进度），供「课程与课时是否匹配」等校验使用。
     */
    ZpOnlineClassroom getById(Long id);

    /**
     * 课时详情（含「我的进度」）；courseId 是学员当前在学的报名课程，模型 2 下进度按「课程 + 课时」区分。
     */
    ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId);

    /**
     * 按登录租户查课时详情；shId 非空时课时必须属于该租户。
     */
    ZpOnlineClassroom getDetail(Long id, Long userId, Long courseId, Integer shId);

    /** 统计课程总学时（带 shId 做协会隔离） */
    Float getTotalHoursByCourseId(Integer shId, Long courseId);

    /**
     * 统计课程下的课时数（含下架/文件类型）：供「课程是否已有内容」等校验使用，
     * 与列表/页签的探测口径区分开，校验不能因为过滤条件漏判。
     */
    int countByCourseId(Integer shId, Long courseId);

    List<Integer> getTrainingCourseTabs(Integer shId, Long courseId, Long sectionId);

    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    void moveOnlineClassroom(Long onlineClassroomId, Integer upDown, Integer shId);

    Float getPartakeHours(Integer shId, Long userId, Long courseId);

    void bindingSection(List<Long> classRoomIds, Long sectionId, Integer shId);

    ZpOnlineClassroom copy(Long id, Integer shId);

    void batchDelete(List<Long> ids, Integer shId);

    void batchInsert(List<ZpOnlineClassroom> classroomList);

    void batchUpdateOnline(List<Long> ids, Boolean isOnline, Integer shId);

    void batchUpdateChoice(List<Long> ids, Boolean isChoice, Integer shId);
}
