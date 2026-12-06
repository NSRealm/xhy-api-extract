package com.shy.db.bo.listener;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.dto.UserPointImportDto;
import com.shy.db.entity.XhyGlobalScoreConfig;
import com.shy.db.entity.XhyPoint;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.service.UserPointService;
import com.shy.db.spi.point.PointImportLookupSpi;
import com.shy.db.spi.point.PointImportUserMatchBo;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/6/17
 * @desc
 */
public class UserPointImportListener extends AnalysisEventListener<UserPointImportDto> {

    public static final String DIGEST_REG = "\\d+";
    /**
     * 与会员相关的错误信息的行数
     */
    private final List<Integer> memberErrors;
    /**
     * Excel表中与会员信息无关的错误信息的行数
     */
    private final List<Integer> otherErrors;
    /**
     * 必填字段未填的错误信息的行数
     */
    private final List<Integer> noDataList;

    private final UserPointService userpointService;

    private final PointImportLookupSpi pointImportLookupSpi;

    private final Integer type;

    private final Integer shId;

    private final List<UserPointImportDto> dtoList = new ArrayList<>();

    private final Map<String, Integer> ruleMap;

    public UserPointImportListener(UserPointService userPointService, List<Integer> memberErrors,
                                   PointImportLookupSpi pointImportLookupSpi, Integer shId,
                                   List<Integer> otherErrors, List<Integer> noDataList, Integer type) {
        this.userpointService = userPointService;
        this.memberErrors = memberErrors;
        this.pointImportLookupSpi = pointImportLookupSpi;
        this.otherErrors = otherErrors;
        this.type = type;
        this.shId = shId;
        this.noDataList = noDataList;
        this.ruleMap = userPointService.getRuleList(shId, type, null).stream()
                .collect(Collectors.toMap(XhyPointRule::getTitle, XhyPointRule::getId, (a, b) -> a));
    }

    @Override
    public void invoke(UserPointImportDto data, AnalysisContext context) {
        boolean isImport = true;
        int rowIdx = context.readRowHolder().getRowIndex() + 1;
        String time = data.getTime();
        data.setRowIndex(rowIdx);
        String memberName = data.getMemberName();
        Float point = data.getPoint();
        String pointContent = data.getPointContent();
        if (StringUtils.isNotBlank(data.getRuleTitle())) {
            Integer ruleId = ruleMap.get(data.getRuleTitle());
            if (ruleId == null) {
                throw new ValidateException("第{}行加分规则不存在于系统！", rowIdx);
            }
            data.setRuleId(ruleId);
        }
        //所有信息必填,否则不导入
        if (StringUtils.isBlank(memberName) || StringUtils.isBlank(time) ||
                point == null || StringUtils.isBlank(pointContent)) {
            isImport = false;
            noDataList.add(rowIdx);
        } else {
            try {
                //导入的日期大于当前日期，不符合常理，不导入
                if (DateUtil.parse(data.getTime()).after(new Date())) {
                    isImport = false;
                    otherErrors.add(rowIdx);
                }
            } catch (Exception exception) {
                throw new ValidateException("第{}行时间格式错误，解析失败！", rowIdx);
            }
        }

        if (isImport) {
            data.setShId(shId);
            dtoList.add(data);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!noDataList.isEmpty()  || !otherErrors.isEmpty()) {
            return;
        }
        //校验会员积分
        if (type == PointTypeEnum.MEMBER_POINT.getType()) {
            List<String> mobile = dtoList.stream().map(UserPointImportDto::getMemberName).filter(e -> e.matches(DIGEST_REG))
                    .collect(Collectors.toList());
            List<String> companyName = dtoList.stream().map(UserPointImportDto::getMemberName).filter(e -> !e.matches(DIGEST_REG))
                    .collect(Collectors.toList());

            Map<String, PointImportUserMatchBo> userMap = pointImportLookupSpi.matchUsersByMobile(shId, 0, mobile);
            Map<String, Long> companyMemberMap = pointImportLookupSpi.matchMemberIdByCompanyName(shId, companyName);
            for (UserPointImportDto data : dtoList) {
                if (data.getMemberName().matches(DIGEST_REG)) {
                    PointImportUserMatchBo match = userMap.get(data.getMemberName());
                    data.setMemberId(match == null ? null : match.getMemberId());
                    data.setUserId(match == null ? null : match.getUserId());
                } else {
                    data.setMemberId(companyMemberMap.get(data.getMemberName()));
                }
                //会员不存在不导入
                if (data.getMemberId() == null) {
                    memberErrors.add(data.getRowIndex());
                }
            }
        }
        if (!memberErrors.isEmpty()) {
            return;
        }

        if (type == PointTypeEnum.USER_POINT.getType() || type == PointTypeEnum.EXPERT_POINT.getType()) {
            List<String> mobiles = dtoList.stream().filter(e -> e.getUserId() == null).map(UserPointImportDto::getMemberName).collect(Collectors.toList());
            Map<String, Long> userMap = pointImportLookupSpi.getUserIdByMobile(shId, mobiles);
            dtoList.forEach(e -> e.setUserId(userMap.get(e.getMemberName())));
            String notExits = dtoList.stream().filter(e -> e.getUserId() == null).map(UserPointImportDto::getMemberName).collect(Collectors.joining(","));
            AssertUtils.error(CommonUtil.isNotBlank(notExits), "下列用户不在系统中：" + notExits);
        }

        List<Integer> ruleIds = dtoList.stream().map(UserPointImportDto::getRuleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, XhyPointRule> ruleMap = userpointService.getRuleByIds(ruleIds);
        XhyGlobalScoreConfig scoreConfig = userpointService.getScoreConfig(shId);

        List<XhyPoint> noRuleLimitList = new ArrayList<>();
        for (UserPointImportDto importDto : dtoList) {
            XhyPointRule rule = ruleMap.get(importDto.getRuleId());
            //type为1用户积分，为2的为会员积分 3 专家积分
            XhyPoint point = new XhyPoint();
            point.setPoint(importDto.getPoint());
            point.setPointType(type);
            point.setShId(importDto.getShId());
            point.setMemberId(importDto.getMemberId());
            point.setUserId(importDto.getUserId());
            point.setRuleId(importDto.getRuleId());
            point.setEventTime(DateUtil.parse(importDto.getTime()));
            point.setContent(importDto.getPointContent());
            //如果有规则，并且限制了积分上限，只能单个写入
            if (rule != null) {
                userpointService.addPointWithScoreConfig(point, true, scoreConfig);
            } else {
                noRuleLimitList.add(point);
            }
        }
        if (!noRuleLimitList.isEmpty()) {
            userpointService.batchInsertActiveWithScoreConfig(noRuleLimitList, scoreConfig);
        }
    }
}
