package cv.vsu.ru.funnelapp.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class ClickHouseConfig {

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.clickhouse.hikari")
    public HikariConfig clickHouseHikariConfig() {
        return new HikariConfig();
    }

    @Bean
    @Primary
    public DataSource clickHouseDataSource(
            HikariConfig clickHouseHikariConfig,
            ClickHouseProperties properties) {

        clickHouseHikariConfig.setJdbcUrl(properties.getUrl());
        clickHouseHikariConfig.setUsername(properties.getUsername());
        clickHouseHikariConfig.setPassword(properties.getPassword());
        clickHouseHikariConfig.setDriverClassName(properties.getDriverClassName());

        // ClickHouse specific settings
        clickHouseHikariConfig.addDataSourceProperty("socket_timeout", "300000");
        clickHouseHikariConfig.addDataSourceProperty("connect_timeout", "10000");

        return new HikariDataSource(clickHouseHikariConfig);
    }

    @Bean
    public JdbcTemplate clickHouseJdbcTemplate(DataSource clickHouseDataSource) {
        return new JdbcTemplate(clickHouseDataSource);
    }
}