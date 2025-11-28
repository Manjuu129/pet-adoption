package com.petadopt.dto;

import com.petadopt.model.PetStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetDTO {
    private Long id;
    private String name;
    private String species;
    private String breed;
    private String gender;
    private Integer age;
    private String description;
    private String location;
    private String imageUrl;
    private Set<String> images;
    private PetStatus status;
    private LocalDate dateOfBirth;
    private String color;
    private Double weight;
    private String microchipId;
    private Long shelterId;
    private LocalDateTime createdAt;
}
