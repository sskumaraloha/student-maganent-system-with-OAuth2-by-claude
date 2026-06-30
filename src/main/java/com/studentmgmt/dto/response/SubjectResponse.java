package com.studentmgmt.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record SubjectResponse(
        UUID id,
        String name,
        String code,
        String description,
        Integer credits
) {}
