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
 * @Description mybatis 数组类型处理器
 * @createTime 2023年08月17日 10:31:00
 */
public class EntityTypeHandler extends BaseTypeHandler<Object> {
    private final Class<?> tClass;

    public EntityTypeHandler(Class<?> tClass) {
        this.tClass = tClass;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object jsonNode, JdbcType jdbcType) throws SQLException {
        ps.setString(i, jsonNode != null ? JsonUtils.objectToJson(jsonNode) : null);
    }

    @Override
    public Object getNullableResult(ResultSet rs, String colName) {
        try {
            return read(rs.getString(colName));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public Object getNullableResult(ResultSet rs, int colIndex) {
        try {
            return read(rs.getString(colIndex));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public Object getNullableResult(CallableStatement cs, int i) {
        try {
            return read(cs.getString(i));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    private Object read(String json) {
        try {
            if (StringUtils.isBlank(json)) {
                return null;
            }
            return JsonUtils.jsonToPojo(json, tClass);
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }
}
