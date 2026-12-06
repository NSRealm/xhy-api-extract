package com.shy.common.enums;

/**
 * 项目申报记录状态枚举。
 *
 * <h3>终态（不再流转，直接存 DB）</h3>
 * <table>
 *   <tr><th>状态</th><th>值</th><th>含义</th><th>写入位置</th></tr>
 *   <tr><td>{@link #APPROVED}</td><td>2</td><td>已通过。申报走完流程且评审通过</td>
 *       <td>{@code ProjectDeclareProcessCallback#onApproved()} 流程到达 END 节点时回调写入</td></tr>
 *   <tr><td>{@link #REVIEW_FAILED}</td><td>-3</td><td>评审未通过。申报走完流程但评审结论不通过</td>
 *       <td>{@code ProjectDeclareProcessCallback#onRejected()} 流程到达 END 节点时回调写入</td></tr>
 *   <tr><td>{@link #DECLINED}</td><td>-2</td><td>拒绝申报。材料审核阶段管理员直接拒绝，不允许进入评审</td>
 *       <td>{@code recordAudit.vue} "拒绝申报"按钮 → {@code materialVerify(auditStatus=-2)} → {@code processClient.stop()}</td></tr>
 *   <tr><td>{@link #STOP}</td><td>-5</td><td>评审终止。秘书处强制结束流程 或 子申报关联主申报后被终止</td>
 *       <td>{@code DeclarationProcessServiceImpl#finish()} / {@code setRefDeclareRecord()}</td></tr>
 *   <tr><td>{@link #REVOKE}</td><td>-4</td><td>用户撤回。用户主动撤回已提交的申报；撤回后可重新提交</td>
 *       <td>{@code ProjectDeclarationServiceImpl#revoke()} → {@code processClient.processRollback()}</td></tr>
 * </table>
 *
 * <h3>中间态（不存 DB，由流程引擎实时推导）</h3>
 * <table>
 *   <tr><th>状态</th><th>值</th><th>含义</th><th>推导方式</th></tr>
 *   <tr><td>{@link #DRAFT}</td><td>-99</td><td>草稿。用户保存但未提交，尚未创建流程实例</td>
 *       <td>{@code processId IS NULL}</td></tr>
 *   <tr><td>{@link #REJECTED}</td><td>-1</td><td>驳回重填。材料审核退回，流程回到 START 节点等待用户修改后重提</td>
 *       <td>{@code processUserBo.nodeType == START && status != REVOKE}（见 {@code XhyProjectDeclareRecordBo#getStatus()}）</td></tr>
 *   <tr><td>{@link #PENDING_REVIEW}</td><td>0</td><td>待审核。已提交，流程在材料审核节点等待审核</td>
 *       <td>{@code processUserBo.processStatus == AUDITING} && 未通过材料审核</td></tr>
 *   <tr><td>{@link #IN_REVIEW}</td><td>1</td><td>审核中。材料审核已通过，进入专家评审等后续流程</td>
 *       <td>{@code processUserBo.processStatus == AUDITING} && 已通过材料审核</td></tr>
 * </table>
 */
public enum DeclareRecordStageStatusEnum {

    /** 草稿：用户保存但未提交，{@code processId} 为 {@code null} */
    DRAFT(-99, "草稿"),

    /** 评审终止：秘书处强制结束流程 或 子申报关联主申报后终止 */
    STOP(-5, "评审终止"),

    /** 用户撤回：用户主动撤回，流程已 rollback；可重新提交 */
    REVOKE(-4, "用户撤回"),

    /** 评审未通过：流程正常走完但评审结论为不通过（{@code ProjectDeclareProcessCallback#onRejected}） */
    REVIEW_FAILED(-3, "评审未通过"),

    /** 拒绝申报：材料审核阶段管理员直接拒绝，流程 stop，不允许重新提交 */
    DECLINED(-2, "拒绝申报"),

    /** 驳回重填：材料审核退回，流程在 START 节点等待用户修改后重新提交 */
    REJECTED(-1, "驳回重填"),

    /** 待审核：已提交，流程在材料审核节点等待审核 */
    PENDING_REVIEW(0, "审核中"),

    /** 审核中：材料审核已通过，流程在专家评审/会审/终评等节点 */
    IN_REVIEW(1, "审核中"),

    /** 已通过：流程正常结束且评审通过（{@code ProjectDeclareProcessCallback#onApproved}） */
    APPROVED(2, "已通过");

    private final int value;
    private final String description;

    DeclareRecordStageStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
