package com.shy.common.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author lxl
 * @Description
 * @createTime 2023年01月29日 16:11:00
 */
public class Pair<K,V> implements Serializable {

    private final K key;

    public K getKey() { return key; }

    private final V value;

    public V getValue() { return value; }

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String toString() {
        return key + "=" + value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Pair<?, ?> pair = (Pair<?, ?>) o;
        return Objects.equals(key, pair.key) && Objects.equals(value, pair.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key);
    }
}
