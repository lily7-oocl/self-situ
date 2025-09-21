package org.oocl.todolistbackend.repository;

// Pattern: Repository (DDD)
// XP: 接口第一 - 定义数据访问契约
import org.oocl.todolistbackend.pojo.TravelPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelPlanRepository extends JpaRepository<TravelPlan, Long> {
    
    // 根据目的地查找旅行计划
    List<TravelPlan> findByDestinationContainingIgnoreCase(String destination);
}
