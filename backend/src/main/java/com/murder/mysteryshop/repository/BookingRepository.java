package com.murder.mysteryshop.repository;

import com.murder.mysteryshop.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    List<Booking> findBySessionId(Long sessionId);
    List<Booking> findByMemberId(Long memberId);
    long countByStatus(Integer status);
}
