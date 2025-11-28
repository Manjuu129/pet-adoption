package com.petadopt.dto;

import com.petadopt.model.BackgroundCheckStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BackgroundCheckDTO {
    private Long id;
    private Long applicationId;
    private BackgroundCheckStatus status;
    private String reportUrl;
    private String checkResult;
}
