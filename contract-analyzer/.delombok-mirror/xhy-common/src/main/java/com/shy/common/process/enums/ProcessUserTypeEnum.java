package com.shy.common.process.enums;

import com.shy.common.process.ProcessUserBo;

public enum ProcessUserTypeEnum {

    APPLY_USER("applyUser", "申请人"),

    USER_ID("user", "用户ID"),

    GROUP_ID("group", "流程用户组ID"),

    /**
     * 秘书处部门（禅道 #4063）：部门是独立业务实体，不是用户组；
     * 成员由 SecretariatDeptReadSpi 解析，operateUser 存部门id（与用户组id同源雪花，不会碰撞）。
     */
    DEPT("dept", "部门"),

    COMPANY("company", "单位管理员"),

    COMMITTEE_ADMIN("committeeAdmin", "专委会管理员"),

    /**
     * 分会管理员：operate_user 存分支机构 id。
     * 两个出处：①「分支机构审核」节点进入时由 Handler 写入流程实例；②「审批节点」配置时选「分支机构-管理员」。
     */
    BRANCH_ADMIN("branchAdmin", "分会管理员"),

    /**
     * 分支机构任职：operate_user 存<b>职务 id</b>（zp_job.id）。
     * 运行期取「发起分会 + 该职务」的在任任职人，任一人审批即流转。
     */
    BRANCH_OFFER("branchOffer", "分支机构任职"),

    /**
     * 理事会任职：operate_user 固定存 0（总会），operate_user_id 存<b>职务 id</b>（zp_job.id，branch_type=1 那档）。
     * 理事会不与具体分会绑定，运行期取「总会 + 该职务」的在任任职人，任一人审批即流转。
     */
    COUNCIL_OFFER("councilOffer", "理事会任职");

    private final String type;

    private final String desc;

    ProcessUserTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static ProcessUserTypeEnum getByType(String type) {
        for (ProcessUserTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }

    public ProcessUserBo getProcessUserBo() {
        ProcessUserBo processUserBo = new ProcessUserBo();
        processUserBo.setName(this.getDesc());
        processUserBo.setType(this.getType());
        processUserBo.setId(0L);
        return processUserBo;
    }

}
