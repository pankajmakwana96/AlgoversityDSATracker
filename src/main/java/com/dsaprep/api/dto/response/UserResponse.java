package com.dsaprep.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for User information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private UUID id;
    private String email;
    private String name;
    private String avatarUrl;
    private String provider;
    private String role;
    private Boolean emailVerified;
    private LocalDateTime lastLoginAt;
    private Integer currentStreak;
    private Integer longestStreak;
    private LocalDate lastActivityDate;
    private LocalDateTime createdAt;
}
