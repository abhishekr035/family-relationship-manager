
package com.familymanager.modules.familymember.dto.response;

import com.familymanager.modules.familymember.enums.RelativeType;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;

import java.util.UUID;

public record AddRelativeResponse(

        UUID selectedMemberId,

        RelativeType relativeType,

        FamilyMemberResponse relative,

        boolean newlyCreated,

        // Null when the connection is a marriage.
        RelationshipResponse relationship,

        // Null when the connection is a parent-child or sibling relationship.
        MarriageResponse marriage

) {
}
