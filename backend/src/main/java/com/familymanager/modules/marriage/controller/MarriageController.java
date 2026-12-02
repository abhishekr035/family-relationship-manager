
package com.familymanager.modules.marriage.controller;

import com.familymanager.common.response.ApiResponse;

import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.request.UpdateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.service.MarriageService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/marriages")
public class MarriageController {

    private final MarriageService marriageService;

    public MarriageController(MarriageService marriageService) {
        this.marriageService = marriageService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MarriageResponse>> create(
            @Valid @RequestBody CreateMarriageRequest request
    ) {

        MarriageResponse response =
                marriageService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Marriage created successfully",
                        response
                ));
    }

    @PutMapping("/{marriageId}")
    public ResponseEntity<ApiResponse<MarriageResponse>> update(
            @PathVariable UUID marriageId,
            @Valid @RequestBody UpdateMarriageRequest request
    ) {

        MarriageResponse response =
                marriageService.update(marriageId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Marriage updated successfully",
                        response
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MarriageResponse>>> getAll() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Marriages retrieved successfully",
                        marriageService.getAll()
                )
        );
    }

    @GetMapping("/{marriageId}")
    public ResponseEntity<ApiResponse<MarriageResponse>> getById(
            @PathVariable UUID marriageId
    ) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Marriage retrieved successfully",
                        marriageService.getById(marriageId)
                )
        );
    }

    @DeleteMapping("/{marriageId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID marriageId
    ) {

        marriageService.delete(marriageId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Marriage deleted successfully",
                        null
                )
        );
    }
}
