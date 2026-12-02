
package com.familymanager.modules.familymember.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.modules.familymember.dto.request.AddRelativeRequest;
import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.enums.RelativeType;
import com.familymanager.modules.familymember.service.FamilyMemberService;
import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.marriage.service.MarriageService;
import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import com.familymanager.modules.relationship.service.RelationshipService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddRelativeServiceImplTest {

    @Mock
    private FamilyMemberService familyMemberService;

    @Mock
    private RelationshipService relationshipService;

    @Mock
    private MarriageService marriageService;

    @InjectMocks
    private AddRelativeServiceImpl addRelativeService;

    private UUID selectedMemberId;
    private UUID relativeId;

    @BeforeEach
    void setUp() {
        selectedMemberId = UUID.randomUUID();
        relativeId = UUID.randomUUID();
    }

    private FamilyMemberResponse member(
            UUID id,
            String name,
            Gender gender
    ) {
        return new FamilyMemberResponse(
                id,
                false,
                name,
                LocalDate.of(1990, 1, 1),
                gender,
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
                null,
                Instant.now(),
                Instant.now()
        );
    }

    private CreateFamilyMemberRequest newMember(Gender gender) {
        return new CreateFamilyMemberRequest(
                "Relative",
                LocalDate.of(1980, 1, 1),
                gender,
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
    }

    @Test
    void shouldAddFatherWithCorrectRelationshipDirection() {

        FamilyMemberResponse father =
                member(relativeId, "Father", Gender.MALE);

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        when(familyMemberService.create(any()))
                .thenReturn(father);

        when(relationshipService.create(any()))
                .thenReturn(null);

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.FATHER,
                null,
                newMember(Gender.MALE),
                ParentageType.BIOLOGICAL,
                null,
                null,
                null,
                null
        );

        addRelativeService.addRelative(selectedMemberId, request);

        verify(relationshipService).create(argThat(
                relationship ->
                        relationship.sourceMemberId().equals(relativeId)
                                && relationship.targetMemberId()
                                .equals(selectedMemberId)
                                && relationship.relationshipType()
                                == RelationshipType.PARENT_OF
                                && relationship.parentageType()
                                == ParentageType.BIOLOGICAL
        ));

        verify(familyMemberService).create(any());
        verifyNoInteractions(marriageService);
    }

    @Test
    void shouldAddSonWithCorrectRelationshipDirection() {

        FamilyMemberResponse son =
                member(relativeId, "Son", Gender.MALE);

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        when(familyMemberService.create(any()))
                .thenReturn(son);

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.SON,
                null,
                newMember(Gender.MALE),
                ParentageType.BIOLOGICAL,
                null,
                null,
                null,
                null
        );

        addRelativeService.addRelative(selectedMemberId, request);

        verify(relationshipService).create(argThat(
                relationship ->
                        relationship.sourceMemberId()
                                .equals(selectedMemberId)
                                && relationship.targetMemberId()
                                .equals(relativeId)
                                && relationship.relationshipType()
                                == RelationshipType.PARENT_OF
        ));
    }

    @Test
    void shouldAddSiblingWithoutParentageType() {

        FamilyMemberResponse sibling =
                member(relativeId, "Brother", Gender.MALE);

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        when(familyMemberService.create(any()))
                .thenReturn(sibling);

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.BROTHER,
                null,
                newMember(Gender.MALE),
                null,
                null,
                null,
                null,
                null
        );

        addRelativeService.addRelative(selectedMemberId, request);

        verify(relationshipService).create(argThat(
                relationship ->
                        relationship.relationshipType()
                                == RelationshipType.SIBLING_OF
                                && relationship.parentageType() == null
        ));
    }

    @Test
    void shouldAddSpouseUsingMarriageService() {

        FamilyMemberResponse spouse =
                member(relativeId, "Spouse", Gender.FEMALE);

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        when(familyMemberService.create(any()))
                .thenReturn(spouse);

        when(marriageService.create(any()))
                .thenReturn(null);

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.SPOUSE,
                null,
                newMember(Gender.FEMALE),
                null,
                LocalDate.of(2020, 1, 1),
                null,
                MarriageStatus.ACTIVE,
                "Test marriage"
        );

        addRelativeService.addRelative(selectedMemberId, request);

        verify(marriageService).create(argThat(
                marriage ->
                        marriage.partnerOneId().equals(selectedMemberId)
                                && marriage.partnerTwoId().equals(relativeId)
                                && marriage.marriageStatus()
                                == MarriageStatus.ACTIVE
        ));

        verifyNoInteractions(relationshipService);
    }

    @Test
    void shouldConnectExistingMemberWithoutCreatingDuplicate() {

        FamilyMemberResponse father =
                member(relativeId, "Existing Father", Gender.MALE);

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        when(familyMemberService.getById(relativeId))
                .thenReturn(father);

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.FATHER,
                relativeId,
                null,
                ParentageType.BIOLOGICAL,
                null,
                null,
                null,
                null
        );

        addRelativeService.addRelative(selectedMemberId, request);

        verify(familyMemberService, never()).create(any());
        verify(familyMemberService).getById(relativeId);
        verify(relationshipService).create(any());
    }

    @Test
    void shouldRejectIncorrectGenderForFather() {

        when(familyMemberService.getById(selectedMemberId))
                .thenReturn(member(
                        selectedMemberId,
                        "Self",
                        Gender.MALE
                ));

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.FATHER,
                null,
                newMember(Gender.FEMALE),
                ParentageType.BIOLOGICAL,
                null,
                null,
                null,
                null
        );

        assertThrows(
                BadRequestException.class,
                () -> addRelativeService.addRelative(
                        selectedMemberId,
                        request
                )
        );

        verify(familyMemberService, never()).create(any());
        verifyNoInteractions(relationshipService, marriageService);
    }

    @Test
    void shouldRejectWhenBothExistingAndNewMemberAreProvided() {

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.FATHER,
                relativeId,
                newMember(Gender.MALE),
                ParentageType.BIOLOGICAL,
                null,
                null,
                null,
                null
        );

        assertThrows(
                BadRequestException.class,
                () -> addRelativeService.addRelative(
                        selectedMemberId,
                        request
                )
        );

        verifyNoInteractions(
                familyMemberService,
                relationshipService,
                marriageService
        );
    }

    @Test
    void shouldRejectParentChildRelationshipWithoutParentageType() {

        AddRelativeRequest request = new AddRelativeRequest(
                RelativeType.FATHER,
                null,
                newMember(Gender.MALE),
                null,
                null,
                null,
                null,
                null
        );

        assertThrows(
                BadRequestException.class,
                () -> addRelativeService.addRelative(
                        selectedMemberId,
                        request
                )
        );

        verifyNoInteractions(
                familyMemberService,
                relationshipService,
                marriageService
        );
    }
}
