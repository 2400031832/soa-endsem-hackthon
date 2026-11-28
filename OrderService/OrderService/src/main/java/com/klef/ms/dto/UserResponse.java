package com.klef.ms.dto;

import lombok.*;

/**
 * Mirrors the UserResponse returned by auth-service.
 * Fields: id, username, email, role
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse
{
    private Long id;
    private String username;
    private String email;
    private String role;
}