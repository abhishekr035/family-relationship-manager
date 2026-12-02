
package com.familymanager.relationship.controller;

import com.familymanager.modules.relationship.controller.RelationshipController;
import com.familymanager.modules.relationship.dto.request.CreateRelationshipRequest;
import com.familymanager.modules.relationship.dto.request.UpdateRelationshipRequest;
import com.familymanager.modules.relationship.dto.response.RelationshipResponse;
import com.familymanager.modules.relationship.enums.ParentageType;
import com.familymanager.modules.relationship.enums.RelationshipType;
import com.familymanager.modules.relationship.service.RelationshipService;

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
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RelationshipController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class
})
class RelationshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RelationshipService relationshipService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private static final String TOKEN = "valid-test-token";
    private static final String EMAIL = "test@example.com";

    private final UUID relationshipId = UUID.randomUUID();
    private final UUID parentId = UUID.randomUUID();
    private final UUID childId = UUID.randomUUID();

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

    private RelationshipResponse response() {
        return new RelationshipResponse(
                relationshipId,
                parentId,
                "Father",
                childId,
                "Child",
                RelationshipType.PARENT_OF,
                ParentageType.BIOLOGICAL,
                Instant.now(),
                Instant.now()
        );
    }

    private String createRequestJson() {
        return """
                {
                    "sourceMemberId": "%s",
                    "targetMemberId": "%s",
                    "relationshipType": "PARENT_OF",
                    "parentageType": "BIOLOGICAL"
                }
                """.formatted(parentId, childId);
    }

    private String updateRequestJson() {
        return """
                {
                    "sourceMemberId": "%s",
                    "targetMemberId": "%s",
                    "relationshipType": "PARENT_OF",
                    "parentageType": "ADOPTIVE"
                }
                """.formatted(parentId, childId);
    }

    @Test
    void shouldCreateRelationship() throws Exception {
        authenticate();

        when(relationshipService.create(
                any(CreateRelationshipRequest.class)
        )).thenReturn(response());

        mockMvc.perform(
                        post("/api/v1/relationships")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestJson())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relationship created successfully"))
                .andExpect(jsonPath("$.data.relationshipType")
                        .value("PARENT_OF"))
                .andExpect(jsonPath("$.data.parentageType")
                        .value("BIOLOGICAL"))
                .andExpect(jsonPath("$.data.sourceMemberName")
                        .value("Father"))
                .andExpect(jsonPath("$.data.targetMemberName")
                        .value("Child"));

        verify(relationshipService)
                .create(any(CreateRelationshipRequest.class));
    }

    @Test
    void shouldUpdateRelationship() throws Exception {
        authenticate();

        when(relationshipService.update(
                eq(relationshipId),
                any(UpdateRelationshipRequest.class)
        )).thenReturn(response());

        mockMvc.perform(
                        put("/api/v1/relationships/{relationshipId}", relationshipId)
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequestJson())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relationship updated successfully"));

        verify(relationshipService).update(
                eq(relationshipId),
                any(UpdateRelationshipRequest.class)
        );
    }

    @Test
    void shouldReturnAllRelationships() throws Exception {
        authenticate();

        when(relationshipService.getAll())
                .thenReturn(List.of(response()));

        mockMvc.perform(
                        get("/api/v1/relationships")
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relationships retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1));

        verify(relationshipService).getAll();
    }

    @Test
    void shouldReturnRelationshipById() throws Exception {
        authenticate();

        when(relationshipService.getById(relationshipId))
                .thenReturn(response());

        mockMvc.perform(
                        get("/api/v1/relationships/{relationshipId}", relationshipId)
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relationship retrieved successfully"))
                .andExpect(jsonPath("$.data.id")
                        .value(relationshipId.toString()));

        verify(relationshipService).getById(relationshipId);
    }

    @Test
    void shouldDeleteRelationship() throws Exception {
        authenticate();

        doNothing().when(relationshipService).delete(relationshipId);

        mockMvc.perform(
                        delete("/api/v1/relationships/{relationshipId}", relationshipId)
                                .header("Authorization", "Bearer " + TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relationship deleted successfully"));

        verify(relationshipService).delete(relationshipId);
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {
        mockMvc.perform(
                        get("/api/v1/relationships")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message")
                        .value("Authentication is required or the access token is invalid"));

        verifyNoInteractions(relationshipService);
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {
        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new io.jsonwebtoken.JwtException("Invalid token"));

        mockMvc.perform(
                        get("/api/v1/relationships")
                                .header("Authorization", "Bearer invalid-token")
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verifyNoInteractions(relationshipService);
    }

    @Test
    void shouldRejectMissingSourceMemberId() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "targetMemberId": "%s",
                    "relationshipType": "PARENT_OF",
                    "parentageType": "BIOLOGICAL"
                }
                """.formatted(childId);

        mockMvc.perform(
                        post("/api/v1/relationships")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Source family member ID is required"
                        )));

        verifyNoInteractions(relationshipService);
    }

    @Test
    void shouldRejectMissingRelationshipType() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "sourceMemberId": "%s",
                    "targetMemberId": "%s",
                    "parentageType": "BIOLOGICAL"
                }
                """.formatted(parentId, childId);

        mockMvc.perform(
                        post("/api/v1/relationships")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Relationship type is required"
                        )));

        verifyNoInteractions(relationshipService);
    }

    @Test
    void shouldRejectInvalidRelationshipEnum() throws Exception {
        authenticate();

        String invalidJson = """
                {
                    "sourceMemberId": "%s",
                    "targetMemberId": "%s",
                    "relationshipType": "INVALID_TYPE",
                    "parentageType": "BIOLOGICAL"
                }
                """.formatted(parentId, childId);

        mockMvc.perform(
                        post("/api/v1/relationships")
                                .header("Authorization", "Bearer " + TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid or malformed request body"));

        verifyNoInteractions(relationshipService);
    }
}
