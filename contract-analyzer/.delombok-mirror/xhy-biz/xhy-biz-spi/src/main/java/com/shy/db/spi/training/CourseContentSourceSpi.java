package com.shy.db.spi.training;

/**
 * 课程内容引用读取 SPI：content 域不直接读 training 表，通过本接口拿解析结果与被引用数。
 */
public interface CourseContentSourceSpi {

    /**
     * 把「课程 id」解析成真正承载章节/课时的内容课程 id；自有内容返回自身。
     * 读链路容错：课程不存在时原样返回入参，保持原查询结果为空而不是抛异常。
     */
    Long resolveContentCourseId(Integer shId, Long courseId);

    /**
     * 写链路专用：解析内容课程 id，课程不存在或不属于该协会时直接报错。
     * 课时/会议的写入必须确认课程真实归属，否则会把数据挂到引用课程 id 或别的协会下。
     */
    Long requireContentCourseId(Integer shId, Long courseId);

    /**
     * 被引用课程数，供引用课程编辑前的「修改会同步到 N 门课程」提示。
     */
    Integer countReferences(Integer shId, Long courseId);
}
