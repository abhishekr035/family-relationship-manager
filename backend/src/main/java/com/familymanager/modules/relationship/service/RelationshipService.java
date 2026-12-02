
package com.familymanager.modules.relationship.service;

import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.request.UpdateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;

import java.util.List;
import java.util.UUID;

public interface RelationshipService {

    RelationshipResponse create(CreateRelationshipRequest request);

    RelationshipResponse update(
            UUID relationshipId,
            UpdateRelationshipRequest request
    );

    List<RelationshipResponse> getAll();

    RelationshipResponse getById(UUID relationshipId);

    void delete(UUID relationshipId);
}
