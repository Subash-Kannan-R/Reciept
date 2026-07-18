package com.kfurban.dhanam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single-schema, read-only report service. Spring Boot auto-configures the
 * DataSource + JdbcTemplate from spring.datasource.* in application.properties
 * (spring-boot-starter-jdbc on the classpath, no JPA involved).
 */
@SpringBootApplication
public class DhanamApplication {
    public static void main(String[] args) {
        SpringApplication.run(DhanamApplication.class, args);
    }
}
