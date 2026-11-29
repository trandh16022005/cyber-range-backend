package com.cyberrange.backend.practice.repository;

import com.cyberrange.backend.practice.entity.PracticeLab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface PracticeLabRepository
        extends JpaRepository<PracticeLab, Long> {

    @EntityGraph(attributePaths = "category")
    List<PracticeLab>
    findByCategory_SlugAndCategory_StatusAndStatusOrderByDisplayOrderAscIdAsc(
            String categorySlug,
            String categoryStatus,
            String status
    );

    @EntityGraph(attributePaths = "category")
    Optional<PracticeLab> findBySlugAndStatusAndCategory_Status(
            String slug,
            String status,
            String categoryStatus
    );

    long countByCategory_IdAndStatus(
            Long categoryId,
            String status
    );
}