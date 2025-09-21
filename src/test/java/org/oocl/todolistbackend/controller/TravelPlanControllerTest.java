package org.oocl.todolistbackend.controller;

// Pattern: Integration Test (TDD)
// XP: 测试金字塔 - 集成测试验证API契约
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.oocl.todolistbackend.pojo.dto.TravelPlanRequest;
import org.oocl.todolistbackend.pojo.dto.TravelPlanResponse;
import org.oocl.todolistbackend.service.TravelPlanService;
import org.oocl.todolistbackend.exception.travel.TravelPlanException;
import org.oocl.todolistbackend.exception.travel.TravelPlanNotFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TravelPlanController.class)
class TravelPlanControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TravelPlanService travelPlanService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void createTravelPlan_WithValidRequest_ShouldReturnCreated() throws Exception {
        // Given
        TravelPlanRequest request = new TravelPlanRequest();
        request.setDestination("北京");
        request.setTravelDays(3);
        request.setPreferences(Arrays.asList("文化历史", "美食购物"));
        
        TravelPlanResponse response = TravelPlanResponse.builder()
            .id(1L)
            .destination("北京")
            .travelDays(3)
            .preferences(Arrays.asList("文化历史", "美食购物"))
            .summary("目的地：北京，3天行程，偏好：文化历史、美食购物")
            .createdAt(LocalDateTime.now())
            .build();
        
        when(travelPlanService.createTravelPlan(any(TravelPlanRequest.class))).thenReturn(response);
        
        // When & Then
        mockMvc.perform(post("/api/travel-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.destination").value("北京"))
                .andExpect(jsonPath("$.travelDays").value(3))
                .andExpect(jsonPath("$.preferences").isArray())
                .andExpect(jsonPath("$.summary").value("目的地：北京，3天行程，偏好：文化历史、美食购物"));
    }
    
    @Test
    void createTravelPlan_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        TravelPlanRequest request = new TravelPlanRequest();
        request.setDestination(""); // 无效：空目的地
        request.setTravelDays(3);
        request.setPreferences(Arrays.asList("文化历史"));
        
        when(travelPlanService.createTravelPlan(any(TravelPlanRequest.class)))
            .thenThrow(new TravelPlanException("无效的旅行计划请求"));
        
        // When & Then
        mockMvc.perform(post("/api/travel-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void getAllTravelPlans_ShouldReturnOk() throws Exception {
        // Given
        List<TravelPlanResponse> plans = Arrays.asList(
            TravelPlanResponse.builder()
                .id(1L)
                .destination("北京")
                .travelDays(3)
                .preferences(Arrays.asList("文化历史"))
                .summary("目的地：北京，3天行程，偏好：文化历史")
                .createdAt(LocalDateTime.now())
                .build()
        );
        
        when(travelPlanService.getAllTravelPlans()).thenReturn(plans);
        
        // When & Then
        mockMvc.perform(get("/api/travel-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].destination").value("北京"));
    }
    
    @Test
    void getTravelPlanById_WithExistingId_ShouldReturnOk() throws Exception {
        // Given
        TravelPlanResponse response = TravelPlanResponse.builder()
            .id(1L)
            .destination("北京")
            .travelDays(3)
            .preferences(Arrays.asList("文化历史"))
            .summary("目的地：北京，3天行程，偏好：文化历史")
            .createdAt(LocalDateTime.now())
            .build();
        
        when(travelPlanService.getTravelPlanById(1L)).thenReturn(response);
        
        // When & Then
        mockMvc.perform(get("/api/travel-plans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.destination").value("北京"));
    }
    
    @Test
    void getTravelPlanById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        // Given
        when(travelPlanService.getTravelPlanById(999L))
            .thenThrow(new TravelPlanNotFoundException(999L));
        
        // When & Then
        mockMvc.perform(get("/api/travel-plans/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void searchByDestination_ShouldReturnOk() throws Exception {
        // Given
        List<TravelPlanResponse> plans = Arrays.asList(
            TravelPlanResponse.builder()
                .id(1L)
                .destination("北京")
                .travelDays(3)
                .preferences(Arrays.asList("文化历史"))
                .summary("目的地：北京，3天行程，偏好：文化历史")
                .createdAt(LocalDateTime.now())
                .build()
        );
        
        when(travelPlanService.searchByDestination("北京")).thenReturn(plans);
        
        // When & Then
        mockMvc.perform(get("/api/travel-plans/search?destination=北京"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].destination").value("北京"));
    }
}
