package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCommitteeActivityTopic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 专委会活动-申报主题（xhy_committee_activity_topic）：以通用 CRUD 为主。
 * <p>
 * 唯一的自定义 SQL 是 {@link #updateBasic}：编辑时**截止时间可能被清空**，而 tk-MyBatis 的
 * {@code updateByPrimaryKeySelective} 会跳过 null 字段，导致"清空截止时间"永远落不了库；
 * 这里用显式 SET 语句把 name 与 deadline（含 NULL）一起写死。
 */
@Mapper
public interface XhyCommitteeActivityTopicMapper extends CustomerMapper<XhyCommitteeActivityTopic> {

    /**
     * 更新主题基础信息（名称 + 截止时间 + 关联活动模板，**传 null 时也写 NULL**）。
     * 不动上下线/发布时间（那是 publish 接口的职责），条件里恒带 sh_id 与 deleted。
     *
     * @return 影响行数（0 = 主题不存在/已删/不属于该租户）
     */
    int updateBasic(@Param("shId") Integer shId, @Param("id") Long id, @Param("topicName") String topicName,
                    @Param("deadlineTime") Date deadlineTime, @Param("settingTemplateId") Integer settingTemplateId,
                    @Param("updateUserId") Long updateUserId, @Param("updateTime") Date updateTime);
}
