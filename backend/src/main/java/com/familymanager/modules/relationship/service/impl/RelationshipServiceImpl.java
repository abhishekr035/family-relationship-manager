
package com.familymanager.modules.relationship.service.impl;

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
import com.familymanager.modules.relationship.service.RelationshipService;

import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.repository.UserRepository;

import com.familymanager.security.CurrentUserService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class RelationshipServiceImpl implements RelationshipService {

    private final RelationshipRepository relationshipRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final RelationshipMapper relationshipMapper;

    public RelationshipServiceImpl(
            RelationshipRepository relationshipRepository,
            FamilyMemberRepository familyMemberRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            RelationshipMapper relationshipMapper
    ) {
        this.relationshipRepository = relationshipRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.relationshipMapper = relationshipMapper;
    }

    @Override
    public RelationshipResponse create(CreateRelationshipRequest request) {

        UUID ownerId = currentUserService.getCurrentUserId();

        validateDifferentMembers(
                request.sourceMemberId(),
                request.targetMemberId()
        );

        validateRelationshipType(
                request.relationshipType(),
                request.parentageType()
        );

        FamilyMember sourceMember =
                findOwnedMember(request.sourceMemberId(), ownerId);

        FamilyMember targetMember =
                findOwnedMember(request.targetMemberId(), ownerId);

        RelationshipType type = request.relationshipType();

        FamilyMember[] orderedMembers =
                orderMembers(sourceMember, targetMember, type);

        sourceMember = orderedMembers[0];
        targetMember = orderedMembers[1];

        UUID sourceId = sourceMember.getId();
        UUID targetId = targetMember.getId();

        if (relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_Id(
                        ownerId,
                        type,
                        sourceId,
                        targetId
                )) {
            throw new ConflictException(
                    "This relationship already exists"
            );
        }

        if (type == RelationshipType.PARENT_OF) {
            validateNoParentCycle(
                    ownerId,
                    sourceId,
                    targetId,
                    null
            );
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found"
                ));

        Relationship relationship = new Relationship();
        relationship.setOwner(owner);
        relationship.setSourceMember(sourceMember);
        relationship.setTargetMember(targetMember);
        relationship.setRelationshipType(type);
        relationship.setParentageType(request.parentageType());

        Relationship savedRelationship =
                relationshipRepository.save(relationship);

        return relationshipMapper.toResponse(savedRelationship);
    }

    @Override
    public RelationshipResponse update(
            UUID relationshipId,
            UpdateRelationshipRequest request
    ) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Relationship relationship = findOwnedRelationship(
                relationshipId,
                ownerId
        );

        validateDifferentMembers(
                request.sourceMemberId(),
                request.targetMemberId()
        );

        validateRelationshipType(
                request.relationshipType(),
                request.parentageType()
        );

        FamilyMember sourceMember =
                findOwnedMember(request.sourceMemberId(), ownerId);

        FamilyMember targetMember =
                findOwnedMember(request.targetMemberId(), ownerId);

        RelationshipType type = request.relationshipType();

        FamilyMember[] orderedMembers =
                orderMembers(sourceMember, targetMember, type);

        sourceMember = orderedMembers[0];
        targetMember = orderedMembers[1];

        UUID sourceId = sourceMember.getId();
        UUID targetId = targetMember.getId();

        if (relationshipRepository
                .existsByOwner_IdAndRelationshipTypeAndSourceMember_IdAndTargetMember_IdAndIdNot(
                        ownerId,
                        type,
                        sourceId,
                        targetId,
                        relationshipId
                )) {
            throw new ConflictException(
                    "This relationship already exists"
            );
        }

        if (type == RelationshipType.PARENT_OF) {
            validateNoParentCycle(
                    ownerId,
                    sourceId,
                    targetId,
                    relationshipId
            );
        }

        relationship.setSourceMember(sourceMember);
        relationship.setTargetMember(targetMember);
        relationship.setRelationshipType(type);
        relationship.setParentageType(request.parentageType());

        Relationship updatedRelationship =
                relationshipRepository.saveAndFlush(relationship);

        return relationshipMapper.toResponse(updatedRelationship);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RelationshipResponse> getAll() {

        UUID ownerId = currentUserService.getCurrentUserId();

        return relationshipRepository
                .findAllByOwner_IdAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNullOrderByCreatedAtAsc(
                        ownerId
                )
                .stream()
                .map(relationshipMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RelationshipResponse getById(UUID relationshipId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Relationship relationship =
                findOwnedRelationship(relationshipId, ownerId);

        return relationshipMapper.toResponse(relationship);
    }

    @Override
    public void delete(UUID relationshipId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        Relationship relationship =
                findOwnedRelationship(relationshipId, ownerId);

        relationshipRepository.delete(relationship);
    }

    private Relationship findOwnedRelationship(
            UUID relationshipId,
            UUID ownerId
    ) {
        return relationshipRepository
                .findByIdAndOwner_Id(relationshipId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Relationship not found"
                ));
    }

    private FamilyMember findOwnedMember(UUID memberId, UUID ownerId) {
        return familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(memberId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active family member not found in your account: " + memberId
                ));
    }

    private void validateDifferentMembers(
            UUID sourceMemberId,
            UUID targetMemberId
    ) {
        if (sourceMemberId.equals(targetMemberId)) {
            throw new BadRequestException(
                    "A family member cannot have a relationship with themselves"
            );
        }
    }

    private void validateRelationshipType(
            RelationshipType relationshipType,
            ParentageType parentageType
    ) {

        if (relationshipType == RelationshipType.PARENT_OF) {

            if (parentageType == null) {
                throw new BadRequestException(
                        "Parentage type is required for parent-child relationships"
                );
            }

            return;
        }

        if (relationshipType == RelationshipType.SIBLING_OF) {

            if (parentageType != null) {
                throw new BadRequestException(
                        "Parentage type must be null for sibling relationships"
                );
            }

            return;
        }

        throw new BadRequestException("Unsupported relationship type");
    }

    private FamilyMember[] orderMembers(
            FamilyMember sourceMember,
            FamilyMember targetMember,
            RelationshipType type
    ) {

        if (type == RelationshipType.SIBLING_OF
                && sourceMember.getId().compareTo(targetMember.getId()) > 0) {

            return new FamilyMember[]{
                    targetMember,
                    sourceMember
            };
        }

        return new FamilyMember[]{
                sourceMember,
                targetMember
        };
    }

    private void validateNoParentCycle(
            UUID ownerId,
            UUID sourceId,
            UUID targetId,
            UUID excludedRelationshipId
    ) {

        List<Relationship> parentRelationships =
                relationshipRepository
                        .findAllByOwner_IdAndRelationshipTypeAndSourceMember_DeletedAtIsNullAndTargetMember_DeletedAtIsNull(
                                ownerId,
                                RelationshipType.PARENT_OF
                        );

        Map<UUID, List<UUID>> childrenByParent = new HashMap<>();

        for (Relationship relationship : parentRelationships) {

            // During updates, ignore the old edge being replaced.
            if (excludedRelationshipId != null
                    && relationship.getId().equals(excludedRelationshipId)) {
                continue;
            }

            UUID parentId = relationship.getSourceMember().getId();
            UUID childId = relationship.getTargetMember().getId();

            childrenByParent
                    .computeIfAbsent(parentId, ignored -> new ArrayList<>())
                    .add(childId);
        }

        if (hasPath(targetId, sourceId, childrenByParent)) {
            throw new ConflictException(
                    "This relationship would create a parent-child cycle"
            );
        }
    }

    private boolean hasPath(
            UUID startId,
            UUID destinationId,
            Map<UUID, List<UUID>> graph
    ) {

        Queue<UUID> queue = new ArrayDeque<>();
        Set<UUID> visited = new HashSet<>();

        queue.add(startId);
        visited.add(startId);

        while (!queue.isEmpty()) {

            UUID currentId = queue.poll();

            if (currentId.equals(destinationId)) {
                return true;
            }

            for (UUID childId :
                    graph.getOrDefault(currentId, Collections.emptyList())) {

                if (visited.add(childId)) {
                    queue.add(childId);
                }
            }
        }

        return false;
    }
}
