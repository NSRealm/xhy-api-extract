package com.shy.common.util;

import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 统计字段（{@code paramType=statistics}）公式：语法校验与求值。
 * <p>
 * {@code [fieldId]} 引用同一级的数字输入框或其它自动计算；{@code sum([fieldId])} / {@code avg([fieldId])}
 * 只用于父表单汇总子表单里的自动计算。只有占位符和四则运算的旧公式，求值与扩展前一致。
 */
public final class StatFormulaUtil {

    private static final Pattern FIELD_REF = Pattern.compile("\\[(\\d+)\\]");
    private static final Pattern AGG_REF = Pattern.compile("(sum|avg)\\(\\[(\\d+)\\]\\)");
    private static final int DIV_SCALE = 12;
    private static final int RESULT_SCALE = 2;

    private StatFormulaUtil() {
    }

    /**
     * 提取公式中引用的 fieldId（去重、保序）。
     */
    public static Set<Long> extractFieldIds(String formula) {
        if (StringUtils.isBlank(formula)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new LinkedHashSet<>();
        Matcher matcher = FIELD_REF.matcher(formula);
        while (matcher.find()) {
            ids.add(Long.parseLong(matcher.group(1)));
        }
        return ids;
    }

    /**
     * 去掉 sum/avg 之后剩下的裸 {@code [fieldId]}（去重、保序）。环检测只用这一层引用。
     */
    public static Set<Long> extractBareFieldIds(String formula) {
        if (StringUtils.isBlank(formula)) {
            return Collections.emptySet();
        }
        String stripped = AGG_REF.matcher(normalizeWhitespace(formula)).replaceAll("0");
        return extractFieldIds(stripped);
    }

    /**
     * sum/avg 括号里的 fieldId（去重、保序）。
     */
    public static Set<Long> extractAggFieldIds(String formula) {
        if (StringUtils.isBlank(formula)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new LinkedHashSet<>();
        Matcher matcher = AGG_REF.matcher(normalizeWhitespace(formula));
        while (matcher.find()) {
            ids.add(Long.parseLong(matcher.group(2)));
        }
        return ids;
    }

    /**
     * 校验公式语法。{@code bareAllowedIds} 是同一级可裸写的字段；{@code aggAllowedIds} 是只能写 sum/avg 的子表单自动计算。
     */
    public static void validateFormula(String formula, Set<Long> bareAllowedIds, Set<Long> aggAllowedIds) {
        if (StringUtils.isBlank(formula)) {
            throw new BizException("请填写统计计算公式");
        }
        String normalized = normalizeWhitespace(formula);
        Set<Long> bareRefs = extractBareFieldIds(normalized);
        Set<Long> aggRefs = extractAggFieldIds(normalized);
        if (bareRefs.isEmpty() && aggRefs.isEmpty()) {
            throw new BizException("计算公式须包含至少一个字段占位符，格式为 [fieldId]");
        }
        Set<Long> bareAllowed = bareAllowedIds == null ? Collections.emptySet() : bareAllowedIds;
        Set<Long> aggAllowed = aggAllowedIds == null ? Collections.emptySet() : aggAllowedIds;
        for (Long refId : bareRefs) {
            if (!bareAllowed.contains(refId) || aggAllowed.contains(refId)) {
                throw new BizException("只能对该字段做汇总或平均数");
            }
        }
        for (Long refId : aggRefs) {
            if (!aggAllowed.contains(refId)) {
                throw new BizException("只能对该字段做汇总或平均数");
            }
        }
        String arithmetic = AGG_REF.matcher(normalized).replaceAll("1");
        validateArithmeticExpression(substituteFieldRefs(arithmetic, id -> "1"));
    }

    /**
     * 按当前字段值求值；未填写的引用字段视为 0。没有 sum/avg 时与原来相同。
     */
    public static BigDecimal evaluate(String formula, Map<Long, BigDecimal> fieldValues) {
        return evaluate(formula, fieldValues, null, null);
    }

    /**
     * 求值。{@code sumByFieldId} / {@code avgByFieldId} 已是当前 record 下各子表单字段的汇总和平均数；缺省按 0。
     */
    public static BigDecimal evaluate(String formula, Map<Long, BigDecimal> fieldValues,
                                      Map<Long, BigDecimal> sumByFieldId, Map<Long, BigDecimal> avgByFieldId) {
        if (StringUtils.isBlank(formula)) {
            return BigDecimal.ZERO;
        }
        Map<Long, BigDecimal> values = fieldValues == null ? Collections.emptyMap() : fieldValues;
        Map<Long, BigDecimal> sums = sumByFieldId == null ? Collections.emptyMap() : sumByFieldId;
        Map<Long, BigDecimal> avgs = avgByFieldId == null ? Collections.emptyMap() : avgByFieldId;
        String withAgg = replaceAggRefs(normalizeWhitespace(formula), sums, avgs);
        String expr = substituteFieldRefs(withAgg, id -> toPlainNumber(values.getOrDefault(id, BigDecimal.ZERO)));
        BigDecimal result = evaluateArithmeticExpression(expr);
        return result.setScale(RESULT_SCALE, RoundingMode.HALF_UP);
    }

    private static String replaceAggRefs(String formula, Map<Long, BigDecimal> sums, Map<Long, BigDecimal> avgs) {
        Matcher matcher = AGG_REF.matcher(formula);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            Long fieldId = Long.parseLong(matcher.group(2));
            BigDecimal value = "avg".equals(matcher.group(1))
                    ? avgs.getOrDefault(fieldId, BigDecimal.ZERO)
                    : sums.getOrDefault(fieldId, BigDecimal.ZERO);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(toPlainNumber(value)));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String substituteFieldRefs(String formula, Function<Long, String> replacer) {
        Matcher matcher = FIELD_REF.matcher(formula);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            Long fieldId = Long.parseLong(matcher.group(1));
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacer.apply(fieldId)));
        }
        matcher.appendTail(sb);
        return normalizeWhitespace(sb.toString());
    }

    private static String toPlainNumber(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    public static String normalizeWhitespace(String formula) {
        if (formula == null) {
            return "";
        }
        return formula.replaceAll("\\s+", "");
    }

    private static void validateArithmeticExpression(String expression) {
        String s = normalizeWhitespace(expression);
        SyntaxParser parser = new SyntaxParser(s);
        parser.parseExpression();
        if (parser.pos != s.length()) {
            throw new BizException("计算公式仅支持 [fieldId]、sum([fieldId])、avg([fieldId])、数字与 + - * / 及括号，请删除多余字符");
        }
    }

    private static BigDecimal evaluateArithmeticExpression(String expression) {
        String s = normalizeWhitespace(expression);
        EvalParser parser = new EvalParser(s);
        BigDecimal result = parser.parseExpression();
        if (parser.pos != s.length()) {
            throw new BizException("统计计算公式解析异常：存在多余字符");
        }
        return result;
    }

    /** 仅语法结构校验。 */
    private static final class SyntaxParser {
        private final String s;
        private int pos;

        SyntaxParser(String s) {
            this.s = s;
        }

        void parseExpression() {
            parseTerm();
            while (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                pos++;
                parseTerm();
            }
        }

        void parseTerm() {
            parseFactor();
            while (pos < s.length() && (s.charAt(pos) == '*' || s.charAt(pos) == '/')) {
                pos++;
                parseFactor();
            }
        }

        void parseFactor() {
            if (pos < s.length() && s.charAt(pos) == '+') {
                pos++;
            }
            if (pos < s.length() && s.charAt(pos) == '-') {
                pos++;
                parseFactor();
                return;
            }
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                parseExpression();
                if (pos >= s.length() || s.charAt(pos) != ')') {
                    throw new BizException("计算公式括号未闭合");
                }
                pos++;
                return;
            }
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                parseNumber();
                return;
            }
            throw new BizException("计算公式仅支持 [fieldId]、sum([fieldId])、avg([fieldId])、数字与 + - * / 及括号");
        }

        void parseNumber() {
            int start = pos;
            if (pos < s.length() && s.charAt(pos) == '.') {
                pos++;
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("计算公式数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            } else {
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("计算公式数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
                if (pos < s.length() && s.charAt(pos) == '.') {
                    do {
                        pos++;
                    } while (pos < s.length() && Character.isDigit(s.charAt(pos)));
                }
            }
            if (start == pos) {
                throw new BizException("计算公式数字格式错误");
            }
        }
    }

    /** 求值解析器。 */
    private static final class EvalParser {
        private final String s;
        private int pos;

        EvalParser(String s) {
            this.s = s;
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
                if (pos >= s.length() || s.charAt(pos) != ')') {
                    throw new BizException("统计计算公式：括号未闭合");
                }
                pos++;
                return inner;
            }
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                return parseLiteralNumber();
            }
            throw new BizException("统计计算公式：无法解析的因子");
        }

        BigDecimal parseLiteralNumber() {
            int start = pos;
            if (pos < s.length() && s.charAt(pos) == '.') {
                pos++;
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("统计计算公式：数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            } else {
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("统计计算公式：数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
                if (pos < s.length() && s.charAt(pos) == '.') {
                    do {
                        pos++;
                    } while (pos < s.length() && Character.isDigit(s.charAt(pos)));
                }
            }
            try {
                return new BigDecimal(s.substring(start, pos));
            } catch (NumberFormatException ex) {
                throw new BizException("统计计算公式：数字格式错误");
            }
        }
    }
}
