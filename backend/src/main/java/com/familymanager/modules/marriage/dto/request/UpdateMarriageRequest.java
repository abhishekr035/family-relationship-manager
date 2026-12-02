
package com.familymanager.modules.marriage.dto.request;

import com.familymanager.modules.marriage.enums.MarriageStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateMarriageRequest(

        @NotNull(message = "First partner is required")
        UUID partnerOneId,

        @NotNull(message = "Second partner is required")
        UUID partnerTwoId,

        LocalDate marriageDate,

        LocalDate endDate,

        @NotNull(message = "Marriage status is required")
        MarriageStatus marriageStatus,

        @Size(max = 5000, message = "Notes cannot exceed 5000 characters")
        String notes

) {
}
