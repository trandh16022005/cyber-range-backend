package com.cyberrange.backend.practice.repository;

import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PracticeLabProgressRepository
        extends JpaRepository<PracticeLabProgress, Long> {

    Optional<PracticeLabProgress> findByUser_IdAndLab_Id(
            Long userId,
            Long labId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM PracticeLabProgress p
            WHERE p.user.id = :userId
              AND p.lab.id = :labId
            """)
    Optional<PracticeLabProgress> findProgressForUpdate(
            @Param("userId") Long userId,
            @Param("labId") Long labId
    );

    Page<PracticeLabProgress>
    findByUser_IdOrderByLastAttemptAtDescIdDesc(
            Long userId,
            Pageable pageable
    );

    long countByUser_IdAndStatus(
            Long userId,
            String status
    );
}