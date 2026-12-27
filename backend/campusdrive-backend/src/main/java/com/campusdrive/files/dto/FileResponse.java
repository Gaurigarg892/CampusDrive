package com.campusdrive.files.dto;

import java.time.LocalDateTime;

public record FileResponse(
        Long id,
        String fileName,
        String contentType,
        Long size,
        LocalDateTime uploadedAt
) {}