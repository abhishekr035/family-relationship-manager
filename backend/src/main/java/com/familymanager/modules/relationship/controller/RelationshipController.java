
package com.familymanager.modules.relationship.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.request.UpdateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.service.RelationshipService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/relationships")
public class RelationshipController {

    private final RelationshipService relationshipService;

    public RelationshipController(RelationshipService relationshipService) {
        this.relationshipService = relationshipService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RelationshipResponse>> create(
            @Valid @RequestBody CreateRelationshipRequest request
    ) {
        RelationshipResponse response = relationshipService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Relationship created successfully",
                        response
                ));
    }

    @PutMapping("/{relationshipId}")
    public ResponseEntity<ApiResponse<RelationshipResponse>> update(
            @PathVariable UUID relationshipId,
            @Valid @RequestBody UpdateRelationshipRequest request
    ) {
        RelationshipResponse response =
                relationshipService.update(relationshipId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Relationship updated successfully",
                        response
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RelationshipResponse>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Relationships retrieved successfully",
                        relationshipService.getAll()
                )
        );
    }

    @GetMapping("/{relationshipId}")
    public ResponseEntity<ApiResponse<RelationshipResponse>> getById(
            @PathVariable UUID relationshipId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Relationship retrieved successfully",
                        relationshipService.getById(relationshipId)
                )
        );
    }

    @DeleteMapping("/{relationshipId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID relationshipId
    ) {
        relationshipService.delete(relationshipId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Relationship deleted successfully",
                        null
                )
        );
    }
}
