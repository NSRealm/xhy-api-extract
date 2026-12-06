package com.shy.db.vo;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.CommonUtil;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description 批量添加题目vo
 */
public class BatchAddQuestionVo implements TenantShIdBody {
    @NotNull
    private Integer shId;
    /**
     * 题库ID
     */
    @NotNull
    private Integer questionnaireId;
    /**
     * 题目类型
     */
    @NotNull
    private Integer questionType;
    /**
     * 题目内容
     */
    @NotNull
    private String content;
    /**
     * 题号分隔符
     */
    @NotNull
    private String indexSplitStr;
    /**
     * 判断题：正确的符号
     */
    private String rightChar;
    /**
     * 判断题：错误的符号
     */
    private String wrongChar;
    /**
     * 选项分隔符
     */
    private String optionSplitStr;
    /**
     * 答案格式
     */
    private String answerStyle;
    /**
     * 题目总数
     */
    private Integer questionCount;
    // 答案格式是否是纯字母
    private boolean answerStyleIsLetter = false;
    //选项最少数量
    private Integer optionCount;

    public boolean getAnswerStyleIsLetter() {
        if (CommonUtil.isNotBlank(answerStyle)) {
            //如果answerStyle包含类似（）的符号，则将空格全部清除，否则前后保留一个空格
            String answer = getRealAnswer(answerStyle);
            if (CommonUtil.trimAll(answerStyle).equalsIgnoreCase(answer)) {
                answerStyleIsLetter = true;
            }
        }
        return answerStyleIsLetter;
    }

    public String answerStyleUsed() {
        //答案格式如果包含.则将其转义
        answerStyle = answerStyle.replace(".", "\\.");
        if (this.getAnswerStyleIsLetter()) {
            return " " + CommonUtil.trimAll(answerStyle) + " ";
        } else {
            return CommonUtil.trimAll(answerStyle);
        }
    }

    //获取字符串中的全部字母
    public static String letters = "[a-hA-H]";
    Pattern letterPattern = Pattern.compile(letters + "+");

    public String getRealAnswer(String answer) {
        if (CommonUtil.isNotBlank(answer)) {
            Matcher matcher = letterPattern.matcher(answer);
            StringBuilder sb = new StringBuilder();
            while (matcher.find()) {
                sb.append(matcher.group());
            }
            return sb.toString();
        }
        return "";
    }

    private String specialDeal(String content) {
        //为避免中英文括号影响，将英文括号全部转换为中文括号进行处理
        return content.replaceAll("\\(", "（").replaceAll("\\)", "）");
    }

