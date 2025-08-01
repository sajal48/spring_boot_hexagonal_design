package com.sajal.invertory_service.infrastructure.adapter.in.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.in.InventoryServicePort;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.CreateInventoryRequestDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.InventoryResponseDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.UpdateInventoryRequestDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.mapper.InventoryMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for InventoryController.
 * Tests the primary adapter (REST controller) in the hexagonal architecture.
 */
@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InventoryServicePort inventoryServicePort;

    @MockitoBean
    private InventoryMapper inventoryMapper;

    @Test
    void createInventory_ShouldReturnCreated_WhenValidRequest() throws Exception {
        // Given
        CreateInventoryRequestDto requestDto = CreateInventoryRequestDto.builder()
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        Inventory domainInventory = Inventory.builder()
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        Inventory savedInventory = Inventory.builder()
                .id(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .version(1L)
                .createdDate(LocalDateTime.now())
                .lastUpdatedDate(LocalDateTime.now())
                .build();

        when(inventoryMapper.toDomain(requestDto)).thenReturn(domainInventory);
        when(inventoryServicePort.createInventory(domainInventory)).thenReturn(savedInventory);
        when(inventoryMapper.toResponseDto(savedInventory)).thenReturn(any());

        // When & Then
        mockMvc.perform(post("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(header().exists("ETag"));

        verify(inventoryServicePort).createInventory(domainInventory);
    }

    @Test
    void createInventory_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        CreateInventoryRequestDto invalidRequest = CreateInventoryRequestDto.builder()
                .productName("") // Invalid: empty name
                .sku("TEST-001")
                .quantity(-1) // Invalid: negative quantity
                .price(new BigDecimal("-10.00")) // Invalid: negative price
                .build();

        // When & Then
        mockMvc.perform(post("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));

        verify(inventoryServicePort, never()).createInventory(any());
    }

    @Test
    void getAllInventory_ShouldReturnInventoryList_WhenNoParams() throws Exception {
        // Given
        Inventory inventory = Inventory.builder()
                .id(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        when(inventoryServicePort.getTotalCount()).thenReturn(5L);
        when(inventoryServicePort.getAllInventory()).thenReturn(List.of(inventory));
        when(inventoryMapper.toResponseDtoList(any())).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(inventoryServicePort).getAllInventory();
    }

    @Test
    void getAllInventory_ShouldReturnPaginatedResults_WhenPaginationParams() throws Exception {
        // Given
        Inventory inventory = Inventory.builder()
                .id(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .build();

        Page<Inventory> page = new PageImpl<>(List.of(inventory), PageRequest.of(0, 10), 25);

        when(inventoryServicePort.getTotalCount()).thenReturn(25L);
        when(inventoryServicePort.getAllInventory(any())).thenReturn(page);
        when(inventoryMapper.toResponseDtoList(any())).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/inventory")
                .param("page", "0")
                .param("size", "10")
                .param("sort", "productName,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.totalElements").value(25))
                .andExpect(jsonPath("$.data.totalPages").value(3));

        verify(inventoryServicePort).getAllInventory(any());
    }

    @Test
    void getInventoryById_ShouldReturnInventory_WhenExists() throws Exception {
        // Given
        Inventory inventory = Inventory.builder()
                .id(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .quantity(100)
                .price(new BigDecimal("29.99"))
                .version(1L)
                .build();

        when(inventoryServicePort.getInventoryById(1L)).thenReturn(inventory);
        when(inventoryMapper.toResponseDto(inventory)).thenReturn(any());

        // When & Then
        mockMvc.perform(get("/api/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(header().exists("ETag"));

        verify(inventoryServicePort).getInventoryById(1L);
    }

    @Test
    void getInventoryById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        // Given
        when(inventoryServicePort.getInventoryById(1L))
                .thenThrow(new EntityNotFoundException("Inventory not found with ID: 1"));

        // When & Then
        mockMvc.perform(get("/api/inventory/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("ERROR"));

        verify(inventoryServicePort).getInventoryById(1L);
    }

    @Test
    void updateInventory_ShouldReturnUpdated_WhenValidRequest() throws Exception {
        // Given
        UpdateInventoryRequestDto requestDto = UpdateInventoryRequestDto.builder()
                .productName("Updated Product")
                .sku("UPDATED-001")
                .quantity(150)
                .price(new BigDecimal("39.99"))
                .build();

        Inventory updatedInventory = Inventory.builder()
                .id(1L)
                .productName("Updated Product")
                .sku("UPDATED-001")
                .quantity(150)
                .price(new BigDecimal("39.99"))
                .version(2L)
                .build();

        Inventory mappedInventory = Inventory.builder()
                .productName("Updated Product")
                .sku("UPDATED-001")
                .quantity(150)
                .price(new BigDecimal("39.99"))
                .build();
                
        InventoryResponseDto responseDto = InventoryResponseDto.builder()
                .id(1L)
                .productName("Updated Product")
                .sku("UPDATED-001")
                .quantity(150)
                .price(new BigDecimal("39.99"))
                .version(2L)
                .build();

        when(inventoryMapper.toDomain(requestDto)).thenReturn(mappedInventory);
        when(inventoryServicePort.updateInventory(eq(1L), any(Inventory.class), eq(1L))).thenReturn(updatedInventory);
        when(inventoryMapper.toResponseDto(updatedInventory)).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(put("/api/inventory/1")
                .header("If-Match", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(header().exists("ETag"));

        verify(inventoryServicePort).updateInventory(eq(1L), any(), eq(1L));
    }

    @Test
    void deleteInventory_ShouldReturnSuccess_WhenExists() throws Exception {
        // Given
        doNothing().when(inventoryServicePort).deleteInventory(1L);

        // When & Then
        mockMvc.perform(delete("/api/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(inventoryServicePort).deleteInventory(1L);
    }

    @Test
    void deleteInventory_ShouldReturnNotFound_WhenNotExists() throws Exception {
        // Given
        doThrow(new EntityNotFoundException("Inventory not found with ID: 1"))
                .when(inventoryServicePort).deleteInventory(1L);

        // When & Then
        mockMvc.perform(delete("/api/inventory/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("ERROR"));

        verify(inventoryServicePort).deleteInventory(1L);
    }
}
