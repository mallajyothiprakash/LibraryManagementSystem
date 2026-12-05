package com.library.dto;

import java.time.LocalDateTime;

public record MemberResponseDTO(Long id, String fullName, String email, String phone,
                                boolean active, LocalDateTime createdAt) {}