    public Map<String, List<Map<String, Object>>> checkQuestion(boolean needOptionIndex) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        String content = this.getContent();
        List<Map<String, Object>> resultList = new ArrayList<>();
        List<Map<String, Object>> errorList = new ArrayList<>();
        List<Map<String, Object>> questNoErrorList = new ArrayList<>();
        //题目的正则表达式
        String questionTitleRegex = "^" + this.getIndexSplitStr().replaceAll("\\d+", "\\\\d+");
        Pattern questionTitlePattern = Pattern.compile(questionTitleRegex, Pattern.CASE_INSENSITIVE);
        Pattern NumberPattern = Pattern.compile("\\d+", Pattern.CASE_INSENSITIVE);
        //选项的正则表达式
        String optionStartRegex = "^" + CommonUtil.trimAll(this.getOptionSplitStr().trim().replaceAll(letters + "+", letters + "+"));
        Pattern optionStartPattern = Pattern.compile(optionStartRegex, Pattern.CASE_INSENSITIVE);
        String optionRegex = CommonUtil.trimAll(this.getOptionSplitStr().trim().replace(".", "\\.").replaceAll(letters, letters));
        //单选题答案的正则表达式
        String answerRegex = specialDeal(this.answerStyleUsed()).replaceAll(letters + "+", letters + "+");
        Pattern answerPattern = Pattern.compile(answerRegex, Pattern.CASE_INSENSITIVE);
        if (CommonUtil.isNotBlank(content)) {
            String[] questionArr = content.split("\\n");
            int startQuestionNo = 0;
            int questCount = 0;
            for (int i = 0; i < questionArr.length; i++) {
                String questionNo = "";
                String question = questionArr[i];
                String options = "";
                String answer = "";
                //判断本题是否有多行
                boolean isTitle = true;
                for (int k = i + 1; k < questionArr.length; k++) {
                    String nextRow = questionArr[k];
                    Matcher questionTitleMatcher = questionTitlePattern.matcher(nextRow.trim());
                    //如果不是以标题和分隔符开头，则默认下一行不是新题目
                    if (!questionTitleMatcher.find()) {
                        //单选和多选，则判断是否是答案
                        if (this.getQuestionType() == 0 || this.getQuestionType() == 1) {
                            Matcher optionStartMatcher = optionStartPattern.matcher(nextRow.trim());
                            if (optionStartMatcher.find()) {
                                isTitle = false;
                                options += nextRow;
                            } else {
                                if (isTitle) {
                                    question += nextRow;
                                } else {
                                    options += nextRow;
                                }
                            }
                        } else {
                            if (isTitle) {
                                question += nextRow;
                            } else {
                                options += nextRow;
                            }
                        }
                        i++;
                    } else {
                        break;
                    }
                }
                //根据题目分隔符去除序号
                if (CommonUtil.isNotBlank(this.getIndexSplitStr())) {
                    Matcher questionTitleMatcher = questionTitlePattern.matcher(question);
                    if (!questionTitleMatcher.find()) {
                        throw new ValidateException("题目序号解析失败");
                    }
                    String questionNoStr = questionTitleMatcher.group();
                    //取数字为题目序号
                    Matcher questionNoMather = NumberPattern.matcher(questionNoStr);
                    if (!questionNoMather.find()) {
                        throw new ValidateException("题目序号解析失败");
                    }
                    questionNo = questionNoMather.group();
                    //检查序号连贯性，便于快速查找问题题目
                    if (startQuestionNo == 0) {
                        startQuestionNo = Integer.parseInt(questionNo);
                    } else {
                        if (startQuestionNo + questCount != Integer.parseInt(questionNo)) {
                            Map<String, Object> failPos = new HashMap<>();
                            failPos.put("posNo", questionNo);
                            questNoErrorList.add(failPos);
                            startQuestionNo = Integer.parseInt(questionNo);
                            questCount = 0;
                        }
                    }
                    questCount++;
                    question = question.replace(questionNoStr, "");
                }
                question = specialDeal(question);
                if (this.getQuestionType() == 3) {
                    //如果是判断题，判断题目答案是否正确
                    String newQuestion = CommonUtil.trimAll(question);
                    Boolean isRight = null;
                    String rightChar = specialDeal(CommonUtil.trimAll(this.getRightChar()));
                    String wrongChar = specialDeal(CommonUtil.trimAll(this.getWrongChar()));
                    if (newQuestion.contains(rightChar)) {
                        isRight = true;
                    } else if (newQuestion.contains(wrongChar)) {
                        isRight = false;
                    }
                    if (isRight == null) {
                        Map<String, Object> quesMap = new HashMap<>();
                        quesMap.put("questNo", questionNo);
                        quesMap.put("questTitle", question);
                        quesMap.put("errorMsg", "获取答案失败");
                        errorList.add(quesMap);
                    } else {
                        question = newQuestion.replace(rightChar, "").replace(wrongChar, "");
                        Map<String, Object> quesMap = new HashMap<>();
                        quesMap.put("questNo", questionNo);
                        quesMap.put("questTitle", question);
                        quesMap.put("answer", isRight ? "正确" : "错误");
                        resultList.add(quesMap);
                    }
                } else if (this.getQuestionType() == 1 || this.getQuestionType() == 0) {
                    //单选题
                    //获取答案
                    question = this.getAnswerStyleIsLetter() ? question : CommonUtil.trimAll(question);
                    Matcher answerMatcher = answerPattern.matcher(question);
                    int answerCount = 0;
                    while (answerMatcher.find()) {
                        String answerItem = answerMatcher.group();
                        if (this.getQuestionType() == 1 && getRealAnswer(answerItem).length() != 1) {
                            //单选题的答案长度应该为1
                            continue;
                        }
                        answer = answerItem;
                        answerCount++;
                    }
                    if (answerCount == 0) {
                        //到选项中也找一下
                        answerMatcher = answerPattern.matcher(options);
                        while (answerMatcher.find()) {
                            String answerItem = answerMatcher.group();
                            if (this.getQuestionType() == 1 && getRealAnswer(answerItem).length() != 1) {
                                //单选题的答案长度应该为1
                                continue;
                            }
                            answer = answerItem;
                            answerCount++;
                        }
                        if (answerCount == 1) {
                            //如果在选项中找到了答案，则将选项中的答案删除
                            options = options.replaceAll(answerRegex, "");
                        }
                    }
                    if (answerCount > 1) {
                        Map<String, Object> quesMap = new HashMap<>();
                        quesMap.put("questNo", questionNo);
                        quesMap.put("questTitle", question);
                        quesMap.put("errorMsg", "获取到多个答案，暂不支持此类题型");
                        errorList.add(quesMap);
                    } else if (answerCount == 0) {
                        Map<String, Object> quesMap = new HashMap<>();
                        quesMap.put("questNo", questionNo);
                        quesMap.put("questTitle", question);
                        quesMap.put("errorMsg", "获取答案失败");
                        errorList.add(quesMap);
                    } else {
                        //获取选项
                        String[] optionArr = CommonUtil.trimAll(options).split(optionRegex);
                        List<String> optionList = new ArrayList<>();
                        char optionNo = 'A';
                        for (String option : optionArr) {
                            if (CommonUtil.isNotBlank(option)) {
                                if (needOptionIndex) {
                                    optionList.add((optionNo) + "、" + option.trim());
                                } else {
                                    optionList.add(option.trim());
                                }
                                optionNo++;
                            }
                        }
                        if (!CommonUtil.trimAll(options).startsWith("a") && !CommonUtil.trimAll(options).startsWith("A")) {
                            Map<String, Object> quesMap = new HashMap<>();
                            quesMap.put("questNo", questionNo);
                            quesMap.put("questTitle", question);
                            quesMap.put("options", optionList);
                            quesMap.put("answer", this.getRealAnswer(answer));
                            quesMap.put("errorMsg", "获取选项异常：可能原因是选项和标题连在一起，没有换行，请检查");
                            errorList.add(quesMap);
                        }
                        if (optionList.size() < this.getOptionCount()) {
                            Map<String, Object> quesMap = new HashMap<>();
                            quesMap.put("questNo", questionNo);
                            quesMap.put("questTitle", question);
                            quesMap.put("options", optionList);
                            quesMap.put("answer", this.getRealAnswer(answer));
                            quesMap.put("errorMsg", "获取选项失败：可能原因是选项分隔符与输入的不一致，请检查");
                            errorList.add(quesMap);
                        } else {
                            Map<String, Object> quesMap = new HashMap<>();
                            quesMap.put("questNo", questionNo);
                            String answerStyle = this.getAnswerStyle().replaceAll(letters + "+", " ");
                            quesMap.put("questTitle", question.replaceAll(answer, answerStyle));
                            quesMap.put("answer", this.getRealAnswer(answer));
                            quesMap.put("options", optionList);
                            resultList.add(quesMap);
                        }
                    }
                }
            }
        }
        result.put("questList", resultList);
        result.put("errorList", errorList);
        result.put("questNoErrorList", questNoErrorList);
        return result;
    }

    public BatchAddQuestionVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 题库ID
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 题目类型
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 题目内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 题号分隔符
     */
    public String getIndexSplitStr() {
        return this.indexSplitStr;
    }

    /**
     * 判断题：正确的符号
     */
    public String getRightChar() {
        return this.rightChar;
    }

    /**
     * 判断题：错误的符号
     */
    public String getWrongChar() {
        return this.wrongChar;
    }

    /**
     * 选项分隔符
     */
    public String getOptionSplitStr() {
        return this.optionSplitStr;
    }

    /**
     * 答案格式
     */
    public String getAnswerStyle() {
        return this.answerStyle;
    }

    /**
     * 题目总数
     */
    public Integer getQuestionCount() {
        return this.questionCount;
    }

    public Integer getOptionCount() {
        return this.optionCount;
    }

    public Pattern getLetterPattern() {
        return this.letterPattern;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 题库ID
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 题目类型
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 题目内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 题号分隔符
     */
    public void setIndexSplitStr(final String indexSplitStr) {
        this.indexSplitStr = indexSplitStr;
    }

    /**
     * 判断题：正确的符号
     */
    public void setRightChar(final String rightChar) {
        this.rightChar = rightChar;
    }

    /**
     * 判断题：错误的符号
     */
    public void setWrongChar(final String wrongChar) {
        this.wrongChar = wrongChar;
    }

    /**
     * 选项分隔符
     */
    public void setOptionSplitStr(final String optionSplitStr) {
        this.optionSplitStr = optionSplitStr;
    }

    /**
     * 答案格式
     */
    public void setAnswerStyle(final String answerStyle) {
        this.answerStyle = answerStyle;
    }

    /**
     * 题目总数
     */
    public void setQuestionCount(final Integer questionCount) {
        this.questionCount = questionCount;
    }

    public void setAnswerStyleIsLetter(final boolean answerStyleIsLetter) {
        this.answerStyleIsLetter = answerStyleIsLetter;
    }

    public void setOptionCount(final Integer optionCount) {
        this.optionCount = optionCount;
    }

    public void setLetterPattern(final Pattern letterPattern) {
        this.letterPattern = letterPattern;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchAddQuestionVo)) return false;
        final BatchAddQuestionVo other = (BatchAddQuestionVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getAnswerStyleIsLetter() != other.getAnswerStyleIsLetter()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$questionCount = this.getQuestionCount();
        final Object other$questionCount = other.getQuestionCount();
        if (this$questionCount == null ? other$questionCount != null : !this$questionCount.equals(other$questionCount)) return false;
        final Object this$optionCount = this.getOptionCount();
        final Object other$optionCount = other.getOptionCount();
        if (this$optionCount == null ? other$optionCount != null : !this$optionCount.equals(other$optionCount)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$indexSplitStr = this.getIndexSplitStr();
        final Object other$indexSplitStr = other.getIndexSplitStr();
        if (this$indexSplitStr == null ? other$indexSplitStr != null : !this$indexSplitStr.equals(other$indexSplitStr)) return false;
        final Object this$rightChar = this.getRightChar();
        final Object other$rightChar = other.getRightChar();
        if (this$rightChar == null ? other$rightChar != null : !this$rightChar.equals(other$rightChar)) return false;
        final Object this$wrongChar = this.getWrongChar();
        final Object other$wrongChar = other.getWrongChar();
        if (this$wrongChar == null ? other$wrongChar != null : !this$wrongChar.equals(other$wrongChar)) return false;
        final Object this$optionSplitStr = this.getOptionSplitStr();
        final Object other$optionSplitStr = other.getOptionSplitStr();
        if (this$optionSplitStr == null ? other$optionSplitStr != null : !this$optionSplitStr.equals(other$optionSplitStr)) return false;
        final Object this$answerStyle = this.getAnswerStyle();
        final Object other$answerStyle = other.getAnswerStyle();
        if (this$answerStyle == null ? other$answerStyle != null : !this$answerStyle.equals(other$answerStyle)) return false;
        final Object this$letterPattern = this.getLetterPattern();
        final Object other$letterPattern = other.getLetterPattern();
        if (this$letterPattern == null ? other$letterPattern != null : !this$letterPattern.equals(other$letterPattern)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchAddQuestionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.getAnswerStyleIsLetter() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $questionCount = this.getQuestionCount();
        result = result * PRIME + ($questionCount == null ? 43 : $questionCount.hashCode());
        final Object $optionCount = this.getOptionCount();
        result = result * PRIME + ($optionCount == null ? 43 : $optionCount.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $indexSplitStr = this.getIndexSplitStr();
        result = result * PRIME + ($indexSplitStr == null ? 43 : $indexSplitStr.hashCode());
        final Object $rightChar = this.getRightChar();
        result = result * PRIME + ($rightChar == null ? 43 : $rightChar.hashCode());
        final Object $wrongChar = this.getWrongChar();
        result = result * PRIME + ($wrongChar == null ? 43 : $wrongChar.hashCode());
        final Object $optionSplitStr = this.getOptionSplitStr();
        result = result * PRIME + ($optionSplitStr == null ? 43 : $optionSplitStr.hashCode());
        final Object $answerStyle = this.getAnswerStyle();
        result = result * PRIME + ($answerStyle == null ? 43 : $answerStyle.hashCode());
        final Object $letterPattern = this.getLetterPattern();
        result = result * PRIME + ($letterPattern == null ? 43 : $letterPattern.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchAddQuestionVo(shId=" + this.getShId() + ", questionnaireId=" + this.getQuestionnaireId() + ", questionType=" + this.getQuestionType() + ", content=" + this.getContent() + ", indexSplitStr=" + this.getIndexSplitStr() + ", rightChar=" + this.getRightChar() + ", wrongChar=" + this.getWrongChar() + ", optionSplitStr=" + this.getOptionSplitStr() + ", answerStyle=" + this.getAnswerStyle() + ", questionCount=" + this.getQuestionCount() + ", answerStyleIsLetter=" + this.getAnswerStyleIsLetter() + ", optionCount=" + this.getOptionCount() + ", letterPattern=" + this.getLetterPattern() + ")";
    }
}
