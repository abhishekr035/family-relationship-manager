
package com.familymanager.modules.auth.mapper;

import com.familymanager.modules.auth.dto.response.UserResponse;
import com.familymanager.modules.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.isEmailVerified()
        );
    }
}
