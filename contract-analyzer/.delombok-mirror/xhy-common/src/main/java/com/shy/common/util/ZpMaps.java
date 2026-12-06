package com.shy.common.util;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author jwb
 * @date 2021/09/30 10:32 上午
 */
public final class ZpMaps {
    private ZpMaps() {
    }

    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private static final int MAXIMUM_CAPACITY_HASH_MAP = 1 << 30;

    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    private static final int DEFAULT_CAPACITY = 16;

    /**
     * 返回预期容量的HashMap
     *
     * @param keyCount 预期key的数量
     * @return 预期容量的HashMap
     */
    public static <K, V> HashMap<K, V> newHashMap(int keyCount) {
        return new HashMap<>(keyCount, DEFAULT_LOAD_FACTOR);
    }

    /**
     * 返回预期容量的Hashtable
     *
     * @param keyCount 预期key的数量
     * @return 预期容量的Hashtable
     */
    public static <K, V> Hashtable<K, V> newHashtable(int keyCount) {
        return newHashtable(keyCount, DEFAULT_LOAD_FACTOR);
    }

    /**
     * 返回预期容量的Hashtable
     *
     * @param keyCount   预期key的数量
     * @param loadFactor 增加因子
     * @return 预期容量的Hashtable
     */
    public static <K, V> Hashtable<K, V> newHashtable(int keyCount, float loadFactor) {
        int initialCapacity = getInitialCapacity(keyCount, loadFactor);
        return new Hashtable<>(initialCapacity, loadFactor);
    }

    /**
     * 返回线程安全的HashMap
     *
     * @return 返回线程安全的HashMap
     */
    public static <K, V> ConcurrentHashMap<K, V> newConcurrentHashMap() {
        return new ConcurrentHashMap<>(DEFAULT_CAPACITY);
    }

    /**
     * 返回线程安全的HashMap
     *
     * @param keyCount 预期key的数量
     * @return 返回线程安全的HashMap
     */
    public static <K, V> ConcurrentHashMap<K, V> newConcurrentHashMap(int keyCount) {
        return new ConcurrentHashMap<>(keyCount);
    }

    private static int getInitialCapacity(int keyCount, float loadFactor) {
        keyCount = Math.max(keyCount, 0);
        keyCount = Math.min(keyCount, MAX_ARRAY_SIZE);
        return (int) (keyCount / loadFactor) + 1;
    }

    private static int tableSizeFor(int cap) {
        int n = cap - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : (n >= MAXIMUM_CAPACITY_HASH_MAP) ? MAXIMUM_CAPACITY_HASH_MAP : n + 1;
    }
}
