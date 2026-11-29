package com.cyberrange.backend.practice.repository;

import com.cyberrange.backend.practice.entity.PracticeCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PracticeCategoryRepository
        extends JpaRepository<PracticeCategory, Long> {

    List<PracticeCategory> findByStatusOrderByDisplayOrderAsc(
            String status
    );

    Optional<PracticeCategory> findBySlugAndStatus(
            String slug,
            String status
    );
}