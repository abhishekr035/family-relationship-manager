
package com.familymanager.modules.user.service;

import com.familymanager.modules.user.dto.request.UpdateUserRequest;
import com.familymanager.modules.user.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getCurrentUserProfile(String email);

    UserProfileResponse updateCurrentUserProfile(
            String email,
            UpdateUserRequest request
    );
}
