package com.shy.common.util;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author jwb
 * @date 2020/1/10 3:26 下午
 */
public final class CommonUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CommonUtil.class);

    private CommonUtil() {
    }

    private static final String DEFAULT_ENC = "utf-8";
    /**
     * 跨平台的换行符写法
     */
    public static final String LINE_SEPARATOR = System.lineSeparator();
    /**
     * 跨平台的换行符写法
     */
    private static final String CRLF = LINE_SEPARATOR;
    /**
     * 复姓
     */
    private static final String[] DOUBLE_SUR_NAME = {"万俟", "司马", "上官", "欧阳", "夏侯", "诸葛", "闻人", "东方", "赫连", "皇甫", "尉迟", "公羊", "澹台", "公冶", "宗政", "濮阳", "淳于", "单于", "太叔", "申屠", "公孙", "仲孙", "轩辕", "令狐", "锺离", "宇文", "长孙", "慕容", "鲜于", "闾丘", "司徒", "司空", "丌官", "司寇", "仉", "督", "子车", "颛孙", "端木", "巫马", "公西", "漆雕", "乐正", "壤驷", "公良", "拓拔", "夹谷", "宰父", "谷梁", "段干", "百里", "东郭", "南门", "呼延", "归海", "羊舌", "微生", "梁丘", "左丘", "东门", "西门", "南宫"};
    private static final Set<String> DOUBLE_SUR_NAME_SET = new HashSet<>();
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[`~!#$%^&*()+=|{}:;\\\\<>/?！￥…（）—【】‘；：”“’。，、？\']");
    /**
     * 英文名字正则
     */
    private static final Pattern PATTERN_ENGLISH_NAME = Pattern.compile("([A-Z][a-z]*[\\s-,.]?)+");
    /**
     * 特殊称呼1:女士先生小姐
     */
    private static final String SPECIAL_NAME_REGEX_STR = "^.{1,2}(先生|女士|小姐|老师|经理|总|总监|主任|医生|教授|姑娘)$";
    /**
     * 特殊称呼2
     */
    private static final String SPECIAL_NAME_REGEX_STR_2 = "^[大小老死].{1,2}$";
    /**
     * 特殊称呼3
     */
    private static final String SPECIAL_NAME_REGEX_STR_3 = "^(本机|傻|笨|哥|！|？|!|\\?).*$";
    /**
     * 特殊称呼4
     */
    private static final String SPECIAL_NAME_REGEX_STR_4 = "^.*[哥姐].*$";
    /**
     * 特殊称呼1:女士先生小姐
     */
    private static final Pattern PATTERN_SPECIAL_NAME = Pattern.compile(SPECIAL_NAME_REGEX_STR);
    /**
     * 特殊称呼2
     */
    private static final Pattern PATTERN_SPECIAL_NAME_2 = Pattern.compile(SPECIAL_NAME_REGEX_STR_2);
    /**
     * 特殊称呼3
     */
    private static final Pattern PATTERN_SPECIAL_NAME_3 = Pattern.compile(SPECIAL_NAME_REGEX_STR_3);
    /**
     * 特殊称呼4
     */
    private static final Pattern PATTERN_SPECIAL_NAME_4 = Pattern.compile(SPECIAL_NAME_REGEX_STR_4);
    /**
     * 对我本人称呼
     */
    private static final Set<String> MY_NICK_S = new HashSet<>();
    private static final String MY_NICK_NAMES_STR = "本人,本尊,本宫,本王,本皇,寡人,哀家";
    private static final Map<Character, String> CDB_MAPS = new HashMap<>(4);

    static {
        DOUBLE_SUR_NAME_SET.addAll(Arrays.asList(DOUBLE_SUR_NAME));
        // 对自己称呼
        MY_NICK_S.addAll(Arrays.asList(MY_NICK_NAMES_STR.split(",")));
        // 特殊字符转换
        // ℡==>TEL
        CDB_MAPS.put('℡', "TEL");
        // 全角空格==>半角空格
        CDB_MAPS.put('　', " ");
    }

    /**
     * 去除字符前后指定的字符, 按 "\n" 分割字段
     *
     * @param str 要处理的字符串
     * @return 处理好的字符串数组
     */
    public static List<String> getTrimBothCharsArray(String str) {
        if (str != null) {
            // 去除不可见字符（保留 \n 用于分割）：控制字符、格式字符（BOM、零宽空格等）
            String noInvisible = trimSpecialChar(str);
            String regex = "^\n*|\n*$";
            String newStr = noInvisible.replaceAll(regex, "").trim();
            //转为list集合是为了方便处理数据
            return Stream.of(newStr.split("\n+")).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 转义Html特殊字符
     *
     * @param str str
     * @return String
     */
    public static String transferredHtmlStr(String str) {
        return StringEscapeUtils.unescapeHtml4(str);
    }

    /**
     * @param splitStr splitStr
     * @return String
     */
    public static String transferredSplitStr(String splitStr) {
        return splitStr;
    }

    /**
     * @param urlStr urlStr
     * @return String
     */
    public static String urlDecoder(String urlStr) {
        return urlDecoder(urlStr, DEFAULT_ENC);
    }

    /**
     * url解码
     *
     * @param urlStr urlStr
     * @param enc    字符编码
     * @return String
     */
    public static String urlDecoder(String urlStr, String enc) {
        try {
            if (urlStr != null) {
                // 转义%+
                urlStr = urlStr.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
                urlStr = urlStr.replaceAll("\\+", "%2B");
                return URLDecoder.decode(urlStr, enc == null ? DEFAULT_ENC : enc);
            }
            return null;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * @param urlStr urlStr
     * @return String
     */
    public static String urlEncoder(String urlStr) {
        try {
            return urlEncoder(urlStr, DEFAULT_ENC);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * url编码
     *
     * @param urlStr urlStr
     * @param enc    字符编码
     * @return String
     */
    public static String urlEncoder(String urlStr, String enc) {
        try {
            if (urlStr != null) {
                return URLEncoder.encode(urlStr, enc == null ? DEFAULT_ENC : enc);
            }
        } catch (Exception ex) {
            return null;
        }
        return null;
    }

    /**
     * 常见特殊字符过滤
     *
     * @param str str
     * @return 过滤的字符
     */
    public static String filtration(String str) {
        str = SPECIAL_PATTERN.matcher(str).replaceAll("");
        str = trimAll(str);
        return str;
    }

    public static boolean isaEnglishName(String str) {
        Matcher matcher = PATTERN_ENGLISH_NAME.matcher(str);
        return matcher.matches();
    }

    /**
     * @param c c
     * @return boolean
     */
    private static boolean isChinese(char c) {
        // 根据字节码判断
        return c >= 19968 && c <= 40869;
    }

    /**
     * @param str str
     * @return int
     */
    public static int isNotChinese(String str) {
        if (str == null) {
            return -1;
        }
        char[] charArray = str.toCharArray();
        for (int i = 0; i < charArray.length; i++) {
            if (!isChinese(charArray[i])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 清空字符串中的特殊字符
     *
     * @param str str
     * @return String
     */
    public static String trimSpecialChar(String str) {
        if (CommonUtil.isNotBlank(str)) {
            // 去除不可见字符（保留 \n\t\r）：控制字符、格式字符（BOM、零宽空格等）、全角空格
            return str.replaceAll("[\\p{C}&&[^\n\t\r]\\u3000\\u00a0]", "");
        }
        return str;
    }

    /**
     * 清空字符串中所有空格(中英文空格)
     *
     * @param str str
     * @return 字符串
     */
    public static String trimAll(String str) {
        if (CommonUtil.isNotBlank(str)) {
            return CommonUtil.trimSpecialChar(str).replaceAll("[\\s\t]", "");
        }
        return str;
    }

    public static String trimLrBlank(String str) {
        if (CommonUtil.isNotBlank(str)) {
            return CommonUtil.trimSpecialChar(str).replaceAll("\t", "").trim();
        }
        return str;
    }

    /**
     * @param str str 把特殊空白字符替换为英文标准空格
     */
    public static String replace4Blank(String str) {
        if (CommonUtil.isNotBlank(str)) {
            str = str.replaceAll("[\n\\u3000\\u00a0]", " ");
            str = str.replaceAll("[\\u200B]", "");
        }
        return str;
    }

    /**
     * @param str str
     * @return 字符字节长度
     */
    public static int getStrLength(String str) {
        if (CommonUtil.isBlank(str)) {
            return 0;
        }
        int len = 0;
        for (int i = 0; i < str.length(); i++) {
            // UTF-8编码格式中文占三个字节，GBK编码格式 中文占两个字节 ;
            len += (str.charAt(i) > 255 ? 2 : 1);
        }
        return len;
    }

    /**
     * 获取异常的信息
     */
    public static String getStackTraceString(Throwable ex) {
        if (ex != null) {
            StringBuilder traceBuilder = new StringBuilder(ex.toString());
            traceBuilder.append(LINE_SEPARATOR);
            StackTraceElement[] traceElements = ex.getStackTrace();
            if (traceElements != null && traceElements.length > 0) {
                for (StackTraceElement traceElement : traceElements) {
                    traceBuilder.append(traceElement.toString());
                    traceBuilder.append(LINE_SEPARATOR);
                }
            }
            return traceBuilder.toString();
        }
        return null;
    }

    /**
     * 其它区/其他区
     *
     * @param districtName districtName
     * @return boolean
     */
    public static boolean isOtherDistrict(String districtName) {
        return "其它区".equals(districtName) || "其他区".equals(districtName);
    }

    /**
     * 返回格式化的Json字符串
     *
     * @param object object
     * @return String
     */
    public static String toPrettyJson(Object object) {
        return JSON.toJSONString(object, true);
    }

    /**
     * 切割字符串
     *
     * @param string    string
     * @param maxLength 最大长度
     * @return 切割后字符串
     */
    public static String cutString(String string, int maxLength) {
        if (CommonUtil.isNotBlank(string) && string.length() > maxLength) {
            return string.substring(0, maxLength);
        }
        return string;
    }

    /**
     * 判断一个字符是否为空
     *
     * @param str str
     * @return boolean
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().length() <= 0;
    }

    /**
     * 判断一个字符是否为空
     *
     * @param str str
     * @return boolean
     */
    public static boolean isEmpty(String str) {
        return CommonUtil.isBlank(str);
    }

    /**
     * 判断一个字符是否非空
     *
     * @param str str
     * @return boolean
     */
    public static boolean isNotBlank(String str) {
        return str != null && str.trim().length() > 0;
    }

    public static boolean checkIsRemark(String questionTitle) {
        return CommonUtil.isNotBlank(questionTitle) && (questionTitle.contains("备注") || questionTitle.contains("意见"));
    }

    /**
     * 判断一个字符是否非空
     *
     * @param str str
     * @return boolean
     */
    public static boolean isNotEmpty(String str) {
        return str != null && str.trim().length() > 0;
    }

    /**
     * 去除null字符串和""
     */
    public static boolean isNotRealEmpty(String str) {
        if (isBlank(str)) {
            return false;
        } else {
            return isNotEmpty(str.toLowerCase().replace("null", "").replace("\"\"", ""));
        }
    }

    /**
     * 去除null字符串和""
     */
    public static boolean isRealEmpty(String str) {
        if (isBlank(str)) {
            return true;
        } else {
            return isBlank(str.toLowerCase().replace("null", "").replace("\"\"", ""));
        }
    }

    /**
     * null转为空字符串
     *
     * @param str
     * @return
     */
    public static String convertNull(String str) {
        if (str == null) {
            return "";
        }
        return str;
    }

    /**
     * 转义split字符
     *
     * @param str str
     * @return String
     */
    public static String transferredSplit(String str) {
        // 转义*+,不然报错
        return str.replace("*", "\\*").replace("+", "\\+");
    }

    /**
     * 全角转半角
     *
     * @param str str
     * @return 全角转半角结果
     */
    public static String toCdb(String str) {
        StringBuilder tmp = new StringBuilder();
        for (char ch : str.toCharArray()) {
            if (ch > 65248 && ch < 65375) {
                tmp.append((char) (ch - 65248));
            } else {
                String tmpStr = CDB_MAPS.get(ch);
                tmp.append(tmpStr != null ? tmpStr : ch);
            }
        }
        return tmp.toString();
    }

    public static String trimBuyerId4Hash(String buyerId) {
        if (CommonUtil.isNotBlank(buyerId)) {
            buyerId = CommonUtil.toCdb(buyerId.trim().toLowerCase());
        }
        return buyerId;
    }

    /**
     * @return 获取局域网ip
     * @since 1.1.1
     */
    public static List<String> getLocalIp() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> nis = NetworkInterface.getNetworkInterfaces();
            InetAddress ia;
            while (nis.hasMoreElements()) {
                NetworkInterface ni = nis.nextElement();
                Enumeration<InetAddress> ias = ni.getInetAddresses();
                while (ias.hasMoreElements()) {
                    ia = ias.nextElement();
                    if (ia instanceof Inet6Address) {
                        continue;
                    }
                    if ("127.0.0.1".equals(ia.getHostAddress())) {
                        continue;
                    }
                    ips.add(ia.getHostAddress());
                }
            }
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        return ips;
    }

    public static String fullUrlParams(String url, Map<String, String> params) {
        for (Map.Entry<String, String> entry : params.entrySet()) {
            url = url.replaceAll("\\$" + entry.getKey() + "\\$", entry.getValue());
        }
        return url;
    }

    public static boolean startsWithAny(String string, String... searchStrings) {
        if (!isEmpty(string) && !isEmptyArray(searchStrings)) {
            for (String searchString : searchStrings) {
                if (string.startsWith(searchString)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isEmptyArray(Object array) {
        return getLength(array) == 0;
    }

    private static int getLength(Object array) {
        return array == null ? 0 : Array.getLength(array);
    }

    /**
     * 字符串拼接 过滤 null值
     *
     * @Author liuxin
     * @Date 2021/1/27
     */
    public static String connectNoNullStr(Object... objs) {
        StringBuilder str = new StringBuilder();
        for (Object obj : objs) {
            if (obj != null) {
                str.append(obj);
            }
        }
        return str.toString();
    }

    public static String ifBlank(String str, String otherStr) {
        if (isNotBlank(str)) {
            return str;
        }
        return otherStr;
    }

    /**
     * 关闭IO流
     *
     * @param closeable closeable
     * @since 1.2.9
     */
    public static void closeIo(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * 判断闰年
     *
     * @param year
     * @return
     */
    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    /**
     * 判断闰年
     *
     * @param date
     * @return
     */
    public static boolean isLeapYear(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        return isLeapYear(year);
    }

    // 方法五：用ascii码
    public static boolean isNumeric(String str) {
        for (int i = str.length(); --i >= 0; ) {
            int chr = str.charAt(i);
            if (chr < 48 || chr > 57) {
                return false;
            }
        }
        return true;
    }

    /**
     * 按regex分割字符串, 并组成list
     *
     * @param expertIds
     * @return
     */
    public static List<Integer> getIdList(String expertIds, String regex) {
        List<Integer> list = new ArrayList<>();
        if (StringUtils.isNotBlank(expertIds)) {
            String[] expertIdsStr = expertIds.split(regex);
            for (String str : expertIdsStr) {
                list.add(Integer.parseInt(str));
            }
        }
        return list;
    }

    /**
     * 解析逗号分隔分类 id（跳过空段与非法数字）
     */
    public static List<Integer> parseCsvIds(String csv) {
        List<Integer> list = new ArrayList<>();
        if (StringUtils.isBlank(csv)) {
            return list;
        }
        for (String part : csv.split(",")) {
            if (StringUtils.isBlank(part)) {
                continue;
            }
            try {
                list.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
            }
            // skip invalid token
        }
        return list;
    }

    /**
     * 规范化多分类 id：去重、仅保留 &gt;0，空则返回 "0"
     */
    public static String normalizeCsvIds(String csv) {
        List<Integer> ids = parseCsvIds(csv).stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return "0";
        }
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    /**
     * 取逗号分隔分类的首个 id，空则 "0"（用于培训排序作用域）
     */
    public static String firstCsvId(String csv) {
        List<Integer> ids = parseCsvIds(csv);
        for (Integer id : ids) {
            if (id != null && id > 0) {
                return String.valueOf(id);
            }
        }
        return "0";
    }

    /**
     * 从逗号分隔分类中移除指定 id，空则返回 "0"
     */
    public static String removeIdFromCsv(String csv, Integer removeId) {
        if (removeId == null) {
            return normalizeCsvIds(csv);
        }
        List<Integer> ids = parseCsvIds(csv).stream().filter(id -> id != null && id > 0 && !removeId.equals(id)).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return "0";
        }
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    /**
     * 按 id 列表从名称 map 拼接展示名
     */
    public static String joinNamesByCsvIds(String csv, Map<Integer, String> idNameMap, String separator) {
        if (idNameMap == null || idNameMap.isEmpty()) {
            return "";
        }
        String sep = separator == null ? "、" : separator;
        return parseCsvIds(csv).stream().map(idNameMap::get).filter(StringUtils::isNotBlank).collect(Collectors.joining(sep));
    }

    public static boolean collectionIsNotNull(Collection<?> list) {
        return list != null && list.size() > 0;
    }

    public static boolean collectionIsNull(Collection<?> list) {
        return list == null || list.size() == 0;
    }

    /**
     * 对字符串进行md5加密
     *
     * @param str 需要加密的字符串
     * @return 加密后的字符串
     */
    public static String md5(String str) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] digest = md5.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder buf = new StringBuilder();
            int i;
            for (byte b : digest) {
                i = b;
                if (i < 0) {
                    i += 256;
                }
                if (i < 16) {
                    buf.append("0");
                }
                buf.append(Integer.toHexString(i));
            }
            return buf.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    /**
     * 是否是App01
     */
    public static boolean isAppOne() {
        return isAppSome("1");
    }

    /**
     * 判断是否是某个App子系统
     */
    public static boolean isAppSome(String appId) {
        String id = System.getProperty("appId");
        if (isNotBlank(id)) {
            return id.equals(appId);
        }
        return false;
    }

    public static List<Integer> getListByOffset(Integer offset, Integer maxNum) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < maxNum; i++) {
            if ((offset & i) > 0) {
                list.add(i);
            }
        }
        return list;
    }

    /**
     * @param minaVersion    小程序版本
     * @param compareVersion 用来比较的版本
     * @return minaVersion大于compareVersion 返回1 等于返回0 小于返回-1
     * @since 2.7.8 by liujinhua
     */
    public static Integer checkVersion(String minaVersion, String compareVersion) {
        try {
            if (minaVersion == null || compareVersion == null) {
                throw new IllegalArgumentException("版本号为空");
            }
            String[] versionArray1 = minaVersion.split("\\.");
            String[] versionArray2 = compareVersion.split("\\.");
            if (versionArray1.length != 3 || versionArray2.length != 3) {
                throw new IllegalArgumentException("版本号格式有误，错误的版本号可能为" + minaVersion + "或" + compareVersion);
            }
            Integer result = null;
            for (int i = 0; i < 3; i++) {
                Integer v1 = Integer.parseInt(versionArray1[i]);
                Integer v2 = Integer.parseInt(versionArray2[i]);
                result = Integer.compare(v1 - v2, 0);
                if (result != 0) {
                    break;
                }
            }
            return result;
        } catch (Exception ex) {
            log.error("比较版本失败，小程序版本{}，比较版本{}", minaVersion, compareVersion);
            return -2;
        }
    }

    /**
     * 处理文件名，文件名带有特殊字符可能会导致导出失败，将特殊字符去掉，将空格改为下划线'_'
     *
     * @param fileName 文件名
     * @return 处理后的文件名
     */
    public static String disposeFileName(String fileName) {
        if (fileName == null) {
            return fileName;
        }
        Pattern pattern = Pattern.compile("[`~!#$%^&*()+=|{}:;\\\\<>?！￥…（）—【】‘；：”“’。，、？\']");
        fileName = pattern.matcher(fileName).replaceAll("");
        fileName = fileName.trim();
        return CommonUtil.trimSpecialChar(fileName).replaceAll("[\\s\t]", "_");
    }

    /**
     * mallBook获取 请求订单号
     *
     * @return 请求订单号
     */
    public static String getMerOrderId() {
        return IdUtil.fastSimpleUUID();
    }

    public static <T extends Number> T nullZero(T number) {
        return number == null ? (T) Integer.valueOf(0) : number;
    }
}
