package org.oocl.todolistbackend.pojo.dto;

// Pattern: DTO (Data Transfer Object)
// XP: 简单设计 - 只包含前端需要的数据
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
public class TravelPlanResponse {
    private Long id;
    private String destination;
    private Integer travelDays;
    private List<String> preferences;
    private String planContent;
    private String summary;
    private LocalDateTime createdAt;
}
