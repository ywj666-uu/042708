package com.logistics.delivery.controller;

import com.logistics.common.core.Result;
import com.logistics.delivery.algorithm.VehicleRoutingProblem;
import com.logistics.delivery.entity.DeliveryRoute;
import com.logistics.delivery.entity.DeliveryTask;
import com.logistics.delivery.service.DeliverySchedulerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "配送管理")
@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliverySchedulerService deliverySchedulerService;

    @ApiOperation("获取待配送任务列表")
    @GetMapping("/tasks/pending")
    public Result<List<DeliveryTask>> getPendingTasks(
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId) {
        List<DeliveryTask> tasks = deliverySchedulerService.getPendingTasks(warehouseId);
        return Result.success(tasks);
    }

    @ApiOperation("生成优化配送路线")
    @PostMapping("/routes/optimize")
    public Result<VehicleRoutingProblem.VRPSolution> optimizeRoutes(
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId) {
        VehicleRoutingProblem.VRPSolution solution = deliverySchedulerService.generateOptimizedRoutes(warehouseId);
        return Result.success("路线优化完成", solution);
    }

    @ApiOperation("根据优化结果创建配送路线")
    @PostMapping("/routes/create")
    public Result<List<DeliveryRoute>> createRoutes(
            @RequestBody VehicleRoutingProblem.VRPSolution solution,
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId) {
        List<DeliveryRoute> routes = deliverySchedulerService.createRoutesFromSolution(solution, warehouseId);
        return Result.success("路线创建成功", routes);
    }

    @ApiOperation("获取今日配送路线")
    @GetMapping("/routes/today")
    public Result<List<DeliveryRoute>> getTodayRoutes() {
        List<DeliveryRoute> routes = deliverySchedulerService.getTodayRoutes();
        return Result.success(routes);
    }

    @ApiOperation("更新配送任务状态")
    @PutMapping("/tasks/{taskId}/status")
    public Result<Void> updateTaskStatus(
            @ApiParam("任务ID") @PathVariable Long taskId,
            @ApiParam("状态") @RequestParam Integer status) {
        deliverySchedulerService.updateTaskStatus(taskId, status);
        return Result.success("状态更新成功", null);
    }
}
