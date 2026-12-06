package com.shy.db.spi.user;

import com.shy.common.bo.UserBo;
import com.shy.common.dto.bizForm.UserFormDto;

import java.util.List;

/**
 * 用户主体池跨模块 SPI（只读/写池数据，不含会籍语义）。
 * 能直接依赖 {@code xhy-biz-actor} 的模块请优先注入 {@code UserService}；
 * 因 Maven 依赖方向无法引用 actor 的模块（如 form）使用本 SPI。
 */
public interface UserPoolSpi {

    UserBo getById(Long userId);

    /**
     * 按表单信息创建/更新用户，返回持久化后的用户。
     */
    UserBo updatePersonInfo(UserFormDto userFormDto, String op, boolean checkName, boolean authStatus);

    /**
     * 按用户名/单位名模糊反查用户 id 列表（订单列表关键词搜索用）。
     * 返回 null 表示无实现（不限制）；空集合表示无匹配（调用方短路）。
     */
    default List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword) {
        return null;
    }

    /**
     * 批量按表单信息创建/更新用户（发票代理批量开通用），返回持久化后的用户列表（按入参顺序）。
     */
    default List<UserBo> batchUpdatePersonInfo(Integer shId, List<UserFormDto> userFormList, String op,
                                                boolean checkName, boolean authStatus) {
        return null;
    }
}
