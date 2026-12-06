package com.shy.db.bo;

import com.shy.common.vo.MemberListItem;
import com.shy.db.enums.MemberTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 修正职务名称
 * @createTime 2023年10月23日 14:53:00
 */
public class JobNameFormatUtil {

    public static final String SPLIT = ",";

    /**
     * 修正展示的会员职务名称
     * @param jobName 系统会员职务名
     * @param showType 展示类型 1个人展示 2 单位展示
     * @return
     */
    public static String reviseJobName(String jobName,Integer showType) {
        if (jobName == null) {
            return null;
        }
        String suf = "单位";
        if (showType == MemberTypeEnum.PERSONAL.getMemberType()) {
            //个人展示去除单位后缀
            return Arrays.stream(jobName.split(SPLIT)).map(job -> {
                if (job.endsWith(suf)) {
                    return job.substring(0, job.length() - 2);
                }
                return job;
            }).collect(Collectors.joining(SPLIT));
        } else if (showType == MemberTypeEnum.COMPANY.getMemberType()) {
            //单位展示，如果职务后缀不带单位为其添加 单位
            return Arrays.stream(jobName.split(SPLIT)).map(job -> {
                if (!job.endsWith(suf)) {
                    return job + suf;
                }
                return job;
            }).collect(Collectors.joining(SPLIT));
        }
        return jobName;
    }

    /**
     * 格式化从业机构类型名称
     * @return
     */
    public static String revisePractitionerTypeName(String typeName) {
        if (!typeName.endsWith("机构")) {
            typeName += "从业机构";
        }
        return typeName;
    }

    /**
     * 任职展示名与个人列表身份列一致：分支名（总会为协会简称）+ 职务名
     *
     * @param offerInfos    任职列表，offerInfo 为职务名，branchId 为任职机构
     * @param branchNameMap getBranchMap(shId, true) 结果
     */
    public static void fillOfferInfoWithBranch(List<MemberListItem> offerInfos, Map<Integer, String> branchNameMap) {
        if (offerInfos == null || offerInfos.isEmpty() || branchNameMap == null) {
            return;
        }
        for (MemberListItem item : offerInfos) {
            String jobName = item.getOfferInfo();
            if (StringUtils.isBlank(jobName)) {
                continue;
            }
            String branchName = branchNameMap.get(item.getBranchId());
            // 与个人列表 buildPersonalIdentity 一致：branchName + jobName
            item.setOfferInfo(branchName + jobName);
        }
    }

}
