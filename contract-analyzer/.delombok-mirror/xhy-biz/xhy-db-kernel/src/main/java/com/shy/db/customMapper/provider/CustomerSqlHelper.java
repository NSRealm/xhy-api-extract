package com.shy.db.customMapper.provider;

import tk.mybatis.mapper.annotation.Version;
import tk.mybatis.mapper.entity.EntityColumn;
import tk.mybatis.mapper.mapperhelper.EntityHelper;
import tk.mybatis.mapper.mapperhelper.SqlHelper;

import java.util.Set;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/24
 */
public class CustomerSqlHelper extends SqlHelper {

    public static String selectColumnsLimitOne(Class<?> entityClass) {
        StringBuilder sql = new StringBuilder("select ");
        sql.append("<choose>");
        sql.append("<when test=\"param3 != null and param3.size() &gt; 0\">");
        sql.append("<foreach collection=\"param3\" item=\"column\" separator=\",\">");
        sql.append("`${column}`");
        sql.append("</foreach>");
        sql.append("</when>");
        //不支持指定列的时候查询全部列
        sql.append("<otherwise>");
        sql.append(SqlHelper.getAllColumns(entityClass));
        sql.append("</otherwise>");
        sql.append("</choose>");
        return sql.toString();
    }

    /**
     * where所有列的条件，会判断是否!=null
     *
     * @param entityClass
     * @param empty
     * @return
     */
    public static String whereAllIfColumns(Class<?> entityClass, boolean empty, String record) {
        StringBuilder sql = new StringBuilder();
        sql.append("<where>");
        //获取全部列
        Set<EntityColumn> columnSet = EntityHelper.getColumns(entityClass);
        EntityColumn logicDeleteColumn = SqlHelper.getLogicDeleteColumn(entityClass);
        //当某个列有主键策略时，不需要考虑他的属性是否为空，因为如果为空，一定会根据主键策略给他生成一个值
        for (EntityColumn column : columnSet) {
            if (!column.getEntityField().isAnnotationPresent(Version.class)) {
                // 逻辑删除，后面拼接逻辑删除字段的未删除条件
                if (logicDeleteColumn != null && logicDeleteColumn == column) {
                    continue;
                }
                sql.append(SqlHelper.getIfNotNull(record, column, " AND " + column.getColumnEqualsHolder(record), empty));
            }
        }
        sql.append("</where>");
        return sql.toString();
    }

    public static String orderBy() {
        return "<if test=\"param2 != null\">" +
                "order by ${param2}" +
                "</if>";
    }

    /**
     * 物理分页片段：limit 取自 Example 上的 limit（为空或 &lt;=0 时不拼，退化为普通查询）。
     * <p>
     * 与 PageHelper 的区别：这里直接在 SQL 里拼 LIMIT（物理分页），不经 ThreadLocal，
     * 因此不存在"分页参数串到同一线程后续查询"的问题，适合定时任务等长生命周期线程使用。
     */
    public static String exampleLimit() {
        return "<if test=\"limit != null and limit &gt; 0\"> limit #{limit}</if>";
    }

    public static String insertValuesColumns(Class<?> entityClass, boolean skipId, boolean notNull, boolean notEmpty, String entityName) {
        StringBuilder sql = new StringBuilder();
        sql.append("<trim prefix=\"VALUES (\" suffix=\")\" suffixOverrides=\",\">");
        //获取全部列
        Set<EntityColumn> columnSet = EntityHelper.getColumns(entityClass);
        //当某个列有主键策略时，不需要考虑他的属性是否为空，因为如果为空，一定会根据主键策略给他生成一个值
        for (EntityColumn column : columnSet) {
            if (!column.isInsertable()) {
                continue;
            }
            if (skipId && column.isId()) {
                continue;
            }
            if (notNull) {
                sql.append(SqlHelper.getIfNotNull(entityName, column, column.getColumnHolder(entityName) + ",", notEmpty));
            } else {
                sql.append(column.getColumnHolder()).append(",");
            }
        }
        sql.append("</trim>");
        return sql.toString();
    }

    public static String insertValues(Class<?> entityClass, boolean skipId, boolean notNull, boolean notEmpty, String entityName) {
        StringBuilder sql = new StringBuilder();
        sql.append("<trim prefix=\" (\" suffix=\")\" suffixOverrides=\",\">");
        //获取全部列
        Set<EntityColumn> columnSet = EntityHelper.getColumns(entityClass);
        //当某个列有主键策略时，不需要考虑他的属性是否为空，因为如果为空，一定会根据主键策略给他生成一个值
        for (EntityColumn column : columnSet) {
            if (!column.isInsertable()) {
                continue;
            }
            if (skipId && column.isId()) {
                continue;
            }
            if (notNull) {
                sql.append(SqlHelper.getIfNotNull(entityName, column, column.getColumnHolder(entityName) + ",", notEmpty));
            } else {
                sql.append(column.getColumnHolder(entityName)).append(",");
            }
        }
        sql.append("</trim>");
        return sql.toString();
    }

    public static String insertColumns(Class<?> entityClass, boolean skipId, boolean notNull, boolean notEmpty, String entityName) {
        StringBuilder sql = new StringBuilder();
        sql.append("<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">");
        //获取全部列
        Set<EntityColumn> columnSet = EntityHelper.getColumns(entityClass);
        //当某个列有主键策略时，不需要考虑他的属性是否为空，因为如果为空，一定会根据主键策略给他生成一个值
        for (EntityColumn column : columnSet) {
            if (!column.isInsertable()) {
                continue;
            }
            if (skipId && column.isId()) {
                continue;
            }
            if (notNull) {
                sql.append(SqlHelper.getIfNotNull(entityName, column, column.getColumn() + ",", notEmpty));
            } else {
                sql.append(column.getColumn()).append(",");
            }
        }
        sql.append("</trim>");
        return sql.toString();
    }

    public static String whereSortUpDown() {
        StringBuilder sql = new StringBuilder();
        sql.append("<where>");
        sql.append("${param1} = #{param2} and deleted = 0 ");
        sql.append("<if test = \"param4 == 1\"> " +
                "and sort_order &lt; #{param3} order by sort_order desc" +
                "</if>");
        sql.append("<if test = \"param4 == -1\"> " +
                "and sort_order &gt; #{param3} order by sort_order" +
                "</if>");
        sql.append("</where>");
        sql.append("limit 1");
        return sql.toString();
    }
}
