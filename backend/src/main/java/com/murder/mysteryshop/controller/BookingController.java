package com.murder.mysteryshop.controller;

import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Booking;
import com.murder.mysteryshop.entity.Member;
import com.murder.mysteryshop.entity.Script;
import com.murder.mysteryshop.entity.Session;
import com.murder.mysteryshop.repository.BookingRepository;
import com.murder.mysteryshop.repository.MemberRepository;
import com.murder.mysteryshop.repository.ScriptRepository;
import com.murder.mysteryshop.repository.SessionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Tag(name = "预约管理", description = "预约CRUD操作接口")
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private ScriptRepository scriptRepository;
    
    @Autowired
    private MemberRepository memberRepository;

    @Operation(summary = "获取预约列表（分页）")
    @GetMapping
    public Result<PageResult<Booking>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String contactName,
            @RequestParam(required = false) String contactPhone,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("createTime").descending());
        
        Page<Booking> page = bookingRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(contactName)) {
                predicates.add(cb.like(root.get("contactName"), "%" + contactName + "%"));
            }
            if (StringUtils.hasText(contactPhone)) {
                predicates.add(cb.like(root.get("contactPhone"), "%" + contactPhone + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
        
        List<Booking> bookings = page.getContent();
        for (Booking booking : bookings) {
            fillBookingInfo(booking);
        }
        
        PageResult<Booking> result = new PageResult<>(
                bookings,
                page.getTotalElements(),
                pageNum,
                pageSize
        );
        
        return Result.success(result);
    }

    @Operation(summary = "根据ID获取预约详情")
    @GetMapping("/{id}")
    public Result<Booking> getById(@PathVariable Long id) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        
        Booking booking = bookingOpt.get();
        fillBookingInfo(booking);
        
        return Result.success(booking);
    }

    private void fillBookingInfo(Booking booking) {
        if (booking.getSessionId() != null) {
            Optional<Session> sessionOpt = sessionRepository.findById(booking.getSessionId());
            if (sessionOpt.isPresent()) {
                Session session = sessionOpt.get();
                booking.setSessionTime(session.getDate() + " " + session.getStartTime());
                if (session.getScriptId() != null) {
                    Optional<Script> scriptOpt = scriptRepository.findById(session.getScriptId());
                    scriptOpt.ifPresent(s -> booking.setScriptName(s.getName()));
                }
            }
        }
        if (booking.getMemberId() != null) {
            Optional<Member> memberOpt = memberRepository.findById(booking.getMemberId());
            memberOpt.ifPresent(m -> booking.setMemberName(m.getName()));
        }
    }

    @Operation(summary = "新增预约")
    @PostMapping
    public Result<Booking> create(@RequestBody Booking booking) {
        booking.setId(null);
        Booking saved = bookingRepository.save(booking);
        return Result.success("创建成功", saved);
    }

    @Operation(summary = "更新预约")
    @PutMapping("/{id}")
    public Result<Booking> update(@PathVariable Long id, @RequestBody Booking booking) {
        Optional<Booking> existOpt = bookingRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        
        Booking exist = existOpt.get();
        if (booking.getSessionId() != null) exist.setSessionId(booking.getSessionId());
        if (booking.getMemberId() != null) exist.setMemberId(booking.getMemberId());
        if (booking.getContactName() != null) exist.setContactName(booking.getContactName());
        if (booking.getContactPhone() != null) exist.setContactPhone(booking.getContactPhone());
        if (booking.getPlayerCount() != null) exist.setPlayerCount(booking.getPlayerCount());
        if (booking.getDeposit() != null) exist.setDeposit(booking.getDeposit());
        if (booking.getStatus() != null) exist.setStatus(booking.getStatus());
        if (booking.getRemark() != null) exist.setRemark(booking.getRemark());
        
        Booking saved = bookingRepository.save(exist);
        return Result.success("更新成功", saved);
    }

    @Operation(summary = "删除预约")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Optional<Booking> existOpt = bookingRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        bookingRepository.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除预约")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        bookingRepository.deleteAllById(ids);
        return Result.success();
    }

    @Operation(summary = "更新预约状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Optional<Booking> existOpt = bookingRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("预约不存在");
        }
        Booking booking = existOpt.get();
        booking.setStatus(status);
        bookingRepository.save(booking);
        return Result.success();
    }
}
