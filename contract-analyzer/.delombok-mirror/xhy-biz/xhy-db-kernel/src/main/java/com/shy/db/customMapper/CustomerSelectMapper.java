package com.shy.db.customMapper;

import com.shy.common.exception.NoAuthorityException;
import com.shy.db.customMapper.provider.CustomerSelectProvider;
import com.shy.db.util.ZPExample;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.springframework.lang.Nullable;
import tk.mybatis.mapper.annotation.RegisterMapper;
import tk.mybatis.mapper.entity.Example;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/24
 */
@RegisterMapper
public interface CustomerSelectMapper<T> {

    /**
     * 根据实体中的属性进行查询，只能有一个返回值 limit 1
     *
     * @param record  对应实体类
     * @param columns 需查询的列名
     * @param orderBy 排序
     * @return
     */
    @SelectProvider(type = CustomerSelectProvider.class, method = "dynamicSQL")
    T selectLimitOne(T record, @Nullable String orderBy, @Nullable List<String> columns);

    /**
     * 根据example进行查询，只能有一个返回值 limit 1
     *
     * @param example
     * @return
     */
    @SelectProvider(type = CustomerSelectProvider.class, method = "dynamicSQL")
    T selectByExampleLimitOne(Example example);

    /**
     * 按主键 + 租户查询单条记录。
     * <p>
     * SQL 固定使用 id 和 sh_id 两列，只用于主键列名为 id 且带 sh_id 的业务表；
     * 全局表/复合主键表不要调用，调用时由 SQL 层报错。
     * 无登录上下文的异步/定时任务仍应使用原 {@code selectByPrimaryKey} 或显式传业务 shId。
     *
     * @param id   主键值
     * @param shId 当前租户 id
     * @return 匹配记录，不存在返回 null
     */
    default T selectByPrimaryKeyWithTenant(Object id, Integer shId) {
        if (shId == null) {
            // 无租户上下文时不能生成 sh_id = null 的 SQL，直接按无权限处理
            throw new NoAuthorityException();
        }
        return selectByPrimaryKeyWithTenantInternal(id, shId);
    }

    /**
     * 仅供上面的默认方法调用，保留 @SelectProvider 由 tk-mybatis 生成 SQL。
     */
    @SelectProvider(type = CustomerSelectProvider.class, method = "dynamicSQL")
    T selectByPrimaryKeyWithTenantInternal(@Param("id") Object id, @Param("shId") Integer shId);

    /**
     * 根据 example 查询，并按 example 上的 {@code limit} 做**物理分页**（走 SQL LIMIT）。
     * <p>
     * 用途：定期任务等"只取前 N 条"的兜底扫描。相比 PageHelper，它不经 ThreadLocal，
     * 不会把分页参数带到同一线程的后续查询里（定时任务共用一个调度线程，这点很重要）。
     * <p>
     * 注意：分页参数必须挂在 example 上（{@link com.shy.db.util.ZPExample#setLimit}），
     * 不要与 PageHelper.startPage 同时使用（两者会各拼一次分页）。
     *
     * @param example 必须能通过 {@code getLimit()} 取到条数；为空或 &lt;=0 时不加 LIMIT
     * @return 结果列表
     */
    @SelectProvider(type = CustomerSelectProvider.class, method = "dynamicSQL")
    List<T> selectByExampleWithLimit(ZPExample example);

    /**
     * 返回当前排序相邻的上一条或下一条数据
     *
     * @param columnName 上级主体id列名，比如商会下sh_id/活动下activity_id的排序
     * @param shId       主键id
     * @param sortOrder  排序号
     * @param upDown     1上一个 -1下一个
     * @return T
     */
    @SelectProvider(type = CustomerSelectProvider.class, method = "dynamicSQL")
    T getUpOrDown(String columnName, Object shId, Integer sortOrder, Integer upDown);
}
