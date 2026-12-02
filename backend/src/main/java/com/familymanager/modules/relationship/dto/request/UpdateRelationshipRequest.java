
package com.familymanager.modules.relationship.dto.request;

import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateRelationshipRequest(

        @NotNull(message = "Source family member ID is required")
        UUID sourceMemberId,

        @NotNull(message = "Target family member ID is required")
        UUID targetMemberId,

        @NotNull(message = "Relationship type is required")
        RelationshipType relationshipType,

        ParentageType parentageType
) {
}
