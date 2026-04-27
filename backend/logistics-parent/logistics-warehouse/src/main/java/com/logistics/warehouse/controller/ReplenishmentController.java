package com.logistics.warehouse.controller;

import com.logistics.common.core.Result;
import com.logistics.warehouse.dto.ReplenishmentPlanDTO;
import com.logistics.warehouse.entity.ReplenishmentPlan;
import com.logistics.warehouse.service.ReplenishmentService;
import com.logistics.warehouse.vo.ReplenishmentSuggestionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "补货管理")
@RestController
@RequestMapping("/warehouse/replenishment")
@RequiredArgsConstructor
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;

    @ApiOperation("生成补货建议")
    @GetMapping("/suggestions")
    public Result<List<ReplenishmentSuggestionVO>> generateSuggestions(
            @ApiParam("仓库ID") @RequestParam(required = false) Long warehouseId) {
        List<ReplenishmentSuggestionVO> suggestions = replenishmentService.generateReplenishmentSuggestions(warehouseId);
        return Result.success(suggestions);
    }

    @ApiOperation("创建补货计划")
    @PostMapping("/plan")
    public Result<ReplenishmentPlan> createPlan(@Validated @RequestBody ReplenishmentPlanDTO dto) {
        ReplenishmentPlan plan = replenishmentService.createReplenishmentPlan(dto);
        return Result.success("创建成功", plan);
    }

    @ApiOperation("更新补货计划状态")
    @PutMapping("/plan/{planId}/status")
    public Result<Void> updatePlanStatus(
            @ApiParam("计划ID") @PathVariable Long planId,
            @ApiParam("收货数量") @RequestParam(required = false) Integer receivedQuantity,
            @ApiParam("状态") @RequestParam Integer status) {
        replenishmentService.updateReplenishmentPlan(planId, receivedQuantity, status);
        return Result.success("更新成功", null);
    }
}
