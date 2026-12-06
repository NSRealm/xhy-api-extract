package com.shy.db.training.spi;

import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.service.support.CourseContentResolver;
import com.shy.db.spi.training.CourseContentSourceSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 课程内容引用 SPI 实现：读 zp_training_course，content 域只依赖 SPI 契约。
 */
@Service
public class CourseContentSourceSpiImpl implements CourseContentSourceSpi {

    @Resource
    private CourseContentResolver courseContentResolver;

    @Override
    public Long resolveContentCourseId(Integer shId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            return courseId;
        }
        // 读链路容错：课程不存在（已删/脏 id）时按原 id 返回，保持原查询结果为空而不是抛异常
        ZpTrainingCourse course = courseContentResolver.getCourse(shId, courseId);
        if (course == null) {
            return courseId;
        }
        return courseContentResolver.resolve(course);
    }

    @Override
    public Integer countReferences(Integer shId, Long courseId) {
        return courseContentResolver.countReferences(shId, courseId);
    }

    @Override
    public Long requireContentCourseId(Integer shId, Long courseId) {
        // 写链路严格校验：课程本身不存在/不属于该协会时直接抛错，避免课时挂到别人的课程上；
        // 内容源课程已删（脏引用）时与读链路同口径，按自有内容返回，不再卡住新增章节/课时
        return courseContentResolver.resolve(shId, courseId);
    }
}
