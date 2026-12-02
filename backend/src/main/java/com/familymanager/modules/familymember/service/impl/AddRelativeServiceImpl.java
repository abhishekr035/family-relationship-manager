
package com.familymanager.modules.familymember.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.modules.familymember.dto.request.AddRelativeRequest;
import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.AddRelativeResponse;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.RelativeType;
import com.familymanager.modules.familymember.service.AddRelativeService;
import com.familymanager.modules.familymember.service.FamilyMemberService;
import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.service.MarriageService;
import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import com.familymanager.modules.relationship.service.RelationshipService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AddRelativeServiceImpl implements AddRelativeService {

    private final FamilyMemberService familyMemberService;
    private final RelationshipService relationshipService;
    private final MarriageService marriageService;

    public AddRelativeServiceImpl(
            FamilyMemberService familyMemberService,
            RelationshipService relationshipService,
            MarriageService marriageService
    ) {
        this.familyMemberService = familyMemberService;
        this.relationshipService = relationshipService;
        this.marriageService = marriageService;
    }

    @Override
    public AddRelativeResponse addRelative(
            UUID selectedMemberId,
            AddRelativeRequest request
    ) {

        // 1. Validate the request.
        validateRequest(selectedMemberId, request);

        // 2. Verify that the selected member belongs to the current user
        //    and is active.
        familyMemberService.getById(selectedMemberId);

        // 3. Resolve or create the relative.
        boolean newlyCreated = request.newMember() != null;

        FamilyMemberResponse relative;

        if (newlyCreated) {

            validateGender(
                    request.relativeType(),
                    request.newMember().gender()
            );

            relative = familyMemberService.create(request.newMember());

        } else {

            relative = familyMemberService.getById(
                    request.existingMemberId()
            );

            validateGender(
                    request.relativeType(),
                    relative.gender()
            );
        }

        // 4. Prevent connecting a member to themselves.
        if (selectedMemberId.equals(relative.id())) {
            throw new BadRequestException(
                    "A family member cannot be connected to themselves"
            );
        }

        // 5. Create the appropriate connection.
        RelationshipResponse relationship = null;
        MarriageResponse marriage = null;

        if (request.relativeType() == RelativeType.SPOUSE) {

            CreateMarriageRequest marriageRequest =
                    new CreateMarriageRequest(
                            selectedMemberId,
                            relative.id(),
                            request.marriageDate(),
                            request.marriageEndDate(),
                            request.marriageStatus(),
                            request.marriageNotes()
                    );

            marriage = marriageService.create(marriageRequest);

        } else {

            CreateRelationshipRequest relationshipRequest =
                    buildRelationshipRequest(
                            selectedMemberId,
                            relative.id(),
                            request
                    );

            relationship = relationshipService.create(
                    relationshipRequest
            );
        }

        // 6. Return the result.
        return new AddRelativeResponse(
                selectedMemberId,
                request.relativeType(),
                relative,
                newlyCreated,
                relationship,
                marriage
        );
    }

    private void validateRequest(
            UUID selectedMemberId,
            AddRelativeRequest request
    ) {

        if (selectedMemberId == null) {
            throw new BadRequestException(
                    "Selected family member ID is required"
            );
        }

        if (request == null) {
            throw new BadRequestException(
                    "Add relative request is required"
            );
        }

        if (request.relativeType() == null) {
            throw new BadRequestException(
                    "Relative type is required"
            );
        }

        boolean hasExistingMember =
                request.existingMemberId() != null;

        boolean hasNewMember =
                request.newMember() != null;

        // Exactly one of these must be supplied.
        if (hasExistingMember == hasNewMember) {
            throw new BadRequestException(
                    "Provide exactly one of existingMemberId or newMember"
            );
        }

        if (hasExistingMember
                && selectedMemberId.equals(request.existingMemberId())) {

            throw new BadRequestException(
                    "A family member cannot be connected to themselves"
            );
        }

        validateRelationshipFields(request);
    }

    private void validateRelationshipFields(
            AddRelativeRequest request
    ) {

        boolean isParentChild =
                request.relativeType() == RelativeType.FATHER
                        || request.relativeType() == RelativeType.MOTHER
                        || request.relativeType() == RelativeType.SON
                        || request.relativeType() == RelativeType.DAUGHTER;

        boolean isSpouse =
                request.relativeType() == RelativeType.SPOUSE;

        if (isParentChild && request.parentageType() == null) {
            throw new BadRequestException(
                    "Parentage type is required for parent-child relationships"
            );
        }

        if (!isParentChild && request.parentageType() != null) {
            throw new BadRequestException(
                    "Parentage type is only applicable to parent-child relationships"
            );
        }

        if (!isSpouse && hasMarriageDetails(request)) {
            throw new BadRequestException(
                    "Marriage details can only be provided for a spouse"
            );
        }
    }

    private boolean hasMarriageDetails(AddRelativeRequest request) {

        return request.marriageDate() != null
                || request.marriageEndDate() != null
                || request.marriageStatus() != null
                || request.marriageNotes() != null;
    }

    private void validateGender(
            RelativeType relativeType,
            Gender gender
    ) {

        if (gender == null) {
            throw new BadRequestException(
                    "Gender is required for the selected relative"
            );
        }

        Gender expectedGender = switch (relativeType) {
            case FATHER, SON, BROTHER -> Gender.MALE;
            case MOTHER, DAUGHTER, SISTER -> Gender.FEMALE;
            case SPOUSE -> null;
        };

        if (expectedGender != null && gender != expectedGender) {
            throw new BadRequestException(
                    relativeType + " must have gender " + expectedGender
            );
        }
    }

    private CreateRelationshipRequest buildRelationshipRequest(
            UUID selectedMemberId,
            UUID relativeId,
            AddRelativeRequest request
    ) {

        RelativeType relativeType = request.relativeType();

        UUID sourceMemberId;
        UUID targetMemberId;
        RelationshipType relationshipType;

        switch (relativeType) {

            case FATHER, MOTHER -> {
                // Relative is the parent of the selected member.
                sourceMemberId = relativeId;
                targetMemberId = selectedMemberId;
                relationshipType = RelationshipType.PARENT_OF;
            }

            case SON, DAUGHTER -> {
                // Selected member is the parent of the relative.
                sourceMemberId = selectedMemberId;
                targetMemberId = relativeId;
                relationshipType = RelationshipType.PARENT_OF;
            }

            case BROTHER, SISTER -> {
                // Sibling relationships are represented as sibling edges.
                sourceMemberId = selectedMemberId;
                targetMemberId = relativeId;
                relationshipType = RelationshipType.SIBLING_OF;
            }

            case SPOUSE -> throw new BadRequestException(
                    "Spouse connections must use the marriage service"
            );

            default -> throw new BadRequestException(
                    "Unsupported relative type"
            );
        }

        ParentageType parentageType =
                relationshipType == RelationshipType.PARENT_OF
                        ? request.parentageType()
                        : null;

        return new CreateRelationshipRequest(
                sourceMemberId,
                targetMemberId,
                relationshipType,
                parentageType
        );
    }
}
