
package com.familymanager.modules.user.service.impl;

import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.user.dto.request.UpdateUserRequest;
import com.familymanager.modules.user.dto.response.UserProfileResponse;
import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.mapper.UserMapper;
import com.familymanager.modules.user.repository.UserRepository;
import com.familymanager.modules.user.service.UserService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(String email) {

        User user = findUserByEmail(email);

        return userMapper.toProfileResponse(user);
    }

    @Override
    public UserProfileResponse updateCurrentUserProfile(
            String email,
            UpdateUserRequest request
    ) {

        User user = findUserByEmail(email);

        String newEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!user.getEmail().equalsIgnoreCase(newEmail)
                && userRepository.existsByEmailIgnoreCaseAndIdNot(
                newEmail,
                user.getId()
        )) {

            throw new ConflictException(
                    "This email address is already registered"
            );
        }

        if (!user.getEmail().equalsIgnoreCase(newEmail)) {
            user.setEmail(newEmail);

            // A changed email must be verified again.
            user.setEmailVerified(false);
        }

        User updatedUser = userRepository.save(user);

        return userMapper.toProfileResponse(updatedUser);
    }

    private User findUserByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException(
                    "Authenticated user was not found"
            );
        }

        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found"
                ));
    }
}
