package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpActivityResourceUser;
import com.shy.db.vo.ActivityResourceMsgVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpActivityResourceUserMapper extends CustomerMapper<ZpActivityResourceUser> {

    Integer selectMaxSort(@Param("groupId") Integer groupId);

    Integer getActNumByActivityId(@Param("activityId") Integer activityId, @Param("resourceId") Integer resourceId);

    void updateSortByGroup(@Param("groupId") Integer groupId, @Param("sortOrder") Integer sortOrder);

    List<ZpActivityResourceUser> getBanquetUsersByGroupIds(@Param("groupIds") List<Integer> groupIds);

    List<ZpActivityResourceUser> getBanquetUsersByGroupId(@Param("groupId") Integer groupId);

    List<ZpActivityResourceUser> getUsersByResourceId(@Param("shId") Integer shId, @Param("resourceId") Integer resourceId);

    /**
     * 根据 资源id 或 分组 id 和关键字查询 用户分组
     *
     * @param shId       商会id
     * @param resourceId 资源id
     * @param tableId    分组id
     * @param keyword    关键字
     */
    List<ZpActivityResourceUser> getResourceGroupUsers(@Param("shId") Integer shId, @Param("resourceId") Integer resourceId,
                                                       @Param("tableId") Integer tableId, @Param("keyword") String keyword);

    List<ActivityResourceMsgVo> getMsgVarInfo(@Param("shId")Integer shId, @Param("resourceId")Integer resourceId);
}