
package com.familymanager.modules.user.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        boolean active,
        boolean emailVerified,
        Instant createdAt,
        Instant updatedAt
) {
}
