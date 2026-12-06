package com.shy.common.util;

import org.springframework.util.DigestUtils;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 幂等 key 的「参数材料」提取工具（仅参数粒度场景使用，见 docs/design/2026-09-11-幂等拦截器优化.md）。
 *
 * <p><b>为什么不用 {@code Object#hashCode()}：</b>未重写 hashCode 的对象用的是身份哈希
 * （同一份内容两次请求得到不同值 → 幂等完全失效，如 {@code CosInfoDto}）；即使重写了，
 * hashCode 也会随字段增删/包含随机字段而漂移。这里改为「稳定值」：</p>
 * <ul>
 *   <li>标量（String/包装类型/枚举/日期等）→ 直接取值（日期取时间戳，避免格式与时区差异）；</li>
 *   <li>对象 → 反射取其字段（按字段名排序保证稳定），字段值递归处理；</li>
 *   <li>数组/集合/Map → 元素逐个递归拼接（数量与深度有上限，避免材料爆炸）；</li>
 *   <li>材料超过 {@link #MAX_MATERIAL_LENGTH} 字符 → MD5 定长（key 短且可控）。</li>
 * </ul>
 *
 * <p>注意：对象字段会递归取值（而不是只取标量字段），否则"仅嵌套集合内容不同"的两个请求会被误判为同一请求。</p>
 */
public class IdempotentKeyUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IdempotentKeyUtil.class);
    /**
     * 材料长度上限：超过则 MD5 定长，避免 Redis key 过长
     */
    private static final int MAX_MATERIAL_LENGTH = 64;
    /**
     * 集合/数组参与拼接的元素上限
     */
    private static final int MAX_COLLECTION_ITEMS = 20;
    /**
     * 递归深度上限（对象嵌套），超出只拼类型名，保证稳定且不爆炸
     */
    private static final int MAX_DEPTH = 3;
    /**
     * 类 → 参与取值的字段（按字段名排序）缓存，避免每次请求都做反射扫描
     */
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>(64);
    /**
     * 字段排序：按字段名，保证同一份内容在不同 JDK/重启下产出相同的材料
     */
    private static final Comparator<Field> FIELD_NAME_COMPARATOR = Comparator.comparing(Field::getName);

    private IdempotentKeyUtil() {
    }

    /**
     * 按注解声明的参数下标，拼出稳定的「参数材料」字符串。
     *
     * @param args    方法实参
     * @param indexes 注解 {@code uniqSufIdx} 声明的下标
     * @return 材料字符串（可能被 MD5 定长）；无有效参数时返回空串
     */
    public static String buildMaterial(Object[] args, int[] indexes) {
        if (args == null || indexes == null || indexes.length == 0) {
            return "";
        }
        StringBuilder material = new StringBuilder(48);
        for (int index : indexes) {
            if (index < 0 || index >= args.length) {
                // 注解下标与参数列表不一致（笔误）：跳过并告警，不能让注解错误把接口打成 500
                log.warn("幂等注解 uniqSufIdx 下标越界，已跳过：index={}, 实参个数={}", index, args.length);
                continue;
            }
            if (material.length() > 0) {
                material.append(':');
            }
            appendValue(material, args[index], 0);
        }
        String result = material.toString();
        if (result.length() > MAX_MATERIAL_LENGTH) {
            // 材料过长（字段多/集合大）：MD5 定长，key 依然短且内容敏感
            result = DigestUtils.md5DigestAsHex(result.getBytes(StandardCharsets.UTF_8));
        }
        return result;
    }

    /**
     * 追加单个值：标量直取，容器逐个取，普通对象按字段取值，未知类型降级为类型名
     */
    private static void appendValue(StringBuilder sb, Object value, int depth) {
        if (value == null) {
            sb.append("null");
            return;
        }
        Class<?> type = value.getClass();
        if (isScalar(type)) {
            sb.append(scalarText(value));
            return;
        }
        if (depth >= MAX_DEPTH) {
            // 超过深度上限只拼类型名：避免材料爆炸，同时保持同内容同结果
            sb.append(type.getSimpleName());
            return;
        }
        if (type.isArray()) {
            appendArray(sb, value, depth);
            return;
        }
        if (value instanceof Collection) {
            appendCollection(sb, (Collection<?>) value, depth);
            return;
        }
        if (value instanceof Map) {
            appendMap(sb, (Map<?, ?>) value, depth);
            return;
        }
        appendFields(sb, value, depth);
    }

    /**
     * 数组：按下标逐个递归，超出上限追加元素总数标记
     */
    private static void appendArray(StringBuilder sb, Object array, int depth) {
        int length = Array.getLength(array);
        sb.append('[');
        int limit = Math.min(length, MAX_COLLECTION_ITEMS);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                sb.append(',');
            }
            appendValue(sb, Array.get(array, i), depth + 1);
        }
        if (length > limit) {
            sb.append("...total=").append(length);
        }
        sb.append(']');
    }

    /**
     * 集合：按迭代顺序逐个递归（同一次提交内容一致，顺序稳定）
     */
    private static void appendCollection(StringBuilder sb, Collection<?> collection, int depth) {
        sb.append('[');
        int count = 0;
        boolean truncated = false;
        for (Object item : collection) {
            if (count >= MAX_COLLECTION_ITEMS) {
                truncated = true;
                break;
            }
            if (count > 0) {
                sb.append(',');
            }
            appendValue(sb, item, depth + 1);
            count++;
        }
        if (truncated) {
            sb.append("...total=").append(collection.size());
        }
        sb.append(']');
    }

    /**
     * Map：按 key 的字符串序排序后再取拼接，避免 HashMap 迭代顺序差异导致材料不稳定
     */
    private static void appendMap(StringBuilder sb, Map<?, ?> map, int depth) {
        Map<String, Object> sorted = new TreeMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            sorted.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        appendMapEntries(sb, sorted, depth);
    }

    private static void appendMapEntries(StringBuilder sb, Map<String, Object> sorted, int depth) {
        sb.append('{');
        int count = 0;
        boolean truncated = false;
        for (Map.Entry<String, Object> entry : sorted.entrySet()) {
            if (count >= MAX_COLLECTION_ITEMS) {
                truncated = true;
                break;
            }
            if (count > 0) {
                sb.append(',');
            }
            sb.append(entry.getKey()).append('=');
            appendValue(sb, entry.getValue(), depth + 1);
            count++;
        }
        if (truncated) {
            sb.append("...total=").append(sorted.size());
        }
        sb.append('}');
    }

    /**
     * 普通对象：按「字段名排序」取字段值，形如 {@code id=1&suId=2}
     */
    private static void appendFields(StringBuilder sb, Object value, int depth) {
        List<Field> fields = resolveFields(value.getClass());
        if (fields.isEmpty()) {
            // 无可用字段（如没有 getter/字段被过滤）：降级用类型名，保证同内容同结果
            sb.append(value.getClass().getSimpleName());
            return;
        }
        for (int i = 0; i < fields.size(); i++) {
            Field field = fields.get(i);
            if (i > 0) {
                sb.append('&');
            }
            sb.append(field.getName()).append('=');
            try {
                appendValue(sb, field.get(value), depth + 1);
            } catch (Exception e) {
                // 反射取值失败（模块化访问限制等）：降级为类型名，不能让幂等判断中断业务
                log.warn("幂等材料取值失败，降级为类型名：class={}, field={}", value.getClass().getName(), field.getName());
                sb.append(value.getClass().getSimpleName());
            }
        }
    }

    /**
     * 取参与取值的字段（排除 static/transient/synthetic），按字段名排序并缓存
     */
    private static List<Field> resolveFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, type -> {
            List<Field> fields = new ArrayList<>();
            for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers) || field.isSynthetic()) {
                        continue;
                    }
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            fields.sort(FIELD_NAME_COMPARATOR);
            return fields;
        });
    }

    /**
     * 是否标量类型：直接取值即可（无需递归）
     */
    private static boolean isScalar(Class<?> type) {
        return type.isPrimitive() || CharSequence.class.isAssignableFrom(type) || Number.class.isAssignableFrom(type) || Boolean.class == type || Character.class == type || Enum.class.isAssignableFrom(type) || Date.class.isAssignableFrom(type) || java.time.temporal.Temporal.class.isAssignableFrom(type) || java.util.UUID.class == type;
    }

    /**
     * 标量取值：日期统一取时间戳（避免 toString 带格式/时区差异）
     */
    private static String scalarText(Object value) {
        if (value instanceof Date) {
            return String.valueOf(((Date) value).getTime());
        }
        return String.valueOf(value);
    }
}
