package com.logistics.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.common.context.UserContext;
import com.logistics.common.exception.BusinessException;
import com.logistics.warehouse.dto.ReplenishmentPlanDTO;
import com.logistics.warehouse.entity.Inventory;
import com.logistics.warehouse.entity.Product;
import com.logistics.warehouse.entity.ReplenishmentPlan;
import com.logistics.warehouse.mapper.InventoryMapper;
import com.logistics.warehouse.mapper.ProductMapper;
import com.logistics.warehouse.mapper.ReplenishmentPlanMapper;
import com.logistics.warehouse.vo.ReplenishmentSuggestionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReplenishmentService {

    private final InventoryMapper inventoryMapper;
    private final ProductMapper productMapper;
    private final ReplenishmentPlanMapper replenishmentPlanMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REPLENISHMENT_CACHE_PREFIX = "replenishment:";

    public List<ReplenishmentSuggestionVO> generateReplenishmentSuggestions(Long warehouseId) {
        String cacheKey = REPLENISHMENT_CACHE_PREFIX + warehouseId;
        @SuppressWarnings("unchecked")
        List<ReplenishmentSuggestionVO> cached = (List<ReplenishmentSuggestionVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        LambdaQueryWrapper<Product> productQuery = new LambdaQueryWrapper<>();
        Long tenantId = UserContext.getTenantId();
        if (tenantId != null && tenantId > 0) {
            productQuery.eq(Product::getTenantId, tenantId);
        }
        List<Product> products = productMapper.selectList(productQuery);

        Map<Long, Inventory> inventoryMap = getInventoryMap(warehouseId);

        List<ReplenishmentSuggestionVO> suggestions = new ArrayList<>();
        
        for (Product product : products) {
            Inventory inventory = inventoryMap.get(product.getId());
            int availableQuantity = inventory != null ? inventory.getAvailableQuantity() : 0;
            
            if (needsReplenishment(product, availableQuantity)) {
                ReplenishmentSuggestionVO suggestion = calculateSuggestion(product, availableQuantity, warehouseId);
                suggestions.add(suggestion);
            }
        }

        suggestions.sort((s1, s2) -> {
            int priorityCompare = Integer.compare(s2.getPriority(), s1.getPriority());
            if (priorityCompare != 0) {
                return priorityCompare;
            }
            return s1.getProductName().compareTo(s2.getProductName());
        });

        redisTemplate.opsForValue().set(cacheKey, suggestions, 30, TimeUnit.MINUTES);
        return suggestions;
    }

    private Map<Long, Inventory> getInventoryMap(Long warehouseId) {
        LambdaQueryWrapper<Inventory> inventoryQuery = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            inventoryQuery.eq(Inventory::getWarehouseId, warehouseId);
        }
        List<Inventory> inventories = inventoryMapper.selectList(inventoryQuery);
        
        Map<Long, Inventory> inventoryMap = new HashMap<>();
        for (Inventory inv : inventories) {
            inventoryMap.put(inv.getProductId(), inv);
        }
        return inventoryMap;
    }

    private boolean needsReplenishment(Product product, int availableQuantity) {
        int threshold = product.getReplenishThreshold() != null ? product.getReplenishThreshold() : product.getSafetyStock();
        if (threshold == null || threshold == 0) {
            threshold = product.getMinStock() != null ? product.getMinStock() : 10;
        }
        return availableQuantity <= threshold;
    }

    private ReplenishmentSuggestionVO calculateSuggestion(Product product, int availableQuantity, Long warehouseId) {
        ReplenishmentSuggestionVO vo = new ReplenishmentSuggestionVO();
        vo.setProductId(product.getId());
        vo.setProductCode(product.getProductCode());
        vo.setProductName(product.getProductName());
        vo.setCurrentQuantity(availableQuantity);
        vo.setMinStock(product.getMinStock() != null ? product.getMinStock() : 0);
        vo.setSafetyStock(product.getSafetyStock() != null ? product.getSafetyStock() : 0);
        vo.setReplenishThreshold(product.getReplenishThreshold() != null ? product.getReplenishThreshold() : 0);
        vo.setWarehouseId(warehouseId);

        int suggestedQuantity = calculateOptimalReplenishmentQuantity(product, availableQuantity);
        vo.setSuggestedQuantity(suggestedQuantity);
        vo.setPriority(calculatePriority(product, availableQuantity));
        vo.setAbcCategory(product.getAbcCategory());
        vo.setTurnoverLevel(product.getTurnoverLevel());
        vo.setGenerateTime(LocalDateTime.now());

        return vo;
    }

    private int calculateOptimalReplenishmentQuantity(Product product, int currentQuantity) {
        int maxStock = product.getMaxStock() != null ? product.getMaxStock() : 1000;
        int minStock = product.getMinStock() != null ? product.getMinStock() : 0;
        int safetyStock = product.getSafetyStock() != null ? product.getSafetyStock() : 0;
        int fixedQuantity = product.getReplenishQuantity() != null ? product.getReplenishQuantity() : 0;

        if (fixedQuantity > 0) {
            return fixedQuantity;
        }

        int targetLevel = (maxStock + safetyStock) / 2;
        int required = targetLevel - currentQuantity;

        if (required <= 0) {
            return Math.max(minStock, safetyStock / 2);
        }

        int economicOrderQuantity = calculateEOQ(product);
        return Math.max(required, economicOrderQuantity);
    }

    private int calculateEOQ(Product product) {
        double annualDemand = estimateAnnualDemand(product);
        double orderingCost = 100.0;
        double holdingCostRate = 0.25;
        double unitCost = product.getUnitCost() != null ? product.getUnitCost().doubleValue() : 50.0;
        
        if (unitCost <= 0 || holdingCostRate <= 0) {
            return 50;
        }

        double eoq = Math.sqrt((2 * annualDemand * orderingCost) / (holdingCostRate * unitCost));
        return (int) Math.ceil(eoq);
    }

    private double estimateAnnualDemand(Product product) {
        int turnoverLevel = product.getTurnoverLevel() != null ? product.getTurnoverLevel() : 2;
        switch (turnoverLevel) {
            case 1:
                return 1200;
            case 2:
                return 600;
            case 3:
                return 240;
            default:
                return 360;
        }
    }

    private int calculatePriority(Product product, int currentQuantity) {
        int abcCategory = product.getAbcCategory() != null ? product.getAbcCategory() : 2;
        int safetyStock = product.getSafetyStock() != null ? product.getSafetyStock() : 0;
        
        double stockRatio = safetyStock > 0 ? (double) currentQuantity / safetyStock : 1.0;

        int basePriority = 5;
        switch (abcCategory) {
            case 1:
                basePriority = 8;
                break;
            case 2:
                basePriority = 5;
                break;
            case 3:
                basePriority = 3;
                break;
        }

        if (stockRatio < 0.5) {
            basePriority += 3;
        } else if (stockRatio < 0.8) {
            basePriority += 1;
        }

        return Math.min(10, Math.max(1, basePriority));
    }

    @Transactional(rollbackFor = Exception.class)
    public ReplenishmentPlan createReplenishmentPlan(ReplenishmentPlanDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        ReplenishmentPlan plan = new ReplenishmentPlan();
        plan.setWarehouseId(dto.getWarehouseId());
        plan.setProductId(dto.getProductId());
        plan.setProductCode(product.getProductCode());
        plan.setProductName(product.getProductName());
        plan.setPlanQuantity(dto.getPlanQuantity());
        plan.setReceivedQuantity(0);
        plan.setStatus(1);
        plan.setPlanDate(dto.getPlanDate() != null ? dto.getPlanDate() : LocalDate.now());
        plan.setExpectedArrivalDate(dto.getExpectedArrivalDate());
        plan.setSupplierId(dto.getSupplierId());
        plan.setSupplierName(dto.getSupplierName());
        plan.setRemarks(dto.getRemarks());
        plan.setPriority(dto.getPriority() != null ? dto.getPriority() : 5);

        replenishmentPlanMapper.insert(plan);

        String cacheKey = REPLENISHMENT_CACHE_PREFIX + dto.getWarehouseId();
        redisTemplate.delete(cacheKey);

        return plan;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateReplenishmentPlan(Long planId, Integer receivedQuantity, Integer status) {
        ReplenishmentPlan plan = replenishmentPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("补货计划不存在");
        }

        if (receivedQuantity != null) {
            plan.setReceivedQuantity(receivedQuantity);
        }
        if (status != null) {
            plan.setStatus(status);
        }

        replenishmentPlanMapper.updateById(plan);
    }
}
