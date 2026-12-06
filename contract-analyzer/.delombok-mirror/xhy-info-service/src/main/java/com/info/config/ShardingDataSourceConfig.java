package com.info.config;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.mode.repository.standalone.StandalonePersistRepositoryConfiguration;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.StandardShardingStrategyConfiguration;
import org.apache.shardingsphere.single.config.SingleRuleConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Properties;

@Configuration
public class ShardingDataSourceConfig {

    @Resource
    private ShardingDataSourceProps props;

    @Bean
    public DataSource shardingSphereDataSource() throws SQLException {
        Map<String, DataSource> dsMap = new HashMap<>();
        dsMap.put("master", props.assembleDataSource());

        LinkedList<RuleConfiguration> rules = new LinkedList<>();
        rules.add(buildShardingRule());
        rules.add(new SingleRuleConfiguration(Collections.singletonList("master.*"), "master"));

        ModeConfiguration modeConfig = new ModeConfiguration("Standalone",
                new StandalonePersistRepositoryConfiguration("JDBC", new Properties()));
        return ShardingSphereDataSourceFactory.createDataSource(
                "logic_db", modeConfig, dsMap, rules, new Properties());
    }

    private ShardingRuleConfiguration buildShardingRule() {
        ShardingRuleConfiguration config = new ShardingRuleConfiguration();

        ShardingTableRuleConfiguration table = new ShardingTableRuleConfiguration(
                "xhy_info_set", "master.xhy_info_set_$->{[0,500]}");
        table.setTableShardingStrategy(
                new StandardShardingStrategyConfiguration("sh_id", "infoSetRule"));
        config.getTables().add(table);

        Properties algoProps = new Properties();
        algoProps.setProperty("strategy", "STANDARD");
        algoProps.setProperty("algorithmClassName",
                "com.info.config.shardRule.XhyInfoSetRule");
        config.getShardingAlgorithms().put("infoSetRule",
                new AlgorithmConfiguration("CLASS_BASED", algoProps));

        return config;
    }
}
