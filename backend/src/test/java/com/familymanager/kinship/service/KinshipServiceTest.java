package com.familymanager.kinship.service;

import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.enums.KinshipType;
import com.familymanager.modules.kinship.service.KinshipService;
import com.familymanager.modules.marriage.repository.MarriageRepository;
import com.familymanager.modules.relationship.repository.RelationshipRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KinshipServiceTest {

    @Mock
    private FamilyMemberRepository familyMemberRepository;

    @Mock
    private RelationshipRepository relationshipRepository;

    @Mock
    private MarriageRepository marriageRepository;

    private KinshipService kinshipService;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID selfId = UUID.randomUUID();

    private FamilyMember self;

    @BeforeEach
    void setUp() {
        kinshipService = new KinshipService(
                familyMemberRepository,
                relationshipRepository,
                marriageRepository
        );

        self = mock(FamilyMember.class);
    }

    @Test
    void shouldCalculateKinshipForExistingSelf() {

        when(self.getId()).thenReturn(selfId);
        when(self.getFullName()).thenReturn("Self");
        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.of(self));

        when(familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of(self));

        when(relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of());

        when(marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of());

        List<KinshipResult> results =
                kinshipService.calculateKinship(ownerId);

        assertNotNull(results);
        assertEquals(1, results.size());

        assertEquals(selfId, results.get(0).memberId());
        assertEquals(List.of(KinshipType.SELF),
                results.get(0).relationships());

        verify(familyMemberRepository)
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId);

        verify(familyMemberRepository)
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(ownerId);

        verify(relationshipRepository)
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(ownerId);

        verify(marriageRepository)
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(ownerId);
    }

    @Test
    void shouldThrowExceptionWhenSelfProfileDoesNotExist() {

        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> kinshipService.calculateKinship(ownerId)
        );

        assertEquals("Self profile not found.", exception.getMessage());

        verify(familyMemberRepository)
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId);

        verifyNoInteractions(relationshipRepository, marriageRepository);
    }

    @Test
    void shouldReturnEmptyRelationshipsWhenOnlySelfExists() {

        when(self.getId()).thenReturn(selfId);
        when(self.getFullName()).thenReturn("Self");
        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.of(self));

        when(familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of(self));

        when(relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of());

        when(marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of());

        List<KinshipResult> results =
                kinshipService.calculateKinship(ownerId);

        assertEquals(1, results.size());
        assertTrue(results.get(0).relationships()
                .contains(KinshipType.SELF));
    }
}
