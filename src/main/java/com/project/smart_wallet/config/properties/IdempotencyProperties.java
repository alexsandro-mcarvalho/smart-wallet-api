package com.project.smart_wallet.config.properties;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "idempotency")
public record IdempotencyProperties(Duration processingTtl, Duration completedTtl) {}
