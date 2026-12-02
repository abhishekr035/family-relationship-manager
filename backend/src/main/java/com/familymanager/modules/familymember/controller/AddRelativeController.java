
package com.familymanager.modules.familymember.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.familymember.dto.request.AddRelativeRequest;
import com.familymanager.modules.familymember.dto.response.AddRelativeResponse;
import com.familymanager.modules.familymember.service.AddRelativeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/family-members")
public class AddRelativeController {

    private final AddRelativeService addRelativeService;

    public AddRelativeController(AddRelativeService addRelativeService) {
        this.addRelativeService = addRelativeService;
    }

    @PostMapping("/{memberId}/relatives")
    public ResponseEntity<ApiResponse<AddRelativeResponse>> addRelative(
            @PathVariable UUID memberId,
            @Valid @RequestBody AddRelativeRequest request
    ) {
        AddRelativeResponse response =
                addRelativeService.addRelative(memberId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Relative added successfully",
                        response
                ));
    }
}
