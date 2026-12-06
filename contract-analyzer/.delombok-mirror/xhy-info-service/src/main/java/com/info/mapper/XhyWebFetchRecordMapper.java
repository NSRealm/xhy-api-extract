package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebFetchRecord;
import com.info.entity.vo.XhyWebFetchRecordVo;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-05-07
 */
public interface XhyWebFetchRecordMapper extends BaseMapper<XhyWebFetchRecord> {

    XhyPage<XhyWebFetchRecordVo> getByShId(@Param("page") XhyPage<XhyWebFetchRecordVo> page, @Param("shId") Integer shId);
}
