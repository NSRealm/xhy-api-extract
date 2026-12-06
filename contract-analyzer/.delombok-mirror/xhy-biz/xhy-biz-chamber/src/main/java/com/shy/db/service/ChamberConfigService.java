package com.shy.db.service;

import com.shy.db.dto.ChamberSetting;
import com.shy.db.entity.*;

import java.util.Map;

/**
 * @author lxl
 * @Description 各类配置服务类
 * @createTime 2024年03月21日 17:28:00
 */
public interface ChamberConfigService {

    XhyGlobalConfig getGlobalConfig(Integer shId);

    XhyPhoneListConfig getPhotoListConfig(Integer shId);

    Map<String, Object> getMmsLoginConfig(Integer shId);

    void updateGlobalConfig(XhyGlobalConfig globalConfig);

    /**
     * 更新全局配置 null 也更新
     */
    void updateGlobalConfigWithNull(XhyGlobalConfig globalConfig);

    void updateGlobalConfigSelective(XhyGlobalConfig globalConfig);

    /**
     * 更新「任职申请的会籍缴费限制」。
     * @param shId    协会id
     * @param payedTo 会籍须已缴费至的日期（yyyy-MM-dd）；空表示清除限制
     */
    void updateOfferApplyPayedTo(Integer shId, String payedTo);

    ChamberSetting getChamberSettingAssemble(Integer shId);

    XhyMinaStyleConfig getMinaStyleConfig(Integer shId);

    void updateMinaStyleConfig(XhyMinaStyleConfig minaStyleConfig);

    void updatePhoneListConfig(XhyPhoneListConfig phoneListConfig);

    /**
     * 是否显示过期会员证
     *
     * @param shId
     * @return true 显示 false 不显示
     */
    boolean oweFeeDisplay(Integer shId);

    /**
     * 会员名录是否不显示欠费会员（仅对单位会员、个人会员有效）
     *
     * @param shId
     * @return true 不显示欠费会员 false 显示
     */
    boolean isHideOweFee(Integer shId);
    /**
     * 获取会员编号规则类型
     *
     * @param shId       商会id
     * @param memberType 会员类型
     * @return 编号规则类型
     */
    int getMemberNoGenType(Integer shId, Integer memberType);

    /**
     * 处理分支机构栏目 存在动态则添加分支机构所有栏目
     */
    void dealBranchColumnsConfig(XhyGlobalConfig globalConfig, Integer shId, Integer branchId);

    Integer getBranchIdNeed2Null(Integer shId, Integer branchId);

    boolean checkListCoverMobile(Integer shId, Boolean needCoverMobile);
}
