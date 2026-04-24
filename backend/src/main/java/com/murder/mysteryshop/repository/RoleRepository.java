package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    Optional<Role> findByRoleCode(String roleCode);
    
    boolean existsByRoleCode(String roleCode);
    
    @Query("SELECT r FROM Role r WHERE r.status = 1 ORDER BY r.sort ASC, r.id ASC")
    List<Role> findAllActiveRoles();
}
