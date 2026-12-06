package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.MaterialReceiveDto;
import com.shy.db.entity.XhySignUpMaterial;
import com.shy.db.entity.XhySignUpMaterialReceive;
import com.shy.db.vo.ActivityUserVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhySignUpMaterialReceiveMapper extends CustomerMapper<XhySignUpMaterialReceive> {
    List<XhySignUpMaterial> getNumByMaterialIds(@Param("materialIds") List<Long> materialIds, @Param("type") int type);

    List<ActivityUserVo> getMaterialReceives(@Param("materialId") Long materialId, @Param("username") String username, @Param("result") Boolean result);

    List<MaterialReceiveDto> getMaterialReceivesById(@Param("suId") Long suId, @Param("userId") Long userId);
}
