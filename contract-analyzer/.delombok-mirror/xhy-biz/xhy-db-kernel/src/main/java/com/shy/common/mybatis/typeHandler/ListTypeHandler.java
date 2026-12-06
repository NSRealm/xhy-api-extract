package com.shy.common.mybatis.typeHandler;

import com.shy.common.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @author lxl
 * @Description mybatis 数组类型处理器 配合注解 @see com.shy.common.mybatis.annotation.JavaType 使用
 * @createTime 2023年08月17日 10:31:00
 */
public class ListTypeHandler extends BaseTypeHandler<List<?>> {
    private final Class<?> tClass;

    public ListTypeHandler(Class<?> tClass) {
        this.tClass = tClass;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<?> jsonNode, JdbcType jdbcType) throws SQLException {
        ps.setString(i, jsonNode != null ? JsonUtils.objectToJson(jsonNode) : null);
    }

    @Override
    public List<?> getNullableResult(ResultSet rs, String colName) {
        try {
            return read(rs.getString(colName));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public List<?> getNullableResult(ResultSet rs, int colIndex) {
        try {
            return read(rs.getString(colIndex));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public List<?> getNullableResult(CallableStatement cs, int i) {
        try {
            return read(cs.getString(i));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    private List<?> read(String json) {
        try {
            if (StringUtils.isBlank(json)) {
                return null;
            }
            return JsonUtils.jsonToList(json, tClass);
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }
}
