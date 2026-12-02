package com.familymanager.modules.kinship.service;

import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.engine.KinshipEngine;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.repository.MarriageRepository;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.repository.RelationshipRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class KinshipService {

    private final FamilyMemberRepository familyMemberRepository;
    private final RelationshipRepository relationshipRepository;
    private final MarriageRepository marriageRepository;
    private final KinshipEngine kinshipEngine;

    public KinshipService(
            FamilyMemberRepository familyMemberRepository,
            RelationshipRepository relationshipRepository,
            MarriageRepository marriageRepository
    ) {
        this.familyMemberRepository = familyMemberRepository;
        this.relationshipRepository = relationshipRepository;
        this.marriageRepository = marriageRepository;
        this.kinshipEngine = new KinshipEngine();
    }

    public List<KinshipResult> calculateKinship(UUID ownerId) {

        FamilyMember self = familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Self profile not found."
                ));

        List<FamilyMember> members =
                familyMemberRepository
                        .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
                                ownerId
                        );

        List<Relationship> relationships =
                relationshipRepository
                        .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
                                ownerId
                        );

        List<Marriage> marriages =
                marriageRepository
                        .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(
                                ownerId
                        );

        return kinshipEngine.calculate(
                self.getId(),
                members,
                relationships,
                marriages
        );
    }
}