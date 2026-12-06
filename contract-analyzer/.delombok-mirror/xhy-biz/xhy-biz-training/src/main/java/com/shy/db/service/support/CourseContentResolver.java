package com.shy.db.service.support;

import com.shy.common.util.AssertUtils;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 课程内容引用解析：读取章节/课时/总学时前，先解析出真正承载内容的课程 id。
 * 只允许一级引用——内容源课程必须是自有内容（content_source_id = 0），防止成环。
 */
@Component
public class CourseContentResolver {

    private static final Logger log = LoggerFactory.getLogger(CourseContentResolver.class);

    @Resource
    private ZpTrainingCourseMapper courseMapper;

    /**
     * 按课程 id 解析内容课程 id：0 表示自有内容返回自身，>0 返回内容源课程 id。
     * 入参仍是调用方手里的原课程 id，调用方不必自己判断引用关系。
     */
    public Long resolve(Integer shId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            return courseId;
        }
        ZpTrainingCourse course = getCourse(shId, courseId);
        AssertUtils.error(course == null, "未找到课程！");
        return resolve(course);
    }

    /**
     * 已有课程对象时直接解析，省一次查询（内容源课程仍需回查校验同协会/未删除/一级引用）。
     * 内容源课程已删时按自有内容返回自身 id，不抛异常：引用失效不能把读接口整页打挂。
     */
    public Long resolve(ZpTrainingCourse course) {
        AssertUtils.error(course == null, "未找到课程！");
        Long sourceCourseId = course.getContentSourceId();
        if (sourceCourseId == null || sourceCourseId <= 0) {
            // 自有内容：课时/章节直接挂在自身课程下
            return course.getId();
        }
        ZpTrainingCourse source = getCourse(course.getShId(), sourceCourseId);
        if (source == null) {
            // 内容源课程已被删除（历史脏数据，或从编辑类接口直接写 deleted 绕过删除校验）：
            // 读链路不再抛错，按「自有内容（当前为空）」返回，否则章节、课时、会议、学时等所有
            // 依赖内容归属的接口都会整页打不开。脏的 content_source_id 由管理端取消引用或存量脚本清理
            log.warn("课程内容引用失效，按自有内容返回：shId={}, courseId={}, contentSourceId={}",
                    course.getShId(), course.getId(), sourceCourseId);
            return course.getId();
        }
        // 只允许一级引用：源课程自己不能再引用别人，否则同一份内容会被二次归属
        AssertUtils.error(source.getContentSourceId() != null && source.getContentSourceId() > 0,
                "被引用的课程不能再引用其他课程");
        return source.getId();
    }

    /**
     * 课程存在时按 id 解析；课程不存在直接报错。
     * 只在调用方拿不到登录协会（如小程序只传 courseId 的公开接口）时使用，优先用带 shId 的重载。
     */
    public Long resolveByCourseId(Long courseId) {
        if (courseId == null || courseId <= 0) {
            return courseId;
        }
        ZpTrainingCourse course = courseMapper.selectByPrimaryKey(courseId);
        AssertUtils.error(course == null || Boolean.TRUE.equals(course.getDeleted()), "未找到课程！");
        return resolve(course);
    }

    /**
     * 按「协会 + 课程 id」解析内容课程 id：多处一次查询同时校验归属，避免只按 id 解析把别的协会课程带进来。
     * shId 为空时退化为只按 id 解析，兼容拿不到登录主体的只读入口。
     */
    public Long resolveByCourseId(Integer shId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            return courseId;
        }
        if (shId == null) {
            return resolveByCourseId(courseId);
        }
        ZpTrainingCourse course = getCourse(shId, courseId);
        AssertUtils.error(course == null, "未找到课程！");
        return resolve(course);
    }

    /**
     * 取内容课程实体（容器课程 id 也返回真正的内容课程）：供写入侧同时校验归属并回填 shId。
     * 与只读的 resolveByCourseId 不同，这里课程不存在直接报错，避免把数据写到不存在的课程上。
     * shId 必须来自登录主体：课程不属于该协会时一律按「未找到」拒绝，杜绝跨协会写入。
     */
    public ZpTrainingCourse getContentCourse(Integer shId, Long courseId) {
        AssertUtils.error(shId == null || courseId == null || courseId <= 0, "请选择课程");
        ZpTrainingCourse course = getCourse(shId, courseId);
        AssertUtils.error(course == null, "未找到课程！");
        Long contentCourseId = resolve(course);
        if (contentCourseId.equals(course.getId())) {
            return course;
        }
        ZpTrainingCourse contentCourse = getCourse(shId, contentCourseId);
        AssertUtils.error(contentCourse == null, "内容源课程不存在！");
        return contentCourse;
    }

    /**
     * 按协会 + 课程 id 取未删除课程，租户条件不能省。
     */
    public ZpTrainingCourse getCourse(Integer shId, Long courseId) {
        if (shId == null || courseId == null || courseId <= 0) {
            return null;
        }
        ZPExample example = new ZPExample(ZpTrainingCourse.class);
        example.or().andEqualTo("shId", shId).andEqualTo("id", courseId).andEqualTo("deleted", false);
        return courseMapper.selectByExampleLimitOne(example);
    }

    /**
     * 被引用课程数（删除校验 / 前端「修改会同步到 N 门课程」提示）。
     */
    public int countReferences(Integer shId, Long courseId) {
        if (shId == null || courseId == null || courseId <= 0) {
            return 0;
        }
        return courseMapper.countByContentSourceId(shId, courseId);
    }

    /**
     * 引用方课程名，删除被引用课程时用于提示具体是哪几门课在引用。
     */
    public List<String> listReferencingTitles(Integer shId, Long courseId) {
        if (shId == null || courseId == null || courseId <= 0) {
            return Collections.emptyList();
        }
        List<String> titles = courseMapper.listTitlesByContentSourceId(shId, courseId);
        return titles == null ? Collections.emptyList() : titles;
    }

    /**
     * 课程详情展示字段：引用来源课程名 + 被引用数。
     * 详情页顶部要标「本课程内容引用自：X」，编辑内容前要按被引用数弹同步确认。
     */
    public void fillContentReferenceInfo(ZpTrainingCourse course) {
        if (course == null) {
            return;
        }
        // 详情是读链路：源课程缺失（历史脏数据、绕过接口的软删）时只返回 contentSourceId，不抛异常，
        // 否则一门课的引用数据坏掉会让 admin/wx/mms 的课程详情整页打不开
        ZpTrainingCourse source = null;
        Long sourceCourseId = course.getContentSourceId();
        if (sourceCourseId != null && sourceCourseId > 0) {
            source = getCourse(course.getShId(), sourceCourseId);
            // 源课程已删时标题就留空，不额外造提示文案
            course.setContentSourceTitle(source == null ? null : source.getTitle());
        }
        // 被引用数按「内容课程」统计：引用方编辑内容实际改的是源内容，同步范围与源课程的引用数一致。
        // 源课程就是上面查出来的那门课，直接复用结果，不再二次回查
        Long contentCourseId = source == null ? course.getId() : source.getId();
        course.setRefCount(countReferences(course.getShId(), contentCourseId));
    }
}
