package com.familymanager.auth.controller;
import com.familymanager.modules.auth.controller.AuthController;
import com.familymanager.modules.auth.dto.response.*; import com.familymanager.modules.auth.service.AuthService;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest; import org.springframework.context.annotation.Import;
import com.familymanager.security.CustomUserDetailsService;
import com.familymanager.security.JwtAuthenticationFilter;
import com.familymanager.security.JwtService;
import com.familymanager.security.RestAuthenticationEntryPoint;
import com.familymanager.security.SecurityConfig;
import org.springframework.test.context.bean.override.mockito.MockitoBean; import org.springframework.test.web.servlet.MockMvc; import java.util.UUID;
import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*; import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, RestAuthenticationEntryPoint.class})
class AuthControllerTest {
    @Autowired MockMvc mvc; @MockitoBean AuthService service;
    @MockitoBean JwtService jwtService;
    @MockitoBean CustomUserDetailsService userDetailsService;
    @Test void registerReturnsCreated() throws Exception {
        when(service.register(any())).thenReturn(response());
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content("{\"email\":\"person@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("Account registered successfully")).andExpect(jsonPath("$.data.accessToken").value("jwt-token"));
    }
    @Test void registerRejectsInvalidEmail() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content("{\"email\":\"bad\",\"password\":\"password123\"}")).andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    @Test void registerRejectsShortPassword() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content("{\"email\":\"person@example.com\",\"password\":\"short\"}")).andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    @Test void loginReturnsOk() throws Exception {
        when(service.login(any())).thenReturn(response());
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{\"email\":\"person@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("Login successful")).andExpect(jsonPath("$.data.accessToken").value("jwt-token"));
    }
    @Test void loginRejectsBlankPassword() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{\"email\":\"person@example.com\",\"password\":\" \"}")).andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    private AuthResponse response(){return new AuthResponse("jwt-token","Bearer",86400L,new UserResponse(UUID.randomUUID(),"person@example.com",false));}
}
