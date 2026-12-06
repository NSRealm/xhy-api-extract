package com.shy.common.util;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * XML 工具类
 * 用于对象与 XML 之间的相互转换
 * 
 * 使用前需要确保对象类使用了 JAXB 注解：
 * - @XmlRootElement：标注在类上，指定根元素名称
 * - @XmlElement：标注在字段上，指定 XML 元素名称
 * - @XmlAttribute：标注在字段上，指定 XML 属性
 * 
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2025/12/25
 */
public class XmlUtil {

    private XmlUtil() {
    }

    /**
     * 将对象转换为 XML 字符串
     * 
     * @param obj 需要转换的对象（必须使用 JAXB 注解）
     * @return XML 字符串
     * @throws Exception 转换异常
     */
    public static String buildXmlFromObject(Object obj) throws Exception {
        JAXBContext context = JAXBContext.newInstance(obj.getClass());
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

        StringWriter writer = new StringWriter();
        marshaller.marshal(obj, writer);
        return writer.toString();
    }

    /**
     * 将 XML 字符串转换为对象
     * 
     * @param xmlStr XML 字符串
     * @param clazz 目标对象类型
     * @param <T> 泛型类型
     * @return 转换后的对象
     * @throws Exception 转换异常
     */
    public static <T> T parseXmlToObject(String xmlStr, Class<T> clazz) throws Exception {
        JAXBContext context = JAXBContext.newInstance(clazz);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (T) unmarshaller.unmarshal(new StringReader(xmlStr));
    }

}
