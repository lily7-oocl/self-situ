package org.oocl.todolistbackend.exception.travel;

// Pattern: Custom Exception (Domain Exception)
// XP: 异常也是业务逻辑的一部分
public class TravelPlanException extends RuntimeException {
    public TravelPlanException(String message) {
        super(message);
    }
    
    public TravelPlanException(String message, Throwable cause) {
        super(message, cause);
    }
}
