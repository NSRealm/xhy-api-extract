package com.shy.db.service;

import com.shy.db.vo.DataVersionVo;
import com.shy.db.vo.FeeDataPageVo;
import com.shy.db.vo.MemberDataPageVo;
import com.shy.db.vo.MemberYearStatRowVo;

import java.util.List;

/**
 * 会员/会费**数据**接口服务（open/ai/stat/** 专用）。
 * <p>
 * 设计依据：《设计说明书 · 会员/会费统计加入协会易 skills》§6 v2 —— **接口只负责返回数据**，
 * 清洗与分析（分组、分布、汇总、口径判断）全部由外部 agent 工具执行，服务端不做任何统计聚合。
 * <p>
 * 三块数据：会员数据（全量会员 + 全部表单答案，敏感字段分类脱敏）、会费数据（`effective=1` 的缴费记录）、年度快照数据。
 */
public interface MemberDataService {

    /**
     * 会员数据分页：一行 = 一个会员（memberId/userId/companyId + 会员表单上的全部字段答案，敏感字段已脱敏）。
     *
     * @param shId        协会 id（取自 appKey，不接受客户端传）
     * @param adminBranch appKey 对应管理员的所属分支（非 0 时强制只返回其分支数据）
     * @param memberType  会员类型：1 个人 / 2 单位
     * @param branchId    分支机构（0=总会、null=全部）
     * @param page        页码（从 1 开始）
     * @param size        每页行数（≤1000，入参校验由调用方做）
     */
    MemberDataPageVo memberPage(Integer shId, Integer adminBranch, Integer memberType, Integer branchId,
                                Integer page, Integer size);

    /**
     * 会费数据分页：一行 = 一笔已生效缴费记录（只给原始数据，不做"已缴/未缴"判断）。
     */
    FeeDataPageVo feePage(Integer shId, Integer adminBranch, Integer memberType, Integer branchId,
                          Integer page, Integer size);

    /**
     * 数据版本（open/ai/stat/dataVersion）：供 agent **客户端缓存**校验。
     * 会员数据版本 = 会员表（max id/行数/max update_time）+ 会员表单答案表 max(update_time)；
     * 会费数据版本 = 已生效缴费记录的 max id/行数/max update_time。
     *
     * @param type member 会员数据 / fee 会费数据
     */
    DataVersionVo dataVersion(Integer shId, Integer adminBranch, String type, Integer memberType, Integer branchId);

    /**
     * 年度会员快照数据（年度 × 等级的原始行）：历史年度读 `zp_stat_member_fee`，
     * 当年度或缺失年份用既有 `statYear` 实时算（**只读，不落库**）。
     */
    List<MemberYearStatRowVo> yearRows(Integer shId, Integer yearStart, Integer yearEnd, Integer[] jobIds);
}
