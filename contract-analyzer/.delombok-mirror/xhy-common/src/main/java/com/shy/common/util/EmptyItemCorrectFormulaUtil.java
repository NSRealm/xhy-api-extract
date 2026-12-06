package com.shy.common.util;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldBzTypeEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 专家评审空项修正公式：变量 [currentScore]、[emptyScore]
 */
public final class EmptyItemCorrectFormulaUtil {

    private static final Pattern CURRENT_SCORE = Pattern.compile("\\[currentScore\\]");
    private static final Pattern EMPTY_SCORE = Pattern.compile("\\[emptyScore\\]");
    private static final int RESULT_SCALE = 2;

    private EmptyItemCorrectFormulaUtil() {
    }

    public static BigDecimal calcEmptyParts(List<FormPageBo> pages) {
        if (pages == null || pages.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<FormFieldBo> allFields = flattenFields(pages);
        BigDecimal empty = BigDecimal.ZERO;
        for (FormFieldBo field : allFields) {
            if (!FormFieldBzTypeEnum.SCORE.getCode().equals(field.getBzType())) {
                continue;
            }
            if (!isScoreFieldFilled(field)) {
                empty = empty.add(BigDecimal.valueOf(calcFieldEmptyScore(field)));
            }
        }
        return empty;
    }

    /**
     * 获取所有未填写的分值字段的标签列表，用于提示用户
     */
    public static List<String> getEmptyScoreFieldLabels(List<FormPageBo> pages) {
        if (pages == null || pages.isEmpty()) {
            return Collections.emptyList();
        }
        List<FormFieldBo> allFields = flattenFields(pages);
        List<String> labels = new ArrayList<>();
        for (FormFieldBo field : allFields) {
            if (!FormFieldBzTypeEnum.SCORE.getCode().equals(field.getBzType())) {
                continue;
            }
            if (!isScoreFieldFilled(field)) {
                String label = StringUtils.isNotBlank(field.getFieldName())
                        ? field.getFieldName()
                        : "未知字段(id=" + field.getId() + ")";
                labels.add(label);
            }
        }
        return labels;
    }

    private static List<FormFieldBo> flattenFields(List<FormPageBo> pages) {
        return pages.stream().flatMap(e -> e.getPageFieldAnswers().stream())
                .flatMap(e -> e.getFields().stream())
                .collect(Collectors.toList());
    }

    private static double calcFieldEmptyScore(FormFieldBo field) {
        double rawEmptyScore;
        if (FormFieldTypeEnum.hasOption(field.getParamType())) {
            if (field.getOption() == null) {
                field.setOption(new ArrayList<>(0));
            }
            rawEmptyScore = field.getOption().stream()
                    .map(FormOption::getV)
                    .max(Double::compareTo)
                    .orElse(0D);
        } else if (field.getFormParamLimit() != null && field.getFormParamLimit().getMaxLimitLength() != null) {
            rawEmptyScore = field.getFormParamLimit().getMaxLimitLength();
        } else {
            return 0D;
        }
        // 与 getScoreFromAnswers 中的 Math.min(itemScore, e.scoreLimitToCompare()) 保持一致，
        // 空项分也不能超过该字段的 scoreLimit 上限
        return Math.min(rawEmptyScore, field.scoreLimitToCompare());
    }

    private static boolean isScoreFieldFilled(FormFieldBo field) {
        if (FormFieldTypeEnum.INPUT_MORE.getCode().equals(field.getParamType())) {
            if (field.getAnswerItems() == null) {
                return false;
            }
            return field.getAnswerItems().stream()
                    .filter(Objects::nonNull)
                    .anyMatch(item -> StringUtils.isNotBlank(item.getOtherOption()) && CommonUtil.isNotBlank(item.getOtherOption()));
        }
        if (FormFieldTypeEnum.hasOption(field.getParamType())) {
            if (field.getAnswerItems() == null) {
                return false;
            }
            return field.getAnswerItems().stream()
                    .anyMatch(item -> item != null && CommonUtil.isNotBlank(item.getAnswer()));
        }
        if (field.getAnswerItems() == null) {
            return false;
        }
        return field.getAnswerItems().stream()
                .filter(Objects::nonNull)
                .anyMatch(item -> CommonUtil.isNotBlank(item.getAnswer()));
    }


    public static void validateFormula(String formula) {
        if (StringUtils.isBlank(formula)) {
            throw new BizException("请填写空项修正公式");
        }
        if (!CURRENT_SCORE.matcher(formula).find() && !EMPTY_SCORE.matcher(formula).find()) {
            throw new BizException("修正公式须包含 [currentScore] 或 [emptyScore]");
        }
        validateArithmeticExpression(substituteScores(formula, BigDecimal.ONE, BigDecimal.ONE));
    }

    public static BigDecimal evaluate(String formula, BigDecimal currentScore, BigDecimal emptyScore) {
        if (StringUtils.isBlank(formula)) {
            return currentScore;
        }
        BigDecimal current = currentScore == null ? BigDecimal.ZERO : currentScore;
        BigDecimal empty = emptyScore == null ? BigDecimal.ZERO : emptyScore;
        String expr = substituteScores(formula, current, empty);
        BigDecimal result = evaluateArithmeticExpression(expr);
        return result.setScale(RESULT_SCALE, RoundingMode.HALF_UP);
    }

    private static String substituteScores(String formula, BigDecimal currentScore, BigDecimal emptyScore) {
        String s = formula;
        s = replaceAll(CURRENT_SCORE, s, toPlainNumber(currentScore));
        s = replaceAll(EMPTY_SCORE, s, toPlainNumber(emptyScore));
        return StatFormulaUtil.normalizeWhitespace(s);
    }

    private static String replaceAll(Pattern pattern, String input, String replacement) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String toPlainNumber(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private static void validateArithmeticExpression(String expression) {
        String s = StatFormulaUtil.normalizeWhitespace(expression);
        SyntaxParser parser = new SyntaxParser(s);
        parser.parseExpression();
        if (parser.pos != s.length()) {
            throw new BizException("修正公式仅支持 [currentScore]、[emptyScore]、数字与 + - * / 及括号");
        }
    }

    private static BigDecimal evaluateArithmeticExpression(String expression) {
        String s = StatFormulaUtil.normalizeWhitespace(expression);
        EvalParser parser = new EvalParser(s);
        BigDecimal result = parser.parseExpression();
        if (parser.pos != s.length()) {
            throw new BizException("空项修正公式解析异常");
        }
        return result;
    }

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
                    throw new BizException("修正公式括号未闭合");
                }
                pos++;
                return;
            }
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                parseNumber();
                return;
            }
            throw new BizException("修正公式仅支持 [currentScore]、[emptyScore]、数字与 + - * / 及括号");
        }

        void parseNumber() {
            int start = pos;
            if (pos < s.length() && s.charAt(pos) == '.') {
                pos++;
                if (pos >= s.length() || !Character.isDigit(s.charAt(pos))) {
                    throw new BizException("修正公式数字格式错误");
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            } else {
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
            if (start == pos) {
                throw new BizException("修正公式数字格式错误");
            }
        }
    }

    private static final class EvalParser {
        private final String s;
        private int pos;

        EvalParser(String s) {
            this.s = s;
        }

        BigDecimal parseExpression() {
            BigDecimal value = parseTerm();
            while (pos < s.length()) {
                char op = s.charAt(pos);
                if (op == '+') {
                    pos++;
                    value = value.add(parseTerm());
                } else if (op == '-') {
                    pos++;
                    value = value.subtract(parseTerm());
                } else {
                    break;
                }
            }
            return value;
        }

        BigDecimal parseTerm() {
            BigDecimal value = parseFactor();
            while (pos < s.length()) {
                char op = s.charAt(pos);
                if (op == '*') {
                    pos++;
                    value = value.multiply(parseFactor());
                } else if (op == '/') {
                    pos++;
                    BigDecimal divisor = parseFactor();
                    if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                        throw new BizException("修正公式除数不能为0");
                    }
                    value = value.divide(divisor, 12, RoundingMode.HALF_UP);
                } else {
                    break;
                }
            }
            return value;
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
                BigDecimal value = parseExpression();
                if (pos >= s.length() || s.charAt(pos) != ')') {
                    throw new BizException("修正公式括号未闭合");
                }
                pos++;
                return value;
            }
            return parseNumber();
        }

        BigDecimal parseNumber() {
            int start = pos;
            if (pos < s.length() && s.charAt(pos) == '.') {
                pos++;
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            } else {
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
            if (start == pos) {
                throw new BizException("修正公式数字格式错误");
            }
            return new BigDecimal(s.substring(start, pos));
        }
    }
}
