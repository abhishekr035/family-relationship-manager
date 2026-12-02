package com.familymanager.marriage.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.request.UpdateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.entity.Marriage;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.marriage.mapper.MarriageMapper;
import com.familymanager.modules.marriage.repository.MarriageRepository;
import com.familymanager.modules.marriage.service.impl.MarriageServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarriageServiceImplTest {

    @Mock
    private MarriageRepository marriageRepository;

    @Mock
    private FamilyMemberRepository familyMemberRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private MarriageMapper marriageMapper;

    @Mock
    private EntityManager entityManager;

    @Mock
    private User owner;

    private MarriageServiceImpl marriageService;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID firstPartnerId = new UUID(0L, 1L);
    private final UUID secondPartnerId = new UUID(0L, 2L);
    private final UUID marriageId = UUID.randomUUID();

    private FamilyMember firstPartner;
    private FamilyMember secondPartner;
    private MarriageResponse response;

    @BeforeEach
    void setUp() {
        marriageService = new MarriageServiceImpl(
                marriageRepository,
                familyMemberRepository,
                currentUserService,
                marriageMapper,
                entityManager
        );

        firstPartner = mock(FamilyMember.class);
        secondPartner = mock(FamilyMember.class);

        response = new MarriageResponse(
                marriageId,
                firstPartnerId,
                "First Partner",
                secondPartnerId,
                "Second Partner",
                LocalDate.of(2020, 1, 15),
                null,
                MarriageStatus.ACTIVE,
                "Test marriage",
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }

    private void mockCurrentUser() {
        when(currentUserService.getCurrentUserId()).thenReturn(ownerId);
    }

    private void mockPartnerIds() {
        when(firstPartner.getId()).thenReturn(firstPartnerId);
        when(secondPartner.getId()).thenReturn(secondPartnerId);
    }

    private void mockOwnedPartners() {
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                firstPartnerId, ownerId
        )).thenReturn(Optional.of(firstPartner));

        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                secondPartnerId, ownerId
        )).thenReturn(Optional.of(secondPartner));
    }

    private void mockCreateSuccess(MarriageStatus status) {
        mockCurrentUser();
        mockPartnerIds();
        mockOwnedPartners();

        when(entityManager.getReference(User.class, ownerId)).thenReturn(owner);

        when(marriageRepository.saveAndFlush(any(Marriage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(marriageMapper.toResponse(any(Marriage.class))).thenReturn(response);
    }

    private CreateMarriageRequest createRequest(
            LocalDate marriageDate,
            LocalDate endDate,
            MarriageStatus status
    ) {
        return new CreateMarriageRequest(
                firstPartnerId,
                secondPartnerId,
                marriageDate,
                endDate,
                status,
                "Test marriage"
        );
    }

    private UpdateMarriageRequest updateRequest(
            LocalDate marriageDate,
            LocalDate endDate,
            MarriageStatus status
    ) {
        return new UpdateMarriageRequest(
                firstPartnerId,
                secondPartnerId,
                marriageDate,
                endDate,
                status,
                "Updated marriage"
        );
    }

    @Test
    void shouldCreateMarriageAndDefaultStatusToActive() {
        mockCreateSuccess(null);

        MarriageResponse result = marriageService.create(
                createRequest(LocalDate.of(2020, 1, 15), null, null)
        );

        ArgumentCaptor<Marriage> captor = ArgumentCaptor.forClass(Marriage.class);
        verify(marriageRepository).saveAndFlush(captor.capture());

        Marriage saved = captor.getValue();
        assertSame(owner, saved.getOwner());
        assertSame(firstPartner, saved.getPartnerOne());
        assertSame(secondPartner, saved.getPartnerTwo());
        assertEquals(LocalDate.of(2020, 1, 15), saved.getMarriageDate());
        assertNull(saved.getEndDate());
        assertEquals(MarriageStatus.ACTIVE, saved.getMarriageStatus());
        assertEquals("Test marriage", saved.getNotes());
        assertEquals(response, result);
    }

    @Test
    void shouldCreateMarriageWithExplicitHistoricalStatus() {
        mockCreateSuccess(MarriageStatus.DIVORCED);

        MarriageResponse result = marriageService.create(
                createRequest(
                        LocalDate.of(2000, 1, 15),
                        LocalDate.of(2020, 6, 30),
                        MarriageStatus.DIVORCED
                )
        );

        ArgumentCaptor<Marriage> captor = ArgumentCaptor.forClass(Marriage.class);
        verify(marriageRepository).saveAndFlush(captor.capture());

        assertEquals(MarriageStatus.DIVORCED, captor.getValue().getMarriageStatus());
        assertEquals(LocalDate.of(2020, 6, 30), captor.getValue().getEndDate());
        assertEquals(response, result);
    }

    @Test
    void shouldOrderPartnersByUuidBeforeSaving() {
        UUID lowerId = new UUID(0L, 1L);
        UUID higherId = new UUID(0L, 2L);

        FamilyMember lower = mock(FamilyMember.class);
        FamilyMember higher = mock(FamilyMember.class);

        mockCurrentUser();
        when(higher.getId()).thenReturn(higherId);
        when(lower.getId()).thenReturn(lowerId);

        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                higherId, ownerId
        )).thenReturn(Optional.of(higher));
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                lowerId, ownerId
        )).thenReturn(Optional.of(lower));

        when(entityManager.getReference(User.class, ownerId)).thenReturn(owner);
        when(marriageRepository.saveAndFlush(any(Marriage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(marriageMapper.toResponse(any(Marriage.class))).thenReturn(response);

        marriageService.create(new CreateMarriageRequest(
                higherId,
                lowerId,
                LocalDate.of(2020, 1, 15),
                null,
                MarriageStatus.ACTIVE,
                null
        ));

        ArgumentCaptor<Marriage> captor = ArgumentCaptor.forClass(Marriage.class);
        verify(marriageRepository).saveAndFlush(captor.capture());
        assertSame(lower, captor.getValue().getPartnerOne());
        assertSame(higher, captor.getValue().getPartnerTwo());
    }

    @Test
    void shouldRejectMarriageBetweenSamePerson() {
        mockCurrentUser();
        UUID sameId = UUID.randomUUID();

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> marriageService.create(new CreateMarriageRequest(
                        sameId, sameId, LocalDate.now(), null, MarriageStatus.ACTIVE, null
                ))
        );

        assertEquals(
                "A family member cannot be married to themselves",
                exception.getMessage()
        );
        verifyNoInteractions(familyMemberRepository, marriageRepository, entityManager);
    }

    @Test
    void shouldRejectEndDateBeforeMarriageDate() {
        mockCurrentUser();

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> marriageService.create(createRequest(
                        LocalDate.of(2022, 1, 1),
                        LocalDate.of(2021, 12, 31),
                        MarriageStatus.DIVORCED
                ))
        );

        assertEquals(
                "Marriage end date cannot be before marriage date",
                exception.getMessage()
        );
        verifyNoInteractions(familyMemberRepository, marriageRepository, entityManager);
    }

    @Test
    void shouldRejectActiveMarriageWithEndDate() {
        mockCurrentUser();

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> marriageService.create(createRequest(
                        LocalDate.of(2022, 1, 1),
                        LocalDate.of(2023, 1, 1),
                        MarriageStatus.ACTIVE
                ))
        );

        assertEquals(
                "End date must be empty for an active marriage",
                exception.getMessage()
        );
        verifyNoInteractions(familyMemberRepository, marriageRepository, entityManager);
    }

    @Test
    void shouldRejectPartnerNotOwnedByCurrentUserOrSoftDeletedPartner() {
        mockCurrentUser();
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                firstPartnerId, ownerId
        )).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> marriageService.create(createRequest(
                        LocalDate.of(2020, 1, 15), null, MarriageStatus.ACTIVE
                ))
        );

        assertEquals(
                "Active family member not found in your account: " + firstPartnerId,
                exception.getMessage()
        );
        verify(marriageRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldCreateMarriageWhenSecondPartnerIsOwned() {
        mockCurrentUser();

        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                firstPartnerId, ownerId
        )).thenReturn(Optional.of(firstPartner));
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(
                secondPartnerId, ownerId
        )).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> marriageService.create(createRequest(
                        LocalDate.of(2020, 1, 15), null, MarriageStatus.ACTIVE
                ))
        );

        assertEquals(
                "Active family member not found in your account: " + secondPartnerId,
                exception.getMessage()
        );
        verify(marriageRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldUpdateMarriageSuccessfully() {
        mockCurrentUser();
        mockPartnerIds();
        mockOwnedPartners();

        Marriage existing = mock(Marriage.class);
        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.of(existing));

        when(marriageRepository.saveAndFlush(existing)).thenReturn(existing);
        when(marriageMapper.toResponse(existing)).thenReturn(response);

        MarriageResponse result = marriageService.update(
                marriageId,
                updateRequest(
                        LocalDate.of(2000, 1, 15),
                        LocalDate.of(2020, 6, 30),
                        MarriageStatus.DIVORCED
                )
        );

        verify(existing).setPartnerOne(firstPartner);
        verify(existing).setPartnerTwo(secondPartner);
        verify(existing).setMarriageDate(LocalDate.of(2000, 1, 15));
        verify(existing).setEndDate(LocalDate.of(2020, 6, 30));
        verify(existing).setMarriageStatus(MarriageStatus.DIVORCED);
        verify(existing).setNotes("Updated marriage");
        verify(marriageRepository).saveAndFlush(existing);
        assertEquals(response, result);
    }

    @Test
    void shouldRejectUpdateWhenMarriageDoesNotExistOrBelongToAnotherUser() {
        mockCurrentUser();
        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> marriageService.update(
                        marriageId,
                        updateRequest(
                                LocalDate.of(2000, 1, 15),
                                LocalDate.of(2020, 6, 30),
                                MarriageStatus.DIVORCED
                        )
                )
        );

        assertEquals("Marriage not found", exception.getMessage());
        verify(marriageRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturnAllMarriagesForCurrentUser() {
        mockCurrentUser();
        Marriage first = mock(Marriage.class);
        Marriage second = mock(Marriage.class);

        when(marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                )).thenReturn(List.of(first, second));
        when(marriageMapper.toResponse(first)).thenReturn(response);
        when(marriageMapper.toResponse(second)).thenReturn(response);

        List<MarriageResponse> results = marriageService.getAll();

        assertEquals(2, results.size());
        assertEquals(response, results.get(0));
        assertEquals(response, results.get(1));
    }

    @Test
    void shouldReturnMarriageById() {
        mockCurrentUser();
        Marriage marriage = mock(Marriage.class);

        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.of(marriage));
        when(marriageMapper.toResponse(marriage)).thenReturn(response);

        assertEquals(response, marriageService.getById(marriageId));
    }

    @Test
    void shouldRejectGetByIdForMarriageNotOwnedByCurrentUser() {
        mockCurrentUser();
        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> marriageService.getById(marriageId)
        );

        assertEquals("Marriage not found", exception.getMessage());
    }

    @Test
    void shouldDeleteMarriage() {
        mockCurrentUser();
        Marriage marriage = mock(Marriage.class);

        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.of(marriage));

        marriageService.delete(marriageId);

        verify(marriageRepository).delete(marriage);
    }

    @Test
    void shouldNotDeleteMarriageNotOwnedByCurrentUser() {
        mockCurrentUser();
        when(marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId, ownerId
                )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> marriageService.delete(marriageId)
        );

        verify(marriageRepository, never()).delete(any(Marriage.class));
    }
}
