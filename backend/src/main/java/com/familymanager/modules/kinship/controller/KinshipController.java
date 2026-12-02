
package com.familymanager.modules.kinship.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.service.KinshipService;
import com.familymanager.security.CurrentUserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/kinship")
public class KinshipController {

    private final KinshipService kinshipService;
    private final CurrentUserService currentUserService;

    public KinshipController(
            KinshipService kinshipService,
            CurrentUserService currentUserService
    ) {
        this.kinshipService = kinshipService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<KinshipResult>>> getKinship() {

        UUID currentUserId = currentUserService.getCurrentUserId();

        List<KinshipResult> results =
                kinshipService.calculateKinship(currentUserId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Kinship relationships calculated successfully",
                        results
                )
        );
    }
}
