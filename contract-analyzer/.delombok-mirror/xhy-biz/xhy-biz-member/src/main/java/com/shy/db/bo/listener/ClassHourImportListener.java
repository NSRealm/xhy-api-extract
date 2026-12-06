package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.enums.TrainingTypeEnum;
import com.shy.common.util.ClassHourYearUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dto.ClassHourImportDto;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.service.MemberClassHourService;
import com.shy.db.service.MemberUserService;
import com.shy.db.spi.point.PointImportLookupSpi;
import com.shy.db.spi.point.PointImportUserMatchBo;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ClassHourImportListener extends AnalysisEventListener<ClassHourImportDto> {

    public static final String MOBILE_REG = "\\d+";

    private final List<Integer> memberErrors;
    private final List<Integer> otherErrors;
    private final List<Integer> noDataList;
    private final MemberClassHourService classHourService;
    private final PointImportLookupSpi pointImportLookupSpi;
    private final MemberUserService memberUserService;
    private final Integer shId;
    private final List<ClassHourImportDto> dtoList = new ArrayList<>();
    /** 解析到的表头名称，用于识别旧版模板（缺学时类型/学时年度列） */
    private final Set<String> headNames = new HashSet<>();

    public ClassHourImportListener(MemberClassHourService classHourService, List<Integer> memberErrors,
                                   PointImportLookupSpi pointImportLookupSpi,
                                   MemberUserService memberUserService, Integer shId,
                                   List<Integer> otherErrors, List<Integer> noDataList) {
        this.classHourService = classHourService;
        this.memberErrors = memberErrors;
        this.pointImportLookupSpi = pointImportLookupSpi;
        this.memberUserService = memberUserService;
        this.otherErrors = otherErrors;
        this.shId = shId;
        this.noDataList = noDataList;
    }

    private boolean hasValidMemberId(Long memberId) {
        return memberId != null && memberId > 0;
    }

    private boolean hasValidUserId(Long userId) {
        return userId != null && userId > 0;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        if (headMap == null) {
            return;
        }
        // 累积多行表头，模板首行可能是标题，真实列名在第二行
        headMap.values().forEach(name -> {
            if (StringUtils.isNotBlank(name)) {
                headNames.add(name.trim());
            }
        });
    }

    /**
     * 旧版模板（无学时类型/学时年度列）按默认值导入，由 Service 回传提示，避免用户以为配置生效。
     * 多行表头下列名可能被拼成「标题+列名」，这里用包含匹配，避免新版模板被误判成旧版。
     */
    public boolean isLegacyTemplate() {
        boolean hasType = headNames.stream().anyMatch(name -> name.contains("学时类型"));
        boolean hasYear = headNames.stream().anyMatch(name -> name.contains("学时年度"));
        return !hasType || !hasYear;
    }

    /**
     * 学时类型：空列按常规培训；非「常规培训/继续教育」视为非法。
     */
    private boolean isValidClassHourType(String typeName) {
        return StringUtils.isBlank(typeName) || TrainingTypeEnum.getTypeByDesc(typeName.trim()) != null;
    }

    private Integer resolveClassHourType(String typeName) {
        if (StringUtils.isBlank(typeName)) {
            return TrainingTypeEnum.NORMAL.getType();
        }
        Integer type = TrainingTypeEnum.getTypeByDesc(typeName.trim());
        return type == null ? TrainingTypeEnum.NORMAL.getType() : type;
    }

    /**
     * 学时年度：空=通用学时；有值必须是不小于 2000 的整数（不限制未来年度）。
     */
    private boolean isValidClassHourYear(String yearText) {
        if (StringUtils.isBlank(yearText)) {
            return true;
        }
        try {
            // 年度边界统一走 ClassHourYearUtils，与课程配置/学时新增编辑的校验保持一致
            return ClassHourYearUtils.isValid(Integer.parseInt(normalizeYearText(yearText)));
        } catch (Exception e) {
            return false;
        }
    }

    private Integer parseClassHourYear(String yearText) {
        if (StringUtils.isBlank(yearText)) {
            return null;
        }
        return Integer.valueOf(normalizeYearText(yearText));
    }

    /**
     * 数值单元格读成字符串可能是 2025.0，统一去掉小数部分再解析。
     */
    private String normalizeYearText(String yearText) {
        String value = yearText.trim();
        return value.endsWith(".0") ? value.substring(0, value.length() - 2) : value;
    }

    /**
     * 通过 xhy_member_user 关联查找用户对应的会员（导入场景不校验是否过期）。
     */
    private Map<Long, Long> resolveFirstMemberIdByUserIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        Map<Long, List<XhyMember>> userMemberMap = memberUserService.getMemberInfoByUserIds(userIds);
        Map<Long, Long> result = new HashMap<>(userMemberMap.size());
        userMemberMap.forEach((userId, members) -> {
            if (CollUtil.isNotEmpty(members)) {
                result.put(userId, members.get(0).getId());
            }
        });
        return result;
    }

    @Override
    public void invoke(ClassHourImportDto data, AnalysisContext context) {
        boolean isImport = true;
        int rowIdx = context.readRowHolder().getRowIndex() + 1;
        data.setRowIndex(rowIdx);
        String mobile = StringUtils.trimToEmpty(data.getMemberName());
        Float classHours = data.getClassHours();
        String content = data.getContent();
        String time = data.getTime();
        if (StringUtils.isBlank(mobile) || StringUtils.isBlank(time)
                || classHours == null || StringUtils.isBlank(content)) {
            isImport = false;
            noDataList.add(rowIdx);
        } else if (!mobile.matches(MOBILE_REG)) {
            isImport = false;
            otherErrors.add(rowIdx);
        } else if (classHours <= 0) {
            isImport = false;
            otherErrors.add(rowIdx);
        } else if (!isValidClassHourType(data.getClassHourTypeName())) {
            // 类型列填了非「常规培训/继续教育」的值，整行报错，避免导入错误口径
            isImport = false;
            otherErrors.add(rowIdx);
        } else if (!isValidClassHourYear(data.getClassHourYear())) {
            // 年度非法（非数字/超范围）整行报错；空值合法，代表通用学时
            isImport = false;
            otherErrors.add(rowIdx);
        } else {
            try {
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
            // 校验已通过，这里落解析结果，后面组装流水直接用
            data.setClassHourType(resolveClassHourType(data.getClassHourTypeName()));
            data.setClassHourYearValue(parseClassHourYear(data.getClassHourYear()));
            dtoList.add(data);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!noDataList.isEmpty() || !otherErrors.isEmpty()) {
            return;
        }

        List<String> mobiles = dtoList.stream()
                .map(d -> StringUtils.trimToEmpty(d.getMemberName()))
                .distinct()
                .collect(Collectors.toList());

        Map<String, PointImportUserMatchBo> memberUserMap = pointImportLookupSpi.matchUsersByMobile(shId, null, mobiles);
        Map<String, Long> pureUserMap = pointImportLookupSpi.getUserIdByMobile(shId, mobiles);

        for (ClassHourImportDto data : dtoList) {
            String mobile = StringUtils.trimToEmpty(data.getMemberName());
            PointImportUserMatchBo match = memberUserMap.get(mobile);
            if (match != null) {
                data.setUserId(match.getUserId());
                if (hasValidMemberId(match.getMemberId())) {
                    data.setMemberId(match.getMemberId());
                }
            }
            if (!hasValidUserId(data.getUserId())) {
                data.setUserId(pureUserMap.get(mobile));
            }
        }

        List<Long> userIdsNeedMember = dtoList.stream()
                .filter(d -> hasValidUserId(d.getUserId()) && !hasValidMemberId(d.getMemberId()))
                .map(ClassHourImportDto::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Long> userIdToMemberId = resolveFirstMemberIdByUserIds(userIdsNeedMember);
        for (ClassHourImportDto data : dtoList) {
            if (!hasValidMemberId(data.getMemberId()) && hasValidUserId(data.getUserId())) {
                Long memberId = userIdToMemberId.get(data.getUserId());
                if (hasValidMemberId(memberId)) {
                    data.setMemberId(memberId);
                }
            }
        }

        for (ClassHourImportDto data : dtoList) {
            if (!hasValidMemberId(data.getMemberId()) && !hasValidUserId(data.getUserId())) {
                memberErrors.add(data.getRowIndex());
            }
        }
        if (!memberErrors.isEmpty()) {
            return;
        }

        Date now = new Date();
        List<XhyMemberClassHour> records = new ArrayList<>();
        for (ClassHourImportDto importDto : dtoList) {
            XhyMemberClassHour record = new XhyMemberClassHour();
            record.setId(SequenceUtils.getLongSequence());
            record.setShId(importDto.getShId());
            record.setMemberId(hasValidMemberId(importDto.getMemberId()) ? importDto.getMemberId() : null);
            record.setUserId(importDto.getUserId());
            record.setClassHours(BigDecimal.valueOf(importDto.getClassHours()));
            record.setEventTime(DateUtil.parse(importDto.getTime()));
            record.setContent(importDto.getContent());
            // 学时类型/年度按导入列落流水（旧模板缺列时为常规培训/空），后续申请证书只看这两个字段
            record.setClassHourType(importDto.getClassHourType());
            record.setClassHourYear(importDto.getClassHourYearValue());
            record.setSourceType(1);
            record.setDeleted(false);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            records.add(record);
        }
        if (!records.isEmpty()) {
            classHourService.batchInsertClassHour(records);
        }
    }
}
