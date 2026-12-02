
package com.familymanager.relationship.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.request.UpdateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.entity.Relationship;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import com.familymanager.modules.relationship.mapper.RelationshipMapper;
import com.familymanager.modules.relationship.repository.RelationshipRepository;
import com.familymanager.modules.relationship.service.impl.RelationshipServiceImpl;
import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.repository.UserRepository;
import com.familymanager.security.CurrentUserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelationshipServiceImplTest {

    @Mock
    private RelationshipRepository relationshipRepository;

    @Mock
    private FamilyMemberRepository familyMemberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private RelationshipMapper relationshipMapper;

    @Mock
    private User owner;

    private RelationshipServiceImpl relationshipService;

    private final UUID ownerId = UUID.randomUUID();

    private final UUID parentId = UUID.randomUUID();
    private final UUID childId = UUID.randomUUID();
    private final UUID relationshipId = UUID.randomUUID();

    private FamilyMember parent;
    private FamilyMember child;

    private RelationshipResponse response;

    @BeforeEach
    void setUp() {
        relationshipService = new RelationshipServiceImpl(
                relationshipRepository,
                familyMemberRepository,
                userRepository,
                currentUserService,
                relationshipMapper
        );

        parent = mock(FamilyMember.class);
        child = mock(FamilyMember.class);

        when(currentUserService.getCurrentUserId())
                .thenReturn(ownerId);

        response = new RelationshipResponse(
                relationshipId,
                parentId,
                "Father",
                childId,
                "Child",
                RelationshipType.PARENT_OF,
                ParentageType.BIOLOGICAL,
                null,
                null
        );
    }

    private void mockOwnedMembers() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(parentId, ownerId))
                .thenReturn(Optional.of(parent));

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(childId, ownerId))
                .thenReturn(Optional.of(child));
    }

    private void mockMemberIdentity() {
        when(parent.getId()).thenReturn(parentId);
        when(child.getId()).thenReturn(childId);
    }

    private void mockParentCreation() {
        mockMemberIdentity();
        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId
                ))
                .thenReturn(false);

        when(relationshipRepository
                .findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
                        ownerId,
                        RelationshipType.PARENT_OF
                ))
                .thenReturn(List.of());

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(relationshipRepository.save(any(Relationship.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(relationshipMapper.toResponse(any(Relationship.class)))
                .thenReturn(response);
    }

    private CreateRelationshipRequest parentRequest() {
        return new CreateRelationshipRequest(
                parentId,
                childId,
                RelationshipType.PARENT_OF,
                ParentageType.BIOLOGICAL
        );
    }

    private UpdateRelationshipRequest parentUpdateRequest() {
        return new UpdateRelationshipRequest(
                parentId,
                childId,
                RelationshipType.PARENT_OF,
                ParentageType.ADOPTIVE
        );
    }

    @Test
    void shouldCreateParentChildRelationship() {
        mockParentCreation();

        RelationshipResponse result =
                relationshipService.create(parentRequest());

        ArgumentCaptor<Relationship> captor =
                ArgumentCaptor.forClass(Relationship.class);

        verify(relationshipRepository).save(captor.capture());

        Relationship saved = captor.getValue();

        assertEquals(owner, saved.getOwner());
        assertEquals(parent, saved.getSourceMember());
        assertEquals(child, saved.getTargetMember());
        assertEquals(RelationshipType.PARENT_OF,
                saved.getRelationshipType());
        assertEquals(ParentageType.BIOLOGICAL,
                saved.getParentageType());

        assertEquals(response, result);
    }

    @Test
    void shouldCreateSiblingRelationshipInCanonicalUuidOrder() {
        UUID lowerId = new UUID(0L, 1L);
        UUID higherId = new UUID(0L, 2L);

        FamilyMember lowerMember = mock(FamilyMember.class);
        FamilyMember higherMember = mock(FamilyMember.class);

        when(lowerMember.getId()).thenReturn(lowerId);
        when(higherMember.getId()).thenReturn(higherId);

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(higherId, ownerId))
                .thenReturn(Optional.of(higherMember));

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(lowerId, ownerId))
                .thenReturn(Optional.of(lowerMember));

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        RelationshipType.SIBLING_OF,
                        lowerId,
                        higherId
                ))
                .thenReturn(false);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(relationshipRepository.save(any(Relationship.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(relationshipMapper.toResponse(any(Relationship.class)))
                .thenReturn(response);

        CreateRelationshipRequest request =
                new CreateRelationshipRequest(
                        higherId,
                        lowerId,
                        RelationshipType.SIBLING_OF,
                        null
                );

        relationshipService.create(request);

        ArgumentCaptor<Relationship> captor =
                ArgumentCaptor.forClass(Relationship.class);

        verify(relationshipRepository).save(captor.capture());

        assertEquals(lowerMember, captor.getValue().getSourceMember());
        assertEquals(higherMember, captor.getValue().getTargetMember());
        assertNull(captor.getValue().getParentageType());
    }

    @Test
    void shouldRejectRelationshipBetweenSameMember() {
        UUID sameId = UUID.randomUUID();

        CreateRelationshipRequest request =
                new CreateRelationshipRequest(
                        sameId,
                        sameId,
                        RelationshipType.PARENT_OF,
                        ParentageType.BIOLOGICAL
                );

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> relationshipService.create(request)
        );

        assertEquals(
                "A family member cannot have a relationship with themselves",
                exception.getMessage()
        );

        verifyNoInteractions(familyMemberRepository, relationshipRepository);
    }

    @Test
    void shouldRejectParentChildRelationshipWithoutParentageType() {
        CreateRelationshipRequest request =
                new CreateRelationshipRequest(
                        parentId,
                        childId,
                        RelationshipType.PARENT_OF,
                        null
                );

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> relationshipService.create(request)
        );

        assertEquals(
                "Parentage type is required for parent-child relationships",
                exception.getMessage()
        );

        verifyNoInteractions(familyMemberRepository, relationshipRepository);
    }

    @Test
    void shouldRejectSiblingRelationshipWithParentageType() {
        CreateRelationshipRequest request =
                new CreateRelationshipRequest(
                        parentId,
                        childId,
                        RelationshipType.SIBLING_OF,
                        ParentageType.BIOLOGICAL
                );

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> relationshipService.create(request)
        );

        assertEquals(
                "Parentage type must be null for sibling relationships",
                exception.getMessage()
        );

        verifyNoInteractions(familyMemberRepository, relationshipRepository);
    }

    @Test
    void shouldRejectDuplicateRelationship() {
        mockMemberIdentity();
        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId
                ))
                .thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> relationshipService.create(parentRequest())
        );

        assertEquals(
                "This relationship already exists",
                exception.getMessage()
        );

        verify(relationshipRepository, never()).save(any());
    }

    @Test
    void shouldRejectFamilyMemberNotOwnedByCurrentUser() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(parentId, ownerId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> relationshipService.create(parentRequest())
        );

        assertEquals(
                "Active family member not found in your account: " + parentId,
                exception.getMessage()
        );

        verify(relationshipRepository, never()).save(any());
    }

    @Test
    void shouldRejectParentChildCycle() {
        mockMemberIdentity();
        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId
                ))
                .thenReturn(false);

        Relationship existingEdge = mock(Relationship.class);

        when(existingEdge.getSourceMember()).thenReturn(child);
        when(existingEdge.getTargetMember()).thenReturn(parent);

        when(relationshipRepository
                .findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
                        ownerId,
                        RelationshipType.PARENT_OF
                ))
                .thenReturn(List.of(existingEdge));

        // Existing edge: child -> parent.
        // Proposed edge: parent -> child.
        // Together they would create a cycle.

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> relationshipService.create(parentRequest())
        );

        assertEquals(
                "This relationship would create a parent-child cycle",
                exception.getMessage()
        );

        verify(relationshipRepository, never()).save(any());
    }

    @Test
    void shouldRejectCreationWhenUserAccountDoesNotExist() {
        mockMemberIdentity();
        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId
                ))
                .thenReturn(false);

        when(relationshipRepository
                .findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
                        ownerId,
                        RelationshipType.PARENT_OF
                ))
                .thenReturn(List.of());

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> relationshipService.create(parentRequest())
        );

        assertEquals("User account not found", exception.getMessage());

        verify(relationshipRepository, never()).save(any());
    }

    @Test
    void shouldUpdateRelationshipSuccessfully() {
        mockMemberIdentity();
        Relationship existing = mock(Relationship.class);

        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.of(existing));

        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_IdAndIdNot(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId,
                        relationshipId
                ))
                .thenReturn(false);

        when(relationshipRepository
                .findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
                        ownerId,
                        RelationshipType.PARENT_OF
                ))
                .thenReturn(List.of());

        when(relationshipRepository.saveAndFlush(existing))
                .thenReturn(existing);

        when(relationshipMapper.toResponse(existing))
                .thenReturn(response);

        RelationshipResponse result =
                relationshipService.update(
                        relationshipId,
                        parentUpdateRequest()
                );

        verify(existing).setSourceMember(parent);
        verify(existing).setTargetMember(child);
        verify(existing).setRelationshipType(RelationshipType.PARENT_OF);
        verify(existing).setParentageType(ParentageType.ADOPTIVE);

        verify(relationshipRepository).saveAndFlush(existing);
        assertEquals(response, result);
    }

    @Test
    void shouldRejectUpdateWhenRelationshipDoesNotExist() {
        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> relationshipService.update(
                        relationshipId,
                        parentUpdateRequest()
                )
        );

        assertEquals("Relationship not found", exception.getMessage());

        verify(relationshipRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRejectUpdateThatDuplicatesAnotherRelationship() {
        mockMemberIdentity();
        Relationship existing = mock(Relationship.class);

        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.of(existing));

        mockOwnedMembers();

        when(relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_IdAndIdNot(
                        ownerId,
                        RelationshipType.PARENT_OF,
                        parentId,
                        childId,
                        relationshipId
                ))
                .thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> relationshipService.update(
                        relationshipId,
                        parentUpdateRequest()
                )
        );

        assertEquals(
                "This relationship already exists",
                exception.getMessage()
        );

        verify(relationshipRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturnAllRelationshipsForCurrentUser() {
        Relationship relationship = mock(Relationship.class);

        when(relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                ))
                .thenReturn(List.of(relationship));

        when(relationshipMapper.toResponse(relationship))
                .thenReturn(response);

        List<RelationshipResponse> results =
                relationshipService.getAll();

        assertEquals(1, results.size());
        assertEquals(response, results.get(0));

        verify(relationshipRepository)
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                );
    }

    @Test
    void shouldReturnRelationshipById() {
        Relationship relationship = mock(Relationship.class);

        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.of(relationship));

        when(relationshipMapper.toResponse(relationship))
                .thenReturn(response);

        RelationshipResponse result =
                relationshipService.getById(relationshipId);

        assertEquals(response, result);
    }

    @Test
    void shouldDeleteRelationship() {
        Relationship relationship = mock(Relationship.class);

        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.of(relationship));

        relationshipService.delete(relationshipId);

        verify(relationshipRepository).delete(relationship);
    }

    @Test
    void shouldNotDeleteRelationshipThatDoesNotBelongToUser() {
        when(relationshipRepository.findByIdAndOwner_Id(
                relationshipId,
                ownerId
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> relationshipService.delete(relationshipId)
        );

        verify(relationshipRepository, never()).delete(any());
    }
}
