package com.dlz.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/** 初始化前检查数据源。SQLite 内存库始终复用同一条连接。 */
@Configuration(proxyBeanMethods = false)
public class DemoDatabaseConfiguration {
    @Bean
    public HikariDataSource dataSource(Environment environment) {
        String memory = "jdbc:sqlite::memory:";
        boolean docker = environment.acceptsProfiles(Profiles.of("docker"));
        if (docker && environment.acceptsProfiles(Profiles.of("crud-demo"))) {
            throw new IllegalStateException("docker and crud-demo cannot be combined");
        }
        String address = docker ? "0.0.0.0" : "127.0.0.1";
        if (!memory.equals(environment.getProperty("spring.datasource.url"))
                || !address.equals(environment.getProperty("server.address"))) {
            throw new IllegalStateException(docker
                    ? "docker requires container binding and in-memory SQLite"
                    : "crud-demo requires loopback and in-memory SQLite");
        }
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(memory);
        config.setMaximumPoolSize(1);
        config.setMaxLifetime(0);
        return new HikariDataSource(config);
    }
}
