package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CompanySummaryQueryDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.vo.CompanySummaryRowVo;
import com.declare.entity.vo.CompanySummaryStatVo;
import com.declare.entity.vo.ProjectDeclarationCommitCountVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 项目申报记录表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclareRecordMapper extends BaseMapper<XhyProjectDeclareRecord> {

    List<ProjectDeclarationCommitCountVo> getCommitCount(@Param("shId") Integer shId, @Param("decIds") List<Long> decIds, @Param("userId") Long userId);

    List<ProjectDeclarationCommitCountVo> getSubmittedCount(@Param("shId") Integer shId, @Param("decIds") List<Long> decIds, @Param("userIds") List<Long> userIds);

    List<ProjectDeclarationCommitCountVo> getDraftCount(@Param("shId") Integer shId, @Param("decIds") List<Long> decIds, @Param("userIds") List<Long> userIds);

    List<ProjectDeclarationCommitCountVo> getAllRecordCount(@Param("shId") Integer shId, @Param("decIds") List<Long> decIds, @Param("userIds") List<Long> userIds);

    void updateSingleColumnById(@Param("shId") Integer shId, @Param("tableName") String tableName, @Param("columnName") String columnName, @Param("recordId") Long recordId, @Param("answer") String answer);

    XhyPage<XhyProjectDeclareRecordBo> selectRecordPage(@Param("page") XhyPage<XhyProjectDeclareRecord> page,
                                                        @Param("search") RecordSearchDto recordSearchDto);

    /**
     * 按列表相同筛选与排序返回 recordId，用于导出序号映射
     */
    List<Long> selectRecordIdsInListOrder(@Param("search") RecordSearchDto recordSearchDto);

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);

    /**
     * 单位审核汇总表看板：按申报记录的审核单位分组分页。
     * 一条 SQL 完成聚合 + 关联盖章件 + 数据库分页，不做内存分页。
     */
    XhyPage<CompanySummaryRowVo> selectCompanySummaryPage(@Param("page") XhyPage<CompanySummaryRowVo> page,
                                                         @Param("query") CompanySummaryQueryDto query);

    /**
     * 单位审核汇总表看板统计（全量口径，不随筛选变化）
     */
    CompanySummaryStatVo countCompanySummaryStat(@Param("query") CompanySummaryQueryDto query);
}
