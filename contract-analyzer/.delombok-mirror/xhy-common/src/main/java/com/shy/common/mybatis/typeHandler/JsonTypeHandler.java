package com.shy.common.mybatis.typeHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author lxl
 * @Description mybatis json类型处理器
 * @createTime 2023年08月17日 10:31:00
 */
public class JsonTypeHandler extends BaseTypeHandler<JSONObject> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, JSONObject jsonNode, JdbcType jdbcType) throws SQLException {
        ps.setString(i, jsonNode != null ? jsonNode.toString() : null);
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, String colName) {
        try {
            return read(rs.getString(colName));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, int colIndex) {
        try {
            return read(rs.getString(colIndex));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public JSONObject getNullableResult(CallableStatement cs, int i) {
        try {
            return read(cs.getString(i));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    private JSONObject read(String json) {
        try {
            return json != null ? JSON.parseObject(json) : null;
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }
}
