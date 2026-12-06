package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyUser;

import java.util.List;
import java.util.Map;

/**
 * 用户写操作（主体域 actor）。
 */
public interface UserWriteService {

    void updateById(XhyUser user);

    void insertUser(XhyUser user);

    void insertUserWithFieldAnswer(Integer shId, XhyUser user);

    void logicDeleteById(Long userId);

    void batchInsert(List<XhyUser> addUsers);

    void batchUpdate(List<XhyUser> updateUsers);

    void updateMobilePrivate(Integer shId, Long userId, Integer mobilePrivate);

    /**
     * 设置协会的个人初始密码，并回填空密码的个人用户（已有密码不覆盖）。
     */
    void updateInitPwd(Integer shId, String pwd);

    /**
     * 重置单个个人用户密码；目标用户必须属于当前登录协会。
     */
    void resetPwd(Long userId, String pwd);

    void checkMobileWithId(Integer shId, String mobile, Long excludeUserId);

    void updateWithFields(Integer shId, XhyUser user);

    void updateAvatar(Integer shId, Long userId, String avatarUrl);

    void updateIdPhoto(Integer shId, Long userId, String idPhoto);

    void authCompanyEmployee(Integer shId, Long userId);

    void batchAuthCompanyEmployee(Integer shId, List<Long> userIds);

    void deleteCompanyEmployee(Integer shId, Long userId);

    void updateDelegateBirthdayLunar(Integer shId, Long userId, Integer isLunarCalendar);

    XhyUser createUserByAuthMobile(Integer shId, String phoneNumber);

    void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus);

    void bindingCompany(XhyUser user, boolean authStatus);

    Map<Long, List<List<FormFieldBo>>> getUserFields(Integer shId, Long userId, boolean onlyShow);

    XhyUser updatePersonInfo(UserFormDto user, String op, boolean checkName, boolean authStatus);

    List<XhyUser> batchUpdatePersonInfo(Integer shId, List<UserFormDto> users, String op, boolean checkName, boolean authStatus);

    UserFormDto getUserDetailWithFormAnswer(Long userId);

    void batchInsert(Integer shId, List<UserFormDto> newUser);

    void batchUpdate(Integer shId, List<UserFormDto> updatedUser);

    Boolean needImprove(Integer shId, Long userId);

    XhyUser insertUser(Integer shId, UserFormDto userInfo);

    /**
     * 用提交上来的个人资料「补空」：只写库里当前为空的字段，已有值一律不覆盖。
     * <p>
     * 用于报名提交这类「顺带采集资料」的场景 —— 顺手把缺的补齐，但不能把长期档案冲掉。
     * 手机号是账号识别键、报名填写的手机号可能与档案不一致，不参与补空。
     *
     * @param shId     协会 id
     * @param userId   目标用户
     * @param userInfo 本次提交的个人资料（与「用户资料编辑」同一套回填口径）
     */
    void fillMissingUserInfo(Integer shId, Long userId, UserFormDto userInfo);

    /**
     * 批量补空：一次查用户、一次批量更新 xhy_user，用于批量报名等场景，避免逐条更新拖长事务。
     *
     * @param shId      协会 id
     * @param userInfos 本次提交的个人资料，userId 必须已设置
     */
    void fillMissingUserInfoBatch(Integer shId, List<UserFormDto> userInfos);

    void markReception(Integer shId, Long userId, Long companyId);

    XhyUser getByUniqueFlag(Integer shId, UserFormDto user, Long id, String op);

    void associateUser(Integer shId, Long userId, String companyName);
}
