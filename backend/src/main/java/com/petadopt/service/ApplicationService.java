package com.petadopt.service;

import com.petadopt.dto.ApplicationDTO;
import com.petadopt.dto.BackgroundCheckDTO;
import com.petadopt.model.*;
import com.petadopt.repository.ApplicationRepository;
import com.petadopt.repository.BackgroundCheckRepository;
import com.petadopt.repository.PetRepository;
import com.petadopt.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private BackgroundCheckRepository backgroundCheckRepository;

    @Autowired
    private BackgroundCheckService backgroundCheckService;

    public ApplicationDTO createApplication(Long userId, Long petId, Map<String, String> answers) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        // Check if user already has an application for this pet
        if (applicationRepository.findByUserIdAndPetId(userId, petId).isPresent()) {
            throw new IllegalArgumentException("User already has an application for this pet");
        }

        Application application = Application.builder()
                .user(user)
                .pet(pet)
                .status(ApplicationStatus.SUBMITTED)
                .answers(answers != null ? answers : new java.util.HashMap<>())
                .build();

        application = applicationRepository.save(application);

        // Create background check
        BackgroundCheck backgroundCheck = BackgroundCheck.builder()
                .application(application)
                .status(BackgroundCheckStatus.PENDING)
                .build();
        backgroundCheckRepository.save(backgroundCheck);

        // Trigger background check async
        backgroundCheckService.performBackgroundCheck(application.getId());

        log.info("Application created for user {} on pet {}", userId, petId);
        return convertToDTO(application);
    }

    public ApplicationDTO getApplication(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        return convertToDTO(application);
    }

    public List<ApplicationDTO> getUserApplications(Long userId) {
        return applicationRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ApplicationDTO> getShelterApplications(Long shelterId) {
        return applicationRepository.findByPetShelterIdOrderByCreatedAtDesc(shelterId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ApplicationDTO> getApplicationsByStatus(ApplicationStatus status) {
        return applicationRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationDTO updateApplicationStatus(Long applicationId, ApplicationStatus status, String rejectReason) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        application.setStatus(status);
        if (rejectReason != null) {
            application.setRejectReason(rejectReason);
        }

        if (status == ApplicationStatus.APPROVED) {
            application.getPet().setStatus(PetStatus.PENDING_ADOPTION);
        } else if (status == ApplicationStatus.ADOPTED) {
            application.getPet().setStatus(PetStatus.ADOPTED);
        }

        application = applicationRepository.save(application);
        log.info("Application {} status updated to {}", applicationId, status);
        return convertToDTO(application);
    }

    @Transactional
    public ApplicationDTO withdrawApplication(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        application.setStatus(ApplicationStatus.WITHDRAWN);
        application = applicationRepository.save(application);
        log.info("Application {} withdrawn", applicationId);
        return convertToDTO(application);
    }

    private ApplicationDTO convertToDTO(Application application) {
        BackgroundCheckDTO bgCheckDTO = null;
        if (application.getBackgroundCheck() != null) {
            bgCheckDTO = BackgroundCheckDTO.builder()
                    .id(application.getBackgroundCheck().getId())
                    .applicationId(application.getBackgroundCheck().getApplication().getId())
                    .status(application.getBackgroundCheck().getStatus())
                    .reportUrl(application.getBackgroundCheck().getReportUrl())
                    .checkResult(application.getBackgroundCheck().getCheckResult())
                    .build();
        }

        return ApplicationDTO.builder()
                .id(application.getId())
                .userId(application.getUser().getId())
                .petId(application.getPet().getId())
                .status(application.getStatus())
                .answers(application.getAnswers())
                .rejectReason(application.getRejectReason())
                .backgroundCheck(bgCheckDTO)
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
