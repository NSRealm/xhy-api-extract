package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.prop.CosConfig;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.CdnFlowStatUtil;
import com.shy.db.dao.XhyFlowDetailMapper;
import com.shy.db.dao.ZpShFlowStatisMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.enums.ChamberProductEnum;
import com.shy.db.entity.XhyFlowDetail;
import com.shy.db.entity.ZpShFlowStatis;
import com.shy.db.service.CdnFlowStatService;
import com.shy.db.service.ChamberService;
import com.shy.db.vo.ChamberRecentFlowVo;
import com.shy.db.util.ZPExample;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.teo.v20220901.models.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CdnFlowStatServiceImpl implements CdnFlowStatService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CdnFlowStatServiceImpl.class);
    @Autowired
    private ZpShFlowStatisMapper shFlowStatisMapper;
    @Autowired
    private CdnFlowStatUtil cdnFlowStatUtil;
    @Autowired
    private CosConfig cosConfig;
    @Autowired
    private XhyFlowDetailMapper flowDetailMapper;
    @Autowired
    private ChamberService chamberService;
    private static final String STR_INDEX = "shy/";
    private static final BigDecimal TB_BYTES = BigDecimal.valueOf(1024L).pow(4);
    /**
     * 流量差值率。获取到的协会使用流量不准确，乘上此值可以获取到接近的近似值
     */
    private static Float flowDifferenceRatio = 0.0F;
    private static Long flowDifferenceRatioStartTime = 0L;

    @Override
    public ChamberRecentFlowVo getRecentYearFlow(Integer shId) {
        AssertUtils.notNull(shId, "协会id");
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "协会不存在！");
        ChamberProductEnum product = ChamberProductEnum.getByProductId(chamber.getProductId());
        Integer limitTb = limitTbOf(product);
        ChamberRecentFlowVo flowVo = new ChamberRecentFlowVo();
        flowVo.setProductId(chamber.getProductId());
        flowVo.setProductName(product == null ? null : product.getDescription());
        flowVo.setLimitTb(limitTb);
        flowVo.setOverLimit(false);
        LocalDate expireDate = toLocalDate(chamber.getContractExpireTime());
        if (expireDate == null) {
            return flowVo;
        }
        LocalDate[] period = resolveContractPeriod(expireDate, LocalDate.now());
        String startTime = period[0].format(DateTimeFormatter.ISO_LOCAL_DATE);
        String endTime = period[1].format(DateTimeFormatter.ISO_LOCAL_DATE);
        long usedBytes = sumAdjustedMonthlyFlow(shId, startTime, endTime);
        flowVo.setUsedTb(toTb(usedBytes));
        flowVo.setOverLimit(limitTb != null && usedBytes > limitBytes(limitTb));
        flowVo.setPeriodStart(startTime);
        flowVo.setPeriodEnd(endTime);
        return flowVo;
    }

    /**
     * 用合同到期日的月日做周年边界。本期从最近一个周年日起算，到下一个周年日前一天；
     * 最后一期收到到期日当天。到期日已过则统计刚结束的那一期。多年合同每期额度单独计算。
     */
    private LocalDate[] resolveContractPeriod(LocalDate expireDate, LocalDate today) {
        if (!today.isBefore(expireDate)) {
            return new LocalDate[] {expireDate.minusYears(1), expireDate};
        }
        LocalDate periodAnniversary = expireDate;
        while (periodAnniversary.minusYears(1).isAfter(today)) {
            periodAnniversary = periodAnniversary.minusYears(1);
        }
        LocalDate periodStart = periodAnniversary.minusYears(1);
        LocalDate periodEnd = periodAnniversary.equals(expireDate) ? expireDate : periodAnniversary.minusDays(1);
        return new LocalDate[] {periodStart, periodEnd};
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * 与 console 月统计相同：各月原始字节先乘校正系数并四舍五入，再相加。
     */
    private long sumAdjustedMonthlyFlow(Integer shId, String startTime, String endTime) {
        Object statResult = statShFlowsByShId(shId, startTime, endTime);
        if (!(statResult instanceof Map)) {
            return 0L;
        }
        Object monthList = ((Map<?, ?>) statResult).get("list");
        if (!(monthList instanceof List)) {
            return 0L;
        }
        long usedBytes = 0L;
        for (Object monthItem : (List<?>) monthList) {
            if (!(monthItem instanceof Map)) {
                continue;
            }
            Object usedFlow = ((Map<?, ?>) monthItem).get("usedFlow");
            if (usedFlow instanceof BigDecimal) {
                usedBytes += ((BigDecimal) usedFlow).longValue();
            } else if (usedFlow instanceof Number) {
                usedBytes += ((Number) usedFlow).longValue();
            }
        }
        return usedBytes;
    }

    private Integer limitTbOf(ChamberProductEnum product) {
        if (product == null) {
            return null;
        }
        if (product == ChamberProductEnum.NORMAL) {
            return 2;
        }
        if (product == ChamberProductEnum.PREMIUM) {
            return 6;
        }
        if (product == ChamberProductEnum.ULTIMATE) {
            return 24;
        }
        return null;
    }

    private long limitBytes(Integer limitTb) {
        return TB_BYTES.multiply(BigDecimal.valueOf(limitTb)).longValue();
    }

    private String toTb(long usedBytes) {
        return BigDecimal.valueOf(usedBytes).divide(TB_BYTES, 2, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public Float getShFlowStatisByShId(Integer shId, String statisTime) {
        //查看当前月份的流量使用情况，或者其他月份的使用情况
        statisTime = StringUtils.isNotEmpty(statisTime) ? statisTime : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long originalValue = shFlowStatisMapper.getShFlowStatisByShId(shId, statisTime + "%");
        //将Byte换算为GB
        Float proportion = getFlowDifferenceRatio();
        //将结果四舍五入保留一位小数
        return BigDecimal.valueOf(originalValue).multiply(new BigDecimal(proportion)).divide(new BigDecimal(XhyFlowDetail.GB), 2, RoundingMode.HALF_UP).floatValue();
    }

    /**
     * 获取CND流量
     */
    @Override
    public Float getUsedCdnFlow() {
        String statisTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long cdnFlow = shFlowStatisMapper.getUsedCdnFlowSum(statisTime + "%");
        return BigDecimal.valueOf(cdnFlow / XhyFlowDetail.GB).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    /**
     * 获取流量差值率
     *
     * @return CDN流量比例
     */
    private Float getFlowDifferenceRatio() {
        String startTime = LocalDateTime.now().minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Long nowTime = System.currentTimeMillis();
        long flowDifferenceRatioExpireTime = 86400000L;
        if ((nowTime - flowDifferenceRatioStartTime >= flowDifferenceRatioExpireTime)) {
            Float flowDifferenceRatio = shFlowStatisMapper.getFlowDifferenceRatio(startTime);
            if (flowDifferenceRatio != null) {
                CdnFlowStatServiceImpl.flowDifferenceRatio = flowDifferenceRatio;
            } else {
                CdnFlowStatServiceImpl.flowDifferenceRatio = 0.0F;
            }
            //超过过期时间后，重新设置流量差值率计算的开始时间
            flowDifferenceRatioStartTime = System.currentTimeMillis();
        }
        return BigDecimal.valueOf(flowDifferenceRatio).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    @Override
    public Map<String, Object> getShFlowsByShId(Integer shId, String startTime, String endTime, Integer page, Integer size) {
        startTime = CommonUtil.isNotBlank(startTime) ? startTime : DateUtils.getFirstDayMonth();
        endTime = CommonUtil.isNotBlank(endTime) ? endTime : DateUtils.formatDate(DateUtils.getCurrentMonthEnd(), "yyyy-MM-dd");
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyFlowDetail.class);
        example.and().andEqualTo("shId", shId).andGreaterThanOrEqualTo("statTime", startTime).andLessThanOrEqualTo("statTime", endTime);
        example.setOrderByClause(" used_flow desc ");
        List<XhyFlowDetail> flowDetails = flowDetailMapper.selectByExample(example);
        Float ratio = getFlowDifferenceRatio();
        flowDetails.forEach(e -> {
            e.setUsedFlow((long) (e.getUsedFlow() * ratio));
            if (e.getUrl().startsWith("/")) {
                e.setUrl(cosConfig.getUnlimitedAddress() + e.getUrl().substring(1));
            }
        });
        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(flowDetails).getTotal()));
        result.put("list", flowDetails);
        return result;
    }

    @Override
    public Object statShFlowsByShId(Integer shId, String startTime, String endTime) {
        float proportion = getFlowDifferenceRatio();
        List<Map<String, Object>> statList = shFlowStatisMapper.statShFlowsByShId(shId, startTime, endTime);
        long totalUsedFlow = 0L;
        String avgUsedFlow = "";
        if (CommonUtil.collectionIsNotNull(statList)) {
            for (Map<String, Object> mapItem : statList) {
                String usedFlow = mapItem.get("usedFlow").toString();
                BigDecimal multiply = new BigDecimal(usedFlow).multiply(new BigDecimal(proportion)).setScale(0, RoundingMode.HALF_UP);
                totalUsedFlow += multiply.longValue();
                mapItem.put("usedFlowShow", COSClientUtils.getFileSizeShow(multiply.longValue()));
                mapItem.put("usedFlow", multiply);
            }
            avgUsedFlow = COSClientUtils.getFileSizeShow(totalUsedFlow / statList.size());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", statList);
        result.put("totalUsedFlow", COSClientUtils.getFileSizeShow(totalUsedFlow));
        result.put("avgUsedFlow", avgUsedFlow);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCdnFlowInfo(Date statTime) throws TencentCloudSDKException {
        //记录top URL 流量
        saveTopUrlCdnFlow(statTime);
        //记录总流量
        saveTotalCdnFlow(statTime);
    }

    /**
     * 记录总流量
     * @param statTime 指定日期
     */
    private void saveTotalCdnFlow(Date statTime) throws TencentCloudSDKException {
        DescribeBillingDataResponse dataResponse = cdnFlowStatUtil.getDescribeBillingData(statTime);
        if (dataResponse.getData() == null || dataResponse.getData().length == 0) {
            return;
        }
        Long cdnFlow = dataResponse.getData()[0].getValue();
        ZpShFlowStatis flowStat = new ZpShFlowStatis();
        flowStat.setShId(-1);
        flowStat.setUsedFlow(cdnFlow);
        flowStat.setStatisTime(DateUtils.formatDate(statTime, "yyyy-MM-dd"));
        shFlowStatisMapper.insertSelective(flowStat);
    }

    /**
     * 记录使用流量最多的url以及对应消耗的流量
     * @param statTime 指定日期
     */
    private void saveTopUrlCdnFlow(Date statTime) throws TencentCloudSDKException {
        DescribeZonesResponse zoneList = cdnFlowStatUtil.getZoneList();
        for (Zone zone : zoneList.getZones()) {
            DescribeTopL7AnalysisDataResponse response = cdnFlowStatUtil.listTopData4Eo(statTime, zone.getZoneId());
            if (response == null) {
                continue;
            }
            saveShUsedFlowInfo(response, statTime, zone.getZoneName());
        }
    }

    private void saveShUsedFlowInfo(DescribeTopL7AnalysisDataResponse content, Date statTime, String zoneName) {
        if (content.getData().length == 0) {
            return;
        }
        TopDetailData[] topDetailData = content.getData()[0].getDetailData();
        //key为shId， value为使用的流量 单位：Byte
        HashMap<Integer, BigDecimal> shUsedFlow = new HashMap<>(256);
        //
        List<XhyFlowDetail> flowDetails = new ArrayList<>();
        for (TopDetailData detailData : topDetailData) {
            String url = detailData.getKey();
            Long flow = detailData.getValue();
            //获取"shy/"的下标位置，然后在加上该字符长度作为起始点，截取至下一个 "/" 的位置， 以此获取到shId。
            int index = url.indexOf(STR_INDEX) + STR_INDEX.length();
            Integer shId;
            try {
                shId = Integer.parseInt(url.substring(index, url.indexOf("/", index)));
            } catch (Exception exception) {
                //诸如“cdn.xiehuiyi.com/_nuxt/1.0.17.0728.1816/17ef7ac.js” 统统算为公共流量
                if (shUsedFlow.containsKey(0)) {
                    shUsedFlow.put(0, shUsedFlow.get(0).add(new BigDecimal(flow)));
                } else {
                    shUsedFlow.put(0, new BigDecimal(flow));
                }
                log.info("不影响，{}", url);
                log.info(exception.getMessage());
                continue;
            }
            //获取使用的流量
            //将每个url请求路径下使用的流量汇总
            if (shUsedFlow.containsKey(shId)) {
                shUsedFlow.put(shId, shUsedFlow.get(shId).add(new BigDecimal(flow)));
            } else {
                shUsedFlow.put(shId, new BigDecimal(flow));
            }
            //保存流量明细
            XhyFlowDetail flowDetail = new XhyFlowDetail();
            flowDetail.setUsedFlow(flow);
            flowDetail.setUrl(url);
            flowDetail.setShId(shId);
            flowDetail.setStatTime(statTime);
            flowDetails.add(flowDetail);
        }
        log.info("域名：{}，写入数据{}条", zoneName, flowDetails.size());
        if (CollUtil.isNotEmpty(flowDetails)) {
            flowDetailMapper.batchInsertSelective(flowDetails);
        }
        List<ZpShFlowStatis> statisList = shUsedFlow.entrySet().stream().map(e -> {
            ZpShFlowStatis flowStat = new ZpShFlowStatis();
            flowStat.setShId(e.getKey());
            flowStat.setUsedFlow(e.getValue().setScale(0, RoundingMode.HALF_UP).longValue());
            flowStat.setDomain(zoneName);
            flowStat.setCdntype(1);
            flowStat.setStatisTime(DateUtils.formatDate(statTime, "yyyy-MM-dd"));
            return flowStat;
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(statisList)) {
            shFlowStatisMapper.batchInsertSelective(statisList);
        }
    }
}
