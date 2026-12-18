package com.cdac.service;

import com.cdac.dto.UpdateUserRequest;
import com.cdac.dto.UserResponse;

public interface UserService {
    UserResponse getLoggedInUser(String email);

    UserResponse updateOwnProfile(String email, UpdateUserRequest request);

    UserResponse getUserById(Long id);
}
