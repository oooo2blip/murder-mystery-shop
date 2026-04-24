package com.murder.mysteryshop.controller;

import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Script;
import com.murder.mysteryshop.entity.Session;
import com.murder.mysteryshop.repository.ScriptRepository;
import com.murder.mysteryshop.repository.SessionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Tag(name = "场次管理", description = "场次CRUD操作接口")
@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private ScriptRepository scriptRepository;

    @Operation(summary = "获取场次列表（分页）")
    @GetMapping
    public Result<PageResult<Session>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long scriptId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("date").descending().and(Sort.by("startTime")));
        
        Page<Session> page = sessionRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (scriptId != null) {
                predicates.add(cb.equal(root.get("scriptId"), scriptId));
            }
            if (StringUtils.hasText(date)) {
                predicates.add(cb.equal(root.get("date"), LocalDate.parse(date)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
        
        List<Session> sessions = page.getContent();
        for (Session session : sessions) {
            if (session.getScriptId() != null) {
                Optional<Script> scriptOpt = scriptRepository.findById(session.getScriptId());
                scriptOpt.ifPresent(s -> session.setScriptName(s.getName()));
            }
        }
        
        PageResult<Session> result = new PageResult<>(
                sessions,
                page.getTotalElements(),
                pageNum,
                pageSize
        );
        
        return Result.success(result);
    }

    @Operation(summary = "根据ID获取场次详情")
    @GetMapping("/{id}")
    public Result<Session> getById(@PathVariable Long id) {
        Optional<Session> sessionOpt = sessionRepository.findById(id);
        if (sessionOpt.isEmpty()) {
            return Result.error("场次不存在");
        }
        
        Session session = sessionOpt.get();
        if (session.getScriptId() != null) {
            Optional<Script> scriptOpt = scriptRepository.findById(session.getScriptId());
            scriptOpt.ifPresent(s -> session.setScriptName(s.getName()));
        }
        
        return Result.success(session);
    }

    @Operation(summary = "新增场次")
    @PostMapping
    public Result<Session> create(@RequestBody Session session) {
        session.setId(null);
        Session saved = sessionRepository.save(session);
        return Result.success("创建成功", saved);
    }

    @Operation(summary = "更新场次")
    @PutMapping("/{id}")
    public Result<Session> update(@PathVariable Long id, @RequestBody Session session) {
        Optional<Session> existOpt = sessionRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("场次不存在");
        }
        
        Session exist = existOpt.get();
        if (session.getScriptId() != null) exist.setScriptId(session.getScriptId());
        if (session.getDate() != null) exist.setDate(session.getDate());
        if (session.getStartTime() != null) exist.setStartTime(session.getStartTime());
        if (session.getEndTime() != null) exist.setEndTime(session.getEndTime());
        if (session.getRoom() != null) exist.setRoom(session.getRoom());
        if (session.getPrice() != null) exist.setPrice(session.getPrice());
        if (session.getMaxPlayers() != null) exist.setMaxPlayers(session.getMaxPlayers());
        if (session.getStatus() != null) exist.setStatus(session.getStatus());
        if (session.getDm() != null) exist.setDm(session.getDm());
        
        Session saved = sessionRepository.save(exist);
        return Result.success("更新成功", saved);
    }

    @Operation(summary = "删除场次")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Optional<Session> existOpt = sessionRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("场次不存在");
        }
        sessionRepository.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除场次")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        sessionRepository.deleteAllById(ids);
        return Result.success();
    }

    @Operation(summary = "更新场次状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Optional<Session> existOpt = sessionRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("场次不存在");
        }
        Session session = existOpt.get();
        session.setStatus(status);
        sessionRepository.save(session);
        return Result.success();
    }
}
