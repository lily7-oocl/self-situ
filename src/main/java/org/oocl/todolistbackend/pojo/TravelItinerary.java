package org.oocl.todolistbackend.pojo;

// Pattern: Aggregate Root (DDD)
// XP: 旅行行程聚合根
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
public class TravelItinerary {
    private Long id;
    private String destination;
    private Integer travelDays;
    private List<String> preferences;
    private List<RouteDetail> routes;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 业务方法：获取总距离
    public Double getTotalDistance() {
        return routes.stream()
            .mapToDouble(RouteDetail::getTotalDistance)
            .sum();
    }
    
    // 业务方法：获取所有景点
    public List<String> getAllAttractions() {
        return routes.stream()
            .flatMap(route -> route.getAttractions().stream())
            .toList();
    }
}
