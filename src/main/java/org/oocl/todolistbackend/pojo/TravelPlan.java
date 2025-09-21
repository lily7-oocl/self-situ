package org.oocl.todolistbackend.pojo;

// Pattern: Domain Entity (DDD)
// XP: Simple Design - 纯POJO，零依赖，揭示意图
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "travel_plans")
public class TravelPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String destination;
    private Integer travelDays;
    private List<String> preferences;
    private String planContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 业务方法：验证旅行计划的有效性
    public boolean isValid() {
        return destination != null && !destination.trim().isEmpty() 
            && travelDays != null && travelDays > 0 
            && preferences != null && !preferences.isEmpty();
    }
    
    // 业务方法：生成计划摘要
    public String generateSummary() {
        return String.format("目的地：%s，%d天行程，偏好：%s", 
            destination, travelDays, String.join("、", preferences));
    }
}
