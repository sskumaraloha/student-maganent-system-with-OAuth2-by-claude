package com.studentmgmt.dto.response;

import lombok.Builder;

@Builder
public record FileResponse(
        String fileName,
        String originalFileName,
        String fileType,
        long fileSize,
        String downloadUrl
) {}
