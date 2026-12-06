package com.shy.db.service;

import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.dto.ActivityPrintDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhySignUpInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 报名表单子服务：报名表单/打印/单字段修改。
 * 从 SignUpUserService 拆出。
 */
public interface SignUpFormService {

    ActivityPrintDto getActivityPrintInfo(List<Long> sIds, Boolean needMobile, List<Long> fieldIds);

    void fillPersonalInfoFromSignForm(Integer shId, Long formId, List<XhySignUpUser> users);

    /**
     * 列表展示：从报名表单回填姓名/手机/单位等，并清空 fieldAnswers 避免包体膨胀。
     */
    void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users);

    List<XhyFormField> getPrintFields(Long suId);

    void importAdminRemark(Integer shId, Long suId, MultipartFile file) throws IOException;

    void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean userEdit);

    /** 报名答案保存后，同步报名快照及发生变更的本场单位，不改用户档案。 */
    void refreshRegistrationProfiles(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers);
}
