package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.ExaminationResultVo;
import com.shy.db.vo.PageRespVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/1
 */
@RestController
@RequestMapping("${minaCp.name}/training")
@Tag(name= "微信培训课程")
public class WxTrainingCourseController {

    @Autowired
    private TrainingService trainingService;
    @Autowired
    private OnlineClassroomService onlineClassroomService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private TencentMeetingService tencentMeetingService;

    @GetMapping("courseList")
    @Operation(summary = "获取课程列表")
    public Object courseList(@RequestParam Integer shId, @RequestUser(false) Long userId, @RequestParam Integer page,
                             @RequestParam Integer size, Integer tagId, String title) {
        Map<String, Object> courseList = trainingService.getCourseListByUser(shId, userId, page, size, tagId, title);

        return ResponseUtil.ok(courseList);
    }

    @GetMapping("sections")
    @Operation(summary="培训章节列表")
    public Object sections(@RequestParam Long courseId) {
        List<XhyTrainingSection> sections = trainingService.getSectionsByCourseId(courseId);
        return ResponseUtil.ok(sections);
    }

    @GetMapping("courseDetail")
    public Object courseDetail(@RequestParam(value = "xh_id",required = false)Integer shId, @RequestParam Long courseId, @RequestUser(false) Long userId) {
        ZpTrainingCourse course = trainingService.courseDetail(courseId, userId, null);
        return ResponseUtil.ok(course);
    }

    @GetMapping("myCourse")
    public Object myCourse(@RequestUser Long userId,@RequestParam(value = "xh_id",required = false)Integer shId) {
        List<ZpTrainingCourse> myCourse = trainingService.getMyCourse(userId);
        return ResponseUtil.ok(myCourse);
    }


    @GetMapping("myExamination")
    @DesensitizationData
    public Object myExamination(@RequestUser Long userId, @RequestParam(value = "xh_id")Integer shId, Long examinationId) {
        List<ExaminationResultVo> result = examinationService.getExaminationResultByUserId(userId, shId, examinationId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("payFree")
    public Object payFree() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("tagList")
    public Object tagList(@RequestParam Integer shId){
        List<XhyClassification> tagList = trainingService.getTagListWithUsed(shId);
        return ResponseUtil.ok(tagList);
    }

    @GetMapping("tabs")
    public Object tabs(@RequestParam Integer shId, @RequestParam Long courseId,Long sectionId) {
        List<Integer> courseTabs = onlineClassroomService.getTrainingCourseTabs(shId, courseId, sectionId);
        return ResponseUtil.ok(courseTabs);
    }

    @GetMapping("tencentMeetings")
    public Object tencentMeetings(@RequestParam Integer shId, @RequestParam Long courseId, @RequestParam Integer page,
                                  @RequestParam Integer size,Long sectionId,@RequestUser(false) Long userId) {
        PageRespVo<ZpTencentMeeting> map = trainingService.getTencentMeetings(shId, courseId, sectionId, page, size, userId);
        return ResponseUtil.ok(map);
    }
}
