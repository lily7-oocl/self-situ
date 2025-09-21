package org.oocl.todolistbackend.service;

// Pattern: Unit Test (TDD)
// XP: 测试是资产 - 先写失败测试，再写实现
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.oocl.todolistbackend.pojo.TravelPlan;
import org.oocl.todolistbackend.pojo.dto.TravelPlanRequest;
import org.oocl.todolistbackend.pojo.dto.TravelPlanResponse;
import org.oocl.todolistbackend.repository.TravelPlanRepository;
import org.oocl.todolistbackend.exception.travel.TravelPlanException;
import org.oocl.todolistbackend.exception.travel.TravelPlanNotFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TravelPlanServiceTest {
    
    @Mock
    private TravelPlanRepository travelPlanRepository;
    
    @InjectMocks
    private TravelPlanService travelPlanService;
    
    private TravelPlanRequest validRequest;
    private TravelPlan savedTravelPlan;
    
    @BeforeEach
    void setUp() {
        validRequest = new TravelPlanRequest();
        validRequest.setDestination("北京");
        validRequest.setTravelDays(3);
        validRequest.setPreferences(Arrays.asList("文化历史", "美食购物"));
        
        savedTravelPlan = TravelPlan.builder()
            .id(1L)
            .destination("北京")
            .travelDays(3)
            .preferences(Arrays.asList("文化历史", "美食购物"))
            .planContent("=== 北京 3天旅行计划 ===")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }
    
    @Test
    void createTravelPlan_WithValidRequest_ShouldReturnResponse() {
        // Given
        when(travelPlanRepository.save(any(TravelPlan.class))).thenReturn(savedTravelPlan);
        
        // When
        TravelPlanResponse response = travelPlanService.createTravelPlan(validRequest);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getDestination()).isEqualTo("北京");
        assertThat(response.getTravelDays()).isEqualTo(3);
        assertThat(response.getPreferences()).containsExactly("文化历史", "美食购物");
        assertThat(response.getSummary()).contains("目的地：北京，3天行程");
        
        verify(travelPlanRepository).save(any(TravelPlan.class));
    }
    
    @Test
    void createTravelPlan_WithNullDestination_ShouldThrowException() {
        // Given
        validRequest.setDestination(null);
        
        // When & Then
        assertThatThrownBy(() -> travelPlanService.createTravelPlan(validRequest))
            .isInstanceOf(TravelPlanException.class)
            .hasMessage("无效的旅行计划请求");
    }
    
    @Test
    void createTravelPlan_WithEmptyDestination_ShouldThrowException() {
        // Given
        validRequest.setDestination("");
        
        // When & Then
        assertThatThrownBy(() -> travelPlanService.createTravelPlan(validRequest))
            .isInstanceOf(TravelPlanException.class)
            .hasMessage("无效的旅行计划请求");
    }
    
    @Test
    void createTravelPlan_WithZeroTravelDays_ShouldThrowException() {
        // Given
        validRequest.setTravelDays(0);
        
        // When & Then
        assertThatThrownBy(() -> travelPlanService.createTravelPlan(validRequest))
            .isInstanceOf(TravelPlanException.class)
            .hasMessage("无效的旅行计划请求");
    }
    
    @Test
    void createTravelPlan_WithEmptyPreferences_ShouldThrowException() {
        // Given
        validRequest.setPreferences(Arrays.asList());
        
        // When & Then
        assertThatThrownBy(() -> travelPlanService.createTravelPlan(validRequest))
            .isInstanceOf(TravelPlanException.class)
            .hasMessage("无效的旅行计划请求");
    }
    
    @Test
    void getAllTravelPlans_ShouldReturnAllPlans() {
        // Given
        List<TravelPlan> plans = Arrays.asList(savedTravelPlan);
        when(travelPlanRepository.findAll()).thenReturn(plans);
        
        // When
        List<TravelPlanResponse> responses = travelPlanService.getAllTravelPlans();
        
        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getDestination()).isEqualTo("北京");
    }
    
    @Test
    void getTravelPlanById_WithExistingId_ShouldReturnPlan() {
        // Given
        when(travelPlanRepository.findById(1L)).thenReturn(Optional.of(savedTravelPlan));
        
        // When
        TravelPlanResponse response = travelPlanService.getTravelPlanById(1L);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDestination()).isEqualTo("北京");
    }
    
    @Test
    void getTravelPlanById_WithNonExistingId_ShouldThrowException() {
        // Given
        when(travelPlanRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> travelPlanService.getTravelPlanById(999L))
            .isInstanceOf(TravelPlanNotFoundException.class)
            .hasMessage("旅行计划不存在，ID: 999");
    }
    
    @Test
    void searchByDestination_ShouldReturnMatchingPlans() {
        // Given
        List<TravelPlan> plans = Arrays.asList(savedTravelPlan);
        when(travelPlanRepository.findByDestinationContainingIgnoreCase("北京")).thenReturn(plans);
        
        // When
        List<TravelPlanResponse> responses = travelPlanService.searchByDestination("北京");
        
        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getDestination()).isEqualTo("北京");
    }
}
