
package com.familymanager.modules.familytree.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.familytree.dto.FamilyTreeResponse;
import com.familymanager.modules.familytree.service.FamilyTreeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/family-tree")
public class FamilyTreeController {

    private final FamilyTreeService familyTreeService;

    public FamilyTreeController(
            FamilyTreeService familyTreeService
    ) {
        this.familyTreeService = familyTreeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<FamilyTreeResponse>> getFamilyTree() {

        FamilyTreeResponse response =
                familyTreeService.getFamilyTree();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Family tree retrieved successfully",
                        response
                )
        );
    }
}
