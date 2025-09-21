package org.oocl.todolistbackend.controller;

// Pattern: Controller (MVC)
// XP: 接口第一 - RESTful API设计
import org.oocl.todolistbackend.pojo.dto.TravelPlanRequest;
import org.oocl.todolistbackend.pojo.dto.TravelPlanResponse;
import org.oocl.todolistbackend.pojo.TravelItinerary;
import org.oocl.todolistbackend.service.TravelPlanService;
import org.oocl.todolistbackend.service.LLMService;
import org.oocl.todolistbackend.exception.travel.TravelPlanException;
import org.oocl.todolistbackend.exception.travel.TravelPlanNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/travel-plans")
@CrossOrigin(origins = "*")
public class TravelPlanController {
    
    private final TravelPlanService travelPlanService;
    private final LLMService llmService;
    
    @Autowired
    public TravelPlanController(TravelPlanService travelPlanService, LLMService llmService) {
        this.travelPlanService = travelPlanService;
        this.llmService = llmService;
    }
    
    // 创建旅行计划
    @PostMapping
    public ResponseEntity<TravelPlanResponse> createTravelPlan(@Valid @RequestBody TravelPlanRequest request) {
        try {
            TravelPlanResponse response = travelPlanService.createTravelPlan(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (TravelPlanException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 获取所有旅行计划
    @GetMapping
    public ResponseEntity<List<TravelPlanResponse>> getAllTravelPlans() {
        try {
            List<TravelPlanResponse> plans = travelPlanService.getAllTravelPlans();
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 根据ID获取旅行计划
    @GetMapping("/{id}")
    public ResponseEntity<TravelPlanResponse> getTravelPlanById(@PathVariable Long id) {
        try {
            TravelPlanResponse plan = travelPlanService.getTravelPlanById(id);
            return ResponseEntity.ok(plan);
        } catch (TravelPlanNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 根据目的地搜索
    @GetMapping("/search")
    public ResponseEntity<List<TravelPlanResponse>> searchByDestination(@RequestParam String destination) {
        try {
            List<TravelPlanResponse> plans = travelPlanService.searchByDestination(destination);
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 生成旅行路线详情
    @PostMapping("/generate-itinerary")
    public ResponseEntity<TravelItinerary> generateItinerary(@Valid @RequestBody TravelPlanRequest request) {
        try {
            TravelItinerary itinerary = llmService.generateTravelItinerary(request);
            return ResponseEntity.ok(itinerary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
