package com.app.taskmanagement.services;

import com.app.taskmanagement.dtos.UserRequest;
import com.app.taskmanagement.dtos.UserResponse;
import com.app.taskmanagement.entities.User;
import com.app.taskmanagement.enums.UserRole;
import com.app.taskmanagement.exceptions.ResourceNotFoundException;
import com.app.taskmanagement.repositories.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id, User currentUser) {
        if (!isAdmin(currentUser) && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Access denied");
        }
        return UserResponse.from(getUser(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                UserRole.USER
        );
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request, User currentUser) {
        if (!isAdmin(currentUser) && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Access denied");
        }
        User user = getUser(id);
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        if (isAdmin(currentUser) && request.role() != null) {
            user.setRole(request.role());
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        if (!isAdmin(currentUser) && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Access denied");
        }
        userRepository.delete(getUser(id));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == UserRole.ADMIN;
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
