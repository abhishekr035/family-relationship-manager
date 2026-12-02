
package com.familymanager.modules.media.dto;

import com.familymanager.modules.media.enums.MediaCategory;

import java.time.Instant;
import java.util.UUID;

public record MediaResponse(
        UUID id,
        UUID familyMemberId,
        String originalFilename,
        String contentType,
        long fileSizeBytes,
        MediaCategory mediaCategory,
        boolean current,
        String altText,
        Instant createdAt,
        Instant updatedAt
) {
}
