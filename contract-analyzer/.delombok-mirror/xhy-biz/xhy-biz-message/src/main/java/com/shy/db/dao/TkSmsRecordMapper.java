package com.shy.db.dao;

import com.shy.db.bo.ZpSmsNoticeTimes;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkSmsRecord;
import com.shy.db.vo.SmsBatchResultCountVo;
import com.shy.db.vo.ZpSmsRecordCountByType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface TkSmsRecordMapper extends CustomerMapper<TkSmsRecord> {

    List<ZpSmsNoticeTimes> selectNoticeNumberByThisYear(@Param("shId") Integer shId, @Param("type") int type);

    List<ZpSmsRecordCountByType> getSmsRecordCountByType(Integer shId);

    Integer selectCostCountByShId(Integer shId);

    Integer selectRecordTotalByShId(Integer shId);

    /**
     * 按批次聚合各发送状态的条数（批次列表/详情展示用）。
     * <p>一次取回当页所有批次的计数，避免按批次循环查库；走 idx_batch_result(batch_id, result)。</p>
     *
     * @param shId     协会id（多租户条件，不接受仅按 batchId 查询）
     * @param batchIds 批次id集合，调用方保证非空
     * @return 批次id + 发送状态 + 条数
     */
    List<SmsBatchResultCountVo> countResultByBatchIds(@Param("shId") Integer shId, @Param("batchIds") List<Long> batchIds);

}
