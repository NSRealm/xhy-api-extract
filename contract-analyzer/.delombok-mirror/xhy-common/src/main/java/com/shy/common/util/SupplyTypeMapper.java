package com.shy.common.util;

import com.shy.common.enums.ClassificationTypeEnum;

/**
 * 供需/项目/协会/产品标签的 type 兼容映射工具。
 * <p>
 * 历史 zp_supply_tag.type（对外契约不变）：0 供需 / 1 项目合作 / 2 协会标签 / 3 产品分类。
 * 迁移后实际存入 xhy_classification.type：19 / 20 / 21 / 22（对应 {@link ClassificationTypeEnum}）。
 * <p>
 * Controller 层入参用客户端 type（0-3）→ {@link #toClassificationType(Integer)} 转为存储 type；
 * 返回 BO 之前再用 {@link #toClientType(Integer)} 还原成客户端 type，保持前端 / Feign 完全无感。
 *
 * @author xhy-classification 迁移
 */
public final class SupplyTypeMapper {

    private SupplyTypeMapper() {
    }

    /**
     * 客户端 type (0/1/2/3) → 存储 type (19/20/21/22)
     */
    public static Integer toClassificationType(Integer clientType) {
        if (clientType == null) {
            return null;
        }
        switch (clientType) {
            case 0:
                return ClassificationTypeEnum.SUPPLY_DEMAND.getType();
            case 1:
                return ClassificationTypeEnum.SUPPLY_PROJECT.getType();
            case 2:
                return ClassificationTypeEnum.CHAMBER_TAG.getType();
            case 3:
                return ClassificationTypeEnum.SUPPLY_PRODUCT.getType();
            default:
                return clientType;
        }
    }

    /**
     * 存储 type (19/20/21/22) → 客户端 type (0/1/2/3)
     */
    public static Integer toClientType(Integer classificationType) {
        if (classificationType == null) {
            return null;
        }
        if (classificationType == ClassificationTypeEnum.SUPPLY_DEMAND.getType()) {
            return 0;
        }
        if (classificationType == ClassificationTypeEnum.SUPPLY_PROJECT.getType()) {
            return 1;
        }
        if (classificationType == ClassificationTypeEnum.CHAMBER_TAG.getType()) {
            return 2;
        }
        if (classificationType == ClassificationTypeEnum.SUPPLY_PRODUCT.getType()) {
            return 3;
        }
        return classificationType;
    }
}
