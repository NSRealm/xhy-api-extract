package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProductLib;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyProductLibMapper extends CustomerMapper<XhyProductLib> {

    /**
     * 产品库列表/官网名录共用查询。
     * 单位名称实时 join，不做冗余；维度筛选由调用方先算出 productIds 再传入。
     *
     * @param shId        协会id
     * @param auditStatus 审核状态，null 表示不限
     * @param online      是否上线，null 表示不限
     * @param keyword     关键词，匹配产品名称或单位名称
     * @param productIds  维度筛选命中的产品id，null 表示不限
     */
    List<XhyProductLib> getPageList(@Param("shId") Integer shId,
                                    @Param("auditStatus") Integer auditStatus,
                                    @Param("online") Boolean online,
                                    @Param("keyword") String keyword,
                                    @Param("productIds") List<Long> productIds,
                                    @Param("sort") String sort);

    /**
     * 按 id 批量取产品（带 shId 归属校验）
     */
    List<XhyProductLib> getByIds(@Param("shId") Integer shId, @Param("ids") List<Long> ids);

    /**
     * 单位端「我的产品」：只取本单位提交的记录，按入库时间倒序（未入库的排最后）
     */
    List<XhyProductLib> getCompanyPage(@Param("shId") Integer shId, @Param("companyId") Long companyId);

    /**
     * 清空驳回原因（重提后旧原因不再展示；selective 更新无法写入 null，故单独一句）
     */
    int clearRejectReason(@Param("id") Long id);

    /**
     * 清空产品编号（显式写 NULL）。
     * <p>
     * 为什么单独一句：tk-mybatis 的 selective 更新会跳过 null 列，清空编号时写不进去；
     * 而唯一索引 {@code uk_sh_product_no(sh_id, product_no)} 只允许多个 NULL、不允许空串共存，
     * 所以这里必须写 NULL 而不是 ""。用途：① 秘书处编辑时删掉编号；② 删除产品时释放编号（允许后续复用）。
     */
    int clearProductNo(@Param("shId") Integer shId, @Param("id") Long id);

    /**
     * 浏览次数 +1（数据库原子自增，避免读改写）
     */
    int incrViewCount(@Param("shId") Integer shId, @Param("id") Long id);
}
