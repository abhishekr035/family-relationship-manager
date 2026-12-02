package com.familymanager.marriage.controller;

import com.familymanager.security.SecurityConfig;
import com.familymanager.common.exception.GlobalExceptionHandler;
import com.familymanager.modules.marriage.controller.MarriageController;
import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.request.UpdateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.enums.MarriageStatus;
import com.familymanager.modules.marriage.service.MarriageService;
import com.familymanager.security.CustomUserDetailsService;
import com.familymanager.security.JwtAuthenticationFilter;
import com.familymanager.security.JwtService;
import com.familymanager.security.RestAuthenticationEntryPoint;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MarriageController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        GlobalExceptionHandler.class
})
class MarriageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarriageService marriageService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private final UUID marriageId = UUID.randomUUID();
    private final UUID partnerOneId = UUID.randomUUID();
    private final UUID partnerTwoId = UUID.randomUUID();

    private MarriageResponse response() {
        return new MarriageResponse(
                marriageId,
                partnerOneId,
                "Partner One",
                partnerTwoId,
                "Partner Two",
                LocalDate.of(2020, 1, 15),
                null,
                MarriageStatus.ACTIVE,
                "Test marriage",
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }

    private String validToken() {
        return "test-jwt-token";
    }

    private void mockAuthenticatedRequest() {
        when(jwtService.isTokenValid(validToken(), "marriage.test@example.com")).thenReturn(true);
        when(jwtService.extractUsername(validToken()))
                .thenReturn("marriage.test@example.com");

        when(customUserDetailsService.loadUserByUsername(
                "marriage.test@example.com"
        )).thenReturn(
                org.springframework.security.core.userdetails.User
                        .withUsername("marriage.test@example.com")
                        .password("encoded-password")
                        .authorities("ROLE_USER")
                        .build()
        );
    }

    @Test
    void shouldCreateMarriage() throws Exception {
        mockAuthenticatedRequest();
        when(marriageService.create(any(CreateMarriageRequest.class)))
                .thenReturn(response());

        mockMvc.perform(post("/api/v1/marriages")
                        .header("Authorization", "Bearer " + validToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "partnerOneId": "%s",
                                  "partnerTwoId": "%s",
                                  "marriageDate": "2020-01-15",
                                  "marriageStatus": "ACTIVE",
                                  "notes": "Test marriage"
                                }
                                """.formatted(partnerOneId, partnerTwoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Marriage created successfully"))
                .andExpect(jsonPath("$.data.id").value(marriageId.toString()))
                .andExpect(jsonPath("$.data.marriageStatus").value("ACTIVE"));

        verify(marriageService).create(any(CreateMarriageRequest.class));
    }

    @Test
    void shouldUpdateMarriage() throws Exception {
        mockAuthenticatedRequest();
        when(marriageService.update(eq(marriageId), any(UpdateMarriageRequest.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/v1/marriages/{marriageId}", marriageId)
                        .header("Authorization", "Bearer " + validToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "partnerOneId": "%s",
                                  "partnerTwoId": "%s",
                                  "marriageDate": "2020-01-15",
                                  "marriageStatus": "ACTIVE",
                                  "notes": "Updated marriage"
                                }
                                """.formatted(partnerOneId, partnerTwoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Marriage updated successfully"))
                .andExpect(jsonPath("$.data.id").value(marriageId.toString()));

        verify(marriageService).update(eq(marriageId), any(UpdateMarriageRequest.class));
    }

    @Test
    void shouldReturnAllMarriages() throws Exception {
        mockAuthenticatedRequest();
        when(marriageService.getAll()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/v1/marriages")
                        .header("Authorization", "Bearer " + validToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Marriages retrieved successfully"))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(marriageId.toString()));
    }

    @Test
    void shouldReturnMarriageById() throws Exception {
        mockAuthenticatedRequest();
        when(marriageService.getById(marriageId)).thenReturn(response());

        mockMvc.perform(get("/api/v1/marriages/{marriageId}", marriageId)
                        .header("Authorization", "Bearer " + validToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Marriage retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(marriageId.toString()));
    }

    @Test
    void shouldDeleteMarriage() throws Exception {
        mockAuthenticatedRequest();
        doNothing().when(marriageService).delete(marriageId);

        mockMvc.perform(delete("/api/v1/marriages/{marriageId}", marriageId)
                        .header("Authorization", "Bearer " + validToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Marriage deleted successfully"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(marriageService).delete(marriageId);
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/marriages"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidJwt() throws Exception {
        when(jwtService.extractUsername("invalid-token"))
                .thenReturn("marriage.test@example.com");
        when(customUserDetailsService.loadUserByUsername("marriage.test@example.com"))
                .thenReturn(
                        org.springframework.security.core.userdetails.User
                                .withUsername("marriage.test@example.com")
                                .password("encoded-password")
                                .authorities("ROLE_USER")
                                .build()
                );
        when(jwtService.isTokenValid("invalid-token", "marriage.test@example.com"))
                .thenReturn(false);

        mockMvc.perform(get("/api/v1/marriages")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectCreateWhenFirstPartnerIdIsMissing() throws Exception {
        mockAuthenticatedRequest();

        mockMvc.perform(post("/api/v1/marriages")
                        .header("Authorization", "Bearer " + validToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "partnerTwoId": "%s",
                                  "marriageDate": "2020-01-15",
                                  "marriageStatus": "ACTIVE"
                                }
                                """.formatted(partnerTwoId)))
                .andExpect(status().isBadRequest());

        verify(marriageService, never()).create(any(CreateMarriageRequest.class));
    }

    @Test
    void shouldRejectUpdateWhenMarriageStatusIsMissing() throws Exception {
        mockAuthenticatedRequest();

        mockMvc.perform(put("/api/v1/marriages/{marriageId}", marriageId)
                        .header("Authorization", "Bearer " + validToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "partnerOneId": "%s",
                                  "partnerTwoId": "%s",
                                  "marriageDate": "2020-01-15"
                                }
                                """.formatted(partnerOneId, partnerTwoId)))
                .andExpect(status().isBadRequest());

        verify(marriageService, never()).update(
                eq(marriageId), any(UpdateMarriageRequest.class)
        );
    }

    @Test
    void shouldRejectInvalidMarriageStatusEnum() throws Exception {
        mockAuthenticatedRequest();

        mockMvc.perform(post("/api/v1/marriages")
                        .header("Authorization", "Bearer " + validToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "partnerOneId": "%s",
                                  "partnerTwoId": "%s",
                                  "marriageStatus": "NOT_A_STATUS"
                                }
                                """.formatted(partnerOneId, partnerTwoId)))
                .andExpect(status().isBadRequest());

        verify(marriageService, never()).create(any(CreateMarriageRequest.class));
    }
}
