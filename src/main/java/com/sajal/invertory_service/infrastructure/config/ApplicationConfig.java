package com.sajal.invertory_service.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuration class for enabling various Spring features.
 * This follows the configuration separation principle.
 */
@Configuration
@EnableRetry
@EnableTransactionManagement
public class ApplicationConfig {

    // Additional configuration beans can be added here as needed
}
