package com.shy.common.util;

import com.shy.common.dto.AutoCalcAggResult;
import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 自动计算字段（{@code paramType=autoCalc}）公式：语法校验与求值。
 * <p>
 * 文法：
 * <ul>
 *   <li>{@code [fieldId]} — 当前 record 下该统计字段的值</li>
 *   <li>{@code sum([fieldId])} / {@code avg([fieldId])} / {@code max([fieldId])} / {@code min([fieldId])} — 全表聚合</li>
 *   <li>数字、{@code + - * /} 与括号</li>
 * </ul>
 */
public final class AutoCalcFormulaUtil {

    private static final Pattern AGG_REF = Pattern.compile("(sum|avg|max|min)\\(\\[(\\d+)\\]\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern FIELD_REF = Pattern.compile("\\[(\\d+)\\]");
    private static final int DIV_SCALE = 12;
    private static final int RESULT_SCALE = 2;

    private AutoCalcFormulaUtil() {
    }

    /**
     * 提取公式中引用的统计字段 fieldId（去重、保序）。
     */
    public static Set<Long> extractFieldIds(String formula) {
        if (StringUtils.isBlank(formula)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new LinkedHashSet<>();
        Matcher aggMatcher = AGG_REF.matcher(formula);
        while (aggMatcher.find()) {
            ids.add(Long.parseLong(aggMatcher.group(2)));
        }
        Matcher refMatcher = FIELD_REF.matcher(formula);
        while (refMatcher.find()) {
            ids.add(Long.parseLong(refMatcher.group(1)));
        }
        return ids;
    }

    /**
     * 校验公式语法及 fieldId 白名单。
     */
    public static void validateFormula(String formula, Set<Long> allowedFieldIds) {
        if (StringUtils.isBlank(formula)) {
            throw new BizException("请填写自动计算公式");
        }
        Set<Long> refs = extractFieldIds(formula);
        if (refs.isEmpty()) {
            throw new BizException("计算公式须包含至少一个 [fieldId] 占位符");
        }
        Set<Long> allowed = allowedFieldIds == null ? Collections.emptySet() : allowedFieldIds;
        for (Long refId : refs) {
            if (!allowed.contains(refId)) {
                throw new BizException("字段 " + refId + " 不存在或不是可引用的统计字段");
            }
        }
        Map<Long, BigDecimal> dummyValues = new HashMap<>();
        Map<Long, AutoCalcAggResult> dummyAggs = new HashMap<>();
        for (Long id : refs) {
            dummyValues.put(id, BigDecimal.ONE);
            dummyAggs.put(id, new AutoCalcAggResult(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        }
        evaluate(formula, dummyValues, dummyAggs);
    }

    /**
     * 计算表达式结果。
     */
    public static BigDecimal evaluate(String formula, Map<Long, BigDecimal> values, Map<Long, AutoCalcAggResult> aggs) {
        if (StringUtils.isBlank(formula)) {
            return BigDecimal.ZERO;
        }
        Map<Long, BigDecimal> fieldValues = values == null ? Collections.emptyMap() : values;
        Map<Long, AutoCalcAggResult> aggMap = aggs == null ? Collections.emptyMap() : aggs;
        String s = normalizeWhitespace(formula);
        EvalParser parser = new EvalParser(s, fieldValues, aggMap);
        BigDecimal result = parser.parseExpression();
        if (parser.pos != s.length()) {
            throw new BizException("自动计算公式解析异常：存在多余字符");
        }
        return result.setScale(RESULT_SCALE, RoundingMode.HALF_UP);
    }

    public static String normalizeWhitespace(String formula) {
        return StatFormulaUtil.normalizeWhitespace(formula);
    }

    private enum AggFn {
        SUM, AVG, MAX, MIN
    }

    private static final class EvalParser {
        private final String s;
        private int pos;
        private final Map<Long, BigDecimal> values;
        private final Map<Long, AutoCalcAggResult> aggs;

        EvalParser(String s, Map<Long, BigDecimal> values, Map<Long, AutoCalcAggResult> aggs) {
            this.s = s;
            this.values = values;
            this.aggs = aggs;
        }

        BigDecimal parseExpression() {
            BigDecimal left = parseTerm();
            while (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                char op = s.charAt(pos++);
                BigDecimal right = parseTerm();
                left = op == '+' ? left.add(right) : left.subtract(right);
            }
            return left;
        }

        BigDecimal parseTerm() {
            BigDecimal left = parseFactor();
            while (pos < s.length() && (s.charAt(pos) == '*' || s.charAt(pos) == '/')) {
                char op = s.charAt(pos++);
                BigDecimal right = parseFactor();
                if (op == '*') {
                    left = left.multiply(right);
                } else if (right.compareTo(BigDecimal.ZERO) == 0) {
                    left = BigDecimal.ZERO;
                } else {
                    left = left.divide(right, DIV_SCALE, RoundingMode.HALF_UP);
                }
            }
            return left;
        }

        BigDecimal parseFactor() {
            if (pos < s.length() && s.charAt(pos) == '+') {
                pos++;
            }
            if (pos < s.length() && s.charAt(pos) == '-') {
                pos++;
                return parseFactor().negate();
            }
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                BigDecimal inner = parseExpression();
                expect(')');
                return inner;
            }
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                return parseLiteralNumber();
            }
            if (pos < s.length() && Character.isLetter(s.charAt(pos))) {
                String word = readWord();
                AggFn fn = parseAggFn(word);
                if (fn == null) {
                    throw new BizException("自动计算公式仅支持 sum、avg、max、min 聚合函数与 [fieldId] 占位符");
                }
                expect('(');
                expect('[');
                Long fieldId = readFieldId();
                expect(']');
                expect(')');
                return aggValue(fn, fieldId);
            }
            if (pos < s.length() && s.charAt(pos) == '[') {
                pos++;
                Long fieldId = readFieldId();
                expect(']');
                return nz(values.get(fieldId));
            }
            throw new BizException("自动计算公式：无法解析的因子");
        }

        AggFn parseAggFn(String word) {
            if (word == null) {
                return null;
            }
            switch (word.toLowerCase()) {
                case "sum":
                    return AggFn.SUM;
                case "avg":
                    return AggFn.AVG;
                case "max":
                    return AggFn.MAX;
                case "min":
                    return AggFn.MIN;
                default:
                    return null;
            }
        }

        BigDecimal aggValue(AggFn fn, Long fieldId) {
            AutoCalcAggResult agg = aggs.get(fieldId);
            if (agg == null) {
                return BigDecimal.ZERO;
            }
            switch (fn) {
                case SUM:
                    return nz(agg.getSum());
                case AVG:
                    return nz(agg.getAvg());
                case MAX:
                    return nz(agg.getMax());
                case MIN:
                    return nz(agg.getMin());
                default:
                    return BigDecimal.ZERO;
            }
        }

        Long readFieldId() {
            int start = pos;
            while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                pos++;
            }
            if (start == pos) {
                throw new BizException("自动计算公式：[fieldId] 格式错误");
            }
            return Long.parseLong(s.substring(start, pos));
        }

        void expect(char ch) {
            if (pos >= s.length() || s.charAt(pos) != ch) {
                throw new BizException("自动计算公式格式错误");
            }
            pos++;
        }

        String readWord() {
            int start = pos;
            while (pos < s.length() && Character.isLetter(s.charAt(pos))) {
                pos++;
            }
            return s.substring(start, pos);
        }

        BigDecimal parseLiteralNumber() {
            int start = pos;
            if (pos < s.length() && s.charAt(pos) == '.') {
                pos++;
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("自动计算公式：数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            } else {
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("自动计算公式：数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
                if (pos < s.length() && s.charAt(pos) == '.') {
                    pos++;
                    while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                        pos++;
                    }
                }
            }
            try {
                return new BigDecimal(s.substring(start, pos));
            } catch (NumberFormatException ex) {
                throw new BizException("自动计算公式：数字格式错误");
            }
        }

        private static BigDecimal nz(BigDecimal value) {
            return value == null ? BigDecimal.ZERO : value;
        }
    }
}
