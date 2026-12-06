package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.vo.TagNumVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyClassificationMapper extends CustomerMapper<XhyClassification> {

    /**
     * 同 sh_id + type 下最大 sort_order（一级与二级共用一套排序号）
     */
    Integer getMaxSort(@Param("shId") Integer shId,
                       @Param("type") Integer type);

    /**
     * 统计指定父级集合下的二级分类数量（用于一级列表回显 childNum）
     */
    List<TagNumVo> getChildNum(@Param("shId") Integer shId,
                               @Param("parentIds") List<Integer> parentIds);

    /**
     * 删除某个分类后，将同 sh_id + type 且 sort_order > #{sort} 的记录 sort_order -1
     */
    void updateDeleteSort(@Param("shId") Integer shId,
                          @Param("type") Integer type,
                          @Param("sort") Integer sort);
}
