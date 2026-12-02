package com.familymanager.modules.relationship.dto.response;

import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;

import java.time.Instant;
import java.util.UUID;

public record RelationshipResponse(
        UUID id,
        UUID sourceMemberId,
        String sourceMemberName,
        UUID targetMemberId,
        String targetMemberName,
        RelationshipType relationshipType,
        ParentageType parentageType,
        Instant createdAt,
        Instant updatedAt
) {
}