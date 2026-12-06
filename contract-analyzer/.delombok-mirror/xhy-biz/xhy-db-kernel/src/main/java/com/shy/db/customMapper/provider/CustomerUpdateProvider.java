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
public class CustomerUpdateProvider extends MapperTemplate {

    public CustomerUpdateProvider(Class<?> mapperClass, MapperHelper mapperHelper) {
        super(mapperClass, mapperHelper);
    }

    public String batchUpdateSelective(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //1.创建StringBuilder用于拼接SQL语句的各个组成部分
        StringBuilder builder = new StringBuilder();
        //2.拼接foreach标签
        builder.append("<foreach collection=\"list\" item=\"record\" separator=\";\" >");

        builder.append(SqlHelper.updateTable(entityClass, tableName(entityClass)));
        builder.append(SqlHelper.updateSetColumns(entityClass, "record", true, isNotEmpty()));
        builder.append(SqlHelper.wherePKColumns(entityClass, "record", false));
        builder.append("</foreach>");
        //11.将拼接好的字符串返回
        return builder.toString();
    }

    public String batchUpdate(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //1.创建StringBuilder用于拼接SQL语句的各个组成部分
        StringBuilder builder = new StringBuilder();
        //2.拼接foreach标签
        builder.append("<foreach collection=\"list\" item=\"record\" separator=\";\" >");

        builder.append(SqlHelper.updateTable(entityClass, tableName(entityClass)));
        builder.append(SqlHelper.updateSetColumns(entityClass, "record", false, false));
        builder.append(SqlHelper.wherePKColumns(entityClass, "record", false));
        builder.append("</foreach>");
        //11.将拼接好的字符串返回
        return builder.toString();
    }

    public String logicDeleteById(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        StringBuilder sql = new StringBuilder();
        sql.append(SqlHelper.updateTable(entityClass, tableName(entityClass)));
        sql.append("set deleted = 1");
        sql.append(SqlHelper.wherePKColumns(entityClass, null, false));
        return sql.toString();
    }

    public String batchLogicDeleteByIds(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //1.创建StringBuilder用于拼接SQL语句的各个组成部分
        StringBuilder builder = new StringBuilder();

        builder.append(SqlHelper.updateTable(entityClass, tableName(entityClass)));
        builder.append("set deleted = 1 ");
        //2.拼接foreach标签
        builder.append("where id in");
        builder.append("<foreach collection=\"ids\" separator=\",\" open=\"(\" close=\")\" item=\"id\">");
        builder.append("#{id}");
        builder.append("</foreach>");
        //11.将拼接好的字符串返回
        return builder.toString();
    }

    public String updateById(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        StringBuilder sql = new StringBuilder();
        sql.append(SqlHelper.updateTable(entityClass, tableName(entityClass)));
        sql.append("set update_time = now(), ");
        sql.append("${param2} = #{param3} ");
        sql.append("where id = #{param1}");
        return sql.toString();
    }
}
