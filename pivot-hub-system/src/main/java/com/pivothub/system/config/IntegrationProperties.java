package com.pivothub.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "integrations")
@Data
public class IntegrationProperties {
    private String ymSecret;
}
