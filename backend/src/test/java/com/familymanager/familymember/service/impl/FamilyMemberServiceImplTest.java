
package com.familymanager.familymember.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.mapper.FamilyMemberMapper;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.familymember.service.impl.FamilyMemberServiceImpl;
import com.familymanager.modules.user.entity.User;
import com.familymanager.security.CurrentUserService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FamilyMemberServiceImplTest {

    @Mock
    private FamilyMemberRepository familyMemberRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private EntityManager entityManager;

    @Mock
    private User owner;

    private FamilyMemberServiceImpl familyMemberService;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID memberId = UUID.randomUUID();

    private FamilyMember member;

    @BeforeEach
    void setUp() {
        familyMemberService = new FamilyMemberServiceImpl(
                familyMemberRepository,
                new FamilyMemberMapper(),
                currentUserService,
                entityManager
        );

        member = new FamilyMember();
        member.setFullName("Father");
        member.setGender(Gender.MALE);
        member.setLivingStatus(LivingStatus.ALIVE);

        when(currentUserService.getCurrentUserId())
                .thenReturn(ownerId);
    }

    private void mockOwnerReference() {
        when(entityManager.getReference(User.class, ownerId))
                .thenReturn(owner);
    }

    private void mockSaveAndFlush() {
        when(familyMemberRepository.saveAndFlush(
                any(FamilyMember.class)
        )).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private CreateFamilyMemberRequest createRequest() {
        return new CreateFamilyMemberRequest(
                "  Father  ",
                LocalDate.of(1970, 5, 10),
                Gender.MALE,
                "Mysore",
                "9876543210",
                "father@example.com",
                "Mysore",
                "Mandya",
                "Teacher",
                "Graduate",
                "O+",
                LivingStatus.ALIVE,
                null,
                "Father profile"
        );
    }

    private UpdateFamilyMemberRequest updateRequest() {
        return new UpdateFamilyMemberRequest(
                "Updated Father",
                LocalDate.of(1970, 5, 10),
                Gender.MALE,
                "Bengaluru",
                "9876543210",
                "father@example.com",
                "Mysore",
                "Mandya",
                "Engineer",
                "Graduate",
                "O+",
                LivingStatus.ALIVE,
                null,
                "Updated profile"
        );
    }

    @Test
    void shouldCreateSelfProfileSuccessfully() {
        mockOwnerReference();
        mockSaveAndFlush();

        when(familyMemberRepository
                .existsByOwner_IdAndSelfTrue(ownerId))
                .thenReturn(false);

        FamilyMemberResponse response =
                familyMemberService.createSelf(createRequest());

        ArgumentCaptor<FamilyMember> captor =
                ArgumentCaptor.forClass(FamilyMember.class);

        verify(familyMemberRepository)
                .saveAndFlush(captor.capture());

        FamilyMember saved = captor.getValue();

        assertTrue(saved.isSelf());
        assertEquals(owner, saved.getOwner());
        assertEquals("Father", saved.getFullName());
        assertEquals(Gender.MALE, saved.getGender());
        assertEquals(LivingStatus.ALIVE, saved.getLivingStatus());

        assertNotNull(response);
        assertTrue(response.self());
        assertEquals("Father", response.fullName());
    }

    @Test
    void shouldRejectDuplicateSelfProfile() {
        when(familyMemberRepository
                .existsByOwner_IdAndSelfTrue(ownerId))
                .thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> familyMemberService.createSelf(createRequest())
        );

        assertEquals(
                "A Self profile already exists for this account",
                exception.getMessage()
        );

        verify(familyMemberRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void shouldCreateFamilyMemberSuccessfully() {
        mockOwnerReference();
        mockSaveAndFlush();

        FamilyMemberResponse response =
                familyMemberService.create(createRequest());

        ArgumentCaptor<FamilyMember> captor =
                ArgumentCaptor.forClass(FamilyMember.class);

        verify(familyMemberRepository)
                .saveAndFlush(captor.capture());

        FamilyMember saved = captor.getValue();

        assertFalse(saved.isSelf());
        assertEquals(owner, saved.getOwner());
        assertEquals("Father", saved.getFullName());
        assertEquals("father@example.com", saved.getEmail());

        assertNotNull(response);
        assertFalse(response.self());
    }

    @Test
    void shouldDefaultLivingStatusToAliveWhenCreatingMember() {
        CreateFamilyMemberRequest request =
                new CreateFamilyMemberRequest(
                        "Mother",
                        null,
                        Gender.FEMALE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        mockOwnerReference();
        mockSaveAndFlush();

        familyMemberService.create(request);

        ArgumentCaptor<FamilyMember> captor =
                ArgumentCaptor.forClass(FamilyMember.class);

        verify(familyMemberRepository)
                .saveAndFlush(captor.capture());

        assertEquals(
                LivingStatus.ALIVE,
                captor.getValue().getLivingStatus()
        );
    }

    @Test
    void shouldReturnAllActiveFamilyMembers() {
        member.setSelf(true);

        when(familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                ))
                .thenReturn(List.of(member));

        List<FamilyMemberResponse> results =
                familyMemberService.getAll();

        assertEquals(1, results.size());
        assertEquals("Father", results.get(0).fullName());
        assertTrue(results.get(0).self());

        verify(familyMemberRepository)
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                );
    }

    @Test
    void shouldReturnFamilyMemberById() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        FamilyMemberResponse response =
                familyMemberService.getById(memberId);

        assertNotNull(response);
        assertEquals("Father", response.fullName());
    }

    @Test
    void shouldThrowExceptionWhenFamilyMemberDoesNotExist() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> familyMemberService.getById(memberId)
        );

        assertEquals(
                "Family member not found",
                exception.getMessage()
        );
    }

    @Test
    void shouldReturnSelfProfile() {
        member.setSelf(true);

        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.of(member));

        FamilyMemberResponse response =
                familyMemberService.getSelf();

        assertNotNull(response);
        assertTrue(response.self());
        assertEquals("Father", response.fullName());
    }

    @Test
    void shouldThrowExceptionWhenSelfProfileDoesNotExist() {
        when(familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> familyMemberService.getSelf()
        );

        assertEquals(
                "Self profile not found",
                exception.getMessage()
        );
    }

    @Test
    void shouldUpdateFamilyMemberSuccessfully() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        mockSaveAndFlush();

        FamilyMemberResponse response =
                familyMemberService.update(memberId, updateRequest());

        assertEquals("Updated Father", member.getFullName());
        assertEquals("Bengaluru", member.getAddress());
        assertEquals("Engineer", member.getOccupation());
        assertEquals("Updated profile", member.getNotes());

        assertEquals("Updated Father", response.fullName());

        verify(familyMemberRepository).saveAndFlush(member);
    }

    @Test
    void shouldRejectFutureDateOfBirth() {
        UpdateFamilyMemberRequest request =
                new UpdateFamilyMemberRequest(
                        "Father",
                        LocalDate.now().plusDays(1),
                        Gender.MALE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        LivingStatus.ALIVE,
                        null,
                        null
                );

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> familyMemberService.update(memberId, request)
        );

        assertEquals(
                "Date of birth cannot be in the future",
                exception.getMessage()
        );

        verify(familyMemberRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRejectDeathDateForLivingPerson() {
        UpdateFamilyMemberRequest request =
                new UpdateFamilyMemberRequest(
                        "Father",
                        LocalDate.of(1970, 5, 10),
                        Gender.MALE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        LivingStatus.ALIVE,
                        LocalDate.of(2020, 1, 1),
                        null
                );

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> familyMemberService.update(memberId, request)
        );

        assertEquals(
                "Date of death must be empty for a living person",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectDeathDateBeforeBirthDate() {
        UpdateFamilyMemberRequest request =
                new UpdateFamilyMemberRequest(
                        "Father",
                        LocalDate.of(1970, 5, 10),
                        Gender.MALE,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        LivingStatus.DECEASED,
                        LocalDate.of(1969, 1, 1),
                        null
                );

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> familyMemberService.update(memberId, request)
        );

        assertEquals(
                "Date of death cannot be before date of birth",
                exception.getMessage()
        );
    }

    @Test
    void shouldSoftDeleteFamilyMember() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        mockSaveAndFlush();

        familyMemberService.delete(memberId);

        assertNotNull(member.getDeletedAt());

        verify(familyMemberRepository).saveAndFlush(member);
    }

    @Test
    void shouldNotAllowDeletingSelfProfile() {
        member.setSelf(true);

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> familyMemberService.delete(memberId)
        );

        assertEquals(
                "The Self profile cannot be deleted",
                exception.getMessage()
        );

        verify(familyMemberRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRestoreDeletedFamilyMember() {
        member.setDeletedAt(Instant.now());

        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNotNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.of(member));

        mockSaveAndFlush();

        FamilyMemberResponse response =
                familyMemberService.restore(memberId);

        assertNull(member.getDeletedAt());
        assertEquals("Father", response.fullName());

        verify(familyMemberRepository).saveAndFlush(member);
    }

    @Test
    void shouldThrowExceptionWhenDeletedMemberDoesNotExist() {
        when(familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNotNull(
                        memberId,
                        ownerId
                ))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> familyMemberService.restore(memberId)
        );

        assertEquals(
                "Deleted family member not found",
                exception.getMessage()
        );
    }
}
