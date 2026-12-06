package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.export.MemberFeeExportDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.UserVo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMembershipPaymentMapper;
import com.shy.db.dao.ZpStatMemberFeeMapper;
import com.shy.db.dto.SessionMemberFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemberExpireInfo;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatMemberFeeServiceImpl implements StatMemberFeeService {

    @Resource
    private ZpStatMemberFeeMapper statMemberFeeMapper;
    @Resource
    private XhyMemberMapper memberMapper;
    @Resource
    private XhyMembershipPaymentMapper membershipPaymentMapper;
    @Resource
    private JobService jobService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private MemberFollowService memberFollowService;

    @Override
    public List<ZpStatMemberFee> findByYear(Integer shId, Integer startYear, Integer endYear, Integer[] jobIds) {
        ZPExample example = new ZPExample(ZpStatMemberFee.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andGreaterThanOrEqualTo("statYear", startYear)
                .andLessThanOrEqualTo("statYear", endYear).andEqualTo("deleted", false);
        if (jobIds != null && jobIds.length > 0) {
            criteria.andIn("jobId", Arrays.asList(jobIds));
        }
        return statMemberFeeMapper.selectByExample(example);
    }

    @Override
    public Map<Object, Object> memberFeeResults(Integer shId, Integer startYear, Integer endYear, Integer[] jobIds, Integer showType) {
        Map<Object, Object> result = new HashMap<>();
        Integer curYear = Integer.parseInt(DateUtils.getYear());
        List<ZpStatMemberFee> allStat = new ArrayList<>();
        if (endYear >= curYear) {
            //实时计算今年统计结果
            List<ZpStatMemberFee> list = statYear(shId, curYear, jobIds);
            allStat.addAll(list);
        }
        if (startYear < curYear) {
            //从数据库直接读取统计结果
            List<ZpStatMemberFee> list = findByYear(shId, startYear, endYear, jobIds);
            if(startYear.equals(endYear) && CommonUtil.collectionIsNull(list)){
                list = statYear(shId, startYear, jobIds);
                batchInsert(list);
            }
            allStat.addAll(list);
        }
        if (!allStat.isEmpty()) {
            //组装柱状图数据
            result = dealData(shId, allStat, showType);
            //组装会员数量统计列表数据
            result.put("statMemberList", getStatMemberList(allStat));
        }
        return result;
    }

    private List<Map<String, Object>> getStatMemberList(List<ZpStatMemberFee> allStat) {
        List<Map<String, Object>> statMemberList = new ArrayList<>();
        Map<Integer, List<ZpStatMemberFee>> map = allStat.stream().collect(Collectors.groupingBy(ZpStatMemberFee::getStatYear));
        for (Integer year : map.keySet()) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("year", year);
            int totalNum = 0;
            for (ZpStatMemberFee statMemberFee : map.get(year)) {
                // 历史统计记录的职务可能已删除（jobName 为空）：null 作 Map key 会让接口 JSON 序列化直接失败，
                // 而前端表格列取自 xData，无名职务本就无法展示，跳过即可，人数仍计入 totalNum
                if (StringUtils.isNotBlank(statMemberFee.getJobName())) {
                    itemMap.put(statMemberFee.getJobName(), statMemberFee.getMemberNum());
                }
                totalNum += (statMemberFee.getMemberNum() != null ? statMemberFee.getMemberNum() : 0);
            }
            itemMap.put("totalNum", totalNum);
            statMemberList.add(itemMap);
        }
        return statMemberList;
    }

    /**
     * 将统计数据转换为前端需要的数据格式
     */
    private Map<Object, Object> dealData(Integer shId, List<ZpStatMemberFee> statMemberFees, Integer showType) {
        Map<Object, Object> result = new HashMap<>();
        List<String> yearData = new ArrayList<>();
        List<String> xData = new ArrayList<>();
        Map<Integer, List<Integer>> memberDataMap = new HashMap<>();
        if (CollUtil.isNotEmpty(statMemberFees)) {
            //获取职务排序
            List<TKJob> jobs = jobService.findJobWithDeleted(shId, 0, 1);
            Map<Integer, TKJob> jobMap = jobs.stream().collect(Collectors.toMap(TKJob::getId, e->e, (o1,o2)->o1));

            //不同年份的职务可能存在差异 用TreeSet保持职务排列有序
            TreeSet<TKJob> sortedJobSet = new TreeSet<>(Comparator.comparing(TKJob::getSortOrder).thenComparing(TKJob::getId));
            //初始化职务排序
            statMemberFees.forEach(statMemberFee -> {
                TKJob job = jobMap.get(statMemberFee.getJobId());
                if(job != null){
                    sortedJobSet.add(job);
                    //统计数据中的jobName可能对不上 将其处理为job表的name
                    statMemberFee.setJobName(job.getJobName());
                }
            });
            xData = sortedJobSet.stream().filter(Objects::nonNull).map(TKJob::getJobName).collect(Collectors.toList());

            //按年份进行分组
            Map<Integer, List<ZpStatMemberFee>> yearMap = statMemberFees.stream().collect(Collectors.groupingBy(ZpStatMemberFee::getStatYear));
            for (Integer year : yearMap.keySet()) {
                //按职务顺序获取统计数据
                List<ZpStatMemberFee> list = yearMap.getOrDefault(year, new ArrayList<>());
                Map<Integer, ZpStatMemberFee> jobIdStatMap = list.stream().collect(Collectors.toMap(ZpStatMemberFee::getJobId, e -> e, (o1, o2) -> o1));
                list = sortedJobSet.stream().map(job -> {
                    ZpStatMemberFee zpStatMemberFee = jobIdStatMap.get(job.getId());
                    //职务为空则初始化这条统计数据
                    if(zpStatMemberFee == null){
                        zpStatMemberFee = new ZpStatMemberFee();
                        zpStatMemberFee.setMemberNum(0);
                        zpStatMemberFee.setStatYear(year);
                        zpStatMemberFee.setJobName(job.getJobName());
                    }
                    return zpStatMemberFee;
                }).collect(Collectors.toList());

                yearData.add(year + "年");
                List<Integer> memberData = new ArrayList<>();
                for (ZpStatMemberFee item : list) {
                    memberData.add(item.getMemberNum());
                }
                memberDataMap.put(year, memberData);
            }
        }

        result.put("yearData", yearData);
        result.put("xData", xData);
        result.put("memberData", memberDataMap);
        return result;
    }

    @Override
    public List<ZpStatMemberFee> statYear(int shId, int year, Integer[] jobIds) {
        List<ZpStatMemberFee> result = new ArrayList<>();
        List<TKJob> jobs = jobService.findByShId(shId, 0, 1);
        if (jobs != null && !jobs.isEmpty()) {
            //根据职务进行分组
            List<XhyMember> allMembers = memberService.findAllMembers(shId, year + "-01-01", (year + 1) + "-01-01");
            Map<Integer, List<XhyMember>> jobGroupMap = new HashMap<>();
            if (allMembers != null && !allMembers.isEmpty()) {
                //过滤掉免费的会员
                jobGroupMap = allMembers.stream().collect(Collectors.groupingBy(XhyMember::getJobId));
            }

            //统计没有缴费信息的职务
            for (TKJob job : jobs) {
                //如果没有选择当前职务则跳过
                if (jobIds != null && !ArrayUtils.contains(jobIds, job.getId())) {
                    continue;
                }
                ZpStatMemberFee statMemberFee = new ZpStatMemberFee();
                statMemberFee.setJobName(job.getJobName());
                statMemberFee.setJobId(job.getId());
                statMemberFee.setStatYear(year);
                statMemberFee.setShId(shId);
                if (jobGroupMap.get(job.getId()) != null) {
                    statMemberFee.setMemberNum(jobGroupMap.get(job.getId()).size());
                } else {
                    statMemberFee.setMemberNum(0);
                }
                result.add(statMemberFee);
            }
        }
        return result;
    }

    @Override
    public void batchInsert(List<ZpStatMemberFee> list) {
        list.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setUpdateTime(new Date());
            e.setCreateTime(new Date());
            e.setDeleted(false);
        });
        statMemberFeeMapper.batchInsertSelectiveWithoutGeneratedKeys(list);
    }

    @Override
    public Map<String, Object> statMemberFeePage(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId, Integer page, Integer size) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);

        PageHelper.startPage(page, size);
        List<Map<String, Object>> data = statMemberFee(shId, startYear, endYear, memberType, branchId, globalConfig.getMemberFeeChosen());
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(data).getTotal()));
        map.put("list", data);
        return map;
    }

    @Override
    public List<Map<String, Object>> statMemberFee(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId, Boolean memberFeeChosen) {
        List<String> statYears = new ArrayList<>();
        List<Map<String, Object>> mapList;
        for (int i = startYear; i <= endYear; i++) {
            statYears.add(String.valueOf(i));
        }
        if (memberType == 2) {
            mapList = statMemberFeeMapper.statCompanyMemberFee(shId, branchId, statYears, memberFeeChosen);
        } else {
            mapList = statMemberFeeMapper.statUserMemberFee(shId, branchId, statYears, memberFeeChosen);
        }
        if (CommonUtil.collectionIsNotNull(mapList)) {
            List<Long> memberIds = mapList.stream().map(e -> Long.parseLong(e.get("id").toString())).collect(Collectors.toList());
            //查找代表人和联系人
            if (memberType == 2) {
                List<UserVo> primaryUsers = memberUserService.getPrimaryUsers(shId, memberIds);
                Map<Long, UserVo> primaryMap = primaryUsers.stream().collect(Collectors.toMap(UserVo::getMemberId, e -> e, (a, b) -> a));
                List<UserVo> concatUsers = memberUserService.getConcatUsers(shId, memberIds);
                Map<Long, UserVo> concatMap = concatUsers.stream().collect(Collectors.toMap(UserVo::getMemberId, e -> e, (a, b) -> a));
                for (Map<String, Object> itemMap : mapList) {
                    itemMap.put("primaryUserName", primaryMap.getOrDefault(Long.parseLong(itemMap.get("id").toString()), new UserVo()).getUsername());
                    itemMap.put("concatUserName", concatMap.getOrDefault(Long.parseLong(itemMap.get("id").toString()), new UserVo()).getUsername());
                }
            }

            //查询跟进记录
            Map<Long, ZpMemberFollowUp> followUpMap = memberFollowService.getByMemberIds(shId, memberIds);

            for (Map<String, Object> map : mapList) {
                double totalOweFee = 0d;
                for (String statYear : statYears) {
                    String result = map.getOrDefault(statYear, "").toString();
                    if (CommonUtil.isNotBlank(result)) {
                        map.put("payAmount_" + statYear, result.split("_")[0]);
                        map.put("payTime_" + statYear, result.split("_")[1].split(" ")[0]);
                    } else {
                        double memberFee = Double.parseDouble(map.get("memberFee").toString());
                        if (memberFee > 0) {
                            totalOweFee += memberFee;
                            map.put("payAmount_" + statYear, "-");
                        } else {
                            map.put("payAmount_" + statYear, "0");
                        }
                        map.put("payTime_" + statYear, "");
                    }
                }
                map.put("totalOweFee", BigDecimal.valueOf(totalOweFee).setScale(2, RoundingMode.HALF_UP));
                map.put("lastFollowUp", followUpMap != null ? followUpMap.getOrDefault(Long.parseLong(map.get("id").toString()), new ZpMemberFollowUp()).getNote() : "");
                //删除无关数据
                for (String statYear : statYears) {
                    map.remove(statYear);
                }
            }
        }
        return mapList;
    }

    // @Override
    // public String exportStatMemberFee(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId) {
    //     XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
    //     List<Map<String, Object>> mapList = statMemberFee(shId, startYear, endYear, memberType, branchId, globalConfig.getMemberFeeChosen());
    //     List<List<Object>> data = new ArrayList<>();
    //     List<List<String>> headers = new ArrayList<>();
    //     headers.add(Collections.singletonList("会员等级"));
    //     headers.add(Collections.singletonList("入会时间"));
    //     headers.add(Collections.singletonList("单位名称"));
    //     if (memberType == 1) {
    //         headers.add(Collections.singletonList("姓名"));
    //     }
    //     for (int i = startYear; i <= endYear; i++) {
    //         headers.add(Collections.singletonList(i + "年会费(元)"));
    //         headers.add(Collections.singletonList(i + "年交费时间"));
    //     }
    //     if(CommonUtil.collectionIsNotNull(mapList)){
    //         Object jobNameLast = mapList.get(0).getOrDefault("jobName", "");
    //         for(Map<String, Object> map : mapList){
    //             List<Object> dataItem = new ArrayList<>();
    //             Object jobName = map.getOrDefault("job_name", "");

    //             dataItem.add(jobName);
    //             dataItem.add(map.getOrDefault("join_time", "").toString());
    //             dataItem.add(map.getOrDefault("company_name", ""));
    //             if(memberType == 1){
    //                 dataItem.add(map.getOrDefault("username", ""));
    //             }
    //             for(int i = startYear ; i <= endYear ; i++){
    //                 dataItem.add(map.getOrDefault("payAmount_" + i, ""));
    //                 dataItem.add(map.getOrDefault("payTime_" + i, ""));
    //             }
    //             data.add(dataItem);
    //             if (!Objects.equals(jobNameLast, jobName)) {
    //                 List<Object> amount = new ArrayList<>();
    //                 amount.add(jobName);
    //             }
    //             jobNameLast = jobName;
    //         }

    //         byte[] bytes = ExcelUtils.writeExcel(data, "会费统计导出", headers, null);
    //         return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    //     }

    //     return null;
    // }

    @Override
    public String exportStatMemberFee(Integer shId, Integer startYear, Integer endYear, Integer memberType, Integer branchId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);

        List<Map<String, Object>> mapList = statMemberFee(shId, startYear, endYear, memberType, branchId, globalConfig.getMemberFeeChosen());
        
        if (!CommonUtil.collectionIsNotNull(mapList)) {
            return null;
        }
        
        List<List<Object>> data = new ArrayList<>();
        List<List<String>> headers = buildHeaders(memberType, startYear, endYear);
        
        // 按职务分组并计算合计
        Map<String, List<Map<String, Object>>> groupedByJob = mapList.stream()
                .collect(Collectors.groupingBy(map -> 
                    String.valueOf(map.get("job_name"))));
        List<String> jobList = mapList.stream().map(e -> e.get("job_name").toString()).distinct().collect(Collectors.toList());

        // 构建数据行和小计行
        List<List<Object>> subtotalRows = new ArrayList<>();
        for (String jobName : jobList) {
            List<Map<String, Object>> jobMembers = groupedByJob.get(jobName);
            // 添加该职务的所有成员数据
            for (Map<String, Object> member : jobMembers) {
                data.add(buildDataRow(member, memberType, startYear, endYear));
            }
            
            // 计算该职务的合计金额
            Map<Integer,Double> totalAmountMap = calculateTotalAmount(jobMembers, startYear, endYear);
            
            // 添加小计行
            List<Object> subtotalRow = buildSubtotalRow(jobName, totalAmountMap, memberType, startYear, endYear);
            subtotalRows.add(subtotalRow);
            data.add(subtotalRow);
            // 小计行后面添加空行
            data.add(buildEmptyRow(memberType, startYear, endYear));
        }
        // 小计行后面添加空行
        data.add(buildTotalRow(memberType, startYear, endYear, subtotalRows));
        
        byte[] bytes = ExcelUtils.writeExcel(data, "会费统计导出", headers, null);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private List<Object> buildTotalRow(Integer memberType, Integer startYear, Integer endYear, List<List<Object>> subtotalRows) {
        List<Object> totalRow = new ArrayList<>();

        // 第一列：职务名称 + "小计"
        totalRow.add("总计");

        // 第二列：入会时间（空）
        totalRow.add("");

        // 第三列：单位名称（空）
        totalRow.add("");
        int idx = 3;
        // 第四列：姓名（如果是个人会员，显示空）
        if (memberType == 1) {
            totalRow.add("");
            idx++;
        }

        // 后续列：年度会费金额和交费时间
        for (int i = startYear; i <= endYear; i++) {
            double total = 0D;
            for (List<Object> row : subtotalRows) {
                total += (Double) row.get(idx);
            }
            totalRow.add(total);
            idx++;
            // 交费时间列：显示空
            totalRow.add("");
            idx++;
        }

        return totalRow;
    }

    private List<Object> buildEmptyRow(Integer memberType, Integer startYear, Integer endYear) {
        List<Object> emptyRow = new ArrayList<>();

        // 第一列：职务名称 + "小计"
        emptyRow.add("");

        // 第二列：入会时间（空）
        emptyRow.add("");

        // 第三列：单位名称（空）
        emptyRow.add("");

        // 第四列：姓名（如果是个人会员，显示空）
        if (memberType == 1) {
            emptyRow.add("");
        }

        // 后续列：年度会费金额和交费时间
        for (int i = startYear; i <= endYear; i++) {
            // 交费时间列：显示空
            emptyRow.add("");
            emptyRow.add("");
        }

        return emptyRow;
    }

    /**
     * 构建表头
     */
    private List<List<String>> buildHeaders(Integer memberType, Integer startYear, Integer endYear) {
        List<List<String>> headers = new ArrayList<>();
        headers.add(Collections.singletonList("会员等级"));
        headers.add(Collections.singletonList("入会时间"));
        headers.add(Collections.singletonList("单位名称"));
        if (memberType == 1) {
            headers.add(Collections.singletonList("姓名"));
        }
        for (int i = startYear; i <= endYear; i++) {
            headers.add(Collections.singletonList(i + "年会费(元)"));
            headers.add(Collections.singletonList(i + "年交费时间"));
        }
        return headers;
    }
    
    /**
     * 构建数据行
     */
    private List<Object> buildDataRow(Map<String, Object> member, Integer memberType, Integer startYear, Integer endYear) {
        List<Object> dataRow = new ArrayList<>();
        dataRow.add(member.getOrDefault("job_name", ""));
        dataRow.add(member.getOrDefault("join_time", "").toString());
        dataRow.add(member.getOrDefault("company_name", ""));
        if (memberType == 1) {
            dataRow.add(member.getOrDefault("username", ""));
        }
        for (int i = startYear; i <= endYear; i++) {
            dataRow.add(member.getOrDefault("payAmount_" + i, ""));
            dataRow.add(member.getOrDefault("payTime_" + i, ""));
        }
        return dataRow;
    }
    
    /**
     * 构建小计行
     */
    private List<Object> buildSubtotalRow(String jobName, Map<Integer,Double> totalAmountMap, Integer memberType, Integer startYear, Integer endYear) {
        List<Object> subtotalRow = new ArrayList<>();

        // 第一列：职务名称 + "小计"
        subtotalRow.add(jobName + "小计");

        // 第二列：入会时间（空）
        subtotalRow.add("");

        // 第三列：单位名称（空）
        subtotalRow.add("");

        // 第四列：姓名（如果是个人会员，显示空）
        if (memberType == 1) {
            subtotalRow.add("");
        }

        // 后续列：年度会费金额和交费时间
        for (int i = startYear; i <= endYear; i++) {
            Double amount = totalAmountMap.getOrDefault(i, 0D);
            subtotalRow.add(amount);
            // 交费时间列：显示空
            subtotalRow.add("");
        }

        return subtotalRow;
    }
    
    /**
     * 计算总金额
     */
    private Map<Integer,Double> calculateTotalAmount(List<Map<String, Object>> members, Integer startYear, Integer endYear) {
        Map<Integer,Double> map = new HashMap<>();
        for (int i = startYear; i <= endYear; i++) {
            int finalI = i;
            double sum = members.stream()
                    .mapToDouble(member -> {
                        double total = 0.0;
                        Object payAmount = member.getOrDefault("payAmount_" + finalI, 0);
                        if (payAmount instanceof Number) {
                            total += ((Number) payAmount).doubleValue();
                        } else if (payAmount instanceof String && !StringUtils.isEmpty((String) payAmount)) {
                            try {
                                total += Double.parseDouble((String) payAmount);
                            } catch (NumberFormatException e) {
                                // 忽略无法解析的数字
                            }
                        }
                        return total;
                    })
                    .sum();
            map.put(i, sum);
        }
        return map;
    }

    @Override
    public Map<String, Object> getPayListByDuration(Integer shId, Date startYear, Date endYear, String keyword, Integer page, Integer size, Integer branchId, Integer jobId) {
        long years = DateUtil.betweenYear(startYear, endYear, true) + 1;
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        PageHelper.startPage(page, size);
        List<SessionMemberFeeDto> feeList = membershipPaymentMapper.getPayListByDuration(shId, startYear, endYear, keyword, branchId, jobId);
        feeList.forEach(e -> {
            e.setNeedPay(e.getShipFee().multiply(BigDecimal.valueOf(years)));
            e.setArrears(e.getNeedPay().subtract(e.getPayed()));
        });
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", feeList);
        map.put("total", ((int) PageInfo.of(feeList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getFeeInfoByDuration(Integer shId, Date startYear, Date endYear, Integer branchId, Integer jobId) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        List<SessionMemberFeeDto> sessionFee = membershipPaymentMapper.getSessionFee(shId, startYear, endYear, branchId, jobId);
        long years = DateUtil.betweenYear(startYear, endYear, true) + 1;
        sessionFee.forEach(e -> {
            e.setNeedPay(e.getShipFee().multiply(BigDecimal.valueOf(years)));
            e.setArrears(e.getNeedPay().subtract(e.getPayed()));
        });
        BigDecimal totalFee = sessionFee.stream().map(SessionMemberFeeDto::getNeedPay).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        BigDecimal noPayedFee = sessionFee.stream().map(SessionMemberFeeDto::getArrears).filter(e -> e.compareTo(BigDecimal.ZERO) > 0).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        BigDecimal hasPayedFee = sessionFee.stream().map(SessionMemberFeeDto::getPayed).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        Map<String, Object> map = new HashMap<>(3);
        map.put("totalFee", totalFee);
        map.put("hasPayedFee", hasPayedFee);
        map.put("noPayedFee", noPayedFee);
        return map;
    }

    @Override
    public String exportMemberShipStatusList(MemberFeeExportDto dto) {
        // 复用列表同一条 SQL，不开启分页，保证导出的是当前筛选条件下的全部数据
        List<MemberExpireInfo> feeList = memberMapper.memberShipStatusList(dto.getShId(), dto.getPayed(),
                dto.getYear(), dto.getKeyword(), dto.getBranchId(), dto.getJobId());
        if (CollUtil.isEmpty(feeList)) {
            // 无数据不生成空文件，由导出任务统一置为处理失败并展示原因
            throw new ValidateException("没有可导出记录");
        }
        List<List<String>> headers = new ArrayList<>();
        headers.add(Collections.singletonList("序号"));
        headers.add(Collections.singletonList("会员等级"));
        headers.add(Collections.singletonList("会员"));
        headers.add(Collections.singletonList("应缴(元)"));
        headers.add(Collections.singletonList("实缴(元)"));
        headers.add(Collections.singletonList("状态"));
        headers.add(Collections.singletonList("联系电话"));
        headers.add(Collections.singletonList("已缴费至"));

        List<List<Object>> data = new ArrayList<>();
        int index = 1;
        for (MemberExpireInfo item : feeList) {
            List<Object> row = new ArrayList<>();
            row.add(index++);
            row.add(item.getJobName());
            row.add(buildMemberDisplayName(item.getMemberType(), item.getUsername(), item.getCompanyName()));
            // 金额用原始值（元），不做页面上的万/亿换算，便于客户自行筛选求和
            row.add(item.getMembershipFees());
            row.add(item.getHasPayedFee());
            row.add(Boolean.TRUE.equals(item.getPayed()) ? "已缴" : "待缴");
            row.add(item.getMobile());
            row.add(formatPayedTo(item.getPayedTo()));
            data.add(row);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, dto.getExportTitle(), headers, null);
        return cosClientUtils.uploadFile(bytes, dto.getShId(), dto.getExportTitle(),
                CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String exportPayListByDuration(MemberFeeExportDto dto) {
        // 复用列表同一条 SQL，不开启分页，保证导出的是当前筛选条件下的全部数据
        List<SessionMemberFeeDto> feeList = membershipPaymentMapper.getPayListByDuration(dto.getShId(),
                dto.getStartYear(), dto.getEndYear(), dto.getKeyword(), dto.getBranchId(), dto.getJobId());
        if (CollUtil.isEmpty(feeList)) {
            throw new ValidateException("没有可导出记录");
        }
        // 应缴 = 会费标准 × 届年数，与列表计算口径一致
        long years = DateUtil.betweenYear(dto.getStartYear(), dto.getEndYear(), true) + 1;
        List<List<String>> headers = new ArrayList<>();
        headers.add(Collections.singletonList("序号"));
        headers.add(Collections.singletonList("会员等级"));
        headers.add(Collections.singletonList("会员"));
        headers.add(Collections.singletonList("应缴（元）"));
        headers.add(Collections.singletonList("实缴（元）"));
        headers.add(Collections.singletonList("待缴（元）"));
        headers.add(Collections.singletonList("联系电话"));
        headers.add(Collections.singletonList("已缴费至"));

        List<List<Object>> data = new ArrayList<>();
        int index = 1;
        for (SessionMemberFeeDto item : feeList) {
            BigDecimal needPay = item.getShipFee().multiply(BigDecimal.valueOf(years));
            BigDecimal arrears = needPay.subtract(item.getPayed());
            // 多缴时待缴按 0 展示，与页面列表一致
            if (arrears.compareTo(BigDecimal.ZERO) < 0) {
                arrears = BigDecimal.ZERO;
            }
            List<Object> row = new ArrayList<>();
            row.add(index++);
            row.add(item.getJobName());
            row.add(buildMemberDisplayName(item.getMemberType(), item.getUsername(), item.getCompanyName()));
            row.add(needPay);
            row.add(item.getPayed());
            row.add(arrears);
            row.add(item.getMobile());
            row.add(formatPayedTo(item.getPayedTo()));
            data.add(row);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, dto.getExportTitle(), headers, null);
        return cosClientUtils.uploadFile(bytes, dto.getShId(), dto.getExportTitle(),
                CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 会员展示名与页面一致：个人会员 姓名(单位名称)、单位会员 单位名称(姓名)，括号内为空时不展示括号
     */
    private String buildMemberDisplayName(Integer memberType, String username, String companyName) {
        if (memberType != null && MemberTypeEnum.PERSONAL.getMemberType() == memberType) {
            return CommonUtil.isBlank(companyName) ? safeText(username) : safeText(username) + "(" + companyName + ")";
        }
        return CommonUtil.isBlank(username) ? safeText(companyName) : safeText(companyName) + "(" + username + ")";
    }

    /**
     * 已缴费至为空时导出留空，不猜测填充
     */
    private String formatPayedTo(Date payedTo) {
        return payedTo == null ? "" : DateUtil.format(payedTo, "yyyy-MM-dd");
    }

    private String safeText(String text) {
        return text == null ? "" : text;
    }

}
