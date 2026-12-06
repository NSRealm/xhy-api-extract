package com.shy.db.service;

import com.shy.db.bo.UserSignStateBo;
import com.shy.db.dto.CompanyPreUpdateDto;
import com.shy.db.dto.CompanyPreBatchSubmitDto;
import com.shy.db.dto.CompanyPreRejectDto;
import com.shy.db.dto.CompanyPreSubmitDto;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpRequestPre;
import com.shy.db.vo.CompanyPrePendingPoolVo;
import com.shy.db.vo.RegistrationItem;
import com.shy.db.vo.SignUpRequestInfoVo;

import java.util.List;

public interface SignUpRequestPreService {

    UserSignStateBo resolveUserSignState(Integer shId, Long suId, Long userId, Boolean canCompanyRegister);

    UserSignStateBo resolveUserSignState(XhySignUpInfo signUpInfo, Long userId, String minaVersion);

    List<XhySignUpRequestPre> listActivePreByUser(Integer shId, Long suId, Long userId);

    List<XhySignUpRequestPre> listPreForMyRegistration(Integer shId, Long suId, Long userId);

    /**
     * 用户在该事项下可见的单位预报名条数（待审、已拒绝）。
     */
    int countVisibleCompanyPreByUser(XhySignUpInfo signUpInfo, Long userId, String minaVersion);

    List<RegistrationItem> buildCompanyPreRegistrationItems(XhySignUpInfo signUpInfo, Long userId, boolean signWithCode);

    void cancelCompanyPre(Long preId, Long userId);

    Long submitCompanyPre(CompanyPreSubmitDto dto, Long userId, Long memberId, String minaVersion,
                          boolean mmsSelfService);

    void updateCompanyPre(CompanyPreUpdateDto dto, Long adminUserId, Long adminMemberId, String minaVersion,
                          boolean mmsSelfService);

    CompanyPrePendingPoolVo listPendingPool(Integer shId, Long suId, Long companyId, Long adminUserId);

    /**
     * 查询员工本人的单位预报名详情（支持尚未转正式报名单的待审核/已拒绝预报名）。
     */
    SignUpRequestInfoVo getCompanyPreDetail(Integer shId, Long preId, Long userId);

    void rejectCompanyPre(CompanyPreRejectDto dto, Long adminUserId);

    XhySignUpRequest batchSubmitCompanyPre(CompanyPreBatchSubmitDto dto, Long adminUserId, Long adminMemberId,
                                           String minaVersion, boolean mmsSelfService);
}
