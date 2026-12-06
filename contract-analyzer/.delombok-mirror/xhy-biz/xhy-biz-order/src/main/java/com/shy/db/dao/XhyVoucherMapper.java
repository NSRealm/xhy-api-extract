package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyVoucher;
import com.shy.db.vo.VoucherRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 代金券Mapper接口
 * @author: system
 */
@Mapper
public interface XhyVoucherMapper extends CustomerMapper<XhyVoucher> {

    /**
     * 使用代金券
     */
    int useVoucher(@Param("voucherId") Long voucherId, @Param("usedNum") Long usedNum);

    /**
     * 恢复代金券使用次数
     */
    int recoverVoucherQuantity(@Param("voucherId") Long voucherId, @Param("recoverNum") Integer recoverNum);

    /**
     * 分页查询代金券列表
     */
    List<VoucherRespVo> getVoucherList(@Param("shId") Integer shId,
                                       @Param("type") Integer type,
                                       @Param("subjectId") Long subjectId,
                                       @Param("ownerType") Integer ownerType,
                                       @Param("ownerId") Long ownerId,
                                       @Param("keyword") String keyword);

    /**
     * 查询可用的代金券列表
     * @param shId 商会ID
     * @param type 业务类型
     * @param subjectId 关联的业务ID
     * @param ownerType 持有主体类型：0-单位，1-个人
     * @param ownerId 持有主体ID
     * @param companyIds 需要一并返回单位券的单位。单位报名传所选单位，我的代金券传所属单位
     * @return 可用的代金券列表
     */
    List<XhyVoucher> getAvailableVoucherList(@Param("shId") Integer shId,
                                             @Param("type") Integer type,
                                             @Param("subjectId") Long subjectId,
                                             @Param("ownerType") Integer ownerType,
                                             @Param("ownerId") Long ownerId,
                                             @Param("companyIds") List<Long> companyIds);
}
