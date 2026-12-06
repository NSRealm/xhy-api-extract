package com.shy.common.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 任职机构可申请会员类型：0均不可 1仅个人 2仅单位 3个人单位均可
 */
public final class OfferApplyMemberTypeUtil {

    public static final int NONE = 0;
    public static final int PERSONAL_ONLY = 1;
    public static final int COMPANY_ONLY = 2;
    public static final int BOTH = 3;

    private static final Set<Integer> VALID_TYPES = new HashSet<>(Arrays.asList(NONE, PERSONAL_ONLY, COMPANY_ONLY, BOTH));

    private OfferApplyMemberTypeUtil() {
    }

    public static boolean isValidType(Integer type) {
        return type != null && VALID_TYPES.contains(type);
    }

    public static boolean allowsMemberType(Integer offerApplyMemberType, Integer memberType) {
        if (memberType == null || offerApplyMemberType == null) {
            return false;
        }
        if (memberType == 1) {
            return offerApplyMemberType == PERSONAL_ONLY || offerApplyMemberType == BOTH;
        }
        if (memberType == 2) {
            return offerApplyMemberType == COMPANY_ONLY || offerApplyMemberType == BOTH;
        }
        return false;
    }

    public static int mergeType(boolean personalChecked, boolean companyChecked) {
        if (personalChecked && companyChecked) {
            return BOTH;
        }
        if (personalChecked) {
            return PERSONAL_ONLY;
        }
        if (companyChecked) {
            return COMPANY_ONLY;
        }
        return NONE;
    }

    public static boolean isPersonalChecked(Integer offerApplyMemberType) {
        return offerApplyMemberType != null
                && (offerApplyMemberType == PERSONAL_ONLY || offerApplyMemberType == BOTH);
    }

    public static boolean isCompanyChecked(Integer offerApplyMemberType) {
        return offerApplyMemberType != null
                && (offerApplyMemberType == COMPANY_ONLY || offerApplyMemberType == BOTH);
    }

    public static List<Integer> allowedTypesForMemberType(Integer memberType) {
        if (memberType != null && memberType == 2) {
            return Arrays.asList(COMPANY_ONLY, BOTH);
        }
        return Arrays.asList(PERSONAL_ONLY, BOTH);
    }
}
