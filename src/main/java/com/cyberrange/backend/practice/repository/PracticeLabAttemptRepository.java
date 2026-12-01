package com.cyberrange.backend.practice.repository;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PracticeLabAttemptRepository
        extends JpaRepository<PracticeLabAttempt, Long> {

    Optional<PracticeLabAttempt>
    findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
            Long userId,
            Long labId
    );

    Optional<PracticeLabAttempt>
    findByIdAndUser_IdAndLab_Id(
            Long attemptId,
            Long userId,
            Long labId
    );

    Optional<PracticeLabAttempt>
    findByUser_IdAndLab_IdAndStatus(
            Long userId,
            Long labId,
            String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM PracticeLabAttempt a
            WHERE a.id = :attemptId
              AND a.user.id = :userId
              AND a.lab.id = :labId
            """)
    Optional<PracticeLabAttempt> findOwnedAttemptForUpdate(
            @Param("attemptId") Long attemptId,
            @Param("userId") Long userId,
            @Param("labId") Long labId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM PracticeLabAttempt a
            WHERE a.user.id = :userId
              AND a.lab.id = :labId
              AND a.status = 'IN_PROGRESS'
            """)
    Optional<PracticeLabAttempt> findActiveAttemptForUpdate(
            @Param("userId") Long userId,
            @Param("labId") Long labId
    );

    Page<PracticeLabAttempt>
    findByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
            Long userId,
            Long labId,
            Pageable pageable
    );

    long countByUser_IdAndLab_Id(
            Long userId,
            Long labId
    );
}