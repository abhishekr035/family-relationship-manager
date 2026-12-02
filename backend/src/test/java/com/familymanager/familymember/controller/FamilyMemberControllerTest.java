
package com.familymanager.familymember.controller;

import com.familymanager.modules.familymember.controller.FamilyMemberController;
import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.service.FamilyMemberService;

import com.familymanager.security.CustomUserDetailsService;
import com.familymanager.security.JwtAuthenticationFilter;
import com.familymanager.security.JwtService;
import com.familymanager.security.RestAuthenticationEntryPoint;
import com.familymanager.security.SecurityConfig;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FamilyMemberController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class
})
class FamilyMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FamilyMemberService familyMemberService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private static final String TOKEN = "valid-test-token";
    private static final String EMAIL = "test@example.com";

    private final UUID memberId = UUID.randomUUID();

    private void authenticate() {

        when(jwtService.extractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(
                        User.withUsername(EMAIL)
                                .password("test-password")
                                .authorities("ROLE_USER")
                                .build()
                );

        when(jwtService.isTokenValid(TOKEN, EMAIL))
                .thenReturn(true);
    }

    private FamilyMemberResponse response(boolean self) {
        return new FamilyMemberResponse(
                memberId,
                self,
                "Father",
                LocalDate.of(1970, 5, 10),
                Gender.MALE,
                "Mysore",
                "9876543210",
                "father@example.com",
                "Mysore",
                "Mandya",
                "Teacher",
                "Graduate",
                "O+",
                LivingStatus.ALIVE,
                null,
                "Father profile",
                Instant.now(),
                Instant.now()
        );
    }

    private String createRequestJson() {
        return """
                {
                    "fullName": "Father",
                    "dateOfBirth": "1970-05-10",
                    "gender": "MALE",
                    "address": "Mysore",
                    "phoneNumber": "9876543210",
                    "email": "father@example.com",
                    "placeOfBirth": "Mysore",
                    "nativePlace": "Mandya",
                    "occupation": "Teacher",
                    "education": "Graduate",
                    "bloodGroup": "O+",
                    "livingStatus": "ALIVE",
                    "notes": "Father profile"
                }
                """;
    }

    private String updateRequestJson() {
        return """
                {
                    "fullName": "Updated Father",
                    "dateOfBirth": "1970-05-10",
                    "gender": "MALE",
                    "address": "Bengaluru",
                    "phoneNumber": "9876543210",
                    "email": "father@example.com",
                    "placeOfBirth": "Mysore",
                    "nativePlace": "Mandya",
                    "occupation": "Engineer",
                    "education": "Graduate",
                    "bloodGroup": "O+",
                    "livingStatus": "ALIVE",
                    "notes": "Updated profile"
                }
                """;
    }

    @Test
    void shouldCreateSelfProfile() throws Exception {
        authenticate();

        when(familyMemberService.createSelf(
                any(CreateFamilyMemberRequest.class)
        )).thenReturn(response(true));

        mockMvc.perform(
                        post("/api/v1/family-members/self")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestJson())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Self profile created successfully"))
                .andExpect(jsonPath("$.data.self").value(true))
                .andExpect(jsonPath("$.data.fullName").value("Father"));

        verify(familyMemberService)
                .createSelf(any(CreateFamilyMemberRequest.class));
    }

    @Test
    void shouldCreateFamilyMember() throws Exception {
        authenticate();

        when(familyMemberService.create(
                any(CreateFamilyMemberRequest.class)
        )).thenReturn(response(false));

        mockMvc.perform(
                        post("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestJson())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Family member created successfully"))
                .andExpect(jsonPath("$.data.self").value(false))
                .andExpect(jsonPath("$.data.fullName").value("Father"));

        verify(familyMemberService)
                .create(any(CreateFamilyMemberRequest.class));
    }

    @Test
    void shouldReturnAllFamilyMembers() throws Exception {
        authenticate();

        when(familyMemberService.getAll())
                .thenReturn(List.of(response(true), response(false)));

        mockMvc.perform(
                        get("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));

        verify(familyMemberService).getAll();
    }

    @Test
    void shouldReturnSelfProfile() throws Exception {
        authenticate();

        when(familyMemberService.getSelf())
                .thenReturn(response(true));

        mockMvc.perform(
                        get("/api/v1/family-members/self")
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.self").value(true))
                .andExpect(jsonPath("$.data.fullName").value("Father"));

        verify(familyMemberService).getSelf();
    }

    @Test
    void shouldReturnFamilyMemberById() throws Exception {
        authenticate();

        when(familyMemberService.getById(memberId))
                .thenReturn(response(false));

        mockMvc.perform(
                        get("/api/v1/family-members/{memberId}", memberId)
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fullName").value("Father"))
                .andExpect(jsonPath("$.data.self").value(false));

        verify(familyMemberService).getById(memberId);
    }

    @Test
    void shouldUpdateFamilyMember() throws Exception {
        authenticate();

        when(familyMemberService.update(
                eq(memberId),
                any(UpdateFamilyMemberRequest.class)
        )).thenReturn(response(false));

        mockMvc.perform(
                        put("/api/v1/family-members/{memberId}", memberId)
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequestJson())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Family member updated successfully"));

        verify(familyMemberService)
                .update(eq(memberId), any(UpdateFamilyMemberRequest.class));
    }

    @Test
    void shouldDeleteFamilyMember() throws Exception {
        authenticate();

        doNothing().when(familyMemberService).delete(memberId);

        mockMvc.perform(
                        delete("/api/v1/family-members/{memberId}", memberId)
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Family member deleted successfully"));

        verify(familyMemberService).delete(memberId);
    }

    @Test
    void shouldRestoreFamilyMember() throws Exception {
        authenticate();

        when(familyMemberService.restore(memberId))
                .thenReturn(response(false));

        mockMvc.perform(
                        post("/api/v1/family-members/{memberId}/restore", memberId)
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Family member restored successfully"))
                .andExpect(jsonPath("$.data.fullName").value("Father"));

        verify(familyMemberService).restore(memberId);
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {

        mockMvc.perform(
                        get("/api/v1/family-members")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message")
                        .value("Authentication is required or the access token is invalid"));

        verifyNoInteractions(familyMemberService);
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {

        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new io.jsonwebtoken.JwtException(
                        "Invalid token"
                ));

        mockMvc.perform(
                        get("/api/v1/family-members")
                                .header("Authorization", "Bearer invalid-token")
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verifyNoInteractions(familyMemberService);
    }

    @Test
    void shouldRejectBlankFullName() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "fullName": " ",
                    "gender": "MALE"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Full name is required"
                        )));

        verifyNoInteractions(familyMemberService);
    }

    @Test
    void shouldRejectMissingGender() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "fullName": "Father"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Gender is required"
                        )));

        verifyNoInteractions(familyMemberService);
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "fullName": "Father",
                    "gender": "MALE",
                    "email": "invalid-email"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Please provide a valid email address"
                        )));

        verifyNoInteractions(familyMemberService);
    }

    @Test
    void shouldRejectInvalidGenderEnum() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "fullName": "Father",
                    "gender": "INVALID_GENDER"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/family-members")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid or malformed request body"));

        verifyNoInteractions(familyMemberService);
    }
}
