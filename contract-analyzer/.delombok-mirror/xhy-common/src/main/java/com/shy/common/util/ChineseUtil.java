package com.shy.common.util;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;

/**
 * @author lxl
 * @date 2022/2/14
 * @desc
 */
public class ChineseUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChineseUtil.class);

    public static String getFirstUpperCaseFromChinese(String chinese, int length) {
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.UPPERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        StringBuilder ans = new StringBuilder();
        char[] chars = chinese.toCharArray();
        try {
            for (char c : chars) {
                String[] arr = PinyinHelper.toHanyuPinyinStringArray(c, format);
                if (arr != null) {
                    ans.append(arr[0].charAt(0));
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return ans.length() < length ? ans.toString() : ans.subSequence(0, length).toString();
    }
}
