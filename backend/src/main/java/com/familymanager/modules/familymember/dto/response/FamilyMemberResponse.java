
package com.familymanager.modules.familymember.dto.response;

import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FamilyMemberResponse(

        UUID id,
        boolean self,
        String fullName,
        LocalDate dateOfBirth,
        Gender gender,
        String address,
        String phoneNumber,
        String email,
        String placeOfBirth,
        String nativePlace,
        String occupation,
        String education,
        String bloodGroup,
        LivingStatus livingStatus,
        LocalDate dateOfDeath,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
