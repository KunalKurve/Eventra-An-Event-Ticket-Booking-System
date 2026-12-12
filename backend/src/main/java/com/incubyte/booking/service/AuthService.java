package com.incubyte.booking.service;

import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
import com.incubyte.booking.exception.ApiException;
import com.incubyte.booking.repository.UserRepository;
import com.incubyte.booking.web.RegisterRequest;
import com.incubyte.booking.web.RegisterResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = new User(request.name(), request.email(),
                passwordEncoder.encode(request.password()), UserRole.USER);
        User savedUser = userRepository.save(user);

        return new RegisterResponse(savedUser.getId(), savedUser.getName(),
                savedUser.getEmail(), savedUser.getRole());
    }
}