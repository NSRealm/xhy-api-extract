package com.shy.superAdmin;

import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.filter.TypeFilter;

import java.io.IOException;

/**
 * 超管组件扫描范围是 com.shy。
 * 5.10.0 数据迁移的历史回填服务留在培训模块，只放行这个类。
 * 用户删除学员监听同样留在培训模块，一并放行。
 * 回填服务复用的学员冗余数据重算组件也留在培训模块，它只依赖 Mapper，同样放行。
 * 不能把其余培训 Service、导出策略、补考支付和学时监听注册进来。
 * 报名、问卷是这次依赖培训模块才进入 classpath 的，同样不注册。
 */
public class SuperAdminBizJarExcludeFilter implements TypeFilter {

    /**
     * 积分等模块超管原来就依赖，不能放进这里。
     */
    private static final String[] EXCLUDED_MODULES = {
            "xhy-biz-training",
            "xhy-biz-signup",
            "xhy-biz-questionnaire"
    };

    /**
     * 5.10.0 数据迁移回填服务放在培训模块，超管控制器要注入它。用户删除监听要跟着软删学员。其余培训 Bean 仍然排除。
     * 放行的类只能依赖 Mapper 这类基础能力（Mapper 由 @MapperScan 注册，不受本过滤器影响）；
     * 一旦被放行的类注入了培训模块的业务 Service，超管启动时会直接缺 Bean。
     */
    private static final String BACKFILL_SERVICE = "com.shy.db.service.impl.TrainingHistoryBackfillService";
    private static final String USER_DELETE_LISTENER = "com.shy.db.event.TrainingStudentUserDeleteListener";
    private static final String STUDENT_STATS_SUPPORT = "com.shy.db.service.support.TrainingStudentStatsSupport";

    /**
     * 课程内容引用 SPI（task 4099）：content 域的 ArticleInteractive/OnlineClassroom/TencentMeeting 都注入该契约，
     * 超管装配了 content 就必须有实现，否则启动直接报缺 Bean。
     * 实现类及其依赖的 CourseContentResolver 都只读 zp_training_course（仅 ZpTrainingCourseMapper），
     * 不碰培训模块业务 Service，放行不破坏本过滤器的隔离目的。
     */
    private static final String COURSE_CONTENT_SOURCE_SPI = "com.shy.db.training.spi.CourseContentSourceSpiImpl";
    private static final String COURSE_CONTENT_RESOLVER = "com.shy.db.service.support.CourseContentResolver";

    @Override
    public boolean match(MetadataReader metadataReader, MetadataReaderFactory metadataReaderFactory) throws IOException {
        String className = metadataReader.getClassMetadata().getClassName();
        // 这些类必须注册：否则超管跑不了回填、删用户时软删不了学员、回填里也重算不了学员冗余数据，
        // 以及 content 域拿不到课程内容引用实现（启动即缺 CourseContentSourceSpi）。
        if (BACKFILL_SERVICE.equals(className)
                || USER_DELETE_LISTENER.equals(className)
                || STUDENT_STATS_SUPPORT.equals(className)
                || COURSE_CONTENT_SOURCE_SPI.equals(className)
                || COURSE_CONTENT_RESOLVER.equals(className)) {
            return false;
        }
        // 本地是 .../xhy-biz-training/target/classes，打包后是 xhy-biz-training-1.0.0.jar
        String location = metadataReader.getResource().getURL().toString();
        for (String module : EXCLUDED_MODULES) {
            if (location.contains(module)) {
                return true;
            }
        }
        return false;
    }
}
