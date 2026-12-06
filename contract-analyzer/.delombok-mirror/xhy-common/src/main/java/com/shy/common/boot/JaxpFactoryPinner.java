package com.shy.common.boot;

import java.util.Optional;

import javax.xml.xpath.XPathFactory;

/**
 * 在 Spring Boot fat jar（JDK 8）下，JAXP 默认通过 {@link java.util.ServiceLoader} 扫描 BOOT-INF/lib 内嵌 jar，
 * 与 Spring Boot Loader 的压缩流并发读取时可能触发 {@code ZipException: invalid block type}，进而导致 POI、
 * 微信支付 XML 解析等失败。在 JVM 未显式指定实现类时，固定到 JDK 自带实现，避免走 SPI。（已通过
 * {@code -Djavax.xml.transform.TransformerFactory=...} 等指定时不会覆盖。）
 */
public final class JaxpFactoryPinner {

    private JaxpFactoryPinner() {
    }

    public static void pinIfUnset() {
        if (!isJava8()) {
            return;
        }
        if (System.getProperty("javax.xml.transform.TransformerFactory") == null) {
            System.setProperty(
                    "javax.xml.transform.TransformerFactory",
                    "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
        }
        String xpathDomKey =
                "javax.xml.xpath.XPathFactory:" + XPathFactory.DEFAULT_OBJECT_MODEL_URI;
        if (System.getProperty(xpathDomKey) == null) {
            System.setProperty(xpathDomKey, "com.sun.org.apache.xpath.internal.jaxp.XPathFactoryImpl");
        }
    }

    private static boolean isJava8() {
        return Optional.ofNullable(System.getProperty("java.specification.version"))
                .map(v -> v.startsWith("1.8"))
                .orElse(false);
    }
}
