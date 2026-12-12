package com.incubyte.booking.web;

import com.incubyte.booking.domain.UserRole;

import java.util.UUID;

public record RegisterResponse(UUID id, String name, String email, UserRole role) {
}