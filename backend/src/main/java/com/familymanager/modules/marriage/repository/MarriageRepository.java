
package com.familymanager.modules.marriage.repository;

import com.familymanager.modules.marriage.entity.Marriage;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MarriageRepository
        extends JpaRepository<Marriage, UUID> {

    List<Marriage>
    findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(
            UUID ownerId
    );

    Optional<Marriage>
    findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
            UUID marriageId,
            UUID ownerId
    );
}
