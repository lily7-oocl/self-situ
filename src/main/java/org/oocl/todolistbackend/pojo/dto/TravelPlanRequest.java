package org.oocl.todolistbackend.pojo.dto;

// Pattern: DTO (Data Transfer Object)
// XP: 接口第一 - API契约先定义，再实现
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelPlanRequest {
    @NotBlank(message = "目的地不能为空")
    private String destination;
    
    @NotNull(message = "旅行天数不能为空")
    @Min(value = 1, message = "旅行天数必须大于0")
    private Integer travelDays;
    
    @NotEmpty(message = "旅行偏好不能为空")
    private List<String> preferences;
}
