package com.info.config.shardRule;

import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;
import java.util.ArrayList;
import java.util.Collection;

public class XhyInfoSetRule implements StandardShardingAlgorithm<Integer> {
    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Integer> shardingValue) {
        Integer shId = shardingValue.getValue();
        String tableSuffix = shId == 500 ? "_" + shId : "_" + 0;
        for (String tableName : availableTargetNames) {
            if (tableName.endsWith(tableSuffix)) {
                return tableName;
            }
        }
        throw new IllegalArgumentException("未找到对应的表");
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, RangeShardingValue<Integer> shardingValue) {
        return new ArrayList<>(availableTargetNames);
    }

    @Override
    public String getType() {
        return "XHY_INFO_SET";
    }

    public XhyInfoSetRule() {
    }
}
