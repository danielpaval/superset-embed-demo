package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "superset")
@Data
public class SupersetProperties {
    private String domain;
    private String username;
    private String password;
    private String dashboardId;
}

