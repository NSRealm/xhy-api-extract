package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpMaterial;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpMaterialService;
import com.shy.db.service.SignUpRequestService;
import com.shy.db.service.SignUpUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 报名域租户归属校验：查询条件统一带 sh_id，供管理端控制器在进入业务前取到当前租户实体。
 *
 * <p>放在 service 层而不是 controller，避免控制器直接依赖 mapper/拼租户判断；查询本身是
 * {@code id + sh_id}，跨租户 id 查不到即拒绝。
 */
@Service
public class SignUpTenantGuard {

    @Autowired
    private SignUpRequestService signUpRequestService;

    @Autowired
    private SignUpUserService signUpUserService;

    @Autowired
    private SignUpMaterialService signUpMaterialService;

    @Autowired
    private SignUpInfoService signUpInfoService;

    /**
     * 取当前租户的报名请求，不存在直接报业务异常。
     */
    public void requireRequest(Long requestId, Integer shId) {
        XhySignUpRequest request = signUpRequestService.getByIdAndShId(requestId, shId);
        if (request == null) {
            throw new ValidateException("报名请求不存在！");
        }
    }

    /**
     * 取当前租户的报名人员，不存在直接报业务异常。
     */
    public void requireSignUser(Long signUserId, Integer shId) {
        XhySignUpUser signUpUser = signUpUserService.getByIdAndShId(signUserId, shId);
        if (signUpUser == null) {
            throw new ValidateException("报名人员不存在！");
        }
    }

    /**
     * 取当前租户的报名物料，不存在直接报业务异常。
     */
    public void requireMaterial(Long materialId, Integer shId) {
        XhySignUpMaterial material = signUpMaterialService.getByIdAndShId(materialId, shId);
        if (material == null) {
            throw new ValidateException("物料不存在！");
        }
    }

    /**
     * 取当前租户的报名配置（suId），不存在直接报业务异常。
     */
    public void requireSignUpInfo(Long suId, Integer shId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoByIdAndShId(suId, shId);
        if (signUpInfo == null) {
            throw new ValidateException("报名信息不存在！");
        }
    }
}
