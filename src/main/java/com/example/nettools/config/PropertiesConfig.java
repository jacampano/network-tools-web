package com.example.nettools.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CommandExecutionProperties.class)
public class PropertiesConfig {
}
