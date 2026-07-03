package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.UpdateEventTransport;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@AutoConfiguration(beforeName = "com.github.khopland.sseupdate.autoconfigure.SseUpdateAutoConfiguration")
@ConditionalOnClass({DataSource.class, JdbcTemplate.class})
@ConditionalOnBean(DataSource.class)
@ConditionalOnMissingBean(UpdateEventTransport.class)
@ConditionalOnProperty(prefix = "sse.update", name = "transport", havingValue = "jdbc")
@EnableConfigurationProperties(SseUpdateJdbcProperties.class)
public class JdbcTransportAutoConfiguration {
    @Bean
    JdbcUpdateEventTransport jdbcUpdateEventTransport(
            DataSource dataSource,
            SseUpdateJdbcProperties properties
    ) {
        if (properties.isInitializeSchema()) {
            JdbcUpdateSchema.initialize(dataSource);
        }
        return new JdbcUpdateEventTransport(dataSource, properties);
    }
}
