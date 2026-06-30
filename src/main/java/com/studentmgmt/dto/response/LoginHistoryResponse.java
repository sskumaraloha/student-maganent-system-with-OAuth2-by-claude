package com.studentmgmt.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record LoginHistoryResponse(
        UUID id,
        LocalDateTime loginTime,
        String ipAddress,
        String userAgent,
        boolean success,
        String failureReason,
        String location
) {}
