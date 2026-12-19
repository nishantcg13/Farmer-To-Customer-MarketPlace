package com.cdac.serviceImpl;

import com.cdac.dto.UpdateUserRequest;
import com.cdac.dto.UserResponse;
import com.cdac.entity.User;
import com.cdac.repository.UserRepository;
import com.cdac.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponse getLoggedInUser(String email) {
        User user = findByEmail(email);
        return mapToResponse(user);
    }

    @Override
    public UserResponse updateOwnProfile(String email, UpdateUserRequest request) {
        User user = findByEmail(email);
        user.setName(request.getName());
        user.setMobileNumber(request.getMobileNumber());
        User updated = userRepository.save(user);
        return mapToResponse(updated);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return mapToResponse(user);
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getRole(),
                user.isAccountEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
