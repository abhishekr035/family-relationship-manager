package com.familymanager.familytree.service;

import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.familytree.dto.FamilyTreeResponse;
import com.familymanager.modules.familytree.service.FamilyTreeService;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.marriage.repository.MarriageRepository;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import com.familymanager.modules.relationship.repository.RelationshipRepository;
import com.familymanager.security.CurrentUserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FamilyTreeServiceTest {

    @Mock
    private FamilyMemberRepository familyMemberRepository;

    @Mock
    private RelationshipRepository relationshipRepository;

    @Mock
    private MarriageRepository marriageRepository;

    @Mock
    private CurrentUserService currentUserService;

    private FamilyTreeService familyTreeService;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID selfId = UUID.randomUUID();
    private final UUID fatherId = UUID.randomUUID();
    private final UUID spouseId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        familyTreeService = new FamilyTreeService(
                familyMemberRepository,
                relationshipRepository,
                marriageRepository,
                currentUserService
        );

        when(currentUserService.getCurrentUserId()).thenReturn(ownerId);
    }

    @Test
    void shouldReturnFamilyTreeWithMembersRelationshipsAndMarriages() {
        FamilyMember self = mockMember(
                selfId, "Self", Gender.MALE, true
        );
        FamilyMember father = mockMember(
                fatherId, "Father", Gender.MALE, false
        );
        FamilyMember spouse = mockMember(
                spouseId, "Spouse", Gender.FEMALE, false
        );

        UUID relationshipId = UUID.randomUUID();
        Relationship parentRelationship = mock(Relationship.class);
        when(parentRelationship.getId()).thenReturn(relationshipId);
        when(parentRelationship.getSourceMember()).thenReturn(father);
        when(parentRelationship.getTargetMember()).thenReturn(self);
        when(parentRelationship.getRelationshipType())
                .thenReturn(RelationshipType.PARENT_OF);
        when(parentRelationship.getParentageType())
                .thenReturn(ParentageType.BIOLOGICAL);

        UUID marriageId = UUID.randomUUID();
        Marriage marriage = mock(Marriage.class);
        when(marriage.getId()).thenReturn(marriageId);
        when(marriage.getPartnerOne()).thenReturn(self);
        when(marriage.getPartnerTwo()).thenReturn(spouse);
        when(marriage.getMarriageDate())
                .thenReturn(LocalDate.of(2020, 2, 14));
        when(marriage.getEndDate()).thenReturn(null);
        when(marriage.getMarriageStatus())
                .thenReturn(MarriageStatus.ACTIVE);

        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.of(self));
        when(familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of(self, father, spouse));
        when(relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of(parentRelationship));
        when(marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(ownerId))
                .thenReturn(List.of(marriage));

        FamilyTreeResponse response = familyTreeService.getFamilyTree();

        assertNotNull(response);
        assertEquals(selfId, response.rootMemberId());

        assertEquals(3, response.members().size());
        assertEquals(selfId, response.members().get(0).id());
        assertEquals("Self", response.members().get(0).fullName());
        assertEquals(Gender.MALE, response.members().get(0).gender());
        assertTrue(response.members().get(0).self());

        assertEquals(fatherId, response.members().get(1).id());
        assertEquals("Father", response.members().get(1).fullName());
        assertFalse(response.members().get(1).self());

        assertEquals(1, response.relationships().size());
        FamilyTreeResponse.FamilyRelationshipEdge relationship =
                response.relationships().get(0);
        assertEquals(relationshipId, relationship.id());
        assertEquals(fatherId, relationship.sourceMemberId());
        assertEquals(selfId, relationship.targetMemberId());
        assertEquals(RelationshipType.PARENT_OF, relationship.relationshipType());
        assertEquals(ParentageType.BIOLOGICAL, relationship.parentageType());

        assertEquals(1, response.marriages().size());
        FamilyTreeResponse.FamilyMarriageEdge marriageEdge =
                response.marriages().get(0);
        assertEquals(marriageId, marriageEdge.id());
        assertEquals(selfId, marriageEdge.partnerOneId());
        assertEquals(spouseId, marriageEdge.partnerTwoId());
        assertEquals(LocalDate.of(2020, 2, 14), marriageEdge.marriageDate());
        assertNull(marriageEdge.endDate());
        assertEquals(MarriageStatus.ACTIVE, marriageEdge.marriageStatus());

        verify(currentUserService).getCurrentUserId();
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
    void shouldReturnSelfOnlyWhenNoOtherFamilyDataExists() {
        FamilyMember self = mockMember(
                selfId, "Self", Gender.OTHER, true
        );

        stubSelfAndEmptyGraph(self);

        FamilyTreeResponse response = familyTreeService.getFamilyTree();

        assertEquals(selfId, response.rootMemberId());
        assertEquals(1, response.members().size());
        assertEquals("Self", response.members().get(0).fullName());
        assertTrue(response.members().get(0).self());
        assertTrue(response.relationships().isEmpty());
        assertTrue(response.marriages().isEmpty());
    }

    @Test
    void shouldThrowNotFoundWhenSelfProfileDoesNotExist() {
        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> familyTreeService.getFamilyTree()
        );

        assertEquals(
                "Self profile not found. Please create your Self profile first.",
                exception.getMessage()
        );

        verify(familyMemberRepository)
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId);
        verifyNoInteractions(relationshipRepository, marriageRepository);
    }

    @Test
    void shouldPreserveLivingStatusAndDateOfDeathInMemberNode() {
        FamilyMember self = mockMember(
                selfId, "Self", Gender.FEMALE, true
        );
        LocalDate dateOfDeath = LocalDate.of(2022, 8, 10);
        when(self.getLivingStatus()).thenReturn(LivingStatus.DECEASED);
        when(self.getDateOfDeath()).thenReturn(dateOfDeath);

        stubSelfAndEmptyGraph(self);

        FamilyTreeResponse response = familyTreeService.getFamilyTree();

        assertEquals(LivingStatus.DECEASED,
                response.members().get(0).livingStatus());
        assertEquals(dateOfDeath,
                response.members().get(0).dateOfDeath());
    }

    private FamilyMember mockMember(
            UUID id,
            String name,
            Gender gender,
            boolean isSelf
    ) {
        FamilyMember member = mock(FamilyMember.class);
        when(member.getId()).thenReturn(id);
        when(member.getFullName()).thenReturn(name);
        when(member.getGender()).thenReturn(gender);
        when(member.getDateOfBirth()).thenReturn(LocalDate.of(1990, 1, 1));
        when(member.getLivingStatus()).thenReturn(LivingStatus.ALIVE);
        when(member.getDateOfDeath()).thenReturn(null);
        when(member.isSelf()).thenReturn(isSelf);
        return member;
    }

    private void stubSelfAndEmptyGraph(FamilyMember self) {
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
    }
}
