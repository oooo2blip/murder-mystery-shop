package com.murder.mysteryshop.controller;

import cn.hutool.core.util.IdUtil;
import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Member;
import com.murder.mysteryshop.entity.Order;
import com.murder.mysteryshop.repository.MemberRepository;
import com.murder.mysteryshop.repository.OrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Tag(name = "订单管理", description = "订单CRUD操作接口")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private MemberRepository memberRepository;

    @Operation(summary = "获取订单列表（分页）")
    @GetMapping
    public Result<PageResult<Order>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String scriptName,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("createTime").descending());
        
        Page<Order> page = orderRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(orderNo)) {
                predicates.add(cb.like(root.get("orderNo"), "%" + orderNo + "%"));
            }
            if (StringUtils.hasText(scriptName)) {
                predicates.add(cb.like(root.get("scriptName"), "%" + scriptName + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
        
        List<Order> orders = page.getContent();
        for (Order order : orders) {
            if (order.getMemberId() != null) {
                Optional<Member> memberOpt = memberRepository.findById(order.getMemberId());
                memberOpt.ifPresent(m -> order.setMemberName(m.getName()));
            }
        }
        
        PageResult<Order> result = new PageResult<>(
                orders,
                page.getTotalElements(),
                pageNum,
                pageSize
        );
        
        return Result.success(result);
    }

    @Operation(summary = "根据ID获取订单详情")
    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return Result.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        if (order.getMemberId() != null) {
            Optional<Member> memberOpt = memberRepository.findById(order.getMemberId());
            memberOpt.ifPresent(m -> order.setMemberName(m.getName()));
        }
        
        return Result.success(order);
    }

    @Operation(summary = "新增订单")
    @PostMapping
    public Result<Order> create(@RequestBody Order order) {
        String orderNo = generateOrderNo();
        order.setId(null);
        order.setOrderNo(orderNo);
        Order saved = orderRepository.save(order);
        return Result.success("创建成功", saved);
    }

    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String random = IdUtil.randomUUID().substring(0, 4).toUpperCase();
        return "ORD" + timestamp + random;
    }

    @Operation(summary = "更新订单")
    @PutMapping("/{id}")
    public Result<Order> update(@PathVariable Long id, @RequestBody Order order) {
        Optional<Order> existOpt = orderRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("订单不存在");
        }
        
        Order exist = existOpt.get();
        if (order.getBookingId() != null) exist.setBookingId(order.getBookingId());
        if (order.getMemberId() != null) exist.setMemberId(order.getMemberId());
        if (order.getScriptName() != null) exist.setScriptName(order.getScriptName());
        if (order.getSessionTime() != null) exist.setSessionTime(order.getSessionTime());
        if (order.getRoom() != null) exist.setRoom(order.getRoom());
        if (order.getPlayerCount() != null) exist.setPlayerCount(order.getPlayerCount());
        if (order.getTotalAmount() != null) exist.setTotalAmount(order.getTotalAmount());
        if (order.getDiscountAmount() != null) exist.setDiscountAmount(order.getDiscountAmount());
        if (order.getActualAmount() != null) exist.setActualAmount(order.getActualAmount());
        if (order.getPaymentMethod() != null) exist.setPaymentMethod(order.getPaymentMethod());
        if (order.getStatus() != null) exist.setStatus(order.getStatus());
        if (order.getRemark() != null) exist.setRemark(order.getRemark());
        
        Order saved = orderRepository.save(exist);
        return Result.success("更新成功", saved);
    }

    @Operation(summary = "删除订单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Optional<Order> existOpt = orderRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("订单不存在");
        }
        orderRepository.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除订单")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        orderRepository.deleteAllById(ids);
        return Result.success();
    }

    @Operation(summary = "更新订单状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Optional<Order> existOpt = orderRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("订单不存在");
        }
        Order order = existOpt.get();
        order.setStatus(status);
        orderRepository.save(order);
        return Result.success();
    }
}
