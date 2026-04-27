package com.logistics.delivery.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.common.context.UserContext;
import com.logistics.common.exception.BusinessException;
import com.logistics.delivery.algorithm.VehicleRoutingProblem;
import com.logistics.delivery.entity.DeliveryRoute;
import com.logistics.delivery.entity.DeliveryTask;
import com.logistics.delivery.entity.Vehicle;
import com.logistics.delivery.mapper.DeliveryRouteMapper;
import com.logistics.delivery.mapper.DeliveryTaskMapper;
import com.logistics.delivery.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliverySchedulerService {

    private final VehicleMapper vehicleMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryRouteMapper deliveryRouteMapper;
    private final VehicleRoutingProblem vrp;

    private static final DateTimeFormatter ROUTE_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public VehicleRoutingProblem.VRPSolution generateOptimizedRoutes(Long warehouseId) {
        Long tenantId = UserContext.getTenantId() != null ? UserContext.getTenantId() : 1L;

        LambdaQueryWrapper<Vehicle> vehicleQuery = new LambdaQueryWrapper<>();
        vehicleQuery.eq(Vehicle::getTenantId, tenantId);
        vehicleQuery.eq(Vehicle::getStatus, 1);
        List<Vehicle> availableVehicles = vehicleMapper.selectList(vehicleQuery);

        if (availableVehicles.isEmpty()) {
            throw new BusinessException("没有可用的配送车辆");
        }

        LambdaQueryWrapper<DeliveryTask> taskQuery = new LambdaQueryWrapper<>();
        taskQuery.eq(DeliveryTask::getTenantId, tenantId);
        taskQuery.eq(DeliveryTask::getStatus, 1);
        if (warehouseId != null) {
            taskQuery.eq(DeliveryTask::getWarehouseId, warehouseId);
        }
        taskQuery.isNull(DeliveryTask::getVehicleId);
        List<DeliveryTask> pendingTasks = deliveryTaskMapper.selectList(taskQuery);

        if (pendingTasks.isEmpty()) {
            log.info("没有待配送的任务");
            return new VehicleRoutingProblem.VRPSolution(new ArrayList<>(), 0.0, 0.0);
        }

        VehicleRoutingProblem.VRPProblem problem = new VehicleRoutingProblem.VRPProblem();
        
        VehicleRoutingProblem.DeliveryPoint depot = new VehicleRoutingProblem.DeliveryPoint();
        depot.setId(0L);
        depot.setName("仓库");
        depot.setLongitude(BigDecimal.valueOf(116.4074));
        depot.setLatitude(BigDecimal.valueOf(39.9042));
        problem.setDepot(depot);

        List<VehicleRoutingProblem.DeliveryPoint> deliveryPoints = new ArrayList<>();
        for (DeliveryTask task : pendingTasks) {
            VehicleRoutingProblem.DeliveryPoint point = new VehicleRoutingProblem.DeliveryPoint();
            point.setId(task.getId());
            point.setName(task.getCustomerName());
            point.setAddress(task.getCustomerAddress());
            point.setLongitude(task.getLongitude());
            point.setLatitude(task.getLatitude());
            point.setWeight(task.getTotalWeight() != null ? task.getTotalWeight().doubleValue() : 0.0);
            point.setVolume(task.getTotalVolume() != null ? task.getTotalVolume().doubleValue() : 0.0);
            point.setPriority(task.getPriority() != null ? task.getPriority() : 5);
            point.setOrderId(task.getOrderId());
            point.setOrderNo(task.getOrderNo());
            deliveryPoints.add(point);
        }
        problem.setDeliveryPoints(deliveryPoints);

        List<VehicleRoutingProblem.VehicleInfo> vehicles = new ArrayList<>();
        for (Vehicle vehicle : availableVehicles) {
            VehicleRoutingProblem.VehicleInfo v = new VehicleRoutingProblem.VehicleInfo();
            v.setId(vehicle.getId());
            v.setVehicleNo(vehicle.getVehicleNo());
            v.setVehicleName(vehicle.getVehicleName());
            v.setDriverId(vehicle.getDriverId() != null ? Long.parseLong(vehicle.getDriverId()) : null);
            v.setDriverName(vehicle.getDriverName());
            v.setDriverPhone(vehicle.getDriverPhone());
            v.setMaxWeight(vehicle.getMaxWeight() != null ? vehicle.getMaxWeight() : BigDecimal.valueOf(1000));
            v.setMaxVolume(vehicle.getMaxVolume() != null ? vehicle.getMaxVolume() : BigDecimal.valueOf(10));
            v.setMaxOrderCount(vehicle.getMaxOrderCount() != null ? vehicle.getMaxOrderCount() : 20);
            vehicles.add(v);
        }
        problem.setVehicles(vehicles);

        return vrp.solve(problem);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<DeliveryRoute> createRoutesFromSolution(VehicleRoutingProblem.VRPSolution solution, Long warehouseId) {
        Long tenantId = UserContext.getTenantId() != null ? UserContext.getTenantId() : 1L;
        LocalDate today = LocalDate.now();
        String routePrefix = "RT" + today.format(ROUTE_NO_FORMAT);

        List<DeliveryRoute> routes = new ArrayList<>();
        int routeCount = 1;

        for (VehicleRoutingProblem.VRPRoute vrpRoute : solution.getRoutes()) {
            if (vrpRoute.getPoints().isEmpty()) {
                continue;
            }

            DeliveryRoute route = new DeliveryRoute();
            route.setRouteNo(routePrefix + String.format("%03d", routeCount++));
            route.setTenantId(tenantId);
            route.setRouteDate(today);
            route.setVehicleId(vrpRoute.getVehicle().getId());
            route.setVehicleNo(vrpRoute.getVehicle().getVehicleNo());
            route.setDriverId(vrpRoute.getVehicle().getDriverId());
            route.setDriverName(vrpRoute.getVehicle().getDriverName());
            route.setDriverPhone(vrpRoute.getVehicle().getDriverPhone());
            route.setWarehouseId(warehouseId);
            route.setTotalOrderCount(vrpRoute.getPoints().size());
            route.setTotalWeight(BigDecimal.valueOf(vrpRoute.getLoadWeight()));
            route.setTotalVolume(BigDecimal.valueOf(vrpRoute.getLoadVolume()));
            route.setTotalDistance(vrpRoute.getDistance());
            route.setStatus(1);
            route.setPlanDepartureTime(LocalDateTime.now());

            deliveryRouteMapper.insert(route);
            routes.add(route);

            int orderIndex = 1;
            for (VehicleRoutingProblem.DeliveryPoint point : vrpRoute.getPoints()) {
                DeliveryTask task = deliveryTaskMapper.selectById(point.getId());
                if (task != null) {
                    task.setVehicleId(vrpRoute.getVehicle().getId());
                    task.setVehicleNo(vrpRoute.getVehicle().getVehicleNo());
                    task.setDriverId(vrpRoute.getVehicle().getDriverId());
                    task.setDriverName(vrpRoute.getVehicle().getDriverName());
                    task.setDriverPhone(vrpRoute.getVehicle().getDriverPhone());
                    task.setStatus(2);
                    task.setRouteOrder(orderIndex++);
                    task.setDistance(calculateDistanceToNext(point, vrpRoute.getPoints(), orderIndex - 2));
                    deliveryTaskMapper.updateById(task);
                }
            }
        }

        return routes;
    }

    private Double calculateDistanceToNext(VehicleRoutingProblem.DeliveryPoint current, 
                                            List<VehicleRoutingProblem.DeliveryPoint> points, 
                                            int currentIndex) {
        if (currentIndex >= points.size() - 1) {
            return 5.0;
        }
        VehicleRoutingProblem.DeliveryPoint next = points.get(currentIndex + 1);
        if (current.getLongitude() == null || current.getLatitude() == null ||
            next.getLongitude() == null || next.getLatitude() == null) {
            return 10.0;
        }
        
        double dLon = Math.toRadians(next.getLongitude().doubleValue() - current.getLongitude().doubleValue());
        double dLat = Math.toRadians(next.getLatitude().doubleValue() - current.getLatitude().doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(current.getLatitude().doubleValue())) * 
                   Math.cos(Math.toRadians(next.getLatitude().doubleValue())) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371.0 * c;
    }

    public void updateTaskStatus(Long taskId, Integer status) {
        DeliveryTask task = deliveryTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("配送任务不存在");
        }
        task.setStatus(status);
        
        if (status == 3) {
            task.setActualDepartureTime(LocalDateTime.now());
        } else if (status == 4) {
            task.setActualArrivalTime(LocalDateTime.now());
        } else if (status == 5) {
            task.setSignTime(LocalDateTime.now());
        }
        
        deliveryTaskMapper.updateById(task);
    }

    public List<DeliveryTask> getPendingTasks(Long warehouseId) {
        Long tenantId = UserContext.getTenantId() != null ? UserContext.getTenantId() : 1L;
        LambdaQueryWrapper<DeliveryTask> query = new LambdaQueryWrapper<>();
        query.eq(DeliveryTask::getTenantId, tenantId);
        if (warehouseId != null) {
            query.eq(DeliveryTask::getWarehouseId, warehouseId);
        }
        query.orderByAsc(DeliveryTask::getPriority);
        query.orderByAsc(DeliveryTask::getCreateTime);
        return deliveryTaskMapper.selectList(query);
    }

    public List<DeliveryRoute> getTodayRoutes() {
        Long tenantId = UserContext.getTenantId() != null ? UserContext.getTenantId() : 1L;
        LambdaQueryWrapper<DeliveryRoute> query = new LambdaQueryWrapper<>();
        query.eq(DeliveryRoute::getTenantId, tenantId);
        query.eq(DeliveryRoute::getRouteDate, LocalDate.now());
        query.orderByAsc(DeliveryRoute::getRouteNo);
        return deliveryRouteMapper.selectList(query);
    }
}
