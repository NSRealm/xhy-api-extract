package com.declare.config.mybatis;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author Rould
 */
@SuppressWarnings("all")
public class CodeGenerator {

    public static void main(String[] args) {
        String url = "jdbc:mysql://101.43.68.39:59307/xhy_declare";
        String userName = "root";
        String password = "REDACTED";
        String projectName = "xhy-declare-service";

        String projectPath = System.getProperty("user.dir");
        FastAutoGenerator.create(url, userName, password)
                // 全局配置
                .globalConfig((builder) -> builder.author("")
                        .fileOverride()
                        .disableOpenDir()
                        .dateType(DateType.ONLY_DATE)
                        .outputDir(projectPath + "/" + projectName + "/src/main/java"))
                // 包配置
                .packageConfig((builder) -> builder.parent("com.declare")
                        .service("dao").serviceImpl("dao.impl")
                        .entity("entity.po").other("entity.bo")
                )
                .injectionConfig(builder -> {
                    builder.customFile(Collections.singletonMap("Bo.java", "vmgenerate/entityBo.java.vm"));
                })
                // 策略配置
                .strategyConfig((scanner, builder) -> builder.addInclude(getTables(scanner.apply("请输入表名，多个英文逗号分隔？所有输入 all")))
                        // 跳过视图
                        .enableSkipView()
                        //
                        .serviceBuilder().formatServiceFileName("%sDao").formatServiceImplFileName("%sDaoImpl")
                        .entityBuilder().logicDeleteColumnName("deleted")
                        .enableLombok()
                        .naming(NamingStrategy.underline_to_camel)
                        .columnNaming(NamingStrategy.underline_to_camel)
                        .build())
                .templateConfig(builder -> {
                    builder.controller("");
                    builder.service("vmgenerate/service.java").serviceImpl("vmgenerate/serviceImpl.java");
                })
                .templateEngine(new EnhanceFreemarkerTemplateEngine())
                .execute();
    }

    // 处理 all 情况
    protected static List<String> getTables(String tables) {
        return "all".equals(tables) ? Collections.emptyList() : Arrays.asList(tables.split(","));
    }
}
