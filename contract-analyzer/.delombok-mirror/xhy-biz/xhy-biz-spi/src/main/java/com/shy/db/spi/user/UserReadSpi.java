package com.shy.db.spi.user;

import com.shy.common.bo.UserBo;

import java.util.List;
import java.util.Map;

/**
 * 用户主体只读查询 SPI（不含写入、不含会籍语义）。
 * <p>
 * 与 {@link UserPoolSpi} 分开的原因：UserPoolSpi 的实现承担用户写入（依赖用户写服务，而写服务会回调表单答案保存），
 * 只读调用方（表单模块回填填报人信息、按手机号比对用户）不应因此被卷进 Bean 环
 * （xhy Bean 循环依赖治理 #4049 环1）。
 */
public interface UserReadSpi {

    /**
     * 按 id 查用户（不带会籍信息）
     */
    UserBo getById(Long userId);

    /**
     * 按 id 批量查用户（不带会籍信息）：列表/导出回填用，一次查完
     */
    Map<Long, UserBo> getByIds(List<Long> userIds);
}
