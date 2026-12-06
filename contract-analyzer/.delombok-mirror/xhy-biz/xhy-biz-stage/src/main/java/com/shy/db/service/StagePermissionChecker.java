package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.TokenUtils;
import com.shy.db.enums.StageInstanceStateEnum;
import com.shy.db.enums.StageStageStatusEnum;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Objects;

/**
 * 通用阶段任务引擎的默认权限与数据归属校验（本期不做按钮权限点，只按登录身份判定）。
 * <p>
 * 口径（见设计说明书 §1 业务规则 / §4 实现要点）：
 * ① 初始化默认配置、阶段与任务配置、确认/退回任务、推进/特批推进/回退阶段、完成归档 —— 仅总会身份（adminBranch == 0）；
 * ② 提交任务 —— 实例归属方：owner_branch_id = 0 时仅总会；> 0 时为该分支机构或总会代录；
 * ③ shId 一律取自登录上下文（不信任前端传参），并校验与实例/定义上的 sh_id 一致。
 * <p>
 * 无权限统一抛 {@link NoAuthorityException}，由全局异常处理器转成"无访问权限"响应码；业务提示用 {@link BizException}。
 * <p>
 * {@code @DataSource(READ)} 说明：本类是**纯内存校验、一条 SQL 都不发**，但方法名（assert* / isHq / current*）
 * 既不是读前缀也不是写前缀，切面解析时会落到"默认 WRITE"；而**读流程里**调用它（实例详情 / 任务清单 / 操作流水
 * 都经 {@code getInstance → assertSameShId}）会把线程数据源改成 WRITE，导致该读方法后续的查询全被带到主库
 * （即"读操作打到写库"）。标成类级 READ 后，这些无前缀方法解析为 READ，读流程不再被降级。
 * 安全性：写流程里外层已是 WRITE，切面首行 {@code if (WRITE) return proceed()} 直接短路，注解不参与解析，
 * 因此不会把写事务切到从库。切面真实优先级是"方法注解 &gt; 方法名前缀 &gt; 类注解 &gt; 默认 WRITE"，
 * 本类既无方法级注解、也无读/写前缀方法名，故类注解生效。
 */
@Component
@DataSource(DataSourceType.READ)
public class StagePermissionChecker {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StagePermissionChecker.class);
    /**
     * 总会身份：adminBranch == 0（与前端 branchIdMixin === 0 的口径一致）
     */
    private static final int HQ_BRANCH_ID = 0;
    @Resource
    private TokenUtils tokenUtils;

    /**
     * 取当前登录身份（管理端接口必有登录态，取不到直接抛登录/权限异常）。
     */
    public XhyPrincipal currentPrincipal() {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        if (principal == null || principal.getShId() == null) {
            throw new NoAuthorityException();
        }
        return principal;
    }

    /**
     * 取当前登录身份所属协会 id（多租户口径的唯一来源，禁止用前端传入的 shId）。
     */
    public Integer currentShId(XhyPrincipal principal) {
        if (principal == null || principal.getShId() == null) {
            throw new NoAuthorityException();
        }
        return principal.getShId();
    }

    /**
     * 取当前登录身份的分支机构 id：0 = 总会（不限），> 0 = 具体分支机构。
     */
    public Integer currentBranchId(XhyPrincipal principal) {
        if (principal == null) {
            throw new NoAuthorityException();
        }
        return principal.getAdminBranch();
    }

    /**
     * 是否总会身份。
     */
    public boolean isHq(XhyPrincipal principal) {
        return principal != null && principal.getAdminBranch() == HQ_BRANCH_ID;
    }

    /**
     * 仅总会可执行的动作（初始化、配置、确认/退回、推进/特批/回退、完成）。
     */
    public void assertHq(XhyPrincipal principal) {
        if (!isHq(principal)) {
            log.warn("阶段任务引擎越权操作：仅总会可执行，shId={}, adminBranch={}", principal == null ? null : principal.getShId(), principal == null ? null : principal.getAdminBranch());
            throw new NoAuthorityException();
        }
    }

    /**
     * 校验数据归属协会与登录协会一致（所有按 id 取到的实例/定义/记录都要过这一关，防跨租户越权）。
     */
    public void assertSameShId(Integer loginShId, Integer dataShId) {
        if (loginShId == null || !Objects.equals(loginShId, dataShId)) {
            log.warn("阶段任务引擎越权访问：数据 shId={} 与登录 shId={} 不一致", dataShId, loginShId);
            throw new NoAuthorityException();
        }
    }

    /**
     * 提交任务的身份校验：实例归属方才能提交。
     * owner_branch_id = 0（总会/不限）时仅总会可提交；> 0 时为该分支机构的身份或总会代录。
     */
    public void assertSubmitAuthority(XhyPrincipal principal, Integer ownerBranchId) {
        if (isHq(principal)) {
            // 总会可查看/代录全部归属分支的任务，放行
            return;
        }
        if (ownerBranchId == null || ownerBranchId == HQ_BRANCH_ID || !ownerBranchId.equals(principal.getAdminBranch())) {
            log.warn("阶段任务引擎越权提交：ownerBranchId={}, adminBranch={}", ownerBranchId, principal.getAdminBranch());
            throw new NoAuthorityException();
        }
    }

    /**
     * 校验实例处于"进行中"，已完成（业务侧即已归档）一律拒绝后续操作。
     */
    public void assertInstanceRunning(Integer state) {
        if (!StageInstanceStateEnum.RUNNING.getKey().equals(state)) {
            throw new BizException("活动已归档，不可再提交表单或推进阶段");
        }
    }

    /**
     * 校验实例阶段为"进行中"（只有当前阶段的任务允许提交）。
     */
    public void assertStageRunning(Integer stageStatus) {
        if (!StageStageStatusEnum.RUNNING.getKey().equals(stageStatus)) {
            throw new BizException("该任务不在当前阶段，仅可查看");
        }
    }
}
