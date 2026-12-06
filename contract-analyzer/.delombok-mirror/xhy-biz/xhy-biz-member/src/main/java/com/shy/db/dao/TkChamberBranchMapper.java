package com.shy.db.dao;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.ChamberInfoCountDto;
import com.shy.db.entity.TkChamberBranch;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TkChamberBranchMapper extends CustomerMapper<TkChamberBranch> {

    void updateSortByAdd(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    Integer getMaxSort(@Param("shId") Integer shId, @Param("branchType") Integer branchType);

    //获取会长主要信息
    List<Map<String, Object>> getPresidentInfoByShId(Integer shId, List<Integer> branchIds);

    //获取分会信息
    List<TkChamberBranch> getBranchInfoList(@Param("parentId") Integer parentId, @Param("sonId") Integer sonId, @Param("shId") Integer shId);

    @Select("select id , branch_name as title, 4 as resultType, branch_logo as thumbImg from zp_chamber_branch where sh_id = #{shId} and branch_name like CONCAT('%',#{keyword},'%') and deleted = 0 and (upline is null or upline = 1)")
    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    @Update("update zp_chamber_branch set tag_id = null where id = #{id} and deleted = 0")
    void removeTagId(Integer id);

    List<ChamberInfoCountDto> batchSelectCount(@Param("shIds") List<Integer> shIds);
}
