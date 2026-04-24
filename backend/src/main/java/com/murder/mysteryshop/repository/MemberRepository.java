package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long>, JpaSpecificationExecutor<Member> {
    Optional<Member> findByPhone(String phone);
    boolean existsByPhone(String phone);
    long countByStatus(Integer status);
}
