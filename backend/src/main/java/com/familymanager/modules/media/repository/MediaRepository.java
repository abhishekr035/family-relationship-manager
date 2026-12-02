
package com.familymanager.modules.media.repository;

import com.familymanager.modules.media.entity.MediaFile;
import com.familymanager.modules.media.enums.MediaCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MediaRepository extends JpaRepository<MediaFile, UUID> {

    List<MediaFile>
    findAllByOwner_IdAndFamilyMember_IdOrderByCreatedAtDesc(
            UUID ownerId,
            UUID familyMemberId
    );

    Optional<MediaFile> findByIdAndOwner_Id(
            UUID mediaId,
            UUID ownerId
    );

    Optional<MediaFile>
    findByOwner_IdAndFamilyMember_IdAndMediaCategoryAndCurrentTrue(
            UUID ownerId,
            UUID familyMemberId,
            MediaCategory mediaCategory
    );

    List<MediaFile>
    findAllByOwner_IdAndFamilyMember_IdAndMediaCategoryOrderByCreatedAtDesc(
            UUID ownerId,
            UUID familyMemberId,
            MediaCategory mediaCategory
    );
}
