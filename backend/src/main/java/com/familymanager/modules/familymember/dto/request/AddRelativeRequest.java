
package com.familymanager.modules.familymember.dto.request;

import com.familymanager.modules.familymember.enums.RelativeType;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.relationship.enums.ParentageType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record AddRelativeRequest(

        @NotNull(message = "Relative type is required")
        RelativeType relativeType,

        // Provide this when connecting an existing family member.
        UUID existingMemberId,

        // Provide this when creating a new family member.
        @Valid
        CreateFamilyMemberRequest newMember,

        // Required for parent-child relationships.
        ParentageType parentageType,

        // Used when relativeType is SPOUSE.
        LocalDate marriageDate,

        LocalDate marriageEndDate,

        MarriageStatus marriageStatus,

        @Size(max = 5000, message = "Marriage notes cannot exceed 5000 characters")
        String marriageNotes

) {
}
