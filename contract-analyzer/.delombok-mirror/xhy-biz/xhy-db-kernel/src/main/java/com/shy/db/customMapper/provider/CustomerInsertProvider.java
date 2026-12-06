package com.shy.db.customMapper.provider;

import org.apache.ibatis.mapping.MappedStatement;
import tk.mybatis.mapper.entity.EntityColumn;
import tk.mybatis.mapper.mapperhelper.*;
import tk.mybatis.mapper.util.MetaObjectUtil;

import java.util.Set;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/31
 */
public class CustomerInsertProvider extends MapperTemplate {

    public CustomerInsertProvider(Class<?> mapperClass, MapperHelper mapperHelper) {
        super(mapperClass, mapperHelper);
    }

    public String batchInsertSelective(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //开始拼sql
        StringBuilder sql = new StringBuilder();
        sql.append("<bind name=\"listNotEmptyCheck\" value=\"@tk.mybatis.mapper.util.OGNL@notEmptyCollectionCheck(list, '" + ms.getId() + " 方法参数为空')\"/>");

        sql.append("<foreach collection=\"list\" item=\"record\" separator=\";\" >");
        sql.append(SqlHelper.insertIntoTable(entityClass, tableName(entityClass), "record"));
        sql.append(CustomerSqlHelper.insertColumns(entityClass, true, true, true, "record"));
        sql.append(CustomerSqlHelper.insertValuesColumns(entityClass, true, true, true, "record"));
        sql.append("</foreach>");

        // 反射把MappedStatement中的设置主键名
        EntityHelper.setKeyProperties(EntityHelper.getPKColumns(entityClass), ms);

        return sql.toString();
    }

    public String batchInsertSelectiveWithReturnId(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //开始拼sql
        StringBuilder sql = new StringBuilder();
        sql.append("<bind name=\"listNotEmptyCheck\" value=\"@tk.mybatis.mapper.util.OGNL@notEmptyCollectionCheck(list, '" + ms.getId() + " 方法参数为空')\"/>");

        sql.append(SqlHelper.insertIntoTable(entityClass, tableName(entityClass)));
        sql.append(CustomerSqlHelper.insertColumns(entityClass, true, true, false, "list[0]"));
        sql.append(" VALUES ");
        sql.append("<foreach collection=\"list\" item=\"record\" separator=\",\" >");
        sql.append(CustomerSqlHelper.insertValues(entityClass, true, true, false, "record"));
        sql.append("</foreach>");
        return sql.toString();
    }

    public String batchInsertSelectiveWithoutGeneratedKeys(MappedStatement ms) {
        Class<?> entityClass = getEntityClass(ms);
        //开始拼sql
        StringBuilder sql = new StringBuilder();
        sql.append("<bind name=\"listNotEmptyCheck\" value=\"@tk.mybatis.mapper.util.OGNL@notEmptyCollectionCheck(list, '" + ms.getId() + " 方法参数为空')\"/>");

        sql.append("<foreach collection=\"list\" item=\"record\" separator=\";\" >");
        sql.append(SqlHelper.insertIntoTable(entityClass, tableName(entityClass), "record"));
        sql.append(CustomerSqlHelper.insertColumns(entityClass, false, true, true, "record"));
        sql.append(CustomerSqlHelper.insertValuesColumns(entityClass, false, true, true, "record"));
        sql.append("</foreach>");

        // 反射把MappedStatement中的设置主键名
        EntityHelper.setKeyProperties(EntityHelper.getPKColumns(entityClass), ms);

        return sql.toString();
    }

}
