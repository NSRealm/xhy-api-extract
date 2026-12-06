package com.shy.db.service;

import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.dto.BatchUserSignFeeDto;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.dto.SignUserFeeNameDto;
import com.shy.db.dto.SingleUserSignFeeDto;
import com.shy.db.entity.XhySignRequestFee;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhySignUserFee;
import com.shy.db.entity.ZpLogin;
import com.shy.db.vo.SignUpByAdminVo;
import com.shy.db.vo.SingleUserSignFeeVo;
import com.shy.db.vo.StatUserFeeVo;
import org.springframework.beans.PropertyValues;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SignUpFeeService {
    Map<Long, XhySignUpFee> getFeeByIds(List<Long> feeIds);

    @DataSource(DataSourceType.WRITE)
    SingleUserSignFeeVo getSingleUserFee(SingleUserSignFeeDto singleUserSignFeeDto);

    @DataSource(DataSourceType.WRITE)
    List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId);

    /**
     * @param multiRegister true 时即使仅一人也按多人流程计价；false 保留按实际人数判断的兼容规则。
     */
    @DataSource(DataSourceType.WRITE)
    List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId,
                                       Long memberId, boolean multiRegister);

    /**
     * 报名自动建档的用户不能用本次新绑定的单位领取单位员工优惠。
     */
    @DataSource(DataSourceType.WRITE)
    List<SingleUserSignFeeVo> getUserFee(Integer shId, Long suId, List<XhySignUpUser> signUpUsers, Long userId,
                                       Long memberId, boolean multiRegister, Set<Long> newlyCreatedUserIds);

    /**
     * 按报名人已选代金券，把各费用行 totalFee 写成抵扣后的应付金额。
     * 票种行只存了折后单价，汇总订单前要再减一次券。
     */
    void applyVoucherDiscount(List<XhySignUpUser> signUpUsers);

    /**
     * 会员端多人报名批量费用预览，服务端补入当前登录人的身份并按请求顺序返回结果。
     *
     * @param batchUserSignFeeDto 批量费用预览参数
     * @param userId              当前登录用户 id
     * @param memberId            当前协会登录会员 id
     * @return 与请求人员顺序一致的费用结果
     */
    @DataSource(DataSourceType.WRITE)
    List<SingleUserSignFeeVo> getBatchUserFee(BatchUserSignFeeDto batchUserSignFeeDto, Long userId, Long memberId);

    SingleUserSignFeeVo calMultiSignUpUserFee(SingleUserSignFeeDto singleUserSignFeeDto, Map<Long, XhySignUpFee> feeMap);

    /**
     * 企业码购买费用计算（与预览 getSingleUserFee 一致，走 calActFee 完整折扣竞争）
     *
     * @param memberId 仅用于定位单位名称，已不作为折扣依据；折扣统一按 userId 全部有效会籍择优
     */
    @DataSource(DataSourceType.WRITE)
    SingleUserSignFeeVo calCompanyCodeFee(Integer shId, Long suId, Long memberId, Long userId, String companyName,
                                          List<MultiFeeDto> multiFees);

    /**
     * @deprecated 展示用折扣口径已废弃：页面折扣以算价接口返回的 discount/discountSource 为准（接口保留兼容），
     *             memberId 不再参与折扣计算。
     */
    @Deprecated
    BigDecimal getDisCount(Integer shId, Long memberId, Long userId, Long suId, String companyName);

    /**
     * @deprecated 展示用折扣口径已废弃：页面折扣以算价接口返回的 discount/discountSource 为准（接口保留兼容），
     *             memberId 不再参与折扣计算。
     * @param openDiscount      报名事项「会员折扣」开关（管会员等级折/单位员工折）
     * @param openOfferDiscount 报名事项「任职折扣」开关（管在任任职折，与会员折不叠加取更优）
     */
    @Deprecated
    BigDecimal getDisCount(Integer shId, Long memberId, Long userId, Boolean openDiscount,
                           Boolean openOfferDiscount, Map<String, Boolean> authMap, String companyName);

    /**
     * @deprecated 展示用折扣口径已废弃：页面折扣以算价接口返回的 discount/discountSource 为准（接口保留兼容），
     *             memberId 不再参与折扣计算。
     */
    @Deprecated
    BigDecimal getDiscountByMemberIdOrUserId(Integer shId, Long memberId, Long userId);

    /**
     * @deprecated 展示用折扣口径已废弃：页面折扣以算价接口返回的 discount/discountSource 为准（接口保留兼容），
     *             memberId 不再参与折扣计算。
     */
    @Deprecated
    BigDecimal getDiscountByMemberIdOrUserId(Integer shId, Long memberId, Long userId, Map<String, Boolean> authMap, String companyName);

    BigDecimal getDiscountByMemberId(Long memberId, Integer shId);

    List<SingleUserSignFeeVo> getUserFee(SignUpByAdminVo signUpByAdminVo);

    void genFeeCode(Long feeId);

    void createFee(XhySignUpFee fee);

    List<XhySignUpFee> getFeeList(Long suId, Integer shId);

    /**
     * 查询已上线的报名费用（含历史 online 为空的数据，按上线处理）
     */
    List<XhySignUpFee> getOnlineFeeList(Long suId, Integer shId);

    /**
     * 支付校验时从写库查询已上线的报名费用，避免主从延迟放行已下线票种
     */
    List<XhySignUpFee> getOnlineFeeListForPay(Long suId, Integer shId);

    XhySignUpFee getExistBySuId(Long suId);

    void addFeeList(List<XhySignUpFee> feeList, XhySignUpInfo signUpInfo);

    void updateFee(XhySignUpFee fee);

    XhySignUpFee getFeeById(Long feeId);

    XhySignUpFee getResitFee(Long suId);

    void updateFeeSort(Integer shId, Long feeId, Integer sortOrder);

    /**
     * 修改报名票种上下线状态
     *
     * @param shId   商会ID
     * @param feeId  费用ID
     * @param online 是否上线
     */
    void updateFeeOnline(Integer shId, Long feeId, Boolean online);

    /**
     * 以下为用户实际报名产生的费用明细职责，原散落在 SignUpUserServiceImpl，现并入费用服务。
     */
    List<SignUserFeeDto> getFeeListBySignUserIds(Integer shId, List<Long> suIds);

    List<XhySignUserFee> getUserFeesBySuIds(Integer shId, List<Long> suIds);

    int deleteSignUserFeeBySuIds(Integer shId, List<Long> suIds);

    /**
     * 设置报名用户的票种信息
     *
     * @param list 活动报名用户
     */
    void setFeeInfo(List<XhySignUpUser> list);

    List<StatUserFeeVo> statUserFee(Integer shId, List<Long> signUserIds);

    Map<Long, String> getSignUserFeeNameBySignUserIds(List<Long> signUserIds);

    Map<Long, SignUserFeeNameDto> getSignUserFeeDtoBySignUserIds(List<Long> signUserIds);

    List<SignUserFeeDto> getFeeListBySignUserId(Integer shId, Long signUserId);

    /**
     * 按支付单查报名费用明细（changeFee/feeName/buyNum），用于电子发票货物行。
     * 自 PayNotifyService 上提。
     */
    List<XhySignUserFee> getSignUserFees(Integer shId, Integer notifyId, String goodsName);

    /**
     * 获取报名请求的应付费用（优先支付单金额，否则子订单合计）。
     */
    BigDecimal getSignUpFee(Long requestId);

    /**
     * 根据改价金额重新计算报名人员的费用（按人数均摊）。
     */
    void changeSignUpUserFee(Long requestId, BigDecimal changeFee);

    /**
     * 报名费用明细（子订单 + 票种名称）。
     */
    List<XhySignRequestFee> signUpFeeDetail(Long requestId);
}
