package com.shy.common.process.enums;

/**
 * 流程节点类型枚举。
 *
 * <p>关键属性:
 * <ul>
 *   <li><b>isShow</b> — 页面是否可见（false: START/END 内部节点）</li>
 *   <li><b>needCheckUser</b> — 审批时是否校验操作人（当前全 true）</li>
 *   <li><b>autoTrans</b> — 审批后是否自动流转。false: EXPERT_COMMENT/EXPERT_SIGN/FINAL_COMMENT，
 *       需管理员手动 finishExpertComment/finishExpertSign 触发流转</li>
 * </ul>
 *
 * <p>批量审批: 仅 OPERATION 和 COMPANY_AUDIT 支持 ({@link #supportsBatchAudit(String)})。
 * <p>可跳过节点: MEMBER_PAY(无需缴费)/OFFER_AUDIT/BRANCH_AUDIT(无管理员)/COMPANY_AUDIT(未选单位)。
 *
 * @author zhaoli
 * @since 2020/8/18
 */
public enum ProcessNodeTypeEnum {
    /**
     * 流程起点: 引擎内部节点。启动时自动跳转到 passId，驳回至此触发 rejectToApply()。
     */
    START("start", "开始", false, true, true), /**
     * 通用审批节点。支持 and/or 会签，and 模式须全组审批完毕方自动流转。
     */
    OPERATION("operation", "审批节点", true, true, true), /**
     * 流程终点: 引擎内部节点。触发 approveEnd/rejectEnd，设最终状态，推送通知，抄送。
     */
    END("end", "结束", false, true, true), /**
     * 条件分支节点。forkType 决定分支，模板配置时确定跳转路径，运行时仅按 passId/rejectId 走。
     */
    FORK("fork", "判断节点", true, true, true), CHECK_MATERIAL("checkMaterial", "材料审核", true, true, true), /**
     * 专家评审: autoTrans=false。多专家独立打分，进入时分配专家组，离开时保存结果。
     */
    EXPERT_COMMENT("expertComment", "专家评审", true, true, false), /**
     * 专家会签: autoTrans=false。含签名，支持去最低分取平均。需管理员 finishExpertSign 手动流转。
     */
    EXPERT_SIGN("expertSign", "专家会签", true, true, false), /**
     * 专家审核: autoTrans=true。进入时分配专家组。
     */
    EXPERT_AUDIT("expertAudit", "专家审核", true, true, true), /**
     * 单位审核。未选审核单位(auditCompany==null)时自动跳过。
     */
    COMPANY_AUDIT("companyAudit", "单位审核", true, true, true), UPLOAD_DECLARE_APPLY_DOC("uploadDeclareApplyDoc", "上传申报表", true, true, true), /**
     * 终评: autoTrans=false。申报模块最终评审。
     */
    FINAL_COMMENT("finalComment", "终评", true, true, false), /**
     * 问询-询问: 管理员发起，进入时推送问询通知。
     */
    INQUIRY_ASK("inquiryAsk", "问询节点-询问", true, true, true), INQUIRY_ANSWER("inquiryAnswer", "问询节点-回答", true, true, true), PROJECT_MANAGE("projectManage", "项目管理", true, true, true), MATERIAL_ADD("materialAdd", "材料补充", true, true, true), /**
     * 缴费节点。在 nodeTrans 中调用 checkNeedPay() 判断需否缴费:
     * 无需缴费 → audit("系统自动通过") 跳过;
     * 需缴费 → 停留等待用户缴费。
     * MEMBER_APPLY: 会费金额 > 0; PROJECT_APPLY: feeAmount > 0;
     * MEMBER_CHANGE: 仅 JOB 类型补差价 > 0。
     */
    MEMBER_PAY("memberPay", "缴费", true, true, true), UPLOAD_APPLY_SCAN_RESOURCE("uploadApplyScanResource", "上传登记表", true, true, true), /**
     * 任职审核。UserApplyProcess.dealSpecialNode() 中处理:
     * 有管理员 → 设 operateUser=COMMITTEE_ADMIN 等待审批;
     * 无管理员或分支已审 → audit("系统自动通过") 跳过。
     */
    OFFER_AUDIT("offerAudit", "任职审核", true, true, true), /**
     * 分支机构审核。UserApplyProcess.dealSpecialNode() 中处理:
     * 有管理员 → 设 operateUser=BRANCH_ADMIN 等待审批;
     * 无管理员或任职已审且同分支 → audit("系统自动通过") 跳过。
     */
    BRANCH_AUDIT("branchAudit", "分支机构审核", true, true, true), /**
     * 旧(原属)从业机构审核。审核单位固定取申请发起时的当前有效执业机构。
     */
    PRACTITIONER_CURRENT_COMPANY_AUDIT("practitionerCurrentCompanyAudit", "旧(原属)从业机构审核", true, true, true), /**
     * 新(目标)从业机构审核。审核单位固定取登记表中选择的目标执业机构。
     */
    PRACTITIONER_TARGET_COMPANY_AUDIT("practitionerTargetCompanyAudit", "新(目标)从业机构审核", true, true, true), /**
     * 从业管理机构审核。审核分支固定为从业类型绑定的管理机构。
     */
    PRACTITIONER_BRANCH_AUDIT("practitionerBranchAudit", "从业管理机构审核", true, true, true);
    private final String code;
    private final String desc;
    //是否可在页面上供选择
    private final boolean isShow;
    //审批时是否需要校验操作人
    private final boolean needCheckUser;
    //节点审批后是否可以自动流转到下一个节点
    private final boolean autoTrans;

