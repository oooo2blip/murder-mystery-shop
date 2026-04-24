package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    
    List<Menu> findByParentIdOrderBySortAsc(Long parentId);
    
    List<Menu> findByStatusOrderBySortAsc(Integer status);
    
    @Query("SELECT m FROM Menu m WHERE m.id IN :ids AND m.status = 1 ORDER BY m.sort ASC")
    List<Menu> findByIdsAndStatus(@Param("ids") List<Long> ids);
    
    @Query("SELECT m FROM Menu m WHERE m.status = 1 ORDER BY m.sort ASC, m.id ASC")
    List<Menu> findAllActiveMenus();
}
