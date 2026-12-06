package com.shy.db.service;

import com.shy.db.dto.MaterialReceiveDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpMaterial;
import com.shy.db.spi.activity.ActivityAgendaBo;
import com.shy.db.vo.PageRespVo;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 报名物料领取api
 * @createTime 2024年10月23日 11:00:00
 */
public interface SignUpMaterialService {

    List<XhySignUpMaterial> getMaterials(Integer shId, Long suId);

    void addMaterials(XhySignUpMaterial material);

    void updateMaterials(XhySignUpMaterial material);

    void deleteMaterials(Long materialId, Integer shId);

    XhySignUpMaterial getByIdAndShId(Long materialId, Integer shId);

    void receiveMaterial(Long signUserId, Long materialId, Integer type);

    Map<String,Object> materialReceives(Long materialId, String username, Boolean result, Integer page, Integer size);

    /**
     * 根据报名id和用户id获取物料领取列表
     * @param suId 报名id
     * @param userId 用户id
     * @param page 分页参数
     * @param size 分页参数
     * @return
     */
    PageRespVo<MaterialReceiveDto> materialReceivesById(Long suId, Long userId, Integer page, Integer size);

    XhySignUpMaterial getMaterialById(Long materialId, Long userId);

    /**
     * 根据suId获取物料数量
     * @param suId
     * @return
     */
    int countMaterials(Integer shId, Long suId);

    SignUserFeeDto checkFee(Long materialId, Long userId);

    List<XhySignUpFee> getCheckFees(Integer shId, Long suId);

    /**
     * 获取环节码可选环节列表（报名时需选择的环节）
     */
    List<ActivityAgendaBo> getCheckAgendas(Integer shId, Long suId);
}
