package com.shy.common.event;

import com.shy.common.dto.bizForm.UserFormDto;

/**
 * 表单答案保存后同步用户主体信息事件（表单模块发布，用户侧监听落库）。
 * <p>
 * FormServiceImpl 原先直接调用用户池 SPI 的 updatePersonInfo，而该写入路径会回调表单答案保存，
 * 形成 Bean 循环依赖；改为「表单侧发事件 → 用户侧监听落库」后依赖方向单向
 * （xhy Bean 循环依赖治理 #4049 环1）。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：{@code EventConfig} 会把实现该接口的事件在发布时就丢线程池执行（事务提交前），
 * 而用户信息同步必须等表单答案提交之后再做。
 */
public class UserPersonInfoSyncEvent {
    /**
     * 待同步的用户表单信息（含 shId、userId 与表单答案属性值）
     */
    private final UserFormDto userFormDto;
    /**
     * 操作来源（OpEnum.getCode()）
     */
    private final String op;
    /**
     * 是否校验姓名与系统已有用户一致
     */
    private final boolean checkName;
    /**
     * 是否走已认证状态
     */
    private final boolean authStatus;

    public UserPersonInfoSyncEvent(UserFormDto userFormDto, String op, boolean checkName, boolean authStatus) {
        this.userFormDto = userFormDto;
        this.op = op;
        this.checkName = checkName;
        this.authStatus = authStatus;
    }

    /**
     * 待同步的用户表单信息（含 shId、userId 与表单答案属性值）
     */
    public UserFormDto getUserFormDto() {
        return this.userFormDto;
    }

    /**
     * 操作来源（OpEnum.getCode()）
     */
    public String getOp() {
        return this.op;
    }

    /**
     * 是否校验姓名与系统已有用户一致
     */
    public boolean isCheckName() {
        return this.checkName;
    }

    /**
     * 是否走已认证状态
     */
    public boolean isAuthStatus() {
        return this.authStatus;
    }
}
