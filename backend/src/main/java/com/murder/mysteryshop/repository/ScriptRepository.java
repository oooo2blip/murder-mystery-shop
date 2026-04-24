package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Script;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScriptRepository extends JpaRepository<Script, Long>, JpaSpecificationExecutor<Script> {
    List<Script> findByStatus(Integer status);
    long countByStatus(Integer status);
}
