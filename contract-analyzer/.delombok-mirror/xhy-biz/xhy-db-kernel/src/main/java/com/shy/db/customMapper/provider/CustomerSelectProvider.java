package com.shy.db.customMapper.provider;

import org.apache.ibatis.mapping.MappedStatement;
import tk.mybatis.mapper.mapperhelper.MapperHelper;
import tk.mybatis.mapper.mapperhelper.MapperTemplate;
import tk.mybatis.mapper.mapperhelper.SqlHelper;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/31
 */
public class CustomerSelectProvider extends MapperTemplate {

    public CustomerSelectProvider(Class<?> mapperClass, MapperHelper mapperHelper) {
        super(mapperClass, mapperHelper);
    }

    public String selectLimitOne(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //修改返回值类型为实体类型
        setResultType(ms, entityClass);
        StringBuilder sql = new StringBuilder();
        sql.append(CustomerSqlHelper.selectColumnsLimitOne(entityClass));
        sql.append(SqlHelper.fromTable(entityClass, tableName(entityClass)));
        sql.append(CustomerSqlHelper.whereAllIfColumns(entityClass, isNotEmpty(), "param1"));
        sql.append(CustomerSqlHelper.orderBy());
        sql.append(" limit 1");
        return sql.toString();
    }

    public String getUpOrDown(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //修改返回值类型为实体类型
        setResultType(ms, entityClass);
        StringBuilder sql = new StringBuilder();
        sql.append(CustomerSqlHelper.selectAllColumns(entityClass));
        sql.append(SqlHelper.fromTable(entityClass, tableName(entityClass)));
        sql.append(CustomerSqlHelper.whereSortUpDown());
        return sql.toString();
    }

    public String selectByExampleLimitOne(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //将返回值修改为实体类型
        setResultType(ms, entityClass);
        StringBuilder sql = new StringBuilder("SELECT ");
        if (isCheckExampleEntityClass()) {
            sql.append(SqlHelper.exampleCheck(entityClass));
        }
        sql.append("<if test=\"distinct\">distinct</if>");
        //支持查询指定列
        sql.append(SqlHelper.exampleSelectColumns(entityClass));
        sql.append(SqlHelper.fromTable(entityClass, tableName(entityClass)));
        sql.append(SqlHelper.exampleWhereClause());
        sql.append(SqlHelper.exampleOrderBy(entityClass));
        sql.append(" limit 1");
        return sql.toString();
    }

    /**
     * 按主键 + sh_id 查询单条记录。
     * <p>
     * SQL 固定使用 id 和 sh_id 两列，只给主键列名为 id、且带 sh_id 的业务表使用。
     * 不能在这里按实体元数据做启动期校验：tk-mybatis 会为所有 mapper 预生成 SQL，
     * 任意一个没有 sh_id/主键的表都会让整个项目起不来；调用到不支持的表时由 SQL 层报错。
     */
    public String selectByPrimaryKeyWithTenant(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        setResultType(ms, entityClass);

        return "SELECT " + SqlHelper.getAllColumns(entityClass)
                + SqlHelper.fromTable(entityClass, tableName(entityClass))
                + " WHERE id = #{id}"
                + " AND sh_id = #{shId} limit 1";
    }

    /**
     * tk-mybatis 按 mapper 方法名查找 provider 方法；mapper 上实际注册的是 Internal 方法，
     * 这里做一次转发，SQL 生成仍复用上面的逻辑。
     */
    public String selectByPrimaryKeyWithTenantInternal(MappedStatement ms) {
        return selectByPrimaryKeyWithTenant(ms);
    }

    /**
     * 按 Example 查询并做**物理分页**：LIMIT 由 Example 上的 limit 决定（为空或 &lt;=0 时不限）。
     * <p>
     * 与 {@link #selectByExampleLimitOne} 同构，只把写死的 {@code limit 1} 换成动态 limit；
     * 与 PageHelper 的区别是直接改 SQL、不经 ThreadLocal（长生命周期线程更安全）。
     */
    public String selectByExampleWithLimit(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //将返回值修改为实体类型（List<T> 必须显式设置）
        setResultType(ms, entityClass);
        StringBuilder sql = new StringBuilder("SELECT ");
        if (isCheckExampleEntityClass()) {
            sql.append(SqlHelper.exampleCheck(entityClass));
        }
        sql.append("<if test=\"distinct\">distinct</if>");
        //支持查询指定列
        sql.append(SqlHelper.exampleSelectColumns(entityClass));
        sql.append(SqlHelper.fromTable(entityClass, tableName(entityClass)));
        sql.append(SqlHelper.exampleWhereClause());
        sql.append(SqlHelper.exampleOrderBy(entityClass));
        sql.append(CustomerSqlHelper.exampleLimit());
        return sql.toString();
    }

}
