package com.shy.db.service;

import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.entity.XhySignUpUser;

import java.util.List;
import java.util.Map;

/**
 * 非活动类报名列表查询服务（signup 域）——继续教育等非活动主体的报名人员列表/导出。
 * 原装配层 ActivityUserServiceImpl 的 getNonActivitySignUpList / listNonActivitySignUpUsers /
 * nonActivitySignUserListForExport 及私有助手上提至此，供各业务域（training 等）经业务域直连调用。
 *
 * @author lxl
 */
public interface SignUpNonActivityListService {

    /**
     * 非活动报名列表：含费用、表单列答案与掩码回填。
     */
    Map<String, Object> getNonActivitySignUpList(SignUpSearchBo searchBo, boolean isCheckCoverMobile);

    /**
     * 非活动报名用户列表（导出前拉取，含费用与职务名回填）。
     */
    List<XhySignUpUser> listNonActivitySignUpUsers(SignUpSearchBo searchBo);

    /**
     * 非活动报名列表按列导出。
     */
    String nonActivitySignUserListForExport(SignUpSearchBo searchBo, List<XhySignUpUser> userList, Long taskId,
                                            int subType, Long subjectId, Integer signUpType, List<Long> columnIds,
                                            String exportTitle, boolean needAttachments);
}
