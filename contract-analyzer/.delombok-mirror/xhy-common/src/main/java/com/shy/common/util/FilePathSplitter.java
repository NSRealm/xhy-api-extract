package com.shy.common.util;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lxl
 * @Description 拆分cos路径
 * @createTime 2025年10月23日 12:21:00
 */
public class FilePathSplitter {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FilePathSplitter.class);

    /**
     * 拆分文件路径字符串
     * @param input 包含多个文件路径的字符串
     * @return 拆分后的路径数组
     */
    public static String[] splitFilePaths(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new String[0];
        }
        try {
            // 先尝试使用 ", " 作为分隔符
            String[] rawPaths;
            if (input.contains(", ")) {
                rawPaths = input.split(", ");
            } else if (input.contains("\n")) {
                // 如果包含换行符，使用换行符分割
                rawPaths = input.split("\n");
            } else {
                // 如果都不包含，返回原字符串
                return new String[] {input.trim()};
            }
            // 清理每个路径
            List<String> cleanPaths = new ArrayList<>();
            for (String path : rawPaths) {
                String cleanPath = path.trim();
                if (!cleanPath.isEmpty()) {
                    cleanPaths.add(cleanPath);
                }
            }
            return cleanPaths.toArray(new String[0]);
        } catch (Exception e) {
            log.error("拆分文件路径时发生错误: {}", e.getMessage());
            return new String[0];
        }
    }

    /**
     * 验证路径格式
     * @param path 文件路径
     * @return 是否为有效路径
     */
    public static boolean isValidPath(String path) {
        return path != null && !path.trim().isEmpty() && path.startsWith("shy/");
    }

    /**
     * 获取有效的文件路径
     * @param input 输入字符串
     * @return 有效的路径数组
     */
    public static String[] getValidPaths(String input) {
        String[] allPaths = splitFilePaths(input);
        List<String> validPaths = new ArrayList<>();
        for (String path : allPaths) {
            if (isValidPath(path)) {
                validPaths.add(path);
            }
        }
        return validPaths.toArray(new String[0]);
    }

    public static void main(String[] args) {
        // 测试逗号分隔的情况
        String input1 = "shy/624/form/console/20250424/f4fdd87c47ce4211bb23be3796598522/未命名;,1_加水印.pdf, shy/2025-10/624/zipTemp/12018312914997248/save/会员信息/附件/无实物单位名-(代表人信息,文件上传)-行号39-序号1-.pdf";
        // 测试换行符分隔的情况
        String input2 = "shy/624/form/console/20250424/f4fdd87c47ce4211bb23be3796598522/未命名;,1_加水印.pdf\nshy/2025-10/624/zipTemp/12018312914997248/save/会员信息/附件/无实物单位名-(代表人信息,文件上传)-行号39-序号1-.pdf";
        // 测试单个路径的情况
        String input3 = "shy/624/form/console/20250424/f4fdd87c47ce4211bb23be3796598522/未命名;,1_加水印.pdf";
        System.out.println("=== 测试逗号分隔的情况 ===");
        testSplit(input1);
        System.out.println("\n=== 测试换行符分隔的情况 ===");
        testSplit(input2);
        System.out.println("\n=== 测试单个路径的情况 ===");
        testSplit(input3);
    }

    private static void testSplit(String input) {
        System.out.println("原始字符串:");
        System.out.println(input);
        System.out.println("\n拆分结果:");
        String[] paths = splitFilePaths(input);
        for (int i = 0; i < paths.length; i++) {
            System.out.println("路径 " + (i + 1) + ": " + paths[i]);
        }
        System.out.println("\n有效路径:");
        String[] validPaths = getValidPaths(input);
        for (int i = 0; i < validPaths.length; i++) {
            System.out.println("有效路径 " + (i + 1) + ": " + validPaths[i]);
        }
    }
}
