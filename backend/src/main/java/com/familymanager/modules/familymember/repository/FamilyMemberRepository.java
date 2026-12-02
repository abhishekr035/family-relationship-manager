
package com.familymanager.modules.familymember.repository;

import com.familymanager.modules.familymember.entity.FamilyMember;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FamilyMemberRepository
        extends JpaRepository<FamilyMember, UUID> {

    // Existing methods retained for compatibility with other modules.
    List<FamilyMember> findAllByOwner_IdOrderByCreatedAtAsc(
            UUID ownerId
    );

    Optional<FamilyMember> findByIdAndOwner_Id(
            UUID memberId,
            UUID ownerId
    );

    boolean existsByOwner_IdAndSelfTrue(UUID ownerId);

    Optional<FamilyMember> findByOwner_IdAndSelfTrue(UUID ownerId);

    // Active family-member queries.
    List<FamilyMember>
    findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
            UUID ownerId
    );

    Optional<FamilyMember> findByIdAndOwner_IdAndDeletedAtIsNull(
            UUID memberId,
            UUID ownerId
    );

    Optional<FamilyMember>
    findByOwner_IdAndSelfTrueAndDeletedAtIsNull(
            UUID ownerId
    );

    // Deleted family-member query for restoration.
    Optional<FamilyMember> findByIdAndOwner_IdAndDeletedAtIsNotNull(
            UUID memberId,
            UUID ownerId
    );
}
