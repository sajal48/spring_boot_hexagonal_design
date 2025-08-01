package com.sajal.invertory_service.domain.service;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.out.InventoryRepositoryPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.retry.RetryCallback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InventoryDomainService.
 * Tests the core business logic in isolation from infrastructure concerns.
 */
@ExtendWith(MockitoExtension.class)
class InventoryDomainServiceTest {

    @Mock
    private InventoryRepositoryPort inventoryRepositoryPort;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private RetryTemplate retryTemplate;

    @InjectMocks
    private InventoryDomainService inventoryDomainService;

    private Inventory testInventory;

    @BeforeEach
    void setUp() {
        testInventory = Inventory.builder()
                .id(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .version(1L)
                .build();
    }

            @Test
    void updateInventory_ShouldRetryOnTransientFailure() {
        // Setup
        Inventory updateRequest = Inventory.builder()
                .productName("Updated Product")
                .sku("TEST-001")
                .quantity(50)
                .price(new BigDecimal("39.99"))
                .build();

        when(inventoryRepositoryPort.findById(1L))
                .thenReturn(Optional.of(testInventory));

        // First save call fails with optimistic lock error, second succeeds
        when(inventoryRepositoryPort.save(any(Inventory.class)))
                .thenThrow(new OptimisticLockingFailureException("Test lock error"))
                .thenReturn(testInventory);

        // Setup retry template to actually retry once
        doAnswer(invocation -> {
            RetryCallback<Inventory, RuntimeException> callback = invocation.getArgument(0);
            try {
                return callback.doWithRetry(null);
            } catch (Exception e) {
                // Retry once
                return callback.doWithRetry(null);
            }
        }).when(retryTemplate).execute(any(RetryCallback.class));

        // When
        Inventory result = inventoryDomainService.updateInventory(1L, updateRequest, 1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(testInventory);
        // Verify save was called twice (initial + retry)
        verify(inventoryRepositoryPort, times(2)).save(any(Inventory.class));
    }

    @Test
    void updateInventory_ShouldRespectTransactionTimeout() {
        // Setup
        Inventory updateRequest = Inventory.builder()
                .productName("Updated Product")
                .sku("TEST-001")
                .quantity(50)
                .price(new BigDecimal("39.99"))
                .build();

        when(inventoryRepositoryPort.findById(1L))
                .thenReturn(Optional.of(testInventory));
        when(inventoryRepositoryPort.save(any(Inventory.class)))
                .thenThrow(new RuntimeException("Transaction timeout"));

        // Setup retry template to propagate the error
        when(retryTemplate.execute(any(RetryCallback.class)))
                .thenAnswer(invocation -> {
                    RetryCallback<Inventory, RuntimeException> callback = invocation.getArgument(0);
                    return callback.doWithRetry(null);
                });

        // Execute and verify
        assertThatThrownBy(() -> 
            inventoryDomainService.updateInventory(1L, updateRequest, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Transaction timeout");

        verify(inventoryRepositoryPort).findById(1L);
        verify(inventoryRepositoryPort, atLeastOnce()).save(any(Inventory.class));
    }

    @Test
    void createInventory_ShouldCreateSuccessfully_WhenValidData() {
        // Given
        Inventory newInventory = Inventory.builder()
                .productName("New Product")
                .sku("NEW-001")
                .quantity(50)
                .price(new BigDecimal("19.99"))
                .build();
        
        when(inventoryRepositoryPort.existsBySku("NEW-001")).thenReturn(false);
        when(inventoryRepositoryPort.save(any(Inventory.class))).thenReturn(newInventory);

        Counter counter = mock(Counter.class);
        when(meterRegistry.counter("inventory.operation", "type", "create")).thenReturn(counter);

        // When
        Inventory result = inventoryDomainService.createInventory(newInventory);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSku()).isEqualTo("NEW-001");
        verify(inventoryRepositoryPort).existsBySku("NEW-001");
        verify(inventoryRepositoryPort).save(newInventory);
        verify(counter).increment();
    }

    @Test
    void createInventory_ShouldThrowException_WhenSkuAlreadyExists() {
        // Given
        when(inventoryRepositoryPort.existsBySku("TEST-001")).thenReturn(true);

        Counter counter = mock(Counter.class);
        when(meterRegistry.counter("inventory.operation", "type", "create")).thenReturn(counter);

        // When & Then
        assertThatThrownBy(() -> inventoryDomainService.createInventory(testInventory))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already exists");

        verify(inventoryRepositoryPort).existsBySku("TEST-001");
        verify(inventoryRepositoryPort, never()).save(any());
    }

    @Test
    void getInventoryById_ShouldReturnInventory_WhenExists() {
        // Given
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(testInventory));

        // When
        Inventory result = inventoryDomainService.getInventoryById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(inventoryRepositoryPort).findById(1L);
    }

    @Test
    void getInventoryById_ShouldThrowException_WhenNotExists() {
        // Given
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> inventoryDomainService.getInventoryById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("not found with ID: 1");

        verify(inventoryRepositoryPort).findById(1L);
    }

    @Test
    void getAllInventory_ShouldReturnAllItems() {
        // Given
        List<Inventory> inventoryList = List.of(testInventory);
        when(inventoryRepositoryPort.findAll()).thenReturn(inventoryList);

        // When
        List<Inventory> result = inventoryDomainService.getAllInventory();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(testInventory);
        verify(inventoryRepositoryPort).findAll();
    }

    @Test
    void getAllInventory_WithPagination_ShouldReturnPagedResults() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Inventory> page = new PageImpl<>(List.of(testInventory));
        when(inventoryRepositoryPort.findAll(pageable)).thenReturn(page);

        // When
        Page<Inventory> result = inventoryDomainService.getAllInventory(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(testInventory);
        verify(inventoryRepositoryPort).findAll(pageable);
    }

    @Test
    void reduceInventoryQuantity_ShouldReduceSuccessfully_WhenSufficientStock() {
        // Given
        when(inventoryRepositoryPort.findById(1L)).thenReturn(Optional.of(testInventory));
        when(inventoryRepositoryPort.save(any(Inventory.class))).thenReturn(testInventory);

        // When
        Inventory result = inventoryDomainService.reduceInventoryQuantity(1L, 10);

        // Then
        assertThat(result).isNotNull();
        verify(inventoryRepositoryPort).findById(1L);
        verify(inventoryRepositoryPort).save(testInventory);
    }

    @Test
    void deleteInventory_ShouldDeleteSuccessfully_WhenExists() {
        // Given
        when(inventoryRepositoryPort.existsById(1L)).thenReturn(true);

        // When
        inventoryDomainService.deleteInventory(1L);

        // Then
        verify(inventoryRepositoryPort).existsById(1L);
        verify(inventoryRepositoryPort).deleteById(1L);
    }

    @Test
    void deleteInventory_ShouldThrowException_WhenNotExists() {
        // Given
        when(inventoryRepositoryPort.existsById(1L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> inventoryDomainService.deleteInventory(1L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(inventoryRepositoryPort).existsById(1L);
        verify(inventoryRepositoryPort, never()).deleteById(any());
    }
}
