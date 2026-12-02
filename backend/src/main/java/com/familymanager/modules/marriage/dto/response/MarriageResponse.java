
package com.familymanager.modules.marriage.dto.response;

import com.familymanager.modules.marriage.enums.MarriageStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MarriageResponse(

        UUID id,

        UUID partnerOneId,
        String partnerOneName,

        UUID partnerTwoId,
        String partnerTwoName,

        LocalDate marriageDate,
        LocalDate endDate,

        MarriageStatus marriageStatus,

        String notes,

        Instant createdAt,
        Instant updatedAt

) {
}
