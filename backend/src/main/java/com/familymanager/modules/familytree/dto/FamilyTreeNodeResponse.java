
package com.familymanager.modules.familytree.dto;

import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;

import java.time.LocalDate;
import java.util.UUID;

public record FamilyTreeNodeResponse(
        UUID id,
        String fullName,
        Gender gender,
        LocalDate dateOfBirth,
        LivingStatus livingStatus,
        LocalDate dateOfDeath,
        boolean self
) {
}
