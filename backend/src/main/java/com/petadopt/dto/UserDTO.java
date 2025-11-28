package com.petadopt.dto;

import com.petadopt.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String profileImageUrl;
    private String bio;
    private Boolean emailVerified;
}
