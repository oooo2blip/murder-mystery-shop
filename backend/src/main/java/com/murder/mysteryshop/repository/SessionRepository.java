package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long>, JpaSpecificationExecutor<Session> {
    List<Session> findByDate(LocalDate date);
    List<Session> findByScriptId(Long scriptId);
    long countByStatus(Integer status);
}
