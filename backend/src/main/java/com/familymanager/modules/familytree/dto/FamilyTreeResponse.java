
package com.familymanager.modules.familytree.dto;

import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FamilyTreeResponse(
        UUID rootMemberId,
        List<FamilyTreeNodeResponse> members,
        List<FamilyRelationshipEdge> relationships,
        List<FamilyMarriageEdge> marriages
) {

    public record FamilyRelationshipEdge(
            UUID id,
            UUID sourceMemberId,
            UUID targetMemberId,
            RelationshipType relationshipType,
            ParentageType parentageType
    ) {
    }

    public record FamilyMarriageEdge(
            UUID id,
            UUID partnerOneId,
            UUID partnerTwoId,
            LocalDate marriageDate,
            LocalDate endDate,
            MarriageStatus marriageStatus
    ) {
    }
}
