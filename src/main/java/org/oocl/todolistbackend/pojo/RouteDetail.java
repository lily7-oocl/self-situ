package org.oocl.todolistbackend.pojo;

// Pattern: Value Object (DDD)
// XP: 简单设计 - 路线详情值对象
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDetail {
    private Integer day;
    private String location;
    private List<String> attractions;
    private Double totalDistance;
    private String routeColor;
    private List<Coordinate> coordinates;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Coordinate {
        private Double latitude;
        private Double longitude;
        private String name;
        private String description;
    }
}
