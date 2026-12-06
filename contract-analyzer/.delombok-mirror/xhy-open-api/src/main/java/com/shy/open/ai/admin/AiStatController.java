package com.shy.open.ai.admin;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.db.service.MemberDataService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员/会费**数据**接口（供对话式机器人对接，见 skill `xhy/.cursor/skills/xhy-ai/reference-stat.md`）。
 * <p>
 * 设计依据：《设计说明书 · 会员/会费统计加入协会易 skills》§6 **v2** —— 接口**只负责返回数据**，
 * 清洗与分析（分组、分布、汇总、口径判断）全部由外部 agent 工具执行，服务端**不做任何统计聚合**。
 * 三块数据：① 会员数据（全量会员 + 全部表单答案，敏感字段分类脱敏）② 会费数据（`effective=1` 缴费记录）
 * ③ 年度快照数据（`zp_stat_member_fee` 原始行，agent 无法自行推算）。
 * <p>
 * 权限与多租户：`appKey` → `xhy_admin` → `sh_id`，租户**只从 appKey 反查**，不接受客户端传 shId；
 * appKey 对应分支管理员（`admin_branch != 0`）时强制只返回其分支数据。
 */
@RestController
@RequestMapping("open/ai/stat")
public class AiStatController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiStatController.class);
    /**
     * 单页上限（与 skill 文档一致：一次最多 1000 行）
     */
    private static final int MAX_PAGE_SIZE = 1000;
    @Autowired
    private MemberDataService memberDataService;
    @Autowired
    private AdminService adminService;

    /**
     * 会员数据（分页）：一行 = 一个会员（memberId/userId/companyId + 会员表单上的全部字段答案，敏感字段已脱敏）。
     */
    @GetMapping("memberData")
    @Operation(summary = "会员数据（分页明细：关键 id + 全部表单答案，敏感字段脱敏）")
    public Object memberData(@RequestParam String appKey, @RequestParam Integer memberType, @RequestParam(required = false) Integer branchId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "200") Integer size) {
        if (size != null && size > MAX_PAGE_SIZE) {
            return ResponseUtil.fail(-1, "单次最多返回 1000 行，请分页获取");
        }
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(memberDataService.memberPage(admin.getShId(), admin.getAdminBranch(), memberType, branchId, page, size));
    }

    /**
     * 会费数据（分页）：一行 = 一笔已生效缴费记录（原始字段直出，不做"应缴/未缴"判断）。
     */
    @GetMapping("feeData")
    @Operation(summary = "会费数据（分页明细：已生效缴费记录原始字段）")
    public Object feeData(@RequestParam String appKey, @RequestParam(required = false) Integer memberType, @RequestParam(required = false) Integer branchId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "200") Integer size) {
        if (size != null && size > MAX_PAGE_SIZE) {
            return ResponseUtil.fail(-1, "单次最多返回 1000 行，请分页获取");
        }
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(memberDataService.feePage(admin.getShId(), admin.getAdminBranch(), memberType, branchId, page, size));
    }

    /**
     * 数据版本（轻量）：供 agent **客户端缓存**校验 —— 拉过一次数据后记住 `dataVersion`，
     * 下次分析前先调本接口比对，一致即用缓存、无需重拉；不一致才重新分页取数。
     *
     * @param type member 会员数据 / fee 会费数据
     */
    @GetMapping("dataVersion")
    @Operation(summary = "数据版本（供 agent 客户端缓存校验，无数据返回）")
    public Object dataVersion(@RequestParam String appKey, @RequestParam String type, @RequestParam(required = false) Integer memberType, @RequestParam(required = false) Integer branchId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(memberDataService.dataVersion(admin.getShId(), admin.getAdminBranch(), type, memberType, branchId));
    }

    /**
     * 年度会员快照数据（年度 × 等级的原始行）：它是年末快照（后台每年 12/31 固化），agent 无法自行推算，故单列接口。
     */
    @GetMapping("memberYearStat")
    @Operation(summary = "年度会员快照数据（zp_stat_member_fee 原始行）")
    public Object memberYearStat(@RequestParam String appKey, @RequestParam Integer yearStart, @RequestParam Integer yearEnd, @RequestParam(required = false) Integer[] jobIds) {
        if (yearStart == null || yearEnd == null || yearStart > yearEnd) {
            return ResponseUtil.fail(-1, "年度区间不合法");
        }
        if (yearEnd - yearStart > 9) {
            return ResponseUtil.fail(-1, "年度区间最多 10 年");
        }
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(memberDataService.yearRows(admin.getShId(), yearStart, yearEnd, jobIds));
    }
}
