package com.shy.db.dto;

import java.util.Map;

public class CertOwnImportData {
    private Map<String, Long> keyIdMap;
    private Map<String, String> keyIdphotoMap;

    public CertOwnImportData() {
    }

    public Map<String, Long> getKeyIdMap() {
        return this.keyIdMap;
    }

    public Map<String, String> getKeyIdphotoMap() {
        return this.keyIdphotoMap;
    }

    public void setKeyIdMap(final Map<String, Long> keyIdMap) {
        this.keyIdMap = keyIdMap;
    }

    public void setKeyIdphotoMap(final Map<String, String> keyIdphotoMap) {
        this.keyIdphotoMap = keyIdphotoMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertOwnImportData)) return false;
        final CertOwnImportData other = (CertOwnImportData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$keyIdMap = this.getKeyIdMap();
        final Object other$keyIdMap = other.getKeyIdMap();
        if (this$keyIdMap == null ? other$keyIdMap != null : !this$keyIdMap.equals(other$keyIdMap)) return false;
        final Object this$keyIdphotoMap = this.getKeyIdphotoMap();
        final Object other$keyIdphotoMap = other.getKeyIdphotoMap();
        if (this$keyIdphotoMap == null ? other$keyIdphotoMap != null : !this$keyIdphotoMap.equals(other$keyIdphotoMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertOwnImportData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $keyIdMap = this.getKeyIdMap();
        result = result * PRIME + ($keyIdMap == null ? 43 : $keyIdMap.hashCode());
        final Object $keyIdphotoMap = this.getKeyIdphotoMap();
        result = result * PRIME + ($keyIdphotoMap == null ? 43 : $keyIdphotoMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertOwnImportData(keyIdMap=" + this.getKeyIdMap() + ", keyIdphotoMap=" + this.getKeyIdphotoMap() + ")";
    }
}
