package com.murder.mysteryshop.controller;

import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Member;
import com.murder.mysteryshop.repository.MemberRepository;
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

@Tag(name = "会员管理", description = "会员CRUD操作接口")
@RestController
@RequestMapping("/api/members")
public class MemberController {

    @Autowired
    private MemberRepository memberRepository;

    @Operation(summary = "获取会员列表（分页）")
    @GetMapping
    public Result<PageResult<Member>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by("createTime").descending());
        
        Page<Member> page = memberRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(name)) {
                predicates.add(cb.like(root.get("name"), "%" + name + "%"));
            }
            if (StringUtils.hasText(phone)) {
                predicates.add(cb.like(root.get("phone"), "%" + phone + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
        
        PageResult<Member> result = new PageResult<>(
                page.getContent(),
                page.getTotalElements(),
                pageNum,
                pageSize
        );
        
        return Result.success(result);
    }

    @Operation(summary = "根据ID获取会员详情")
    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        Optional<Member> memberOpt = memberRepository.findById(id);
        if (memberOpt.isEmpty()) {
            return Result.error("会员不存在");
        }
        return Result.success(memberOpt.get());
    }

    @Operation(summary = "根据手机号查询会员")
    @GetMapping("/phone/{phone}")
    public Result<Member> getByPhone(@PathVariable String phone) {
        Optional<Member> memberOpt = memberRepository.findByPhone(phone);
        if (memberOpt.isEmpty()) {
            return Result.error("会员不存在");
        }
        return Result.success(memberOpt.get());
    }

    @Operation(summary = "新增会员")
    @PostMapping
    public Result<Member> create(@RequestBody Member member) {
        if (memberRepository.existsByPhone(member.getPhone())) {
            return Result.error("手机号已存在");
        }
        member.setId(null);
        Member saved = memberRepository.save(member);
        return Result.success("创建成功", saved);
    }

    @Operation(summary = "更新会员")
    @PutMapping("/{id}")
    public Result<Member> update(@PathVariable Long id, @RequestBody Member member) {
        Optional<Member> existOpt = memberRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("会员不存在");
        }
        
        Member exist = existOpt.get();
        if (member.getName() != null) exist.setName(member.getName());
        if (member.getPhone() != null) exist.setPhone(member.getPhone());
        if (member.getGender() != null) exist.setGender(member.getGender());
        if (member.getLevel() != null) exist.setLevel(member.getLevel());
        if (member.getBalance() != null) exist.setBalance(member.getBalance());
        if (member.getTotalGames() != null) exist.setTotalGames(member.getTotalGames());
        if (member.getStatus() != null) exist.setStatus(member.getStatus());
        
        Member saved = memberRepository.save(exist);
        return Result.success("更新成功", saved);
    }

    @Operation(summary = "删除会员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Optional<Member> existOpt = memberRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("会员不存在");
        }
        memberRepository.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除会员")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        memberRepository.deleteAllById(ids);
        return Result.success();
    }

    @Operation(summary = "更新会员状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Optional<Member> existOpt = memberRepository.findById(id);
        if (existOpt.isEmpty()) {
            return Result.error("会员不存在");
        }
        Member member = existOpt.get();
        member.setStatus(status);
        memberRepository.save(member);
        return Result.success();
    }
}
