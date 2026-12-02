
package com.familymanager.modules.user.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.user.dto.request.UpdateUserRequest;
import com.familymanager.modules.user.dto.response.UserProfileResponse;
import com.familymanager.modules.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            Authentication authentication
    ) {

        UserProfileResponse profile =
                userService.getCurrentUserProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "User profile retrieved successfully",
                        profile
                )
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserRequest request
    ) {

        UserProfileResponse profile =
                userService.updateCurrentUserProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "User profile updated successfully",
                        profile
                )
        );
    }
}
