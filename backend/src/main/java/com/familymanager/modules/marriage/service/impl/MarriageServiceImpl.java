
package com.familymanager.modules.marriage.service.impl;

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
import com.familymanager.modules.marriage.service.MarriageService;

import com.familymanager.modules.user.entity.User;
import com.familymanager.security.CurrentUserService;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MarriageServiceImpl implements MarriageService {

    private final MarriageRepository marriageRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final CurrentUserService currentUserService;
    private final MarriageMapper marriageMapper;
    private final EntityManager entityManager;

    public MarriageServiceImpl(
            MarriageRepository marriageRepository,
            FamilyMemberRepository familyMemberRepository,
            CurrentUserService currentUserService,
            MarriageMapper marriageMapper,
            EntityManager entityManager
    ) {
        this.marriageRepository = marriageRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.currentUserService = currentUserService;
        this.marriageMapper = marriageMapper;
        this.entityManager = entityManager;
    }

    @Override
    public MarriageResponse create(CreateMarriageRequest request) {

        UUID ownerId = currentUserService.getCurrentUserId();

        validateDifferentPartners(
                request.partnerOneId(),
                request.partnerTwoId()
        );

        MarriageStatus status = request.marriageStatus() == null
                ? MarriageStatus.ACTIVE
                : request.marriageStatus();

        validateMarriageDates(
                request.marriageDate(),
                request.endDate(),
                status
        );

        FamilyMember firstPartner =
                findOwnedActiveMember(request.partnerOneId(), ownerId);

        FamilyMember secondPartner =
                findOwnedActiveMember(request.partnerTwoId(), ownerId);

        FamilyMember[] orderedPartners =
                orderPartners(firstPartner, secondPartner);

        Marriage marriage = new Marriage();

        marriage.setOwner(
                entityManager.getReference(User.class, ownerId)
        );

        marriage.setPartnerOne(orderedPartners[0]);
        marriage.setPartnerTwo(orderedPartners[1]);
        marriage.setMarriageDate(request.marriageDate());
        marriage.setEndDate(request.endDate());
        marriage.setMarriageStatus(status);
        marriage.setNotes(request.notes());

        Marriage savedMarriage =
                marriageRepository.saveAndFlush(marriage);

        return marriageMapper.toResponse(savedMarriage);
    }

    @Override
    public MarriageResponse update(
            UUID marriageId,
            UpdateMarriageRequest request
    ) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Marriage marriage = findOwnedActiveMarriage(
                marriageId,
                ownerId
        );

        validateDifferentPartners(
                request.partnerOneId(),
                request.partnerTwoId()
        );

        validateMarriageDates(
                request.marriageDate(),
                request.endDate(),
                request.marriageStatus()
        );

        FamilyMember firstPartner =
                findOwnedActiveMember(request.partnerOneId(), ownerId);

        FamilyMember secondPartner =
                findOwnedActiveMember(request.partnerTwoId(), ownerId);

        FamilyMember[] orderedPartners =
                orderPartners(firstPartner, secondPartner);

        marriage.setPartnerOne(orderedPartners[0]);
        marriage.setPartnerTwo(orderedPartners[1]);
        marriage.setMarriageDate(request.marriageDate());
        marriage.setEndDate(request.endDate());
        marriage.setMarriageStatus(request.marriageStatus());
        marriage.setNotes(request.notes());

        Marriage updatedMarriage =
                marriageRepository.saveAndFlush(marriage);

        return marriageMapper.toResponse(updatedMarriage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarriageResponse> getAll() {

        UUID ownerId = currentUserService.getCurrentUserId();

        return marriageRepository
                .findAllByOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                )
                .stream()
                .map(marriageMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MarriageResponse getById(UUID marriageId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Marriage marriage =
                findOwnedActiveMarriage(marriageId, ownerId);

        return marriageMapper.toResponse(marriage);
    }

    @Override
    public void delete(UUID marriageId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Marriage marriage =
                findOwnedActiveMarriage(marriageId, ownerId);

        marriageRepository.delete(marriage);
    }

    private FamilyMember findOwnedActiveMember(
            UUID memberId,
            UUID ownerId
    ) {

        return familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active family member not found in your account: "
                                + memberId
                ));
    }

    private Marriage findOwnedActiveMarriage(
            UUID marriageId,
            UUID ownerId
    ) {

        return marriageRepository
                .findByIdAndOwner_IdAndPartnerOne_DeletedAtIsNullAndPartnerTwo_DeletedAtIsNull(
                        marriageId,
                        ownerId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Marriage not found"
                ));
    }

    private void validateDifferentPartners(
            UUID partnerOneId,
            UUID partnerTwoId
    ) {

        if (partnerOneId.equals(partnerTwoId)) {
            throw new BadRequestException(
                    "A family member cannot be married to themselves"
            );
        }
    }

    private void validateMarriageDates(
            LocalDate marriageDate,
            LocalDate endDate,
            MarriageStatus status
    ) {

        if (status == null) {
            throw new BadRequestException(
                    "Marriage status is required"
            );
        }

        if (marriageDate != null
                && endDate != null
                && endDate.isBefore(marriageDate)) {

            throw new BadRequestException(
                    "Marriage end date cannot be before marriage date"
            );
        }

        if (status == MarriageStatus.ACTIVE && endDate != null) {
            throw new BadRequestException(
                    "End date must be empty for an active marriage"
            );
        }
    }


    private FamilyMember[] orderPartners(
            FamilyMember firstPartner,
            FamilyMember secondPartner
    ) {

        UUID firstId = firstPartner.getId();
        UUID secondId = secondPartner.getId();

        int comparison = Long.compareUnsigned(
                firstId.getMostSignificantBits(),
                secondId.getMostSignificantBits()
        );

        if (comparison == 0) {
            comparison = Long.compareUnsigned(
                    firstId.getLeastSignificantBits(),
                    secondId.getLeastSignificantBits()
            );
        }

        if (comparison > 0) {
            return new FamilyMember[]{
                    secondPartner,
                    firstPartner
            };
        }

        return new FamilyMember[]{
                firstPartner,
                secondPartner
        };
    }

}
