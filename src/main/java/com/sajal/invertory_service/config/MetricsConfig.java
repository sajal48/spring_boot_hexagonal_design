package com.sajal.invertory_service.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }

    @Bean
    public Counter inventoryOperationCounter(MeterRegistry registry) {
        return Counter.builder("inventory.operation")
                .tag("type", "create")
                .description("Number of inventory operations")
                .register(registry);
    }
}
