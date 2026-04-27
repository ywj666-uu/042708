package com.logistics.order.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.context.UserContext;
import com.logistics.common.core.PageResult;
import com.logistics.common.exception.BusinessException;
import com.logistics.order.dto.OrderCreateDTO;
import com.logistics.order.dto.OrderItemDTO;
import com.logistics.order.entity.Order;
import com.logistics.order.entity.OrderItem;
import com.logistics.order.entity.OrderTrace;
import com.logistics.order.mapper.OrderItemMapper;
import com.logistics.order.mapper.OrderMapper;
import com.logistics.order.mapper.OrderTraceMapper;
import com.logistics.order.vo.OrderDetailVO;
import com.logistics.order.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderTraceMapper orderTraceMapper;

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public PageResult<OrderListVO> page(Integer pageNum, Integer pageSize, String orderNo, String customerName,
                                          Integer orderStatus, Integer deliveryStatus, LocalDateTime startTime, LocalDateTime endTime) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        
        Long tenantId = UserContext.getTenantId();
        if (tenantId != null && tenantId > 0) {
            queryWrapper.eq(Order::getTenantId, tenantId);
        }
        
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like(Order::getOrderNo, orderNo);
        }
        if (customerName != null && !customerName.isEmpty()) {
            queryWrapper.like(Order::getCustomerName, customerName);
        }
        if (orderStatus != null) {
            queryWrapper.eq(Order::getOrderStatus, orderStatus);
        }
        if (deliveryStatus != null) {
            queryWrapper.eq(Order::getDeliveryStatus, deliveryStatus);
        }
        if (startTime != null) {
            queryWrapper.ge(Order::getCreateTime, startTime);
        }
        if (endTime != null) {
            queryWrapper.le(Order::getCreateTime, endTime);
        }
        queryWrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = orderMapper.selectPage(page, queryWrapper);
        List<OrderListVO> voList = new ArrayList<>();
        for (Order order : result.getRecords()) {
            OrderListVO vo = new OrderListVO();
            BeanUtils.copyProperties(order, vo);
            voList.add(vo);
        }

        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    public OrderDetailVO getDetail(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);

        LambdaQueryWrapper<OrderItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(OrderItem::getOrderId, id);
        List<OrderItem> items = orderItemMapper.selectList(itemQuery);
        vo.setItems(items);

        LambdaQueryWrapper<OrderTrace> traceQuery = new LambdaQueryWrapper<>();
        traceQuery.eq(OrderTrace::getOrderId, id);
        traceQuery.orderByAsc(OrderTrace::getOperateTime);
        List<OrderTrace> traces = orderTraceMapper.selectList(traceQuery);
        vo.setTraces(traces);

        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(OrderCreateDTO dto) {
        String orderNo = generateOrderNo();

        Order order = new Order();
        BeanUtils.copyProperties(dto, order);
        order.setOrderNo(orderNo);
        order.setTenantId(UserContext.getTenantId() != null ? UserContext.getTenantId() : 1L);
        order.setUserId(UserContext.getUserId());
        order.setOrderStatus(1);
        order.setDeliveryStatus(0);

        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalVolume = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (OrderItemDTO itemDTO : dto.getItems()) {
                totalQuantity = totalQuantity.add(itemDTO.getQuantity());
                totalWeight = totalWeight.add(itemDTO.getWeight() != null ? 
                        itemDTO.getWeight().multiply(itemDTO.getQuantity()) : BigDecimal.ZERO);
                totalVolume = totalVolume.add(itemDTO.getVolume() != null ? 
                        itemDTO.getVolume().multiply(itemDTO.getQuantity()) : BigDecimal.ZERO);
                totalAmount = totalAmount.add(itemDTO.getUnitPrice() != null ? 
                        itemDTO.getUnitPrice().multiply(itemDTO.getQuantity()) : BigDecimal.ZERO);
            }
        }

        order.setTotalQuantity(totalQuantity);
        order.setTotalWeight(totalWeight);
        order.setTotalVolume(totalVolume);
        order.setTotalAmount(totalAmount);
        order.setFreightFee(dto.getFreightFee() != null ? dto.getFreightFee() : BigDecimal.ZERO);
        order.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        
        BigDecimal payable = totalAmount.add(order.getFreightFee()).subtract(order.getDiscountAmount());
        order.setPayableAmount(payable);

        orderMapper.insert(order);

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (OrderItemDTO itemDTO : dto.getItems()) {
                OrderItem item = new OrderItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setOrderId(order.getId());
                item.setOrderNo(orderNo);
                item.setTotalAmount(itemDTO.getUnitPrice() != null ? 
                        itemDTO.getUnitPrice().multiply(itemDTO.getQuantity()) : BigDecimal.ZERO);
                orderItemMapper.insert(item);
            }
        }

        addOrderTrace(order.getId(), orderNo, 1, "订单创建", "订单已创建，等待处理");

        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer orderStatus, Integer deliveryStatus) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (orderStatus != null) {
            order.setOrderStatus(orderStatus);
            addOrderTrace(id, order.getOrderNo(), 2, "订单状态更新", "订单状态已更新为: " + getOrderStatusName(orderStatus));
        }
        if (deliveryStatus != null) {
            order.setDeliveryStatus(deliveryStatus);
            addOrderTrace(id, order.getOrderNo(), 3, "配送状态更新", "配送状态已更新为: " + getDeliveryStatusName(deliveryStatus));
        }

        orderMapper.updateById(order);
    }

    private String generateOrderNo() {
        String prefix = "ORD" + LocalDateTime.now().format(ORDER_NO_FORMAT);
        String suffix = IdUtil.randomUUID().substring(0, 6).toUpperCase();
        return prefix + suffix;
    }

    private void addOrderTrace(Long orderId, String orderNo, Integer traceType, String traceName, String description) {
        OrderTrace trace = new OrderTrace();
        trace.setOrderId(orderId);
        trace.setOrderNo(orderNo);
        trace.setTraceType(traceType);
        trace.setTraceName(traceName);
        trace.setDescription(description);
        trace.setOperatorId(UserContext.getUserId());
        trace.setOperatorName(UserContext.getUsername());
        trace.setOperateTime(LocalDateTime.now());
        orderTraceMapper.insert(trace);
    }

    private String getOrderStatusName(Integer status) {
        switch (status) {
            case 1: return "待处理";
            case 2: return "已确认";
            case 3: return "备货中";
            case 4: return "已出库";
            case 5: return "已完成";
            case 6: return "已取消";
            default: return "未知状态";
        }
    }

    private String getDeliveryStatusName(Integer status) {
        switch (status) {
            case 0: return "待配送";
            case 1: return "已分配";
            case 2: return "配送中";
            case 3: return "已送达";
            case 4: return "已签收";
            default: return "未知状态";
        }
    }
}
