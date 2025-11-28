package com.petadopt.service;

import com.petadopt.model.*;
import com.petadopt.repository.ApplicationRepository;
import com.petadopt.repository.BackgroundCheckRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class BackgroundCheckService {

    @Autowired
    private BackgroundCheckRepository backgroundCheckRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Async
    @Transactional
    public void performBackgroundCheck(Long applicationId) {
        try {
            log.info("Starting background check for application {}", applicationId);

            Application application = applicationRepository.findById(applicationId)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found"));

            BackgroundCheck backgroundCheck = backgroundCheckRepository.findByApplicationId(applicationId)
                    .orElseThrow(() -> new IllegalArgumentException("Background check not found"));

            // Update to IN_PROGRESS
            backgroundCheck.setStatus(BackgroundCheckStatus.IN_PROGRESS);
            backgroundCheckRepository.save(backgroundCheck);
            application.setStatus(ApplicationStatus.BACKGROUND_CHECK_PENDING);
            applicationRepository.save(application);

            // Simulate external API call with delay
            Thread.sleep(5000); // 5 second delay to simulate API call

            // Simulate background check result (80% pass rate)
            BackgroundCheckStatus result = Math.random() < 0.8 ? BackgroundCheckStatus.PASSED : BackgroundCheckStatus.FAILED;

            backgroundCheck.setStatus(result);
            backgroundCheck.setExternalCheckId("BGC-" + System.currentTimeMillis());
            backgroundCheck.setCheckResult(result == BackgroundCheckStatus.PASSED ? 
                    "Background check passed successfully" : 
                    "Background check failed - potential issues found");

            backgroundCheckRepository.save(backgroundCheck);

            // Update application status based on check result
            if (result == BackgroundCheckStatus.PASSED) {
                application.setStatus(ApplicationStatus.BACKGROUND_CHECK_PASSED);
            } else {
                application.setStatus(ApplicationStatus.BACKGROUND_CHECK_FAILED);
            }

            applicationRepository.save(application);
            log.info("Background check completed for application {}: {}", applicationId, result);

        } catch (InterruptedException e) {
            log.error("Background check interrupted for application {}", applicationId, e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("Error performing background check for application {}", applicationId, e);
        }
    }
}
