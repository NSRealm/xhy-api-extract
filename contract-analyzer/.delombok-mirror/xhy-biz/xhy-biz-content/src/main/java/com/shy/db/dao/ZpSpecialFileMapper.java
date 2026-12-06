package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpSpecialFile;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpSpecialFileMapper extends CustomerMapper<ZpSpecialFile> {

    List<ZpSpecialFile> getListWithPermission(@Param("shId") Integer shId,
                                            @Param("roleCode") Integer roleCode,
                                            @Param("memberTagIds") List<Integer> memberTagIds,
                                            @Param("showAll") boolean showAll,
                                            @Param("tagId") Integer tagId,
                                            @Param("keyword") String keyword);

    void updateQuestionSortByIds(@Param("id") Integer id, @Param("theId") Integer theId);

    void updateSortOrder(@Param("shId") Integer shId, @Param("sort") Integer sortOrder);

    /**
     * 在指定位置前插入时，将 sort_order >= 1 的记录整体后移
     *
     * @param shId  商会ID
     * @param count 后移数量
     */
    void increaseSortOrder(@Param("shId") Integer shId, @Param("count") Integer count);

}