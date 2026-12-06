package com.shy.common.enums;

/**
 * 透明度枚举
 * 用于将百分比透明度转换为十六进制透明度值
 * 
 * @author lxl
 * @createTime 2025年10月23日
 */
public enum TransparencyEnum {
    
    // 透明度映射表
    TRANSPARENCY_100("100%", "FF"),
    TRANSPARENCY_99("99%", "FC"),
    TRANSPARENCY_98("98%", "FA"),
    TRANSPARENCY_97("97%", "F7"),
    TRANSPARENCY_96("96%", "F5"),
    TRANSPARENCY_95("95%", "F2"),
    TRANSPARENCY_94("94%", "F0"),
    TRANSPARENCY_93("93%", "ED"),
    TRANSPARENCY_92("92%", "EB"),
    TRANSPARENCY_91("91%", "E8"),
    TRANSPARENCY_90("90%", "E6"),
    TRANSPARENCY_89("89%", "E3"),
    TRANSPARENCY_88("88%", "E0"),
    TRANSPARENCY_87("87%", "DE"),
    TRANSPARENCY_86("86%", "DB"),
    TRANSPARENCY_85("85%", "D9"),
    TRANSPARENCY_84("84%", "D6"),
    TRANSPARENCY_83("83%", "D4"),
    TRANSPARENCY_82("82%", "D1"),
    TRANSPARENCY_81("81%", "CF"),
    TRANSPARENCY_80("80%", "CC"),
    TRANSPARENCY_79("79%", "C9"),
    TRANSPARENCY_78("78%", "C7"),
    TRANSPARENCY_77("77%", "C4"),
    TRANSPARENCY_76("76%", "C2"),
    TRANSPARENCY_75("75%", "BF"),
    TRANSPARENCY_74("74%", "BD"),
    TRANSPARENCY_73("73%", "BA"),
    TRANSPARENCY_72("72%", "B8"),
    TRANSPARENCY_71("71%", "B5"),
    TRANSPARENCY_70("70%", "B3"),
    TRANSPARENCY_69("69%", "B0"),
    TRANSPARENCY_68("68%", "AD"),
    TRANSPARENCY_67("67%", "AB"),
    TRANSPARENCY_66("66%", "A8"),
    TRANSPARENCY_65("65%", "A6"),
    TRANSPARENCY_64("64%", "A3"),
    TRANSPARENCY_63("63%", "A1"),
    TRANSPARENCY_62("62%", "9E"),
    TRANSPARENCY_61("61%", "9C"),
    TRANSPARENCY_60("60%", "99"),
    TRANSPARENCY_59("59%", "96"),
    TRANSPARENCY_58("58%", "94"),
    TRANSPARENCY_57("57%", "91"),
    TRANSPARENCY_56("56%", "8F"),
    TRANSPARENCY_55("55%", "8C"),
    TRANSPARENCY_54("54%", "8A"),
    TRANSPARENCY_53("53%", "87"),
    TRANSPARENCY_52("52%", "85"),
    TRANSPARENCY_51("51%", "82"),
    TRANSPARENCY_50("50%", "80"),
    TRANSPARENCY_49("49%", "7D"),
    TRANSPARENCY_48("48%", "7A"),
    TRANSPARENCY_47("47%", "78"),
    TRANSPARENCY_46("46%", "75"),
    TRANSPARENCY_45("45%", "73"),
    TRANSPARENCY_44("44%", "70"),
    TRANSPARENCY_43("43%", "6E"),
    TRANSPARENCY_42("42%", "6B"),
    TRANSPARENCY_41("41%", "69"),
    TRANSPARENCY_40("40%", "66"),
    TRANSPARENCY_39("39%", "63"),
    TRANSPARENCY_38("38%", "61"),
    TRANSPARENCY_37("37%", "5E"),
    TRANSPARENCY_36("36%", "5C"),
    TRANSPARENCY_35("35%", "59"),
    TRANSPARENCY_34("34%", "57"),
    TRANSPARENCY_33("33%", "54"),
    TRANSPARENCY_32("32%", "52"),
    TRANSPARENCY_31("31%", "4F"),
    TRANSPARENCY_30("30%", "4D"),
    TRANSPARENCY_29("29%", "4A"),
    TRANSPARENCY_28("28%", "47"),
    TRANSPARENCY_27("27%", "45"),
    TRANSPARENCY_26("26%", "42"),
    TRANSPARENCY_25("25%", "40"),
    TRANSPARENCY_24("24%", "3D"),
    TRANSPARENCY_23("23%", "3B"),
    TRANSPARENCY_22("22%", "38"),
    TRANSPARENCY_21("21%", "36"),
    TRANSPARENCY_20("20%", "33"),
    TRANSPARENCY_19("19%", "30"),
    TRANSPARENCY_18("18%", "2E"),
    TRANSPARENCY_17("17%", "2B"),
    TRANSPARENCY_16("16%", "29"),
    TRANSPARENCY_15("15%", "26"),
    TRANSPARENCY_14("14%", "24"),
    TRANSPARENCY_13("13%", "21"),
    TRANSPARENCY_12("12%", "1F"),
    TRANSPARENCY_11("11%", "1C"),
    TRANSPARENCY_10("10%", "1A"),
    TRANSPARENCY_9("9%", "17"),
    TRANSPARENCY_8("8%", "14"),
    TRANSPARENCY_7("7%", "12"),
    TRANSPARENCY_6("6%", "0F"),
    TRANSPARENCY_5("5%", "0D"),
    TRANSPARENCY_4("4%", "0A"),
    TRANSPARENCY_3("3%", "08"),
    TRANSPARENCY_2("2%", "05"),
    TRANSPARENCY_1("1%", "03"),
    TRANSPARENCY_0("0%", "00");
    
