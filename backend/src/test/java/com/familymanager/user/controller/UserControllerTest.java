package com.familymanager.user.controller;
import com.familymanager.modules.user.controller.UserController;
import com.familymanager.modules.user.dto.response.UserProfileResponse; import com.familymanager.modules.user.service.UserService;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import com.familymanager.security.CustomUserDetailsService; import com.familymanager.security.JwtAuthenticationFilter; import com.familymanager.security.JwtService; import com.familymanager.security.RestAuthenticationEntryPoint; import com.familymanager.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach; import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean; import org.springframework.test.web.servlet.MockMvc; import java.time.Instant; import java.util.UUID;
import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*; import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, RestAuthenticationEntryPoint.class})
class UserControllerTest {
    @Autowired MockMvc mvc; @MockitoBean UserService service;
    @MockitoBean JwtService jwtService; @MockitoBean CustomUserDetailsService userDetailsService;
    private static final String TOKEN="valid-test-token", EMAIL="person@example.com";
    @BeforeEach void setUp(){ when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL); when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(User.withUsername(EMAIL).password("test-password").authorities("ROLE_USER").build()); when(jwtService.isTokenValid(TOKEN,EMAIL)).thenReturn(true); }
    @Test void getProfileReturnsCurrentUser() throws Exception {
        when(service.getCurrentUserProfile("person@example.com")).thenReturn(profile("person@example.com"));
        mvc.perform(get("/api/v1/users/me").header("Authorization","Bearer "+TOKEN)).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("User profile retrieved successfully")).andExpect(jsonPath("$.data.email").value("person@example.com"));
    }
    @Test void updateProfileReturnsUpdatedProfile() throws Exception {
        when(service.updateCurrentUserProfile(eq("person@example.com"),any())).thenReturn(profile("updated@example.com"));
        mvc.perform(patch("/api/v1/users/me").header("Authorization","Bearer "+TOKEN).contentType("application/json").content("{\"email\":\"updated@example.com\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("User profile updated successfully")).andExpect(jsonPath("$.data.email").value("updated@example.com"));
    }
    @Test void updateRejectsInvalidEmail() throws Exception {
        mvc.perform(patch("/api/v1/users/me").header("Authorization","Bearer "+TOKEN).contentType("application/json").content("{\"email\":\"invalid\"}")).andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    @Test void updateRejectsBlankEmail() throws Exception {
        mvc.perform(patch("/api/v1/users/me").header("Authorization","Bearer "+TOKEN).contentType("application/json").content("{\"email\":\" \"}")).andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    private UserProfileResponse profile(String email){Instant now=Instant.parse("2026-01-01T00:00:00Z"); return new UserProfileResponse(UUID.randomUUID(),email,true,false,now,now);}
}
