
package com.familymanager.modules.familymember.controller;

import com.familymanager.common.response.ApiResponse;

import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.service.FamilyMemberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/family-members")
public class FamilyMemberController {

    private final FamilyMemberService familyMemberService;

    public FamilyMemberController(
            FamilyMemberService familyMemberService
    ) {
        this.familyMemberService = familyMemberService;
    }

    @PostMapping("/self")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> createSelf(
            @Valid @RequestBody CreateFamilyMemberRequest request
    ) {
        FamilyMemberResponse response =
                familyMemberService.createSelf(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Self profile created successfully",
                        response
                ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> create(
            @Valid @RequestBody CreateFamilyMemberRequest request
    ) {
        FamilyMemberResponse response =
                familyMemberService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Family member created successfully",
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FamilyMemberResponse>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Family members retrieved successfully",
                        familyMemberService.getAll()
                )
        );
    }

    @GetMapping("/self")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> getSelf() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Self profile retrieved successfully",
                        familyMemberService.getSelf()
                )
        );
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> getById(
            @PathVariable UUID memberId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Family member retrieved successfully",
                        familyMemberService.getById(memberId)
                )
        );
    }

    @PutMapping("/{memberId}")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> update(
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdateFamilyMemberRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Family member updated successfully",
                        familyMemberService.update(memberId, request)
                )
        );
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID memberId
    ) {
        familyMemberService.delete(memberId);

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "Family member deleted successfully",
                        null
                )
        );
    }

    @PostMapping("/{memberId}/restore")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> restore(
            @PathVariable UUID memberId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Family member restored successfully",
                        familyMemberService.restore(memberId)
                )
        );
    }
}
