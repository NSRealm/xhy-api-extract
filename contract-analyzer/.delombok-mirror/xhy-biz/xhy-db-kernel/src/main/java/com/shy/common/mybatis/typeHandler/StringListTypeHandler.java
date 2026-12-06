package com.shy.common.mybatis.typeHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lxl
 * @Description mybatis json类型处理器
 * @createTime 2023年08月17日 10:31:00
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> jsonNode, JdbcType jdbcType) throws SQLException {
        ps.setString(i, jsonNode != null ? JsonUtils.objectToJson(jsonNode) : null);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String colName) {
        try {
            return read(rs.getString(colName));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int colIndex) {
        try {
            return read(rs.getString(colIndex));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int i) {
        try {
            return read(cs.getString(i));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    private List<String> read(String json) {
        return JsonUtils.jsonToList(json, String.class);
    }
}
