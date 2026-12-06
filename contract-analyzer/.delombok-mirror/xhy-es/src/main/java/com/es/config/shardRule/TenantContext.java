package com.es.config.shardRule;

public class TenantContext {
    
    private static final ThreadLocal<Integer> currentShId = new ThreadLocal<>();
    
    public static Integer getCurrentShId() {
        return currentShId.get();
    }
    
    public static void setCurrentShId(Integer shId) {
        currentShId.set(shId);
    }
    
    public static void clear() {
        currentShId.remove();
    }
}