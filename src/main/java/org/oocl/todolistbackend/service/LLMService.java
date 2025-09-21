package org.oocl.todolistbackend.service;

// Pattern: External Service (Port Adapter)
// XP: 外部服务隔离 - LLM调用抽象
import org.oocl.todolistbackend.pojo.RouteDetail;
import org.oocl.todolistbackend.pojo.TravelItinerary;
import org.oocl.todolistbackend.pojo.dto.TravelPlanRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LLMService {
    
    // 模拟LLM调用生成旅行路线
    // 实际项目中这里会调用真实的LLM API（如OpenAI、Claude等）
    public TravelItinerary generateTravelItinerary(TravelPlanRequest request) {
        // 模拟LLM处理时间
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        List<RouteDetail> routes = new ArrayList<>();
        
        // 根据目的地和偏好生成路线
        for (int day = 1; day <= request.getTravelDays(); day++) {
            RouteDetail route = generateDayRoute(request.getDestination(), day, request.getPreferences());
            routes.add(route);
        }
        
        return TravelItinerary.builder()
            .destination(request.getDestination())
            .travelDays(request.getTravelDays())
            .preferences(request.getPreferences())
            .routes(routes)
            .notes(generateNotes(request.getDestination(), request.getPreferences()))
            .createdAt(java.time.LocalDateTime.now())
            .updatedAt(java.time.LocalDateTime.now())
            .build();
    }
    
    private RouteDetail generateDayRoute(String destination, int day, List<String> preferences) {
        List<String> attractions = getAttractionsByDay(destination, day, preferences);
        List<RouteDetail.Coordinate> coordinates = generateCoordinates(destination, day, attractions);
        Double totalDistance = calculateTotalDistance(coordinates);
        
        return RouteDetail.builder()
            .day(day)
            .location(destination + "市")
            .attractions(attractions)
            .totalDistance(totalDistance)
            .routeColor(getRouteColor(day))
            .coordinates(coordinates)
            .build();
    }
    
    private List<String> getAttractionsByDay(String destination, int day, List<String> preferences) {
        Map<String, List<List<String>>> destinationAttractions = getDestinationAttractions();
        List<List<String>> allAttractions = destinationAttractions.getOrDefault(destination, getDefaultAttractions());
        
        if (day <= allAttractions.size()) {
            return allAttractions.get(day - 1);
        }
        return new ArrayList<>();
    }
    
    private Map<String, List<List<String>>> getDestinationAttractions() {
        Map<String, List<List<String>>> attractions = new HashMap<>();
        
        // 珠海景点
        attractions.put("珠海", Arrays.asList(
            Arrays.asList("圆明新园", "富华里", "珠海普陀寺", "海天驿站景观栈道", "海天公园", "优特汇购物中心"),
            Arrays.asList("珠海博物馆", "珠海大剧院", "香炉湾沙滩", "珠海渔女", "爱情邮局", "情侣路")
        ));
        
        // 北京景点
        attractions.put("北京", Arrays.asList(
            Arrays.asList("天安门广场", "故宫博物院", "景山公园", "北海公园", "王府井大街"),
            Arrays.asList("八达岭长城", "明十三陵", "鸟巢", "水立方", "奥林匹克公园"),
            Arrays.asList("颐和园", "圆明园", "清华大学", "北京大学", "中关村")
        ));
        
        // 上海景点
        attractions.put("上海", Arrays.asList(
            Arrays.asList("外滩", "南京路步行街", "豫园", "城隍庙", "田子坊"),
            Arrays.asList("东方明珠", "上海中心大厦", "陆家嘴", "迪士尼乐园", "新天地")
        ));
        
        return attractions;
    }
    
    private List<List<String>> getDefaultAttractions() {
        return Arrays.asList(
            Arrays.asList("市中心景点1", "市中心景点2", "市中心景点3"),
            Arrays.asList("郊区景点1", "郊区景点2", "郊区景点3")
        );
    }
    
    private List<RouteDetail.Coordinate> generateCoordinates(String destination, int day, List<String> attractions) {
        List<RouteDetail.Coordinate> coordinates = new ArrayList<>();
        
        // 模拟坐标生成（实际应该调用地图API获取真实坐标）
        Map<String, Map<String, Double>> destinationCoords = getDestinationCoordinates();
        Map<String, Double> baseCoords = destinationCoords.getOrDefault(destination, getDefaultCoordinates());
        
        double baseLat = baseCoords.get("lat");
        double baseLng = baseCoords.get("lng");
        
        for (int i = 0; i < attractions.size(); i++) {
            String attraction = attractions.get(i);
            double lat = baseLat + (Math.random() - 0.5) * 0.1;
            double lng = baseLng + (Math.random() - 0.5) * 0.1;
            
            coordinates.add(RouteDetail.Coordinate.builder()
                .latitude(lat)
                .longitude(lng)
                .name(attraction)
                .description("第" + day + "天景点：" + attraction)
                .build());
        }
        
        return coordinates;
    }
    
    private Map<String, Map<String, Double>> getDestinationCoordinates() {
        Map<String, Map<String, Double>> coords = new HashMap<>();
        
        coords.put("珠海", Map.of("lat", 22.2707, "lng", 113.5764));
        coords.put("北京", Map.of("lat", 39.9042, "lng", 116.4074));
        coords.put("上海", Map.of("lat", 31.2304, "lng", 121.4737));
        
        return coords;
    }
    
    private Map<String, Double> getDefaultCoordinates() {
        return Map.of("lat", 39.9042, "lng", 116.4074); // 默认北京坐标
    }
    
    private Double calculateTotalDistance(List<RouteDetail.Coordinate> coordinates) {
        if (coordinates.size() < 2) return 0.0;
        
        // 简化的距离计算（实际应该使用地图API计算真实路线距离）
        double totalDistance = 0.0;
        for (int i = 1; i < coordinates.size(); i++) {
            double distance = calculateDistance(
                coordinates.get(i-1).getLatitude(), coordinates.get(i-1).getLongitude(),
                coordinates.get(i).getLatitude(), coordinates.get(i).getLongitude()
            );
            totalDistance += distance;
        }
        
        return Math.round(totalDistance * 100.0) / 100.0;
    }
    
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        // 简化的距离计算（实际应该使用更精确的算法）
        return Math.sqrt(Math.pow(lat2 - lat1, 2) + Math.pow(lng2 - lng1, 2)) * 111; // 粗略转换为公里
    }
    
    private String getRouteColor(int day) {
        String[] colors = {"#1890ff", "#52c41a", "#faad14", "#f5222d", "#722ed1"};
        return colors[(day - 1) % colors.length];
    }
    
    private String generateNotes(String destination, List<String> preferences) {
        return String.format("%s拥有丰富的旅游资源，从历史文化到现代都市，从自然风光到购物娱乐，应有尽有。根据您的偏好（%s），我们为您精心规划了这条路线。", 
            destination, String.join("、", preferences));
    }
}
