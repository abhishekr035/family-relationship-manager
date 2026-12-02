package com.familymanager.modules.relationship.repository;

import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.enums.RelationshipType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RelationshipRepository
        extends JpaRepository<Relationship, UUID> {

    List<Relationship> findAllByOwner_IdOrderByCreatedAtAsc(UUID ownerId);

    List<Relationship> findAllByOwner_IdAndRelationshipType(
            UUID ownerId,
            RelationshipType relationshipType
    );

    Optional<Relationship> findByIdAndOwner_Id(
            UUID id,
            UUID ownerId
    );

    boolean existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
            UUID ownerId,
            RelationshipType relationshipType,
            UUID sourceMemberId,
            UUID targetMemberId
    );


    boolean existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_IdAndIdNot(
            UUID ownerId,
            RelationshipType relationshipType,
            UUID sourceMemberId,
            UUID targetMemberId,
            UUID excludedRelationshipId
    );

    List<Relationship>
    findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
            UUID ownerId,
            RelationshipType relationshipType
    );

    List<Relationship>
    findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
            UUID ownerId
    );

    Optional<Relationship>
    findByIdAndOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
            UUID id,
            UUID ownerId
    );

}