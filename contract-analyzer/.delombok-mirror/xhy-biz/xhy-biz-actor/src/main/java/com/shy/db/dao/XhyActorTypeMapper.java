package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyActorType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 基础类型 Mapper。
 * <p>
 * 只做 {@code xhy_actor_type} 单表的增删改查，全部走 tk-MyBatis（{@code ZPExample} + 通用 Mapper 方法），
 * 因此**不需要 XML**。
 * <p>
 * 注意：**「类型列表（基础类型 + 从业配置 组装）」不在这里** —— 那个查询要左连
 * {@code xhy_practitioner_type_config} 并 join {@code zp_cert}，而本模块（主体域）不依赖从业域，
 * 所以组装版查询放在 {@code xhy-biz-practitioner} 的 {@code XhyPractitionerTypeConfigMapper.xml} 里。
 */
@Mapper
public interface XhyActorTypeMapper extends CustomerMapper<XhyActorType> {

}
