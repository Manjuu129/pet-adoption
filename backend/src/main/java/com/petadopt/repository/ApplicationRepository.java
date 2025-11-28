package com.petadopt.repository;

import com.petadopt.model.Application;
import com.petadopt.model.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserId(Long userId);
    List<Application> findByPetId(Long petId);
    List<Application> findByStatus(ApplicationStatus status);
    Optional<Application> findByUserIdAndPetId(Long userId, Long petId);
    List<Application> findByPetShelterIdOrderByCreatedAtDesc(Long shelterId);
}
