package com.pool.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "services")
public record GatewayProperties(String authUrl, String ticketUrl, String poolUrl) {
}
