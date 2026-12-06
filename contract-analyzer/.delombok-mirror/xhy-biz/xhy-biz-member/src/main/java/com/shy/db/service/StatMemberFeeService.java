package com.shy.db.service;

import com.shy.common.dto.export.MemberFeeExportDto;
import com.shy.db.entity.ZpStatMemberFee;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface StatMemberFeeService {

    List<ZpStatMemberFee> findByYear(Integer shId, Integer startYear, Integer endYear, Integer[] jobIds);

    Map<Object, Object> memberFeeResults(Integer shId, Integer startYear, Integer endYear, Integer[] jobIds, Integer showType);

    List<ZpStatMemberFee> statYear(int shId, int year, Integer[] jobIds);

    void batchInsert(List<ZpStatMemberFee> list);

    Map<String, Object> statMemberFeePage(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId, Integer page, Integer size);

    List<Map<String, Object>> statMemberFee(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId, Boolean memberFeeChosen);

    String exportStatMemberFee(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId);

    /**
     * 会费缴纳情况列表（含欠费/应缴计算），自 PayNotifyService 上提。
     */
    Map<String, Object> getPayListByDuration(Integer shId, Date startYear, Date endYear, String keyword, Integer page, Integer size, Integer branchId, Integer jobId);

    /**
     * 会费缴纳统计汇总（总额/已缴/未缴），自 PayNotifyService 上提。
     */
    Map<String, Object> getFeeInfoByDuration(Integer shId, Date startYear, Date endYear, Integer branchId, Integer jobId);

    /**
     * 会费缴纳统计-按年导出（导出任务执行入口），返回 COS 下载地址。
     */
    String exportMemberShipStatusList(MemberFeeExportDto dto);

    /**
     * 会费缴纳统计-按届导出（导出任务执行入口），返回 COS 下载地址。
     */
    String exportPayListByDuration(MemberFeeExportDto dto);
}
