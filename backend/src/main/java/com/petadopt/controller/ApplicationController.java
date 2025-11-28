package com.petadopt.controller;

import com.petadopt.dto.ApplicationDTO;
import com.petadopt.model.ApplicationStatus;
import com.petadopt.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Pet adoption application endpoints")
@Slf4j
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit application for pet adoption")
    public ResponseEntity<ApplicationDTO> submitApplication(
            @RequestParam Long userId,
            @RequestParam Long petId,
            @RequestBody(required = false) Map<String, String> answers) {
        log.info("Submitting application for user: {} on pet: {}", userId, petId);
        ApplicationDTO application = applicationService.createApplication(userId, petId, answers);
        return ResponseEntity.status(HttpStatus.CREATED).body(application);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get application details")
    public ResponseEntity<ApplicationDTO> getApplication(@PathVariable Long id) {
        log.info("Fetching application: {}", id);
        ApplicationDTO application = applicationService.getApplication(id);
        return ResponseEntity.ok(application);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's applications")
    public ResponseEntity<List<ApplicationDTO>> getUserApplications(@PathVariable Long userId) {
        log.info("Fetching applications for user: {}", userId);
        List<ApplicationDTO> applications = applicationService.getUserApplications(userId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/shelter/{shelterId}")
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Get shelter's applications (Shelter only)")
    public ResponseEntity<List<ApplicationDTO>> getShelterApplications(@PathVariable Long shelterId) {
        log.info("Fetching applications for shelter: {}", shelterId);
        List<ApplicationDTO> applications = applicationService.getShelterApplications(shelterId);
        return ResponseEntity.ok(applications);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SHELTER')")
    @Operation(summary = "Update application status (Shelter only)")
    public ResponseEntity<ApplicationDTO> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status,
            @RequestParam(required = false) String rejectReason) {
        log.info("Updating application {} status to: {}", id, status);
        ApplicationDTO application = applicationService.updateApplicationStatus(id, status, rejectReason);
        return ResponseEntity.ok(application);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Withdraw application")
    public ResponseEntity<ApplicationDTO> withdrawApplication(@PathVariable Long id) {
        log.info("Withdrawing application: {}", id);
        ApplicationDTO application = applicationService.withdrawApplication(id);
        return ResponseEntity.ok(application);
    }
}
