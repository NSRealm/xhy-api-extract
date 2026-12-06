package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.UserFullDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.vo.FieldStatVo;
import com.shy.db.entity.XhyUser;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 用户主体池服务（actor 语义）：池 CRUD、用户表单、单位绑定、导入导出等。
 * 会籍侧用户组合能力见 xhy-biz-member 模块的 MemberUserService。
 */
public interface UserService {

    void updateById(XhyUser user);

    XhyUser getExistMobile(Integer shId, String mobile, Long id);

    void insertUser(XhyUser user);

    void insertUserWithFieldAnswer(Integer shId, XhyUser user);

    void logicDeleteById(Long id);

    void batchInsert(List<XhyUser> addUsers);

    void batchUpdate(List<XhyUser> updateMus);

    XhyUser getById(Long userId);

    /**
     * 按主键 + 租户查询用户，避免管理端按 userId 越权读取其它协会用户。
     */
    XhyUser getByIdAndShId(Long userId, Integer shId);

    Map<Long, XhyUser> getByIds(List<Long> userIds);

    List<XhyUser> getListByIds(List<Long> userIds);

    Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles);

    /**
     * 根据手机号获取用户，不存在则创建后返回（主体池语义，不加载会籍）。
     */
    Map<String, UserBo> getOrCreateByMobiles(Integer shId, List<String> mobiles);

    List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles);

    List<Long> getIdsByUsernameOrCompanyName(Integer shId, String username);

    List<XhyUser> findByEmail(Integer shId, String email);

    List<XhyUser> getByCompanyNameAndPoliticGroup(Integer shId, String companyName, String politicGroup);

    XhyUser createUserByAuthMobile(Integer shId, String phoneNumber);

    List<Long> getIdsByUsername(Integer shId, String keyword);

    String getPoliticalLandscape(Integer shId);

    List<RegionInfo> getNativeCode(Integer shId);

    List<XhyUser> searchUser(Integer shId, Integer type, String searchText, Integer limit);

    void updateMobilePrivate(Integer shId, Long userId, Integer mobilePrivate);

    List<XhyUser> getCompanyUser(Integer shId, Long companyId, String keyword);

    void bindingCompany(Integer shId, Long userId, String companyName, boolean authStatus);

    String getAssociatedCompanyName(Integer shId, Long userId);

    Long getAssociatedCompanyId(Integer shId, Long userId);

    void associateUser(Integer shId, Long userId, String companyName);

    List<XhyUser> getCompanyEmployeeList(Integer shId, Long companyId, Boolean authStatus);

    void checkMobileWithId(Integer shId, String mobile, Long id);

    XhyUser getOneByIdCard(Integer shId, String theIdCardValue);

    String encrypt(String password);

    void updatePassword(XhyPrincipal principal, String password);

    /**
     * 设置协会的个人初始密码，并回填本协会空密码的个人用户（已有密码不覆盖）。
     */
    void updateInitPwd(Integer shId, String pwd);

    /**
     * 重置单个个人用户密码；目标用户必须属于当前登录协会。
     */
    void resetPwd(Long userId, String pwd);

    String getUserExcelTemplate(Integer shId, SubjectEnum subjectType);

    Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException;

    Map<String, Object> importUser(String impKey, Integer shId);

    void updateAvatar(Integer shId, Long userId, String avatarUrl);

    void updateIdPhoto(Integer shId, Long userId, String idPhoto);

    void authCompanyEmployee(Integer shId, Long userId);

    void batchAuthCompanyEmployee(Integer shId, List<Long> userIds);

    void deleteCompanyEmployee(Integer shId, Long userId);

    void updateDelegateBirthdayLunar(Integer shId, Long userId, Integer isLunarCalendar);

    XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile);

    Integer statUserData(Integer shId, String startDate, String endDate);

    Map<Long, List<List<FormFieldBo>>> getUserFields(Integer shId, Long userId, boolean onlyShow);

    void updatePersonInfoWithExpert(UserFullDto user, String op, boolean checkName);

    XhyUser updatePersonInfo(UserFormDto user, String op, boolean checkName, boolean authStatus);

    List<XhyUser> batchUpdatePersonInfo(Integer shId, List<UserFormDto> users, String op, boolean checkName, boolean authStatus);

    void updateWithFields(Integer shId, XhyUser user);

    UserFormDto getUserDetailWithFormAnswer(Long userId);

    void batchInsert(Integer shId, List<UserFormDto> newUser);

    void batchUpdate(Integer shId, List<UserFormDto> updatedUser);

    Boolean needImprove(Integer shId, Long userId);

    XhyUser insertUser(Integer shId, UserFormDto userInfo);

    Map<String, XhyUser> getByIdCards(Integer shId, List<String> idCardList);

    void markReception(Integer shId, Long userId, Long companyId);

    List<FieldStatVo> ageStat(Integer shId, List<Long> userIds);

    /**
     * 校验用户填写的身份证、手机号是否和已存在信息冲突
     */
    void checkByUniqueFlag(Integer shId, UserFormDto user, Long id);
}
