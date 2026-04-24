package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.RoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleMenuRepository extends JpaRepository<RoleMenu, Long> {
    
    List<RoleMenu> findByRoleId(Long roleId);
    
    @Query("SELECT rm.menuId FROM RoleMenu rm WHERE rm.roleId = :roleId")
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    
    void deleteByRoleId(Long roleId);
    
    @Query("SELECT rm.menuId FROM RoleMenu rm WHERE rm.roleId IN :roleIds")
    List<Long> findMenuIdsByRoleIds(@Param("roleIds") List<Long> roleIds);
}
