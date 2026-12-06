package com.shy.db.dao;

import com.shy.common.vo.CompressUrlListVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCompressUrl;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyCompressUrlMapper extends CustomerMapper<XhyCompressUrl> {

    /**
     * 分页查询压缩列表，结果集直接映射为 VO
     *
     * @param shId        协会ID
     * @param status      状态
     * @param title       视频标题（模糊搜索）
     * @param courseTitle 在线培训课程标题（模糊搜索）
     * @return 列表
     */
    List<CompressUrlListVo> selectListWithTitle(@Param("shId") Integer shId, @Param("status") Integer status,
                                               @Param("title") String title, @Param("courseTitle") String courseTitle);
}