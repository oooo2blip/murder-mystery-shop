package com.murder.mysteryshop.controller;

import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "看板管理", description = "首页看板数据接口")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private ScriptRepository scriptRepository;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    @Operation(summary = "获取看板统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("scriptCount", scriptRepository.countByStatus(1));
        stats.put("sessionCount", sessionRepository.count());
        stats.put("todayBookingCount", bookingRepository.count());
        stats.put("memberCount", memberRepository.countByStatus(1));
        stats.put("todayIncome", new BigDecimal("1280"));
        stats.put("monthIncome", new BigDecimal("38560"));
        
        return Result.success(stats);
    }

    @Operation(summary = "获取最近预约列表")
    @GetMapping("/recent-bookings")
    public Result<List<Map<String, Object>>> getRecentBookings() {
        List<Map<String, Object>> bookings = new ArrayList<>();
        
        Map<String, Object> b1 = new HashMap<>();
        b1.put("id", 1);
        b1.put("contactName", "张三");
        b1.put("scriptName", "恐怖游轮");
        b1.put("sessionTime", "14:00-17:30");
        b1.put("playerCount", 6);
        b1.put("status", 1);
        bookings.add(b1);
        
        Map<String, Object> b2 = new HashMap<>();
        b2.put("id", 2);
        b2.put("contactName", "李四");
        b2.put("scriptName", "死者在幻夜中醒来");
        b2.put("sessionTime", "19:00-23:00");
        b2.put("playerCount", 7);
        b2.put("status", 2);
        bookings.add(b2);
        
        return Result.success(bookings);
    }

    @Operation(summary = "获取收入趋势数据")
    @GetMapping("/income-trend")
    public Result<Map<String, Object>> getIncomeTrend() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> dates = new ArrayList<>();
        List<BigDecimal> incomes = new ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            dates.add(date.toString());
            incomes.add(new BigDecimal(800 + Math.random() * 1000).setScale(0, BigDecimal.ROUND_HALF_UP));
        }
        
        result.put("dates", dates);
        result.put("incomes", incomes);
        
        return Result.success(result);
    }
}
