
package com.familymanager.modules.familymember.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.ResourceNotFoundException;

import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;

import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.mapper.FamilyMemberMapper;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.familymember.service.FamilyMemberService;

import com.familymanager.modules.user.entity.User;
import com.familymanager.security.CurrentUserService;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FamilyMemberServiceImpl implements FamilyMemberService {

    private final FamilyMemberRepository familyMemberRepository;
    private final FamilyMemberMapper familyMemberMapper;
    private final CurrentUserService currentUserService;
    private final EntityManager entityManager;

    public FamilyMemberServiceImpl(
            FamilyMemberRepository familyMemberRepository,
            FamilyMemberMapper familyMemberMapper,
            CurrentUserService currentUserService,
            EntityManager entityManager
    ) {
        this.familyMemberRepository = familyMemberRepository;
        this.familyMemberMapper = familyMemberMapper;
        this.currentUserService = currentUserService;
        this.entityManager = entityManager;
    }

    @Override
    public FamilyMemberResponse createSelf(
            CreateFamilyMemberRequest request
    ) {
        UUID ownerId = currentUserService.getCurrentUserId();

        if (familyMemberRepository.existsByOwner_IdAndSelfTrue(ownerId)) {
            throw new ConflictException(
                    "A Self profile already exists for this account"
            );
        }

        validateDates(
                request.dateOfBirth(),
                request.livingStatus() == null
                        ? LivingStatus.ALIVE
                        : request.livingStatus(),
                request.dateOfDeath()
        );

        FamilyMember member = familyMemberMapper.toEntity(request);

        member.setOwner(entityManager.getReference(User.class, ownerId));
        member.setSelf(true);

        FamilyMember savedMember =
                familyMemberRepository.saveAndFlush(member);

        return familyMemberMapper.toResponse(savedMember);
    }

    @Override
    public FamilyMemberResponse create(
            CreateFamilyMemberRequest request
    ) {
        UUID ownerId = currentUserService.getCurrentUserId();

        validateDates(
                request.dateOfBirth(),
                request.livingStatus() == null
                        ? LivingStatus.ALIVE
                        : request.livingStatus(),
                request.dateOfDeath()
        );

        FamilyMember member = familyMemberMapper.toEntity(request);

        member.setOwner(entityManager.getReference(User.class, ownerId));
        member.setSelf(false);

        FamilyMember savedMember =
                familyMemberRepository.saveAndFlush(member);

        return familyMemberMapper.toResponse(savedMember);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FamilyMemberResponse> getAll() {
        UUID ownerId = currentUserService.getCurrentUserId();

        return familyMemberRepository
                .findAllByOwner_IdAndDeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                )
                .stream()
                .map(familyMemberMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyMemberResponse getById(UUID memberId) {
        return familyMemberMapper.toResponse(
                findOwnedActiveMember(memberId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyMemberResponse getSelf() {
        UUID ownerId = currentUserService.getCurrentUserId();

        FamilyMember member = familyMemberRepository
                .findByOwner_IdAndSelfTrueAndDeletedAtIsNull(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Self profile not found"
                ));

        return familyMemberMapper.toResponse(member);
    }

    @Override
    public FamilyMemberResponse update(
            UUID memberId,
            UpdateFamilyMemberRequest request
    ) {
        FamilyMember member = findOwnedActiveMember(memberId);

        validateDates(
                request.dateOfBirth(),
                request.livingStatus(),
                request.dateOfDeath()
        );

        familyMemberMapper.updateEntity(member, request);

        return familyMemberMapper.toResponse(
                familyMemberRepository.saveAndFlush(member)
        );
    }

    @Override
    public void delete(UUID memberId) {
        FamilyMember member = findOwnedActiveMember(memberId);

        if (member.isSelf()) {
            throw new ConflictException(
                    "The Self profile cannot be deleted"
            );
        }

        member.setDeletedAt(Instant.now());

        familyMemberRepository.saveAndFlush(member);
    }

    @Override
    public FamilyMemberResponse restore(UUID memberId) {
        UUID ownerId = currentUserService.getCurrentUserId();

        FamilyMember member = familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNotNull(
                        memberId,
                        ownerId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Deleted family member not found"
                ));

        member.setDeletedAt(null);

        FamilyMember restoredMember =
                familyMemberRepository.saveAndFlush(member);

        return familyMemberMapper.toResponse(restoredMember);
    }

    private FamilyMember findOwnedActiveMember(UUID memberId) {
        UUID ownerId = currentUserService.getCurrentUserId();

        return familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        memberId,
                        ownerId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Family member not found"
                ));
    }

    private void validateDates(
            LocalDate dateOfBirth,
            LivingStatus livingStatus,
            LocalDate dateOfDeath
    ) {
        if (dateOfBirth != null
                && dateOfBirth.isAfter(LocalDate.now())) {
            throw new BadRequestException(
                    "Date of birth cannot be in the future"
            );
        }

        if (livingStatus == LivingStatus.ALIVE
                && dateOfDeath != null) {
            throw new BadRequestException(
                    "Date of death must be empty for a living person"
            );
        }

        if (dateOfDeath != null && dateOfBirth != null
                && dateOfDeath.isBefore(dateOfBirth)) {
            throw new BadRequestException(
                    "Date of death cannot be before date of birth"
            );
        }
    }
}
