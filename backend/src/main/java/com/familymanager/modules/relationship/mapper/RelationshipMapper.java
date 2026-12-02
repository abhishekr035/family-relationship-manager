package com.familymanager.modules.relationship.mapper;

import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.entity.Relationship;

import org.springframework.stereotype.Component;

@Component
public class RelationshipMapper {

    public RelationshipResponse toResponse(Relationship relationship) {

        return new RelationshipResponse(
                relationship.getId(),
                relationship.getSourceMember().getId(),
                relationship.getSourceMember().getFullName(),
                relationship.getTargetMember().getId(),
                relationship.getTargetMember().getFullName(),
                relationship.getRelationshipType(),
                relationship.getParentageType(),
                relationship.getCreatedAt(),
                relationship.getUpdatedAt()
        );
    }
}