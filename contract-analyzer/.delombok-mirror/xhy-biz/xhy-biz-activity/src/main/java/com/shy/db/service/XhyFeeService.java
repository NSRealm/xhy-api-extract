package com.shy.db.service;

import com.shy.db.entity.XhyFee;
import com.shy.db.entity.XhyFeeType;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 服务费用api
 * @createTime 2023年08月29日 14:12:00
 */
public interface XhyFeeService {


    Map<String,Object> getFeeList(Integer shId, Integer feeType, Integer page, Integer size);

    List<XhyFeeType> getFeeTypes(Integer shId);

    void deleteFee(Integer feeId);

    /**
     * 管理端删除费用：先按 id + sh_id 校验归属。
     */
    void deleteFee(Integer feeId, Integer shId);

    void createFee(XhyFee fee);

    void updateFee(XhyFee fee);

    /**
     * 管理端更新费用：先按 id + sh_id 校验归属，再覆盖租户。
     */
    void updateFee(XhyFee fee, Integer shId);

    void deleteFeeType(Integer feeTypeId);

    /**
     * 管理端删除费用类型：先按 id + sh_id 校验归属。
     */
    void deleteFeeType(Integer feeTypeId, Integer shId);

    void createFeeType(XhyFeeType feeType);

    void updateFeeType(XhyFeeType feeType);

    /**
     * 管理端更新费用类型：先按 id + sh_id 校验归属，再覆盖租户。
     */
    void updateFeeType(XhyFeeType feeType, Integer shId);
}
