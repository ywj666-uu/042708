package com.logistics.order.controller;

import com.logistics.common.core.PageResult;
import com.logistics.common.core.Result;
import com.logistics.order.dto.OrderCreateDTO;
import com.logistics.order.entity.Order;
import com.logistics.order.service.OrderService;
import com.logistics.order.vo.OrderDetailVO;
import com.logistics.order.vo.OrderListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Api(tags = "订单管理")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @ApiOperation("分页查询订单列表")
    @GetMapping("/page")
    public Result<PageResult<OrderListVO>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("订单号") @RequestParam(required = false) String orderNo,
            @ApiParam("客户名称") @RequestParam(required = false) String customerName,
            @ApiParam("订单状态") @RequestParam(required = false) Integer orderStatus,
            @ApiParam("配送状态") @RequestParam(required = false) Integer deliveryStatus,
            @ApiParam("开始时间") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @ApiParam("结束时间") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        PageResult<OrderListVO> result = orderService.page(pageNum, pageSize, orderNo, customerName, 
                orderStatus, deliveryStatus, startTime, endTime);
        return Result.success(result);
    }

    @ApiOperation("查询订单详情")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> getDetail(@ApiParam("订单ID") @PathVariable Long id) {
        OrderDetailVO vo = orderService.getDetail(id);
        return Result.success(vo);
    }

    @ApiOperation("创建订单")
    @PostMapping
    public Result<Order> create(@Validated @RequestBody OrderCreateDTO dto) {
        Order order = orderService.createOrder(dto);
        return Result.success("创建成功", order);
    }

    @ApiOperation("更新订单状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @ApiParam("订单ID") @PathVariable Long id,
            @ApiParam("订单状态") @RequestParam(required = false) Integer orderStatus,
            @ApiParam("配送状态") @RequestParam(required = false) Integer deliveryStatus) {
        orderService.updateStatus(id, orderStatus, deliveryStatus);
        return Result.success("更新成功", null);
    }
}
