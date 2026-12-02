
package com.familymanager.modules.familytree.service;

import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.familytree.dto.FamilyTreeNodeResponse;
import com.familymanager.modules.familytree.dto.FamilyTreeResponse;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.repository.MarriageRepository;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.repository.RelationshipRepository;
import com.familymanager.security.CurrentUserService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class FamilyTreeService {

    private final FamilyMemberRepository familyMemberRepository;
    private final RelationshipRepository relationshipRepository;
    private final MarriageRepository marriageRepository;
    private final CurrentUserService currentUserService;

    public FamilyTreeService(
            FamilyMemberRepository familyMemberRepository,
            RelationshipRepository relationshipRepository,
            MarriageRepository marriageRepository,
            CurrentUserService currentUserService
    ) {
        this.familyMemberRepository = familyMemberRepository;
        this.relationshipRepository = relationshipRepository;
        this.marriageRepository = marriageRepository;
        this.currentUserService = currentUserService;
    }

    public FamilyTreeResponse getFamilyTree() {

        UUID ownerId = currentUserService.getCurrentUserId();

        // Every family tree must have one active Self profile.
        FamilyMember self = familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Self profile not found. Please create your Self profile first."
                ));

        // Retrieve only active family members belonging to this account.
        List<FamilyMember> members = familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                );

        // Retrieve relationships only when both members are active.
        List<Relationship> relationships = relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                );

        // Retrieve marriages only when both partners are active.
        List<Marriage> marriages = marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                );

        List<FamilyTreeNodeResponse> memberNodes = members
                .stream()
                .map(this::toNodeResponse)
                .toList();

        List<FamilyTreeResponse.FamilyRelationshipEdge> relationshipEdges =
                relationships.stream()
                        .map(this::toRelationshipEdge)
                        .toList();

        List<FamilyTreeResponse.FamilyMarriageEdge> marriageEdges =
                marriages.stream()
                        .map(this::toMarriageEdge)
                        .toList();

        return new FamilyTreeResponse(
                self.getId(),
                memberNodes,
                relationshipEdges,
                marriageEdges
        );
    }

    private FamilyTreeNodeResponse toNodeResponse(
            FamilyMember member
    ) {
        return new FamilyTreeNodeResponse(
                member.getId(),
                member.getFullName(),
                member.getGender(),
                member.getDateOfBirth(),
                member.getLivingStatus(),
                member.getDateOfDeath(),
                member.isSelf()
        );
    }

    private FamilyTreeResponse.FamilyRelationshipEdge
    toRelationshipEdge(Relationship relationship) {

        return new FamilyTreeResponse.FamilyRelationshipEdge(
                relationship.getId(),
                relationship.getSourceMember().getId(),
                relationship.getTargetMember().getId(),
                relationship.getRelationshipType(),
                relationship.getParentageType()
        );
    }

    private FamilyTreeResponse.FamilyMarriageEdge
    toMarriageEdge(Marriage marriage) {

        return new FamilyTreeResponse.FamilyMarriageEdge(
                marriage.getId(),
                marriage.getPartnerOne().getId(),
                marriage.getPartnerTwo().getId(),
                marriage.getMarriageDate(),
                marriage.getEndDate(),
                marriage.getMarriageStatus()
        );
    }
}
