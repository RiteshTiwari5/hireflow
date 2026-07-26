package com.ritesh.hireflow.dto;

import com.ritesh.hireflow.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String message;
    private String email;
    private Role role;
    private String token;

}
