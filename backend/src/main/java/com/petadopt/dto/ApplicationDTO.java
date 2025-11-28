package com.petadopt.dto;

import com.petadopt.model.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDTO {
    private Long id;
    private Long userId;
    private Long petId;
    private ApplicationStatus status;
    private Map<String, String> answers;
    private String rejectReason;
    private BackgroundCheckDTO backgroundCheck;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
