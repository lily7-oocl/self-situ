package org.oocl.todolistbackend.service;

// Pattern: Service Layer (DDD)
// XP: 业务逻辑集中，单一职责
import org.oocl.todolistbackend.pojo.TravelPlan;
import org.oocl.todolistbackend.pojo.dto.TravelPlanRequest;
import org.oocl.todolistbackend.pojo.dto.TravelPlanResponse;
import org.oocl.todolistbackend.repository.TravelPlanRepository;
import org.oocl.todolistbackend.exception.travel.TravelPlanException;
import org.oocl.todolistbackend.exception.travel.TravelPlanNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TravelPlanService {
    
    private final TravelPlanRepository travelPlanRepository;
    
    @Autowired
    public TravelPlanService(TravelPlanRepository travelPlanRepository) {
        this.travelPlanRepository = travelPlanRepository;
    }
    
    // 创建旅行计划
    public TravelPlanResponse createTravelPlan(TravelPlanRequest request) {
        // 业务规则验证
        if (!isValidRequest(request)) {
            throw new TravelPlanException("无效的旅行计划请求");
        }
        
        // 构建领域对象
        TravelPlan travelPlan = TravelPlan.builder()
            .destination(request.getDestination())
            .travelDays(request.getTravelDays())
            .preferences(request.getPreferences())
            .planContent(generatePlanContent(request))
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        // 持久化
        TravelPlan savedPlan = travelPlanRepository.save(travelPlan);
        
        // 转换为响应DTO
        return convertToResponse(savedPlan);
    }
    
    // 获取所有旅行计划
    @Transactional(readOnly = true)
    public List<TravelPlanResponse> getAllTravelPlans() {
        return travelPlanRepository.findAll()
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    // 根据ID获取旅行计划
    @Transactional(readOnly = true)
    public TravelPlanResponse getTravelPlanById(Long id) {
        return travelPlanRepository.findById(id)
            .map(this::convertToResponse)
            .orElseThrow(() -> new TravelPlanNotFoundException(id));
    }
    
    // 根据目的地搜索
    @Transactional(readOnly = true)
    public List<TravelPlanResponse> searchByDestination(String destination) {
        return travelPlanRepository.findByDestinationContainingIgnoreCase(destination)
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    // 业务方法：验证请求
    private boolean isValidRequest(TravelPlanRequest request) {
        return request != null 
            && request.getDestination() != null && !request.getDestination().trim().isEmpty()
            && request.getTravelDays() != null && request.getTravelDays() > 0
            && request.getPreferences() != null && !request.getPreferences().isEmpty();
    }
    
    // 业务方法：生成计划内容（这里简化实现，实际可以集成AI服务）
    private String generatePlanContent(TravelPlanRequest request) {
        StringBuilder content = new StringBuilder();
        content.append("=== ").append(request.getDestination()).append(" ").append(request.getTravelDays()).append("天旅行计划 ===\n\n");
        
        for (int day = 1; day <= request.getTravelDays(); day++) {
            content.append("第").append(day).append("天：\n");
            content.append("- 上午：根据您的偏好安排活动\n");
            content.append("- 下午：探索当地特色\n");
            content.append("- 晚上：体验当地文化\n\n");
        }
        
        content.append("偏好活动：").append(String.join("、", request.getPreferences())).append("\n");
        content.append("温馨提示：请根据实际情况调整行程安排");
        
        return content.toString();
    }
    
    // 转换方法：领域对象 -> 响应DTO
    private TravelPlanResponse convertToResponse(TravelPlan travelPlan) {
        return TravelPlanResponse.builder()
            .id(travelPlan.getId())
            .destination(travelPlan.getDestination())
            .travelDays(travelPlan.getTravelDays())
            .preferences(travelPlan.getPreferences())
            .planContent(travelPlan.getPlanContent())
            .summary(travelPlan.generateSummary())
            .createdAt(travelPlan.getCreatedAt())
            .build();
    }
}
