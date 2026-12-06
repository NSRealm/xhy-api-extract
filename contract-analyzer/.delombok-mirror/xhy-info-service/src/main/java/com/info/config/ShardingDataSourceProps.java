package com.info.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;

@Component
@ConfigurationProperties(prefix = "spring.datasource")
public class ShardingDataSourceProps {
    private String jdbcUrl;
    private String username;
    private String password;
    private String driverClassName = "com.mysql.cj.jdbc.Driver";
    private HikariPoolConfig hikari = new HikariPoolConfig();

    public DataSource assembleDataSource() {
        HikariDataSource master = new HikariDataSource();
        master.setJdbcUrl(getJdbcUrl());
        master.setUsername(getUsername());
        master.setPassword(getPassword());
        master.setDriverClassName(getDriverClassName());
        master.setMinimumIdle(getHikari().getMinimumIdle());
        master.setMaximumPoolSize(getHikari().getMaximumPoolSize());
        master.setConnectionTimeout(getHikari().getConnectionTimeout());
        master.setIdleTimeout(getHikari().getIdleTimeout());
        master.setMaxLifetime(getHikari().getMaxLifetime());
        return master;
    }


    public static class HikariPoolConfig {
        private int minimumIdle = 10;
        private int maximumPoolSize = 50;
        private long connectionTimeout = 60000L;
        private long idleTimeout = 60000L;
        private long maxLifetime = 1800000L;

        public HikariPoolConfig() {
        }

        public int getMinimumIdle() {
            return this.minimumIdle;
        }

        public int getMaximumPoolSize() {
            return this.maximumPoolSize;
        }

        public long getConnectionTimeout() {
            return this.connectionTimeout;
        }

        public long getIdleTimeout() {
            return this.idleTimeout;
        }

        public long getMaxLifetime() {
            return this.maxLifetime;
        }

        public void setMinimumIdle(final int minimumIdle) {
            this.minimumIdle = minimumIdle;
        }

        public void setMaximumPoolSize(final int maximumPoolSize) {
            this.maximumPoolSize = maximumPoolSize;
        }

        public void setConnectionTimeout(final long connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
        }

        public void setIdleTimeout(final long idleTimeout) {
            this.idleTimeout = idleTimeout;
        }

        public void setMaxLifetime(final long maxLifetime) {
            this.maxLifetime = maxLifetime;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ShardingDataSourceProps.HikariPoolConfig)) return false;
            final ShardingDataSourceProps.HikariPoolConfig other = (ShardingDataSourceProps.HikariPoolConfig) o;
            if (!other.canEqual((Object) this)) return false;
            if (this.getMinimumIdle() != other.getMinimumIdle()) return false;
            if (this.getMaximumPoolSize() != other.getMaximumPoolSize()) return false;
            if (this.getConnectionTimeout() != other.getConnectionTimeout()) return false;
            if (this.getIdleTimeout() != other.getIdleTimeout()) return false;
            if (this.getMaxLifetime() != other.getMaxLifetime()) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ShardingDataSourceProps.HikariPoolConfig;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            result = result * PRIME + this.getMinimumIdle();
            result = result * PRIME + this.getMaximumPoolSize();
            final long $connectionTimeout = this.getConnectionTimeout();
            result = result * PRIME + (int) ($connectionTimeout >>> 32 ^ $connectionTimeout);
            final long $idleTimeout = this.getIdleTimeout();
            result = result * PRIME + (int) ($idleTimeout >>> 32 ^ $idleTimeout);
            final long $maxLifetime = this.getMaxLifetime();
            result = result * PRIME + (int) ($maxLifetime >>> 32 ^ $maxLifetime);
            return result;
        }

        @Override
        public String toString() {
            return "ShardingDataSourceProps.HikariPoolConfig(minimumIdle=" + this.getMinimumIdle() + ", maximumPoolSize=" + this.getMaximumPoolSize() + ", connectionTimeout=" + this.getConnectionTimeout() + ", idleTimeout=" + this.getIdleTimeout() + ", maxLifetime=" + this.getMaxLifetime() + ")";
        }
    }

    public ShardingDataSourceProps() {
    }

    public String getJdbcUrl() {
        return this.jdbcUrl;
    }

    public String getUsername() {
        return this.username;
    }

    public String getPassword() {
        return this.password;
    }

    public String getDriverClassName() {
        return this.driverClassName;
    }

    public HikariPoolConfig getHikari() {
        return this.hikari;
    }

    public void setJdbcUrl(final String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setDriverClassName(final String driverClassName) {
        this.driverClassName = driverClassName;
    }

    public void setHikari(final HikariPoolConfig hikari) {
        this.hikari = hikari;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ShardingDataSourceProps)) return false;
        final ShardingDataSourceProps other = (ShardingDataSourceProps) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jdbcUrl = this.getJdbcUrl();
        final Object other$jdbcUrl = other.getJdbcUrl();
        if (this$jdbcUrl == null ? other$jdbcUrl != null : !this$jdbcUrl.equals(other$jdbcUrl)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$driverClassName = this.getDriverClassName();
        final Object other$driverClassName = other.getDriverClassName();
        if (this$driverClassName == null ? other$driverClassName != null : !this$driverClassName.equals(other$driverClassName)) return false;
        final Object this$hikari = this.getHikari();
        final Object other$hikari = other.getHikari();
        if (this$hikari == null ? other$hikari != null : !this$hikari.equals(other$hikari)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ShardingDataSourceProps;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jdbcUrl = this.getJdbcUrl();
        result = result * PRIME + ($jdbcUrl == null ? 43 : $jdbcUrl.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $driverClassName = this.getDriverClassName();
        result = result * PRIME + ($driverClassName == null ? 43 : $driverClassName.hashCode());
        final Object $hikari = this.getHikari();
        result = result * PRIME + ($hikari == null ? 43 : $hikari.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ShardingDataSourceProps(jdbcUrl=" + this.getJdbcUrl() + ", username=" + this.getUsername() + ", password=" + this.getPassword() + ", driverClassName=" + this.getDriverClassName() + ", hikari=" + this.getHikari() + ")";
    }
}
