package com.sajal.invertory_service.infrastructure.metrics;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.in.InventoryServicePort;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "management.endpoints.web.exposure.include=metrics,prometheus",
    "management.endpoint.metrics.enabled=true"
})
class InventoryMetricsIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MeterRegistry meterRegistry;

    @Autowired
    private InventoryServicePort inventoryService;

    @Test
    void shouldRecordInventoryOperationMetrics() {
        // Create test inventory
        Inventory inventory = Inventory.builder()
                .productName("Test Product")
                .sku("TEST-METRICS-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        inventoryService.createInventory(inventory);

        // Verify inventory.operation.count metric exists and increases
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            Double count = meterRegistry.get("inventory.operation")
                    .tag("type", "create")
                    .counter()
                    .count();
            assertThat(count).isGreaterThan(0.0);
        });

        // Test API endpoint with metrics
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/actuator/metrics/inventory.operation", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("inventory.operation");
    }

    @Test
    void shouldTrackInventoryTransactionTime() {
        // Create test inventory
        Inventory inventory = Inventory.builder()
                .productName("Test Product")
                .sku("TEST-METRICS-002")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        inventoryService.createInventory(inventory);

        // Verify transaction timer metric exists
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            Double sum = meterRegistry.get("inventory.transaction.time")
                    .timer()
                    .totalTime(TimeUnit.SECONDS);
            assertThat(sum).isGreaterThan(0.0);
        });
    }
}
