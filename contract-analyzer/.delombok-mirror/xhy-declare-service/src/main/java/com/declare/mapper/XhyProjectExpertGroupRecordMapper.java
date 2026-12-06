package com.declare.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectExpertGroupRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author
 * @since 2025-09-23
 */
public interface XhyProjectExpertGroupRecordMapper extends BaseMapper<XhyProjectExpertGroupRecord> {


    /**
     * 根据专家组ID查询申报记录列表
     *
     * @param shId      商会ID
     * @param groupId   专家组ID
     * @return 记录列表
     */
    List<XhyProjectExpertGroupRecordBo> getRecordList(Integer shId, Long declareId, Long groupId,
                                                      Long projectTypeId, String keyword);

    IPage<XhyProjectExpertGroupRecordBo> getRecordPage(IPage<XhyProjectExpertGroupRecordBo> page,
                                                       Integer shId, Long declareId, Long groupId,
                                                       Long projectTypeId, String keyword);

    List<XhyProjectExpertGroupRecordBo> getByRecordIds(Integer shId, List<Long> recordIds);

    IPage<XhyProjectExpertGroupRecordBo> getRecordListForAssign(XhyPage<XhyProjectExpertGroupRecordBo> pageInfo, Integer shId, Long declareId, Long groupId, Long projectTypeId, String keyword, List<Long> recordIds, Long nodeId, Boolean isAssign);

    IPage<XhyProjectExpertGroupRecordBo> getRecordPageWithScore(XhyPage<XhyProjectExpertGroupRecordBo> pageInfo,
                                                                Integer shId, Long declareId, Long groupId,
                                                                Long projectTypeId, String keyword, Long nodeId,
                                                                boolean sortByScore, boolean asc, Long resultTypeId,
                                                                boolean excludeClosed);
}
