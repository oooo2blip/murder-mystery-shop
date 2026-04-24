package com.murder.mysteryshop.controller;

import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Script;
import com.murder.mysteryshop.repository.ScriptRepository;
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

@Tag(name = "剧本管理", description = "剧本CRUD操作接口")
@RestController
@RequestMapping("/api/scripts")
public class ScriptController {

    @Autowired
    private ScriptRepository scriptRepository;

    @Operation(summary = "获取剧本列表（分页）")
    @GetMapping
    public Result<PageResult<Script>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("createTime").descending());
        
        Page<Script> page = scriptRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(name)) {
                predicates.add(cb.like(root.get("name"), "%" + name + "%"));
            }
            if (StringUtils.hasText(type)) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
        
        PageResult<Script> result = new PageResult<>(
                page.getContent(),
                page.getTotalElements(),
                pageNum,
                pageSize
        );
        
        return Result.success(result);
    }

    @Operation(summary = "获取所有剧本列表（用于下拉选择）")
    @GetMapping("/all")
    public Result<List<Script>> listAll() {
        List<Script> scripts = scriptRepository.findByStatus(1);
        return Result.success(scripts);
    }

    @Operation(summary = "根据ID获取剧本详情")
    @GetMapping("/{id}")
    public Result<Script> getById(@PathVariable Long id) {
        Optional<Script> scriptOpt = scriptRepository.findById(id);
        if (scriptOpt.isEmpty()) {
            return Result.error("剧本不存在");
        }
        return Result.success(scriptOpt.get());
    }

    @Operation(summary = "新增剧本")
    @PostMapping
    public Result<Script> create(@RequestBody Script script) {
        script.setId(null);
        Script saved = scriptRepository.save(script);
        return Result.success("创建成功", saved);
    }

    @Operation(summary = "更新剧本")
    @PutMapping("/{id}")
    public Result<Script> update(@PathVariable Long id, @RequestBody Script script) {
        Optional<Script> existOpt = scriptRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("剧本不存在");
        }
        
        Script exist = existOpt.get();
        if (script.getName() != null) exist.setName(script.getName());
        if (script.getType() != null) exist.setType(script.getType());
        if (script.getPlayerCount() != null) exist.setPlayerCount(script.getPlayerCount());
        if (script.getMinPlayer() != null) exist.setMinPlayer(script.getMinPlayer());
        if (script.getMaxPlayer() != null) exist.setMaxPlayer(script.getMaxPlayer());
        if (script.getPrice() != null) exist.setPrice(script.getPrice());
        if (script.getDifficulty() != null) exist.setDifficulty(script.getDifficulty());
        if (script.getDuration() != null) exist.setDuration(script.getDuration());
        if (script.getDescription() != null) exist.setDescription(script.getDescription());
        if (script.getCover() != null) exist.setCover(script.getCover());
        if (script.getStatus() != null) exist.setStatus(script.getStatus());
        
        Script saved = scriptRepository.save(exist);
        return Result.success("更新成功", saved);
    }

    @Operation(summary = "删除剧本")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Optional<Script> existOpt = scriptRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("剧本不存在");
        }
        scriptRepository.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除剧本")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        scriptRepository.deleteAllById(ids);
        return Result.success();
    }

    @Operation(summary = "更新剧本状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Optional<Script> existOpt = scriptRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("剧本不存在");
        }
        Script script = existOpt.get();
        script.setStatus(status);
        scriptRepository.save(script);
        return Result.success();
    }
}
