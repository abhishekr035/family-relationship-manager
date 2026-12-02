
package com.familymanager.modules.auth.service;

import com.familymanager.modules.auth.dto.request.LoginRequest;
import com.familymanager.modules.auth.dto.request.RegisterRequest;
import com.familymanager.modules.auth.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