    ProcessNodeTypeEnum(String code, String desc, boolean isShow, boolean needCheckUser, boolean autoTrans) {
        this.code = code;
        this.desc = desc;
        this.isShow = isShow;
        this.needCheckUser = needCheckUser;
        this.autoTrans = autoTrans;
    }

    /**
     * 支持普通审核表单的节点类型；调用方仍须限定项目申报场景。
     */
    public static boolean supportsNodeForm(String code) {
        return OPERATION.code.equals(code) || CHECK_MATERIAL.code.equals(code) || COMPANY_AUDIT.code.equals(code) || INQUIRY_ASK.code.equals(code) || INQUIRY_ANSWER.code.equals(code) || "eachComment".equals(code);
    }

    public static ProcessNodeTypeEnum getByCode(String code) {
        for (ProcessNodeTypeEnum item : ProcessNodeTypeEnum.values()) {
            if (code.equals(item.getCode())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 判断是否为专家节点（EXPERT_COMMENT / EXPERT_SIGN / EXPERT_AUDIT）。
     */
    public static boolean isExpertNode(String code) {
        return EXPERT_COMMENT.code.equals(code) || EXPERT_SIGN.code.equals(code) || EXPERT_AUDIT.code.equals(code);
    }

    /**
     * 判断是否为特殊操作节点（START / MATERIAL_ADD / MEMBER_PAY / UPLOAD_DECLARE_APPLY_DOC / UPLOAD_APPLY_SCAN_RESOURCE）。
     * 这些节点有额外操作特征（需上传/缴费等）。
     */
    public static boolean operateNodeTypes(String code) {
        return START.code.equals(code) || MATERIAL_ADD.code.equals(code) || MEMBER_PAY.code.equals(code) || UPLOAD_DECLARE_APPLY_DOC.code.equals(code) || UPLOAD_APPLY_SCAN_RESOURCE.code.equals(code);
    }

    /**
     * 判断节点类型是否支持批量审批。当前仅 OPERATION 和 COMPANY_AUDIT 支持。
     */
    public static boolean supportsBatchAudit(String nodeTypeCode) {
        if (nodeTypeCode == null) {
            return false;
        }
        return OPERATION.code.equals(nodeTypeCode) || FINAL_COMMENT.code.equals(nodeTypeCode) || EXPERT_COMMENT.code.equals(nodeTypeCode) || EXPERT_SIGN.code.equals(nodeTypeCode) || COMPANY_AUDIT.code.equals(nodeTypeCode);
    }

    public static boolean isCompanyAudit(String type) {
        return PRACTITIONER_CURRENT_COMPANY_AUDIT.code.equals(type) || PRACTITIONER_TARGET_COMPANY_AUDIT.code.equals(type) || COMPANY_AUDIT.code.equals(type);
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    public boolean isShow() {
        return this.isShow;
    }

    public boolean isNeedCheckUser() {
        return this.needCheckUser;
    }

    public boolean isAutoTrans() {
        return this.autoTrans;
    }
}
