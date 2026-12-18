package com.cdac.dto;

import com.cdac.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private Role role;
    private boolean accountEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