    /**
     * 百分比透明度值
     */
    private final String percentage;
    
    /**
     * 十六进制透明度值
     */
    private final String hexValue;
    
    /**
     * 构造函数
     * 
     * @param percentage 百分比透明度值
     * @param hexValue 十六进制透明度值
     */
    TransparencyEnum(String percentage, String hexValue) {
        this.percentage = percentage;
        this.hexValue = hexValue;
    }
    
    /**
     * 获取百分比透明度值
     * 
     * @return 百分比透明度值
     */
    public String getPercentage() {
        return percentage;
    }
    
    /**
     * 获取十六进制透明度值
     * 
     * @return 十六进制透明度值
     */
    public String getHexValue() {
        return hexValue;
    }
    
    /**
     * 根据百分比透明度值获取对应的十六进制值
     * 
     * @param percentage 百分比透明度值 (如 "50%")
     * @return 十六进制透明度值，如果未找到返回 null
     */
    public static String getHexValueByPercentage(String percentage) {
        for (TransparencyEnum transparency : values()) {
            if (transparency.percentage.equals(percentage)) {
                return transparency.hexValue;
            }
        }
        return null;
    }
    
    /**
     * 根据十六进制透明度值获取对应的百分比值
     * 
     * @param hexValue 十六进制透明度值 (如 "80")
     * @return 百分比透明度值，如果未找到返回 null
     */
    public static String getPercentageByHexValue(String hexValue) {
        for (TransparencyEnum transparency : values()) {
            if (transparency.hexValue.equalsIgnoreCase(hexValue)) {
                return transparency.percentage;
            }
        }
        return null;
    }
    
    /**
     * 根据百分比数值获取对应的十六进制值
     * 
     * @param percentageValue 百分比数值 (如 50)
     * @return 十六进制透明度值，如果未找到返回 null
     */
    public static String getHexValueByPercentageValue(int percentageValue) {
        String percentage = percentageValue + "%";
        return getHexValueByPercentage(percentage);
    }
    
    /**
     * 检查百分比透明度值是否存在
     * 
     * @param percentage 百分比透明度值
     * @return 如果存在返回 true，否则返回 false
     */
    public static boolean isValidPercentage(String percentage) {
        return getHexValueByPercentage(percentage) != null;
    }
    
    /**
     * 检查十六进制透明度值是否存在
     * 
     * @param hexValue 十六进制透明度值
     * @return 如果存在返回 true，否则返回 false
     */
    public static boolean isValidHexValue(String hexValue) {
        return getPercentageByHexValue(hexValue) != null;
    }
    
    /**
     * 获取所有支持的百分比透明度值
     * 
     * @return 百分比透明度值数组
     */
    public static String[] getAllPercentages() {
        TransparencyEnum[] values = values();
        String[] percentages = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            percentages[i] = values[i].percentage;
        }
        return percentages;
    }
    
    /**
     * 获取所有支持的十六进制透明度值
     * 
     * @return 十六进制透明度值数组
     */
    public static String[] getAllHexValues() {
        TransparencyEnum[] values = values();
        String[] hexValues = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            hexValues[i] = values[i].hexValue;
        }
        return hexValues;
    }
    
    @Override
    public String toString() {
        return percentage + " -> " + hexValue;
    }
}
