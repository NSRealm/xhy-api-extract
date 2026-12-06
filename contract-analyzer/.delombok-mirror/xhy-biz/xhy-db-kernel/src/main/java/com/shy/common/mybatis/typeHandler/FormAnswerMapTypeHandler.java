package com.shy.common.mybatis.typeHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.bo.FormAnswerItem;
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
 * @Description mybatis 动态表单答案处理器
 * @createTime 2023年08月17日 10:31:00
 */
public class FormAnswerMapTypeHandler extends BaseTypeHandler<Map<String, List<FormAnswerItem>>> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Map<String, List<FormAnswerItem>> jsonNode, JdbcType jdbcType) throws SQLException {
        ps.setString(i, jsonNode != null ? JsonUtils.objectToJson(jsonNode) : null);
    }

    @Override
    public Map<String, List<FormAnswerItem>> getNullableResult(ResultSet rs, String colName) {
        try {
            return read(rs.getString(colName));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public Map<String, List<FormAnswerItem>> getNullableResult(ResultSet rs, int colIndex) {
        try {
            return read(rs.getString(colIndex));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    @Override
    public Map<String, List<FormAnswerItem>> getNullableResult(CallableStatement cs, int i) {
        try {
            return read(cs.getString(i));
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }

    public Map<String, List<FormAnswerItem>> read(String json) {
        try {
            if (StringUtils.isBlank(json)) {
                return null;
            }
            JSONObject jsonObject = JSON.parseObject(json);
            Set<Map.Entry<String, Object>> entrySet = jsonObject.entrySet();
            Map<String, List<FormAnswerItem>> map = new HashMap<>(16);
            for (Map.Entry<String, Object> entry : entrySet) {
                map.put(entry.getKey(), entry.getValue() == null ? null : JsonUtils.jsonToList(entry.getValue().toString(), FormAnswerItem.class));
            }
            return map;
        } catch (final java.lang.Throwable $ex) {
            throw lombok.Lombok.sneakyThrow($ex);
        }
    }
}
