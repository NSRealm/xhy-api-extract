package com.info.proofread;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.info.entity.vo.ArticleProofreadItemVo;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 只取出定位和采纳需要的字段。htmlVal 不进入结果。
 */
public final class FounderResultParser {

    private FounderResultParser() {
    }

    public static List<ArticleProofreadItemVo> itemsOf(JSONObject data) {
        List<ArticleProofreadItemVo> items = new ArrayList<>();
        if (data == null) {
            return items;
        }
        JSONArray detail = data.getJSONArray("detail");
        if (detail == null) {
            return items;
        }
        for (int i = 0; i < detail.size(); i++) {
            ArticleProofreadItemVo item = toItem(detail.getJSONObject(i));
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    public static Integer charCountOf(JSONObject data) {
        if (data == null) {
            return null;
        }
        Integer count = readInt(data.get("charCount"));
        if (count != null) {
            return count;
        }
        JSONObject report = data.getJSONObject("report");
        return report == null ? null : readInt(report.get("charCount"));
    }

    public static boolean failedState(JSONObject data) {
        if (data == null) {
            return false;
        }
        return isFailCode(data.getString("jobState")) || isFailCode(data.getString("status"));
    }

    public static String messageOf(JSONObject data, String fallback) {
        if (data == null) {
            return fallback;
        }
        String message = data.getString("jobStateMessage");
        if (StringUtils.isBlank(message)) {
            message = data.getString("message");
        }
        return StringUtils.isBlank(message) ? fallback : message;
    }

    private static ArticleProofreadItemVo toItem(JSONObject row) {
        if (row == null || StringUtils.isBlank(row.getString("content"))) {
            return null;
        }
        ArticleProofreadItemVo item = new ArticleProofreadItemVo();
        item.setContent(row.getString("content"));
        item.setSuggestion(row.getString("lookup"));
        Object context = row.get("detail");
        if (context instanceof String) {
            item.setContext((String) context);
        }
        item.setOperate(readOperate(row.get("operate")));
        item.setInspectType(row.getString("inspectType"));
        item.setErrorCategory(row.getString("errorCategory"));
        item.setParagraphIndex(row.getString("paragraphIndex"));
        item.setOffset(row.getString("offset"));
        return item;
    }

    private static int readOperate(Object value) {
        Integer operate = readInt(value);
        return operate == null ? 0 : operate;
    }

    private static Integer readInt(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.length() == 0) {
            return null;
        }
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static boolean isFailCode(String code) {
        return "-1".equals(code) || "22".equals(code);
    }
}
