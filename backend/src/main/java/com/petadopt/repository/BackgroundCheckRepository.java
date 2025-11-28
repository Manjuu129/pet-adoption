package com.petadopt.repository;

import com.petadopt.model.BackgroundCheck;
import com.petadopt.model.BackgroundCheckStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BackgroundCheckRepository extends JpaRepository<BackgroundCheck, Long> {
    Optional<BackgroundCheck> findByApplicationId(Long applicationId);
    List<BackgroundCheck> findByStatus(BackgroundCheckStatus status);
}
