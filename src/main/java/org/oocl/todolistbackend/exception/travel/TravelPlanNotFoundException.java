package org.oocl.todolistbackend.exception.travel;

// Pattern: Specific Exception (Domain Exception)
// XP: 异常类型化，便于处理
public class TravelPlanNotFoundException extends TravelPlanException {
    public TravelPlanNotFoundException(Long id) {
        super("旅行计划不存在，ID: " + id);
    }
    
    public TravelPlanNotFoundException(String message) {
        super(message);
    }
}
